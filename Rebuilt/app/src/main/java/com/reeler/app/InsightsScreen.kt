package com.reeler.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TimeSavedPolicy
import com.reeler.app.core.domain.WeeklyGoalPolicy
import com.reeler.app.ui.Caption
import com.reeler.app.ui.FigureRow
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.PrismBar
import com.reeler.app.ui.PrismChart
import com.reeler.app.ui.SegmentedControl
import com.reeler.app.ui.Slab
import com.reeler.app.ui.SlabTitle
import com.reeler.app.ui.settleIn
import com.reeler.app.ui.theme.ReelerTokens
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private const val TAB_DAILY = 0

@Composable
fun InsightsScreen(state: HomeUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = "Insights",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            val tracked = state.weeklyStats.days.size
            Text(
                text = if (tracked < 7) "Day $tracked of your first week" else "The last 7 days",
                style = MaterialTheme.typography.bodyMedium,
                color = ReelerTokens.muted,
            )
        }
        TrendSlab(state, Modifier.settleIn(0))
        ReclaimedSlab(state, Modifier.settleIn(1))
    }
}

@Composable
private fun TrendSlab(state: HomeUiState, modifier: Modifier) {
    val days = state.weeklyStats.days
    var tab by rememberSaveable { mutableIntStateOf(TAB_DAILY) }
    var selectedIndex by rememberSaveable(days.size) { mutableIntStateOf(days.lastIndex.coerceAtLeast(0)) }
    val goal = WeeklyGoalPolicy.calculateWeeklyGoalProgress(state.weeklyStats, state.limit)
    val selected = days.getOrNull(selectedIndex)

    Slab(modifier) {
        SegmentedControl(listOf("Each day", "Running total"), tab, onSelect = { tab = it })
        Spacer(Modifier.height(24.dp))

        if (tab == TAB_DAILY) {
            val count = selected?.count ?: 0
            val limit = selected?.limit ?: state.limit
            ChartHeading(
                title = selected?.date?.let(::dayTitle) ?: "Today",
                value = if (count == 1) "1 reel" else "$count reels",
                detail = if (count >= limit) "Limit of $limit reached" else "${limit - count} under the limit of $limit",
                alert = count >= limit,
            )
        } else {
            val day = goal.days.getOrNull(selectedIndex)
            ChartHeading(
                title = selected?.date?.let { "Up to ${dayTitle(it).lowercaseIfRelative()}" } ?: "This week",
                value = "${day?.cumulativeCount ?: 0} reels",
                detail = if (day == null || day.onTrack) {
                    "On pace for ${goal.weeklyGoal}"
                } else {
                    "${day.cumulativeCount - day.targetPace} over pace for ${goal.weeklyGoal}"
                },
                alert = day?.onTrack == false,
            )
        }
        Spacer(Modifier.height(16.dp))

        key(tab) {
            PrismChart(
                bars = if (tab == TAB_DAILY) {
                    days.map {
                        PrismBar(
                            label = shortDay(it.date),
                            value = it.count,
                            overLimit = it.count >= (it.limit ?: state.limit),
                            description = "${dayTitle(it.date)}, ${it.count} reels",
                        )
                    }
                } else {
                    goal.days.map {
                        PrismBar(
                            label = shortDay(it.date),
                            value = it.cumulativeCount,
                            overLimit = !it.onTrack,
                            description = "Up to ${dayTitle(it.date)}, ${it.cumulativeCount} reels",
                        )
                    }
                },
                threshold = if (tab == TAB_DAILY) state.limit else goal.weeklyGoal,
                selectedIndex = selectedIndex,
                onSelect = { selectedIndex = it },
            )
        }
        Spacer(Modifier.height(12.dp))
        Caption(
            if (tab == TAB_DAILY) {
                "The dashed pane is today's limit, ${state.limit}. Tap a day to read it."
            } else {
                "The dashed pane is ${goal.weeklyGoal}, your limit across the days tracked."
            },
        )
        Spacer(Modifier.height(16.dp))
        Hairline()
        FigureRow("Average a day", state.averagePerDay.round1())
        Hairline()
        FigureRow("Days under your limit", "${state.daysUnderLimit} of ${days.size}")
        if (days.size >= 2) {
            Hairline()
            FigureRow("Yesterday", state.yesterday.toString())
        }
    }
}

@Composable
private fun ChartHeading(title: String, value: String, detail: String, alert: Boolean) {
    Row(verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = ReelerTokens.muted)
            Text(value, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
        }
        Text(
            text = detail,
            style = MaterialTheme.typography.labelMedium,
            color = if (alert) MaterialTheme.colorScheme.error else ReelerTokens.muted,
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}

@Composable
private fun ReclaimedSlab(state: HomeUiState, modifier: Modifier) {
    val saved = TimeSavedPolicy.calculateTimeSaved(
        todayCount = state.count,
        dailyLimit = state.limit,
        estimatedDailyReels = state.estimatedDailyReels,
        weeklyStats = state.weeklyStats,
    )
    Slab(modifier) {
        SlabTitle("Time reclaimed")
        Spacer(Modifier.height(8.dp))
        if (state.weeklyStats.total == 0) {
            Text(
                text = "Reeler starts measuring with the first reel it counts. Nothing is estimated before that.",
                style = MaterialTheme.typography.bodyMedium,
                color = ReelerTokens.muted,
            )
            return@Slab
        }
        FigureRow(
            "Today",
            ReelProjectionsPolicy.formatDurationMinutes(saved.minutesSavedToday),
            "${saved.reelsAvoidedToday} reels skipped",
        )
        Hairline()
        FigureRow(
            "Last 7 days",
            ReelProjectionsPolicy.formatDurationMinutes(saved.minutesSavedWeek),
            "${saved.reelsAvoidedWeek} reels skipped",
        )
        Hairline()
        FigureRow("A year at ${state.limit} a day", "${saved.projectedHoursSavedPerYear} hrs")
        Spacer(Modifier.height(8.dp))
        Caption("Compared with your old habit of ${saved.baselineDaily} a day, at about 40 seconds a reel.")
    }
}

private fun dayTitle(date: LocalDate): String {
    val today = LocalDate.now()
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(DateTimeFormatter.ofPattern("EEEE d MMM", Locale.getDefault()))
    }
}

private fun String.lowercaseIfRelative(): String =
    if (this == "Today" || this == "Yesterday") lowercase() else this

private fun shortDay(date: LocalDate): String =
    date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())

private fun Double.round1(): String = (Math.round(this * 10.0) / 10.0).toString()
