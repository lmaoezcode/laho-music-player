// SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
// SPDX-License-Identifier: GPL-3.0-or-later

package vn.laho.musicplayer.assistant.commands

import android.content.Context
import vn.laho.musicplayer.mood.AndroidMoodIndexing
import vn.laho.musicplayer.mood.Mood
import vn.laho.musicplayer.mood.MoodIndexScheduler
import vn.laho.musicplayer.mood.MoodProgressText
import vn.laho.musicplayer.mood.MoodStore
import vn.laho.musicplayer.mood.MoodWorkStart
import vn.laho.musicplayer.mood.MoodWorkStatus
import vn.laho.musicplayer.mood.MoodWorkCoordinator
import vn.laho.musicplayer.mood.WorkManagerMoodIndexScheduler

/** Mood index commands backed by a unique foreground WorkManager job. */
class MoodCommand(
    private val context: Context,
    private val store: MoodStore,
    private val scheduler: MoodIndexScheduler = WorkManagerMoodIndexScheduler(context),
) : SlashCommand {
    override val prefixes = listOf("/index", "/mood", "/stop")
    private val work = MoodWorkCoordinator(scheduler)

    override suspend fun run(input: String, chat: ChatSink) {
        when {
            input.startsWith("/index") -> index(chat)
            input.startsWith("/stop") -> stop(chat)
            input.startsWith("/mood export") -> {
                val file = AndroidMoodIndexing.exportCsv(context, store)
                chat.post("Đã xuất ${file.absolutePath}")
            }
            input.startsWith("/mood reset") -> {
                store.clear()
                chat.post("Đã xoá chỉ mục tâm trạng.")
            }
            else -> status(chat)
        }
    }

    private suspend fun index(chat: ChatSink) {
        val llmAllowed = vn.laho.musicplayer.privacy.AiPrivacySettings.get(context).isOnlineEnabled()
        val result = work.start()
        chat.post(
            if (result == MoodWorkStart.ALREADY_ACTIVE) {
                "Chỉ mục tâm trạng đang chạy nền. Gõ /mood để xem tiến độ hoặc /stop để dừng."
            } else {
                "Đã xếp chỉ mục tâm trạng chạy nền. Bạn có thể đóng ứng dụng; gõ /mood để xem tiến độ hoặc /stop để dừng." +
                    if (llmAllowed) "" else " AI online đang tắt: chỉ phân tích âm thanh trên máy, bỏ qua Gemini."
            },
        )
    }

    private suspend fun stop(chat: ChatSink) {
        chat.post(
            if (work.stop()) {
                "Đã dừng. Gõ /index để tiếp tục từ chỗ dừng."
            } else {
                "Không có tác vụ lập chỉ mục tâm trạng đang chạy."
            },
        )
    }

    private suspend fun status(chat: ChatSink) {
        val workStatus = work.current()
        val records = store.all()
        val profiles = records.mapNotNull { it.profile() }
        val byMood = Mood.values().joinToString(", ") { mood ->
            "${mood.label} ${profiles.count { mood in it.moods }}"
        }
        val workLine = when (workStatus?.state) {
            MoodWorkStatus.State.ENQUEUED -> "Tác vụ nền đang chờ. "
            MoodWorkStatus.State.RUNNING -> workStatus.progress?.let { "Tác vụ nền: ${MoodProgressText.line(it)} " }
                ?: "Tác vụ nền đang chạy. "
            MoodWorkStatus.State.SUCCEEDED -> "Tác vụ nền gần nhất đã hoàn tất. "
            MoodWorkStatus.State.FAILED -> "Tác vụ nền gần nhất bị lỗi${workStatus.error?.let { ": $it" }.orEmpty()}. "
            MoodWorkStatus.State.CANCELLED -> "Tác vụ nền gần nhất đã dừng; /index sẽ tiếp tục phần còn lại. "
            null -> "Chưa có tác vụ nền. "
        }
        chat.post(
            workLine + "Chỉ mục: ${records.size} bài " +
                "(${records.count { it.hasFeatures && it.featureError == null }} có đặc trưng âm thanh, " +
                "${records.count { it.hasVerdict }} đã qua Gemini). Theo nhãn: $byMood.",
        )
    }
}
