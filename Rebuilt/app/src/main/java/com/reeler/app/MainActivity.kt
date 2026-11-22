package com.reeler.app

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.WeeklyStatisticsPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.feature_widget.CounterWidgetProvider
import com.reeler.app.services.ReelsAccessibilityService
import com.reeler.app.ui.theme.AppTheme
import com.reeler.app.ui.theme.ReelerTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HomeUiState(
    val count: Int = 0,
    val limit: Int = Prefs.DEFAULT_DAILY_LIMIT,
    val yesterday: Int = 0,
    val weekTotal: Int = 0,
    val daysUnderLimit: Int = 0,
    val locked: Boolean = false,
    val breakMinutesLeft: Long = 0,
    val countingOn: Boolean = false,
    val blockingOn: Boolean = true,
    val perApp: Map<String, Boolean> = emptyMap(),
    val bonus: Int = 0,
    val theme: AppTheme = AppTheme.PURPLE,
    val overlayAllowed: Boolean = false,
)

class MainActivity : ComponentActivity() {

    private var ui by mutableStateOf(HomeUiState())
    private var appTheme by mutableStateOf(AppTheme.PURPLE)
    private var showStatistics by mutableStateOf(false)
    private var statisticsState by mutableStateOf<StatisticsLoadState>(StatisticsLoadState.Loading)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReelerTheme(appTheme) {
                if (showStatistics) {
                    StatisticsScreen(
                        state = statisticsState,
                        onBack = { showStatistics = false },
                        onRetry = ::loadStatistics,
                    )
                } else HomeScreen(
                    state = ui,
                    onOpenStatistics = {
                        showStatistics = true
                        loadStatistics()
                    },
                    onSetLimit = { limit ->
                        Prefs.get(this).dailyLimit = limit
                        CounterWidgetProvider.refresh(this)
                        refresh()
                    },
                    onToggleApp = { pkg, enabled ->
                        Prefs.get(this).setAppEnabled(pkg, enabled)
                        refresh()
                    },
                    onToggleBlocking = { enabled ->
                        Prefs.get(this).blockingEnabled = enabled
                        CounterWidgetProvider.refresh(this)
                        refresh()
                    },
                    onLockNow = {
                        Prefs.get(this).lockNow()
                        CounterWidgetProvider.refresh(this)
                        refresh()
                    },
                    onTakeBreak = {
                        Prefs.get(this).unlockFor(Prefs.DEFAULT_COOLDOWN_MILLIS)
                        CounterWidgetProvider.refresh(this)
                        refresh()
                    },
                    onOpenAccessibility = {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                    onPickTheme = { theme ->
                        Prefs.get(this).themeKey = theme.key
                        CounterWidgetProvider.refresh(this)
                        refresh()
                    },
                    onAllowOverlay = {
                        startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName"),
                            )
                        )
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val prefs = Prefs.get(this)
        val history = prefs.history(7)
        val limit = prefs.effectiveLimit()
        ui = HomeUiState(
            count = prefs.todayCount(),
            limit = limit,
            yesterday = prefs.countFor(Prefs.today() - 1),
            weekTotal = history.sumOf { it.second },
            daysUnderLimit = history.count { it.second in 0 until limit },
            locked = prefs.isLocked(),
            breakMinutesLeft = ((prefs.unlockedUntil - System.currentTimeMillis()) / 60_000L)
                .coerceAtLeast(0L),
            countingOn = isAccessibilityServiceEnabled(),
            blockingOn = prefs.blockingEnabled,
            perApp = TrackedApps.all.associateWith { prefs.isAppEnabled(it) },
            bonus = prefs.bonusAllowance(),
            theme = AppTheme.from(prefs.themeKey),
            overlayAllowed = Settings.canDrawOverlays(this),
        )
        appTheme = ui.theme
    }

    private fun loadStatistics() {
        statisticsState = StatisticsLoadState.Loading
        lifecycleScope.launch {
            statisticsState = try {
                withContext(Dispatchers.IO) {
                    val prefs = Prefs.get(applicationContext)
                    val effectiveLimit = prefs.effectiveLimit()
                    StatisticsLoadState.Content(
                        statistics = WeeklyStatisticsPolicy.summarize(
                            history = prefs.history(7),
                            effectiveLimit = effectiveLimit,
                        ),
                        effectiveLimit = effectiveLimit,
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                StatisticsLoadState.Error
            }
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expected = ComponentName(this, ReelsAccessibilityService::class.java)
            .flattenToString()
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }
}

@Composable
private fun HomeScreen(
    state: HomeUiState,
    onOpenStatistics: () -> Unit,
    onSetLimit: (Int) -> Unit,
    onToggleApp: (String, Boolean) -> Unit,
    onToggleBlocking: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    onTakeBreak: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onPickTheme: (AppTheme) -> Unit,
    onAllowOverlay: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.reeler_logo_tile),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(13.dp)),
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (state.countingOn) {
                        stringResource(R.string.buddy_widget_label_reels_today)
                    } else {
                        stringResource(R.string.home_counting_off)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        CountCard(state)

        ThemeCard(current = state.theme, onPick = onPickTheme)

        if (!state.countingOn) {
            SectionCard(title = stringResource(R.string.home_counting_card_title)) {
                Text(
                    text = stringResource(R.string.home_counting_card_line),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onOpenAccessibility) {
                    Text(stringResource(R.string.home_enable_cta))
                }
            }
        }

        SectionCard(title = stringResource(R.string.overlay_permission_title)) {
            Text(
                text = if (state.overlayAllowed) {
                    stringResource(R.string.overlay_permission_on)
                } else {
                    stringResource(R.string.overlay_permission_body)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!state.overlayAllowed) {
                Spacer(Modifier.height(12.dp))
                Button(onClick = onAllowOverlay) {
                    Text(stringResource(R.string.overlay_permission_cta))
                }
            }
        }

        LimitCard(limit = state.limit, onSetLimit = onSetLimit)

        SectionCard(title = stringResource(R.string.home_blocking_title)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.home_blocking_toggle),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.blockingOn,
                    onCheckedChange = onToggleBlocking,
                )
            }
            Spacer(Modifier.height(12.dp))
            if (state.locked) {
                Text(
                    text = stringResource(R.string.home_locked_line, state.count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onTakeBreak) {
                    Text(stringResource(R.string.home_break_cta))
                }
            } else {
                if (state.breakMinutesLeft > 0) {
                    Text(
                        text = stringResource(
                            R.string.home_unlocked_line,
                            state.breakMinutesLeft,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onLockNow) {
                        Text(stringResource(R.string.home_break_active_cta))
                    }
                } else {
                    OutlinedButton(onClick = onLockNow) {
                        Text(stringResource(R.string.home_lock_now_cta))
                    }
                }
            }
        }

        SectionCard(title = stringResource(R.string.apps_title)) {
            TrackedApps.all.forEach { pkg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(TrackedApps.labelRes(pkg)),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = state.perApp[pkg] ?: true,
                        onCheckedChange = { onToggleApp(pkg, it) },
                    )
                }
            }
        }

        SectionCard(title = stringResource(R.string.stats_title)) {
            StatRow(stringResource(R.string.stats_yesterday), state.yesterday.toString())
            StatRow(stringResource(R.string.stats_week_total), state.weekTotal.toString())
            StatRow(stringResource(R.string.stats_streak), state.daysUnderLimit.toString())
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = onOpenStatistics) {
                Text(stringResource(R.string.stats_view_week))
            }
        }

