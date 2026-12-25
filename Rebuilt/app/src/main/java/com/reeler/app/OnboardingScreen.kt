package com.reeler.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.DailyLimitPolicy
import com.reeler.app.core.domain.ReelProblemOptions
import com.reeler.app.core.domain.ReelProjectionsPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.ui.BrandMarks
import com.reeler.app.ui.BudgetTrack
import com.reeler.app.ui.Caption
import com.reeler.app.ui.FigureRow
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.PlatformBadge
import com.reeler.app.ui.PrimaryButton
import com.reeler.app.ui.ReelCounter
import com.reeler.app.ui.ReelerSlider
import com.reeler.app.ui.Slab
import com.reeler.app.ui.TextAction
import com.reeler.app.ui.raised
import com.reeler.app.ui.recessed
import com.reeler.app.ui.rememberDeviceTilt
import com.reeler.app.ui.theme.ReelerTokens

data class OnboardingResult(
    val selectedApps: List<String>,
    val estimatedDailyReels: Int,
    val problems: Set<String>,
    val strictDailyLimit: Int,
)

private const val STEP_COUNT = 4

@Composable
fun OnboardingScreen(installedApps: Set<String>, onComplete: (OnboardingResult) -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var selectedApps by rememberSaveable {
        mutableStateOf(TrackedApps.all.filter { it in installedApps }.ifEmpty { TrackedApps.all })
    }
    var dailyEstimate by rememberSaveable { mutableIntStateOf(75) }
    var problems by rememberSaveable { mutableStateOf(listOf<String>()) }
    var limit by rememberSaveable { mutableIntStateOf(20) }

    BackHandler(enabled = step > 0) { step -= 1 }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.reeler_logo),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.width(16.dp))
            BudgetTrack(count = step + 1, limit = STEP_COUNT, modifier = Modifier.weight(1f))
        }

        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                val forward = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(280)) { it / 3 * forward } + fadeIn(tween(280))) togetherWith
                    (slideOutHorizontally(tween(220)) { -it / 3 * forward } + fadeOut(tween(160)))
            },
            label = "onboardingStep",
        ) { current ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 32.dp),
            ) {
                when (current) {
                    0 -> PlatformStep(selectedApps, installedApps) { pkg ->
                        selectedApps = if (pkg in selectedApps) selectedApps - pkg else selectedApps + pkg
                    }
                    1 -> EstimateStep(dailyEstimate) { dailyEstimate = it }
                    2 -> ProblemStep(problems) { id ->
                        problems = if (id in problems) problems - id else problems + id
                    }
                    else -> LimitStep(dailyEstimate, limit) { limit = it }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (step > 0) {
                TextAction("Back", { step -= 1 })
                Spacer(Modifier.width(8.dp))
            }
            PrimaryButton(
                text = if (step < STEP_COUNT - 1) "Continue" else "Set my limit",
                enabled = step != 0 || selectedApps.isNotEmpty(),
                modifier = Modifier.weight(1f),
                onClick = {
                    if (step < STEP_COUNT - 1) {
                        if (step == 1) limit = (dailyEstimate * 0.35).toInt().coerceIn(5, 40)
                        step += 1
                    } else {
                        onComplete(OnboardingResult(selectedApps, dailyEstimate, problems.toSet(), limit))
                    }
                },
            )
        }
    }
}

@Composable
private fun StepTitle(title: String, body: String) {
    Column(Modifier.padding(horizontal = 8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = ReelerTokens.muted)
    }
    Spacer(Modifier.height(24.dp))
}

@Composable
private fun PlatformStep(selected: List<String>, installedApps: Set<String>, onToggle: (String) -> Unit) {
    StepTitle(
        title = "Which feeds pull you in?",
        body = "Reeler counts reels in these apps and closes only the feed when you reach your limit.",
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TrackedApps.all.forEach { pkg ->
            ChoiceRow(
                title = BrandMarks.label(pkg),
                detail = if (pkg in installedApps) {
                    "${TrackedApps.normalSectionName(pkg)} stay open"
                } else {
                    "Not installed on this phone"
                },
                selected = pkg in selected,
                onToggle = { onToggle(pkg) },
                leading = { PlatformBadge(pkg) },
            )
        }
    }
}

