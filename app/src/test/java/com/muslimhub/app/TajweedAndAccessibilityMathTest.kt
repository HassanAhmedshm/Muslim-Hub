package com.muslimhub.app

import android.hardware.SensorManager
import android.view.Surface
import androidx.compose.ui.unit.sp
import com.muslimhub.app.alarm.DhikrReminderWorker
import com.muslimhub.app.core.quran.AzkarTextSegment
import com.muslimhub.app.core.quran.TajweedRenderer
import com.muslimhub.app.core.theme.buildMuslimHubTypography
import com.muslimhub.app.data.model.FontBounds
import com.muslimhub.app.data.repository.AzkarRepository
import com.muslimhub.app.ui.components.BottomBarLayoutMode
import com.muslimhub.app.ui.components.BottomBarLayoutPolicy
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

    @Test
    fun fontBoundsClampingAndSteppingWorkAcrossExpandedRanges() {
        assertEquals(16, FontBounds.stepArabicFontSize(16, increase = false))
        assertEquals(38, FontBounds.stepArabicFontSize(40, increase = false))
        assertEquals(44, FontBounds.stepArabicFontSize(40, increase = true))
        assertEquals(40, FontBounds.stepArabicFontSize(44, increase = false))
        assertEquals(72, FontBounds.stepArabicFontSize(70, increase = true))
        assertEquals(72, FontBounds.stepArabicFontSize(72, increase = true))

        assertEquals(18, FontBounds.stepQuranFontSize(18, increase = false))
        assertEquals(88, FontBounds.stepQuranFontSize(84, increase = true))
        assertEquals(88, FontBounds.stepQuranFontSize(88, increase = true))

        assertEquals(85, FontBounds.uiFontScalePercent(0.5f))
        assertEquals(145, FontBounds.uiFontScalePercent(1.45f))
        assertEquals(200, FontBounds.uiFontScalePercent(2.5f))

        // Stepping from legacy 1.45f migrates cleanly to 1.50f up or 1.40f down
        assertEquals(150, FontBounds.uiFontScalePercent(FontBounds.stepUiFontScale(1.45f, increase = true)))
        assertEquals(140, FontBounds.uiFontScalePercent(FontBounds.stepUiFontScale(1.45f, increase = false)))
        assertEquals(100, FontBounds.uiFontScalePercent(FontBounds.stepUiFontScale(0.90f, increase = true)))
        assertEquals(85, FontBounds.uiFontScalePercent(FontBounds.stepUiFontScale(0.90f, increase = false)))
        assertEquals(200, FontBounds.uiFontScalePercent(FontBounds.stepUiFontScale(1.90f, increase = true)))
        assertEquals(200, FontBounds.uiFontScalePercent(FontBounds.stepUiFontScale(2.00f, increase = true)))
    }

    @Test
    fun typographyScalesUpTo200PercentAndClampsAbove() {
        val doubleType = buildMuslimHubTypography(scale = 2.0f)
        assertEquals(32.sp, doubleType.bodyLarge.fontSize)
        assertEquals(22.sp, doubleType.labelSmall.fontSize)

        val overMaxType = buildMuslimHubTypography(scale = 2.6f)
        assertEquals(32.sp, overMaxType.bodyLarge.fontSize)
    }

    @Test
    fun bottomBarPolicyAdaptsForPhoneLargeFontsAndTablets() {
        // Normal phone (390dp) at 100% fits in a single row
        val phoneNormal = BottomBarLayoutPolicy.resolve(
            screenWidthDp = 390,
            uiFontScale = 1.0f,
            systemFontScale = 1.0f
        )
        assertEquals(BottomBarLayoutMode.SINGLE_ROW, phoneNormal.mode)

        // Phone (390dp) at 170% app font wraps cleanly to two rows
        val phoneLargeApp = BottomBarLayoutPolicy.resolve(
            screenWidthDp = 390,
            uiFontScale = 1.7f,
            systemFontScale = 1.0f
        )
        assertNotEquals(BottomBarLayoutMode.SINGLE_ROW, phoneLargeApp.mode)

        // Phone (390dp) at 100% app font + 150% system font also wraps to two rows
        val phoneLargeSystem = BottomBarLayoutPolicy.resolve(
            screenWidthDp = 390,
            uiFontScale = 1.0f,
            systemFontScale = 1.5f
        )
        assertNotEquals(BottomBarLayoutMode.SINGLE_ROW, phoneLargeSystem.mode)

        // Tablet (800dp) at 100% and 200% keeps single row with larger metrics
        val tabletNormal = BottomBarLayoutPolicy.resolve(
            screenWidthDp = 800,
            uiFontScale = 1.0f,
            systemFontScale = 1.0f
        )
        val tabletMax = BottomBarLayoutPolicy.resolve(
            screenWidthDp = 800,
            uiFontScale = 2.0f,
            systemFontScale = 1.0f
        )
        assertEquals(BottomBarLayoutMode.SINGLE_ROW, tabletNormal.mode)
        assertEquals(BottomBarLayoutMode.SINGLE_ROW, tabletMax.mode)
        assertTrue(tabletMax.labelFontSp > tabletNormal.labelFontSp)
        assertTrue(tabletMax.iconSizeDp > tabletNormal.iconSizeDp)

        // Narrow tablet (600dp) at extreme combined app+system scale switches to two rows cleanly
        val narrowTabletExtreme = BottomBarLayoutPolicy.resolve(
            screenWidthDp = 600,
            uiFontScale = 2.0f,
            systemFontScale = 1.5f
        )
        assertNotEquals(BottomBarLayoutMode.SINGLE_ROW, narrowTabletExtreme.mode)
    }
}
