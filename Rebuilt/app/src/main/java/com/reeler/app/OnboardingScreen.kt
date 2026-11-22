package com.reeler.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeler.app.core.domain.ReelProblemOptions
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TrackedApps
import kotlinx.coroutines.delay

data class OnboardingResult(
    val selectedApps: List<String>,
    val estimatedDailyReels: Int,
    val problems: Set<String>,
    val strictDailyLimit: Int,
)

@Composable
fun OnboardingScreen(onComplete: (OnboardingResult) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var selectedApps by remember { mutableStateOf(listOf(TrackedApps.INSTAGRAM, TrackedApps.YOUTUBE)) }
    var dailyEstimate by remember { mutableIntStateOf(75) }
    var selectedProblems by remember { mutableStateOf(setOf("lost_time", "focus")) }
    var strictLimit by remember { mutableIntStateOf(20) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Reeler",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "Step ${step + 1} / 4",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(14.dp))
        StepProgressBar(step)
        Spacer(Modifier.height(18.dp))

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInHorizontally(tween(260)) { full -> full } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(240)) { full -> -full } + fadeOut(tween(200)))
            },
            label = "onboardingStep",
        ) { currentStep ->
            when (currentStep) {
                0 -> PlatformStep(selectedApps) { pkg ->
                    selectedApps = if (pkg in selectedApps) selectedApps - pkg else selectedApps + pkg
                }
                1 -> EstimateStep(dailyEstimate) { dailyEstimate = it }
                2 -> ProblemStep(selectedProblems) { id ->
                    selectedProblems = if (id in selectedProblems) selectedProblems - id else selectedProblems + id
                }
                else -> ImpactStep(dailyEstimate, strictLimit) { strictLimit = it }
            }
        }

        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (step > 0) {
                OutlinedButton(onClick = { step -= 1 }) { Text("Back") }
                Spacer(Modifier.width(12.dp))
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    if (step < 3) {
                        if (step == 2) strictLimit = (dailyEstimate * 0.35).toInt().coerceIn(5, 40)
                        step += 1
                    } else {
                        onComplete(
                            OnboardingResult(
                                selectedApps = selectedApps,
                                estimatedDailyReels = dailyEstimate,
                                problems = selectedProblems,
                                strictDailyLimit = strictLimit,
                            ),
                        )
                    }
                },
                enabled = when (step) {
                    0 -> selectedApps.isNotEmpty()
                    1 -> dailyEstimate >= 1
                    2 -> selectedProblems.isNotEmpty()
                    else -> true
                },
            ) {
                Text(if (step < 3) "Continue" else "Lock In Strict Plan")
            }
        }
    }
}

@Composable
private fun StepProgressBar(step: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(4) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (index <= step) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
            )
        }
    }
}

@Composable
private fun StaggeredItem(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index * 55).toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 8 },
    ) {
        content()
    }
}

