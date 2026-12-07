package com.muslimhub.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.service.AdhanPlaybackService
import com.muslimhub.app.service.NotificationHelper
import com.muslimhub.app.widget.WidgetUpdater

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? MuslimHubApplication ?: return
        val settings = app.container.preferences.getSyncSettings()

        when (intent.action) {
            ACTION_PRAYER_ALARM -> {
                val prayer = PrayerType.fromKey(intent.getStringExtra(EXTRA_PRAYER_KEY))
                if (settings.prayerRemindersEnabled && settings.isPrayerEnabled(prayer)) {
                    // Adhan stays silent until the user finishes location setup and opts in.
                    if (settings.adhanEnabled && settings.isLocationConfigured) {
                        val svc = Intent(context, AdhanPlaybackService::class.java).apply {
                            action = AdhanPlaybackService.ACTION_PLAY_ADHAN
                            putExtra(AdhanPlaybackService.EXTRA_PRAYER_TYPE, prayer.key)
                        }
                        ContextCompat.startForegroundService(context, svc)
                    } else {
                        NotificationHelper.showPrayerNotification(
                            context = context,
                            prayer = prayer,
                            settings = settings,
                            isPreReminder = false
                        )
                    }
                }
            }
            ACTION_PRE_PRAYER_ALARM -> {
                val prayer = PrayerType.fromKey(intent.getStringExtra(EXTRA_PRAYER_KEY))
                val preMin = intent.getIntExtra(EXTRA_PRE_MINUTES, settings.prePrayerMinutes)
                if (settings.prayerRemindersEnabled && settings.isPrayerEnabled(prayer) && preMin > 0) {
                    NotificationHelper.showPrayerNotification(
                        context = context,
                        prayer = prayer,
                        settings = settings,
                        isPreReminder = true,
                        preMinutes = preMin
                    )
                }
            }
        }

        WidgetUpdater.updateAll(context)
        PrayerAlarmScheduler.scheduleNext(context)
    }

    companion object {
        const val ACTION_PRAYER_ALARM = "com.muslimhub.app.alarm.PRAYER_ALARM"
        const val ACTION_PRE_PRAYER_ALARM = "com.muslimhub.app.alarm.PRE_PRAYER_ALARM"
        const val ACTION_MIDNIGHT_ROLLOVER = "com.muslimhub.app.alarm.MIDNIGHT_ROLLOVER"
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
    }
}
