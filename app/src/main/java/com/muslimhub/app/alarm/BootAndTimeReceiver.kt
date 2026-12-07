package com.muslimhub.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.widget.WidgetUpdater

class BootAndTimeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? MuslimHubApplication ?: return
        val settings = app.container.preferences.getSyncSettings()
        PrayerAlarmScheduler.scheduleNext(context)
        DhikrReminderScheduler.syncWithSettings(context, settings)
        WidgetUpdater.updateAll(context)
    }
}
