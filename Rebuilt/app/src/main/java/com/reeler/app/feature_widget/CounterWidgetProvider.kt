package com.reeler.app.feature_widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.reeler.app.MainActivity
import com.reeler.app.R
import com.reeler.app.core.data.Prefs
import com.reeler.app.ui.theme.AppTheme

/** Home-screen counter: themed card, count, remaining budget and today's progress. */
class CounterWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val views = buildViews(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {

        private const val STATUS_ERROR = 0xFFFF7A7A.toInt()

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(context, CounterWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            val views = buildViews(context)
            ids.forEach { manager.updateAppWidget(it, views) }
        }

        private fun buildViews(context: Context): RemoteViews {
            val prefs = Prefs.get(context)
            val theme = AppTheme.from(prefs.themeKey)
            val limit = prefs.dailyLimit.coerceAtLeast(1)
            val count = prefs.todayCount()
            val remaining = (limit - count).coerceAtLeast(0)
            val locked = prefs.isLocked()
            val countingOff = !prefs.countingEnabled

            val views = RemoteViews(context.packageName, R.layout.widget_counter)
            views.setInt(R.id.widget_root, "setBackgroundResource", backgroundFor(theme))

            views.setTextViewText(R.id.widget_count, count.toString())
            views.setTextColor(R.id.widget_count, if (locked) STATUS_ERROR else theme.accent)

            views.setTextViewText(
                R.id.widget_remaining,
                context.getString(R.string.widget_remaining_value, limit),
            )
            views.setTextColor(R.id.widget_remaining, theme.muted)

            views.setTextViewText(
                R.id.widget_limit,
                context.getString(R.string.widget_limit_value, limit),
            )
            views.setTextColor(R.id.widget_limit, theme.muted)
            views.setTextColor(R.id.widget_title, theme.muted)

            val status = when {
                countingOff -> context.getString(R.string.widget_status_counting_off)
                locked -> context.getString(R.string.widget_status_limit_reached)
                else -> context.getString(R.string.widget_status_remaining, remaining)
            }
            views.setTextViewText(R.id.widget_label, status)
            views.setTextColor(
                R.id.widget_label,
                if (countingOff || locked) STATUS_ERROR else theme.muted,
            )

            views.setProgressBar(R.id.widget_progress, limit, count.coerceAtMost(limit), false)
            views.setOnClickPendingIntent(R.id.widget_root, launchIntent(context))
            return views
        }

        private fun backgroundFor(theme: AppTheme): Int = when (theme) {
            AppTheme.PURPLE -> R.drawable.widget_bg_purple
            AppTheme.EMERALD -> R.drawable.widget_bg_emerald
            AppTheme.MIDNIGHT -> R.drawable.widget_bg_midnight
            AppTheme.SUNSET -> R.drawable.widget_bg_sunset
        }

        private fun launchIntent(context: Context): PendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
    }
}
