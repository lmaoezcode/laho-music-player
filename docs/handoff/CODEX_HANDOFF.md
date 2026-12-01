# Bàn giao cho Codex (cập nhật 01/12/2026)

Đọc `AGENTS.md` ở thư mục gốc trước. File này ghi trạng thái, các nhánh và danh sách việc.

## 1. Trạng thái

- **`laho`** (a46de61e): nhánh tích hợp ổn định, đã có bản demo cũ. Chưa nhận các tính năng mới.
- **`rc/1`**: ứng viên phát hành, gộp mọi tính năng bên dưới. **384 unit test qua**, `assembleGithubDebug` thành công.
  - **Chưa thử trên máy thật.** Chủ dự án sẽ thử `rc/1` trên Mi 11 rồi mới gộp vào `laho`.

| Tính năng | Package chính | Nhánh gốc (đã gộp vào `rc/1`) |
|---|---|---|
| PEQ float 32-bit + màn chỉnh PEQ, nhập AutoEQ, preset | `dsp` | `claude/feat-peq-screen` |
| USB DAC bit-perfect, hi-res 88,2–192 kHz, hiển thị đường tín hiệu | `usb`, `signal`, `third_party/decent-usb-audio` | `feat/usb-hires-signal-path` |
| Codec Bluetooth trong đường tín hiệu + tool `explain_audio_path` | `audio`, `assistant` | `feat/bt-codec-audio-path` |
| `AudioOutputPolicy` (một quyết định cho đường âm thanh) | `audio` | `refactor/audio-mode` |
| Trợ lý offline + Gemini function calling | `assistant` | (có sẵn trên `laho`) |
| Lệnh slash tách thành `CommandRouter` | `assistant/commands` | `refactor/command-router` |
| Trợ lý đa bước (playlist, hàng đợi, hẹn giờ, chuỗi lệnh, xác nhận) | `assistant` | `feat/agent-assistant` |
| Mood index (âm thanh + LLM, hiệu chỉnh theo phân vị) | `mood` | (có sẵn trên `laho`) |
| Gợi ý theo ngữ cảnh + `/suggest eval` | `suggest` | `claude/feat-context-suggest-2a7253` |
| Google Drive (tìm, tải có xác nhận) | `drive` | `integration/week1-features` |
| Sao lưu/khôi phục thủ công lên Drive appData (`/backup`) | `backup` | `claude/feat-drive-backup-56aafa` |
| Metadata MusicBrainz + Cover Art Archive (`/meta`) | `metadata` | `integration/week1-features` |
| Công tắc AI online + trang giải thích dữ liệu | `privacy` | `claude/feat-gemini-privacy-268532` |
| Giọng nói offline Vosk, nút micro, lối tắt "Hỏi LaHo" | `voice` | `feat/voice-vosk` |
| Android TV (launcher, D-pad, phím voice của remote) | `tv` | `claude/feat-android-tv-c1c252` |
| Nhận diện LaHo (icon, splash, About) | resources | `integration/week1-features` |
| Tắt dịch vụ không chính thức, bỏ token Apple Music | build flags | `chore/disable-unofficial-services` |

## 2. Quyết định của chủ dự án (không tự thay đổi)

- **AI offline:** dùng bộ lệnh offline mở rộng và Vosk, không dùng LLM chạy trên máy.
- **Âm thanh:** không thêm tính năng mới (không làm DSD, không crossfade khi dùng USB), chỉ hoàn thiện và đo.
- **Nguồn nhạc:** thư viện trên máy và Google Drive, không thêm Subsonic/SMB.
- **Gemini:** demo bằng bản debug (App Check debug token). Phát hành qua GitHub Releases, repo giữ riêng tư đến buổi bảo vệ.
- **Ngôn ngữ:** chuẩn hóa tiếng Việt và tiếng Anh; các ngôn ngữ khác giữ nguyên của Rhythm.
- **Đánh giá:** có thêm một khảo sát người dùng nhỏ (ABX + mức độ hài lòng với trợ lý, 10–15 người).
- **Phạm vi:** chưa chốt. Báo cáo khóa luận chưa viết (chờ mẫu của trường).

## 3. Việc giao cho Codex (chạy song song)

Mỗi việc chạy trong một worktree riêng, tách nhánh từ `rc/1`. Chỉ commit vào nhánh của việc đó, không push; người bảo trì sẽ xem lại, build, push rồi gộp.

### CX-1 Mở rộng bộ lệnh offline (nhánh `codex/offline-commands`)

**Mục tiêu:** trợ lý hiểu nhiều câu tiếng Việt hơn mà không cần Gemini.

**Phạm vi:**
- Mở rộng `assistant/OfflineCommandParser.kt` (và `VietnameseText.kt` nếu cần) để có mẫu câu cho mọi tool hiện có:
  - playlist (`create_playlist`, `play_playlist`), hàng đợi (`queue_add`, `queue_clear`), `sleep_timer`;
  - gợi ý (`suggest_for_now`, `daily_mix`), `play_by_mood`;
  - Drive (`drive_search`), `explain_audio_path`;
  - âm lượng, tua, lặp, ngẫu nhiên nếu tool hỗ trợ.
