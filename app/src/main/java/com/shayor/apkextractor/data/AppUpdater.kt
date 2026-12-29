package com.shayor.apkextractor.data

import android.content.Context
import android.os.StatFs
import androidx.compose.runtime.Immutable
import androidx.core.content.edit
import com.shayor.apkextractor.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** A published version of APK Extractor. */
@Immutable
data class AppRelease(
    val version: String,
    /** The release notes, as Markdown (see [parseReleaseNotes]). */
    val notes: String,
    val apkUrl: String,
    val sizeBytes: Long,
    /** SHA-256 of the APK in hex, or null if the release doesn't say. */
    val sha256: String?,
    val pageUrl: String,
)

/** An update problem with a message that is safe to show to the user. */
class UpdateException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Finds and downloads new versions of this app from its GitHub releases. Both the feed (latest.json, see
 * release.yml) and the APK are release files, so GitHub's API and its rate limit aren't involved. Nothing
 * about the user or the phone is sent.
 */
class AppUpdater(private val context: Context) {

    private val prefs = context.getSharedPreferences("updates", Context.MODE_PRIVATE)
    private val dir = File(context.cacheDir, "updates")

    /** When the release feed last answered. */
    val lastCheck: Long get() = prefs.getLong(K_LAST_CHECK, 0)

    /** The version last announced by itself; each one is only announced once. */
    var announced: String?
        get() = prefs.getString(K_ANNOUNCED, null)
        set(value) = prefs.edit { putString(K_ANNOUNCED, value) }

    /** The newest release found so far, if it is newer than this app. */
    fun known(): AppRelease? = runCatching {
        JSONObject(prefs.getString(K_RELEASE, null) ?: return null).run {
            AppRelease(
                version = getString("version"),
                notes = getString("notes"),
                apkUrl = getString("apk"),
                sizeBytes = getLong("size"),
                sha256 = optString("sha256").ifEmpty { null },
                pageUrl = getString("page"),
            )
        }
    }.getOrNull()?.takeIf { isNewer(it.version) }

    /** Reads the feed of the latest release; null when this app is already up to date. */
    suspend fun check(): AppRelease? = withContext(Dispatchers.IO) {
        val body = try {
            connect(BuildConfig.UPDATE_FEED, accept = "application/json") { connection ->
                // Any answer counts as today's check, so an error isn't retried on every opening.
                prefs.edit { putLong(K_LAST_CHECK, System.currentTimeMillis()) }
                if (connection.responseCode != HttpURLConnection.HTTP_OK) throw UpdateException(CANT_CHECK)
                connection.inputStream.bufferedReader().use { it.readText() }
            }
        } catch (e: IOException) {
            throw UpdateException(OFFLINE, e)
        }
        val release = try {
            parse(JSONObject(body))
        } catch (e: JSONException) {
            throw UpdateException(CANT_CHECK, e)
        }
        val newer = release?.takeIf { isNewer(it.version) }
        prefs.edit { if (newer != null) putString(K_RELEASE, toJson(newer).toString()) else remove(K_RELEASE) }
        newer
    }

    private fun parse(json: JSONObject): AppRelease? {
        val assets = json.getJSONArray("assets")
        val apk = (0 until assets.length()).map(assets::getJSONObject)
            .firstOrNull { it.getString("name").endsWith(".apk", ignoreCase = true) } ?: return null
        val url = apk.getString("browser_download_url")
        if (!url.startsWith("https://") && !BuildConfig.DEBUG) return null
        return AppRelease(
            version = json.getString("tag_name").removePrefix("v"),
            notes = json.optString("body"),
            apkUrl = url,
            sizeBytes = apk.optLong("size"),
            sha256 = apk.optString("digest").takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")?.lowercase(),
            pageUrl = json.getString("html_url"),
        )
    }

    private fun toJson(r: AppRelease) = JSONObject()
        .put("version", r.version)
        .put("notes", r.notes)
        .put("apk", r.apkUrl)
        .put("size", r.sizeBytes)
        .put("sha256", r.sha256.orEmpty())
        .put("page", r.pageUrl)

