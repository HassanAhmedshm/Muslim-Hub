package com.muslimhub.app

import com.muslimhub.app.data.repository.IslamHouseApiClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IslamHouseParsingTest {

    @Test
    fun parseListResponseHandlesNullableFieldsAndLinks() {
        val jsonBody = """
            {
              "data": [
                {
                  "id": 2847107,
                  "source_id": 2847107,
                  "title": "The Virtues and Etiquettes of the Prophet's Mosque",
                  "type": "books",
                  "description": null,
                  "full_description": null,
                  "image": "https://d1.islamhouse.com/data/en/ih_books/single/covers/cover.jpg",
                  "num_attachments": 1,
                  "api_url": "https://api3.islamhouse.com/v3/paV29H2gm56kvLPy/main/get-item/2847107/en/json",
                  "prepared_by": [
                    {"id": 2828566, "source_id": 2828566, "title": null, "type": "author", "kind": "author", "description": null},
                    {"id": 2828567, "source_id": 2828567, "title": "Message of The Two Holy Mosques", "type": "author", "kind": "publisher", "description": null}
                  ],
                  "attachments": [
                    {
                      "order": 0,
                      "size": "1.44 MB",
                      "extension_type": "PDF",
                      "description": "The Virtues and Etiquettes of the Prophet's Mosque",
                      "url": "https://d1.islamhouse.com/data/en/ih_books/single/risala_en.pdf"
                    }
                  ],
                  "locales": []
                },
                {
                  "id": 2847256,
                  "title": "كشف شبهات الطاعنين في صحيح البخاري",
                  "type": "books",
                  "description": "كتاب نافع",
                  "full_description": null,
                  "image": null,
                  "num_attachments": 1,
                  "prepared_by": [
                    {"id": 2828111, "title": "محمد بن علي المطري", "kind": "author"}
                  ],
                  "attachments": [
                    {
                      "order": 0,
                      "size": "9.77 MB",
                      "extension_type": "PDF",
                      "description": "كشف شبهات",
                      "url": "https://d1.islamhouse.com/data/ar/ih_books/single_010/ar-kashf.pdf"
                    }
                  ]
                }
              ],
              "links": {
                "next": "https://api3.islamhouse.com/v3/paV29H2gm56kvLPy/main/books/en/en/2/20/json",
                "prev": "",
                "current_page": 1,
                "pages_number": 25,
                "total_items": 495
              }
            }
        """.trimIndent()

        val parsed = IslamHouseApiClient.parseListResponse(jsonBody)
        assertEquals(2, parsed.data.size)

        val first = parsed.data[0]
        assertEquals(2847107L, first.id)
        assertNull(first.effectiveDescription())
        assertEquals("", first.authorNames())
        assertEquals("Message of The Two Holy Mosques", first.publisherNames())
        assertEquals(1, first.attachments.size)
        assertEquals("PDF", first.attachments[0].extensionType)
        assertEquals("1.44 MB", first.attachments[0].size)

        val second = parsed.data[1]
        assertEquals("كتاب نافع", second.effectiveDescription())
        assertEquals("محمد بن علي المطري", second.authorNames())

        assertEquals(1, parsed.links?.currentPage)
        assertEquals(25, parsed.links?.pagesNumber)
        assertEquals(495, parsed.links?.totalItems)
    }

    @Test
    fun parseItemDetailHandlesExtraFieldsAndAudioAttachments() {
        val jsonBody = """
            {
              "id": 2846476,
              "sourceid": 2846476,
              "title": "introducing the beauty of Islam",
              "description": "A brief English audio message.",
              "full_description": "Full detailed description of the audio lecture.",
              "type": "audios",
              "hits": 612,
              "locales": ["en", "ar"],
              "prepared_by": [
                {"id": 1, "title": "Scholar Name", "kind": "author"},
                {"id": 2, "title": "Translator Name", "kind": "translator"}
              ],
              "attachments": [
                {
                  "order": 0,
                  "size": "1.03 MB",
                  "updated_at": 1794847832,
                  "extension_type": "MP3",
                  "description": "introducing the beauty of Islam",
                  "url": "https://d1.islamhouse.com/data/en/ih_sounds/single/en-beauty.mp3"
                }
              ]
            }
        """.trimIndent()

        val item = IslamHouseApiClient.parseItemDetail(jsonBody)
        assertEquals(2846476L, item.id)
        assertEquals("Full detailed description of the audio lecture.", item.effectiveDescription())
        assertEquals("Scholar Name", item.authorNames())
        assertEquals("Translator Name", item.translatorNames())
        assertEquals("https://islamhouse.com/en/audios/2846476/", item.webPageUrl("en"))
        assertEquals("https://islamhouse.com/ar/audios/2846476/", item.webPageUrl("ar"))
        assertEquals(1, item.attachments.size)
        assertEquals("MP3", item.attachments[0].extensionType)
        assertTrue(item.attachments[0].url!!.endsWith(".mp3"))
    }
}
