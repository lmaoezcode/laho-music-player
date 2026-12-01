// SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
// SPDX-License-Identifier: GPL-3.0-or-later

package vn.laho.musicplayer.mood

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.ForegroundInfo
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import chromahub.rhythm.app.R
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MoodIndexWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return try {
            publish(IndexProgress(IndexProgress.Stage.AUDIO, 0, 0))
            val allowLlm = vn.laho.musicplayer.privacy.AiPrivacySettings.get(applicationContext).isOnlineEnabled()
            val report = AndroidMoodIndexing.indexer(
                applicationContext,
                RoomMoodStore.get(applicationContext),
                allowLlm = allowLlm,
            ).run(::publish)
            Result.success(
                Data.Builder()
                    .putInt(KEY_SONGS, report.songs)
                    .putInt(KEY_INDEXED, report.indexedWithMood)
                    .build(),
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Mood indexing worker failed", e)
            Result.failure(Data.Builder().putString(KEY_ERROR, e.message ?: e::class.simpleName).build())
        }
    }

    private suspend fun publish(progress: IndexProgress) {
        setProgress(progress.toData())
        setForeground(foregroundInfo(progress))
    }

    private fun foregroundInfo(progress: IndexProgress): ForegroundInfo {
        ensureChannel()
        val percent = MoodProgressText.percent(progress)
        val text = when (progress.stage) {
            IndexProgress.Stage.AUDIO -> applicationContext.getString(
                R.string.laho_mood_notification_audio,
                if (progress.total == 0) 0 else (progress.done + 1).coerceAtMost(progress.total),
                progress.total,
            )
            IndexProgress.Stage.LLM -> applicationContext.getString(
                R.string.laho_mood_notification_llm,
                progress.done,
                progress.total,
            )
            IndexProgress.Stage.DONE -> applicationContext.getString(R.string.laho_mood_notification_done)
        }
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(applicationContext.getString(R.string.laho_mood_notification_title))
            .setContentText(text)
            .setOnlyAlertOnce(true)
            .setOngoing(progress.stage != IndexProgress.Stage.DONE)
            .setProgress(100, percent, progress.total <= 0)
            .addAction(
                0,
                applicationContext.getString(R.string.laho_mood_notification_stop),
                WorkManager.getInstance(applicationContext).createCancelPendingIntent(id),
            )
            .build()
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                applicationContext.getString(R.string.laho_mood_notification_channel),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    companion object {
        const val UNIQUE_WORK = "laho_mood_index"
        private const val CHANNEL_ID = "laho_mood_indexing"
        private const val NOTIFICATION_ID = 0x4c41484f
        private const val TAG = "LahoMoodWorker"
        const val KEY_STAGE = "stage"
        const val KEY_DONE = "done"
        const val KEY_TOTAL = "total"
        const val KEY_CURRENT = "current"
        const val KEY_ERROR = "error"
        const val KEY_SONGS = "songs"
        const val KEY_INDEXED = "indexed"

        fun request() = OneTimeWorkRequestBuilder<MoodIndexWorker>().build()

        fun IndexProgress.toData(): Data = Data.Builder()
            .putString(KEY_STAGE, stage.name)
            .putInt(KEY_DONE, done)
            .putInt(KEY_TOTAL, total)
            .putString(KEY_CURRENT, current)
            .build()

        fun Data.toProgress(): IndexProgress? {
            val stage = getString(KEY_STAGE)?.let { runCatching { IndexProgress.Stage.valueOf(it) }.getOrNull() }
                ?: return null
            return IndexProgress(stage, getInt(KEY_DONE, 0), getInt(KEY_TOTAL, 0), getString(KEY_CURRENT))
        }
    }
}

class WorkManagerMoodIndexScheduler(context: Context) : MoodIndexScheduler {
    private val work = WorkManager.getInstance(context.applicationContext)

    override suspend fun enqueue(): MoodWorkStart = withContext(Dispatchers.IO) {
        val active = infos().any { !it.state.isFinished }
        work.enqueueUniqueWork(MoodIndexWorker.UNIQUE_WORK, ExistingWorkPolicy.KEEP, MoodIndexWorker.request())
            .result.get(30, TimeUnit.SECONDS)
        if (active) MoodWorkStart.ALREADY_ACTIVE else MoodWorkStart.ENQUEUED
    }

    override suspend fun cancel(): Boolean = withContext(Dispatchers.IO) {
        val active = infos().any { !it.state.isFinished }
        if (active) {
            work.cancelUniqueWork(MoodIndexWorker.UNIQUE_WORK).result.get(30, TimeUnit.SECONDS)
        }
        active
    }

    override suspend fun status(): MoodWorkStatus? = withContext(Dispatchers.IO) {
        infos().lastOrNull()?.let(::map)
    }

    private fun infos(): List<WorkInfo> = work.getWorkInfosForUniqueWork(MoodIndexWorker.UNIQUE_WORK)
        .get(30, TimeUnit.SECONDS)

    private fun map(info: WorkInfo): MoodWorkStatus {
        val state = when (info.state) {
            WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> MoodWorkStatus.State.ENQUEUED
            WorkInfo.State.RUNNING -> MoodWorkStatus.State.RUNNING
            WorkInfo.State.SUCCEEDED -> MoodWorkStatus.State.SUCCEEDED
            WorkInfo.State.FAILED -> MoodWorkStatus.State.FAILED
            WorkInfo.State.CANCELLED -> MoodWorkStatus.State.CANCELLED
        }
        val data = if (info.state.isFinished) info.outputData else info.progress
        return MoodWorkStatus(
            state,
            with(MoodIndexWorker) { data.toProgress() },
            data.getString(MoodIndexWorker.KEY_ERROR),
        )
    }
}
