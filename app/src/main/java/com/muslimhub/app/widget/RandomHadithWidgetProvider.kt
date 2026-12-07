package com.muslimhub.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.widget.RemoteViews
import com.muslimhub.app.MainActivity
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.R
import com.muslimhub.app.core.localization.AppStringsProvider
import com.muslimhub.app.data.model.AppLanguage
import kotlin.random.Random

class RandomHadithWidgetProvider : AppWidgetProvider() {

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
        if (intent.action == ACTION_NEXT_HADITH) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, RandomHadithWidgetProvider::class.java)
            )
            for (id in ids) {
                updateSingleWidget(context, manager, id, forceNew = true)
            }
        }
    }

    companion object {
        const val ACTION_NEXT_HADITH = "com.muslimhub.app.widget.ACTION_NEXT_HADITH"

        private const val NARROW_WIDTH_DP = 220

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
            val shorts = app.container.hadithRepository.getShortHadithsSync()
            if (shorts.isEmpty()) return

            val currentId = prefs.getWidgetHadithId()
            val selected = if (forceNew || currentId == null) {
                val filtered = shorts.filter { it.id != currentId }.ifEmpty { shorts }
                filtered[Random.nextInt(filtered.size)].also { prefs.setWidgetHadithId(it.id) }
            } else {
                shorts.firstOrNull { it.id == currentId } ?: shorts.first()
            }

            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            val narrow = minWidth in 1 until NARROW_WIDTH_DP

            val views = RemoteViews(context.packageName, R.layout.widget_random_hadith)
            views.setTextViewText(R.id.widget_hadith_badge, strings.widgetHadithBadge)
            val attribution = selected.localizedAttribution(lang)
            val grade = selected.localizedGrade(lang)
            views.setTextViewText(
                R.id.widget_hadith_source,
                listOf(attribution, grade).filter { it.isNotBlank() }.joinToString(" • ")
            )
            val body = if (lang == AppLanguage.ARABIC) {
                selected.arabicText
            } else {
                selected.englishTranslation
            }
            views.setTextViewText(R.id.widget_hadith_body, body)

            // Keep the body readable at every size; XML maxLines clips gracefully.
            views.setTextViewTextSize(
                R.id.widget_hadith_body,
                TypedValue.COMPLEX_UNIT_SP,
                when {
                    minHeight >= 240 -> 15f
                    minHeight >= 160 -> 14f
                    narrow -> 12f
                    else -> 13f
                }
            )
            if (narrow) {
                views.setTextViewTextSize(
                    R.id.widget_hadith_source,
                    TypedValue.COMPLEX_UNIT_SP,
                    10f
                )
            }

            // Tap opens HadithDetailScreen for this specific hadith
            val openIntent = PendingIntent.getActivity(
                context,
                403 + appWidgetId,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(MainActivity.EXTRA_NAV_DEST, MainActivity.DEST_HADITH_DETAIL)
                    putExtra(MainActivity.EXTRA_HADITH_ID, selected.id)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_hadith_root, openIntent)

            // Next random hadith
            val nextIntent = PendingIntent.getBroadcast(
                context,
                404,
                Intent(context, RandomHadithWidgetProvider::class.java).apply {
                    action = ACTION_NEXT_HADITH
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_hadith_next, nextIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
