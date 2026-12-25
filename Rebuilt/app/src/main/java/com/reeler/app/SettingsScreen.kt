package com.reeler.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.reeler.app.core.data.PillDisplayMode
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.DailyLimitPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.ui.BrandMarks
import com.reeler.app.ui.Caption
import com.reeler.app.ui.Hairline
import com.reeler.app.ui.PlatformBadge
import com.reeler.app.ui.PrimaryButton
import com.reeler.app.ui.ReelerSlider
import com.reeler.app.ui.SegmentedControl
import com.reeler.app.ui.Slab
import com.reeler.app.ui.SlabTitle
import com.reeler.app.ui.SwitchRow
import com.reeler.app.ui.TextAction
import com.reeler.app.ui.raised
import com.reeler.app.ui.settleIn
import com.reeler.app.ui.theme.AppTheme
import com.reeler.app.ui.theme.ReelerTokens

@Composable
fun SettingsScreen(
    state: HomeUiState,
    onSetLimit: (Int) -> Unit,
    onPickTheme: (AppTheme) -> Unit,
    onTogglePill: (Boolean) -> Unit,
    onSetPillMode: (PillDisplayMode) -> Unit,
    onToggleCelebration: (Boolean) -> Unit,
    onToggleApp: (String, Boolean) -> Unit,
    onSetBaseline: (Int) -> Unit,
    onCheckForUpdates: () -> Unit,
    onToggleAutoCheck: (Boolean) -> Unit,
    onShowUpdate: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        LimitSlab(state, onSetLimit, Modifier.settleIn(0))
        PlatformsSlab(state, onToggleApp, Modifier.settleIn(1))
        FloatingCounterSlab(state, onTogglePill, onSetPillMode, Modifier.settleIn(2))
        FinishSlab(state, onPickTheme, onToggleCelebration, Modifier.settleIn(3))
        BaselineSlab(state, onSetBaseline)
        UpdatesSlab(state, onCheckForUpdates, onToggleAutoCheck, onShowUpdate)
        Column {
            Caption("Counts and settings stay on this phone.", Modifier.padding(horizontal = 8.dp))
            TextAction("Privacy policy", onOpenPrivacy)
        }
    }
}

