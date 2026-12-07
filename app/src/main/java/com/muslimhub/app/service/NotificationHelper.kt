package com.muslimhub.app.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.muslimhub.app.MainActivity
import com.muslimhub.app.R
import com.muslimhub.app.core.localization.AppStringsProvider
import com.muslimhub.app.data.model.AppLanguage
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.model.ShortDhikrItem
import com.muslimhub.app.data.model.UserSettings

object NotificationHelper {

    const val CHANNEL_PRAYER = "muslim_hub_prayer"
    const val CHANNEL_ADHAN = "muslim_hub_adhan"
    const val CHANNEL_DHIKR = "muslim_hub_dhikr"

    const val NOTIF_ID_PRAYER = 2001
    const val NOTIF_ID_PRE_PRAYER = 2002
    const val NOTIF_ID_DHIKR = 2003

    fun createNotificationChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val prayerChannel = NotificationChannel(
            CHANNEL_PRAYER,
            context.getString(R.string.channel_prayer_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            enableVibration(true)
            description = "Prayer time reminders"
        }

        // Silent channel so MediaPlayer inside AdhanPlaybackService controls audio cleanly
        val adhanChannel = NotificationChannel(
            CHANNEL_ADHAN,
            context.getString(R.string.channel_adhan_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
            enableVibration(true)
            description = "Live Adhan audio playback notification"
        }

        val dhikrChannel = NotificationChannel(
            CHANNEL_DHIKR,
            context.getString(R.string.channel_dhikr_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Periodic Dhikr remembrance notifications"
        }

        manager.createNotificationChannels(listOf(prayerChannel, adhanChannel, dhikrChannel))
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun buildAdhanNotification(
        context: Context,
        prayer: PrayerType,
        settings: UserSettings
    ): Notification {
        val strings = AppStringsProvider.forLanguage(settings.language)
        val openIntent = PendingIntent.getActivity(
            context,
            101,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_NAV_DEST, MainActivity.DEST_HOME)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            context,
            102,
            Intent(context, AdhanPlaybackService::class.java).apply {
                action = AdhanPlaybackService.ACTION_STOP_ADHAN
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prayerLabel = prayer.localizedName(settings.language)
        val cityLabel = settings.cityDisplayName(settings.language)

        return NotificationCompat.Builder(context, CHANNEL_ADHAN)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(strings.prayerNotifTitle(prayerLabel))
            .setContentText(strings.prayerNotifBody(cityLabel))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .addAction(0, strings.stopAdhan, stopIntent)
            .build()
    }

    fun showPrayerNotification(
        context: Context,
        prayer: PrayerType,
        settings: UserSettings,
        isPreReminder: Boolean = false,
        preMinutes: Int = 0
    ) {
        if (!hasNotificationPermission(context)) return
        val strings = AppStringsProvider.forLanguage(settings.language)
        val prayerLabel = prayer.localizedName(settings.language)
        val cityLabel = settings.cityDisplayName(settings.language)

        val title = if (isPreReminder) {
            strings.prePrayerNotifTitle(preMinutes, prayerLabel)
        } else {
            strings.prayerNotifTitle(prayerLabel)
        }
        val body = if (isPreReminder) {
            strings.prePrayerNotifBody(cityLabel)
        } else {
            strings.prayerNotifBody(cityLabel)
        }

        val openIntent = PendingIntent.getActivity(
            context,
            103,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_NAV_DEST, MainActivity.DEST_HOME)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_PRAYER)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()

        val id = if (isPreReminder) NOTIF_ID_PRE_PRAYER else NOTIF_ID_PRAYER
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(id, notif)
        }
    }

    fun showDhikrNotification(
        context: Context,
        dhikr: ShortDhikrItem,
        settings: UserSettings
    ) {
        if (!hasNotificationPermission(context)) return
        val strings = AppStringsProvider.forLanguage(settings.language)

        val openIntent = PendingIntent.getActivity(
            context,
            104,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(MainActivity.EXTRA_NAV_DEST, MainActivity.DEST_AZKAR)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isArabic = settings.language == AppLanguage.ARABIC
        val repeatLabel = strings.dhikrNotifRepeat(dhikr.repeat)

        // Collapsed view: show the translation for English readers instead of a wall of
        // Arabic. Expanded view: Arabic first, then the translation, then the repeat count.
        val collapsedText = if (isArabic) dhikr.arabic else dhikr.translationEn
        val expandedText = buildString {
            append(dhikr.arabic)
            if (!isArabic) {
                append("\n\n")
                append(dhikr.translationEn)
            }
            append("\n\n")
            append(repeatLabel)
        }

        val notif = NotificationCompat.Builder(context, CHANNEL_DHIKR)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(strings.dhikrNotifTitle)
            .setContentText(collapsedText)
            .setSubText(repeatLabel)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(expandedText)
                    .setSummaryText(repeatLabel)
            )
            .setColor(ContextCompat.getColor(context, R.color.widget_primary))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .addAction(R.drawable.ic_notification_mosque, strings.dhikrNotifAction, openIntent)
            .build()

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_DHIKR, notif)
        }
    }
}
