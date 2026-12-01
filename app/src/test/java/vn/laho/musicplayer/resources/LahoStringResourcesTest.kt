// SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
// SPDX-License-Identifier: GPL-3.0-or-later

package vn.laho.musicplayer.resources

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class LahoStringResourcesTest {
    @Test
    fun englishAndVietnameseHaveTheSameUniqueKeys() {
        val english = readStrings("values")
        val vietnamese = readStrings("values-vi")

        assertNoDuplicateKeys("English", english)
        assertNoDuplicateKeys("Vietnamese", vietnamese)
        assertEquals(
            "The laho_* resource keys differ between English and Vietnamese",
            english.map { it.name }.toSet(),
            vietnamese.map { it.name }.toSet(),
        )
    }

    @Test
    fun englishAndVietnamesePlaceholdersMatch() {
        val english = readStrings("values").associateBy { it.name }
        val vietnamese = readStrings("values-vi").associateBy { it.name }

        english.keys.sorted().forEach { key ->
            assertEquals(
                "Placeholder index/type mismatch for $key",
                placeholders(english.getValue(key).value),
                placeholders(vietnamese.getValue(key).value),
            )
        }
    }

    private fun assertNoDuplicateKeys(locale: String, resources: List<StringResource>) {
        val duplicates = resources.groupingBy { it.name }.eachCount().filterValues { it > 1 }
        assertTrue("Duplicate laho_* keys in $locale: $duplicates", duplicates.isEmpty())
    }

    private fun readStrings(directory: String): List<StringResource> {
        val file = sequenceOf(
            File("src/main/res/$directory/strings.xml"),
            File("app/src/main/res/$directory/strings.xml"),
        ).firstOrNull(File::isFile) ?: error("Cannot find $directory/strings.xml")
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = document.getElementsByTagName("string")
        return buildList {
            for (index in 0 until nodes.length) {
                val element = nodes.item(index) as Element
                val name = element.getAttribute("name")
                if (name.startsWith("laho_")) add(StringResource(name, element.textContent))
            }
        }
    }

    private fun placeholders(value: String): List<String> = PLACEHOLDER.findAll(value)
        .map { match -> "${match.groups[1]?.value ?: "_"}:${match.groupValues[2].lowercase()}" }
        .sorted()
        .toList()

    private data class StringResource(val name: String, val value: String)

    private companion object {
        val PLACEHOLDER = Regex("(?<!%)%(?!%)(?:(\\d+)\\${'$'})?[-#+ 0,(<]*\\d*(?:\\.\\d+)?([a-zA-Z])")
    }
}
