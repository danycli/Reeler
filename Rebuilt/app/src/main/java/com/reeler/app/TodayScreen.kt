package com.reeler.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TimeSavedPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.ui.BrandMarks
import com.reeler.app.ui.BudgetTrack
import com.reeler.app.ui.Caption
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.PlatformBadge
import com.reeler.app.ui.PrimaryButton
import com.reeler.app.ui.ReelCounter
import com.reeler.app.ui.Slab
import com.reeler.app.ui.SlabTitle
import com.reeler.app.ui.StatusLamp
import com.reeler.app.ui.TextAction
import com.reeler.app.ui.rememberDeviceTilt
import com.reeler.app.ui.settleIn
import com.reeler.app.ui.theme.ReelerTokens
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The whole day at a glance: the counter, what is left of the budget, and where it went. */
@Composable
fun TodayScreen(
    state: HomeUiState,
    onTurnCountingOn: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ReelerTokens.muted,
                )
            }
            StatusLamp(
                label = when {
                    !state.countingOn -> "Counting is off"
                    state.locked -> "Limit reached"
                    else -> "Counting"
                },
                tint = if (state.countingOn && !state.locked) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }

        if (!state.countingOn) {
            Slab(Modifier.settleIn(0)) {
                SlabTitle("Turn counting on")
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Reeler can't count until you let it use Android's accessibility service. See exactly what " +
                        "it reads, then decide.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ReelerTokens.muted,
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton("Turn on", onTurnCountingOn, Modifier.fillMaxWidth())
            }
        }

        BudgetHero(state, Modifier.settleIn(1))
        PlatformBreakdown(state, Modifier.settleIn(2))

        if (state.countingOn && !state.batteryExempt) {
            Slab(Modifier.settleIn(3)) {
                SlabTitle("Keep counting reliable")
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Battery saver can stop the counter in the background. Set Reeler to unrestricted.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ReelerTokens.muted,
                )
                TextAction("Open battery settings", onRequestBatteryExemption)
            }
        }
    }
}

@Composable
private fun BudgetHero(state: HomeUiState, modifier: Modifier) {
    val remaining = (state.limit - state.count).coerceAtLeast(0)
    val saved = TimeSavedPolicy.calculateTimeSaved(
        todayCount = state.count,
        dailyLimit = state.limit,
        estimatedDailyReels = state.estimatedDailyReels,
        weeklyStats = state.weeklyStats,
    )
    val threeDigits = maxOf(state.limit, state.count) >= 100
    Slab(modifier) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(8.dp))
            ReelCounter(
                value = state.count,
                description = "${state.count} of ${state.limit} reels watched today",
                height = if (threeDigits) 136.dp else 176.dp,
                minDigits = if (threeDigits) 3 else 2,
                ink = if (state.locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                tilt = rememberDeviceTilt(),
            )
            Spacer(Modifier.height(32.dp))
            Text(
                text = when {
                    state.locked -> "That's your ${state.limit} for today"
                    remaining == 1 -> "1 reel left"
                    else -> "$remaining reels left"
                },
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    state.locked && saved.minutesSavedToday > 0 ->
                        "You kept ${ReelProjectionsPolicy.formatDurationMinutes(saved.minutesSavedToday)} " +
                            "for yourself. Feeds reopen at midnight."
                    state.locked -> "Feeds reopen at midnight. Everything else stays open."
                    else -> "${state.limit} a day, resets at midnight"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = ReelerTokens.muted,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(24.dp))
        BudgetTrack(
            count = state.count,
            limit = state.limit,
            lamp = if (state.locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun PlatformBreakdown(state: HomeUiState, modifier: Modifier) {
    val guarded = TrackedApps.all.filter { state.perApp[it] ?: true }
    Slab(modifier) {
        SlabTitle("Where they went")
        Spacer(Modifier.height(8.dp))
        guarded.forEachIndexed { index, pkg ->
            val count = state.perAppCounts[pkg] ?: 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .semantics(mergeDescendants = true) { },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlatformBadge(pkg)
                Spacer(Modifier.width(16.dp))
                Text(
                    text = BrandMarks.label(pkg),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (count > 0) MaterialTheme.colorScheme.onSurface else ReelerTokens.muted,
                )
            }
            if (index != guarded.lastIndex) Hairline(startPadding = 56.dp)
        }
        Spacer(Modifier.height(8.dp))
        Caption("A reel counts once, after it has stayed on screen for a second. Going back to one is free.")
    }
}