- Hỗ trợ cách nói có dấu và không dấu, từ đệm ("giúp mình", "cho tôi", "với", "nhé"), số viết bằng chữ ("hai mươi bài", "mười lăm phút").
- Chuỗi lệnh nối bằng "rồi" hoặc "sau đó".
- Câu mơ hồ thì **không đoán**: trả về null để chuyển cho Gemini (hoặc báo không hiểu khi AI online đang tắt).

**Đánh giá:**
- Thêm `docs/thesis/data/offline_commands_eval.csv` gồm ≥ 120 câu có nhãn (câu, tool mong đợi, tham số chính).
- Thêm test đọc file CSV này và in tỉ lệ khớp; test fail nếu tỉ lệ dưới ngưỡng đã ghi trong test.
- Ghi tỉ lệ khớp trước và sau thay đổi vào báo cáo.

**Không đụng:** `GeminiAssistant.kt` (trừ khi bắt buộc, và chỉ sửa tối thiểu).

### CX-2 Lập chỉ mục mood chạy nền (nhánh `codex/mood-worker`)

**Mục tiêu:** `/index` không còn yêu cầu phải giữ màn hình mở.

**Phạm vi:**
- Chạy `MoodIndexer` (`mood/MoodIndexer.kt`, `mood/AndroidMoodIndexing.kt`) trong WorkManager, dạng foreground worker có thông báo tiến độ (kiểu `dataSync` cho Android 14+).
- `/index` xếp việc vào hàng đợi; `/stop` hủy; `/mood` hiện tiến độ của worker.
- Có thể tiếp tục sau khi tắt app, giữ cơ chế resumable đã có.
- Nếu dự án chưa có WorkManager, thêm phiên bản cố định đã ra ít nhất hai tuần.
- Xin quyền thông báo (Android 13+) đúng lúc cần.
- Tôn trọng công tắc AI online: khi tắt thì bỏ qua bước LLM.

**Test:**
- Logic thuần (ánh xạ tiến độ, quyết định hủy hoặc tiếp tục) test bằng fake.
- Nếu dùng được `work-testing` thì test thêm worker.

**Không đụng:** logic trích xuất đặc trưng âm thanh.

### CX-3 Chuẩn hóa chuỗi Việt và Anh (nhánh `codex/strings-vi-en`)

**Mục tiêu:** giao diện LaHo nhất quán và đầy đủ ở cả tiếng Việt và tiếng Anh.

**Phạm vi:**
- Rà mọi chuỗi `laho_*` trong `values/strings.xml` và `values-vi/strings.xml`:
  - chuỗi thiếu ở một trong hai file;
  - chuỗi trùng tên;
  - thuật ngữ không thống nhất (chọn một từ cho mỗi khái niệm, ví dụ "bit-perfect", "đường tín hiệu", "trợ lý", "chỉ mục tâm trạng");
  - lỗi chính tả, dấu câu, placeholder `%1$s` không khớp giữa hai bản.
- Chuyển chuỗi giao diện còn viết cứng trong Compose của `vn.laho.musicplayer` sang resource. Không làm việc này với chuỗi trả lời của trợ lý trong Kotlin; chỉ sửa chính tả các chuỗi đó.
- Thêm test (hoặc script trong `docs/handoff/`) kiểm tra:
  - hai file có cùng tập khóa `laho_*`;
  - không có khóa trùng;
  - số và kiểu placeholder khớp nhau.
- Ghi bảng thuật ngữ vào `docs/handoff/GLOSSARY.md`.

**Không đụng:** chuỗi của Rhythm (không có tiền tố `laho_`) và các ngôn ngữ khác.

### CX-4 Tài liệu thử máy và đánh giá người dùng (nhánh `codex/thesis-test-kit`; chỉ tài liệu, không cần build)

**Mục tiêu:** chủ dự án có checklist rõ ràng để thử `rc/1` và chạy khảo sát.

**Phạm vi** (đọc mã để mô tả đúng hành vi thật):
- `docs/thesis/TEST_CHECKLIST.md`: checklist thử trên Mi 11, mỗi dòng gồm một thao tác, kết quả mong đợi và ô đánh dấu. Các nhóm:
  - phát thường, LaHo DSP (tai nghe có dây và Bluetooth);
  - USB DAC ở từng tần số 44,1/48/88,2/96/176,4/192 kHz, chuyển bài, dự phòng khi DAC không hỗ trợ;
  - PEQ và nhập AutoEQ; badge đường tín hiệu; codec Bluetooth;
  - trợ lý offline/online, đa bước, xác nhận, gợi ý;
  - Drive, `/meta`, `/backup`, công tắc riêng tư (tắt rồi kiểm tra logcat không gọi Gemini);
  - Vosk (chế độ máy bay), lối tắt, Android TV (emulator).
