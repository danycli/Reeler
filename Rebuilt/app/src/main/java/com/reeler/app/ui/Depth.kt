package com.reeler.app.ui

import android.animation.ValueAnimator
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.reeler.app.ui.theme.ReelerTokens
import kotlinx.coroutines.delay

/** False when the user turned animations off system-wide; all depth motion then stays still. */
@Composable
fun rememberMotionEnabled(): Boolean = remember { ValueAnimator.areAnimatorsEnabled() }

/** A slab standing proud of the body: tinted cast shadow, lit top edge, shaded bottom edge. */
@Composable
fun Modifier.raised(
    shape: Shape,
    elevation: Dp = 12.dp,
    fill: Brush = ReelerTokens.slab,
): Modifier {
    val shadow = ReelerTokens.shadow
    return this
        .shadow(elevation, shape, clip = false, ambientColor = shadow, spotColor = shadow)
        .background(fill, shape)
        .border(1.dp, ReelerTokens.raisedEdge, shape)
}

/** A channel or window cut into the surface. */
@Composable
fun Modifier.recessed(
    shape: Shape,
    fill: Brush = SolidColor(ReelerTokens.recess),
): Modifier = this
    .background(fill, shape)
    .border(1.dp, ReelerTokens.recessedEdge, shape)

/** Slabs swing up into place once, in order, when a screen opens. */
@Composable
fun Modifier.settleIn(index: Int): Modifier {
    if (!rememberMotionEnabled()) return this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 45L)
        progress.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessLow))
    }
    return graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        rotationX = (1f - p) * -16f
        translationY = (1f - p) * 36.dp.toPx()
        cameraDistance = 14f * density
    }
}

/**
 * How far the phone is tipped from its resting angle, each axis in -1..1. The light on the reel
 * counter follows it. The resting angle re-centres slowly, so any way of holding the phone works.
 */
@Composable
fun rememberDeviceTilt(): State<Offset> {
    val tilt = remember { mutableStateOf(Offset.Zero) }
    val enabled = rememberMotionEnabled()
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val lifecycle = androidx.compose.ui.platform.LocalLifecycleOwner.current.lifecycle

    DisposableEffect(lifecycle, enabled) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (!enabled || manager == null || sensor == null) return@DisposableEffect onDispose { }

        val listener = object : SensorEventListener {
            private var rest: Offset? = null

            override fun onSensorChanged(event: SensorEvent) {
                val now = Offset(event.values[0], event.values[1])
                val base = rest ?: now
                rest = base + (now - base) * 0.01f
                val target = (now - base) / 4f
                val current = tilt.value
                val next = current + (Offset(
                    target.x.coerceIn(-1f, 1f),
                    target.y.coerceIn(-1f, 1f),
                ) - current) * 0.12f
                // Skip imperceptible changes so a phone on a desk does not redraw.
                if ((next - current).getDistance() > 0.004f) tilt.value = next
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME ->
                    manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
                Lifecycle.Event.ON_PAUSE -> manager.unregisterListener(listener)
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            manager.unregisterListener(listener)
        }
    }
    return tilt
}