@Composable
private fun PlatformStep(selected: List<String>, onToggle: (String) -> Unit) {
    StepTitle(
        title = "Which platforms pull you into endless scrolling?",
        body = "Pick every app you want Reeler to guard. Normal feeds and messages stay open; short-video tabs lock strictly at your limit.",
    )
    Spacer(Modifier.height(16.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TrackedApps.all.forEachIndexed { index, pkg ->
            StaggeredItem(index = index) {
                SelectableOption(
                    title = labelFor(pkg),
                    detail = "Normal use: ${TrackedApps.normalSectionName(pkg)}",
                    selected = pkg in selected,
                    onClick = { onToggle(pkg) },
                )
            }
        }
    }
}

@Composable
private fun EstimateStep(dailyEstimate: Int, onSet: (Int) -> Unit) {
    StepTitle(
        title = "How many reels do you watch a day?",
        body = "Choose the option closest to your current routine, or adjust the exact number below.",
    )
    Spacer(Modifier.height(16.dp))
    val presets = listOf(
        Triple(15, "10–20 reels", "Light habit · ~10 min / day"),
        Triple(35, "30–50 reels", "Daily loop · ~25 min / day"),
        Triple(75, "60–100 reels", "Heavy scroll · ~50 min / day"),
        Triple(140, "120+ reels", "Deep doomscroll · 1.5+ hrs / day"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        presets.forEachIndexed { index, (count, label, tag) ->
            StaggeredItem(index = index) {
                SelectableOption(
                    title = label,
                    detail = tag,
                    selected = dailyEstimate == count,
                    trailing = count.toString(),
                    onClick = { onSet(count) },
                )
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    StaggeredItem(index = presets.size) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Fine-tune daily average",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "$dailyEstimate / day",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = dailyEstimate.toFloat(),
                    onValueChange = { onSet(it.toInt()) },
                    valueRange = 5f..200f,
                    steps = 38,
                )
            }
        }
    }
}

@Composable
private fun ProblemStep(selected: Set<String>, onToggle: (String) -> Unit) {
    StepTitle(
        title = "What problems are those reels causing?",
        body = "Select what you are noticing most right now so Reeler keeps your commitment non-negotiable.",
    )
    Spacer(Modifier.height(16.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ReelProblemOptions.all.forEachIndexed { index, option ->
            StaggeredItem(index = index) {
                SelectableOption(
                    title = option.title,
                    detail = option.detail,
                    selected = option.id in selected,
                    onClick = { onToggle(option.id) },
                )
            }
        }
    }
}

@Composable
private fun ImpactStep(dailyEstimate: Int, strictLimit: Int, onSetLimit: (Int) -> Unit) {
    var stage by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        stage = 1
        delay(140)
        stage = 2
        delay(140)
        stage = 3
    }
    val weeklyShown by animateIntAsState(if (stage >= 1) dailyEstimate * 7 else 0, tween(500))
    val monthlyShown by animateIntAsState(if (stage >= 2) dailyEstimate * 30 else 0, tween(500))
    val yearlyShown by animateIntAsState(if (stage >= 3) dailyEstimate * 365 else 0, tween(500))
    val weeklyHours = ReelProjectionsPolicy.calculate(weeklyShown).weeklyHours
    val monthlyHours = ReelProjectionsPolicy.calculate(monthlyShown).monthlyHours
    val yearlyProj = ReelProjectionsPolicy.calculate(yearlyShown)

    StepTitle(
        title = "At $dailyEstimate reels a day, here is what adds up",
        body = "Small daily scrolls compound into weeks of lost focus every year.",
    )
    Spacer(Modifier.height(16.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ImpactStat("Per week", weeklyShown.toString(), "~$weeklyHours hrs", Modifier.weight(1f))
        ImpactStat("Per month", monthlyShown.toString(), "~$monthlyHours hrs", Modifier.weight(1f))
        ImpactStat("Per year", yearlyShown.toString(), "${yearlyProj.yearlyHours} hrs", Modifier.weight(1f))
    }
    Spacer(Modifier.height(16.dp))
    StaggeredItem(index = 3) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Set your strict daily limit",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "$strictLimit / day",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = strictLimit.toFloat(),
                    onValueChange = { onSetLimit(it.toInt()) },
                    valueRange = 1f..120f,
                    steps = 118,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Strict commitment: no +5 extra reels, no service shutoff, and no same-day reset. When you hit $strictLimit reels, short-video tabs close until tomorrow while normal app messaging and search remain open.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StepTitle(title: String, body: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SelectableOption(
    title: String,
    detail: String,
    selected: Boolean,
    onClick: () -> Unit,
    trailing: String? = null,
) {
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val content = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val subtle = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = content)
                Spacer(Modifier.height(2.dp))
                Text(detail, style = MaterialTheme.typography.bodySmall, color = subtle)
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                Text(trailing, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Text("✓", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ImpactStat(label: String, value: String, sub: String, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(2.dp))
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun labelFor(pkg: String): String = when (pkg) {
    TrackedApps.INSTAGRAM -> "Instagram Reels"
    TrackedApps.FACEBOOK -> "Facebook Reels"
    TrackedApps.YOUTUBE -> "YouTube Shorts"
    TrackedApps.SNAPCHAT -> "Snapchat Spotlight"
    else -> "Reeler"
}
