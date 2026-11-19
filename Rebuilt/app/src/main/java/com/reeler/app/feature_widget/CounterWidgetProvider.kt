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

/** Rebuilt from the app's reels-counter widget provider. */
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
            val limit = prefs.effectiveLimit().coerceAtLeast(1)
            val count = prefs.todayCount()

            val views = RemoteViews(context.packageName, R.layout.widget_counter)
            views.setTextViewText(R.id.widget_count, count.toString())
            views.setTextColor(R.id.widget_count, theme.accent)
            views.setTextViewText(
                R.id.widget_limit,
                context.getString(R.string.home_limit_label, prefs.effectiveLimit()),
            )
            views.setTextViewText(
                R.id.widget_label,
                if (!prefs.countingEnabled) {
                    context.getString(R.string.buddy_widget_label_counting_off)
                } else {
                    context.getString(R.string.buddy_widget_label_reels_today)
                },
            )
            views.setProgressBar(R.id.widget_progress, limit, count.coerceAtMost(limit), false)
            views.setOnClickPendingIntent(R.id.widget_root, launchIntent(context))
            return views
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
