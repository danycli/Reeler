package com.reeler.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reeler.app.ui.theme.ReelerTextStyles
import com.reeler.app.ui.theme.ReelerTokens
import java.util.Locale

/** 1 dp rule used between rows and around the hero. */
@Composable
fun Hairline(
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    startPadding: Dp = 0.dp,
) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(start = startPadding)
            .height(1.dp)
            .background(if (strong) ReelerTokens.hairlineStrong else ReelerTokens.hairline),
    )
}

/** Uppercase section kicker, optionally with a trailing control on the same line. */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text.uppercase(Locale.getDefault()),
            style = ReelerTextStyles.eyebrow,
            color = ReelerTokens.muted,
        )
        if (trailing != null) {
            Spacer(Modifier.weight(1f))
            trailing()
        }
    }
}

/** The one card shape used by both screens. */
@Composable
fun ReelerCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 20.dp,
    borderColor: Color = ReelerTokens.hairline,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/** A labelled metric: kicker, value, optional sub-line. */
@Composable
fun MetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    sub: String? = null,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
) {
    Column(modifier = modifier, horizontalAlignment = horizontalAlignment) {
        Text(
            text = label.uppercase(Locale.getDefault()),
            style = ReelerTextStyles.eyebrow,
            color = ReelerTokens.muted,
            maxLines = 1,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = valueColor,
            maxLines = 1,
        )
        if (sub != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = ReelerTokens.muted,
                maxLines = 1,
            )
        }
    }
}

/** Two-state pill switch used for chart and format modes. */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(ReelerTokens.subtleFill)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val container by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                } else {
                    Color.Transparent
                },
                animationSpec = tween(180),
                label = "segment",
            )
            val content by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    ReelerTokens.muted
                },
                animationSpec = tween(180),
                label = "segmentText",
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(100.dp))
                    .background(container)
                    .clickable { onSelect(index) }
                    .defaultMinSize(minHeight = 30.dp)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = content,
                )
            }
        }
    }
}

/** Dot + label capsule for live/paused/locked state. */
@Composable
fun StatusPill(label: String, tint: Color, showDot: Boolean = true) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(tint.copy(alpha = 0.12f))
            .border(1.dp, tint.copy(alpha = 0.18f), RoundedCornerShape(100.dp))
            .padding(start = if (showDot) 9.dp else 11.dp, end = 11.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showDot) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tint),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

/** Round icon control used in app bars. */
@Composable
fun CircleIconButton(
    painter: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(ReelerTokens.subtleFill)
            .border(1.dp, ReelerTokens.hairline, CircleShape),
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(19.dp),
        )
    }
}

/** The app's primary action shape: 14 dp radius, full-width friendly. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            disabledContentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Thin vertical rule between metric cells. */
@Composable
fun MetricDivider(height: Dp = 34.dp) {
    Box(
        Modifier
            .padding(horizontal = 14.dp)
            .width(1.dp)
            .height(height)
            .background(ReelerTokens.hairline),
    )
}

/**
 * Wrist-friendly value slider with an app-styled rail and round thumb. Material 3's stock slider
 * draws a tall handle, which reads as an unstyled default next to the rest of the app.
 */
@Composable
fun ReelerSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0,
) {
    val accent = MaterialTheme.colorScheme.primary
    val rail = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val surface = MaterialTheme.colorScheme.surface
    val thumbRadius = 9.dp
    val thumbPx = with(LocalDensity.current) { thumbRadius.toPx() }
    var widthPx by remember { mutableFloatStateOf(1f) }

    fun snap(raw: Float): Float {
        val coerced = raw.coerceIn(valueRange.start, valueRange.endInclusive)
        if (steps <= 0) return coerced
        val stepSize = (valueRange.endInclusive - valueRange.start) / (steps + 1)
        val snapped = valueRange.start + Math.round((coerced - valueRange.start) / stepSize) * stepSize
        return snapped.coerceIn(valueRange.start, valueRange.endInclusive)
    }

    fun updateAt(x: Float) {
        val usable = (widthPx - 2f * thumbPx).coerceAtLeast(1f)
        val fraction = ((x - thumbPx) / usable).coerceIn(0f, 1f)
        onValueChange(snap(valueRange.start + fraction * (valueRange.endInclusive - valueRange.start)))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(valueRange, steps) { detectTapGestures { updateAt(it.x) } }
            .pointerInput(valueRange, steps) {
                detectHorizontalDragGestures(
                    onDragStart = { updateAt(it.x) },
                    onHorizontalDrag = { change, _ -> updateAt(change.position.x) },
                )
            }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, valueRange, steps)
                setProgress { target ->
                    onValueChange(snap(target))
                    true
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val railHeight = 6.dp.toPx()
            val centerY = size.height / 2f
            val startX = thumbPx
            val endX = size.width - thumbPx
            val fraction = ((value - valueRange.start) /
                (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
            val thumbX = startX + (endX - startX) * fraction

            drawRoundRect(
                color = rail,
                topLeft = Offset(startX, centerY - railHeight / 2f),
                size = Size((endX - startX).coerceAtLeast(0f), railHeight),
                cornerRadius = CornerRadius(railHeight / 2f, railHeight / 2f),
            )
            if (thumbX > startX) {
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(startX, centerY - railHeight / 2f),
                    size = Size(thumbX - startX, railHeight),
                    cornerRadius = CornerRadius(railHeight / 2f, railHeight / 2f),
                )
            }
            // A surface ring lifts the thumb off the filled rail.
            drawCircle(color = surface, radius = thumbPx + 3.dp.toPx(), center = Offset(thumbX, centerY))
            drawCircle(color = accent, radius = thumbPx, center = Offset(thumbX, centerY))
        }
    }
}

/** Centred caption used under charts and cards. */
@Composable
fun Caption(text: String, modifier: Modifier = Modifier, textAlign: TextAlign = TextAlign.Start) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelSmall,
        color = ReelerTokens.muted,
        textAlign = textAlign,
    )
}