- `docs/thesis/eval/`: quy trình nghe thử mù ABX (bit-perfect qua USB so với đường AudioFlinger; PEQ bật/tắt):
  - số lượt, cách ngẫu nhiên hóa, cách tính p-value (phân phối nhị thức);
  - phiếu khảo sát mức độ hài lòng với trợ lý (thang Likert, 10–15 câu, tiếng Việt);
  - tờ thông tin và đồng ý tham gia ngắn;
  - mẫu CSV ghi kết quả;
  - script `docs/thesis/scripts/eval_abx.py` tính tỉ lệ đúng và p-value cho từng người và cho cả nhóm.
- Cập nhật `docs/thesis/chapters/00-khung-bao-cao.md` theo các tính năng mới (chỉ khung và gạch đầu dòng; báo cáo đầy đủ chưa viết).

### Kết quả lượt Codex ngày 01/12/2026 (đã gộp vào `rc/1`, 393 test qua, build qua)

- **CX-1 xong** (`codex/offline-commands`): bộ lệnh offline hiểu đúng 144/144 câu trong bộ đánh giá, trước đó là 91/144. Ngưỡng hồi quy đặt ở 95%. Chi tiết trong `docs/thesis/OFFLINE_COMMANDS_EVAL.md`.
  - Cần chủ dự án xác nhận: tên playlist viết hoa (ví dụ "Chill") được ưu tiên hiểu là playlist; từ viết thường trùng với tâm trạng (ví dụ "quẩy") vẫn phát theo tâm trạng.
- **CX-2 xong** (`codex/mood-worker`): foreground worker `dataSync` lập chỉ mục tâm trạng.
  - Cần chủ dự án xác nhận: dùng unique work với chính sách `KEEP`, nên gõ `/index` khi đang chạy sẽ không khởi động lại.
- **CX-4 xong** (`codex/thesis-test-kit`): `TEST_CHECKLIST.md` (77 dòng), bộ ABX trong `docs/thesis/eval/`, `eval_abx.py`.
  - Cần chủ dự án xác nhận: mỗi người 20 lượt ABX cho mỗi điều kiện; phân tích USB và PEQ riêng; hiệu chỉnh Bonferroni với α = 0,025.
- **CX-3 làm dở** (`codex/strings-vi-en`): Codex hết credit giữa chừng.
  - Đã có: `GLOSSARY.md`, `LahoStringResourcesTest`, chuẩn hóa một phần chuỗi, chuyển chuỗi viết cứng ở `AssistantActivity`, `SuggestCard`, `AiPrivacyScreen`.
  - **Còn lại:** rà nốt các màn Compose khác trong `vn.laho.musicplayer` (dsp/PEQ, signal, backup, voice, tv) xem còn chuỗi giao diện viết cứng không.
- **Lưu ý khi chạy Codex trên máy này:** sandbox `workspace-write` trên Windows không ghi được vào `D:\KLTN HQMP\.git\worktrees\…` (lỗi `index.lock` Permission denied), kể cả khi đã thêm `--add-dir`. Codex chỉ sửa file; người bảo trì commit.

## 4. Việc chưa giao (cần chủ dự án hoặc thiết bị)

- Thử `rc/1` trên Mi 11 (dùng checklist của CX-4) rồi gộp vào `laho`.
- OAuth Drive trên Google Cloud, project `laho-music`: scope `drive.readonly` và `drive.appdata`, chế độ Testing.
- Chép 50–100 bài lên máy (có file 24-bit 88,2/96/192 kHz) và gán nhãn khoảng 50 bài.
- Chạy `gh auth login` (để xem CI), tạo keystore release, gửi mẫu báo cáo của trường.
- Tải emulator Android TV (khoảng 1–2 GB) để thử nhánh TV.
- Đo đạc trên máy:
  - MD5 bit-perfect;
  - USB: underrun, thời gian chuyển bài, CPU;
  - PEQ: đáp tuyến;
  - trợ lý: 30 lệnh;
  - mood, gợi ý, Vosk.

## 5. Ghi chú kỹ thuật dễ vấp

- **Gộp nhánh:** các nhánh hay xung đột ở `AssistantActivity.kt`, `ToolRegistry.kt`, `GeminiAssistant.kt`, `FORK_NOTICE.md` và hai file `strings.xml`.
  - Với mã Kotlin: gộp bằng tay, không tự động "giữ cả hai bên" (đã từng làm mất dấu `}`).
  - Với `FORK_NOTICE.md` và `strings.xml`: giữ cả hai bên rồi bỏ khóa trùng.
- **`OnlineAssistant.handle`** nhận `(text, tools, listener: AgentListener)`. Dùng `AgentListener.NONE` khi không cần tiến độ.
- **`ToolRegistry.default(...)`:** truyền tham số theo tên (`queue =`, `playlists =`, `sleepTimer =`, `history =`).
- **`GatedOnlineAssistant`** (`privacy/AiPrivacy.kt`) kiểm tra lại công tắc ở mỗi yêu cầu; dùng `current()` để biết backend có sẵn hay không.
- **Gradle:** daemon có thể chết khi nhiều build chạy cùng lúc; chạy lại một lần.
- **Worktree:** đường dẫn dài trên Windows có thể gây lỗi; nên đặt worktree ở đường dẫn ngắn (ví dụ `D:\lw\<việc>`).
