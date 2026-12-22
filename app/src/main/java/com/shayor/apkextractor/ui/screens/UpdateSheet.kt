package com.shayor.apkextractor.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shayor.apkextractor.BuildConfig
import com.shayor.apkextractor.data.NoteLine
import com.shayor.apkextractor.data.parseReleaseNotes
import com.shayor.apkextractor.ui.UpdateState
import com.shayor.apkextractor.ui.UpdateViewModel
import com.shayor.apkextractor.ui.components.AppLogo
import com.shayor.apkextractor.ui.components.CloseButton
import com.shayor.apkextractor.ui.components.InsetGroup
import com.shayor.apkextractor.ui.components.IosSheet
import com.shayor.apkextractor.ui.components.PrimaryButton
import com.shayor.apkextractor.ui.components.SecondaryButton
import com.shayor.apkextractor.ui.components.SectionHeader
import com.shayor.apkextractor.ui.components.rememberFileSize
import com.shayor.apkextractor.ui.components.rememberIosSheetState
import com.shayor.apkextractor.ui.theme.iosColors
import kotlinx.coroutines.launch

/**
 * A new version of APK Extractor: what's new, and one button that downloads and installs it. The
 * status line and the buttons keep their height in every state, so the sheet never resizes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSheet(vm: UpdateViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val found = state as? UpdateState.Found ?: return
    val release = found.release
    val p = iosColors
    val sheetState = rememberIosSheetState()
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { sheetState.hide() }.invokeOnCompletion { vm.closeSheet() } }

    IosSheet(vm::closeSheet, sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogo(size = 56.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Update Available", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(2.dp))
                    val size = rememberFileSize(release.sizeBytes)
                    Text(
                        buildAnnotatedString {
                            append("v${BuildConfig.VERSION_NAME}  →  ")
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) {
                                append("v${release.version}")
                            }
                            if (release.sizeBytes > 0) append("  ·  $size")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryLabel,
                        maxLines = 1,
                    )
                }
                CloseButton(close)
            }

            val notes = remember(release.notes) { parseReleaseNotes(release.notes) }
            if (notes.isNotEmpty()) {
                SectionHeader("Release notes", top = 18.dp)
                InsetGroup {
                    Column(
                        Modifier
                            .heightIn(max = 300.dp)
                            .sheetScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        notes.forEachIndexed { i, line -> Note(line, first = i == 0) }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                when (found) {
                    is UpdateState.Available -> "Your settings and history stay as they are."
                    is UpdateState.Downloading -> "You can close this. The download carries on."
                    is UpdateState.NeedsPermission -> "Allow APK Extractor to install apps, then come back."
                    is UpdateState.Installing ->
                        if (found.waitingForUser) "Confirm it in Android's prompt." else "The app closes to finish. Open it again after."
                    is UpdateState.Failed -> found.message
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (found is UpdateState.Failed) p.orange else p.tertiaryLabel,
                minLines = 2,
                maxLines = 2,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth()) {
                val left = Modifier.weight(0.7f)
                val right = Modifier.weight(1f)
                val gap = Modifier.width(10.dp)
                when (found) {
                    is UpdateState.Available -> {
                        SecondaryButton("Later", onClick = close, modifier = left)
                        Spacer(gap)
                        PrimaryButton("Update", onClick = vm::update, modifier = right)
                    }
                    is UpdateState.Downloading -> {
                        SecondaryButton("Cancel", onClick = vm::cancel, modifier = left)
                        Spacer(gap)
                        ProgressPill(found.progress, "${(found.progress * 100).toInt()}%", right)
                    }
                    is UpdateState.NeedsPermission -> {
                        SecondaryButton("Later", onClick = close, modifier = left)
                        Spacer(gap)
                        PrimaryButton("Allow Installs", onClick = vm::allowInstalls, modifier = right)
                    }
                    is UpdateState.Installing -> if (found.waitingForUser) {
                        SecondaryButton("Cancel", onClick = vm::cancel, modifier = left)
                        Spacer(gap)
                        PrimaryButton("Confirm", onClick = vm::showPromptAgain, modifier = right)
                    } else {
                        ProgressPill(1f, "Installing…", right)
                    }
                    is UpdateState.Failed -> {
                        SecondaryButton("Website", onClick = vm::openPage, modifier = left)
                        Spacer(gap)
                        PrimaryButton("Try Again", onClick = vm::update, modifier = right)
                    }
                }
            }
        }
    }
}

/** The Update button while it works: an accent tint that fills up. The fill moves in the draw phase only. */
@Composable
private fun ProgressPill(progress: Float, label: String, modifier: Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val fill = animateFloatAsState(progress, spring(dampingRatio = 1f, stiffness = 200f), label = "download")
    val dark = iosColors.dark
    Box(
        modifier
            .height(50.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = if (dark) 0.16f else 0.10f))
            .drawBehind { drawRect(accent.copy(alpha = if (dark) 0.34f else 0.24f), size = Size(size.width * fill.value, size.height)) },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), color = accent, maxLines = 1)
    }
}

@Composable
private fun Note(line: NoteLine, first: Boolean) {
    val p = iosColors
    val text = remember(line, p) {
        buildAnnotatedString {
            for ((piece, bold) in line.spans) {
                if (bold) withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = p.label)) { append(piece) } else append(piece)
            }
        }
    }
    when (line.kind) {
        NoteLine.Kind.Heading -> Text(
            text,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(top = if (first) 0.dp else 14.dp, bottom = 4.dp),
        )
        NoteLine.Kind.Text -> Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = p.secondaryLabel,
            modifier = Modifier.padding(top = if (first) 0.dp else 4.dp),
        )
        NoteLine.Kind.Bullet -> Row(Modifier.padding(top = if (first) 0.dp else 6.dp)) {
            Box(
                Modifier
                    .padding(top = 6.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
            Spacer(Modifier.width(10.dp))
            Text(text, style = MaterialTheme.typography.bodySmall, color = p.secondaryLabel)
        }
    }
}
