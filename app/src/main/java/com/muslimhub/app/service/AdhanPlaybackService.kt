package com.muslimhub.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.database.ContentObserver
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import androidx.core.app.ServiceCompat
import com.muslimhub.app.MuslimHubApplication
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.repository.AdhanCatalog
import com.muslimhub.app.data.repository.AdhanPlaybackSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AdhanPlaybackState(
    val isPlaying: Boolean = false,
    val prayerType: PrayerType? = null,
    val adhanId: String? = null
)

class AdhanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var volumeObserver: ContentObserver? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ADHAN -> {
                stopPlayback()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_PLAY_ADHAN, null -> {
                val prayerKey = intent?.getStringExtra(EXTRA_PRAYER_TYPE)
                val prayer = PrayerType.fromKey(prayerKey)
                startAdhan(prayer)
            }
        }
        return START_NOT_STICKY
    }

    private fun startAdhan(prayer: PrayerType) {
        val prefs = (application as MuslimHubApplication).container.preferences
        val settings = prefs.getSyncSettings()
        val notification = NotificationHelper.buildAdhanNotification(this, prayer, settings)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NotificationHelper.NOTIF_ID_PRAYER,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NotificationHelper.NOTIF_ID_PRAYER, notification)
        }

        releasePlayer()
        startVolumeDismissWatcher()

        val playbackSource = AdhanCatalog.resolvePlaybackSource(
            context = this,
            adhanId = settings.selectedAdhanId,
            fajrAdhanId = settings.selectedFajrAdhanId,
            isFajr = (prayer == PrayerType.FAJR),
            useFajrAdhan = settings.useFajrAdhan
        )

        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attributes)
            .setOnAudioFocusChangeListener { change ->
                if (change == AudioManager.AUDIOFOCUS_LOSS ||
                    change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                ) {
                    stopPlayback()
                    stopSelf()
                }
            }
            .build()
        focusRequest = req
        audioManager?.requestAudioFocus(req)

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(attributes)
                when (playbackSource) {
                    is AdhanPlaybackSource.LocalFile -> setDataSource(playbackSource.file.absolutePath)
                    is AdhanPlaybackSource.BundledRaw -> {
                        val afd = resources.openRawResourceFd(playbackSource.resId)
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                    }
                }
                setOnPreparedListener {
                    it.start()
                    _playbackState.value = AdhanPlaybackState(
                        isPlaying = true,
                        prayerType = prayer,
                        adhanId = if (prayer == PrayerType.FAJR && settings.useFajrAdhan) {
                            settings.selectedFajrAdhanId
                        } else {
                            settings.selectedAdhanId
                        }
                    )
                }
                setOnCompletionListener {
                    stopPlayback()
                    stopSelf()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    stopSelf()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            stopPlayback()
            stopSelf()
        }
    }

    private fun stopPlayback() {
        releasePlayer()
        _playbackState.value = AdhanPlaybackState()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    /**
     * Elderly-friendly dismissal: while the Adhan is playing, a volume-button press writes a
     * `volume_*` system setting (which stream depends on the device/route), so we stop the Adhan
     * instead of just lowering it. Only the settings provider is observed, so no permission is
     * required.
     */
    private fun startVolumeDismissWatcher() {
        if (volumeObserver != null) return
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                super.onChange(selfChange, uri)
                val key = uri?.lastPathSegment ?: return
                if (!key.startsWith("volume_")) return
                if (mediaPlayer != null) {
                    stopPlayback()
                    stopSelf()
                }
            }
        }
        runCatching {
            contentResolver.registerContentObserver(
                Settings.System.CONTENT_URI,
                true,
                observer
            )
        }
        volumeObserver = observer
    }

    private fun stopVolumeDismissWatcher() {
        volumeObserver?.let { observer ->
            runCatching { contentResolver.unregisterContentObserver(observer) }
        }
        volumeObserver = null
    }

    private fun releasePlayer() {
        stopVolumeDismissWatcher()
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayer = null
        focusRequest?.let { req ->
            audioManager?.abandonAudioFocusRequest(req)
        }
        focusRequest = null
    }

    override fun onDestroy() {
        releasePlayer()
        _playbackState.value = AdhanPlaybackState()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY_ADHAN = "com.muslimhub.app.action.PLAY_ADHAN"
        const val ACTION_STOP_ADHAN = "com.muslimhub.app.action.STOP_ADHAN"
        const val EXTRA_PRAYER_TYPE = "extra_prayer_type"

        private val _playbackState = MutableStateFlow(AdhanPlaybackState())
        val playbackState: StateFlow<AdhanPlaybackState> = _playbackState.asStateFlow()

        fun stopAdhan(context: Context) {
            context.startService(
                Intent(context, AdhanPlaybackService::class.java).apply {
                    action = ACTION_STOP_ADHAN
                }
            )
        }
    }
}
