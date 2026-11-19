package com.reeler.app.feature_block

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reeler.app.R
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.feature_widget.CounterWidgetProvider
import com.reeler.app.ui.theme.AppTheme
import com.reeler.app.ui.theme.ReelerTheme

/**
 * Rebuilt from `BlockReelsOverlayActivity`: the screen the user sees when today's limit is hit.
 */
class BlockReelsOverlayActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs.get(this)
        val pkg = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: TrackedApps.INSTAGRAM

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = leaveToHome()
        })

        setContent {
            ReelerTheme(AppTheme.from(prefs.themeKey)) {
                BlockScreen(
                    title = stringResource(TrackedApps.lockedTitleRes(pkg)),
                    limitTitle = stringResource(R.string.block_reels_nfc_limit_title, prefs.effectiveLimit()),
                    body = stringResource(R.string.overlay_body, prefs.todayCount()),
                    scrollMoreLabel = stringResource(R.string.overlay_scroll_more_hint, Prefs.SCROLL_MORE_REELS),
                    onDone = { leaveToHome() },
                    onScrollMore = {
                        prefs.addBonus(Prefs.SCROLL_MORE_REELS)
                        CounterWidgetProvider.refresh(this)
                        finishAndRemoveTask()
                    },
                )
            }
        }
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
private fun BlockScreen(
    title: String,
    limitTitle: String,
    body: String,
    scrollMoreLabel: String,
    onDone: () -> Unit,
    onScrollMore: () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.reeler_logo),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(172.dp)
                    .clip(RoundedCornerShape(34.dp)),
            )

            Spacer(Modifier.height(24.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(10.dp))
            Text(
                text = limitTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(14.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(36.dp))
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.overlay_done_cta))
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                OutlinedButton(onClick = onScrollMore) {
                    Text(text = stringResource(R.string.overlay_scroll_more_cta))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = scrollMoreLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}
