package com.reeler.app.feature_overlay

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.reeler.app.R
import com.reeler.app.core.data.PillDisplayMode
import kotlin.math.roundToInt

/**
 * Small pill that sits at the top centre of the screen only while the user is inside a
 * recognized short-video section. It can show either `watched / limit` or `reels left`.
 */
class ReelCounterOverlay(private val context: Context) {

    private val windowManager: WindowManager? =
        context.getSystemService(WindowManager::class.java)

    private var container: LinearLayout? = null
    private var countLabel: TextView? = null
    private var progressView: View? = null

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

        val pill = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(7), dp(14), dp(7))
            background = GradientDrawable().apply {
                cornerRadius = dp(24).toFloat()
                setColor(0xEE16101F.toInt())
                setStroke(dp(1), accent)
            }
            elevation = dp(8).toFloat()
        }

        val logo = ImageView(context).apply {
            setImageResource(R.mipmap.ic_launcher_round)
            layoutParams = LinearLayout.LayoutParams(dp(20), dp(20))
        }

        val text = TextView(context).apply {
            setTextColor(Color.WHITE)
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.02f
            setPadding(dp(8), 0, 0, 0)
        }

        pill.addView(logo)
        pill.addView(text)

        val bar = View(context).apply {
            background = GradientDrawable().apply {
                cornerRadius = dp(2).toFloat()
                setColor(accent)
            }
            layoutParams = LinearLayout.LayoutParams(0, dp(4)).apply {
                width = dp(26)
                height = dp(4)
                marginStart = dp(10)
            }
        }
        pill.addView(bar)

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
            y = dp(54)
        }

        val added = runCatching { manager.addView(pill, params) }.isSuccess
        if (!added) return

        container = pill
        countLabel = text
        progressView = bar
        update(count, limit, accent, mode)
    }

    fun update(count: Int, limit: Int, accent: Int, mode: PillDisplayMode) {
        countLabel?.text = when (mode) {
            PillDisplayMode.FRACTION -> "$count / $limit"
            PillDisplayMode.REMAINING -> "${(limit - count).coerceAtLeast(0)} left"
        }
        (progressView?.background as? GradientDrawable)?.setColor(accent)
        progressView?.alpha = if (limit > 0) {
            (0.35f + 0.65f * (count.toFloat() / limit).coerceIn(0f, 1f))
        } else {
            0.35f
        }
    }

    fun hide() {
        val view = container ?: return
        runCatching { windowManager?.removeView(view) }
        container = null
        countLabel = null
        progressView = null
    }
}
