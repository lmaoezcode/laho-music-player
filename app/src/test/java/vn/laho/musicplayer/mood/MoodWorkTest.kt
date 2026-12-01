// SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
// SPDX-License-Identifier: GPL-3.0-or-later

package vn.laho.musicplayer.mood

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodWorkTest {
    private class FakeScheduler : MoodIndexScheduler {
        var value: MoodWorkStatus? = null
        var starts = 0
        var stops = 0

        override suspend fun enqueue(): MoodWorkStart {
            starts++
            if (value?.isActive == true) return MoodWorkStart.ALREADY_ACTIVE
            value = MoodWorkStatus(MoodWorkStatus.State.ENQUEUED)
            return MoodWorkStart.ENQUEUED
        }

        override suspend fun cancel(): Boolean {
            stops++
            if (value?.isActive != true) return false
            value = MoodWorkStatus(MoodWorkStatus.State.CANCELLED)
            return true
        }

        override suspend fun status() = value
    }

    @Test fun activeWorkIsKeptAndCancelledBeforeResume() = runBlocking {
        val fake = FakeScheduler()
        val coordinator = MoodWorkCoordinator(fake)

        assertEquals(MoodWorkStart.ENQUEUED, coordinator.start())
        assertEquals(MoodWorkStart.ALREADY_ACTIVE, coordinator.start())
        assertTrue(coordinator.stop())
        assertFalse(coordinator.stop())
        assertEquals(MoodWorkStart.ENQUEUED, coordinator.start())
        assertEquals(3, fake.starts)
        assertEquals(2, fake.stops)
    }

    @Test fun statusPassesThroughFakeScheduler() = runBlocking {
        val fake = FakeScheduler()
        val coordinator = MoodWorkCoordinator(fake)
        assertNull(coordinator.current())
        fake.value = MoodWorkStatus(
            MoodWorkStatus.State.RUNNING,
            IndexProgress(IndexProgress.Stage.AUDIO, 4, 10, "Song"),
        )
        assertEquals(4, coordinator.current()!!.progress!!.done)
    }

    @Test fun progressMappingIsBoundedAndStageAware() {
        assertEquals(0, MoodProgressText.percent(IndexProgress(IndexProgress.Stage.AUDIO, 0, 0)))
        assertEquals(40, MoodProgressText.percent(IndexProgress(IndexProgress.Stage.AUDIO, 4, 10)))
        assertEquals(100, MoodProgressText.percent(IndexProgress(IndexProgress.Stage.LLM, 20, 10)))
        assertEquals(100, MoodProgressText.percent(IndexProgress(IndexProgress.Stage.DONE, 0, 0)))
        assertTrue(MoodProgressText.line(IndexProgress(IndexProgress.Stage.AUDIO, 4, 10, "Song")).contains("5/10"))
    }
}
