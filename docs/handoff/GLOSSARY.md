<!-- SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player) -->
<!-- SPDX-License-Identifier: GPL-3.0-or-later -->

# Bảng thuật ngữ giao diện LaHo

Bảng này áp dụng cho các chuỗi `laho_*` bằng tiếng Anh và tiếng Việt. Tên API, tên sản phẩm,
lệnh slash và chữ viết tắt kỹ thuật được giữ nguyên.

| Khái niệm | English | Tiếng Việt | Ghi chú |
|---|---|---|---|
| assistant | assistant | trợ lý | Không dùng “trợ giúp” cho tác nhân AI. |
| bit-perfect | bit-perfect | bit-perfect | Giữ nguyên thuật ngữ kỹ thuật, viết thường trong câu. |
| signal path | signal path | đường tín hiệu | Dùng cho toàn bộ tuyến từ bộ giải mã đến thiết bị đầu ra. |
| processing pipeline | processing pipeline | đường xử lý | Chỉ chuỗi xử lý phần mềm; không thay cho “đường tín hiệu”. |
| mood index | mood index | chỉ mục tâm trạng | “Mood” trong tên lệnh hoặc mã nguồn vẫn giữ nguyên. |
| metadata | metadata | siêu dữ liệu | Tên dịch vụ MusicBrainz giữ nguyên. |
| preset | preset | cấu hình sẵn / cấu hình PEQ | Trong màn PEQ ưu tiên “cấu hình PEQ”. |
| driver | driver | trình điều khiển | Ví dụ: trình điều khiển USB LaHo. |
| sample rate | sample rate | tần số lấy mẫu | Không dùng “tần số luồng”. |
| resampling | resampling | lấy mẫu lại | Không dùng “resample” trong câu tiếng Việt. |
| 32-bit float | 32-bit float | số thực 32-bit | Dùng đúng thứ tự này trong thông tin DSP. |
| clipping | clipping | xén tín hiệu | Có thể giữ “clip” trong mã nguồn, không dùng trên giao diện. |
| codec | codec | bộ mã hóa | Tên codec như LDAC, aptX giữ nguyên. |
| bitrate | bitrate | tốc độ bit | Đơn vị `kbps` giữ nguyên. |
| file | file | tệp | Dùng “tệp”, không dùng “file” trong câu tiếng Việt. |
| model | model | mô hình | Ví dụ: mô hình nhận dạng giọng nói Vosk. |
| online / offline | online / offline | online / offline | Giữ cách gọi quen thuộc của công tắc AI và trợ lý. |
| daily mix | daily mix | danh sách phát hằng ngày | Tên tool `daily_mix` không dịch. |

## Quy ước trình bày

- Tiếng Anh dùng chính tả Mỹ (`analyzed`, `recognized`, `recognizer`).
- Tiếng Việt dùng `Hủy`, `Xóa`; câu mô tả kết thúc bằng dấu chấm, nhãn ngắn không thêm dấu chấm.
- Placeholder có chỉ số và kiểu rõ ràng, ví dụ `%1$s`, `%2$d`; hai locale phải khớp hoàn toàn.
- Không dịch tên LaHo, Rhythm, Gemini, MusicBrainz, Cover Art Archive, AutoEQ, Vosk và các lệnh slash.
