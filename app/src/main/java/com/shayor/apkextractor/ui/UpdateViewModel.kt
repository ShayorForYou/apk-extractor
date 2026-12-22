package com.shayor.apkextractor.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shayor.apkextractor.BuildConfig
import com.shayor.apkextractor.data.ApkInstaller
import com.shayor.apkextractor.data.AppRelease
import com.shayor.apkextractor.data.AppUpdater
import com.shayor.apkextractor.data.ExportException
import com.shayor.apkextractor.data.InstallResult
import com.shayor.apkextractor.data.SettingsRepository
import com.shayor.apkextractor.data.UpdateException
import com.shayor.apkextractor.ui.components.ToastTone
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
sealed interface UpdateState {
    /** Nothing newer is known. [checked]: the feed was asked during this run and had nothing newer. */
    data class None(val checked: Boolean = false) : UpdateState
    data object Checking : UpdateState

    /** The states in which there is a newer release to show. */
    sealed interface Found : UpdateState {
        val release: AppRelease
    }

    data class Available(override val release: AppRelease) : Found
    data class Downloading(override val release: AppRelease, val progress: Float) : Found

    /** Downloaded; the user first has to allow this app to install apps. */
    data class NeedsPermission(override val release: AppRelease) : Found

    /** Android is installing it, or ([waitingForUser]) asking for confirmation. */
    data class Installing(override val release: AppRelease, val waitingForUser: Boolean = false) : Found
    data class Failed(override val release: AppRelease, val message: String) : Found
}

/** Keeps APK Extractor itself up to date: checks, downloads and installs new releases. */
class UpdateViewModel(app: Application) : AndroidViewModel(app) {

    private val updater = AppUpdater(app)
    private val installer = ApkInstaller(app)
    private val settings = SettingsRepository.get(app).settings

