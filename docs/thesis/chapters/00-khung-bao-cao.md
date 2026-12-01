# Khung chương kỹ thuật (bản nháp)

Số liệu trong ngoặc vuông `[ĐO]` là chỗ cần điền sau khi đo ở tuần 3.

## Chương A. Kiến trúc tổng thể
- Fork GPL-3.0 của Rhythm (Kotlin, Jetpack Compose, Media3 1.11). Mã mới nằm trong package
  `vn.laho.musicplayer` (audio, dsp, usb, signal, assistant, mood, suggest, drive, backup, metadata,
  privacy, voice, tv); chỉ chèn vài
  điểm móc vào mã gốc để vẫn gộp được bản sửa từ upstream. Danh sách sửa đổi: `FORK_NOTICE.md`.
- Một quyết định duy nhất cho đường âm thanh: `AudioOutputPolicy` (chuẩn / DSP float / USB bit-perfect).
- Các gateway nhỏ cô lập Media3, Room, Google Drive và Android để logic thuần có thể unit test.

## Chương B. Xử lý âm thanh số: PEQ 32-bit float
- Vấn đề: Media3 bỏ qua `AudioProcessor` khi xuất float, hoặc cắt về 16-bit nếu không.
- Giải pháp: `LahoDspAudioSink` đổi PCM sang float, áp biquad (công thức RBJ, dạng TDF-II, trạng thái
  double), xuất float; bộ phân tích tệp AutoEQ `ParametricEQ.txt`; EQ hệ thống giữ phẳng khi DSP bật.
- Kiểm chứng: 33 unit test; đáp tuyến tần số và null test `[ĐO]`.

## Chương C. USB DAC bit-perfect trên Android 12
- Vấn đề: Android trộn và resample qua AudioFlinger, nên không bit-perfect.
- Giải pháp: driver USB Audio Class 2 ở userspace (ISO URB, endpoint feedback không đồng bộ, tính
  gói theo `bInterval`), engine FLAC native, pipeline ExoPlayer cho định dạng khác.
- Lỗi đã gặp và cách sửa (đưa vào phần "Khó khăn"): âm thanh vấp do `bInterval=2`; chuyển bài
  chậm/mất tiếng do crossfade, drain URB, `TrimmingAudioProcessor`.
- Kiểm chứng: MD5 mẫu gửi xuống URB so với STREAMINFO `[ĐO]`; underrun và độ trễ chuyển bài `[ĐO]`.
- Hạn chế: chỉ thử trên Sonata BHD; crossfade tắt ở chế độ USB.

### C.x So sánh USB và Bluetooth (ghi chú đo)
- Cách đọc: "Đường tín hiệu" hiện codec (SBC/AAC/aptX/LDAC...), bitrate và cảnh báo "không bit-perfect"
  cho Bluetooth; Android 12 không cho ứng dụng thường đọc codec khi thiếu quyền đặc quyền, khi đó hiện
  "Bluetooth (codec không xác định)". Trợ lý trả lời cùng dữ liệu qua `explain_audio_path`.
- Cần ghi trên máy (cùng một bài FLAC 24-bit 96 kHz, ghi bảng mỗi dòng một cấu hình): thiết bị và
  hãng/model tai nghe; mode (thường / DSP / USB); codec và bitrate hiển thị; tần số + độ sâu bit đầu
  ra; "bit-perfect" có/không; có đọc được codec không (có/không quyền `BLUETOOTH_CONNECT`).
- Cấu hình: có dây; Bluetooth AAC; Bluetooth LDAC (chọn trong Tùy chọn nhà phát triển, thử 330/660/990
  kbps); USB DAC (Sonata BHD, driver LaHo). Mỗi cấu hình thử bài 44,1 / 96 / 192 kHz.
- Chỉ số đối chiếu: MD5 mẫu USB so với file gốc (chỉ USB đạt); độ trễ nút phát đến có tiếng; mức
  pin/giờ khi phát 30 phút; nghe thử mù ABX nếu có người tham gia. Kết luận dự kiến: chỉ USB driver
  bit-perfect, Bluetooth luôn nén và lấy mẫu lại `[ĐO]`.

