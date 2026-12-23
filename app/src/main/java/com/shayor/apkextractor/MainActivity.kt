package com.shayor.apkextractor

import android.app.UiModeManager
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shayor.apkextractor.data.SettingsRepository
import com.shayor.apkextractor.data.ThemeMode
import com.shayor.apkextractor.ui.ApkExtractorApp
import com.shayor.apkextractor.ui.InstallViewModel
import com.shayor.apkextractor.ui.MainViewModel
import com.shayor.apkextractor.ui.Shortcut
import com.shayor.apkextractor.ui.theme.ApkExtractorTheme
import com.shayor.apkextractor.ui.theme.DarkWindowBackground
import com.shayor.apkextractor.ui.theme.LightWindowBackground

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()
    private val installVm: InstallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val settingsRepo = SettingsRepository.get(this)

        // Paint the window in the chosen theme before the first Compose frame (no flash).
        val initial = settingsRepo.settings.value
        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val startDark = when (initial.themeMode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        val windowColor = when {
            startDark && initial.pureBlack -> Color.BLACK
            startDark -> DarkWindowBackground.toArgb()
            else -> LightWindowBackground.toArgb()
        }
        window.setBackgroundDrawable(ColorDrawable(windowColor))

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        useFullRefreshRate()

        holdSplashUntilReady()

        // Opened or shared from another app: go straight to the installer. Not on recreation,
        // so the same file isn't offered again after e.g. a configuration change.
        if (savedInstanceState == null) handleIncoming(intent)

        // No custom splash exit animation on purpose: the system's own exit runs in the system
        // process, so it stays smooth even while the app draws its first full frame.

        setContent {
            val settings by settingsRepo.settings.collectAsStateWithLifecycle()
            val dark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Status/navigation bar icons follow the app theme, not the system one. Both bars are
            // fully transparent: content scrolls beneath them and the floating glass tab bar.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false
                onDispose {}
            }

            ApkExtractorTheme(
                darkTheme = dark,
                pureBlack = settings.pureBlack,
                accent = settings.accent?.let { androidx.compose.ui.graphics.Color(it) },
                accentSecond = settings.accentSecond?.let { androidx.compose.ui.graphics.Color(it) },
            ) {
                ApkExtractorApp(vm)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Tell the system the app's own theme, so the next launch's splash matches it (otherwise it
        // follows the device setting and flashes the wrong colours). Only once out of sight: it sets
        // off a configuration change, which would make the switch to the new theme hitch.
        applyAppNightMode(SettingsRepository.get(this).settings.value.themeMode)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncoming(intent)
    }

    private fun handleIncoming(intent: Intent?) {
        Shortcut.of(intent?.action)?.let { vm.onShortcut(it); return }
        val uris = incomingUris(intent ?: return)
        if (uris.isNotEmpty()) installVm.openShared(uris)
    }

    /** The files in a VIEW / SEND / SEND_MULTIPLE intent. */
    @Suppress("DEPRECATION")
    private fun incomingUris(intent: Intent): List<Uri> = when (intent.action) {
        Intent.ACTION_VIEW -> listOfNotNull(intent.data)
        Intent.ACTION_SEND -> listOfNotNull(
            if (Build.VERSION.SDK_INT >= 33) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            } ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri,
        )
        Intent.ACTION_SEND_MULTIPLE -> (
            if (Build.VERSION.SDK_INT >= 33) {
                intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
            }
            )?.filterNotNull()?.takeIf { it.isNotEmpty() }
            ?: intent.clipData?.let { clip -> (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri } }.orEmpty()
        else -> emptyList()
    }

    /**
     * Holds the first frame (and so the splash) until the app list and its first icons are
     * ready, so the home screen appears complete. Capped so a slow device never waits long.
     */
    private fun holdSplashUntilReady() {
        val content = findViewById<View>(android.R.id.content)
        val start = SystemClock.uptimeMillis()
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    val ready = vm.ready.value || SystemClock.uptimeMillis() - start > SPLASH_MAX_HOLD_MS
                    if (ready) content.viewTreeObserver.removeOnPreDrawListener(this)
                    return ready
                }
            },
        )
    }

    /**
     * Asks for the display's fastest mode at the current resolution: some phones hold apps at 60 Hz
     * unless they do. The system still slows down when nothing moves, and in battery saver.
     */
    private fun useFullRefreshRate() {
        @Suppress("DEPRECATION")
        val display = (if (Build.VERSION.SDK_INT >= 30) display else windowManager.defaultDisplay) ?: return
        val current = display.mode
        val fastest = display.supportedModes
            .filter { it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight }
            .maxByOrNull { it.refreshRate } ?: return
        if (fastest.refreshRate > 61f) {
            window.attributes = window.attributes.apply { preferredDisplayModeId = fastest.modeId }
        }
        // Android 15+ may otherwise run small or slow animations below the display's full rate.
        if (Build.VERSION.SDK_INT >= 35) window.isFrameRatePowerSavingsBalanced = false
    }

    /**
     * Only calls the system when the theme actually changed: setting it triggers a
     * configuration change, which would cost a full recomposition during startup.
     */
    private fun applyAppNightMode(mode: ThemeMode) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val prefs = getSharedPreferences("ui", MODE_PRIVATE)
        if (prefs.getString(KEY_APPLIED_NIGHT_MODE, null) == mode.name) return
        val uiMode = getSystemService(UiModeManager::class.java) ?: return
        prefs.edit().putString(KEY_APPLIED_NIGHT_MODE, mode.name).apply()
        uiMode.setApplicationNightMode(
            when (mode) {
                ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
                ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
            },
        )
    }

    private companion object {
        const val KEY_APPLIED_NIGHT_MODE = "applied_night_mode"
        const val SPLASH_MAX_HOLD_MS = 1_500L
    }
}
