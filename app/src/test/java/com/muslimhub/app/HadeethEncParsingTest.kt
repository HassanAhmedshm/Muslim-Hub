package com.muslimhub.app

import com.muslimhub.app.data.repository.HadeethEncApiClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HadeethEncParsingTest {

    @Test
    fun parseListResponseHandlesIntegerMetaFields() {
        val jsonBody = """
            {
              "data": [
                {"id": "66535", "title": "None of you truly believes...", "translations": ["ar", "en"]},
                {"id": "2941", "title": "Shall I inform you...", "translations": ["ar", "en"]}
              ],
              "meta": {
                "current_page": "1",
                "last_page": 376,
                "total_items": 751,
                "per_page": "20"
              }
            }
        """.trimIndent()

        val (entries, lastPage) = HadeethEncApiClient.parseListResponse(jsonBody, fallbackPage = 1)
        assertEquals(2, entries.size)
        assertEquals("66535", entries[0].id)
        assertEquals(376, lastPage)
    }

    @Test
    fun parseSearchResponseHandlesBareArrayPayload() {
        val jsonBody = """
            [
              {"id": "11272", "title": "There should not be two Witr prayers during one night", "hadith_text": "..."},
              {"id": "11306", "title": "These two prayers are the most burdensome", "hadith_text": "..."}
            ]
        """.trimIndent()

        val (entries, page) = HadeethEncApiClient.parseSearchResponse(jsonBody, fallbackPage = 1)
        assertEquals(2, entries.size)
        assertEquals("11272", entries[0].id)
        assertEquals(1, page)
    }

    @Test
    fun parseOneResponseHandlesOptionalNulls() {
        val jsonBody = """
            {
              "id": "5913",
              "title": "The best of you are those who learn the Qur'an and teach it",
              "hadeeth": "Uthman reported...",
              "attribution": "Narrated by Al-Bukhari",
              "grade": "Authentic",
              "explanation": "Explanation here",
              "hints": null
            }
        """.trimIndent()

        val parsed = HadeethEncApiClient.parseOneResponse(jsonBody)
        assertEquals("5913", parsed.id)
        assertTrue(parsed.hints == null)
        assertEquals("Authentic", parsed.grade)
    }
}
