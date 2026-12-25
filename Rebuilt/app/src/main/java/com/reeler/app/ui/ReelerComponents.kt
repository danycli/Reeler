package com.reeler.app.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reeler.app.ui.theme.ReelerTokens
import kotlin.math.roundToInt

private val SlabShape = RoundedCornerShape(24.dp)

/** 1 dp rule used between rows. */
@Composable
fun Hairline(modifier: Modifier = Modifier, startPadding: Dp = 0.dp) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = startPadding)
            .height(1.dp)
            .background(ReelerTokens.hairline),
    )
}

/** The one raised surface every screen is built from. */
@Composable
fun Slab(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .raised(SlabShape)
            .padding(contentPadding),
        content = content,
    )
}

/** Slab heading with an optional value or control on the same line. */
@Composable
fun SlabTitle(text: String, trailing: (@Composable () -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** Label on the left, figure on the right. */
@Composable
fun FigureRow(label: String, value: String, sub: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            if (sub != null) {
                Text(sub, style = MaterialTheme.typography.labelMedium, color = ReelerTokens.muted)
            }
        }
        Spacer(Modifier.width(16.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Recessed channel with one raised key that slides to the chosen option. */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .recessed(RoundedCornerShape(16.dp))
            .padding(4.dp)
            .selectableGroup(),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (selected) Modifier.raised(RoundedCornerShape(12.dp), elevation = 4.dp) else Modifier,
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .selectable(selected = selected, role = Role.Tab) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else ReelerTokens.muted,
                )
            }
        }
    }
}

/** Small lamp plus label for live, paused and locked states. */
@Composable
fun StatusLamp(label: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.dp).background(Brush.radialGradient(listOf(tint.copy(alpha = 0.55f), Color.Transparent))), contentAlignment = Alignment.Center) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(lerp(tint, Color.White, 0.5f), tint))))
        }
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

/** Round raised icon control used in app bars. */
@Composable
fun RoundKey(painter: Painter, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .raised(CircleShape, elevation = 8.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** The primary action: a physical key whose face travels down onto its base when pressed. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val travel by animateDpAsState(if (pressed) 4.dp else 0.dp, spring(stiffness = 1400f), label = "keyTravel")
    val accent = MaterialTheme.colorScheme.primary
    val face = if (enabled) accent else lerp(accent, MaterialTheme.colorScheme.surface, 0.72f)
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .height(60.dp)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
                .raised(shape, elevation = 8.dp, fill = SolidColor(lerp(face, Color.Black, 0.42f))),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .offset(y = travel)
                .background(Brush.verticalGradient(listOf(lerp(face, Color.White, 0.28f), face)), shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) MaterialTheme.colorScheme.onPrimary else ReelerTokens.muted,
            )
        }
    }
}

/** Quiet text action with a full-size touch target. */
@Composable
fun TextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) MaterialTheme.colorScheme.primary else ReelerTokens.muted,
        )
    }
}

/** Whole-row switch, so the label is part of the touch target. */
@Composable
fun SwitchRow(
    title: String,
    detail: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onToggle)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(detail, style = MaterialTheme.typography.labelMedium, color = ReelerTokens.muted)
        }
        Spacer(Modifier.width(16.dp))
        Rocker(checked, enabled)
    }
}

/** Knob in a channel; the channel lights up when on. */
@Composable
private fun Rocker(checked: Boolean, enabled: Boolean) {
    val position by animateDpAsState(if (checked) 24.dp else 0.dp, spring(stiffness = 700f), label = "rocker")
    val glow by animateFloatAsState(if (checked) 1f else 0f, label = "rockerGlow")
    val accent = MaterialTheme.colorScheme.primary
    val channel = lerp(ReelerTokens.recess, accent, glow * if (enabled) 0.85f else 0.4f)
    Box(
        modifier = Modifier
            .size(width = 56.dp, height = 32.dp)
            .recessed(CircleShape, SolidColor(channel))
            .padding(4.dp),
    ) {
        Knob(Modifier.offset(x = position).size(24.dp))
    }
}

@Composable
private fun Knob(modifier: Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    Box(
        modifier.raised(
            CircleShape,
            elevation = 4.dp,
            fill = Brush.verticalGradient(listOf(Color.White, lerp(ink, ReelerTokens.recess, 0.28f))),
        ),
    )
}

