package com.reeler.app.feature_widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.widget.RemoteViews
import com.reeler.app.MainActivity
import com.reeler.app.R
import com.reeler.app.core.data.Prefs
import com.reeler.app.services.ReelsAccessibilityService
import com.reeler.app.ui.theme.AppTheme

/** Home-screen counter: themed card, count, remaining budget and today's progress. */
class CounterWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { update(context, appWidgetManager, it) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) = update(context, appWidgetManager, appWidgetId)

    companion object {
        private const val TALL_DP = 140

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(context, CounterWidgetProvider::class.java)
            )
            ids.forEach { update(context, manager, it) }
        }

        private fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val height = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
            manager.updateAppWidget(id, buildViews(context, tall = height >= TALL_DP))
        }

        private fun buildViews(context: Context, tall: Boolean): RemoteViews {
            val prefs = Prefs.get(context)
            val theme = AppTheme.from(prefs.themeKey)
            val limit = prefs.dailyLimit.coerceAtLeast(1)
            val count = prefs.todayCount()
            val remaining = (limit - count).coerceAtLeast(0)
            val locked = prefs.isLocked()
            val countingOff = !ReelsAccessibilityService.isEnabled(context) || !prefs.mayWatch()

            val views = RemoteViews(context.packageName, R.layout.widget_counter)
            views.setInt(R.id.widget_root, "setBackgroundResource", backgroundFor(theme))

            views.setTextViewText(R.id.widget_count, count.toString())
            views.setTextViewTextSize(R.id.widget_count, TypedValue.COMPLEX_UNIT_SP, if (tall) 48f else 32f)
            views.setTextColor(R.id.widget_count, if (locked) AppTheme.ALERT else theme.ink)

            views.setTextViewText(
                R.id.widget_remaining,
                context.getString(R.string.widget_remaining_value, limit),
            )
            views.setTextColor(R.id.widget_remaining, theme.muted)

            val status = when {
                countingOff -> context.getString(R.string.widget_status_counting_off)
                locked -> context.getString(R.string.widget_status_limit_reached)
                else -> context.getString(R.string.widget_status_remaining, remaining)
            }
            views.setTextViewText(R.id.widget_label, status)
            views.setTextColor(
                R.id.widget_label,
                if (countingOff || locked) AppTheme.ALERT else theme.muted,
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