## Chương D. Trợ lý AI
- `ToolRegistry`/`AssistantTool`, `OfflineCommandParser` (bỏ dấu) chạy trước, Gemini
  (Firebase AI Logic, function calling) khi cần; độ trễ offline < 100 ms, Gemini flash-lite trung
  vị ~1,5 s.
- Agent đa bước chạy tối đa 6 tool, hiển thị tiến độ, dừng khi lỗi/không có kết quả; tải Drive và
  xoá hàng đợi bắt buộc xác nhận từ người dùng. Tool playlist, queue và sleep timer dùng gateway
  tới dữ liệu/dịch vụ sẵn có của Rhythm.
- Mood index: không gian valence/arousal, đặc trưng âm thanh (STFT, nhịp, độ rõ xung), phân loại bằng
  LLM theo lô, hiệu chỉnh theo phân vị thư viện; đánh giá bằng `scripts/eval_mood.py` `[ĐO]`.
- Gợi ý theo ngữ cảnh: mood + buổi trong ngày + lịch sử nghe, trừ phạt nghe gần đây/bỏ qua; đánh giá
  offline replay bằng hit rate/recall/precision@k và các baseline `[ĐO]`.
- Drive tối thiểu (đăng nhập, tìm, tải có xác nhận); metadata MusicBrainz (gợi ý rồi người dùng duyệt);
  sao lưu thủ công PEQ/mood/metadata vào Drive appData và khôi phục theo kiểu gộp.
- An toàn: tên tệp từ Drive chỉ là dữ liệu; xác nhận trước khi tải; chế độ hàng loạt không sửa tệp.
- Công tắc riêng tư chặn Gemini ngay ở mỗi request; âm thanh, đường dẫn và URI không được gửi lên.
  Drive và MusicBrainz là luồng riêng do người dùng chủ động gọi.

## Chương E. Tương tác đa thiết bị và giọng nói
- Vosk tiếng Việt chạy offline; model tải theo yêu cầu và được kiểm kích thước/MD5. So sánh Vosk với
  recognizer hệ thống bằng exact match, WER và tỷ lệ chạy đúng lệnh `[ĐO]`.
- Nút micro hỗ trợ chạm để bật/tắt và giữ để nói; có lối tắt “Hỏi LaHo”.
- Cùng APK hỗ trợ Android TV: Leanback launcher, focus D-pad, overscan-safe layout, media/search key;
  mọi thay đổi TV được chặn bằng `TvDevice` để không đổi giao diện điện thoại.

## Chương F. Phương pháp đánh giá
- Kiểm thử máy thật theo `docs/thesis/TEST_CHECKLIST.md`: playback, DSP/PEQ, USB ở 6 sample rate,
  trợ lý, Drive/backup/privacy, Vosk và Android TV emulator; lưu bằng chứng và mã lỗi.
- ABX mù: 20 lượt/người/condition cho USB so với AudioFlinger và PEQ bật/tắt; ngẫu nhiên hóa A/B/X;
  báo k/n, Wilson 95% và p-value nhị thức, phân tích riêng từng condition (`scripts/eval_abx.py`).
- Khảo sát 10–15 người với 12 câu Likert về tính dễ dùng, đúng ý, tốc độ, an toàn, riêng tư và hài
  lòng; báo phân bố/trung vị và phản hồi mở `[ĐO]`.
- Đạo đức: tham gia tự nguyện, âm lượng an toàn, mã giả danh, không thu âm; đối chiếu biểu mẫu/quy
  định của trường trước khi thu dữ liệu.

## Chương G. Hạn chế và hướng phát triển
Crossfade ở chế độ USB; hiệu ứng cũ của Rhythm không chạy khi DSP bật; APK release không dùng được
Gemini nếu không cài qua Play (Play Integrity); Drive OAuth ở chế độ Testing; MusicBrainz chỉ miễn phí
cho mục đích phi thương mại; mới thử DAC Sonata BHD và một nhóm người dùng nhỏ; Windows là hướng tiếp theo.
