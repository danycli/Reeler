package com.reeler.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.reeler.app.core.data.PillDisplayMode
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.ConsentPolicy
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
import com.reeler.app.ui.theme.ReelerTokens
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
    val pillEnabled: Boolean = true,
    val installedApps: Set<String> = emptySet(),
    val perAppCounts: Map<String, Int> = emptyMap(),
    val onboarded: Boolean = false,
    val estimatedDailyReels: Int = Prefs.DEFAULT_ESTIMATED_DAILY,
    val problems: Set<String> = emptySet(),
    val pillDisplayMode: PillDisplayMode = PillDisplayMode.FRACTION,
    val celebrationEnabled: Boolean = true,
    val weeklyStats: WeeklyStatistics = WeeklyStatistics(emptyList(), 0, 0),
    val appVersion: String = "",
    /** False in the Play build, which only Google Play may update. */
    val updatesHere: Boolean = true,
    val autoCheckUpdates: Boolean = true,
    val updateStatus: String? = null,
    val updateAvailableVersion: String? = null,
)

class MainActivity : ComponentActivity() {

    private var ui by mutableStateOf(HomeUiState())
    private var appTheme by mutableStateOf(AppTheme.PURPLE)
    private var tab by mutableStateOf(HomeTab.TODAY)
    private var celebrate by mutableStateOf(false)
    private var askConsent by mutableStateOf(false)

