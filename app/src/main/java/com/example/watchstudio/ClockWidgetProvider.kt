package com.example.watchstudio

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }
    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val theme = ConfigureWidgetActivity.getTheme(context, id)
            val views = RemoteViews(context.packageName, R.layout.widget_clock)
            views.setInt(R.id.widget_root, "setBackgroundColor", theme.background)
            views.setTextColor(R.id.widget_time, theme.time)
            views.setTextColor(R.id.widget_date, theme.date)
            views.setTextViewText(R.id.widget_date, SimpleDateFormat("EEEE  •  d MMMM", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault()))
            manager.updateAppWidget(id, views)
        }
    }
}
