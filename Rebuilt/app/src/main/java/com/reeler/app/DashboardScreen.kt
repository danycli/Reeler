package com.reeler.app

import android.animation.ValueAnimator
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TimeSavedPolicy
import com.reeler.app.core.domain.WeeklyGoalPolicy
import com.reeler.app.ui.Caption
import com.reeler.app.ui.CircleIconButton
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.MetricCell
import com.reeler.app.ui.MetricDivider
import com.reeler.app.ui.ReelerCard
import com.reeler.app.ui.SectionLabel
import com.reeler.app.ui.SegmentedControl
import com.reeler.app.ui.StatusPill
import com.reeler.app.ui.theme.AppTheme
import com.reeler.app.ui.theme.ReelerTextStyles
import com.reeler.app.ui.theme.ReelerTokens
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

private const val TAB_DAILY = 0
private const val TAB_WEEKLY = 1

@Composable
fun DashboardScreen(
    state: HomeUiState,
    celebrate: Boolean,
    onOpenSettings: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onAllowOverlay: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onDismissCelebration: () -> Unit,
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var chartTab by remember { mutableIntStateOf(TAB_DAILY) }
    LaunchedEffect(state.weeklyStats.days.size) {
        selectedIndex = state.weeklyStats.days.lastIndex.coerceAtLeast(0)
    }

    val showCountingNotice = !state.countingOn || !state.batteryExempt
    val showOverlayNotice = !state.overlayAllowed

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp),
        ) {
            DashboardHeader(state = state, onOpenSettings = onOpenSettings)

            if (showCountingNotice || showOverlayNotice) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!state.countingOn) {
                        NoticeBanner(
                            title = "Counting is off",
                            body = "Reeler's accessibility service stopped. Counting resumes only after you turn it back on.",
                            accent = MaterialTheme.colorScheme.error,
                            cta = "Re-enable counting",
                            onClick = onOpenAccessibility,
                            secondaryCta = if (state.batteryExempt) null else "Battery settings",
                            onSecondaryClick = onRequestBatteryExemption,
                        )
                    } else if (!state.batteryExempt) {
                        NoticeBanner(
                            title = "Keep counting reliable",
                            body = "Android's battery saver can stop the counter. Set Reeler to unrestricted in battery settings.",
                            accent = MaterialTheme.colorScheme.primary,
                            cta = "Battery settings",
                            onClick = onRequestBatteryExemption,
                        )
                    }
                    if (!state.overlayAllowed) {
                        NoticeBanner(
                            title = "Floating counter is hidden",
                            body = "Allow the overlay to see today's count over Reels, Shorts and Spotlight.",
                            accent = MaterialTheme.colorScheme.primary,
                            cta = "Show floating counter",
                            onClick = onAllowOverlay,
                        )
                    }
                }
            }

            TodayHeroCard(state)

            WeeklySection(
                state = state,
                tab = chartTab,
                onTab = { chartTab = it },
                selectedIndex = selectedIndex,
                onSelect = { selectedIndex = it },
            )

            TimeReclaimedSection(state)

            Text(
                text = if (state.appVersion.isBlank()) "Reeler" else "Reeler ${state.appVersion}",
                style = ReelerTextStyles.eyebrow,
                color = ReelerTokens.muted,
                modifier = Modifier.padding(start = 2.dp),
            )
        }

        if (celebrate) {
            StreakCelebration(theme = state.theme, onDone = onDismissCelebration)
        }
    }
}

@Composable
private fun DashboardHeader(state: HomeUiState, onOpenSettings: () -> Unit) {
    val today = state.weeklyStats.days.lastOrNull()?.date ?: LocalDate.now()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(width = 10.dp, height = 10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.primary),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Reeler",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
                    .uppercase(Locale.getDefault()),
                style = ReelerTextStyles.eyebrow,
                color = ReelerTokens.muted,
                modifier = Modifier.padding(start = 18.dp),
            )
        }
        CircleIconButton(
            painter = painterResource(R.drawable.ic_settings),
            contentDescription = "Settings",
            onClick = onOpenSettings,
        )
    }
}