@Composable
private fun LimitSlab(state: HomeUiState, onSetLimit: (Int) -> Unit, modifier: Modifier) {
    var draft by rememberSaveable(state.limit) { mutableIntStateOf(state.limit) }
    val maxLimit = if (state.locked) state.limit.coerceAtLeast(1) else DailyLimitPolicy.STRICT_MAX_LIMIT
    val shown = draft.coerceIn(Prefs.MIN_LIMIT, maxLimit)

    Slab(modifier) {
        SlabTitle("Daily limit")
        Spacer(Modifier.height(8.dp))
        ValueWithUnit(shown, "reels a day")
        ReelerSlider(shown, Prefs.MIN_LIMIT..maxLimit, { draft = it }, "Daily limit")
        Caption(
            if (state.locked) {
                "You've reached today's limit, so it can only go down. You can raise it tomorrow."
            } else {
                "${state.count} used today. Once you reach the limit, it can't be raised until tomorrow."
            },
        )
        if (shown != state.limit) {
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Save limit", { onSetLimit(shown) }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ValueWithUnit(value: Int, unit: String) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = unit,
            style = MaterialTheme.typography.bodyMedium,
            color = ReelerTokens.muted,
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}

@Composable
private fun PlatformsSlab(state: HomeUiState, onToggleApp: (String, Boolean) -> Unit, modifier: Modifier) {
    val enabledCount = TrackedApps.all.count { state.perApp[it] ?: true }
    Slab(modifier) {
        SlabTitle("Guarded apps")
        Spacer(Modifier.height(8.dp))
        TrackedApps.all.forEachIndexed { index, pkg ->
            val checked = state.perApp[pkg] ?: true
            val installed = pkg in state.installedApps
            val mayTurnOff = !state.locked && enabledCount > 1
            SwitchRow(
                title = BrandMarks.label(pkg),
                detail = when {
                    !installed -> "Not installed on this phone"
                    checked && state.locked -> "Locked on until tomorrow"
                    checked && enabledCount <= 1 -> "At least one app stays guarded"
                    else -> "${TrackedApps.normalSectionName(pkg)} stay open"
                },
                checked = checked,
                enabled = !checked || mayTurnOff,
                onToggle = { onToggleApp(pkg, it) },
                leading = { PlatformBadge(pkg) },
            )
            if (index != TrackedApps.all.lastIndex) Hairline(startPadding = 56.dp)
        }
    }
}

@Composable
private fun FloatingCounterSlab(
    state: HomeUiState,
    onTogglePill: (Boolean) -> Unit,
    onSetPillMode: (PillDisplayMode) -> Unit,
    modifier: Modifier,
) {
    val remaining = (state.limit - state.count).coerceAtLeast(0)
    Slab(modifier) {
        SwitchRow(
            title = "Floating counter",
            detail = "Shown over reels, never over the rest of the app",
            checked = state.pillEnabled,
            onToggle = onTogglePill,
        )
        if (state.pillEnabled) {
            Spacer(Modifier.height(8.dp))
            SegmentedControl(
                options = listOf("${state.count} / ${state.limit}", "$remaining left"),
                selectedIndex = if (state.pillDisplayMode == PillDisplayMode.REMAINING) 1 else 0,
                onSelect = { onSetPillMode(if (it == 1) PillDisplayMode.REMAINING else PillDisplayMode.FRACTION) },
            )
        }
    }
}

@Composable
private fun FinishSlab(
    state: HomeUiState,
    onPickTheme: (AppTheme) -> Unit,
    onToggleCelebration: (Boolean) -> Unit,
    modifier: Modifier,
) {
    Slab(modifier) {
        SlabTitle("Finish")
        Spacer(Modifier.height(16.dp))
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppTheme.entries.forEach { theme ->
                FinishSwatch(theme, theme == state.theme, Modifier.weight(1f)) { onPickTheme(theme) }
            }
        }
        Spacer(Modifier.height(16.dp))
        Hairline()
        SwitchRow(
            title = "Weekly celebration",
            detail = "When all seven days stay under your limit",
            checked = state.celebrationEnabled,
            onToggle = onToggleCelebration,
        )
    }
}

@Composable
private fun FinishSwatch(theme: AppTheme, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .raised(
                    RoundedCornerShape(16.dp),
                    elevation = if (selected) 10.dp else 4.dp,
                    fill = Brush.verticalGradient(listOf(Color(theme.surfaceTop), Color(theme.background))),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(if (selected) 20.dp else 8.dp).background(Color(theme.accent), CircleShape))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = theme.label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else ReelerTokens.muted,
            maxLines = 1,
        )
    }
}

@Composable
private fun BaselineSlab(state: HomeUiState, onSetBaseline: (Int) -> Unit) {
    var draft by rememberSaveable(state.estimatedDailyReels) { mutableIntStateOf(state.estimatedDailyReels) }
    Slab {
        SlabTitle("Your old habit")
        Spacer(Modifier.height(8.dp))
        ValueWithUnit(draft, "reels a day before Reeler")
        ReelerSlider(draft, Prefs.MIN_BASELINE..Prefs.MAX_BASELINE, { draft = it }, "Old daily habit", step = 5)
        Caption("Only used to estimate the time you get back. It never changes your limit.")
        if (draft != state.estimatedDailyReels) {
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Save habit", { onSetBaseline(draft) }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun UpdatesSlab(
    state: HomeUiState,
    onCheckForUpdates: () -> Unit,
    onToggleAutoCheck: (Boolean) -> Unit,
    onShowUpdate: () -> Unit,
) {
    val available = state.updateAvailableVersion
    Slab {
        SlabTitle(if (state.updatesHere) "Updates" else "About")
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(painterResource(R.drawable.reeler_logo), contentDescription = null, modifier = Modifier.size(48.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text("Reeler", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("Version ${state.appVersion}", style = MaterialTheme.typography.labelMedium, color = ReelerTokens.muted)
            }
        }
        // Copies from Google Play are updated by Google Play.
        if (!state.updatesHere) return@Slab
        Hairline()
        SwitchRow(
            title = "Check automatically",
            detail = "Every 6 hours while Reeler is open",
            checked = state.autoCheckUpdates,
            onToggle = onToggleAutoCheck,
        )
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            text = if (available != null) "Install $available" else "Check for updates",
            onClick = if (available != null) onShowUpdate else onCheckForUpdates,
            modifier = Modifier.fillMaxWidth(),
        )
        state.updateStatus?.let {
            Spacer(Modifier.height(12.dp))
            Caption(it)
        }
    }
}
