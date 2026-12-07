package com.muslimhub.app.core.quran

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.muslimhub.app.data.model.AppLanguage

/**
 * Tajweed color rules directly matching Noor: Minimalist Quran (light + dark palette).
 */
enum class TajweedRule(
    val code: Char,
    val lightColor: Color,
    val darkColor: Color,
    val arabicLabel: String,
    val englishLabel: String
) {
    MADD_LAZIM('6', Color(0xFFA00A5E), Color(0xFFE04868), "مدّ ٦ حركات لزوماً", "Required Elongation (6 counts)"),
    MADD_WAJIB('4', Color(0xFFCB107B), Color(0xFFF578D0), "مدّ واجب ٤ أو ٥ حركات", "Obligatory Elongation (4–5 counts)"),
    MADD_ARID('2', Color(0xFFE98322), Color(0xFFFF9E40), "مدّ ٢ أو ٤ أو ٦ جوازاً", "Permissible Elongation (2–6 counts)"),
    MADD_NATURAL('n', Color(0xFFD99B00), Color(0xFFF4C430), "مدّ حركتان", "Natural Elongation (2 counts)"),
    GHUNNAH('g', Color(0xFF099853), Color(0xFF3AD080), "إخفاء ومواقع الغُنّة (حركتان)", "Ghunnah & Ikhfa (2 counts)"),
    SILENT('s', Color(0xFF97979E), Color(0xFF9FA1A8), "إدغام وما لا يُلفظ", "Idgham & Silent Letters"),
    TAFKHEEM('t', Color(0xFF09638A), Color(0xFF5B8DEF), "تفخيم", "Heavy Letters (Tafkheem)"),
    QALQALAH('q', Color(0xFF18A7DF), Color(0xFF33D4FF), "قلقلة", "Echoing Letters (Qalqalah)");

    fun colorFor(isDarkSurface: Boolean): Color = if (isDarkSurface) darkColor else lightColor

    fun localizedLabel(language: AppLanguage): String =
        if (language == AppLanguage.ARABIC) arabicLabel else englishLabel

    companion object {
        private val byCode = entries.associateBy { it.code }
        fun fromCode(code: Char): TajweedRule? = byCode[code]
    }
}

sealed class AzkarTextSegment {
    data class Plain(val text: String) : AzkarTextSegment()
    data class Quran(val text: String) : AzkarTextSegment()
}

object TajweedRenderer {

    private val QALQALAH_LETTERS = setOf('ق', 'ط', 'ب', 'ج', 'د')
    private val TAFKHEEM_LETTERS = setOf('خ', 'ص', 'ض', 'غ', 'ط', 'ق', 'ظ')
    private val SHADDAH = '\u0651'
    private val SUKUN_CHARS = setOf('\u0652', '\u06E1')
    private val MADDAH_MARK = '\u0653'
    private val DIACRITICS = '\u064B'..'\u065F'

    /**
     * Renders precomputed Noor tajweed spans (`start:end:code;...`) onto [text].
     */
    fun buildTajweedAnnotatedString(
        text: String,
        encodedSpans: String,
        colored: Boolean,
        isDarkSurface: Boolean
    ): AnnotatedString {
        if (!colored || encodedSpans.isBlank()) return AnnotatedString(text)
        return buildAnnotatedString {
            append(text)
            for (item in encodedSpans.split(';')) {
                val parts = item.split(':')
                if (parts.size != 3 || parts[2].length != 1) continue
                val start = parts[0].toIntOrNull() ?: continue
                val end = parts[1].toIntOrNull() ?: continue
                val rule = TajweedRule.fromCode(parts[2][0]) ?: continue
                if (start in 0 until end && end <= text.length) {
                    addStyle(
                        style = SpanStyle(color = rule.colorFor(isDarkSurface)),
                        start = start,
                        end = end
                    )
                }
            }
        }
    }

    /**
     * Lightweight rule-based Tajweed letter colorizer for Quranic excerpts inside Azkhar
     * that do not map cleanly to full ayahs (e.g., short Quranic supplication excerpts).
     */
    fun buildHeuristicQuranTajweed(
        text: String,
        colored: Boolean,
        isDarkSurface: Boolean
    ): AnnotatedString {
        if (!colored || text.isEmpty()) return AnnotatedString(text)
        return buildAnnotatedString {
            append(text)
            var i = 0
            while (i < text.length) {
                val ch = text[i]
                var end = i + 1
                while (end < text.length && (text[end] in DIACRITICS || text[end] == '\u0670' || text[end] == '\u06E1')) {
                    end++
                }
                val cluster = text.substring(i, end)

                val rule = when {
                    ch == 'ٱ' -> TajweedRule.SILENT
                    ch == 'آ' || cluster.contains(MADDAH_MARK) -> TajweedRule.MADD_WAJIB
                    (ch == 'ن' || ch == 'م') && cluster.contains(SHADDAH) -> TajweedRule.GHUNNAH
                    ch in QALQALAH_LETTERS && cluster.any { it in SUKUN_CHARS } -> TajweedRule.QALQALAH
                    ch in TAFKHEEM_LETTERS -> TajweedRule.TAFKHEEM
                    else -> null
                }

                if (rule != null) {
                    addStyle(
                        style = SpanStyle(color = rule.colorFor(isDarkSurface)),
                        start = i,
                        end = end
                    )
                }
                i = end
            }
        }
    }

    /**
     * Splits an Azkhar string into non-Quranic plain prose and ﴿...﴾ Quranic segments.
     */
    fun splitAzkarSegments(arabic: String): List<AzkarTextSegment> {
        val result = mutableListOf<AzkarTextSegment>()
        var cursor = 0
        while (cursor < arabic.length) {
            val openIdx = arabic.indexOf('﴿', cursor)
            if (openIdx < 0) {
                val tail = arabic.substring(cursor).trim()
                if (tail.isNotEmpty()) result += AzkarTextSegment.Plain(tail)
                break
            }
            if (openIdx > cursor) {
                val before = arabic.substring(cursor, openIdx).trim()
                if (before.isNotEmpty()) result += AzkarTextSegment.Plain(before)
            }
            val closeIdx = arabic.indexOf('﴾', openIdx + 1)
            if (closeIdx < 0) {
                val tail = arabic.substring(openIdx).trim()
                if (tail.isNotEmpty()) result += AzkarTextSegment.Plain(tail)
                break
            }
            val inside = arabic.substring(openIdx + 1, closeIdx).trim()
            if (inside.isNotEmpty()) {
                result += AzkarTextSegment.Quran(inside)
            }
            cursor = closeIdx + 1
        }
        return result
    }
}
