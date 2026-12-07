package com.muslimhub.app

import android.app.Application
import com.muslimhub.app.alarm.DhikrReminderScheduler
import com.muslimhub.app.alarm.PrayerAlarmScheduler
import com.muslimhub.app.core.AppContainer
import com.muslimhub.app.service.NotificationHelper
import com.muslimhub.app.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MuslimHubApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createNotificationChannels(this)
        val settings = container.preferences.getSyncSettings()
        PrayerAlarmScheduler.scheduleNext(this)
        DhikrReminderScheduler.syncWithSettings(this, settings)
        // Re-render any existing widgets with this build's resources. This also recovers
        // widgets that were placed before an app update and still point at the old APK.
        WidgetUpdater.updateAll(this)
        CoroutineScope(Dispatchers.IO).launch {
            container.preferences.applyAdhanSetupDefaultOnce()
        }
    }
}
