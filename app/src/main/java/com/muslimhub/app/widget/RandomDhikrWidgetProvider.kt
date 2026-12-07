package com.muslimhub.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.muslimhub.app.MainActivity
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.R
import com.muslimhub.app.core.localization.AppStringsProvider
import com.muslimhub.app.data.model.AppLanguage
import kotlin.random.Random

class RandomDhikrWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId, forceNew = false)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        updateSingleWidget(context, appWidgetManager, appWidgetId, forceNew = false)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_DHIKR) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, RandomDhikrWidgetProvider::class.java)
            )
            for (id in ids) {
                updateSingleWidget(context, manager, id, forceNew = true)
            }
        }
    }

    companion object {
        const val ACTION_NEXT_DHIKR = "com.muslimhub.app.widget.ACTION_NEXT_DHIKR"

        private const val NARROW_WIDTH_DP = 220
        private const val SHORT_HEIGHT_DP = 120

        fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            forceNew: Boolean
        ) {
            val app = context.applicationContext as? MuslimHubApplication ?: return
            val prefs = app.container.preferences
            val settings = prefs.getSyncSettings()
            val lang = settings.language
            val strings = AppStringsProvider.forLanguage(lang)
            val pool = app.container.azkarRepository.getShortDhikrPool()
            if (pool.isEmpty()) return

            val currentId = prefs.getWidgetDhikrId()
            val selected = if (forceNew || currentId < 0) {
                val filtered = pool.filter { it.id != currentId }.ifEmpty { pool }
                filtered[Random.nextInt(filtered.size)].also { prefs.setWidgetDhikrId(it.id) }
            } else {
                pool.firstOrNull { it.id == currentId } ?: pool.first()
            }

            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            val narrow = minWidth in 1 until NARROW_WIDTH_DP
            val short = minHeight in 1 until SHORT_HEIGHT_DP

            val views = RemoteViews(context.packageName, R.layout.widget_random_dhikr)
            views.setTextViewText(R.id.widget_dhikr_badge, strings.widgetDhikrBadge)
            views.setTextViewText(R.id.widget_dhikr_repeat, "×${selected.repeat}")
            views.setTextViewText(R.id.widget_dhikr_arabic, selected.arabic)

            views.setTextViewTextSize(
                R.id.widget_dhikr_arabic,
                TypedValue.COMPLEX_UNIT_SP,
                when {
                    minHeight >= 240 -> 20f
                    minHeight >= 160 -> 18f
                    narrow -> 14f
                    else -> 16f
                }
            )
            views.setTextViewTextSize(
                R.id.widget_dhikr_translation,
                TypedValue.COMPLEX_UNIT_SP,
                when {
                    minHeight >= 240 -> 13f
                    minHeight >= 160 -> 12f
                    narrow -> 10f
                    else -> 11f
                }
            )

            if (lang == AppLanguage.ARABIC || short) {
                views.setViewVisibility(R.id.widget_dhikr_translation, View.GONE)
            } else {
                views.setViewVisibility(R.id.widget_dhikr_translation, View.VISIBLE)
                views.setTextViewText(R.id.widget_dhikr_translation, selected.translationEn)
            }

            // Root tap opens Azkhar tab
            val openIntent = PendingIntent.getActivity(
                context,
                405,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(MainActivity.EXTRA_NAV_DEST, MainActivity.DEST_AZKAR)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_dhikr_root, openIntent)

            // Shuffle button
            val nextIntent = PendingIntent.getBroadcast(
                context,
                406,
                Intent(context, RandomDhikrWidgetProvider::class.java).apply {
                    action = ACTION_NEXT_DHIKR
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_dhikr_next, nextIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