@Composable
private fun NoticeBanner(
    title: String,
    body: String,
    accent: Color,
    cta: String,
    onClick: () -> Unit,
    secondaryCta: String? = null,
    onSecondaryClick: () -> Unit = {},
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.07f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.18f)),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 6.dp)) {
            Row {
                Box(
                    Modifier
                        .padding(top = 5.dp)
                        .size(7.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(accent),
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = ReelerTokens.muted,
                    )
                }
            }
            Row(
                modifier = Modifier.padding(start = 17.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                TextButton(
                    onClick = onClick,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = cta,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                    )
                }
                if (secondaryCta != null) {
                    TextButton(
                        onClick = onSecondaryClick,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = secondaryCta,
                            style = MaterialTheme.typography.labelLarge,
                            color = ReelerTokens.muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayHeroCard(state: HomeUiState) {
    val fraction = if (state.limit > 0) {
        (state.count.toFloat() / state.limit).coerceIn(0f, 1f)
    } else {
        0f
    }
    val progress by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "todayProgress",
    )
    val accent = if (state.locked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val remaining = (state.limit - state.count).coerceAtLeast(0)
    val saved = TimeSavedPolicy.calculateTimeSaved(
        todayCount = state.count,
        dailyLimit = state.limit,
        estimatedDailyReels = state.estimatedDailyReels,
        weeklyStats = state.weeklyStats,
    )
    val hasActivity = state.weeklyStats.total > 0
    val days = state.weeklyStats.days

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.16f)),
    ) {
        Column(modifier = Modifier.background(ReelerTokens.heroWash(accent))) {
            Row(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "TODAY",
                    style = ReelerTextStyles.eyebrow,
                    color = ReelerTokens.muted,
                )
                Spacer(Modifier.weight(1f))
                StatusPill(
                    label = when {
                        state.locked -> "Limit reached"
                        state.countingOn -> "Counting live"
                        else -> "Counting paused"
                    },
                    tint = when {
                        state.countingOn || state.locked -> accent
                        else -> ReelerTokens.muted
                    },
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                BudgetDial(
                    progress = progress,
                    count = state.count,
                    limit = state.limit,
                    accent = accent,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (state.locked) "No reels left today" else "$remaining reels left today",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.locked) accent else MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (state.locked) "Short-video feeds reopen at midnight" else "Resets at midnight",
                    style = MaterialTheme.typography.bodySmall,
                    color = ReelerTokens.muted,
                )
            }

            Spacer(Modifier.height(18.dp))
            Hairline(Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(15.dp))

            Row(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetricCell(
                    label = "7-day avg",
                    value = state.averagePerDay.round1(),
                    modifier = Modifier.weight(1.05f),
                )
                MetricDivider(height = 32.dp)
                MetricCell(
                    label = "Under limit",
                    value = if (days.size >= 2) "${state.daysUnderLimit}/${days.size}" else "\u2014",
                    modifier = Modifier.weight(1f),
                )
                MetricDivider(height = 32.dp)
                MetricCell(
                    label = "Saved today",
                    value = if (hasActivity) {
                        ReelProjectionsPolicy.formatDurationMinutes(saved.minutesSavedToday)
                    } else {
                        "\u2014"
                    },
                    modifier = Modifier.weight(1.15f),
                    valueColor = if (hasActivity) accent else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/**
 * Budget dial: one tick per reel (or 60 proportional ticks above a 60-reel limit). Filled ticks
 * track the day's count, so the remaining budget can be read without doing arithmetic.
 */
@Composable
private fun BudgetDial(progress: Float, count: Int, limit: Int, accent: Color) {
    val tickCount = if (limit in 1..60) limit else 60
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)

    Box(modifier = Modifier.size(184.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outer = size.minDimension / 2f - 2.dp.toPx()
            val tickLength = 13.dp.toPx()
            val strokeWidth = 3.dp.toPx()
            val step = 360f / tickCount

            for (index in 0 until tickCount) {
                val fill = (progress * tickCount - index).coerceIn(0f, 1f)
                rotate(degrees = -90f + step * index, pivot = center) {
                    drawLine(
                        color = lerp(track, accent, fill),
                        start = Offset(center.x, center.y - outer + tickLength),
                        end = Offset(center.x, center.y - outer),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = accent,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "of $limit reels",
                style = MaterialTheme.typography.labelMedium,
                color = ReelerTokens.muted,
            )
        }
    }
}

@Composable
private fun WeeklySection(
    state: HomeUiState,
    tab: Int,
    onTab: (Int) -> Unit,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "Last 7 days") {
            SegmentedControl(
                options = listOf("Daily", "Weekly"),
                selectedIndex = tab,
                onSelect = onTab,
            )
        }
        ReelerCard(contentPadding = 18.dp) {
            if (tab == TAB_DAILY) {
                DailyChartContent(state, selectedIndex, onSelect)
            } else {
                WeeklyChartContent(state, selectedIndex, onSelect)
            }
        }
    }
}

@Composable
private fun DailyChartContent(
    state: HomeUiState,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val days = state.weeklyStats.days
    val selected = days.getOrNull(selectedIndex)
    val overLimit = (selected?.count ?: 0) >= state.limit

    Column {
        ChartHeading(
            title = selected?.date?.dayOfWeek?.getDisplayName(TextStyle.FULL, Locale.getDefault())
                ?: "Today",
            subtitle = selected?.date
                ?.format(DateTimeFormatter.ofPattern("d MMMM", Locale.getDefault()))
                .orEmpty(),
            value = "${selected?.count ?: 0} reels",
            valueColor = if (overLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            valueSub = "limit ${state.limit}",
        )
        Spacer(Modifier.height(18.dp))
        TrendChart(
            values = days.map { it.count },
            threshold = state.limit,
            barColors = days.map {
                if (it.count >= state.limit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            },
            selectedIndex = selectedIndex,
            onSelect = onSelect,
        )
        Spacer(Modifier.height(10.dp))
        WeekdayRow(dates = days.map { it.date }, selectedIndex = selectedIndex)
        Spacer(Modifier.height(16.dp))
        Hairline()
        Spacer(Modifier.height(14.dp))
        Row {
            MetricCell(
                label = "Yesterday",
                value = if (days.size >= 2) state.yesterday.toString() else "\u2014",
                modifier = Modifier.weight(1f),
            )
            MetricDivider(height = 30.dp)
            MetricCell(
                label = "Avg / day",
                value = state.averagePerDay.round1(),
                modifier = Modifier.weight(1f),
            )
            MetricDivider(height = 30.dp)
            MetricCell(
                label = "Under limit",
                value = if (days.size >= 2) "${state.daysUnderLimit}/${days.size}" else "\u2014",
                modifier = Modifier.weight(1f),
            )
        }
    }
}


@Composable
private fun WeeklyChartContent(
    state: HomeUiState,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val progress = WeeklyGoalPolicy.calculateWeeklyGoalProgress(state.weeklyStats, state.limit)
    val onPace = progress.days.count { it.onTrack }
    val dayCount = progress.days.size.coerceAtLeast(1)

    Column {
        ChartHeading(
            title = "Week to date",
            subtitle = if (progress.days.size == 1) {
                "1 tracked day · goal ${progress.weeklyGoal}"
            } else {
                "${progress.days.size} tracked days · goal ${progress.weeklyGoal}"
            },
            value = progress.totalCount.toString(),
            valueColor = if (progress.onTrackForWeek) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            },
            valueSub = "${progress.goalUsedPct}% of goal",
        )
        Spacer(Modifier.height(18.dp))
        TrendChart(
            values = progress.days.map { it.cumulativeCount },
            threshold = progress.weeklyGoal,
            barColors = progress.days.map {
                if (it.onTrack) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            },
            selectedIndex = selectedIndex,
            onSelect = onSelect,
        )
        Spacer(Modifier.height(10.dp))
        WeekdayRow(dates = progress.days.map { it.date }, selectedIndex = selectedIndex)
        Spacer(Modifier.height(16.dp))
        Hairline()
        Spacer(Modifier.height(14.dp))
        Row {
            MetricCell(
                label = "On pace",
                value = "$onPace/$dayCount",
                modifier = Modifier.weight(1f),
            )
            MetricDivider(height = 30.dp)
            MetricCell(
                label = "Budget left",
                value = progress.remainingBudget.toString(),
                modifier = Modifier.weight(1f),
                valueColor = if (progress.remainingBudget >= 0) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
            MetricDivider(height = 30.dp)
            MetricCell(
                label = "Avg / day",
                value = (progress.totalCount.toDouble() / dayCount).round1(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ChartHeading(
    title: String,
    subtitle: String,
    value: String,
    valueColor: Color,
    valueSub: String,
) {
    Row(verticalAlignment = Alignment.Bottom) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ReelerTokens.muted,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = valueColor,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = valueSub,
                style = MaterialTheme.typography.labelSmall,
                color = ReelerTokens.muted,
            )
        }
    }
}

/**
 * Slim bar chart: no outer frame, no grid clutter, value labels above the bars and one dashed
 * reference line. Tapping a slot selects that weekday.
 */
@Composable
private fun TrendChart(
    values: List<Int>,
    barColors: List<Color>,
    threshold: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 132.dp,
) {
    val scale = WeeklyGoalPolicy.computeChartScale(values, threshold)
    val measurer = rememberTextMeasurer()
    val baseColor = ReelerTokens.muted
    val accent = MaterialTheme.colorScheme.primary
    val labelStyle = ReelerTextStyles.numeral.copy(color = baseColor)
    val selectedLabelStyle = ReelerTextStyles.numeral.copy(color = accent)
    val baselineColor = ReelerTokens.hairline
    val thresholdColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
    val bandColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(7f, 7f)) }
    val topPad = 20.dp

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(values) {
                detectTapGestures { offset ->
                    if (values.isNotEmpty() && size.width > 0) {
                        val slot = size.width.toFloat() / values.size
                        val index = (offset.x / slot).toInt()
                        if (index in values.indices) onSelect(index)
                    }
                }
            },
    ) {
        if (values.isEmpty()) return@Canvas
        val slot = size.width / values.size
        val barWidth = minOf(slot * 0.40f, 30.dp.toPx())
        val top = topPad.toPx()
        val usable = size.height - top
        val maxScale = scale.maxScale.coerceAtLeast(1)
        fun yFor(value: Float): Float = top + usable * (1f - (value / maxScale).coerceIn(0f, 1f))

        // Selection is marked with a short accent underline under the chosen slot.
        if (selectedIndex in values.indices) {
            val markWidth = minOf(slot * 0.6f, 34.dp.toPx())
            drawRoundRect(
                color = bandColor,
                topLeft = Offset(slot * selectedIndex + (slot - markWidth) / 2f, size.height - 2.dp.toPx()),
                size = Size(markWidth, 2.dp.toPx()),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
            )
        }

        if (threshold in 0..maxScale) {
            val y = yFor(threshold.toFloat())
            drawLine(
                color = thresholdColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dash,
            )
        }

        drawLine(
            color = baselineColor,
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 1.dp.toPx(),
        )

        values.forEachIndexed { index, value ->
            val left = slot * index + (slot - barWidth) / 2f
            val barTop = yFor(value.toFloat())
            val color = barColors.getOrElse(index) { accent }

            if (value > 0) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(left, barTop),
                    size = Size(barWidth, size.height - barTop),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            } else {
                drawCircle(
                    color = color.copy(alpha = 0.35f),
                    radius = 1.5.dp.toPx(),
                    center = Offset(left + barWidth / 2f, size.height - 3.dp.toPx()),
                )
            }

            val style = if (index == selectedIndex) selectedLabelStyle else labelStyle
            val layout = measurer.measure(value.toString(), style)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(
                    x = left + barWidth / 2f - layout.size.width / 2f,
                    y = (barTop - layout.size.height - 5.dp.toPx()).coerceAtLeast(0f),
                ),
            )
        }
    }
}

@Composable
private fun WeekdayRow(dates: List<LocalDate>, selectedIndex: Int) {
    Row(modifier = Modifier.fillMaxWidth()) {
        dates.forEachIndexed { index, date ->
            val selected = index == selectedIndex
            val isToday = index == dates.lastIndex
            Text(
                text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    selected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.onSurface
                    else -> ReelerTokens.muted
                },
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TimeReclaimedSection(state: HomeUiState) {
    val saved = TimeSavedPolicy.calculateTimeSaved(
        todayCount = state.count,
        dailyLimit = state.limit,
        estimatedDailyReels = state.estimatedDailyReels,
        weeklyStats = state.weeklyStats,
    )
    val hasActivity = state.weeklyStats.total > 0
    val limitAboveHabit = state.limit >= saved.baselineDaily

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(text = "Time reclaimed") {
            Text(
                text = "vs ${saved.baselineDaily}/day habit",
                style = MaterialTheme.typography.labelSmall,
                color = ReelerTokens.muted,
            )
        }
        ReelerCard(contentPadding = 18.dp) {
            Row {
                MetricCell(
                    label = "Today",
                    value = if (hasActivity) {
                        ReelProjectionsPolicy.formatDurationMinutes(saved.minutesSavedToday)
                    } else {
                        "0 min"
                    },
                    sub = if (hasActivity) "${saved.reelsAvoidedToday} skipped" else "nothing skipped yet",
                    modifier = Modifier.weight(1f),
                )
                MetricDivider(height = 44.dp)
                MetricCell(
                    label = "This week",
                    value = if (hasActivity) {
                        ReelProjectionsPolicy.formatDurationMinutes(saved.minutesSavedWeek)
                    } else {
                        "0 min"
                    },
                    sub = if (hasActivity) "${saved.reelsAvoidedWeek} skipped" else "\u2014",
                    modifier = Modifier.weight(1f),
                )
                MetricDivider(height = 44.dp)
                MetricCell(
                    label = "Yearly",
                    value = if (hasActivity) "${saved.projectedHoursSavedPerYear} hrs" else "0 hrs",
                    sub = "at ${state.limit}/day",
                    modifier = Modifier.weight(1.1f),
                )
            }
            Spacer(Modifier.height(14.dp))
            Hairline()
            Spacer(Modifier.height(12.dp))
            Caption(
                text = when {
                    !hasActivity ->
                        "Reeler starts measuring once it counts a reel. Nothing is estimated before that."
                    limitAboveHabit ->
                        "Your ${state.limit}/day limit is above your ${saved.baselineDaily}/day habit, " +
                            "so the yearly projection stays at zero."
                    else ->
                        "Estimated at ~40 s per skipped reel against your ${saved.baselineDaily}/day onboarding habit."
                },
            )
        }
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
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "7-day streak",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "Every day this week stayed under your strict limit. Keep it going.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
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

private fun Double.round1(): String = (Math.round(this * 10.0) / 10.0).toString()
