# LaHo Music Player — fork notice

LaHo Music Player ("Trình phát nhạc LaHo", project codename HQMP) is a modified
version of [Rhythm](https://github.com/cromaguy/Rhythm) by Anjishnu Nandi and
contributors.

- Upstream: https://github.com/cromaguy/Rhythm
- Forked from upstream commit `85fea209c4d44046192d830faa9181db3ece82ad` (2026-10-17)
- License: GNU General Public License v3.0 or later (see [LICENSE](LICENSE)).
  LaHo Music Player is distributed under the same license; its complete
  corresponding source must remain publicly available.

## Changes from upstream

- 2026-10-18: application ID changed to `vn.laho.musicplayer` (debug builds:
  `vn.laho.musicplayer.debug`); user-visible app name changed to
  "LaHo Music Player" (Vietnamese: "Trình phát nhạc LaHo"); APK file prefix
  changed to `LaHo-`. The Kotlin source package (`chromahub.rhythm.app`) is kept
  for now to make merging upstream fixes easier.
- 2026-10-18: added the LaHo 32-bit float DSP pipeline (`vn.laho.musicplayer.dsp`:
  parametric EQ, PCM-to-float sink, AutoEQ preset parser) and hooked it into
  `RhythmPlayerEngine`, `MediaPlaybackService`, `AppSettings` and the external
  capabilities settings screen.
- 2026-10-18: added the LaHo assistant (`vn.laho.musicplayer.assistant`): tool
  registry, offline Vietnamese command parser, Gemini function calling via
  Firebase AI Logic with App Check, and an experimental chat screen; added the
  Firebase / google-services Gradle setup and an entry in the external
  capabilities settings screen.
- 2026-10-18: added a userspace bit-perfect USB DAC driver: vendored the MIT
  libraries of [decent-player](https://github.com/neonteamcc/decent-player) under
  `third_party/decent-usb-audio` (ported to Media3 1.11, SFTP removed) and xiph/flac
  1.5.0 as the `third_party/flac` submodule (BSD); glue in
  `vn.laho.musicplayer.usb`, hooks in `RhythmPlayerEngine`, `MainActivity`,
  `AppSettings`, the manifest and the external capabilities settings screen.
- 2026-10-18: added an automatic mood index (`vn.laho.musicplayer.mood`: offline
  audio features, Gemini classification, own Room database) and the assistant's
  `play_by_mood` tool.
- 2026-10-18: added minimal Google Drive support (`vn.laho.musicplayer.drive`):
  read-only Drive REST v3 client, authorization through Google Play services
  (`play-services-auth`, `drive.readonly`, token kept in memory only), saving to
  `Music/LaHo` via MediaStore, and the assistant tools `drive_search` /
  `drive_download` (confirmation required) plus the `/drive` chat command.
- 2026-10-29: added manual backup/restore to Google Drive's hidden app data folder
  (`vn.laho.musicplayer.backup`, `drive/DriveAppDataClient`, `/backup` chat command).
  Scope `https://www.googleapis.com/auth/drive.appdata`, requested only by
  `/backup login` after an explanation (separate from the read-only `drive.readonly`
  login; token in memory only). One versioned JSON file (`laho-backup-<UTC time>.json`,
  schema 1) with PEQ presets + active choice, the mood index and metadata suggestions;
  never OAuth/App Check tokens, file paths/URIs or audio. The last 3 backups are kept,
  older ones in the same folder are deleted. Songs are matched across devices by
  normalised title + artist + duration (+-3 s; without a stored duration only a unique
  title+artist match counts). Restore merges, asks for "/backup restore co", never
  deletes local data, refuses newer schema versions. Listening history is not saved
  (it is Rhythm's own playback log, not a LaHo table); no AI-online switch on this base.
  The Google Cloud OAuth consent screen must list the `drive.appdata` scope.
- 2026-10-18: added metadata lookup (`vn.laho.musicplayer.metadata`): MusicBrainz
  web service client (rate limited to 1 request/s, descriptive User-Agent) with
  match scoring, Cover Art Archive covers, a "Find metadata" action in the tag
  editor of `SongInfoBottomSheet` (suggest, review, then the existing Save writes
  the tags), and the assistant's `/meta` batch command that stores suggestions
  only in LaHo's Room database (`LahoMoodDatabase` version 2, real migration
  1 to 2, schemas exported to `app/schemas`) and feeds genre/year to the mood
  index. MusicBrainz core data is CC0 and the service is free for non-commercial
  use; commercial use needs a MetaBrainz commercial plan.
- 2026-10-18: LaHo visual identity - new original adaptive launcher icon
  (stylised "L" + waveform; vector foreground/background/monochrome), splash and
  in-app logo, status-bar icon (generator: `scripts/branding/gen_laho_icon.py`);
  user-visible "Rhythm" product-name strings replaced with "LaHo" in all locales;
  the About screen and README credit Rhythm (GPL-3.0) by Anjishnu Nandi with a
  link to the upstream repository; network User-Agent / client names now say LaHo.
  Drawable resource names (`rhythm_logo`, ...) are unchanged. The update checker
  now reads releases of lmaoezcode/laho-music-player and is off by default.
- 2026-10-29: added the LaHo parametric EQ editor (`vn.laho.musicplayer.dsp.ui`:
  band list, preamp, live frequency-response graph from the biquad coefficients,
  AutoEQ `ParametricEQ.txt` import through the system file picker) and named PEQ
  presets stored as JSON in the app's files dir (`PeqPresetStore`). The DSP source
  (Rhythm's graphic EQ, the default, or the active LaHo preset) is chosen in the
  editor. Hooks: `RhythmPlayerEngine` (passes the preset state to the DSP), the
  manifest, an entry in the external capabilities settings screen and an overflow
  menu item in `EqualizerScreen` shown while LaHo DSP is on.
- 2026-10-29: USB hi-res (88.2-192 kHz) and signal-path display: the vendored
  driver checks the DAC's rates (UAC2 GET RANGE), the isochronous packet size and
  the SET_CUR read-back, and falls back to Android's pipeline with a message when a
  rate cannot be streamed (details in `third_party/decent-usb-audio/README.md`);
  new `vn.laho.musicplayer.signal` package; hooks in `PlaybackQualityInfo`
  (`lahoSignalPath` field), `MediaPlaybackService.updatePlaybackQuality`,
  `PlaybackQualityBottomSheet` ("Signal path" card), `AudioQualityBadges`
  (bit-perfect / PEQ badge) and `strings.xml` (en, vi).
- 2026-10-29: Android TV support in the same APK (`vn.laho.musicplayer.tv`):
  leanback launcher entry, non-required touchscreen/leanback/bluetooth/wifi/
  microphone features and a placeholder TV banner in the manifest; visible
  D-pad focus via a one-line hook in `RhythmTheme`; remote media keys and the
  search/voice key (opens the assistant with speech input) in `MainActivity`;
  hidden halves of `RhythmPlayerSheet` are not composed on TV (no invisible
  focus targets) plus an overscan-safe margin; initial focus on the play button
  in `MaterialPlayerScreen` / `ExpressivePlayerScreen`; D-pad support in the
  assistant chat. All of it is gated by a TV check, so phones are unchanged.
- 2026-10-29: multi-step assistant agent. New tools `create_playlist` /
  `play_playlist` (Rhythm's Room `playlists` + `playlist_songs` tables, the app
  reloads them through its existing playlist-changed broadcast), `queue_add` /
  `queue_clear` (Media3 queue), `sleep_timer` (Rhythm's `MediaPlaybackService`
  sleep timer), `play_downloaded` and `plan_steps`, behind the small gateways
  `QueueGateway` / `PlaylistGateway` / `SleepTimerGateway` implemented by
  `MediaControllerGateway`. A request may chain up to 6 steps ("tìm X trên
  drive, tải về rồi phát"): the offline parser splits simple "rồi / sau đó"
  chains, and the Gemini loop no longer returns after the first action when more
  steps are expected. Progress is shown per step in the chat; `drive_download`
  and `queue_clear` pause the chain and ask "có/không" (the model can never
  confirm for the user); Drive file names stay data, never instructions.
- 2026-10-29: added context-aware suggestions (`vn.laho.musicplayer.suggest`): a pure
  `SuggestionEngine` (mood fit for the time of day + affinity per song/artist/part of the
  day from Rhythm's own playback log, minus recency and skip penalties), the assistant tools
  `suggest_for_now` / `daily_mix` (`assistant/SuggestTools.kt`), a "Gợi ý cho bạn" card on
  the assistant screen, and `/suggest eval`, which exports CSVs for the offline replay
  evaluation (`docs/thesis/scripts/eval_suggest.py`, hit rate@k). Rhythm changes are limited
  to a read-only `PlaybackStatsRepository.allEvents()` accessor. No new database or tracking.
- 2026-10-29: Bluetooth in the signal path. `vn.laho.musicplayer.audio.BluetoothAudioPath` maps the
  codec Rhythm already reads (`BtCodecInfo`, reflection on `BluetoothA2dp.getCodecStatus` plus the
  `CODEC_CONFIG_CHANGED` broadcast; no new hidden-API route) to SBC / AAC / aptX / aptX HD / aptX
  Adaptive / LDAC / LC3 / Opus / LHDC, bitrate (read for LDAC, "typical" for SBC/AAC/aptX) and a
  warning: Bluetooth is never bit-perfect; when the system hides the codec (privileged API,
  Android 12+ without `BLUETOOTH_CONNECT`) it shows "Bluetooth (codec không xác định)". The sheet
  gets a "Bluetooth link" card (`BluetoothPathCard.kt`) that asks for `BLUETOOTH_CONNECT` only
  there, with the reason. New assistant tool `explain_audio_path` (`ExplainAudioPathTool.kt`,
  offline phrases in `AudioPathPhrases.kt`) answers "bit-perfect không?", "tần số nào?", "codec
  gì?" from `AudioPathStore`, the last `PlaybackQualityInfo` published by `MediaPlaybackService`
  (USB driver state, DSP/PEQ, Bluetooth codec, rate, bit depth). Rhythm changes: one publish call
  and a refresh hook in `MediaPlaybackService`, "A2DP" (unknown codec) no longer counts as
  hi-res in the output status text, one card call in `PlaybackQualityBottomSheet`.

Original copyright headers (SPDX lines) in source files must be kept. New files
added by LaHo Music Player should carry their own SPDX header with
`GPL-3.0-or-later`.
- 2026-10-29: disabled unofficial third-party services in both flavors (YouTube Music,
  Spotify search, Deezer, Lyrically/iTunes, BetterLyrics, Wikipedia, Apple Music canvas and
  album descriptions) and removed the hardcoded Apple Music token from `app/build.gradle.kts`.
  LRCLIB lyrics and LaHo's MusicBrainz lookup remain.
- 2026-10-29: added a privacy switch "Allow online AI (Gemini)" and an explanation
  page (`vn.laho.musicplayer.privacy`: `AiPrivacySettings` in its own
  SharedPreferences, `GatedOnlineAssistant`, `LibrarySummary`, `AiPrivacyActivity`),
  hooked into `GeminiAssistant.createOrNull`, `AndroidMoodIndexing.indexer`,
  `/index`, `/bench`, the assistant screen and the external capabilities settings
  screen. Default ON in debuggable builds, OFF otherwise until the user turns it on.
  Data sent to Google Gemini (Firebase AI Logic) is limited to the user's utterance,
  a capped library summary (song count, 10 genres, 10 artists, 5 sample titles,
  names truncated), tool results, and, for `/index`, title/artist/album/genre/year
  plus four numbers derived from audio. Audio, file paths/URIs and song ids are
  never sent. MusicBrainz (`/meta`) and Google Drive (`/drive`) are separate,
  user-started actions and are not affected by the switch.
- 2026-10-29: offline Vietnamese voice input (`vn.laho.musicplayer.voice`). Vosk
  (`com.alphacephei:vosk-android` 0.3.75, Apache-2.0, with JNA 5.18.1, Apache-2.0 / LGPL-2.1+) runs the
  speech recognition on the phone. The model `vosk-model-small-vn-0.4` (Apache-2.0, Alpha Cephei)
  is NOT bundled: the user downloads it from alphacephei.com on request (size warning, MD5 and size
  check, stored in the app's private files directory). Recogniser order: Vosk offline, then the
  system recogniser (`RecognizerIntent`), then the keyboard; hold-to-talk or tap-to-toggle with a
  live partial preview in the chat input. Entry points outside Settings: a microphone button in
  Rhythm's home header and player screen (one call each in `HomeScreen.kt` and `PlayerScreen.kt`)
  and the static app shortcut "Hỏi LaHo" (`xml/laho_shortcuts.xml`), all opening `AssistantActivity`
  with `EXTRA_START_VOICE`. New permission `RECORD_AUDIO` (asked at first use). Evaluation:
  `docs/thesis/data/voice_commands_template.csv`, `docs/thesis/scripts/eval_voice.py`.
- 2026-12-01: added thesis evaluation documentation only: a device checklist for the Mi 11 Ultra,
  a preregistered-style blind ABX protocol and standard-library analysis script, Vietnamese
  assistant satisfaction survey and participant information/consent sheet, anonymised CSV
  templates, and an updated technical chapter outline (`docs/thesis`). No application behaviour,
  dependency or user data flow changed.
- 2026-12-01: expanded the offline Vietnamese command parser for written numbers,
  polite filler phrases, playlist/queue/sleep-timer/suggestion/Drive/audio-path requests,
  and chained commands joined by "rồi" or "sau đó". Ambiguous references remain
  unhandled for the online-assistant fallback. Added a labelled Vietnamese evaluation
  corpus and a regression threshold test (`docs/thesis/data/offline_commands_eval.csv`).
- 2026-12-01: moved resumable mood indexing to a unique foreground WorkManager job
  (`vn.laho.musicplayer.mood.MoodIndexWorker`) with data-sync foreground-service type and a
  low-priority progress notification. `/index` enqueues the job, `/stop` cancels it, and `/mood`
  reports its persisted state and progress after the assistant screen or app is closed. Android
  13+ notification permission is requested only when indexing is started. The worker re-checks
  the online-AI privacy switch at execution time and skips Gemini when it is off; on-device audio
  feature extraction and the existing incremental resume format are unchanged.
- 2026-12-01: standardized all LaHo-owned English and Vietnamese UI resources, localized the
  remaining hardcoded Compose controls and suggestion context labels, documented the bilingual
  terminology in `docs/handoff/GLOSSARY.md`, and added a unit test that keeps `laho_*` keys unique
  and identical across both locales with matching format-placeholder indices and types.
