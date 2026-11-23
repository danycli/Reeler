package com.reeler.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeler.app.core.data.PillDisplayMode
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.ui.Caption
import com.reeler.app.ui.CircleIconButton
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.PrimaryButton
import com.reeler.app.ui.ReelerCard
import com.reeler.app.ui.ReelerSlider
import com.reeler.app.ui.SectionLabel
import com.reeler.app.ui.theme.AppTheme
import com.reeler.app.ui.theme.ReelerTextStyles
import com.reeler.app.ui.theme.ReelerTokens

@Composable
fun SettingsScreen(
    state: HomeUiState,
    onBack: () -> Unit,
    onSetLimit: (Int) -> Unit,
    onPickTheme: (AppTheme) -> Unit,
    onSetPillMode: (PillDisplayMode) -> Unit,
    onToggleCelebration: (Boolean) -> Unit,
    onToggleApp: (String, Boolean) -> Unit,
    onSetBaseline: (Int) -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        SettingsTopBar(onBack)

        LimitSection(state = state, onSetLimit = onSetLimit)

        AppearanceSection(
            state = state,
            onPickTheme = onPickTheme,
            onToggleCelebration = onToggleCelebration,
        )

        FloatingCounterSection(state = state, onSetPillMode = onSetPillMode)

        GuardedPlatformsSection(state = state, onToggleApp = onToggleApp)

        HabitBaselineSection(state = state, onSetBaseline = onSetBaseline)

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Reeler 1.0.0",
                style = ReelerTextStyles.eyebrow,
                color = ReelerTokens.muted,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Counts and settings never leave this device.",
                style = MaterialTheme.typography.labelSmall,
                color = ReelerTokens.muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SettingsTopBar(onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleIconButton(
            painter = painterResource(R.drawable.ic_back),
            contentDescription = "Back",
            onClick = onBack,
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "STRICT MODE",
                style = ReelerTextStyles.eyebrow,
                color = ReelerTokens.muted,
            )
        }
    }
}

@Composable
private fun LimitSection(state: HomeUiState, onSetLimit: (Int) -> Unit) {
    var draft by remember(state.limit) { mutableFloatStateOf(state.limit.toFloat()) }
    val maxLimit = if (state.locked) state.limit.coerceAtLeast(1) else 120
    val draftInt = draft.toInt().coerceIn(1, maxLimit)
    val changed = draftInt != state.limit

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(text = "Daily limit")
        ReelerCard {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reels allowed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ReelerTokens.muted,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = draftInt.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "per day",
                            style = MaterialTheme.typography.labelMedium,
                            color = ReelerTokens.muted,
                            modifier = Modifier.padding(bottom = 7.dp),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "USED TODAY",
                        style = ReelerTextStyles.eyebrow,
                        color = ReelerTokens.muted,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = "${state.count} of ${state.limit}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            ReelerSlider(
                value = draft.coerceIn(1f, maxLimit.toFloat()),
                valueRange = 1f..maxLimit.toFloat(),
                steps = (maxLimit - 2).coerceAtLeast(0),
                onValueChange = { draft = it },
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("1", style = MaterialTheme.typography.labelSmall, color = ReelerTokens.muted)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "$maxLimit",
                    style = MaterialTheme.typography.labelSmall,
                    color = ReelerTokens.muted,
                )
            }

            if (state.locked) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Limit reached today. Lowering is allowed; raising unlocks tomorrow.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (changed) {
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = "Save limit",
                    onClick = { onSetLimit(draftInt) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AppearanceSection(
    state: HomeUiState,
    onPickTheme: (AppTheme) -> Unit,
    onToggleCelebration: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(text = "Appearance")
        ReelerCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Theme",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = state.theme.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTheme.entries.forEach { theme ->
                    ThemeTile(
                        theme = theme,
                        selected = theme == state.theme,
                        modifier = Modifier.weight(1f),
                        onClick = { onPickTheme(theme) },
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Hairline()
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "7-day celebration",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Confetti when every tracked day stays under limit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ReelerTokens.muted,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = state.celebrationEnabled,
                    onCheckedChange = onToggleCelebration,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ThemeTile(
    theme: AppTheme,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                } else {
                    ReelerTokens.subtleFill
                },
            )
            .border(
                width = 1.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                } else {
                    ReelerTokens.hairline
                },
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color(theme.accent)),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = theme.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onSurface else ReelerTokens.muted,
            maxLines = 1,
        )
    }
}

@Composable
private fun FloatingCounterSection(state: HomeUiState, onSetPillMode: (PillDisplayMode) -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val remaining = (state.limit - state.count).coerceAtLeast(0)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(text = "Floating counter")
        ReelerCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(accent.copy(alpha = 0.12f), accent.copy(alpha = 0.02f)),
                        ),
                    )
                    .border(1.dp, ReelerTokens.hairline, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(100.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.pillDisplayMode == PillDisplayMode.REMAINING) {
                        Text(
                            text = remaining.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = accent,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "left",
                            style = MaterialTheme.typography.labelSmall,
                            color = ReelerTokens.muted,
                        )
                    } else {
                        Text(
                            text = state.count.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = accent,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "/ ${state.limit}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ReelerTokens.muted,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillModeCard(
                    title = "Count of limit",
                    detail = "${state.count} / ${state.limit}",
                    selected = state.pillDisplayMode == PillDisplayMode.FRACTION,
                    modifier = Modifier.weight(1f),
                    onClick = { onSetPillMode(PillDisplayMode.FRACTION) },
                )
                PillModeCard(
                    title = "Reels left",
                    detail = "$remaining left",
                    selected = state.pillDisplayMode == PillDisplayMode.REMAINING,
                    modifier = Modifier.weight(1f),
                    onClick = { onSetPillMode(PillDisplayMode.REMAINING) },
                )
            }
            Spacer(Modifier.height(12.dp))
            Caption("The pill only appears over short-video feeds, never on home screens.")
        }
    }
}

