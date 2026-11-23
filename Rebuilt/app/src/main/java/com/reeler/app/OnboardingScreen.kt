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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.ui.BrandMarks
import com.reeler.app.ui.Caption
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.MetricCell
import com.reeler.app.ui.MetricDivider
import com.reeler.app.ui.PrimaryButton
import com.reeler.app.ui.ReelerCard
import com.reeler.app.ui.ReelerSlider
import com.reeler.app.ui.theme.ReelerTextStyles
import com.reeler.app.ui.theme.ReelerTokens
import kotlinx.coroutines.delay

data class OnboardingResult(
    val selectedApps: List<String>,
    val estimatedDailyReels: Int,
    val problems: Set<String>,
    val strictDailyLimit: Int,
)

private const val STEP_COUNT = 4

@Composable
fun OnboardingScreen(onComplete: (OnboardingResult) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var selectedApps by remember { mutableStateOf(listOf(TrackedApps.INSTAGRAM, TrackedApps.YOUTUBE)) }
    var dailyEstimate by remember { mutableIntStateOf(75) }
    var selectedProblems by remember { mutableStateOf(setOf("lost_time", "focus")) }
    var strictLimit by remember { mutableIntStateOf(20) }

    val canContinue = when (step) {
        0 -> selectedApps.isNotEmpty()
        1 -> dailyEstimate >= 1
        2 -> selectedProblems.isNotEmpty()
        else -> true
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OnboardingHeader(step)

        AnimatedContent(
            targetState = step,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 24.dp),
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

        OnboardingFooter(
            step = step,
            enabled = canContinue,
            onBack = { if (step > 0) step -= 1 },
            onNext = {
                if (step < STEP_COUNT - 1) {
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
        )
    }
}

@Composable
private fun OnboardingHeader(step: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "REELER",
                style = ReelerTextStyles.eyebrow,
                color = ReelerTokens.muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "0${step + 1} / 0$STEP_COUNT",
                style = ReelerTextStyles.numeral,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(12.dp))
        StepProgressBar(step)
    }
}

@Composable
private fun StepProgressBar(step: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(STEP_COUNT) { index ->
            val done = index < step
            val current = index == step
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        when {
                            current -> MaterialTheme.colorScheme.primary
                            done -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            else -> ReelerTokens.hairlineStrong
                        },
                    ),
            )
        }
    }
}

