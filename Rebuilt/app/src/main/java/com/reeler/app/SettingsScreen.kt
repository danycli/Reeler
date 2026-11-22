package com.reeler.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.reeler.app.core.data.PillDisplayMode
import com.reeler.app.core.domain.ReelProblemOptions
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.ui.theme.AppTheme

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
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Spacer(Modifier.size(12.dp))
            Column {
                Text(
                    "Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    "Strict limits, display and guarded platforms",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        StrictLimitSection(state, onSetLimit)
        AppearanceSection(state, onPickTheme, onSetPillMode, onToggleCelebration)
        GuardedPlatformsSection(state, onToggleApp)
        HabitBaselineSection(state, onSetBaseline)
    }
}

@Composable
private fun StrictLimitSection(state: HomeUiState, onSetLimit: (Int) -> Unit) {
    var draft by remember(state.limit) { mutableFloatStateOf(state.limit.toFloat()) }
    val maxLimit = if (state.locked) state.limit.coerceAtLeast(1) else 120
    val draftInt = draft.toInt().coerceIn(1, maxLimit)
    SettingsCard(title = "Strict daily limit") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Maximum reels per day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "Weekly goal ceiling: ${draftInt * 7} reels",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "$draftInt",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = draft.coerceIn(1f, maxLimit.toFloat()),
            onValueChange = { draft = it },
            valueRange = 1f..maxLimit.toFloat(),
            steps = (maxLimit - 2).coerceAtLeast(0),
        )
        if (state.locked) {
            Text(
                "You hit ${state.count} reels today. Raising your limit is blocked until tomorrow; you may still lower it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        } else {
            Text(
                "Used ${state.count} of ${state.limit} reels today. Strict mode blocks +5 reels, breaks, and same-day resets.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onSetLimit(draftInt) },
            enabled = draftInt != state.limit,
        ) {
            Text("Save daily limit")
        }
    }
}

@Composable
private fun AppearanceSection(
    state: HomeUiState,
    onPickTheme: (AppTheme) -> Unit,
    onSetPillMode: (PillDisplayMode) -> Unit,
    onToggleCelebration: (Boolean) -> Unit,
) {
    SettingsCard(title = "Appearance & display") {
        Text("Theme palette", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Applied across the dashboard, charts, widget and floating counter.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTheme.entries.forEach { theme ->
                val selected = theme == state.theme
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(theme.accent))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                shape = CircleShape,
                            )
                            .clickable { onPickTheme(theme) },
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        theme.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Floating counter format", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(
            "Choose what the pill shows while you scroll Reels, Shorts or Spotlight.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillModeChoice(
                label = "Watched / Limit",
                detail = "${state.count} / ${state.limit}",
                selected = state.pillDisplayMode == PillDisplayMode.FRACTION,
                modifier = Modifier.weight(1f),
                onClick = { onSetPillMode(PillDisplayMode.FRACTION) },
            )
            PillModeChoice(
                label = "Reels left",
                detail = "${(state.limit - state.count).coerceAtLeast(0)} left",
                selected = state.pillDisplayMode == PillDisplayMode.REMAINING,
                modifier = Modifier.weight(1f),
                onClick = { onSetPillMode(PillDisplayMode.REMAINING) },
            )
        }

        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("7-day streak confetti", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Celebrate when all 7 days stay under your limit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.celebrationEnabled, onCheckedChange = onToggleCelebration)
        }
    }
}

@Composable
private fun GuardedPlatformsSection(state: HomeUiState, onToggleApp: (String, Boolean) -> Unit) {
    val enabledCount = TrackedApps.all.count { state.perApp[it] ?: true }
    SettingsCard(title = "Guarded short-video platforms") {
        Text(
            "Short-video feeds are counted and locked at your daily cap. Normal feeds, messaging and search always stay open. At least one platform must remain active.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        TrackedApps.all.forEach { pkg ->
            val checked = state.perApp[pkg] ?: true
            val lastActive = checked && enabledCount <= 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        labelFor(pkg),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "${TrackedApps.normalSectionName(pkg)} stays open" +
                            if (lastActive) " · Required minimum 1 active" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = checked,
                    onCheckedChange = { next ->
                        if (!(lastActive && !next)) {
                            onToggleApp(pkg, next)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun HabitBaselineSection(state: HomeUiState, onSetBaseline: (Int) -> Unit) {
    var baseline by remember(state.estimatedDailyReels) {
        mutableFloatStateOf(state.estimatedDailyReels.toFloat())
    }
    val baselineInt = baseline.toInt().coerceIn(5, 200)
    val baselineProj = ReelProjectionsPolicy.calculate(baselineInt)
    val limitProj = ReelProjectionsPolicy.calculate(state.limit)
    val reclaimed = (baselineProj.yearlyHours - limitProj.yearlyHours).coerceAtLeast(0.0)

    SettingsCard(title = "Habit baseline & strict commitment") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Prior daily reel habit", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    "Benchmarks time saved against your strict cap.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "$baselineInt/day",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = baseline.coerceIn(5f, 200f),
            onValueChange = { baseline = it },
            valueRange = 5f..200f,
            steps = 38,
        )
        Text(
            "At ${state.limit}/day instead of $baselineInt/day you reclaim roughly $reclaimed hrs/year.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { onSetBaseline(baselineInt) },
            enabled = baselineInt != state.estimatedDailyReels,
        ) {
            Text("Update baseline")
        }

        Spacer(Modifier.height(18.dp))
        Text("Strict guardrails locked on", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        listOf(
            "No +5 extra reels or grace extensions",
            "No service shutoff or same-day counter reset",
            "Normal messaging, home feeds and search stay open at the limit",
        ).forEach { line ->
            Text("· $line", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        val focus = ReelProblemOptions.all.filter { it.id in state.problems }
        if (focus.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text("Your focus reminders", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            focus.forEach { item ->
                Text(
                    "${item.title} — ${item.detail}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PillModeChoice(
    label: String,
    detail: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            detail,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun labelFor(pkg: String): String = when (pkg) {
    TrackedApps.INSTAGRAM -> "Instagram Reels"
    TrackedApps.FACEBOOK -> "Facebook Reels"
    TrackedApps.YOUTUBE -> "YouTube Shorts"
    TrackedApps.SNAPCHAT -> "Snapchat Spotlight"
    else -> "Reeler"
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
