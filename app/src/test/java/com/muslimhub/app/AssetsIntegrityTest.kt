package com.muslimhub.app

import com.muslimhub.app.data.model.AzkarDatabase
import com.muslimhub.app.data.model.HadithDatabase
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AssetsIntegrityTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun assetFile(name: String): File {
        val f1 = File("src/main/assets/$name")
        if (f1.exists()) return f1
        return File("app/src/main/assets/$name")
    }

    @Test
    fun azkarAssetHasFullHisnAlMuslimAndNoorQuranPassages() {
        val file = assetFile("azkar.json")
        assertTrue("azkar.json missing", file.exists())

        val db = json.decodeFromString<AzkarDatabase>(file.readText())
        assertEquals(132, db.categories.size)

        val allItems = db.categories.flatMap { it.items }
        assertTrue("Expected >= 260 adhkar items, got ${allItems.size}", allItems.size >= 260)

        allItems.forEach { item ->
            assertTrue("Blank arabic in item ${item.id}", item.arabic.isNotBlank())
            assertTrue("Blank translation in item ${item.id}", item.translation.isNotBlank())
            assertTrue("Invalid repeat in item ${item.id}", item.repeat >= 1)
        }

        val morningEvening = db.categories.firstOrNull { it.id == 27 }
        assertTrue("Chapter 27 missing", morningEvening != null && morningEvening.items.size >= 20)

        val quranItems = allItems.filter { it.hasQuran }
        assertTrue("Expected Quranic items in Azkar", quranItems.size >= 15)

        val ayatKursi = allItems.first { it.id == 75 }
        assertTrue(ayatKursi.hasQuran)
        assertEquals(1, ayatKursi.quranPassages.size)
        assertTrue(ayatKursi.quranPassages.first().uthmanicText.isNotBlank())
        assertTrue(ayatKursi.quranPassages.first().tajweedSpans.isNotBlank())

        val threeQuls = allItems.first { it.id == 76 }
        assertEquals(3, threeQuls.quranPassages.size)
    }

    @Test
    fun duasAssetHasQuranAndSunnahCollectionOrganisedByOccasion() {
        val file = assetFile("duas.json")
        assertTrue("duas.json missing", file.exists())

        val db = json.decodeFromString<AzkarDatabase>(file.readText())
        assertTrue("Expected >= 15 du'a occasions, got ${db.categories.size}", db.categories.size >= 15)
        assertTrue("All du'a chapters must be in the DUA group", db.categories.all { it.group == "DUA" })

        val allItems = db.categories.flatMap { it.items }
        assertTrue("Expected >= 90 du'as, got ${allItems.size}", allItems.size >= 90)
        assertEquals("Du'a item ids must be unique", allItems.size, allItems.map { it.id }.distinct().size)

        allItems.forEach { item ->
            assertTrue("Blank arabic in du'a ${item.id}", item.arabic.isNotBlank())
            assertTrue("Blank translation in du'a ${item.id}", item.translation.isNotBlank())
            assertTrue(
                "Missing source for du'a ${item.id}",
                item.sourceEn.isNotBlank() && item.sourceAr.isNotBlank()
            )
        }

        assertTrue("Expected Qur'anic du'a occasions", db.categories.count { it.tradition == "QURAN" } >= 5)
        assertTrue("Expected Sunnah du'a occasions", db.categories.count { it.tradition == "SUNNAH" } >= 10)
    }

    @Test
    fun hadithsAssetHasAllCategoriesTranslationsExplanationsAndShortWidgetPool() {
        val file = assetFile("hadiths.json")
        assertTrue("hadiths.json missing", file.exists())

        val db = json.decodeFromString<HadithDatabase>(file.readText())
        assertEquals(7, db.categories.size)
        assertTrue("Expected >= 70 hadiths, got ${db.hadiths.size}", db.hadiths.size >= 70)

        db.hadiths.forEach { h ->
            assertTrue("Blank arabicText in ${h.id}", h.arabicText.isNotBlank())
            assertTrue("Blank englishTranslation in ${h.id}", h.englishTranslation.isNotBlank())
            assertTrue("Blank explanationEn in ${h.id}", h.explanationEn.isNotBlank())
            assertTrue("Blank explanationAr in ${h.id}", h.explanationAr.isNotBlank())
        }

        val shortPool = db.hadiths.filter { it.isShort }
        assertTrue("Expected >= 25 short hadiths, got ${shortPool.size}", shortPool.size >= 25)
    }
}
