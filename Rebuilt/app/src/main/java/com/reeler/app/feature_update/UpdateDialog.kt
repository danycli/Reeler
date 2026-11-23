package com.reeler.app.feature_update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.reeler.app.core.update.UpdateInfo
import com.reeler.app.core.update.UpdateStep
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.PrimaryButton
import com.reeler.app.ui.ReelerCard
import com.reeler.app.ui.theme.ReelerTextStyles
import com.reeler.app.ui.theme.ReelerTokens

/**
 * "A new version is available" card: version, up to four release-note bullets, download progress
 * and the install action. Mirrors the desktop UpdateNoticeWindow.
 */
@Composable
fun UpdateDialog(
    update: UpdateInfo,
    step: UpdateStep,
    percent: Int,
    statusMessage: String?,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    onOpenReleaseNotes: () -> Unit,
    installInApp: Boolean = true,
) {
    val busy = step == UpdateStep.DOWNLOADING || step == UpdateStep.INSTALLING
    Dialog(
        onDismissRequest = { if (!busy) onLater() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = !busy),
    ) {
        Box(modifier = Modifier.padding(horizontal = 22.dp)) {
            ReelerCard(contentPadding = 22.dp) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = "UPDATE AVAILABLE",
                        style = ReelerTextStyles.eyebrow,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Reeler ${update.version}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "A new version of Reeler is ready to install.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ReelerTokens.muted,
                    )

                    Spacer(Modifier.height(16.dp))
                    Hairline()
                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = "WHAT'S NEW",
                        style = ReelerTextStyles.eyebrow,
                        color = ReelerTokens.muted,
                    )
                    Spacer(Modifier.height(10.dp))
                    update.summary.forEach { line ->
                        Row(
                            modifier = Modifier.padding(bottom = 8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                Modifier
                                    .padding(top = 6.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                            Spacer(Modifier.size(9.dp))
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    if (busy) {
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { if (step == UpdateStep.INSTALLING) 1f else percent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = ReelerTokens.subtleFill,
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    statusMessage?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (step == UpdateStep.FAILED) {
                                MaterialTheme.colorScheme.error
                            } else {
                                ReelerTokens.muted
                            },
                            textAlign = TextAlign.Start,
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(
                        text = when {
                            !installInApp -> "Open release page"
                            step == UpdateStep.DOWNLOADING -> "Downloading…"
                            step == UpdateStep.INSTALLING -> "Installing…"
                            else -> "Update now"
                        },
                        onClick = onUpdate,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        TextButton(onClick = onOpenReleaseNotes, enabled = !busy) {
                            Text(
                                text = "Release notes",
                                style = MaterialTheme.typography.labelMedium,
                                color = ReelerTokens.muted,
                            )
                        }
                        Spacer(Modifier.size(4.dp))
                        TextButton(onClick = onLater, enabled = !busy) {
                            Text(
                                text = "Later",
                                style = MaterialTheme.typography.labelMedium,
                                color = ReelerTokens.muted,
                            )
                        }
                    }
                }
            }
        }
    }
}
