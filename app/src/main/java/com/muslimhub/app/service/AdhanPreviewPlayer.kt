package com.muslimhub.app.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import com.muslimhub.app.data.model.AdhanOption
import com.muslimhub.app.data.repository.AdhanCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdhanPreviewPlayer(private val context: Context) {

    private var player: MediaPlayer? = null

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    private val _loadingId = MutableStateFlow<String?>(null)
    val loadingId: StateFlow<String?> = _loadingId.asStateFlow()

    fun togglePreview(adhan: AdhanOption) {
        if (_playingId.value == adhan.id || _loadingId.value == adhan.id) {
            stop()
            return
        }
        stop()

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        try {
            val localFile = AdhanCatalog.localFile(context, adhan)
            val bundledRaw = AdhanCatalog.bundledRawResId(adhan)

            _loadingId.value = adhan.id
            player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                when {
                    localFile.exists() && localFile.length() > 1024L -> {
                        setDataSource(localFile.absolutePath)
                    }
                    bundledRaw != null -> {
                        val afd = context.resources.openRawResourceFd(bundledRaw)
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                    }
                    else -> {
                        setDataSource(context, Uri.parse(AdhanCatalog.remoteAudioUrl(adhan)))
                    }
                }
                setOnPreparedListener {
                    _loadingId.value = null
                    it.start()
                    _playingId.value = adhan.id
                }
                setOnCompletionListener {
                    stop()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            stop()
        }
    }

    fun stop() {
        player?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        player = null
        _playingId.value = null
        _loadingId.value = null
    }
}
