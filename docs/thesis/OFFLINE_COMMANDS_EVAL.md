# Đánh giá bộ lệnh offline CX-1

Ngày đánh giá: 01/12/2026.

## Thiết lập

- Tập dữ liệu: `docs/thesis/data/offline_commands_eval.csv`.
- Quy mô: 144 câu tiếng Việt/Anh ngắn có nhãn tool và tham số chính.
- Nội dung: điều khiển phát và âm lượng, tìm/phát nhạc, playlist, hàng đợi,
  hẹn giờ ngủ, gợi ý, daily mix, mood, Drive, đường tín hiệu, chuỗi lệnh và
  câu mơ hồ phải trả về `null`.
- Phép đo: `OfflineCommandsEvalTest` gọi `parsePlan`, so khớp toàn bộ chuỗi
  tool và các tham số chính đã ghi trong CSV.
- Ngưỡng hồi quy: 95%.

## Kết quả

| Phiên bản | Khớp | Tỷ lệ |
|---|---:|---:|
| Trước CX-1 (`rc/1`, commit `1d96a02e`) | 91/144 | 63,2% |
| Sau CX-1 | 144/144 | 100,0% |

Mức tăng tuyệt đối là 36,8 điểm phần trăm. Kết quả này chỉ đo parser theo bộ
câu gán nhãn; chưa phải kết quả nhận dạng giọng nói trên thiết bị thật.
