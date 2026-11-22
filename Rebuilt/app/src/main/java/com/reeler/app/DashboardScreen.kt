package com.reeler.app

import android.animation.ValueAnimator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.core.domain.TimeSavedPolicy
import com.reeler.app.core.domain.WeeklyGoalPolicy
import com.reeler.app.core.domain.WeeklyStatistics
import com.reeler.app.core.domain.WeeklyStatisticsDay
import com.reeler.app.ui.theme.AppTheme
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun DashboardScreen(
    state: HomeUiState,
    celebrate: Boolean,
    onOpenSettings: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onAllowOverlay: () -> Unit,
    onDismissCelebration: () -> Unit,
) {
    var selectedIndex by remember {
        mutableIntStateOf((state.weeklyStats.days.lastIndex).coerceAtLeast(0))
    }
    LaunchedEffect(state.weeklyStats.days.size) {
        if (state.weeklyStats.days.isEmpty()) {
            selectedIndex = 0
        } else {
            selectedIndex = selectedIndex.coerceIn(0, state.weeklyStats.days.lastIndex)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            DashboardHeader(state = state, onOpenSettings = onOpenSettings)

            if (!state.countingOn) {
                InfoPrompt(
                    title = "Counting is off",
                    body = "Turn on the accessibility service so Reeler can count reels in short-video sections.",
                    cta = "Enable counting",
                    onClick = onOpenAccessibility,
                )
            }
            if (!state.overlayAllowed) {
                InfoPrompt(
                    title = "Floating counter",
                    body = "Allow the floating pill to see today's count over Reels, Shorts and Spotlight.",
                    cta = "Allow floating counter",
                    onClick = onAllowOverlay,
                )
            }

            TodayHeroCard(state)

            TimeSavedCard(state)

            DailyActivityChart(
                statistics = state.weeklyStats,
                dailyLimit = state.limit,
                selectedIndex = selectedIndex,
                onSelect = { selectedIndex = it },
            )

            WeeklyGoalBarChart(
                statistics = state.weeklyStats,
                dailyLimit = state.limit,
                selectedIndex = selectedIndex,
                onSelect = { selectedIndex = it },
            )

            Text(
                text = "Reeler 1.0.0",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (celebrate) {
            StreakCelebration(theme = state.theme, onDone = onDismissCelebration)
        }
    }
}

@Composable
private fun DashboardHeader(state: HomeUiState, onOpenSettings: () -> Unit) {
    val subtitle = "Strict guard · ${state.count} / ${state.limit} today · ${state.estimatedDailyReels}/d baseline"
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Reeler",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onOpenSettings) {
            Icon(
                painter = painterResource(R.drawable.ic_settings),
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun InfoPrompt(title: String, body: String, cta: String, onClick: () -> Unit) {
    SectionCard(title = title) {
        Text(
            body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Button(onClick = onClick) { Text(cta) }
    }
}

@Composable
private fun TodayHeroCard(state: HomeUiState) {
    val progress = if (state.limit > 0) {
        (state.count.toFloat() / state.limit).coerceIn(0f, 1f)
    } else {
        0f
    }
    val remaining = (state.limit - state.count).coerceAtLeast(0)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = state.count.toString(),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "/ ${state.limit}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }
            Text(
                text = if (state.locked) {
                    "Strict daily limit reached — short video feeds locked until tomorrow"
                } else {
                    "reels watched today under strict guard"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (state.locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (state.locked) "Locked until tomorrow" else "$remaining remaining today",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (state.locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "7d avg ${state.averagePerDay.round1()}/d",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TimeSavedCard(state: HomeUiState) {
    val saved = TimeSavedPolicy.calculateTimeSaved(
        todayCount = state.count,
        dailyLimit = state.limit,
        estimatedDailyReels = state.estimatedDailyReels,
        weeklyStats = state.weeklyStats,
    )
    val focusDetail = if (saved.focusBlocksToday > 0) {
        " — plus ${saved.focusBlocksToday} deep-focus block${if (saved.focusBlocksToday == 1) "" else "s"} banked today"
    } else {
        ""
    }
    SectionCard(title = "Time saved") {
        Text(
            text = "Reclaimed vs. your ${saved.baselineDaily}/day habit baseline (~40s per reel)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeStat("Today", ReelProjectionsPolicy.formatDurationMinutes(saved.minutesSavedToday), "${saved.reelsAvoidedToday} skipped", Modifier.weight(1f))
            TimeStat("7-day", ReelProjectionsPolicy.formatDurationMinutes(saved.minutesSavedWeek), "${saved.reelsAvoidedWeek} skipped", Modifier.weight(1f))
            TimeStat("Yearly", "${saved.projectedHoursSavedPerYear} hrs", "at ${state.limit}/day", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(
                text = if (saved.minutesSavedWeek > 0 || saved.minutesSavedToday > 0) {
                    "Concrete gain: your 7-day reclaimed time covers ~${saved.pagesReadableWeek} pages of reading " +
                        "or ${saved.workoutsWeek} workouts$focusDetail."
                } else {
                    "Stay below your ${saved.baselineDaily}/day baseline to bank reclaimed focus minutes today."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun TimeStat(label: String, value: String, sub: String, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun DailyActivityChart(
    statistics: WeeklyStatistics,
    dailyLimit: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val days = statistics.days
    val values = days.map { it.count }
    val scale = WeeklyGoalPolicy.computeChartScale(values, dailyLimit)
    val yesterday = days.getOrNull(days.size - 2)?.count ?: 0
    val avg = if (days.isNotEmpty()) statistics.total.toDouble() / days.size else 0.0
    val selected = days.getOrNull(selectedIndex)

    SectionCard(title = "Daily activity vs. limit") {
        Text(
            "Reels per day against your strict daily cap of $dailyLimit",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        ChartLegend(
            items = listOf(
                LegendItem("Under limit", MaterialTheme.colorScheme.primary),
                LegendItem("At/over limit", MaterialTheme.colorScheme.error),
            ),
            dashedLabel = "Daily limit",
            dashedColor = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(10.dp))
        ChartBody(
            values = values,
            yMax = scale.maxScale,
            yMid = scale.midScale,
            weekdayLabels = days.weekdayLabels(),
            threshold = dailyLimit,
            thresholdColor = MaterialTheme.colorScheme.secondary,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            barColors = values.map { v ->
                if (v >= dailyLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            },
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            SummaryStat("Yesterday", yesterday.toString())
            SummaryStat("Avg/d", avg.round1().toString())
            SummaryStat("Under limit", "${statistics.daysUnderLimit}/${days.size}")
        }
        if (selected != null) {
            Spacer(Modifier.height(10.dp))
            SelectedDayInspector(
                date = selected.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                primary = "${selected.count} reels",
                delta = capDelta(selected.count, dailyLimit),
            )
        }
    }
}

@Composable
private fun WeeklyGoalBarChart(
    statistics: WeeklyStatistics,
    dailyLimit: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val progress = WeeklyGoalPolicy.calculateWeeklyGoalProgress(statistics, dailyLimit)
    val values = progress.days.map { it.cumulativeCount }
    val scale = WeeklyGoalPolicy.computeChartScale(values, progress.weeklyGoal)
    val selected = progress.days.getOrNull(selectedIndex)

    SectionCard(title = "Weekly goal progress") {
        Text(
            "Cumulative trend toward your ${progress.weeklyGoal}-reel weekly ceiling ($dailyLimit/day)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        ChartLegend(
            items = listOf(
                LegendItem("On pace", MaterialTheme.colorScheme.primary),
                LegendItem("Above pace", MaterialTheme.colorScheme.error),
            ),
            dashedLabel = "Weekly goal",
            dashedColor = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(10.dp))
        ChartBody(
            values = values,
            yMax = scale.maxScale,
            yMid = scale.midScale,
            weekdayLabels = progress.days.map { it.date.weekdayShort() },
            threshold = progress.weeklyGoal,
            thresholdColor = MaterialTheme.colorScheme.secondary,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            barColors = progress.days.map { d ->
                if (!d.onTrack || d.cumulativeCount > progress.weeklyGoal) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            },
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${progress.totalCount} / ${progress.weeklyGoal}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                if (progress.remainingBudget >= 0) "${progress.remainingBudget} under goal" else "${-progress.remainingBudget} over goal",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (progress.onTrackForWeek) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${progress.goalUsedPct}% of budget",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (selected != null) {
            Spacer(Modifier.height(10.dp))
            SelectedDayInspector(
                date = selected.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                primary = "cumulative ${selected.cumulativeCount}",
                delta = if (selected.onTrack) {
                    "on pace (${selected.cumulativeCount}/${selected.targetPace})"
                } else {
                    "above pace (${selected.cumulativeCount}/${selected.targetPace})"
                },
                deltaIsError = !selected.onTrack,
            )
        }
    }
}

@Composable
private fun ChartBody(
    values: List<Int>,
    yMax: Int,
    yMid: Int,
    weekdayLabels: List<String>,
    threshold: Int,
    thresholdColor: Color,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    barColors: List<Color>,
) {
    val gridColor = MaterialTheme.colorScheme.outline
    val highlight = MaterialTheme.colorScheme.primaryContainer
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(9f, 7f)) }

    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.width(34.dp).height(150.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End,
        ) {
            Text(yMax.toString(), style = MaterialTheme.typography.labelSmall, color = labelColor)
            Text(yMid.toString(), style = MaterialTheme.typography.labelSmall, color = labelColor)
            Text("0", style = MaterialTheme.typography.labelSmall, color = labelColor)
        }
        Spacer(Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .pointerInput(values) {
                        detectTapGestures { offset ->
                            if (values.isNotEmpty() && size.width > 0) {
                                val slot = size.width.toFloat() / values.size
                                val index = (offset.x / slot).toInt().coerceIn(0, values.lastIndex)
                                onSelect(index)
                            }
                        }
                    },
            ) {
                val w = size.width
                val h = size.height
                if (values.isEmpty()) return@Canvas
                val slot = w / values.size
                val barW = slot * 0.5f
                val grid = gridColor.copy(alpha = 0.45f)

                // Horizontal dashed gridlines at max, mid and baseline.
                drawLine(grid, Offset(0f, 0f), Offset(w, 0f), strokeWidth = 1f, pathEffect = dash)
                drawLine(grid, Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1f, pathEffect = dash)
                drawLine(gridColor.copy(alpha = 0.7f), Offset(0f, h), Offset(w, h), strokeWidth = 1f)

                // Dashed limit / goal threshold.
                if (threshold in 0..yMax && yMax > 0) {
                    val ty = h - (threshold.toFloat() / yMax) * h
                    drawLine(thresholdColor, Offset(0f, ty), Offset(w, ty), strokeWidth = 2f, pathEffect = dash)
                }

                // Selected slot highlight.
                if (selectedIndex in values.indices) {
                    val cx = slot * (selectedIndex + 0.5f)
                    drawRoundRect(
                        color = highlight.copy(alpha = 0.45f),
                        topLeft = Offset(cx - slot * 0.45f, 0f),
                        size = Size(slot * 0.9f, h),
                        cornerRadius = CornerRadius(10f, 10f),
                    )
                }

                values.forEachIndexed { index, value ->
                    val ratio = if (yMax > 0) (value.toFloat() / yMax).coerceIn(0f, 1f) else 0f
                    val barHeight = (ratio * h).coerceAtLeast(if (value > 0) 3f else 0f)
                    val left = slot * index + (slot - barW) / 2f
                    drawRoundRect(
                        color = barColors.getOrElse(index) { gridColor },
                        topLeft = Offset(left, h - barHeight),
                        size = Size(barW, barHeight),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayLabels.forEach { label ->
                    Text(
                        label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

private data class LegendItem(val label: String, val color: Color)

@Composable
private fun ChartLegend(items: List<LegendItem>, dashedLabel: String, dashedColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(item.color)
                )
                Spacer(Modifier.width(4.dp))
                Text(item.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(width = 16.dp, height = 8.dp)) {
                drawLine(
                    dashedColor,
                    Offset(0f, size.height / 2f),
                    Offset(size.width, size.height / 2f),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(dashedLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun SelectedDayInspector(
    date: String,
    primary: String,
    delta: String,
    deltaIsError: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = date,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = primary,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = delta,
            style = MaterialTheme.typography.labelMedium,
            color = if (deltaIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StreakCelebration(theme: AppTheme, onDone: () -> Unit) {
    val colors = listOf(
        Color(theme.accent),
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.error,
        Color(0xFFFFD166),
    )
    Box(modifier = Modifier.fillMaxSize()) {
        ConfettiOverlay(colors = colors, onDone = onDone)
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 72.dp, start = 20.dp, end = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "7-day streak!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    "Every day this week stayed under your strict limit. Keep it going.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val x: Float,
    val startY: Float,
    val speed: Float,
    val sway: Float,
    val size: Float,
    val color: Color,
    val rotation: Float,
)

@Composable
private fun ConfettiOverlay(colors: List<Color>, onDone: () -> Unit) {
    val animationsEnabled = remember { ValueAnimator.areAnimatorsEnabled() }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        if (!animationsEnabled) {
            onDone()
            return@LaunchedEffect
        }
        val start = withFrameNanos { it }
        var t = 0f
        while (t < 1f) {
            withFrameNanos { now ->
                t = ((now - start) / 2_500_000_000f).coerceIn(0f, 1f)
            }
            progress = t
        }
        onDone()
    }

    if (!animationsEnabled) return

    val particles = remember {
        val random = Random(7)
        List(70) {
            ConfettiParticle(
                x = random.nextFloat(),
                startY = random.nextFloat() * 0.4f,
                speed = 0.7f + random.nextFloat() * 0.8f,
                sway = 0.015f + random.nextFloat() * 0.04f,
                size = 6f + random.nextFloat() * 6f,
                color = colors[it % colors.size],
                rotation = random.nextFloat() * 360f,
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val y = ((p.startY + p.speed * progress) % 1.1f) * size.height
            val swayOffset = kotlin.math.sin((progress * 6f + p.x * 10f).toDouble()).toFloat() * p.sway
            val x = (p.x + swayOffset) * size.width
            rotate(degrees = p.rotation * progress, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(x - p.size / 2f, y - p.size / 2f),
                    size = Size(p.size, p.size * 0.55f),
                )
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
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

private fun List<WeeklyStatisticsDay>.weekdayLabels(): List<String> =
    map { it.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }

private fun java.time.LocalDate.weekdayShort(): String =
    dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())

private fun capDelta(count: Int, dailyLimit: Int): String {
    val delta = count - dailyLimit
    return if (delta < 0) "${-delta} under cap" else "$delta at/over cap"
}

private fun Double.round1(): String = (Math.round(this * 10.0) / 10.0).toString()
