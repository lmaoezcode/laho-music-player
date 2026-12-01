<!-- SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player) -->
<!-- SPDX-License-Identifier: GPL-3.0-or-later -->

# Checklist thử bản `rc/1` trên thiết bị

Thiết bị chính: Xiaomi Mi 11 Ultra, Android 12. DAC: Tempotec Sonata BHD. Ghi mã commit,
phiên bản APK, ngày thử và tên người thử trước khi bắt đầu. Dùng ít nhất một tệp cho mỗi tần số
44,1 / 48 / 88,2 / 96 / 176,4 / 192 kHz; giữ ảnh chụp màn hình hoặc log cho mọi lỗi.

Thông tin phiên thử:

- Commit/APK: ____________________
- Ngày, giờ: ____________________
- Người thử: ____________________
- Tai nghe có dây: ____________________
- Tai nghe Bluetooth/codec dự kiến: ____________________
- Ghi chú chung: ____________________

Mỗi dòng là một phép thử độc lập. Đánh dấu `[x]` khi kết quả thực tế đúng như cột mong đợi;
đánh dấu `[!]` và ghi mã lỗi nếu sai; `[—]` nếu không áp dụng.

## 1. Phát thường và LaHo DSP

| Xong | Thao tác | Kết quả mong đợi | Ghi chú/mã lỗi |
|---|---|---|---|
| [ ] | Tắt **LaHo DSP** và **USB DAC driver**, phát một bài 44,1 kHz bằng loa máy. | Phát, tạm dừng, tua và thanh tiến trình hoạt động; không vỡ tiếng hoặc thoát app. | |
| [ ] | Trong chế độ thường, chuyển bài trước/sau liên tục 10 lần. | Mỗi lần chỉ phát đúng một bài; không treo, không im tiếng kéo dài hoặc phát chồng. | |
| [ ] | Cắm tai nghe có dây, phát bài rồi rút/cắm lại. | Âm thanh đi đúng thiết bị; app không thoát; trạng thái phát tuân theo hành vi audio-focus/noisy hiện có. | |
| [ ] | Bật LaHo DSP khi đang dùng tai nghe có dây. | Âm thanh tiếp tục qua pipeline float 32-bit; trang chất lượng hiển thị đường LaHo DSP, không báo bit-perfect. | |
| [ ] | Bật/tắt LaHo DSP khi một bài đang phát. | Đường âm thanh đổi ổn định, không crash; thay đổi âm sắc chỉ xuất hiện nếu PEQ có gain khác 0 dB. | |
| [ ] | Kết nối tai nghe Bluetooth, tắt USB và bật LaHo DSP. | Nhạc phát qua Bluetooth; LaHo DSP vẫn hoạt động trước đường Bluetooth; không tuyên bố bit-perfect. | |
| [ ] | Ngắt Bluetooth trong lúc đang phát rồi phát lại bằng loa/tai nghe có dây. | Thiết bị đầu ra và thẻ đường tín hiệu được cập nhật, không giữ codec Bluetooth cũ. | |
| [ ] | Bật chế độ bit-perfect hệ thống của Rhythm rồi yêu cầu bật LaHo DSP. | Chính sách chọn đường âm thanh không chạy DSP đồng thời với chế độ bit-perfect hệ thống. | |

## 2. USB DAC bit-perfect và hi-res

Trước nhóm này, bật **USB DAC driver**, tắt DSP/PEQ và crossfade. Khi Android hỏi, cấp quyền USB
cho LaHo. Với mỗi tần số, dùng tệp có sample rate gốc tương ứng và ghi cả bit depth.