@Composable
private fun PillModeCard(
    title: String,
    detail: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                } else {
                    ReelerTokens.subtleFill
                },
            )
            .border(
                width = 1.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                } else {
                    ReelerTokens.hairline
                },
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = ReelerTokens.muted,
        )
    }
}

@Composable
private fun GuardedPlatformsSection(state: HomeUiState, onToggleApp: (String, Boolean) -> Unit) {
    val enabledCount = TrackedApps.all.count { state.perApp[it] ?: true }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(text = "Guarded platforms")
        ReelerCard(contentPadding = 18.dp) {
            TrackedApps.all.forEachIndexed { index, pkg ->
                val checked = state.perApp[pkg] ?: true
                val isLastActive = checked && enabledCount <= 1
                PlatformRow(
                    pkg = pkg,
                    checked = checked,
                    isLastActive = isLastActive,
                    onToggle = { next ->
                        if (!(isLastActive && !next)) {
                            onToggleApp(pkg, next)
                        }
                    },
                )
                if (index != TrackedApps.all.lastIndex) {
                    Hairline(startPadding = 48.dp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Caption("At least one platform stays guarded, so strict mode always has something to protect.")
        }
    }
}

@Composable
private fun PlatformRow(
    pkg: String,
    checked: Boolean,
    isLastActive: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val brand = brandColor(pkg)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(brand.copy(alpha = 0.12f))
                .border(1.dp, brand.copy(alpha = 0.22f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(brandIconRes(pkg)),
                contentDescription = null,
                tint = brand,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = labelFor(pkg),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = if (isLastActive) {
                    "Required — the last guarded platform"
                } else {
                    TrackedApps.normalSectionName(pkg)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isLastActive) MaterialTheme.colorScheme.error else ReelerTokens.muted,
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            ),
        )
    }
}

@Composable
private fun HabitBaselineSection(state: HomeUiState, onSetBaseline: (Int) -> Unit) {
    var baseline by remember(state.estimatedDailyReels) {
        mutableFloatStateOf(state.estimatedDailyReels.toFloat())
    }
    val baselineInt = baseline.toInt().coerceIn(5, 200)
    val changed = baselineInt != state.estimatedDailyReels

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel(text = "Habit baseline")
        ReelerCard {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reels before Reeler",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ReelerTokens.muted,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = baselineInt.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "per day",
                            style = MaterialTheme.typography.labelMedium,
                            color = ReelerTokens.muted,
                            modifier = Modifier.padding(bottom = 7.dp),
                        )
                    }
                }
            }
            ReelerSlider(
                value = baseline.coerceIn(5f, 200f),
                valueRange = 5f..200f,
                steps = 38,
                onValueChange = { baseline = it },
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("5", style = MaterialTheme.typography.labelSmall, color = ReelerTokens.muted)
                Spacer(Modifier.weight(1f))
                Text("200", style = MaterialTheme.typography.labelSmall, color = ReelerTokens.muted)
            }
            Spacer(Modifier.height(12.dp))
            Caption("Used only to estimate the time you reclaim. It never changes your limit.")
            if (changed) {
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = "Update baseline",
                    onClick = { onSetBaseline(baselineInt) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun labelFor(pkg: String): String = when (pkg) {
    TrackedApps.INSTAGRAM -> "Instagram Reels"
    TrackedApps.FACEBOOK -> "Facebook Reels"
    TrackedApps.YOUTUBE -> "YouTube Shorts"
    TrackedApps.SNAPCHAT -> "Snapchat Spotlight"
    else -> "Reeler"
}

private fun brandIconRes(pkg: String): Int = when (pkg) {
    TrackedApps.INSTAGRAM -> R.drawable.ic_brand_instagram
    TrackedApps.FACEBOOK -> R.drawable.ic_brand_facebook
    TrackedApps.YOUTUBE -> R.drawable.ic_brand_youtube
    TrackedApps.SNAPCHAT -> R.drawable.ic_brand_snapchat
    else -> R.drawable.ic_settings
}

/** Official brand colours, toned for a dark surface. */
private fun brandColor(pkg: String): Color = when (pkg) {
    TrackedApps.INSTAGRAM -> Color(0xFFFF3D82)
    TrackedApps.FACEBOOK -> Color(0xFF4B8CFF)
    TrackedApps.YOUTUBE -> Color(0xFFFF4A4A)
    TrackedApps.SNAPCHAT -> Color(0xFFFFE420)
    else -> Color(0xFFB69CFF)
}

