package com.muslimhub.app

import com.muslimhub.app.data.model.CalcMethodOption
import com.muslimhub.app.data.model.MadhabOption
import com.muslimhub.app.data.model.PrayerType
import com.muslimhub.app.data.model.UserSettings
import com.muslimhub.app.data.repository.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PrayerTimeCalculatorTest {

    @Test
    fun prayerTimesChronologicalAcrossMultipleCities() {
        val cities = listOf(
            UserSettings(latitude = 21.4225, longitude = 39.8262, calcMethod = CalcMethodOption.UMM_AL_QURA),
            UserSettings(latitude = 30.0444, longitude = 31.2357, calcMethod = CalcMethodOption.EGYPTIAN),
            UserSettings(latitude = 51.5074, longitude = -0.1278, calcMethod = CalcMethodOption.MUSLIM_WORLD_LEAGUE),
            UserSettings(latitude = 40.7128, longitude = -74.0060, calcMethod = CalcMethodOption.NORTH_AMERICA)
        )
        val date = LocalDate.of(2026, 5, 15)
        for (city in cities) {
            val schedule = PrayerTimeCalculator.calculateForDate(city, date)
            val byType = schedule.items.associateBy { it.type }
            val fajr = byType.getValue(PrayerType.FAJR).timeMillis
            val sunrise = byType.getValue(PrayerType.SUNRISE).timeMillis
            val dhuhr = byType.getValue(PrayerType.DHUHR).timeMillis
            val asr = byType.getValue(PrayerType.ASR).timeMillis
            val maghrib = byType.getValue(PrayerType.MAGHRIB).timeMillis
            val isha = byType.getValue(PrayerType.ISHA).timeMillis

            assertTrue(fajr < sunrise)
            assertTrue(sunrise < dhuhr)
            assertTrue(dhuhr < asr)
            assertTrue(asr < maghrib)
            assertTrue(maghrib < isha)
        }
    }

    @Test
    fun hanafiAsrIsLaterThanShafiAsr() {
        val date = LocalDate.of(2026, 6, 1)
        val shafi = PrayerTimeCalculator.calculateForDate(
            UserSettings(latitude = 30.0444, longitude = 31.2357, madhab = MadhabOption.SHAFI),
            date
        )
        val hanafi = PrayerTimeCalculator.calculateForDate(
            UserSettings(latitude = 30.0444, longitude = 31.2357, madhab = MadhabOption.HANAFI),
            date
        )
        val shafiAsr = shafi.items.first { it.type == PrayerType.ASR }.timeMillis
        val hanafiAsr = hanafi.items.first { it.type == PrayerType.ASR }.timeMillis
        assertTrue(hanafiAsr > shafiAsr)
    }

    @Test
    fun qiblahBearingsAndDistanceMatchKnownGeography() {
        val cairo = PrayerTimeCalculator.calculateQiblahBearing(30.0444, 31.2357)
        val newYork = PrayerTimeCalculator.calculateQiblahBearing(40.7128, -74.0060)
        val london = PrayerTimeCalculator.calculateQiblahBearing(51.5074, -0.1278)
        val jakarta = PrayerTimeCalculator.calculateQiblahBearing(-6.2088, 106.8456)

        assertEquals(136.0, cairo, 3.0)
        assertEquals(58.5, newYork, 3.0)
        assertEquals(119.0, london, 3.0)
        assertEquals(295.0, jakarta, 3.0)

        val cairoDistanceKm = PrayerTimeCalculator.calculateDistanceToMakkahKm(30.0444, 31.2357)
        assertTrue(cairoDistanceKm in 1200.0..1350.0)

        val (hijriEn, hijriAr) = PrayerTimeCalculator.formatHijriDate(LocalDate.of(2026, 5, 15))
        assertTrue(hijriEn.contains("AH"))
        assertTrue(hijriAr.contains("هـ"))
    }
}
