package com.muslimhub.app.service

import android.content.Context
import com.muslimhub.app.data.model.AdhanOption
import com.muslimhub.app.data.repository.AdhanCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

sealed interface AdhanDownloadState {
    data object Idle : AdhanDownloadState
    data class Downloading(val progress: Float?) : AdhanDownloadState
    data class Error(val message: String) : AdhanDownloadState
}

object AdhanDownloadManager {
    const val OFFLINE_ERROR_KEY = "__OFFLINE__"

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    private val _states = MutableStateFlow<Map<String, AdhanDownloadState>>(emptyMap())
    val states: StateFlow<Map<String, AdhanDownloadState>> = _states.asStateFlow()

    suspend fun download(context: Context, adhan: AdhanOption): Boolean = withContext(Dispatchers.IO) {
        if (AdhanCatalog.isDownloaded(context, adhan)) return@withContext true

        setState(adhan.id, AdhanDownloadState.Downloading(null))
        val destFile = AdhanCatalog.localFile(context, adhan)
        val tmpFile = File(destFile.parentFile, "${adhan.fileName}.tmp")

        try {
            val request = Request.Builder()
                .url(AdhanCatalog.remoteAudioUrl(adhan))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    setState(adhan.id, AdhanDownloadState.Error("HTTP ${response.code}"))
                    return@withContext false
                }
                val body = response.body ?: run {
                    setState(adhan.id, AdhanDownloadState.Error("Empty response"))
                    return@withContext false
                }

                val totalBytes = body.contentLength().takeIf { it > 0 } ?: adhan.sizeBytes
                var downloaded = 0L

                body.byteStream().use { input ->
                    tmpFile.outputStream().use { output ->
                        val buffer = ByteArray(8192)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val progress = if (totalBytes > 0L) {
                                (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                            } else {
                                null
                            }
                            setState(adhan.id, AdhanDownloadState.Downloading(progress))
                        }
                    }
                }
            }

            if (tmpFile.exists() && tmpFile.length() > 1024L) {
                if (destFile.exists()) destFile.delete()
                tmpFile.renameTo(destFile)
                setState(adhan.id, AdhanDownloadState.Idle)
                return@withContext true
            } else {
                tmpFile.delete()
                setState(adhan.id, AdhanDownloadState.Error("Incomplete file"))
                return@withContext false
            }
        } catch (e: Exception) {
            tmpFile.delete()
            val errorMsg = when (e) {
                is UnknownHostException, is ConnectException, is SocketTimeoutException -> OFFLINE_ERROR_KEY
                else -> e.message ?: "Download failed"
            }
            setState(adhan.id, AdhanDownloadState.Error(errorMsg))
            return@withContext false
        }
    }

    fun delete(context: Context, adhan: AdhanOption): Boolean {
        if (AdhanCatalog.isBundled(adhan)) return false
        val file = AdhanCatalog.localFile(context, adhan)
        val deleted = !file.exists() || file.delete()
        setState(adhan.id, AdhanDownloadState.Idle)
        return deleted
    }

    fun clearError(adhanId: String) {
        setState(adhanId, AdhanDownloadState.Idle)
    }

    private fun setState(id: String, state: AdhanDownloadState) {
        _states.update { current ->
            if (state == AdhanDownloadState.Idle) current - id else current + (id to state)
        }
    }
}
