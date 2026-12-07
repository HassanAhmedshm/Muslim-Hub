package com.muslimhub.app

import android.hardware.SensorManager
import android.view.Surface
import com.muslimhub.app.alarm.DhikrReminderWorker
import com.muslimhub.app.core.quran.AzkarTextSegment
import com.muslimhub.app.core.quran.TajweedRenderer
import com.muslimhub.app.data.repository.AzkarRepository
import com.muslimhub.app.ui.qiblah.CompassSensorManager
import com.muslimhub.app.ui.tasbih.TasbihViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TajweedAndAccessibilityMathTest {

    @Test
    fun tajweedSpanParserAppliesNoorColorsCleanly() {
        val text = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَٰنِ ٱلرَّحِيمِ"
        val spans = "7:8:s;15:16:s;16:17:s;17:20:t;24:25:n"

        val colored = TajweedRenderer.buildTajweedAnnotatedString(
            text = text,
            encodedSpans = spans,
            colored = true,
            isDarkSurface = false
        )
        assertEquals(text, colored.text)
        assertEquals(5, colored.spanStyles.size)

        val uncolored = TajweedRenderer.buildTajweedAnnotatedString(
            text = text,
            encodedSpans = spans,
            colored = false,
            isDarkSurface = false
        )
        assertEquals(0, uncolored.spanStyles.size)
    }

    @Test
    fun heuristicTajweedAndSegmentSplitterWorkOnAzkarQuranExcerpts() {
        val sample = "((بِسْمِ اللَّهِ ﴿سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا﴾ وَالْحَمْدُ لِلَّهِ))"
        val segs = TajweedRenderer.splitAzkarSegments(sample)
        assertEquals(3, segs.size)
        assertTrue(segs[0] is AzkarTextSegment.Plain)
        assertTrue(segs[1] is AzkarTextSegment.Quran)
        assertTrue(segs[2] is AzkarTextSegment.Plain)

        val quranSeg = (segs[1] as AzkarTextSegment.Quran).text
        val highlighted = TajweedRenderer.buildHeuristicQuranTajweed(quranSeg, colored = true, isDarkSurface = false)
        assertTrue(highlighted.spanStyles.isNotEmpty())
    }

    @Test
    fun arabicSearchNormalizationStripsDiacritics() {
        val normalized = AzkarRepository.normalizeArabicForSearch("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ")
        assertTrue(normalized.contains("سبحان الله"))
    }

    @Test
    fun quietHoursOvernightAndDaytimeWindows() {
        assertTrue(DhikrReminderWorker.isInQuietHours(22, 22, 6))
        assertTrue(DhikrReminderWorker.isInQuietHours(23, 22, 6))
        assertTrue(DhikrReminderWorker.isInQuietHours(0, 22, 6))
        assertTrue(DhikrReminderWorker.isInQuietHours(5, 22, 6))
        assertFalse(DhikrReminderWorker.isInQuietHours(6, 22, 6))
        assertFalse(DhikrReminderWorker.isInQuietHours(14, 22, 6))
        assertFalse(DhikrReminderWorker.isInQuietHours(21, 22, 6))

        assertTrue(DhikrReminderWorker.isInQuietHours(13, 12, 15))
        assertFalse(DhikrReminderWorker.isInQuietHours(15, 12, 15))
    }

    @Test
    fun compassShortestAngleDeltaHandlesWrapAround() {
        assertEquals(10f, CompassSensorManager.shortestAngleDelta(355f, 5f), 0.01f)
        assertEquals(-10f, CompassSensorManager.shortestAngleDelta(5f, 355f), 0.01f)
        assertEquals(0f, CompassSensorManager.shortestAngleDelta(180f, 180f), 0.01f)
    }

    @Test
    fun compassAxisPairHandlesAllDisplayRotations() {
        assertEquals(SensorManager.AXIS_X to SensorManager.AXIS_Y, CompassSensorManager.axisPairForRotation(Surface.ROTATION_0))
        assertEquals(SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X, CompassSensorManager.axisPairForRotation(Surface.ROTATION_90))
        assertEquals(SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y, CompassSensorManager.axisPairForRotation(Surface.ROTATION_180))
        assertEquals(SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X, CompassSensorManager.axisPairForRotation(Surface.ROTATION_270))
        assertEquals(SensorManager.AXIS_X to SensorManager.AXIS_Z, CompassSensorManager.axisPairForRotation(Surface.ROTATION_0, isVertical = true))
    }

    @Test
    fun randomDhikrIndexNeverRepeatsConsecutively() {
        val rng = Random(42)
        var current = 0
        repeat(100) {
            val next = TasbihViewModel.pickNextRandomIndex(current, poolSize = 24, random = rng)
            assertTrue(next in 0 until 24)
            assertNotEquals(current, next)
            current = next
        }
    }
}
