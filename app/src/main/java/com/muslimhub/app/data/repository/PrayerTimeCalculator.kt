package com.muslimhub.app.data.repository

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.CalculationParameters
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.HighLatitudeRule
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.Qibla
import com.batoulapps.adhan.data.DateComponents
import com.muslimhub.app.data.model.CalcMethodOption
import com.muslimhub.app.data.model.DailyPrayerSchedule
import com.muslimhub.app.data.model.HighLatitudeOption
import com.muslimhub.app.data.model.MadhabOption
import com.muslimhub.app.data.model.PrayerItem
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.model.UserSettings
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Date
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    private val hijriMonthsEn = arrayOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhul-Qi'dah", "Dhul-Hijjah"
    )

    private val hijriMonthsAr = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun buildParameters(settings: UserSettings): CalculationParameters {
        val params = when (settings.calcMethod) {
            CalcMethodOption.EGYPTIAN -> CalculationMethod.EGYPTIAN.parameters
            CalcMethodOption.UMM_AL_QURA -> CalculationMethod.UMM_AL_QURA.parameters
            CalcMethodOption.MUSLIM_WORLD_LEAGUE -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
            CalcMethodOption.NORTH_AMERICA -> CalculationMethod.NORTH_AMERICA.parameters
            CalcMethodOption.KARACHI -> CalculationMethod.KARACHI.parameters
            CalcMethodOption.DUBAI -> CalculationMethod.DUBAI.parameters
            CalcMethodOption.QATAR -> CalculationMethod.QATAR.parameters
            CalcMethodOption.KUWAIT -> CalculationMethod.KUWAIT.parameters
            CalcMethodOption.SINGAPORE -> CalculationMethod.SINGAPORE.parameters
            CalcMethodOption.MOONSIGHTING -> CalculationMethod.MOON_SIGHTING_COMMITTEE.parameters
            CalcMethodOption.TURKEY -> CalculationMethod.OTHER.parameters.apply {
                fajrAngle = 18.0
                ishaAngle = 17.0
            }
            CalcMethodOption.TEHRAN -> CalculationMethod.OTHER.parameters.apply {
                fajrAngle = 17.7
                ishaAngle = 14.0
            }
        }

        params.madhab = when (settings.madhab) {
            MadhabOption.SHAFI -> Madhab.SHAFI
            MadhabOption.HANAFI -> Madhab.HANAFI
        }

        params.highLatitudeRule = when (settings.highLatitude) {
            HighLatitudeOption.MIDDLE_OF_THE_NIGHT -> HighLatitudeRule.MIDDLE_OF_THE_NIGHT
            HighLatitudeOption.SEVENTH_OF_THE_NIGHT -> HighLatitudeRule.SEVENTH_OF_THE_NIGHT
            HighLatitudeOption.TWILIGHT_ANGLE -> HighLatitudeRule.TWILIGHT_ANGLE
        }

        params.adjustments.fajr = settings.fajrOffset
        params.adjustments.dhuhr = settings.dhuhrOffset
        params.adjustments.asr = settings.asrOffset
        params.adjustments.maghrib = settings.maghribOffset
        params.adjustments.isha = settings.ishaOffset

        return params
    }

    fun calculateForDate(
        settings: UserSettings,
        date: LocalDate = LocalDate.now(),
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val coordinates = Coordinates(settings.latitude, settings.longitude)
        val params = buildParameters(settings)
        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)
        val prayerTimes = PrayerTimes(coordinates, dateComponents, params)

        val today = LocalDate.now()
        val rawMap = mapOf(
            PrayerType.FAJR to prayerTimes.fajr.time,
            PrayerType.SUNRISE to prayerTimes.sunrise.time,
            PrayerType.DHUHR to prayerTimes.dhuhr.time,
            PrayerType.ASR to prayerTimes.asr.time,
            PrayerType.MAGHRIB to prayerTimes.maghrib.time,
            PrayerType.ISHA to prayerTimes.isha.time
        )

        var nextPrayerType: PrayerType
        var nextPrayerMillis: Long
        var currentPrayerType: PrayerType? = null
        var previousPrayerMillis: Long = rawMap.getValue(PrayerType.FAJR)

        if (date == today) {
            val current = prayerTimes.currentPrayer(Date(nowMillis))
            val next = prayerTimes.nextPrayer(Date(nowMillis))
            currentPrayerType = mapAdhanPrayer(current)
            val mappedNext = mapAdhanPrayer(next)
            if (mappedNext != null) {
                nextPrayerType = mappedNext
                nextPrayerMillis = rawMap.getValue(mappedNext)
                previousPrayerMillis = currentPrayerType?.let { rawMap.getValue(it) }
                    ?: rawMap.getValue(PrayerType.FAJR)
            } else {
                // Past Isha: next prayer is tomorrow's Fajr
                val tomorrow = date.plusDays(1)
                val tomorrowTimes = PrayerTimes(
                    coordinates,
                    DateComponents(tomorrow.year, tomorrow.monthValue, tomorrow.dayOfMonth),
                    params
                )
                nextPrayerType = PrayerType.FAJR
                nextPrayerMillis = tomorrowTimes.fajr.time
                previousPrayerMillis = rawMap.getValue(PrayerType.ISHA)
            }
        } else {
            nextPrayerType = PrayerType.FAJR
            nextPrayerMillis = rawMap.getValue(PrayerType.FAJR)
            previousPrayerMillis = rawMap.getValue(PrayerType.FAJR)
        }

        val items = PrayerType.entries.map { type ->
            val time = rawMap.getValue(type)
            PrayerItem(
                type = type,
                timeMillis = time,
                isNext = (date == today && type == nextPrayerType && nextPrayerMillis == time),
                isCurrent = (date == today && type == currentPrayerType)
            )
        }

        val (hijriEn, hijriAr) = formatHijriDate(date)

        return DailyPrayerSchedule(
            date = date,
            hijriDateEn = hijriEn,
            hijriDateAr = hijriAr,
            items = items,
            currentPrayer = currentPrayerType,
            nextPrayer = nextPrayerType,
            nextPrayerTimeMillis = nextPrayerMillis,
            previousPrayerTimeMillis = previousPrayerMillis
        )
    }

    fun getUpcomingObligatoryPrayers(
        settings: UserSettings,
        afterMillis: Long = System.currentTimeMillis()
    ): List<Pair<PrayerType, Long>> {
        val today = Instant.ofEpochMilli(afterMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val coords = Coordinates(settings.latitude, settings.longitude)
        val params = buildParameters(settings)

        val candidates = mutableListOf<Pair<PrayerType, Long>>()
        for (dayOffset in 0L..2L) {
            val d = today.plusDays(dayOffset)
            val pt = PrayerTimes(coords, DateComponents(d.year, d.monthValue, d.dayOfMonth), params)
            candidates += PrayerType.FAJR to pt.fajr.time
            candidates += PrayerType.DHUHR to pt.dhuhr.time
            candidates += PrayerType.ASR to pt.asr.time
            candidates += PrayerType.MAGHRIB to pt.maghrib.time
            candidates += PrayerType.ISHA to pt.isha.time
        }
        return candidates.filter { it.second > afterMillis }
    }

    fun calculateQiblahBearing(latitude: Double, longitude: Double): Double {
        return Qibla(Coordinates(latitude, longitude)).direction
    }

    fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun formatHijriDate(date: LocalDate): Pair<String, String> {
        return try {
            val hijri = HijrahDate.from(date)
            val day = hijri.get(ChronoField.DAY_OF_MONTH)
            val monthIndex = (hijri.get(ChronoField.MONTH_OF_YEAR) - 1).coerceIn(0, 11)
            val year = hijri.get(ChronoField.YEAR)
            val en = "$day ${hijriMonthsEn[monthIndex]} $year AH"
            val ar = "$day ${hijriMonthsAr[monthIndex]} $year هـ"
            en to ar
        } catch (_: Throwable) {
            "" to ""
        }
    }

    fun recommendMethodForCoordinates(latitude: Double, longitude: Double): CalcMethodOption {
        return when {
            longitude in 24.0..37.0 && latitude in 21.0..34.0 -> CalcMethodOption.EGYPTIAN
            longitude in 34.0..56.0 && latitude in 12.0..32.5 -> CalcMethodOption.UMM_AL_QURA
            longitude in 25.0..45.0 && latitude in 35.5..42.5 -> CalcMethodOption.TURKEY
            longitude in 60.0..95.0 && latitude in 5.0..37.0 -> CalcMethodOption.KARACHI
            longitude in 95.0..140.0 && latitude in -11.0..20.0 -> CalcMethodOption.SINGAPORE
            longitude in -170.0..-50.0 -> CalcMethodOption.NORTH_AMERICA
            else -> CalcMethodOption.MUSLIM_WORLD_LEAGUE
        }
    }

    private fun mapAdhanPrayer(prayer: Prayer): PrayerType? = when (prayer) {
        Prayer.FAJR -> PrayerType.FAJR
        Prayer.SUNRISE -> PrayerType.SUNRISE
        Prayer.DHUHR -> PrayerType.DHUHR
        Prayer.ASR -> PrayerType.ASR
        Prayer.MAGHRIB -> PrayerType.MAGHRIB
        Prayer.ISHA -> PrayerType.ISHA
        Prayer.NONE -> null
    }
}
