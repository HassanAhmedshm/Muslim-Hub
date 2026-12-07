package com.muslimhub.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.repository.PrayerTimeCalculator
import com.muslimhub.app.service.AdhanPlaybackService
import com.muslimhub.app.service.NotificationHelper
import java.time.LocalDate
import java.time.ZoneId

object PrayerAlarmScheduler {

    private const val REQ_PRAYER_MAIN = 3101
    private const val REQ_PRAYER_PRE = 3102
    private const val REQ_MIDNIGHT_ROLLOVER = 3103

    fun canScheduleExactAlarms(context: Context): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleNext(context: Context) {
        val app = context.applicationContext as? MuslimHubApplication ?: return
        val settings = app.container.preferences.getSyncSettings()
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        cancelAll(context, am)

        // Always schedule a midnight refresh for widgets & next day alarms
        val midnightMillis = LocalDate.now().plusDays(1)
            .atTime(0, 1)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        scheduleAlarmAt(
            context = context,
            am = am,
            triggerAtMillis = midnightMillis,
            reqCode = REQ_MIDNIGHT_ROLLOVER,
            intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_MIDNIGHT_ROLLOVER
            }
        )

        if (!settings.prayerRemindersEnabled) return

        val now = System.currentTimeMillis()
        val upcoming = PrayerTimeCalculator.getUpcomingObligatoryPrayers(settings, now)
        val nextEnabled = upcoming.firstOrNull { (prayer, _) -> settings.isPrayerEnabled(prayer) }
            ?: return

        val (prayer, timeMillis) = nextEnabled
        scheduleAlarmAt(
            context = context,
            am = am,
            triggerAtMillis = timeMillis,
            reqCode = REQ_PRAYER_MAIN,
            intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_PRAYER_ALARM
                putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_KEY, prayer.key)
            }
        )

        if (settings.prePrayerMinutes > 0) {
            val preMillis = timeMillis - settings.prePrayerMinutes * 60_000L
            if (preMillis > now + 5_000L) {
                scheduleAlarmAt(
                    context = context,
                    am = am,
                    triggerAtMillis = preMillis,
                    reqCode = REQ_PRAYER_PRE,
                    intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                        action = PrayerAlarmReceiver.ACTION_PRE_PRAYER_ALARM
                        putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_KEY, prayer.key)
                        putExtra(PrayerAlarmReceiver.EXTRA_PRE_MINUTES, settings.prePrayerMinutes)
                    }
                )
            } else {
                // Check if the prayer after next has a future pre-prayer reminder
                val afterNext = upcoming.drop(1).firstOrNull { (p, t) ->
                    settings.isPrayerEnabled(p) && (t - settings.prePrayerMinutes * 60_000L) > now + 5_000L
                }
                if (afterNext != null) {
                    val (p2, t2) = afterNext
                    scheduleAlarmAt(
                        context = context,
                        am = am,
                        triggerAtMillis = t2 - settings.prePrayerMinutes * 60_000L,
                        reqCode = REQ_PRAYER_PRE,
                        intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                            action = PrayerAlarmReceiver.ACTION_PRE_PRAYER_ALARM
                            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_KEY, p2.key)
                            putExtra(PrayerAlarmReceiver.EXTRA_PRE_MINUTES, settings.prePrayerMinutes)
                        }
                    )
                }
            }
        }
    }

    fun triggerTestPrayerReminder(context: Context) {
        val app = context.applicationContext as? MuslimHubApplication ?: return
        val settings = app.container.preferences.getSyncSettings()
        val samplePrayer = PrayerType.ASR
        // Match real alarm behavior: no Adhan audio before location setup.
        if (settings.adhanEnabled && settings.isLocationConfigured) {
            val serviceIntent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = AdhanPlaybackService.ACTION_PLAY_ADHAN
                putExtra(AdhanPlaybackService.EXTRA_PRAYER_TYPE, samplePrayer.key)
            }
            androidx.core.content.ContextCompat.startForegroundService(context, serviceIntent)
        } else {
            NotificationHelper.showPrayerNotification(
                context = context,
                prayer = samplePrayer,
                settings = settings,
                isPreReminder = false
            )
        }
    }

    private fun cancelAll(context: Context, am: AlarmManager) {
        val reqs = listOf(
            REQ_PRAYER_MAIN to PrayerAlarmReceiver.ACTION_PRAYER_ALARM,
            REQ_PRAYER_PRE to PrayerAlarmReceiver.ACTION_PRE_PRAYER_ALARM,
            REQ_MIDNIGHT_ROLLOVER to PrayerAlarmReceiver.ACTION_MIDNIGHT_ROLLOVER
        )
        for ((code, action) in reqs) {
            val pi = PendingIntent.getBroadcast(
                context,
                code,
                Intent(context, PrayerAlarmReceiver::class.java).apply { this.action = action },
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                am.cancel(pi)
            }
        }
    }

    private fun scheduleAlarmAt(
        context: Context,
        am: AlarmManager,
        triggerAtMillis: Long,
        reqCode: Int,
        intent: Intent
    ) {
        val pi = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (canScheduleExactAlarms(context)) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }
}