| Xong | Thao tác | Kết quả mong đợi | Ghi chú/mã lỗi |
|---|---|---|---|
| [ ] | Cắm Sonata BHD khi app chưa mở, chọn LaHo để xử lý thiết bị USB rồi mở app. | Hộp quyền USB xuất hiện nếu cần; DAC được nhận, app không crash. | |
| [ ] | Mở app khi DAC đã cắm và quyền đã cấp. | LaHo claim được DAC mà không hỏi lặp vô lý. | |
| [ ] | Phát tệp 44,1 kHz qua USB. | Có tiếng; đường tín hiệu báo 44,1 kHz, DAC/engine và **Bit-perfect**; không qua Android mixer. | |
| [ ] | Phát tệp 48 kHz qua USB. | Có tiếng; đường tín hiệu báo 48 kHz và **Bit-perfect**. | |
| [ ] | Phát tệp 88,2 kHz qua USB. | Có tiếng; đường tín hiệu báo 88,2 kHz và **Bit-perfect** nếu DAC công bố hỗ trợ. | |
| [ ] | Phát tệp 96 kHz qua USB. | Có tiếng; đường tín hiệu báo 96 kHz và **Bit-perfect** nếu DAC công bố hỗ trợ. | |
| [ ] | Phát tệp 176,4 kHz qua USB. | Có tiếng; đường tín hiệu báo 176,4 kHz và **Bit-perfect** nếu DAC công bố hỗ trợ. | |
| [ ] | Phát tệp 192 kHz qua USB. | Có tiếng; đường tín hiệu báo 192 kHz và **Bit-perfect** nếu DAC công bố hỗ trợ. | |
| [ ] | Chạy playlist lần lượt 44,1 → 48 → 88,2 → 96 → 176,4 → 192 kHz. | Mỗi bài đổi đúng sample rate; không treo, rè, tăng tốc/chậm tiếng hoặc im tiếng sau chuyển bài. | |
| [ ] | Nhấn bài trước/sau 20 lần giữa hai bài khác sample rate. | Tất cả lần chuyển hoàn tất; ghi độ trễ lớn nhất và mọi underrun vào ghi chú. | |
| [ ] | Tua gần cuối bài rồi để tự chuyển sang bài khác sample rate. | Bài sau bắt đầu đúng, không lặp đoạn cuối hoặc mất đầu bài đáng kể. | |
| [ ] | Trong lúc phát USB, mở trang chất lượng/đường tín hiệu. | Tên DAC, sample rate nguồn/ra, bit depth, engine và trạng thái bit-perfect khớp thực tế. | |
| [ ] | Trong lúc phát USB, thử bật LaHo DSP/PEQ. | USB có ưu tiên; không chạy DSP trên luồng USB và giao diện không tuyên bố cả PEQ lẫn bit-perfect cùng lúc. | |
| [ ] | Rút DAC trong lúc đang phát. | App không crash; playback dừng hoặc chuyển về pipeline Android an toàn; trạng thái USB không còn active. | |
| [ ] | Dùng DAC/tần số không được DAC công bố hỗ trợ. | LaHo fallback về pipeline Android, hiện toast lý do một lần cho bài/tần số và không gắn badge bit-perfect. | |
| [ ] | Từ chối quyền USB rồi phát nhạc. | App không crash; không tuyên bố bit-perfect; người dùng vẫn có đường phát Android hoặc thông báo rõ. | |
| [ ] | Sau một lần fallback, phát lại tệp được DAC hỗ trợ. | LaHo quay lại đường USB và badge/trạng thái bit-perfect được phục hồi. | |

## 3. PEQ, AutoEQ và đường tín hiệu

| Xong | Thao tác | Kết quả mong đợi | Ghi chú/mã lỗi |
|---|---|---|---|
| [ ] | Mở trình chỉnh PEQ, tạo preset mới từ EQ hiện tại và đặt tên chưa dùng. | Preset mới xuất hiện, được chọn và giữ nguyên sau khi đóng/mở lại màn hình. | |
| [ ] | Thêm band peaking, chỉnh tần số/gain/Q bằng slider và nhập số trực tiếp. | Đồ thị đáp tuyến cập nhật; giá trị được giới hạn hợp lệ; âm thanh đổi ngay khi DSP đang hoạt động. | |
| [ ] | Thêm low shelf/high shelf rồi bật/tắt từng band. | Số band PEQ hoạt động và đồ thị thay đổi đúng; app không crash. | |
| [ ] | Chọn **Auto preamp** với preset có boost dương. | Preamp được hạ để giảm clipping; đồ thị và âm thanh phản ánh giá trị mới. | |
| [ ] | Nhập tệp AutoEQ `ParametricEQ.txt` hợp lệ qua file picker. | Tạo preset mang tên từ tệp, nhập được các filter hỗ trợ và báo số band/cảnh báo. | |
| [ ] | Nhập tệp rỗng hoặc không có filter hợp lệ. | Hiện thông báo nhập thất bại, không phá preset đang dùng. | |
| [ ] | Nhập tệp lớn hoặc có dòng/filter không hỗ trợ lẫn dòng hợp lệ. | Không treo; phần hợp lệ được nhập trong giới hạn 256 KiB và có cảnh báo. | |
| [ ] | Đổi tên rồi xoá một preset không còn dùng. | Danh sách cập nhật và trạng thái vẫn hợp lệ sau khi khởi động lại app. | |
| [ ] | Phát với DSP bật, PEQ có ít nhất một band đang bật. | Badge hiển thị **PEQ**; thẻ đường tín hiệu báo float 32-bit và đúng số band bật. | |
| [ ] | Tắt PEQ nhưng giữ LaHo DSP bật. | Badge đổi thành **DSP**; không còn báo band PEQ đang chạy. | |
| [ ] | Phát ở chế độ thường. | Badge LaHo DSP/PEQ/USB không xuất hiện; telemetry Rhythm vẫn hiển thị bình thường. | |
| [ ] | Kết nối Bluetooth và mở thẻ **Bluetooth link**; cấp `BLUETOOTH_CONNECT` khi được hỏi. | Hiện codec/rate/bit depth/bitrate nếu Android cung cấp; luôn cảnh báo Bluetooth không bit-perfect. | |
| [ ] | Từ chối `BLUETOOTH_CONNECT` trên Android 12 rồi mở lại thẻ. | Hiện “codec không xác định”/lý do thiếu quyền, vẫn khẳng định không bit-perfect; app không crash. | |
| [ ] | Gõ “đường âm thanh hiện tại thế nào?” trong trợ lý khi đang phát qua USB/DSP/Bluetooth. | Tool `explain_audio_path` trả cùng mode, rate, bit depth/codec và cảnh báo như trang chất lượng. | |