        Text(
            text = "Reeler 1.0.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CountCard(state: HomeUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = state.count.toString(),
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.home_count_label),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = {
                    if (state.limit > 0) {
                        (state.count.toFloat() / state.limit).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.home_limit_label, state.limit),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.bonus > 0) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "+${state.bonus}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeCard(current: AppTheme, onPick: (AppTheme) -> Unit) {
    SectionCard(title = stringResource(R.string.theme_title)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppTheme.entries.forEach { theme ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(theme.accent))
                            .border(
                                width = if (theme == current) 3.dp else 1.dp,
                                color = if (theme == current) {
                                    MaterialTheme.colorScheme.onBackground
                                } else {
                                    Color.Transparent
                                },
                                shape = CircleShape,
                            )
                            .clickable { onPick(theme) },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = theme.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (theme == current) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.theme_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LimitCard(limit: Int, onSetLimit: (Int) -> Unit) {
    var draft by remember(limit) { mutableFloatStateOf(limit.toFloat()) }
    SectionCard(title = stringResource(R.string.d1_limit_settings_title)) {
        Text(
            text = "${stringResource(R.string.block_reels_allow_up_to)} ${draft.toInt()}",
            style = MaterialTheme.typography.bodyMedium,
        )
        Slider(
            value = draft,
            onValueChange = { draft = it },
            valueRange = 1f..120f,
            steps = 22,
        )
        Button(
            onClick = { onSetLimit(draft.toInt()) },
            enabled = draft.toInt() != limit,
        ) {
            Text(stringResource(R.string.d1_limit_save))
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