/** Back + primary action, pinned in the thumb zone and clear of the navigation bar. */
@Composable
private fun OnboardingFooter(
    step: Int,
    enabled: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
        Hairline()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (step > 0) {
                TextButton(onClick = onBack) {
                    Text(
                        text = "Back",
                        style = MaterialTheme.typography.labelLarge,
                        color = ReelerTokens.muted,
                    )
                }
                Spacer(Modifier.width(8.dp))
            }
            PrimaryButton(
                text = if (step < STEP_COUNT - 1) "Continue" else "Lock in strict plan",
                onClick = onNext,
                enabled = enabled,
                modifier = Modifier.weight(1f),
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
private fun StepTitle(kicker: String, title: String, body: String? = null) {
    Column {
        Text(
            text = kicker,
            style = ReelerTextStyles.eyebrow,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (!body.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = ReelerTokens.muted,
            )
        }
    }
}

@Composable
private fun PlatformStep(selected: List<String>, onToggle: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        StepTitle(
            kicker = "Guarded platforms",
            title = "Which apps pull you into scrolling?",
            body = "Reeler counts reels in these apps and closes the short-video feed at your limit.",
        )
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TrackedApps.all.forEachIndexed { index, pkg ->
                StaggeredItem(index = index) {
                    PlatformCard(
                        pkg = pkg,
                        selected = pkg in selected,
                        onClick = { onToggle(pkg) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlatformCard(pkg: String, selected: Boolean, onClick: () -> Unit) {
    val accent = BrandMarks.color(pkg)
    ReelerCard(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        contentPadding = 14.dp,
        borderColor = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        } else {
            ReelerTokens.hairline
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(BrandMarks.icon(pkg)),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = BrandMarks.label(pkg),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = BrandMarks.surface(pkg) + " · " + TrackedApps.normalSectionName(pkg),
                    style = MaterialTheme.typography.labelSmall,
                    color = ReelerTokens.muted,
                )
            }
            Spacer(Modifier.width(10.dp))
            CheckDot(selected)
        }
    }
}

/** Round check used by every selectable row in the flow. */
@Composable
private fun CheckDot(selected: Boolean, size: Int = 24) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            )
            .border(
                width = 1.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    ReelerTokens.hairlineStrong
                },
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Text(
                text = "✓",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun EstimateStep(dailyEstimate: Int, onSet: (Int) -> Unit) {
    val presets = listOf(
        Triple(15, "10–20 reels", "~10 min a day"),
        Triple(35, "30–50 reels", "~25 min a day"),
        Triple(75, "60–100 reels", "~50 min a day"),
        Triple(140, "120+ reels", "~1.5 hrs a day"),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        StepTitle(
            kicker = "Your baseline",
            title = "How many reels do you watch daily?",
            body = "Only used to estimate the time you reclaim. It never changes your limit.",
        )
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            presets.forEachIndexed { index, (count, label, tag) ->
                StaggeredItem(index = index) {
                    SelectableRow(
                        title = label,
                        detail = tag,
                        selected = dailyEstimate == count,
                        onClick = { onSet(count) },
                        trailing = { PresetNumeral(count) },
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        StaggeredItem(index = presets.size) {
            ReelerCard {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "Fine-tune",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ReelerTokens.muted,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = dailyEstimate.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "per day",
                        style = MaterialTheme.typography.labelSmall,
                        color = ReelerTokens.muted,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                ReelerSlider(
                    value = dailyEstimate.toFloat().coerceIn(5f, 200f),
                    valueRange = 5f..200f,
                    steps = 38,
                    onValueChange = { onSet(it.toInt()) },
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("5", style = MaterialTheme.typography.labelSmall, color = ReelerTokens.muted)
                    Spacer(Modifier.weight(1f))
                    Text("200", style = MaterialTheme.typography.labelSmall, color = ReelerTokens.muted)
                }
            }
        }
    }
}

@Composable
private fun PresetNumeral(count: Int) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "reels",
            style = MaterialTheme.typography.labelSmall,
            color = ReelerTokens.muted,
            modifier = Modifier.padding(bottom = 2.dp),
        )
    }
}

@Composable
private fun ProblemStep(selected: Set<String>, onToggle: (String) -> Unit) {
    val problems = listOf(
        "lost_time" to Pair("Lost hours & procrastination", "Reclaim wasted scroll time"),
        "sleep" to Pair("Ruined sleep schedule", "Stop late-night scrolling"),
        "focus" to Pair("Short attention span", "Protect deep focus"),
        "fatigue" to Pair("Mental fatigue & brain fog", "Reduce stimulation overload"),
        "goals" to Pair("Missed daily goals", "Stay consistent with routines"),
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        StepTitle(
            kicker = "Your why",
            title = "What would you like to improve?",
            body = "Pick what matters today. This only shapes the plan, it never weakens strict mode.",
        )
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            problems.forEachIndexed { index, (id, pair) ->
                StaggeredItem(index = index) {
                    SelectableRow(
                        title = pair.first,
                        detail = pair.second,
                        selected = id in selected,
                        onClick = { onToggle(id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectableRow(
    title: String,
    detail: String?,
    selected: Boolean,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    ReelerCard(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        contentPadding = 16.dp,
        borderColor = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        } else {
            ReelerTokens.hairline
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (!detail.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = ReelerTokens.muted,
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
            Spacer(Modifier.width(12.dp))
            CheckDot(selected)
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
    // The policy takes the daily count; feeding it weekly/monthly/yearly totals multiplied each
    // figure again (a 75/day habit read as 111,020 hrs a year instead of 304).
    val projection = ReelProjectionsPolicy.calculate(dailyEstimate)
    val weeklyShown by animateIntAsState(if (stage >= 1) projection.weekly else 0, tween(500))
    val monthlyShown by animateIntAsState(if (stage >= 2) projection.monthly else 0, tween(500))
    val yearlyShown by animateIntAsState(if (stage >= 3) projection.yearly else 0, tween(500))
    val reclaimedMinutes = ((dailyEstimate - strictLimit).coerceAtLeast(0) * 40) / 60

    Column(modifier = Modifier.fillMaxWidth()) {
        StepTitle(
            kicker = "The trade",
            title = "Your projected scroll time",
            body = "At $dailyEstimate reels a day, this is what the habit adds up to.",
        )
        Spacer(Modifier.height(20.dp))
        ReelerCard {
            Row(modifier = Modifier.fillMaxWidth()) {
                MetricCell(
                    label = "Per week",
                    value = weeklyShown.toString(),
                    sub = if (stage >= 1) hoursLabel(projection.weeklyHours) else null,
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricDivider()
                MetricCell(
                    label = "Per month",
                    value = monthlyShown.toString(),
                    sub = if (stage >= 2) hoursLabel(projection.monthlyHours) else null,
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricDivider()
                MetricCell(
                    label = "Per year",
                    value = yearlyShown.toString(),
                    sub = if (stage >= 3) hoursLabel(projection.yearlyHours) else null,
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        StaggeredItem(index = 3) {
            ReelerCard {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "Starting daily limit",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ReelerTokens.muted,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = strictLimit.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "per day",
                        style = MaterialTheme.typography.labelSmall,
                        color = ReelerTokens.muted,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                ReelerSlider(
                    value = strictLimit.toFloat().coerceIn(1f, 120f),
                    valueRange = 1f..120f,
                    steps = 118,
                    onValueChange = { onSetLimit(it.toInt()) },
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("1", style = MaterialTheme.typography.labelSmall, color = ReelerTokens.muted)
                    Spacer(Modifier.weight(1f))
                    Text("120", style = MaterialTheme.typography.labelSmall, color = ReelerTokens.muted)
                }
                Spacer(Modifier.height(10.dp))
                Caption(
                    if (reclaimedMinutes > 0) {
                        "Reaching $strictLimit locks short-video feeds until tomorrow — about $reclaimedMinutes min reclaimed every day."
                    } else {
                        "Reaching $strictLimit locks short-video feeds until tomorrow."
                    },
                )
            }
        }
    }
}

/** "~5.8 hrs" / "~25 hrs" — one decimal only when it adds information. */
private fun hoursLabel(hours: Double): String {
    val rounded = Math.round(hours * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) "~${rounded.toInt()} hrs" else "~$rounded hrs"
}
