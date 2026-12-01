// SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
// SPDX-License-Identifier: GPL-3.0-or-later

package vn.laho.musicplayer.mood

/** Platform-independent snapshot used by the assistant and unit tests. */
data class MoodWorkStatus(
    val state: State,
    val progress: IndexProgress? = null,
    val error: String? = null,
) {
    enum class State { ENQUEUED, RUNNING, SUCCEEDED, FAILED, CANCELLED }

    val isActive: Boolean get() = state == State.ENQUEUED || state == State.RUNNING
}

enum class MoodWorkStart { ENQUEUED, ALREADY_ACTIVE }

/** Small seam around WorkManager so command behaviour is testable with a fake. */
interface MoodIndexScheduler {
    suspend fun enqueue(): MoodWorkStart
    suspend fun cancel(): Boolean
    suspend fun status(): MoodWorkStatus?
}

/** Decides whether a request starts, keeps, or cancels the resumable unique job. */
class MoodWorkCoordinator(private val scheduler: MoodIndexScheduler) {
    suspend fun start(): MoodWorkStart = scheduler.enqueue()
    suspend fun stop(): Boolean = scheduler.cancel()
    suspend fun current(): MoodWorkStatus? = scheduler.status()
}

object MoodProgressText {
    fun percent(progress: IndexProgress): Int = when (progress.stage) {
        IndexProgress.Stage.DONE -> 100
        else -> if (progress.total <= 0) 0 else
            (progress.done.coerceIn(0, progress.total) * 100 / progress.total).coerceIn(0, 100)
    }

    fun line(progress: IndexProgress): String = when (progress.stage) {
        IndexProgress.Stage.AUDIO -> {
            val position = if (progress.total == 0) 0 else (progress.done + 1).coerceAtMost(progress.total)
            "Phân tích âm thanh $position/${progress.total}: ${progress.current.orEmpty()}"
        }
        IndexProgress.Stage.LLM -> "Gemini phân loại ${progress.done}/${progress.total} bài…"
        IndexProgress.Stage.DONE -> "Hoàn tất."
    }
}
