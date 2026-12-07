package com.muslimhub.app.data.repository

import android.content.Context
import com.muslimhub.app.R
import com.muslimhub.app.data.model.AdhanCatalogPayload
import com.muslimhub.app.data.model.AdhanOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

sealed interface AdhanPlaybackSource {
    data class BundledRaw(val resId: Int) : AdhanPlaybackSource
    data class LocalFile(val file: File) : AdhanPlaybackSource
}

object AdhanCatalog {
    /**
     * Public jsDelivr CDN base URL for the `remote_adhans/` directory in your GitHub repo.
     * Example: "https://cdn.jsdelivr.net/gh/<username>/muslim-hub-adhans@main/"
     */
    const val REMOTE_CDN_BASE_URL = "https://raw.githubusercontent.com/HassanAhmedshm/muslim-hub-adhans/v2/"

    private val json = Json { ignoreUnknownKeys = true }

    private val fallbackBundled: List<AdhanOption> = listOf(
        AdhanOption(
            id = "makkah",
            nameEn = "Al-Haram Al-Makki",
            nameAr = "أذان الحرم المكي",
            muezzinEn = "Sheikh Ali Ahmed Mullah",
            muezzinAr = "الشيخ علي أحمد ملا",
            locationEn = "Masjid al-Haram, Makkah",
            locationAr = "المسجد الحرام — مكة المكرمة",
            category = "MAKKI",
            fileName = "adhan_makkah.m4a",
            sizeBytes = 770_000L,
            bundledRawName = "adhan_makkah"
        ),
        AdhanOption(
            id = "fajr_makkah",
            nameEn = "Fajr Adhan (Makkah)",
            nameAr = "أذان الفجر — الحرم المكي",
            muezzinEn = "Masjid al-Haram Fajr Call",
            muezzinAr = "نداء الفجر بالحرم المكي",
            locationEn = "Includes As-Salatu Khayrun min an-Nawm",
            locationAr = "يتضمن (الصلاة خير من النوم)",
            category = "FAJR",
            fileName = "adhan_fajr_makkah.m4a",
            sizeBytes = 790_000L,
            isFajrSpecial = true,
            bundledRawName = "adhan_fajr_makkah"
        ),
        AdhanOption(
            id = "gentle_chime",
            nameEn = "Gentle Prayer Chime",
            nameAr = "نغمة تنبيه هادئة",
            muezzinEn = "Short Calm Tone (3s)",
            muezzinAr = "نغمة قصيرة هادئة (٣ ثوانٍ)",
            locationEn = "Ideal for quiet offices or meetings",
            locationAr = "مناسب لأوقات العمل والاجتماعات",
            category = "CHIME",
            fileName = "adhan_gentle_chime.m4a",
            sizeBytes = 14_000L,
            isShortTone = true,
            bundledRawName = "adhan_gentle_chime"
        )
    )

    @Volatile
    private var cachedList: List<AdhanOption>? = null

    fun getAll(context: Context): List<AdhanOption> {
        cachedList?.let { return it }
        val loaded = loadCatalog(context)
        cachedList = loaded
        return loaded
    }

    private fun loadCatalog(context: Context): List<AdhanOption> {
        val remoteCache = File(storageDir(context), "adhan_catalog.json")
        if (remoteCache.exists() && remoteCache.length() > 100) {
            runCatching {
                val parsed = json.decodeFromString<AdhanCatalogPayload>(remoteCache.readText())
                if (parsed.adhans.isNotEmpty()) return parsed.adhans
            }
        }
        runCatching {
            val raw = context.assets.open("adhan_catalog.json").bufferedReader().use { it.readText() }
            val parsed = json.decodeFromString<AdhanCatalogPayload>(raw)
            if (parsed.adhans.isNotEmpty()) return parsed.adhans
        }
        return fallbackBundled
    }

    fun findById(context: Context, id: String): AdhanOption {
        val list = getAll(context)
        return list.firstOrNull { it.id == id } ?: list.first()
    }

    fun storageDir(context: Context): File =
        File(context.filesDir, "adhans").apply { if (!exists()) mkdirs() }

    fun localFile(context: Context, adhan: AdhanOption): File =
        File(storageDir(context), adhan.fileName)

    fun bundledRawResId(adhan: AdhanOption): Int? = when (adhan.bundledRawName) {
        "adhan_makkah" -> R.raw.adhan_makkah
        "adhan_fajr_makkah" -> R.raw.adhan_fajr_makkah
        "adhan_gentle_chime" -> R.raw.adhan_gentle_chime
        else -> null
    }

    fun isBundled(adhan: AdhanOption): Boolean = bundledRawResId(adhan) != null

    fun isDownloaded(context: Context, adhan: AdhanOption): Boolean {
        if (isBundled(adhan)) return true
        val file = localFile(context, adhan)
        return file.exists() && file.length() > 1024L
    }

    fun remoteAudioUrl(adhan: AdhanOption): String =
        "${REMOTE_CDN_BASE_URL}adhans/${adhan.fileName}"

    fun resolvePlaybackSource(
        context: Context,
        adhanId: String,
        fajrAdhanId: String = "fajr_makkah",
        isFajr: Boolean = false,
        useFajrAdhan: Boolean = true
    ): AdhanPlaybackSource {
        val regular = findById(context, adhanId)
        val target = if (isFajr && useFajrAdhan && !regular.isShortTone) {
            findById(context, fajrAdhanId)
        } else {
            regular
        }

        val file = localFile(context, target)
        if (file.exists() && file.length() > 1024L) {
            return AdhanPlaybackSource.LocalFile(file)
        }
        bundledRawResId(target)?.let { return AdhanPlaybackSource.BundledRaw(it) }

        // Guaranteed offline fallback if a remote adhan wasn't downloaded yet
        val fallbackId = if (isFajr && useFajrAdhan && !regular.isShortTone) "fajr_makkah" else "makkah"
        val fallback = findById(context, fallbackId)
        return AdhanPlaybackSource.BundledRaw(
            bundledRawResId(fallback) ?: R.raw.adhan_makkah
        )
    }

    suspend fun refreshRemoteCatalog(context: Context): Boolean = withContext(Dispatchers.IO) {
        if (REMOTE_CDN_BASE_URL.contains("YOUR_GITHUB_USERNAME")) return@withContext false
        runCatching {
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            val req = Request.Builder()
                .url("${REMOTE_CDN_BASE_URL}adhan_catalog.json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext false
                val body = resp.body?.string() ?: return@withContext false
                val parsed = json.decodeFromString<AdhanCatalogPayload>(body)
                if (parsed.adhans.isEmpty()) return@withContext false
                File(storageDir(context), "adhan_catalog.json").writeText(body)
                cachedList = parsed.adhans
                true
            }
        }.getOrDefault(false)
    }
}
