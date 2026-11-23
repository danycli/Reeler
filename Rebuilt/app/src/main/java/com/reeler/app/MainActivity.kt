package com.reeler.app

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.reeler.app.core.data.PillDisplayMode
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.core.domain.WeeklyGoalPolicy
import com.reeler.app.core.domain.WeeklyStatistics
import com.reeler.app.core.domain.WeeklyStatisticsPolicy
import com.reeler.app.core.update.UpdateInfo
import com.reeler.app.core.update.UpdateService
import com.reeler.app.core.update.UpdateStep
import com.reeler.app.feature_update.UpdateDialog
import com.reeler.app.feature_widget.CounterWidgetProvider
import com.reeler.app.services.ReelsAccessibilityService
import com.reeler.app.ui.theme.AppTheme
import com.reeler.app.ui.theme.ReelerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    val appVersion: String = "",
    val autoCheckUpdates: Boolean = true,
    val updateStatus: String? = null,
    val updateAvailableVersion: String? = null,
)

class MainActivity : ComponentActivity() {

    private var ui by mutableStateOf(HomeUiState())
    private var appTheme by mutableStateOf(AppTheme.PURPLE)
    private var showSettings by mutableStateOf(false)
    private var celebrate by mutableStateOf(false)

    private val updates by lazy { UpdateService(this) }
    private val updateHandler = Handler(Looper.getMainLooper())

    private var pendingUpdate: UpdateInfo? by mutableStateOf(null)
    private var showUpdateDialog by mutableStateOf(false)
    private var updateStep by mutableStateOf(UpdateStep.IDLE)
    private var updatePercent by mutableIntStateOf(0)
    private var updateMessage: String? by mutableStateOf(null)
    private var updateStatus: String? by mutableStateOf(null)
    private var checkingForUpdates = false

    /** Background cadence: first check 20 s after launch, then every six hours. */
    private val autoCheck = object : Runnable {
        override fun run() {
            maybeAutoCheckForUpdates()
            updateHandler.postDelayed(this, UpdateService.CHECK_INTERVAL_MS)
        }
    }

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
                        onCheckForUpdates = { checkForUpdates(manual = true) },
                        onToggleAutoCheck = { enabled -> updateAutoCheck(enabled) },
                        onShowUpdate = { if (pendingUpdate != null) showUpdateDialog = true },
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

                pendingUpdate?.takeIf { showUpdateDialog }?.let { update ->
                    UpdateDialog(
                        update = update,
                        step = updateStep,
                        percent = updatePercent,
                        statusMessage = updateMessage,
                        onUpdate = { startUpdate(update) },
                        onLater = { dismissUpdate(update) },
                        onOpenReleaseNotes = { updates.openReleasePage(update.htmlUrl) },
                        installInApp = updates.canSelfInstall(),
                    )
                }
            }
        }
        updateHandler.postDelayed(autoCheck, UpdateService.FIRST_CHECK_DELAY_MS)
    }

    override fun onResume() {
        super.onResume()
        refresh()
        // The accessibility service binds a moment after it is enabled in system settings.
        window.decorView.postDelayed({ refresh() }, SERVICE_BIND_GRACE_MS)
    }

    override fun onDestroy() {
        updateHandler.removeCallbacks(autoCheck)
        super.onDestroy()
    }

    // ---------------------------------------------------------------- updates

    private fun maybeAutoCheckForUpdates() {
        if (!Prefs.get(this).autoCheckUpdates) return
        val last = Prefs.get(this).lastUpdateCheckMs
        if (last > 0L && System.currentTimeMillis() - last < UpdateService.CHECK_INTERVAL_MS) return
        checkForUpdates(manual = false)
    }

    private fun checkForUpdates(manual: Boolean) {
        if (checkingForUpdates) return
        checkingForUpdates = true
        if (manual) {
            updateStatus = "Checking for updates…"
            refresh()
        }
        val current = updates.currentVersion()
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) { updates.check(current) }
            val prefs = Prefs.get(this@MainActivity)
            prefs.lastUpdateCheckMs = result.checkedAt
            checkingForUpdates = false
            updateStatus = result.message

            val found = result.update
            if (found != null) {
                pendingUpdate = found
                updateStep = UpdateStep.IDLE
                updatePercent = 0
                updateMessage = null
                if (manual || prefs.lastDismissedUpdateVersion != found.version) {
                    showUpdateDialog = true
                }
            }
            refresh()
        }
    }

    private fun startUpdate(update: UpdateInfo) {
        if (updateStep == UpdateStep.DOWNLOADING || updateStep == UpdateStep.INSTALLING) return
        // Play builds are not allowed to install APKs, so they hand the user to the release page.
        if (!updates.canSelfInstall()) {
            updateMessage = "Updates for this build come from Google Play. Opening the release page…"
            updates.openReleasePage(update.htmlUrl)
            return
        }
        if (!updates.isInstallPermissionGranted()) {
            updateStep = UpdateStep.FAILED
            updateMessage = "Allow Reeler to install unknown apps, then tap Update now again."
            updates.openInstallPermissionSettings()
            return
        }

        updateStep = UpdateStep.DOWNLOADING
        updatePercent = 0
        updateMessage = "Downloading update… 0%"
        lifecycleScope.launch {
            val outcome = withContext(Dispatchers.IO) {
                updates.downloadApk(update) { percent ->
                    runOnUiThread {
                        updatePercent = percent
                        updateMessage = if (percent < 100) {
                            "Downloading update… $percent%"
                        } else {
                            "Verifying update…"
                        }
                    }
                }
            }
            when (outcome) {
                is UpdateService.DownloadOutcome.Success -> {
                    updateStep = UpdateStep.INSTALLING
                    updateMessage = "Opening the installer…"
                    val launched = updates.install(outcome.apk)
                    if (!launched) {
                        updateStep = UpdateStep.FAILED
                        updateMessage = "Allow installs for Reeler to finish updating."
                    } else {
                        showUpdateDialog = false
                    }
                }
                is UpdateService.DownloadOutcome.Failure -> {
                    updateStep = UpdateStep.FAILED
                    updateMessage = outcome.message
                }
                UpdateService.DownloadOutcome.Cancelled -> {
                    updateStep = UpdateStep.CANCELLED
                    updateMessage = "Update cancelled."
                }
            }
            refresh()
        }
    }

    private fun dismissUpdate(update: UpdateInfo) {
        Prefs.get(this).lastDismissedUpdateVersion = update.version
        showUpdateDialog = false
        updateStep = UpdateStep.IDLE
        updatePercent = 0
        updateMessage = null
        refresh()
    }

    private fun updateAutoCheck(enabled: Boolean) {
        Prefs.get(this).autoCheckUpdates = enabled
        if (enabled) {
            updateStatus = null
            maybeAutoCheckForUpdates()
        }
        refresh()
    }

    // ---------------------------------------------------------------- settings

    /**
     * REQUEST_IGNORE_BATTERY_OPTIMIZATIONS was dropped to keep the permission list short, so this
     * opens the system battery-optimisation list instead of the one-tap dialog. The exemption state
     * is still read with [isBatteryExempt], which needs no permission.
     */
    private fun requestBatteryExemption() {
        val opened = runCatching {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }.isSuccess
        if (!opened) {
            runCatching {
                startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:$packageName"),
                    ),
                )
            }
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
            appVersion = updates.currentVersion(),
            autoCheckUpdates = prefs.autoCheckUpdates,
            updateStatus = updateStatus,
            updateAvailableVersion = pendingUpdate?.version,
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