## 4. Trợ lý offline, online, đa bước và gợi ý

| Xong | Thao tác | Kết quả mong đợi | Ghi chú/mã lỗi |
|---|---|---|---|
| [ ] | Tắt AI online, bật chế độ máy bay, gõ “bài tiếp”, “tạm dừng”, “to lên”, “âm lượng 50”. | Các lệnh offline chạy đúng và câu trả lời có nguồn offline; không cần mạng. | |
| [ ] | Khi AI online tắt, nhập một câu mơ hồ ngoài bộ lệnh. | App báo chỉ hiểu lệnh offline, không đoán hành động và không gọi Gemini. | |
| [ ] | Gõ “tạo playlist nhạc buồn 20 bài rồi phát ngẫu nhiên”. | Hiện tiến độ từng bước; playlist được tạo rồi phát; tối đa 6 bước/yêu cầu. | |
| [ ] | Gõ lệnh thêm bài vào hàng đợi rồi kiểm tra queue. | Đúng số/bài phù hợp được thêm, bài đang phát không bị thay ngoài yêu cầu. | |
| [ ] | Gõ lệnh xoá hàng đợi. | Trợ lý dừng ở câu hỏi xác nhận “có/không”; chưa xoá trước khi người dùng trả lời. | |
| [ ] | Trả lời “không” cho yêu cầu xoá hàng đợi. | Bước bị huỷ và queue giữ nguyên. | |
| [ ] | Lặp lại, trả lời “có”. | Queue chỉ bị xoá sau xác nhận. | |
| [ ] | Tạo chuỗi có một bước tìm không ra kết quả. | Chuỗi dừng ở bước lỗi/0 kết quả và báo các bước còn lại bị bỏ qua. | |
| [ ] | Bật AI online và gửi câu tự nhiên không thuộc parser offline. | Gemini xử lý/function-call qua tool registry; không tự vượt qua bước cần xác nhận. | |
| [ ] | Gõ “gợi ý nhạc cho lúc này”. | `suggest_for_now` hiển thị gợi ý phù hợp thời điểm/lịch sử mà không tự phát ngoài mô tả. | |
| [ ] | Gõ “daily mix”. | Tạo/phát danh sách mix theo hành vi hiện có; không crash khi mood index hoặc lịch sử còn ít. | |
| [ ] | Gõ `/suggest`. | Hiện tối đa 8 bài xếp hạng kèm điểm, không tự phát. | |

## 5. Drive, metadata, sao lưu và riêng tư

