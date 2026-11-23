package com.reeler.app

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.reeler.app.core.data.PillDisplayMode
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.core.domain.WeeklyGoalPolicy
import com.reeler.app.core.domain.WeeklyStatistics
import com.reeler.app.core.domain.WeeklyStatisticsPolicy
import com.reeler.app.feature_widget.CounterWidgetProvider
import com.reeler.app.services.ReelsAccessibilityService
import com.reeler.app.ui.theme.AppTheme
import com.reeler.app.ui.theme.ReelerTheme

data class HomeUiState(
    val count: Int = 0,
    val limit: Int = Prefs.DEFAULT_DAILY_LIMIT,
    val yesterday: Int = 0,
    val weekTotal: Int = 0,
    val daysUnderLimit: Int = 0,
    val averagePerDay: Double = 0.0,
    val locked: Boolean = false,
    val countingOn: Boolean = false,
    val batteryExempt: Boolean = false,
    val perApp: Map<String, Boolean> = emptyMap(),
    val theme: AppTheme = AppTheme.PURPLE,
    val overlayAllowed: Boolean = false,
    val onboarded: Boolean = false,
    val estimatedDailyReels: Int = Prefs.DEFAULT_ESTIMATED_DAILY,
    val problems: Set<String> = emptySet(),
    val pillDisplayMode: PillDisplayMode = PillDisplayMode.FRACTION,
    val celebrationEnabled: Boolean = true,
    val weeklyStats: WeeklyStatistics = WeeklyStatistics(emptyList(), 0, 0),
)

class MainActivity : ComponentActivity() {

    private var ui by mutableStateOf(HomeUiState())
    private var appTheme by mutableStateOf(AppTheme.PURPLE)
    private var showSettings by mutableStateOf(false)
    private var celebrate by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refresh()
        setContent {
            ReelerTheme(appTheme) {
                when {
                    !ui.onboarded -> OnboardingScreen { result ->
                        val prefs = Prefs.get(this)
                        TrackedApps.all.forEach { pkg ->
                            prefs.setAppEnabled(pkg, pkg in result.selectedApps)
                        }
                        prefs.estimatedDailyReels = result.estimatedDailyReels
                        prefs.problems = result.problems
                        prefs.setInitialLimit(result.strictDailyLimit)
                        prefs.onboarded = true
                        showSettings = false
                        refresh()
                    }
                    showSettings -> SettingsScreen(
                        state = ui,
                        onBack = { showSettings = false },
                        onSetLimit = { limit -> updateLimit(limit) },
                        onPickTheme = { theme -> updateTheme(theme) },
                        onSetPillMode = { mode -> updatePillMode(mode) },
                        onToggleCelebration = { enabled -> updateCelebration(enabled) },
                        onToggleApp = { pkg, enabled -> updateAppToggle(pkg, enabled) },
                        onSetBaseline = { daily -> updateBaseline(daily) },
                    )
                    else -> DashboardScreen(
                        state = ui,
                        celebrate = celebrate,
                        onOpenSettings = { showSettings = true },
                        onOpenAccessibility = {
                            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        },
                        onAllowOverlay = {
                            startActivity(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:$packageName"),
                                )
                            )
                        },
                        onRequestBatteryExemption = { requestBatteryExemption() },
                        onDismissCelebration = { celebrate = false },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
        // The accessibility service binds a moment after it is enabled in system settings.
        window.decorView.postDelayed({ refresh() }, SERVICE_BIND_GRACE_MS)
    }

    private fun requestBatteryExemption() {
        val request = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:$packageName"),
        )
        val opened = runCatching { startActivity(request) }.isSuccess
        if (!opened) {
            runCatching { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
        }
    }

    private fun isBatteryExempt(): Boolean =
        getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(packageName) == true

    private fun updateLimit(limit: Int) {
        Prefs.get(this).setDailyLimitStrict(limit)
        CounterWidgetProvider.refresh(this)
        refresh()
    }

    private fun updateTheme(theme: AppTheme) {
        Prefs.get(this).themeKey = theme.key
        CounterWidgetProvider.refresh(this)
        refresh()
    }

    private fun updatePillMode(mode: PillDisplayMode) {
        Prefs.get(this).pillDisplayMode = mode
        refresh()
    }

    private fun updateCelebration(enabled: Boolean) {
        Prefs.get(this).celebrationEnabled = enabled
        refresh()
    }

    private fun updateAppToggle(pkg: String, enabled: Boolean) {
        val prefs = Prefs.get(this)
        // Keep at least one guarded platform active.
        if (!enabled && prefs.isAppEnabled(pkg) && prefs.enabledAppCount() <= 1) return
        prefs.setAppEnabled(pkg, enabled)
        refresh()
    }

    private fun updateBaseline(daily: Int) {
        Prefs.get(this).estimatedDailyReels = daily
        refresh()
    }

    private fun refresh() {
        val prefs = Prefs.get(this)
        val history = prefs.history(7)
        val limit = prefs.dailyLimit
        val stats = WeeklyStatisticsPolicy.summarize(history, limit, prefs.trackedSince())
        val average = if (stats.days.isNotEmpty()) stats.total.toDouble() / stats.days.size else 0.0
        ui = HomeUiState(
            count = prefs.todayCount(),
            limit = limit,
            yesterday = prefs.countFor(Prefs.today() - 1),
            weekTotal = stats.total,
            daysUnderLimit = stats.daysUnderLimit,
            averagePerDay = average,
            locked = prefs.isLocked(),
            countingOn = isAccessibilityServiceEnabled() && ReelsAccessibilityService.isConnected,
            batteryExempt = isBatteryExempt(),
            perApp = TrackedApps.all.associateWith { prefs.isAppEnabled(it) },
            theme = AppTheme.from(prefs.themeKey),
            overlayAllowed = Settings.canDrawOverlays(this),
            onboarded = prefs.onboarded,
            estimatedDailyReels = prefs.estimatedDailyReels,
            problems = prefs.problems,
            pillDisplayMode = prefs.pillDisplayMode,
            celebrationEnabled = prefs.celebrationEnabled,
            weeklyStats = stats,
        )
        appTheme = ui.theme
        maybeCelebrate(prefs, stats)
    }

    private fun maybeCelebrate(prefs: Prefs, stats: WeeklyStatistics) {
        if (!prefs.celebrationEnabled) return
        // Avoid celebrating an empty/blank week on a fresh install.
        if (stats.total <= 0) return
        val today = Prefs.today()
        if (WeeklyGoalPolicy.shouldTriggerWeeklyCelebration(stats, prefs.lastCelebratedEpochDay, today)) {
            prefs.lastCelebratedEpochDay = today
            celebrate = true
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

    private companion object {
        const val SERVICE_BIND_GRACE_MS = 800L
    }
}