    /**
     * Downloads the APK of [release] and checks it arrived intact. A finished download is kept, so
     * trying the install again doesn't fetch it again; a broken or cancelled one leaves nothing behind.
     */
    suspend fun download(release: AppRelease, onProgress: (Long) -> Unit): File = withContext(Dispatchers.IO) {
        val target = File(dir, "${release.version.replace(UNSAFE, "_")}.apk")
        if (release.sha256 != null && target.isFile && sha256(target) == release.sha256) return@withContext target
        dir.deleteRecursively()
        dir.mkdirs()
        val free = runCatching { StatFs(dir.path).availableBytes }.getOrNull()
        // Room for the download and for the copy Android installs from.
        if (free != null && free < release.sizeBytes * 2 + SPACE_MARGIN) throw UpdateException(ApkInstaller.NO_SPACE)
        val part = File(dir, "download.part")
        try {
            val digest = MessageDigest.getInstance("SHA-256")
            var done = 0L
            connect(release.apkUrl, accept = "application/octet-stream") { connection ->
                if (connection.responseCode != HttpURLConnection.HTTP_OK) throw UpdateException(CANT_DOWNLOAD)
                connection.inputStream.use { input ->
                    part.outputStream().use { out ->
                        val buffer = ByteArray(BUFFER)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val n = input.read(buffer)
                            if (n < 0) break
                            out.write(buffer, 0, n)
                            digest.update(buffer, 0, n)
                            done += n
                            onProgress(done)
                        }
                    }
                }
            }
            val intact = (release.sizeBytes <= 0 || done == release.sizeBytes) &&
                (release.sha256 == null || digest.digest().toHex() == release.sha256)
            if (!intact) throw UpdateException(DAMAGED)
            if (!part.renameTo(target)) throw UpdateException(CANT_DOWNLOAD)
            target
        } catch (e: IOException) {
            throw UpdateException(CANT_DOWNLOAD, e)
        } finally {
            part.delete()
        }
    }

    /** Removes a finished download (once it is installed, or found to be unusable). */
    suspend fun discardDownloads() = withContext(Dispatchers.IO) { dir.deleteRecursively() }

    private inline fun <T> connect(url: String, accept: String, block: (HttpURLConnection) -> T): T {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.useCaches = false
        connection.setRequestProperty("Accept", accept)
        connection.setRequestProperty("User-Agent", "apk-extractor") // GitHub refuses requests without one
        return try {
            block(connection)
        } finally {
            connection.disconnect()
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().toHex()
    }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }

    private fun isNewer(version: String) = compareVersions(version, BuildConfig.VERSION_NAME) > 0

    companion object {
        const val OFFLINE = "Couldn't connect. Check your internet connection."
        const val CANT_CHECK = "Couldn't check for updates. Try again later."
        const val CANT_DOWNLOAD = "The download was interrupted"
        const val DAMAGED = "The download was damaged. Try again."

        private const val K_LAST_CHECK = "last_check"
        private const val K_ANNOUNCED = "announced"
        private const val K_RELEASE = "release"
        private const val TIMEOUT_MS = 15_000
        private const val BUFFER = 64 * 1024
        private const val SPACE_MARGIN = 20L * 1024 * 1024
        private val UNSAFE = Regex("[^A-Za-z0-9._-]")
    }
}

/**
 * Compares version names number by number ("2.10" is newer than "2.9", "2.1" equals "2.1.0"). A
 * pre-release ("2.1.0-beta") comes before the version it leads up to.
 */
fun compareVersions(a: String, b: String): Int {
    fun numbers(v: String) = v.trim().removePrefix("v").substringBefore('-').substringBefore('+')
        .split('.').map { part -> part.takeWhile(Char::isDigit).toLongOrNull() ?: 0L }

    val x = numbers(a)
    val y = numbers(b)
    for (i in 0 until maxOf(x.size, y.size)) {
        val order = x.getOrElse(i) { 0L }.compareTo(y.getOrElse(i) { 0L })
        if (order != 0) return order
    }
    return ('-' !in a).compareTo('-' !in b)
}

/** A line of release notes. [spans] are pieces of text, each bold or not. */
@Immutable
data class NoteLine(val kind: Kind, val spans: List<Pair<String, Boolean>>) {
    enum class Kind { Heading, Bullet, Text }
}

/**
 * The parts of Markdown our release notes use: headings, bullets, bold, code and links (as plain
 * text). The "Download" section is left out: whoever reads this in the app is already past it.
 */
fun parseReleaseNotes(markdown: String): List<NoteLine> {
    val lines = ArrayList<NoteLine>()
    var skipping = false
    for (raw in markdown.lines()) {
        val line = raw.trim()
        if (line.startsWith("#")) {
            val title = line.trimStart('#').trim()
            skipping = title.equals("Download", ignoreCase = true)
            if (!skipping && title.isNotEmpty()) lines += NoteLine(NoteLine.Kind.Heading, spansOf(title))
            continue
        }
        if (skipping || line.isEmpty()) continue
        lines += if (line.startsWith("- ") || line.startsWith("* ")) {
            NoteLine(NoteLine.Kind.Bullet, spansOf(line.drop(2).trim()))
        } else {
            NoteLine(NoteLine.Kind.Text, spansOf(line))
        }
    }
    return lines
}

private val LINK = Regex("""\[([^\]]+)]\([^)]*\)""")

/** Splits on "**": every second piece is bold. */
private fun spansOf(text: String): List<Pair<String, Boolean>> =
    text.replace(LINK, "$1").replace("`", "").split("**")
        .mapIndexed { i, piece -> piece to (i % 2 == 1) }
        .filter { it.first.isNotEmpty() }
