package com.reeler.app.feature_overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.reeler.app.R
import com.reeler.app.core.data.PillDisplayMode
import kotlin.math.roundToInt

/**
 * Pill that sits at the top of the screen only inside a recognized short-video section:
 * a progress ring, the count in the app's display face, and the limit or remaining budget.
 */
class ReelCounterOverlay(private val context: Context) {

    private val windowManager: WindowManager? =
        context.getSystemService(WindowManager::class.java)

    private var container: LinearLayout? = null
    private var ring: CounterRingView? = null
    private var valueLabel: TextView? = null
    private var suffixLabel: TextView? = null

    private fun dp(value: Int): Int =
        (value * context.resources.displayMetrics.density).roundToInt()

    fun show(count: Int, limit: Int, accent: Int, mode: PillDisplayMode) {
        if (!Settings.canDrawOverlays(context)) return
        val manager = windowManager ?: return

        val existing = container
        if (existing != null) {
            update(count, limit, accent, mode)
            return
        }

        val displayFace = ResourcesCompat.getFont(context, R.font.space_grotesk_600)
            ?: Typeface.DEFAULT_BOLD
        val textFace = ResourcesCompat.getFont(context, R.font.inter_500)
            ?: Typeface.DEFAULT

        val pill = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(9), dp(6), dp(14), dp(6))
            background = GradientDrawable().apply {
                cornerRadius = dp(30).toFloat()
                setColor(SURFACE)
                setStroke(dp(1), withAlpha(accent, 0.55f))
            }
        }

        val ringView = CounterRingView(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(30), dp(30))
            accentColor = accent
        }

        val value = TextView(context).apply {
            setTextColor(accent)
            textSize = 16f
            typeface = displayFace
            includeFontPadding = false
            letterSpacing = 0.01f
            setPadding(dp(9), 0, 0, 0)
        }

        val suffix = TextView(context).apply {
            setTextColor(SUFFIX_COLOR)
            textSize = 11.5f
            typeface = textFace
            includeFontPadding = false
            setPadding(dp(5), 0, 0, dp(1))
        }

        pill.addView(ringView)
        pill.addView(value)
        pill.addView(suffix)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(50)
        }

        val added = runCatching { manager.addView(pill, params) }.isSuccess
        if (!added) return

        container = pill
        ring = ringView
        valueLabel = value
        suffixLabel = suffix
        update(count, limit, accent, mode)
    }

    fun update(count: Int, limit: Int, accent: Int, mode: PillDisplayMode) {
        val safeLimit = limit.coerceAtLeast(1)
        val fraction = (count.toFloat() / safeLimit).coerceIn(0f, 1f)
        val remaining = (safeLimit - count).coerceAtLeast(0)

        ring?.apply {
            this.fraction = fraction
            accentColor = accent
            invalidate()
        }
        valueLabel?.apply {
            text = when (mode) {
                PillDisplayMode.FRACTION -> count.toString()
                PillDisplayMode.REMAINING -> remaining.toString()
            }
            setTextColor(accent)
        }
        suffixLabel?.text = when (mode) {
            PillDisplayMode.FRACTION -> "/ $limit"
            PillDisplayMode.REMAINING -> "left"
        }
        (container?.background as? GradientDrawable)?.let { background ->
            background.setColor(SURFACE)
            background.setStroke(dp(1), withAlpha(accent, 0.55f))
        }
    }

    fun hide() {
        val view = container ?: return
        runCatching { windowManager?.removeView(view) }
        container = null
        ring = null
        valueLabel = null
        suffixLabel = null
    }

    /** Ring gauge around the counter: 3 dp arc, rounded caps, no tick marks at pill size. */
    private class CounterRingView(context: Context) : View(context) {

        var fraction: Float = 0f
        var accentColor: Int = Color.WHITE

        private val stroke = 3f * resources.displayMetrics.density
        private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
        }
        private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = 0x33FFFFFF
        }

        override fun onDraw(canvas: Canvas) {
            val side = minOf(width, height).toFloat() - stroke
            if (side <= 0f) return
            val left = (width - side) / 2f
            val top = (height - side) / 2f
            canvas.drawArc(left, top, left + side, top + side, -90f, 360f, false, trackPaint)
            if (fraction > 0f) {
                progressPaint.color = accentColor
                canvas.drawArc(
                    left,
                    top,
                    left + side,
                    top + side,
                    -90f,
                    360f * fraction.coerceIn(0f, 1f),
                    false,
                    progressPaint,
                )
            }
        }
    }

    private companion object {
        const val SURFACE = 0xF20E0B14.toInt()
        const val SUFFIX_COLOR = 0xFF9C93AC.toInt()

        fun withAlpha(color: Int, alpha: Float): Int {
            val a = (alpha.coerceIn(0f, 1f) * 255f).roundToInt()
            return (color and 0x00FFFFFF) or (a shl 24)
        }
    }
}