| Xong | Thao tác | Kết quả mong đợi | Ghi chú/mã lỗi |
|---|---|---|---|
| [ ] | Gõ `/drive` khi chưa đăng nhập rồi `/drive login`; hoàn tất OAuth `drive.readonly`. | Trạng thái đổi sang đã kết nối chỉ đọc; token không xuất hiện trong chat/log. | |
| [ ] | Gõ “tìm &lt;tên bài&gt; trên drive”. | Kết quả chỉ gồm tệp âm thanh phù hợp; tên tệp được coi là dữ liệu, không thành lệnh. | |
| [ ] | Yêu cầu tải mục số 1. | Trợ lý hỏi xác nhận và chưa tải trước câu trả lời “có”. | |
| [ ] | Xác nhận tải. | Tệp được lưu qua MediaStore vào `Music/LaHo`, được phát hiện trong thư viện; không ghi đè âm thầm. | |
| [ ] | Gõ `/meta`, theo dõi vài bài rồi `/stop`; chạy lại `/meta`. | Tra MusicBrainz dừng an toàn và tiếp tục; gợi ý chỉ lưu trong LaHo, không sửa file nhạc. | |
| [ ] | Gõ `/meta reset`. | Các gợi ý metadata đã lưu bị xoá; file nhạc không đổi. | |
| [ ] | Gõ `/backup` rồi `/backup login`; đọc và chấp thuận scope `drive.appdata`. | App giải thích thư mục ẩn riêng; quyền backup tách khỏi quyền Drive chỉ đọc. | |
| [ ] | Gõ `/backup now`. | Tạo backup gồm preset PEQ, mood index, gợi ý metadata; không gồm token, đường dẫn/URI hoặc âm thanh; giữ tối đa 3 bản. | |
| [ ] | Gõ `/backup restore` nhưng chưa thêm “có”. | Chỉ hiện preview và yêu cầu xác nhận; dữ liệu máy chưa đổi. | |
| [ ] | Gõ `/backup restore có`. | Dữ liệu được gộp, không xoá dữ liệu cục bộ; báo số mục thêm/giữ/không khớp. | |
| [ ] | Mở trang riêng tư, tắt **Cho phép AI online (Gemini)** rồi gửi lệnh offline. | Lệnh offline vẫn chạy; thay đổi có hiệu lực ngay và phiên backend online bị bỏ. | |
| [ ] | Khi công tắc AI online tắt, gõ `/index`. | Bước phân loại LLM bị bỏ qua; phần xử lý cục bộ vẫn tuân theo hành vi hiện có. | |
| [ ] | Xoá logcat, giữ công tắc tắt, gửi một câu chỉ Gemini mới hiểu; lọc log theo Firebase/Gemini/GenerativeModel. | Không có request Gemini; app trả thông báo AI online đang tắt. Lưu lệnh lọc và log làm bằng chứng. | |
| [ ] | Khi công tắc tắt, chủ động chạy `/drive` và `/meta`. | Hai dịch vụ riêng vẫn chạy khi người dùng yêu cầu; tài liệu riêng tư mô tả đúng sự tách biệt này. | |

Gợi ý thu log riêng tư (điều chỉnh PID/package theo bản cài):

```text
adb logcat -c
adb shell pidof vn.laho.musicplayer.debug
adb logcat --pid=<PID> -v time
```

## 6. Vosk offline, lối tắt và Android TV

| Xong | Thao tác | Kết quả mong đợi | Ghi chú/mã lỗi |
|---|---|---|---|
| [ ] | Tải model Vosk từ màn hình voice trên mạng ổn định. | App báo kích thước trước khi tải, kiểm MD5/kích thước và chỉ đánh dấu sẵn sàng khi model hợp lệ. | |
| [ ] | Bật chế độ máy bay, nhấn micro trong trợ lý và nói một lệnh Việt. | Vosk nhận dạng hoàn toàn offline, hiện partial text rồi điền/gửi câu; không mở recognizer mạng. | |
| [ ] | Chạm micro một lần, nói, rồi chạm lần hai. | Chạm ngắn hoạt động như bật/tắt nghe. | |
| [ ] | Nhấn giữ micro trên 450 ms, nói rồi thả. | Bắt đầu khi nhấn và dừng khi thả. | |
| [ ] | Từ chối quyền micro ở lần đầu dùng. | App không crash, giải thích/cho phép dùng bàn phím. | |
| [ ] | Nhấn micro ở header màn hình chính và nút micro trên player. | Cả hai mở AssistantActivity và bắt đầu voice. | |
| [ ] | Nhấn giữ icon LaHo, chọn lối tắt **Hỏi LaHo**. | Trợ lý mở với voice input sẵn sàng. | |
| [ ] | Trên Android TV emulator, mở LaHo từ Leanback launcher. | Banner/icon xuất hiện; app vào màn hình chính mà không cần cảm ứng. | |
| [ ] | Dùng D-pad đi qua màn hình chính, thư viện, player và trợ lý. | Focus luôn nhìn thấy; không kẹt vào thành phần vô hình; nội dung nằm trong vùng overscan an toàn. | |
| [ ] | Trên player TV, bấm play/pause/next/previous của remote. | LaHo thực hiện đúng một hành động tương ứng; key repeat không lặp hành động. | |
| [ ] | Bấm Search/Voice Assist nếu emulator chuyển key cho app. | Mở trợ lý với voice input; nếu hệ thống giữ phím, ghi rõ “không chuyển key” thay vì tính là lỗi app. | |
| [ ] | Chuyển app ra nền rồi dùng media controls của hệ thống TV. | MediaSession vẫn điều khiển được playback theo hành vi Rhythm. | |

## Tổng kết lỗi

| Mức độ | Số lượng | Mã lỗi |
|---|---:|---|
| Chặn phát hành | | |
| Nghiêm trọng | | |
| Trung bình | | |
| Nhẹ | | |