/** Knob slider in a recessed channel. Tap, drag and accessibility actions all snap to steps. */
@Composable
fun ReelerSlider(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    step: Int = 1,
) {
    val haptics = LocalHapticFeedback.current
    val knob = 28.dp
    val knobPx = with(LocalDensity.current) { knob.toPx() }
    var widthPx by remember { mutableFloatStateOf(1f) }
    // The gesture blocks outlive recompositions, so they must read the latest value and callback.
    val current by rememberUpdatedState(value)
    val emit by rememberUpdatedState(onValueChange)
    val span = range.last - range.first
    val fraction = if (span <= 0) 1f else ((value - range.first).toFloat() / span).coerceIn(0f, 1f)

    fun choose(raw: Float) {
        val snapped = snapToStep(raw, range, step)
        if (snapped != current) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            emit(snapped)
        }
    }

    fun chooseAt(x: Float) {
        val usable = (widthPx - knobPx).coerceAtLeast(1f)
        choose(range.first + ((x - knobPx / 2f) / usable).coerceIn(0f, 1f) * span)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(range, step) { detectTapGestures { chooseAt(it.x) } }
            .pointerInput(range, step) {
                detectHorizontalDragGestures(
                    onDragStart = { chooseAt(it.x) },
                    onHorizontalDrag = { change, _ -> chooseAt(change.position.x) },
                )
            }
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(
                    value.toFloat(),
                    range.first.toFloat()..range.last.toFloat(),
                )
                setProgress { choose(it); true }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val travel = with(LocalDensity.current) { ((widthPx - knobPx).coerceAtLeast(0f) * fraction).toDp() }
        val accent = MaterialTheme.colorScheme.primary
        Box(Modifier.fillMaxWidth().height(16.dp).recessed(CircleShape), contentAlignment = Alignment.CenterStart) {
            Box(
                Modifier
                    .padding(4.dp)
                    .width((travel + knob / 2).coerceAtLeast(8.dp))
                    .height(8.dp)
                    .background(Brush.verticalGradient(listOf(lerp(accent, Color.White, 0.35f), accent)), CircleShape),
            )
        }
        Knob(Modifier.offset(x = travel).size(knob))
    }
}

internal fun snapToStep(raw: Float, range: IntRange, step: Int): Int {
    val safeStep = step.coerceAtLeast(1)
    val steps = ((raw - range.first) / safeStep).roundToInt()
    return (range.first + steps * safeStep).coerceIn(range.first, range.last)
}

/**
 * The day's budget as a lit channel: one cell per reel up to [MAX_CELLS], a continuous bar above.
 */
@Composable
fun BudgetTrack(count: Int, limit: Int, modifier: Modifier = Modifier, lamp: Color = MaterialTheme.colorScheme.primary) {
    val safeLimit = limit.coerceAtLeast(1)
    val filled by animateFloatAsState(
        targetValue = count.coerceIn(0, safeLimit).toFloat(),
        animationSpec = spring(stiffness = 60f),
        label = "budget",
    )
    val empty = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
    Box(modifier.fillMaxWidth().height(24.dp).recessed(RoundedCornerShape(12.dp)).clearAndSetSemantics { }) {
        Canvas(Modifier.fillMaxSize().padding(4.dp)) {
            val cells = if (safeLimit <= MAX_CELLS) safeLimit else 1
            val gap = if (cells > 1) 2.dp.toPx() else 0f
            val cell = (size.width - gap * (cells - 1)) / cells
            val corner = CornerRadius(minOf(cell / 2f, 8.dp.toPx()), minOf(cell / 2f, 8.dp.toPx()))
            val litBrush = Brush.verticalGradient(listOf(lerp(lamp, Color.White, 0.45f), lamp, lerp(lamp, Color.Black, 0.18f)))
            repeat(cells) { index ->
                val left = index * (cell + gap)
                drawRoundRect(empty, Offset(left, 0f), Size(cell, size.height), corner)
                val fill = if (cells == 1) filled / safeLimit else (filled - index).coerceIn(0f, 1f)
                if (fill > 0.01f) {
                    drawRoundRect(litBrush, Offset(left, 0f), Size(cell * fill, size.height), corner)
                }
            }
        }
    }
}

private const val MAX_CELLS = 40

/** Raised badge carrying a platform's glyph. */
@Composable
fun PlatformBadge(pkg: String, modifier: Modifier = Modifier) {
    val brand = BrandMarks.color(pkg)
    Box(
        modifier = modifier
            .size(40.dp)
            .raised(
                RoundedCornerShape(12.dp),
                elevation = 4.dp,
                fill = Brush.verticalGradient(listOf(lerp(brand, Color.White, 0.18f), lerp(brand, Color.Black, 0.18f))),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(BrandMarks.icon(pkg)),
            contentDescription = null,
            tint = BrandMarks.onColor(pkg),
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Supporting line under a control or chart. */
@Composable
fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelMedium,
        color = ReelerTokens.muted,
    )
}