    private val _state = MutableStateFlow<UpdateState>(updater.known()?.let(UpdateState::Available) ?: UpdateState.None())
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    /** Whether there is a newer version, for the dot on the Settings tab. */
    val waiting: StateFlow<Boolean> = _state.map { it is UpdateState.Found }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _state.value is UpdateState.Found)

    private val _sheetOpen = MutableStateFlow(false)
    val sheetOpen: StateFlow<Boolean> = _sheetOpen.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    private var checkJob: Job? = null
    private var job: Job? = null

    @Volatile
    private var sessionId = -1
    private var confirmIntent: Intent? = null

    init {
        // Up to date again (the update was installed): its download is no longer needed.
        if (_state.value !is UpdateState.Found) viewModelScope.launch { updater.discardDownloads() }
        viewModelScope.launch { ApkInstaller.results.collect(::onInstallResult) }
    }

    // ---------------------------------------------------------------------------------------------
    // Checking
    // ---------------------------------------------------------------------------------------------

    /** Each time the app is opened. Looks for an update quietly, at most once a day. */
    fun onAppOpened() {
        if (!settings.value.autoUpdateCheck || checkJob?.isActive == true || isBusy()) return
        val since = System.currentTimeMillis() - updater.lastCheck
        if (since in 0 until CHECK_INTERVAL_MS) return
        checkJob = viewModelScope.launch {
            delay(AUTO_CHECK_DELAY_MS) // the first screen comes first
            val release = try {
                updater.check()
            } catch (_: UpdateException) {
                return@launch // nobody asked, so nobody is told
            }
            if (isBusy()) return@launch
            show(release)
            // Announce each version once; after "Later" it waits in Settings (with a dot on the tab).
            if (release != null && release.version != updater.announced) {
                updater.announced = release.version
                _sheetOpen.value = true
            }
        }
    }

    /** "Check for updates" in Settings. A release that is already known is shown straight away. */
    fun checkNow() {
        if (_state.value is UpdateState.Found) {
            _sheetOpen.value = true
            return
        }
        checkJob?.cancel()
        _state.value = UpdateState.Checking
        checkJob = viewModelScope.launch {
            try {
                val release = updater.check()
                show(release)
                if (release != null) {
                    updater.announced = release.version
                    _sheetOpen.value = true
                } else {
                    toast("You have the latest version", ToastTone.Success)
                }
            } catch (e: UpdateException) {
                _state.value = UpdateState.None()
                toast(e.message ?: AppUpdater.CANT_CHECK, ToastTone.Warning)
            }
        }
    }

    private fun show(release: AppRelease?) {
        _state.value = if (release != null) UpdateState.Available(release) else UpdateState.None(checked = true)
    }

    private fun isBusy() = _state.value.let {
        it is UpdateState.Checking || it is UpdateState.Downloading || it is UpdateState.Installing ||
            it is UpdateState.NeedsPermission
    }

    // ---------------------------------------------------------------------------------------------
    // Downloading and installing
    // ---------------------------------------------------------------------------------------------

    /** Downloads the release, then installs it. A download that is already complete is used again. */
    fun update() {
        val release = (_state.value as? UpdateState.Found)?.release ?: return
        if (job?.isActive == true) return
        _state.value = UpdateState.Downloading(release, 0f)
        job = viewModelScope.launch {
            try {
                var last = 0
                val file = updater.download(release) { done ->
                    val percent = if (release.sizeBytes > 0) (done * 100 / release.sizeBytes).toInt().coerceAtMost(100) else 0
                    if (percent != last) {
                        last = percent
                        _state.value = UpdateState.Downloading(release, percent / 100f)
                    }
                }
                if (!installer.canRequestInstalls()) {
                    _state.value = UpdateState.NeedsPermission(release)
                    return@launch
                }
                _state.value = UpdateState.Installing(release)
                val pkg = installer.readFile(file, iconPx = 1)
                // Android checks all of this again; here it is to say what's wrong in plain words.
                if (pkg.packageName != getApplication<Application>().packageName || pkg.versionCode <= BuildConfig.VERSION_CODE) {
                    updater.discardDownloads()
                    throw UpdateException("That download isn't an update for this app")
                }
                if (!pkg.signatureMatches) throw UpdateException("This copy is signed differently, so it can't be updated here")
                if (pkg.needsNewerAndroid) throw UpdateException("This version needs a newer Android")
                installer.install(pkg, onSession = { sessionId = it }) {}
            } catch (e: CancellationException) {
                throw e
            } catch (e: UpdateException) {
                fail(release, e.message)
            } catch (e: ExportException) {
                fail(release, e.message)
            }
        }
    }

    private fun fail(release: AppRelease, message: String?) {
        endSession()
        _state.value = UpdateState.Failed(release, message ?: ApkInstaller.CANT_INSTALL)
    }

    private fun onInstallResult(result: InstallResult) {
        if (result.sessionId != sessionId) return
        val current = _state.value as? UpdateState.Installing ?: return
        when (result) {
            is InstallResult.NeedsConfirmation -> {
                confirmIntent = result.intent
                _state.value = current.copy(waitingForUser = true)
                _events.trySend(UiEvent.Launch(result.intent))
            }
            // Android normally closes the app before this arrives, to replace it.
            is InstallResult.Success -> {
                endSession()
                _state.value = UpdateState.None(checked = true)
                _sheetOpen.value = false
            }
            is InstallResult.Failure -> {
                if (result.cancelled) {
                    endSession()
                    _state.value = UpdateState.Available(current.release)
                } else {
                    fail(current.release, result.message)
                }
            }
        }
    }

    /** Shows Android's prompt again, after the user left it without answering. */
    fun showPromptAgain() {
        confirmIntent?.let { _events.trySend(UiEvent.Launch(it)) }
    }

    fun allowInstalls() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        _events.trySend(
            UiEvent.Launch(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.fromParts("package", getApplication<Application>().packageName, null),
                ),
            ),
        )
    }

    /** Back in the app: carries on if installs were just allowed. */
    fun onResumed() {
        if (_state.value is UpdateState.NeedsPermission && installer.canRequestInstalls()) update()
    }

    /** Stops a download, or an install that is still waiting for an answer. */
    fun cancel() {
        val current = _state.value as? UpdateState.Found ?: return
        job?.cancel()
        if (current is UpdateState.Installing && sessionId != -1) installer.abandon(sessionId)
        endSession()
        _state.value = UpdateState.Available(current.release)
    }

    /** The release page, for when updating in the app doesn't work out. */
    fun openPage() {
        val page = (_state.value as? UpdateState.Found)?.release?.pageUrl ?: return
        _events.trySend(UiEvent.Launch(Intent(Intent.ACTION_VIEW, Uri.parse(page))))
    }

    /** Hides the sheet. A download carries on, and shows its progress in Settings. */
    fun closeSheet() {
        _sheetOpen.value = false
        when (val s = _state.value) {
            is UpdateState.Failed, is UpdateState.NeedsPermission ->
                _state.value = UpdateState.Available((s as UpdateState.Found).release)
            else -> Unit
        }
    }

    private fun endSession() {
        sessionId = -1
        confirmIntent = null
    }

    private fun toast(text: String, tone: ToastTone) {
        _events.trySend(UiEvent.Message(text, tone))
    }

    private companion object {
        const val CHECK_INTERVAL_MS = 24 * 60 * 60 * 1000L
        const val AUTO_CHECK_DELAY_MS = 1_500L
    }
}