@Composable
private fun EstimateStep(estimate: Int, onSet: (Int) -> Unit) {
    StepTitle(
        title = "How many reels in a normal day?",
        body = "A rough guess is fine. It is only used to estimate the time you get back.",
    )
    Slab {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ReelCounter(estimate, "$estimate reels a day", height = 136.dp, minDigits = 3, tilt = rememberDeviceTilt())
        }
        Spacer(Modifier.height(24.dp))
        ReelerSlider(estimate, Prefs.MIN_BASELINE..Prefs.MAX_BASELINE, onSet, "Reels in a normal day", step = 5)
        val minutes = estimate * ReelProjectionsPolicy.SECONDS_PER_REEL / 60
        Caption("About ${ReelProjectionsPolicy.formatDurationMinutes(minutes)} a day.")
    }
    Spacer(Modifier.height(24.dp))
    val projection = ReelProjectionsPolicy.calculate(estimate)
    Slab {
        Text("What that adds up to", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        FigureRow("A week", hoursLabel(projection.weeklyHours), "${projection.weekly} reels")
        Hairline()
        FigureRow("A month", hoursLabel(projection.monthlyHours), "${projection.monthly} reels")
        Hairline()
        FigureRow("A year", hoursLabel(projection.yearlyHours), "${projection.yearlyDays} full days")
    }
}

@Composable
private fun ProblemStep(selected: List<String>, onToggle: (String) -> Unit) {
    StepTitle(
        title = "What do you want back?",
        body = "Pick any that fit, or skip this.",
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ReelProblemOptions.all.forEach { option ->
            ChoiceRow(option.title, option.detail, option.id in selected, { onToggle(option.id) })
        }
    }
}

@Composable
private fun LimitStep(estimate: Int, limit: Int, onSetLimit: (Int) -> Unit) {
    StepTitle(
        title = "Set your daily limit",
        body = "When you reach it, short-video feeds close until midnight. It can't be raised once you're there.",
    )
    Slab {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ReelCounter(limit, "Limit of $limit reels a day", height = 136.dp, minDigits = 3, tilt = rememberDeviceTilt())
        }
        Spacer(Modifier.height(24.dp))
        ReelerSlider(limit, Prefs.MIN_LIMIT..DailyLimitPolicy.STRICT_MAX_LIMIT, onSetLimit, "Daily limit")
        val minutes = (estimate - limit).coerceAtLeast(0) * ReelProjectionsPolicy.SECONDS_PER_REEL / 60
        Caption(
            if (minutes > 0) {
                "Down from $estimate. That gives you about ${ReelProjectionsPolicy.formatDurationMinutes(minutes)} back every day."
            } else {
                "This is at or above your usual $estimate, so it won't save you time yet."
            },
        )
    }
}

/** Selectable slab: pressed into the surface and lit when chosen. */
@Composable
private fun ChoiceRow(
    title: String,
    detail: String,
    selected: Boolean,
    onToggle: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .raised(shape, elevation = if (selected) 12.dp else 4.dp)
            .clip(shape)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = ReelerTokens.muted)
        }
        Spacer(Modifier.width(16.dp))
        val accent = MaterialTheme.colorScheme.primary
        Box(
            modifier = Modifier
                .size(28.dp)
                .then(
                    if (selected) {
                        Modifier.raised(CircleShape, 4.dp, Brush.verticalGradient(listOf(lerp(accent, Color.White, 0.4f), accent)))
                    } else {
                        Modifier.recessed(CircleShape)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/** "5.8 hrs" / "25 hrs": one decimal only when it adds information. */
private fun hoursLabel(hours: Double): String {
    val rounded = Math.round(hours * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) "${rounded.toInt()} hrs" else "$rounded hrs"
}
