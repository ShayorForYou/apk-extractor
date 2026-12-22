package com.shayor.apkextractor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shayor.apkextractor.data.AppInfo
import com.shayor.apkextractor.ui.components.AppIcon
import com.shayor.apkextractor.ui.components.IosSheet
import com.shayor.apkextractor.ui.components.PrimaryButton
import com.shayor.apkextractor.ui.components.SecondaryButton
import com.shayor.apkextractor.ui.components.rememberFileSize
import com.shayor.apkextractor.ui.components.rememberIosSheetState
import com.shayor.apkextractor.ui.theme.iosColors
import kotlinx.coroutines.launch

/** How many app icons the header shows before it says "+3". */
private const val MAX_ICONS = 5

private const val STATUS_ICON = "status"

/**
 * Before Android's own uninstall prompt: what goes, and whether a copy is saved first (an uninstalled
 * app can't be extracted any more). That is chosen in Settings; here it is only said.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UninstallSheet(
    /** The apps that will be uninstalled; all of them can be. */
    apps: List<AppInfo>,
    /** System apps in the selection, which stay. */
    skipped: Int,
    /** Packages whose installed version is already saved. */
    saved: Set<String>,
    saveLocation: String,
    /** The setting: save what isn't saved yet. */
    saveFirst: Boolean,
    onUninstall: (saveFirst: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val p = iosColors
    val sheetState = rememberIosSheetState()
    val scope = rememberCoroutineScope()
    // Slide the sheet away first, so the next prompt doesn't open over a closing sheet.
    fun close(then: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            onDismiss()
            then()
        }
    }
    val single = apps.singleOrNull()
    val allSaved = apps.all { it.packageName in saved }
    val size = rememberFileSize(apps.sumOf { it.sizeBytes })
    IosSheet(onDismiss, sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (single != null) {
                AppIcon(single.packageName, single.iconKey, 64.dp)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    apps.take(MAX_ICONS).forEach { AppIcon(it.packageName, it.iconKey, 44.dp) }
                    if (apps.size > MAX_ICONS) {
                        Text("+${apps.size - MAX_ICONS}", style = MaterialTheme.typography.titleMedium, color = p.secondaryLabel)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                when {
                    single == null -> "Uninstall ${apps.size} Apps?"
                    single.isUpdatedSystem -> "Uninstall Updates to ${single.label}?"
                    else -> "Uninstall ${single.label}?"
                },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                buildString {
                    append(
                        when {
                            single == null -> "The apps and their data will be removed"
                            single.isUpdatedSystem -> "It goes back to its factory version, and its data is removed"
                            else -> "The app and its data will be removed"
                        },
                    )
                    if (single?.isUpdatedSystem != true) append(" · $size")
                    append(".")
                    if (skipped > 0) {
                        append(if (skipped == 1) " 1 system app can't be uninstalled and stays." else " $skipped system apps can't be uninstalled and stay.")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = p.secondaryLabel,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            val safe = allSaved || saveFirst
            // The icon is part of the text, so it stays on the first line and both stay centered when it wraps.
            Text(
                buildAnnotatedString {
                    appendInlineContent(STATUS_ICON, " ")
                    append(
                        when {
                            allSaved && single != null -> "This version is already saved in History"
                            allSaved -> "These versions are already saved in History"
                            saveFirst -> "A copy is saved to $saveLocation first"
                            else -> "No copy is saved first.\nYou can change that in Settings."
                        },
                    )
                },
                inlineContent = mapOf(
                    STATUS_ICON to InlineTextContent(Placeholder(24.sp, 18.sp, PlaceholderVerticalAlign.TextCenter)) {
                        Icon(
                            if (safe) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                            contentDescription = null,
                            tint = if (safe) p.green else p.orange,
                            modifier = Modifier.fillMaxHeight().aspectRatio(1f),
                        )
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = p.secondaryLabel,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            Row {
                SecondaryButton("Cancel", onClick = { close {} }, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                PrimaryButton(
                    "Uninstall",
                    onClick = { close { onUninstall(saveFirst && !allSaved) } },
                    modifier = Modifier.weight(1f),
                    color = p.red,
                )
            }
        }
    }
}
