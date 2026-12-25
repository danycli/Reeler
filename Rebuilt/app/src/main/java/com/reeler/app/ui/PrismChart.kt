package com.reeler.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.reeler.app.core.domain.WeeklyGoalPolicy
import com.reeler.app.ui.theme.ReelerTextStyles
import com.reeler.app.ui.theme.ReelerTokens

data class PrismBar(val label: String, val value: Int, val overLimit: Boolean, val description: String)

/**
 * Seven solid bars standing on a floor, with the limit as a pane of glass passing through them.
 * The extrusion only adds depth: front faces share one baseline and one linear scale, so heights
 * stay comparable. Every column is a full-height touch target.
 */
@Composable
fun PrismChart(
    bars: List<PrismBar>,
    threshold: Int,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = WeeklyGoalPolicy.computeChartScale(bars.map { it.value }, threshold).maxScale
    val motion = rememberMotionEnabled()
    val growth = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) { growth.animateTo(1f, spring(0.82f, Spring.StiffnessLow)) }

    val measurer = rememberTextMeasurer()
    val ink = MaterialTheme.colorScheme.onSurface
    val muted = ReelerTokens.muted
    val accent = MaterialTheme.colorScheme.primary
    val alert = MaterialTheme.colorScheme.error
    val floor = ReelerTokens.recess
    val numeral = ReelerTextStyles.numeral
    val dayStyle = MaterialTheme.typography.labelMedium

    Box(modifier.fillMaxWidth().height(208.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            if (bars.isEmpty()) return@Canvas
            val depth = Offset(10.dp.toPx(), -7.dp.toPx())
            val base = size.height - 28.dp.toPx()
            val top = 28.dp.toPx()
            val slot = (size.width - depth.x) / bars.size
            val barWidth = minOf(slot * 0.5f, 28.dp.toPx())
            fun y(value: Float) = base - (base - top) * (value / scale).coerceIn(0f, 1f)

            quad(floor.copy(alpha = 0.7f), Offset(0f, base), Offset(size.width - depth.x, base), depth)

            // Back edge of the limit pane sits behind the bars, its front edge in front of them.
            val limitY = y(threshold.toFloat())
            quad(ink.copy(alpha = 0.10f), Offset(0f, limitY), Offset(size.width - depth.x, limitY), depth)

            bars.forEachIndexed { index, bar ->
                val left = slot * index + (slot - barWidth) / 2f
                val selected = index == selectedIndex
                val tint = if (bar.overLimit) alert else accent
                val face = if (selected) tint else lerp(tint, floor, 0.42f)
                val barTop = y(bar.value * growth.value)
                if (bar.value > 0) {
                    drawPrism(left, barTop, barWidth, base, depth, face)
                } else {
                    quad(face.copy(alpha = 0.5f), Offset(left, base), Offset(left + barWidth, base), depth)
                }

                val center = left + barWidth / 2f
                val number = measurer.measure(bar.value.toString(), numeral)
                drawText(
                    number,
                    color = if (selected) ink else muted,
                    topLeft = Offset(center + depth.x / 2f - number.size.width / 2f, barTop + depth.y - number.size.height - 2.dp.toPx()),
                )
                val day = measurer.measure(bar.label, dayStyle)
                drawText(
                    day,
                    color = if (selected) ink else muted,
                    topLeft = Offset(center - day.size.width / 2f, size.height - day.size.height),
                )
            }

            drawLine(
                ink.copy(alpha = 0.55f),
                Offset(0f, limitY),
                Offset(size.width - depth.x, limitY),
                1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
            )
        }
        Row(Modifier.fillMaxSize()) {
            bars.forEachIndexed { index, bar ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .selectable(selected = index == selectedIndex, role = Role.Tab) { onSelect(index) }
                        .semantics { contentDescription = bar.description },
                )
            }
        }
    }
}

private fun DrawScope.drawPrism(left: Float, top: Float, width: Float, base: Float, depth: Offset, face: Color) {
    val right = left + width
    val side = Path().apply {
        moveTo(right, base)
        lineTo(right, top)
        lineTo(right + depth.x, top + depth.y)
        lineTo(right + depth.x, base + depth.y)
        close()
    }
    drawPath(side, Brush.verticalGradient(listOf(lerp(face, Color.Black, 0.28f), lerp(face, Color.Black, 0.52f)), top, base))
    drawRect(
        Brush.verticalGradient(listOf(lerp(face, Color.White, 0.14f), lerp(face, Color.Black, 0.14f)), top, base),
        Offset(left, top),
        Size(width, base - top),
    )
    quad(lerp(face, Color.White, 0.45f), Offset(left, top), Offset(right, top), depth)
}

/** Parallelogram from the front edge [a]..[b] back along [depth]. */
private fun DrawScope.quad(color: Color, a: Offset, b: Offset, depth: Offset) {
    drawPath(
        Path().apply {
            moveTo(a.x, a.y)
            lineTo(b.x, b.y)
            lineTo(b.x + depth.x, b.y + depth.y)
            lineTo(a.x + depth.x, a.y + depth.y)
            close()
        },
        color,
    )
}
