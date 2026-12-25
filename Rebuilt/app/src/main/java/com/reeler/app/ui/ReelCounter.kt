package com.reeler.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reeler.app.ui.theme.DisplayFont
import com.reeler.app.ui.theme.ReelerTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

private const val DIGIT_STEP_DEG = 62f
private const val PERFORATION_STEP_DEG = 31f

/**
 * Reeler's mechanical counter: digit wheels on one film reel, with sprocket holes down both edges.
 * Each digit is projected onto a cylinder, so it foreshortens and dims as it rolls out of the
 * light. Turning works like an odometer: a wheel only moves while the wheel to its right wraps.
 */
@Composable
fun ReelCounter(
    value: Int,
    description: String,
    modifier: Modifier = Modifier,
    height: Dp = 176.dp,
    minDigits: Int = 2,
    ink: Color = MaterialTheme.colorScheme.onSurface,
    tilt: State<Offset> = remember { mutableStateOf(Offset.Zero) },
) {
    val target = value.coerceAtLeast(0)
    val digits = maxOf(minDigits, target.toString().length)
    val motion = rememberMotionEnabled()
    val shown = remember { Animatable(if (motion) (target - 3).coerceAtLeast(0).toFloat() else target.toFloat()) }
    LaunchedEffect(target) {
        if (motion) {
            shown.animateTo(target.toFloat(), spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessVeryLow))
        } else {
            shown.snapTo(target.toFloat())
        }
    }

    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val glyphs = remember(height, density) {
        val style = TextStyle(
            fontFamily = DisplayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = with(density) { (height * 0.66f).toSp() },
            fontFeatureSettings = "tnum",
        )
        List(10) { measurer.measure(it.toString(), style) }
    }

    val lit = Color(ReelerTokens.theme.surfaceTop)
    val shade = ReelerTokens.recess
    val wheel = height * 0.54f
    val edge = height * 0.17f

    Box(
        modifier = modifier
            .clearAndSetSemantics { contentDescription = description }
            .graphicsLayer {
                rotationY = tilt.value.x * -5f
                rotationX = tilt.value.y * 4f
                cameraDistance = 16f * this.density
            }
            .width(wheel * digits + edge * 2 + 16.dp)
            .height(height + 16.dp)
            .raised(RoundedCornerShape(28.dp), elevation = 20.dp)
            .padding(8.dp)
            .recessed(RoundedCornerShape(20.dp)),
    ) {
        Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp))) {
            // The lamp sits just above centre and slides as the phone tips.
            val lamp = (0.42f + tilt.value.y * 0.12f).coerceIn(0.25f, 0.6f)
            drawRect(
                Brush.verticalGradient(
                    0f to lerp(shade, Color.Black, 0.35f),
                    lamp to lerp(lit, Color.White, 0.10f),
                    1f to lerp(shade, Color.Black, 0.45f),
                ),
            )

            val position = shown.value
            val edgePx = edge.toPx()
            drawPerforations(position, edgePx * 0.5f, edgePx, shade)
            drawPerforations(position, size.width - edgePx * 0.5f, edgePx, shade)

            val wheelPx = (size.width - edgePx * 2) / digits
            repeat(digits) { index ->
                val left = edgePx + wheelPx * index
                drawWheel(left, wheelPx, wheelPosition(position, digits - 1 - index), glyphs, ink)
            }
            // Split lines between wheels: a dark gap with a lit right-hand lip.
            for (index in 0..digits) {
                val x = edgePx + wheelPx * index
                drawRect(Color.Black.copy(alpha = 0.45f), Offset(x - 1.dp.toPx(), 0f), Size(2.dp.toPx(), size.height))
                drawRect(Color.White.copy(alpha = 0.10f), Offset(x + 1.dp.toPx(), 0f), Size(1.dp.toPx(), size.height))
            }
            // The housing throws shade onto the reel at both lips.
            drawRect(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.55f),
                    0.22f to Color.Transparent,
                    0.80f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.50f),
                ),
            )
        }
    }
}

/** Position of the wheel for 10^[place]; fractional while the wheel to its right passes 9 to 0. */
internal fun wheelPosition(value: Float, place: Int): Float {
    val unit = 10f.pow(place)
    val turns = floor(value / unit)
    val remainder = value - turns * unit
    return turns + (remainder - (unit - 1f)).coerceAtLeast(0f)
}

private fun DrawScope.drawWheel(
    left: Float,
    width: Float,
    position: Float,
    glyphs: List<TextLayoutResult>,
    ink: Color,
) {
    val radius = size.height * 0.56f
    val centerY = size.height / 2f
    val nearest = floor(position).toInt()
    clipRect(left = left, right = left + width) {
        for (step in nearest - 1..nearest + 2) {
            val degrees = (step - position) * DIGIT_STEP_DEG
            if (degrees <= -88f || degrees >= 88f) continue
            val radians = degrees * PI.toFloat() / 180f
            val facing = cos(radians)
            val glyph = glyphs[step.mod(10)]
            val y = centerY + radius * sin(radians)
            withTransform({
                translate(left + width / 2f - glyph.size.width / 2f, y - glyph.size.height / 2f)
                scale(1f, facing, Offset(glyph.size.width / 2f, glyph.size.height / 2f))
            }) {
                // A hairline of shade under the glyph makes it read as engraved, then the lit face.
                drawText(glyph, Color.Black, Offset(0f, 2.dp.toPx()), alpha = 0.35f * facing)
                drawText(glyph, ink, alpha = facing * facing)
            }
        }
    }
}

private fun DrawScope.drawPerforations(position: Float, centerX: Float, edge: Float, hole: Color) {
    val radius = size.height * 0.56f
    val width = edge * 0.40f
    val holeHeight = size.height * 0.085f
    val offset = (position * DIGIT_STEP_DEG).mod(PERFORATION_STEP_DEG)
    for (step in -3..4) {
        val degrees = step * PERFORATION_STEP_DEG - offset
        if (degrees <= -86f || degrees >= 86f) continue
        val radians = degrees * PI.toFloat() / 180f
        val facing = cos(radians)
        val h = holeHeight * facing
        val top = size.height / 2f + radius * sin(radians) - h / 2f
        val corner = CornerRadius(width * 0.24f, h * 0.24f)
        drawRoundRect(
            Color.White.copy(alpha = 0.28f * facing),
            Offset(centerX - width / 2f, top + 1.dp.toPx()),
            Size(width, h),
            corner,
        )
        drawRoundRect(lerp(hole, Color.Black, 0.45f), Offset(centerX - width / 2f, top), Size(width, h), corner)
    }
}
