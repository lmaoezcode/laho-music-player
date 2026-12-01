// SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
// SPDX-License-Identifier: GPL-3.0-or-later

package vn.laho.musicplayer.assistant

import java.text.Normalizer

/** Text helpers for matching Vietnamese with or without diacritics. */
object VietnameseText {

    internal const val NUMBER_PATTERN =
        "(?:\\d{1,3}|(?:khong|mot|hai|ba|bon|tu|nam|lam|nham|sau|bay|tam|chin|muoi|tram|linh|le)" +
            "(?:\\s+(?:khong|mot|hai|ba|bon|tu|nam|lam|nham|sau|bay|tam|chin|muoi|tram|linh|le)){0,4})"

    private val COMBINING_MARKS = Regex("\\p{Mn}+")

    /**
     * Lower-cases and strips diacritics ("Tạm dừng" → "tam dung", "Đen Vâu" → "den vau").
     *
     * The result has exactly the same length as the NFC form of [text], character for
     * character, so match positions found in the folded string can be used to cut the
     * original text (keeping the user's diacritics in song/artist names).
     */
    fun fold(text: String): String {
        val nfc = Normalizer.normalize(text, Normalizer.Form.NFC)
        val sb = StringBuilder(nfc.length)
        for (ch in nfc) sb.append(foldChar(ch))
        return sb.toString()
    }

    /** NFC form of [text]; use together with [fold] to keep indices aligned. */
    fun nfc(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFC)

    private fun foldChar(ch: Char): Char {
        when (ch) {
            'đ', 'Đ' -> return 'd'
        }
        val decomposed = Normalizer.normalize(ch.toString(), Normalizer.Form.NFD)
        val stripped = COMBINING_MARKS.replace(decomposed, "")
        return if (stripped.length == 1) stripped[0].lowercaseChar() else ch.lowercaseChar()
    }

    /** Folded text split into words (letters/digits only). */
    fun tokens(text: String): List<String> =
        fold(text).split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }

    /** Parses a Vietnamese number written as digits or words (0..999). */
    fun number(text: String): Int? {
        val normalized = nfc(text).trim().lowercase()
        normalized.toIntOrNull()?.let { return it.takeIf { value -> value in 0..999 } }
        val words = normalized.split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return null

        var index = 0
        var value = 0
        var hasHundreds = false
        val first = digit(words[0])
        if (words.size >= 2 && isHundred(words[1]) && first != null && first in 1..9) {
            value = first * 100
            hasHundreds = true
            index = 2
        }
        val rest = words.subList(index, words.size)
        if (rest.isEmpty()) return if (hasHundreds) value else null

        if (hasHundreds && isZeroJoiner(rest[0])) {
            if (rest.size != 2) return null
            val unit = digit(rest[1]) ?: return null
            return if (unit in 1..9) value + unit else null
        }
        if (isTen(rest[0])) {
            return when (rest.size) {
                1 -> value + 10
                2 -> {
                    val unit = digit(rest[1]) ?: return null
                    if (rest[1] in setOf("mốt", "tư") || unit == 0) null else value + 10 + unit
                }
                else -> null
            }
        }
        if (rest.size >= 2 && isTens(rest[1])) {
            val tens = digit(rest[0]) ?: return null
            if (tens !in 2..9) return null
            return when (rest.size) {
                2 -> value + tens * 10
                3 -> {
                    val unit = digit(rest[2]) ?: return null
                    if (unit == 0) null else value + tens * 10 + unit
                }
                else -> null
            }
        }
        if (rest.size == 1) return digit(rest[0])?.let { value + it }
        return null
    }

    private fun digit(word: String): Int? = when (fold(word)) {
        "khong" -> 0
        "mot" -> 1
        "hai" -> 2
        "ba" -> 3
        "bon", "tu" -> 4
        "nam", "lam", "nham" -> 5
        "sau" -> 6
        "bay" -> 7
        "tam" -> 8
        "chin" -> 9
        else -> null
    }

    private fun isHundred(word: String) = fold(word) == "tram"
    private fun isZeroJoiner(word: String) = fold(word) in setOf("linh", "le")
    private fun isTen(word: String) = fold(word) == "muoi"
    private fun isTens(word: String) = fold(word) == "muoi"
}
