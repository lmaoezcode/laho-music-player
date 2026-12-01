// SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
// SPDX-License-Identifier: GPL-3.0-or-later

package vn.laho.musicplayer.assistant

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineCommandsEvalTest {

    private val parser = OfflineCommandParser()

    @Test
    fun labelledVietnameseCommandsMeetAccuracyThreshold() {
        val cases = loadCases()
        val failures = cases.mapNotNull { case ->
            val actual = parser.parsePlan(case.sentence)
            val actualTools = actual?.joinToString("|") { it.name } ?: "null"
            val toolsMatch = actualTools == case.expectedTools
            val argsMatch = toolsMatch && primaryArgsMatch(actual, case.expectedPrimary)
            if (argsMatch) null else "${case.sentence} -> $actual (expected ${case.expectedTools}; ${case.expectedPrimary})"
        }
        val matched = cases.size - failures.size
        val rate = matched.toDouble() / cases.size
        println("Offline command evaluation: $matched/${cases.size} = ${"%.1f".format(rate * 100)}%")
        failures.take(20).forEach { println("  MISS: $it") }
        assertTrue(
            "Offline command match rate ${"%.1f".format(rate * 100)}% is below ${MIN_MATCH_RATE * 100}%",
            rate >= MIN_MATCH_RATE,
        )
    }

    private fun primaryArgsMatch(actual: List<ToolCall>?, expected: String): Boolean {
        if (expected.isBlank() || expected == "-") return true
        if (actual == null) return false
        val perStep = expected.split('|')
        if (perStep.size != actual.size) return false
        return perStep.zip(actual).all { (spec, call) ->
            if (spec == "-") true else spec.split(';').all { pair ->
                val (key, value) = pair.split('=', limit = 2)
                call.args[key]?.toString() == value
            }
        }
    }

    private fun loadCases(): List<EvalCase> {
        val userDir = requireNotNull(System.getProperty("user.dir"))
        val root = generateSequence(File(userDir)) { it.parentFile }
            .firstOrNull { File(it, DATA_PATH).isFile }
            ?: error("Cannot find $DATA_PATH from ${System.getProperty("user.dir")}")
        return File(root, DATA_PATH).readLines(Charsets.UTF_8)
            .drop(1)
            .filter { it.isNotBlank() && !it.startsWith('#') }
            .mapIndexed { index, line ->
                val columns = line.split(',', limit = 3)
                check(columns.size == 3) { "Invalid CSV row ${index + 2}: $line" }
                EvalCase(columns[0], columns[1], columns[2])
            }
            .also { check(it.size >= 120) { "Evaluation set must contain at least 120 cases" } }
    }

    private data class EvalCase(val sentence: String, val expectedTools: String, val expectedPrimary: String)

    private companion object {
        const val DATA_PATH = "docs/thesis/data/offline_commands_eval.csv"
        const val MIN_MATCH_RATE = 0.95
    }
}
