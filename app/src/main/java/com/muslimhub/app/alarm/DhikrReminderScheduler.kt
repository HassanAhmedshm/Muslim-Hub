package com.muslimhub.app.alarm

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.service.NotificationHelper
import java.util.concurrent.TimeUnit

object DhikrReminderScheduler {

    private const val UNIQUE_WORK_NAME = "muslim_hub_dhikr_reminders"

    fun syncWithSettings(context: Context, settings: UserSettings) {
        val wm = WorkManager.getInstance(context.applicationContext)
        if (!settings.dhikrRemindersEnabled) {
            wm.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }

        val intervalMinutes = settings.dhikrFrequency.intervalMinutes.coerceAtLeast(15L)
        val request = PeriodicWorkRequestBuilder<DhikrReminderWorker>(
            intervalMinutes,
            TimeUnit.MINUTES
        ).build()

        wm.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun sendImmediateTestDhikr(context: Context) {
        val app = context.applicationContext as? MuslimHubApplication ?: return
        val prefs = app.container.preferences
        val settings = prefs.getSyncSettings()
        val pool = app.container.azkarRepository.getShortDhikrPool()
        if (pool.isEmpty()) return

        val nextIdx = (prefs.getLastDhikrIndex() + 1) % pool.size
        prefs.setLastDhikrIndex(nextIdx)
        NotificationHelper.showDhikrNotification(context, pool[nextIdx], settings)
    }
}
