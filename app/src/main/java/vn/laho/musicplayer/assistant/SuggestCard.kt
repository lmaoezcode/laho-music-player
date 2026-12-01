// SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
// SPDX-License-Identifier: GPL-3.0-or-later

package vn.laho.musicplayer.assistant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import chromahub.rhythm.app.R
import vn.laho.musicplayer.mood.Mood
import vn.laho.musicplayer.mood.MoodIndex
import vn.laho.musicplayer.suggest.ListeningHistory
import vn.laho.musicplayer.suggest.SuggestContext
import vn.laho.musicplayer.suggest.SuggestionEngine
import vn.laho.musicplayer.suggest.TimeBucket

/** What the "Gợi ý cho bạn" card shows: a context label and the top few "title – artist" lines. */
data class SuggestPreview(val context: SuggestContext, val lines: List<String>)

suspend fun loadSuggestPreview(
    player: PlayerGateway,
    moodIndex: MoodIndex?,
    history: ListeningHistory?,
    count: Int = 3,
    nowMs: Long = System.currentTimeMillis(),
): SuggestPreview {
    val context = SuggestContext.at(nowMs)
    val ranked = SuggestionEngine().rank(
        suggestCandidates(player, moodIndex), history?.events().orEmpty(), context, nowMs, count,
    )
    return SuggestPreview(context, ranked.map { "${it.song.title} – ${it.song.artist}" })
}

/** Card on the assistant screen: top suggestions for this moment, with play and daily-mix buttons. */
@Composable
fun SuggestCard(preview: SuggestPreview?, enabled: Boolean, onPlayNow: () -> Unit, onDailyMix: () -> Unit, modifier: Modifier = Modifier) {
    if (preview == null || preview.lines.isEmpty()) return
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.laho_suggest_title, localizedContextLabel(preview.context)),
                style = MaterialTheme.typography.titleSmall,
            )
            for (line in preview.lines) {
                Text(line, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onPlayNow, enabled = enabled) {
                    Text(stringResource(R.string.laho_suggest_play_now))
                }
                OutlinedButton(onClick = onDailyMix, enabled = enabled) {
                    Text(stringResource(R.string.laho_suggest_daily_mix))
                }
            }
        }
    }
}

@Composable
private fun localizedContextLabel(context: SuggestContext): String {
    val label = context.mood?.let {
        stringResource(
            when (it) {
                Mood.HAPPY -> R.string.laho_suggest_mood_happy
                Mood.SAD -> R.string.laho_suggest_mood_sad
                Mood.CALM -> R.string.laho_suggest_mood_calm
                Mood.ENERGETIC -> R.string.laho_suggest_mood_energetic
                Mood.ROMANTIC -> R.string.laho_suggest_mood_romantic
                Mood.FOCUS -> R.string.laho_suggest_mood_focus
                Mood.INTENSE -> R.string.laho_suggest_mood_intense
            },
        )
    } ?: if (context.explicit) {
        stringResource(R.string.laho_suggest_context_requested)
    } else {
        stringResource(
            when (context.bucket) {
                TimeBucket.MORNING -> R.string.laho_suggest_context_morning
                TimeBucket.AFTERNOON -> R.string.laho_suggest_context_afternoon
                TimeBucket.EVENING -> R.string.laho_suggest_context_evening
                TimeBucket.LATE_NIGHT -> R.string.laho_suggest_context_late_night
            },
        )
    }
    return if (context.weekend && !context.explicit) {
        stringResource(R.string.laho_suggest_context_weekend, label)
    } else {
        label
    }
}
