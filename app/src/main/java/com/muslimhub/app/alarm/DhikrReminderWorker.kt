package com.muslimhub.app.alarm

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.service.NotificationHelper
import java.time.LocalTime

class DhikrReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? MuslimHubApplication ?: return Result.success()
        val prefs = app.container.preferences
        val settings = prefs.getSyncSettings()
        if (!settings.dhikrRemindersEnabled) return Result.success()

        if (settings.quietHoursEnabled) {
            val currentHour = LocalTime.now().hour
            if (isInQuietHours(currentHour, settings.quietStartHour, settings.quietEndHour)) {
                return Result.success()
            }
        }

        val pool = app.container.azkarRepository.getShortDhikrPool()
        if (pool.isEmpty()) return Result.success()

        val nextIdx = (prefs.getLastDhikrIndex() + 1) % pool.size
        prefs.setLastDhikrIndex(nextIdx)
        NotificationHelper.showDhikrNotification(applicationContext, pool[nextIdx], settings)

        return Result.success()
    }

    companion object {
        fun isInQuietHours(currentHour: Int, startHour: Int, endHour: Int): Boolean {
            if (startHour == endHour) return false
            return if (startHour < endHour) {
                currentHour in startHour until endHour
            } else {
                // Overnight window e.g. 22..6
                currentHour >= startHour || currentHour < endHour
            }
        }
    }
}