    /** Midnight, a clock change or a reel counted in split screen all refresh the open screen. */
    private val dayChange = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = refresh()
    }
    private val countListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key?.startsWith("count_") == true) refresh()
    }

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
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        tab = HomeTab.entries[savedInstanceState?.getInt(KEY_TAB) ?: 0]
        val prefs = Prefs.get(this)
        askConsent = savedInstanceState?.getBoolean(KEY_ASK_CONSENT)
            ?: ConsentPolicy.mustAsk(prefs.accessibilityConsent, prefs.onboarded)
        refresh()
        setContent {
            ReelerTheme(appTheme) {
                Box(Modifier.fillMaxSize().background(ReelerTokens.body)) {
                    when {
                        !ui.onboarded -> OnboardingScreen(ui.installedApps) { finishOnboarding(it) }
                        askConsent -> ConsentScreen(
                            serviceAlreadyOn = ReelsAccessibilityService.isEnabled(this@MainActivity),
                            onAgree = { answerConsent(true) },
                            onRefuse = { answerConsent(false) },
                        )
                        else -> Home()
                    }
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
                    )
                }
            }
        }
        if (updates.canSelfInstall()) updateHandler.postDelayed(autoCheck, UpdateService.FIRST_CHECK_DELAY_MS)
    }

    @Composable
    private fun Home() {
        BackHandler(enabled = tab != HomeTab.TODAY) { tab = HomeTab.TODAY }
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .weight(1f)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
            ) {
                when (tab) {
                    HomeTab.TODAY -> TodayScreen(
                        state = ui,
                        onTurnCountingOn = { turnCountingOn() },
                        onRequestBatteryExemption = { requestBatteryExemption() },
                    )
                    HomeTab.INSIGHTS -> InsightsScreen(ui)
                    HomeTab.SETTINGS -> SettingsScreen(
                        state = ui,
                        onSetLimit = { limit -> updateLimit(limit) },
                        onPickTheme = { theme -> updateTheme(theme) },
                        onTogglePill = { enabled -> updatePillEnabled(enabled) },
                        onSetPillMode = { mode -> updatePillMode(mode) },
                        onToggleCelebration = { enabled -> updateCelebration(enabled) },
                        onToggleApp = { pkg, enabled -> updateAppToggle(pkg, enabled) },
                        onSetBaseline = { daily -> updateBaseline(daily) },
                        onCheckForUpdates = { checkForUpdates(manual = true) },
                        onToggleAutoCheck = { enabled -> updateAutoCheck(enabled) },
                        onShowUpdate = { if (pendingUpdate != null) showUpdateDialog = true },
                        onOpenPrivacy = { updates.openReleasePage(PRIVACY_URL) },
                    )
                }
            }
            HomeBar(tab) { tab = it }
        }
        if (celebrate) StreakCelebration { celebrate = false }
    }

    /** Android's setting is only ever opened by someone who has agreed. */
    private fun turnCountingOn() {
        if (Prefs.get(this).accessibilityConsent == true) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        } else {
            askConsent = true
        }
    }

    private fun answerConsent(agreed: Boolean) {
        Prefs.get(this).accessibilityConsent = agreed
        askConsent = false
        CounterWidgetProvider.refresh(this)
        refresh()
        if (agreed && !ReelsAccessibilityService.isEnabled(this)) turnCountingOn()
    }

    private fun finishOnboarding(result: OnboardingResult) {
        val prefs = Prefs.get(this)
        TrackedApps.all.forEach { pkg -> prefs.setAppEnabled(pkg, pkg in result.selectedApps) }
        prefs.estimatedDailyReels = result.estimatedDailyReels
        prefs.problems = result.problems
        prefs.setInitialLimit(result.strictDailyLimit)
        prefs.onboarded = true
        tab = HomeTab.TODAY
        // Not agreed until they say so, even if they leave without answering.
        if (prefs.accessibilityConsent != true) {
            prefs.accessibilityConsent = false
            askConsent = true
        }
        refresh()
    }

    override fun onStart() {
        super.onStart()
        Prefs.get(this).addListener(countListener)
        ReelsAccessibilityService.onConnectionChanged = { refresh() }
        registerReceiver(dayChange, IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        })
    }

    override fun onStop() {
        unregisterReceiver(dayChange)
        Prefs.get(this).removeListener(countListener)
        ReelsAccessibilityService.onConnectionChanged = null
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        refresh()
        // The accessibility service binds a moment after it is enabled in system settings.
        window.decorView.postDelayed({ refresh() }, SERVICE_BIND_GRACE_MS)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, tab.ordinal)
        outState.putBoolean(KEY_ASK_CONSENT, askConsent)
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

    private fun updatePillEnabled(enabled: Boolean) {
        Prefs.get(this).pillEnabled = enabled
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
        Prefs.get(this).setAppEnabledStrict(pkg, enabled)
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
        val stats = WeeklyStatisticsPolicy.summarize(history, limit, prefs.trackedSince()) {
            prefs.limitFor(it.toEpochDay())
        }
        val average = if (stats.days.isNotEmpty()) stats.total.toDouble() / stats.days.size else 0.0
        ui = HomeUiState(
            count = prefs.todayCount(),
            limit = limit,
            yesterday = prefs.countFor(Prefs.today() - 1),
            weekTotal = stats.total,
            daysUnderLimit = stats.daysUnderLimit,
            averagePerDay = average,
            locked = prefs.isLocked(),
            countingOn = ReelsAccessibilityService.isEnabled(this) && ReelsAccessibilityService.isConnected && prefs.mayWatch(),
            batteryExempt = isBatteryExempt(),
            perApp = TrackedApps.all.associateWith { prefs.isAppEnabled(it) },
            theme = AppTheme.from(prefs.themeKey),
            pillEnabled = prefs.pillEnabled,
            installedApps = installedApps(),
            perAppCounts = TrackedApps.all.associateWith { prefs.todayCountFor(it) },
            onboarded = prefs.onboarded,
            estimatedDailyReels = prefs.estimatedDailyReels,
            problems = prefs.problems,
            pillDisplayMode = prefs.pillDisplayMode,
            celebrationEnabled = prefs.celebrationEnabled,
            weeklyStats = stats,
            appVersion = updates.currentVersion(),
            updatesHere = updates.canSelfInstall(),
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

    private fun installedApps(): Set<String> = TrackedApps.all.filter { app ->
        TrackedApps.packagesFor(app).any { pkg ->
            runCatching { packageManager.getPackageInfo(pkg, 0) }.isSuccess
        }
    }.toSet()

    private companion object {
        const val SERVICE_BIND_GRACE_MS = 800L
        const val KEY_TAB = "tab"
        const val PRIVACY_URL = "https://github.com/danycli/Reeler/blob/main/PRIVACY.md"
        const val KEY_ASK_CONSENT = "ask_consent"
    }
}
