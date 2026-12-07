package com.muslimhub.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

object WidgetUpdater {

    fun updateAll(context: Context) {
        updatePrayerWidget(context)
        updateHadithWidget(context)
        updateDhikrWidget(context)
    }

    fun updatePrayerWidget(context: Context) {
        updateProvider(context, PrayerTimesWidgetProvider::class.java)
    }

    fun updateHadithWidget(context: Context) {
        updateProvider(context, RandomHadithWidgetProvider::class.java)
    }

    fun updateDhikrWidget(context: Context) {
        updateProvider(context, RandomDhikrWidgetProvider::class.java)
    }

    private fun updateProvider(context: Context, cls: Class<*>) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, cls))
        if (ids.isEmpty()) return
        val intent = Intent(context, cls).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        }
        context.sendBroadcast(intent)
    }
}
