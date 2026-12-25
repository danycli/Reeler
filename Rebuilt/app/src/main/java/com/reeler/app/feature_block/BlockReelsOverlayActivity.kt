package com.reeler.app.feature_block

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.ui.BrandMarks
import com.reeler.app.ui.PlatformBadge
import com.reeler.app.ui.PrimaryButton
import com.reeler.app.ui.ReelCounter
import com.reeler.app.ui.rememberDeviceTilt
import com.reeler.app.ui.settleIn
import com.reeler.app.ui.theme.AppTheme
import com.reeler.app.ui.theme.ReelerTheme
import com.reeler.app.ui.theme.ReelerTokens

/**
 * Shown when a short-video feed is open at the daily limit. The feed itself has already been
 * closed; the only action goes to the launcher, so nothing here can reopen it.
 */
class BlockReelsOverlayActivity : ComponentActivity() {

    private var pkg by mutableStateOf(TrackedApps.INSTAGRAM)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        readPackage(intent)
        val prefs = Prefs.get(this)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = leaveToHome()
        })

        setContent {
            ReelerTheme(AppTheme.from(prefs.themeKey)) {
                BlockScreen(
                    pkg = pkg,
                    count = prefs.todayCount(),
                    baseline = prefs.estimatedDailyReels,
                    onDone = { leaveToHome() },
                )
            }
        }
    }

    /** The activity is singleTask, so a second app's block arrives here. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readPackage(intent)
    }

    private fun readPackage(intent: Intent) {
        pkg = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: TrackedApps.INSTAGRAM
    }

    private fun leaveToHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finishAndRemoveTask()
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
    }
}

@Composable
private fun BlockScreen(pkg: String, count: Int, baseline: Int, onDone: () -> Unit) {
    val keptMinutes = (baseline - count).coerceAtLeast(0) * ReelProjectionsPolicy.SECONDS_PER_REEL / 60
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReelerTokens.body)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(80.dp))
            ReelCounter(
                value = count,
                description = "$count reels watched today",
                modifier = Modifier.settleIn(0),
                height = if (count >= 100) 152.dp else 192.dp,
                tilt = rememberDeviceTilt(),
            )
            Spacer(Modifier.height(48.dp))
            Text(
                text = "That's today's ${BrandMarks.surface(pkg)}",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (keptMinutes > 0) {
                    "You stopped at your limit and kept about " +
                        "${ReelProjectionsPolicy.formatDurationMinutes(keptMinutes)} for yourself."
                } else {
                    "You reached the limit you set for yourself."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
            PlatformBadge(pkg)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Feeds reopen at midnight. ${TrackedApps.normalSectionName(pkg)} stay open.",
                style = MaterialTheme.typography.labelMedium,
                color = ReelerTokens.muted,
                textAlign = TextAlign.Center,
            )
        }
        PrimaryButton("Done for today", onDone, Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))
    }
}
