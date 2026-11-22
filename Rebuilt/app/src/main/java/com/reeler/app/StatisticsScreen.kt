package com.reeler.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.reeler.app.core.domain.WeeklyStatistics
import com.reeler.app.core.domain.WeeklyStatisticsDay
import java.time.format.TextStyle
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface StatisticsLoadState {
    data object Loading : StatisticsLoadState
    data class Content(val statistics: WeeklyStatistics, val effectiveLimit: Int) : StatisticsLoadState
    data object Error : StatisticsLoadState
}

@Composable
fun StatisticsScreen(
    state: StatisticsLoadState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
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
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.stats_back)) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(stringResource(R.string.stats_header), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text(stringResource(R.string.stats_range), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        when (state) {
            StatisticsLoadState.Loading -> LoadingStatistics()
            StatisticsLoadState.Error -> StatisticsError(onRetry)
            is StatisticsLoadState.Content -> WeeklyStatisticsContent(state.statistics, state.effectiveLimit)
        }
    }
}

@Composable
private fun LoadingStatistics() {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator()
            Text(stringResource(R.string.stats_loading), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun StatisticsError(onRetry: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Text(stringResource(R.string.stats_load_error_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.stats_load_error_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onRetry) { Text(stringResource(R.string.stats_retry)) }
        }
    }
}

@Composable
private fun WeeklyStatisticsContent(statistics: WeeklyStatistics, effectiveLimit: Int) {
    var selectedIndex by remember(statistics) {
        mutableIntStateOf((statistics.days.lastIndex).coerceAtLeast(0))
    }
    val selected = statistics.selectedDay(selectedIndex)
    val allZero = statistics.days.isNotEmpty() && statistics.days.all { it.count == 0 }
    val selectedDate = selected?.date?.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SummaryCard(stringResource(R.string.stats_week_total), statistics.total.toString(), Modifier.weight(1f))
        SummaryCard(stringResource(R.string.stats_streak), stringResource(R.string.stats_days_under_limit_value, statistics.daysUnderLimit, statistics.days.size), Modifier.weight(1f))
    }

    selected?.let { day ->
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(selectedDate.orEmpty(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(stringResource(R.string.stats_selected_day_count, day.count), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Text(
                    stringResource(if (day.count < effectiveLimit) R.string.stats_under_limit else R.string.stats_limit_reached),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }

    if (allZero) {
        Text(stringResource(R.string.stats_empty_week), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    WeeklyChartCard(
        title = stringResource(R.string.stats_daily_reels_chart),
        subtitle = stringResource(R.string.stats_daily_reels_hint),
        days = statistics.days,
        selectedIndex = selectedIndex,
        limit = null,
        onSelect = { selectedIndex = it },
    )
    WeeklyChartCard(
        title = stringResource(R.string.stats_limit_usage_chart),
        subtitle = stringResource(R.string.stats_limit_usage_hint, effectiveLimit),
        days = statistics.days,
        selectedIndex = selectedIndex,
        limit = effectiveLimit,
        onSelect = { selectedIndex = it },
    )
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun WeeklyChartCard(
    title: String,
    subtitle: String,
    days: List<WeeklyStatisticsDay>,
    selectedIndex: Int,
    limit: Int?,
    onSelect: (Int) -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                val maxValue = if (limit == null) days.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1 else limit.coerceAtLeast(1)
                days.forEachIndexed { index, day ->
                    val isSelected = selectedIndex == index
                    val accessibleLabel = stringResource(
                        R.string.stats_day_chart_accessibility,
                        day.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                        day.count,
                    )
                    val barHeight = if (limit == null) {
                        (day.count.toFloat() / maxValue * 92f).coerceAtLeast(4f)
                    } else {
                        (day.count.toFloat() / maxValue * 92f).coerceIn(4f, 92f)
                    }
                    val barColor = if (limit != null && day.count >= limit) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .clickable { onSelect(index) }
                            .semantics {
                                role = Role.Button
                                selected = isSelected
                                contentDescription = accessibleLabel
                            }
                            .padding(horizontal = 2.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Text(day.count.toString(), style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(16.dp)
                                .height(barHeight.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(barColor),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()), style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
