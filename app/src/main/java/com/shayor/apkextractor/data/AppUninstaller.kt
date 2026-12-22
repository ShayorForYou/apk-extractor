package com.shayor.apkextractor.data

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onSubscription

/** What came of asking Android to uninstall an app. */
enum class UninstallOutcome { Removed, Cancelled, Blocked, Failed }

/**
 * Uninstalls apps through Android's own confirmation prompt, and reports what the user (or the
 * system) decided. For an updated system app, Android offers to go back to the factory version.
 */
class AppUninstaller(private val context: Context) {

    /** Waits for the outcome; [confirm] gets the system prompt to show. */
    suspend fun uninstall(packageName: String, confirm: (Intent) -> Unit): UninstallOutcome {
        val result = results
            // Asked only once we are listening, so an instant answer isn't missed.
            .onSubscription { request(packageName) }
            .filter { it.packageName == packageName }
            .onEach { if (it is Result.NeedsConfirmation) confirm(it.intent) }
            .first { it is Result.Finished }
        return (result as Result.Finished).outcome
    }

    private fun request(packageName: String) {
        val intent = Intent(context, UninstallResultReceiver::class.java)
            // The data keeps the pending intents of different apps apart.
            .setData(Uri.fromParts("package", packageName, null))
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            // The system adds the status extras, so the intent must be mutable on Android 12+.
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
        try {
            context.packageManager.packageInstaller
                .uninstall(packageName, PendingIntent.getBroadcast(context, 0, intent, flags).intentSender)
        } catch (e: Exception) {
            Log.w("AppUninstaller", "Couldn't ask to uninstall $packageName", e)
            results.tryEmit(Result.Finished(packageName, UninstallOutcome.Failed))
        }
    }

    internal sealed interface Result {
        val packageName: String

        class NeedsConfirmation(override val packageName: String, val intent: Intent) : Result
        class Finished(override val packageName: String, val outcome: UninstallOutcome) : Result
    }

    internal companion object {
        val results = MutableSharedFlow<Result>(extraBufferCapacity = 8)
    }
}

/** Receives the status of an uninstall and hands it to the waiting [AppUninstaller]. */
class UninstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pkg = intent.data?.schemeSpecificPart ?: return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val prompt = if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) promptOf(intent) else null
        AppUninstaller.results.tryEmit(
            if (prompt != null) {
                AppUninstaller.Result.NeedsConfirmation(pkg, prompt)
            } else {
                AppUninstaller.Result.Finished(
                    pkg,
                    when (status) {
                        PackageInstaller.STATUS_SUCCESS -> UninstallOutcome.Removed
                        PackageInstaller.STATUS_FAILURE_ABORTED -> UninstallOutcome.Cancelled
                        PackageInstaller.STATUS_FAILURE_BLOCKED -> UninstallOutcome.Blocked
                        else -> UninstallOutcome.Failed
                    },
                )
            },
        )
    }

    private fun promptOf(intent: Intent): Intent? = if (Build.VERSION.SDK_INT >= 33) {
        intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
    } else {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra(Intent.EXTRA_INTENT)
    }
}
