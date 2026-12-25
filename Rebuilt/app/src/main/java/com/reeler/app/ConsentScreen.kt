package com.reeler.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.PrimaryButton
import com.reeler.app.ui.Slab
import com.reeler.app.ui.TextAction
import com.reeler.app.ui.theme.ReelerTokens

/**
 * Says why Reeler needs the accessibility service, what it sees and what happens to it, before
 * Android's own setting is opened. Google Play requires this as a screen of its own. Only the Agree
 * button is consent: Back and "No thanks" both refuse.
 *
 * Keep it true to ReelsAccessibilityService and PRIVACY.md.
 */
@Composable
fun ConsentScreen(serviceAlreadyOn: Boolean, onAgree: () -> Unit, onRefuse: () -> Unit) {
    BackHandler(onBack = onRefuse)
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp)) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 32.dp, bottom = 24.dp),
        ) {
            Column(Modifier.padding(horizontal = 8.dp)) {
                Text(
                    text = "Let Reeler count your reels?",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Reeler uses Android's accessibility service to count the reels you watch and to close " +
                        "the feed at your daily limit. It can't do either without it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(Modifier.height(24.dp))
            Slab {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Point(
                        "What it sees",
                        "While Instagram, Facebook, YouTube or Snapchat is open, Reeler reads what is on that app's " +
                            "screen, such as the name, caption and numbers on a reel. That is how it knows a reel is " +
                            "playing and whether you have already watched it. In other apps it only checks which app " +
                            "is open.",
                    )
                    Hairline()
                    Point(
                        "What it does",
                        "It shows your count over the feed. At your limit it goes back out of the feed and shows a " +
                            "lock screen. It never taps, types or posts for you.",
                    )
                    Hairline()
                    Point(
                        "What it keeps",
                        "Only how many reels you watched each day, in which app, and the limit you set, on this phone. " +
                            "What it reads on the screen is not saved, sent or shared.",
                    )
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (serviceAlreadyOn) {
                    "You can switch it off at any time in Android's accessibility settings."
                } else {
                    "Next, Android's accessibility settings open. Choose Reeler and switch it on. You can switch it " +
                        "off there at any time."
                },
                style = MaterialTheme.typography.labelMedium,
                color = ReelerTokens.muted,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Agree", onAgree, Modifier.fillMaxWidth())
            TextAction("No thanks", onRefuse)
        }
    }
}

@Composable
private fun Point(title: String, body: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
