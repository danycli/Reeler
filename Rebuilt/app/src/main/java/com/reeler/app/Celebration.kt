package com.reeler.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.reeler.app.ui.Slab
import com.reeler.app.ui.SlabTitle
import com.reeler.app.ui.rememberMotionEnabled
import com.reeler.app.ui.settleIn
import com.reeler.app.ui.theme.ReelerTokens
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

/** Full-week moment: lit film frames tumble past while the card stays readable, then it leaves. */
@Composable
fun StreakCelebration(onDone: () -> Unit) {
    val motion = rememberMotionEnabled()
    val haptics = LocalHapticFeedback.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        if (motion) progress.animateTo(1f, tween(3200, easing = LinearEasing)) else delay(4000)
        onDone()
    }
    val accent = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onSurface
    val frames = remember {
        val random = Random(7)
        List(42) { FilmFrame(random.nextFloat(), random.nextFloat() * 0.6f, 0.9f + random.nextFloat() * 0.6f, 2f + random.nextFloat() * 4f) }
    }
    Box(Modifier.fillMaxSize()) {
        if (motion) {
            Canvas(Modifier.fillMaxSize()) {
                frames.forEachIndexed { index, frame ->
                    val y = (-0.6f + frame.start + frame.speed * 1.4f * progress.value) * size.height
                    val turn = progress.value * frame.spin * 6.28f + index
                    val facing = cos(turn)
                    val center = Offset((frame.x + 0.02f * sin(turn)) * size.width, y)
                    val frameSize = Size(9.dp.toPx(), 16.dp.toPx())
                    withTransform({
                        rotate(20f * sin(turn * 0.5f), center)
                        scale(1f, facing, center)
                    }) {
                        drawRoundRect(
                            color = lerp(Color.Black, if (index % 3 == 0) ink else accent, 0.45f + 0.55f * facing * facing),
                            topLeft = Offset(center.x - frameSize.width / 2, center.y - frameSize.height / 2),
                            size = frameSize,
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                        )
                    }
                }
            }
        }
        Slab(
            Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(16.dp)
                .settleIn(0),
        ) {
            SlabTitle("Seven days under your limit")
            Spacer(Modifier.height(8.dp))
            Text(
                text = "A full week, every day kept. That time was yours.",
                style = MaterialTheme.typography.bodyMedium,
                color = ReelerTokens.muted,
            )
        }
    }
}

private data class FilmFrame(val x: Float, val start: Float, val speed: Float, val spin: Float)
