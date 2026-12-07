package com.muslimhub.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.muslimhub.app.MainActivity
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.R
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.repository.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class PrayerTimesWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        // Rebuild with the compact or regular layout as soon as the user resizes.
        updateSingleWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_PRAYER) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                android.content.ComponentName(context, PrayerTimesWidgetProvider::class.java)
            )
            onUpdate(context, manager, ids)
        }
    }

    companion object {
        const val ACTION_REFRESH_PRAYER = "com.muslimhub.app.widget.ACTION_REFRESH_PRAYER"

        private const val COMPACT_WIDTH_DP = 240
        private const val COMPACT_HEIGHT_DP = 90

        fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val app = context.applicationContext as? MuslimHubApplication ?: return
            val settings = app.container.preferences.getSyncSettings()
            val lang = settings.language
            val isArabic = lang == AppLanguage.ARABIC
            val now = System.currentTimeMillis()
            val schedule = PrayerTimeCalculator.calculateForDate(settings, LocalDate.now(), now)

            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            val compact = (minWidth in 1 until COMPACT_WIDTH_DP) ||
                (minHeight in 1 until COMPACT_HEIGHT_DP)

            val layoutId = if (compact) {
                R.layout.widget_prayer_times_compact
            } else {
                R.layout.widget_prayer_times
            }
            val views = RemoteViews(context.packageName, layoutId)
            views.setTextViewText(R.id.widget_prayer_city, settings.cityDisplayName(lang))

            val locale = if (isArabic) Locale("ar") else Locale.getDefault()
            val is24Hour = DateFormat.is24HourFormat(context)
            val nextFmt = SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm a", locale)
            val slotFmt = SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm", locale)

            val nextName = schedule.nextPrayer.localizedName(lang)
            val nextTimeStr = nextFmt.format(Date(schedule.nextPrayerTimeMillis))
            views.setTextViewText(R.id.widget_prayer_next, "$nextName • $nextTimeStr")

            val diffMin = ((schedule.nextPrayerTimeMillis - now).coerceAtLeast(0L) / 60_000L)
            val hrs = diffMin / 60L
            val mins = diffMin % 60L
            val countdownText = when {
                diffMin <= 0L -> if (isArabic) "الآن" else "now"
                hrs > 0L -> if (isArabic) "بعد ${hrs}س ${mins}د" else "in ${hrs}h ${mins}m"
                else -> if (isArabic) "بعد ${mins}د" else "in ${mins}m"
            }
            views.setTextViewText(R.id.widget_prayer_countdown, countdownText)

            val normalLabelColor = ContextCompat.getColor(context, R.color.widget_text_secondary)
            val normalTimeColor = ContextCompat.getColor(context, R.color.widget_text_primary)
            val activeTextColor = ContextCompat.getColor(context, R.color.widget_on_primary)

            val slotIds = mapOf(
                PrayerType.FAJR to Triple(R.id.slot_fajr, R.id.label_fajr, R.id.time_fajr),
                PrayerType.DHUHR to Triple(R.id.slot_dhuhr, R.id.label_dhuhr, R.id.time_dhuhr),
                PrayerType.ASR to Triple(R.id.slot_asr, R.id.label_asr, R.id.time_asr),
                PrayerType.MAGHRIB to Triple(R.id.slot_maghrib, R.id.label_maghrib, R.id.time_maghrib),
                PrayerType.ISHA to Triple(R.id.slot_isha, R.id.label_isha, R.id.time_isha)
            )

            for ((type, ids) in slotIds) {
                val (containerId, labelId, timeId) = ids
                val item = schedule.items.firstOrNull { it.type == type }
                views.setTextViewText(labelId, type.localizedName(lang))
                views.setTextViewText(
                    timeId,
                    item?.let { slotFmt.format(Date(it.timeMillis)) } ?: "--:--"
                )
                val isNext = schedule.nextPrayer == type
                if (isNext) {
                    views.setInt(containerId, "setBackgroundResource", R.drawable.widget_active_slot_bg)
                    views.setTextColor(labelId, activeTextColor)
                    views.setTextColor(timeId, activeTextColor)
                } else {
                    views.setInt(containerId, "setBackgroundResource", 0)
                    views.setTextColor(labelId, normalLabelColor)
                    views.setTextColor(timeId, normalTimeColor)
                }
            }

            // Root click -> open app Home tab
            val openIntent = PendingIntent.getActivity(
                context,
                401,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(MainActivity.EXTRA_NAV_DEST, MainActivity.DEST_HOME)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_prayer_root, openIntent)

            // Refresh button
            val refreshIntent = PendingIntent.getBroadcast(
                context,
                402,
                Intent(context, PrayerTimesWidgetProvider::class.java).apply {
                    action = ACTION_REFRESH_PRAYER
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_prayer_refresh, refreshIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
