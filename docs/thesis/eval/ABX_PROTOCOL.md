<!-- SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player) -->
<!-- SPDX-License-Identifier: GPL-3.0-or-later -->

# Quy trình nghe thử mù ABX

## Mục tiêu và giả thuyết

Thực hiện hai thí nghiệm riêng, không gộp diễn giải:

1. **USB:** A/B là cùng một đoạn nhạc qua LaHo USB bit-perfect và qua AudioFlinger. Giả thuyết
   không H0: người nghe đoán X đúng với xác suất 0,5.
2. **PEQ:** A/B là cùng một đoạn nhạc qua LaHo DSP với PEQ bật và PEQ tắt. H0 cũng là xác suất
   đúng 0,5. Thí nghiệm này đo khả năng nghe thấy cấu hình PEQ đã chọn, không chứng minh chất lượng
   tốt hơn và không chứng minh bit-perfect.

ABX chỉ cho biết hai đường có thể phân biệt trong cấu hình thử hay không. Không phân biệt được
không có nghĩa hai tín hiệu giống hệt; cần null test/MD5 riêng cho khẳng định kỹ thuật.

## Thiết bị và chuẩn bị

- Mi 11 Ultra, Sonata BHD, cùng tai nghe, cùng vị trí và cùng mức âm lượng cho toàn bộ phiên.
- Chọn 2–3 đoạn nhạc 15–30 giây, không có khoảng lặng, dùng tệp lossless hợp pháp. Ghi `sample_id`,
  sample rate, bit depth, model DAC/tai nghe và commit APK vào biên bản.
- Tắt crossfade, loudness normalization, EQ hệ thống và mọi hiệu ứng ngoài điều kiện đang thử.
- USB: xác nhận badge/đường tín hiệu đúng trước phiên. AudioFlinger phải dùng pipeline STANDARD,
  không dùng LaHo DSP. Cân mức trong phạm vi 0,1 dB nếu hai đường có chênh gain.
- PEQ: dùng một preset cố định, lưu toàn bộ band và preamp; cả A/B đều qua LaHo DSP, chỉ thay trạng
  thái PEQ. Cân mức theo loudness để tránh người nghe chỉ nhận ra vì to hơn.
- Người vận hành giải thích thao tác bằng một lượt luyện tập không đưa vào dữ liệu.

## Làm mù và ngẫu nhiên hóa

- Dùng ABX double-blind nếu có thể: phần mềm/người thứ ba đặt route; người nghe và người trực tiếp
  ghi câu trả lời không thấy route. Che màn hình/badge và không để tiếng relay/thao tác lộ đáp án.
- Với mỗi **block**, ngẫu nhiên ánh xạ A/B (ví dụ A=USB, B=AudioFlinger hoặc ngược lại). Giữ ánh
  xạ kín đến khi khóa dữ liệu block.
- Với mỗi lượt, chọn X=A hoặc X=B độc lập với xác suất 1/2 bằng bộ sinh số giả ngẫu nhiên. Lưu
  `random_seed` và `x_is` trong bản dữ liệu kín; không dùng chuỗi xen kẽ có thể đoán.
- Xáo trộn thứ tự condition và đoạn nhạc giữa người tham gia theo lịch cân bằng. Không đổi mức âm
  lượng sau khi bắt đầu block.
- Cho phép nghe A, B và X lại tùy ý trong một lượt, nhưng không cho xem đáp án. Khóa câu trả lời
  trước khi sang lượt tiếp theo.

## Số lượt

- Mỗi người: **20 lượt cho USB** và **20 lượt cho PEQ**, chia mỗi condition thành 2 block × 10.
- Nghỉ ít nhất 2 phút giữa block và dừng nếu mệt/khó chịu. Một phiên nên dưới 60 phút.
- Ở n=20, cần ít nhất 15 câu đúng để p một phía < 0,05 (xác suất đoán ngẫu nhiên).
- Tuyển 10–15 người theo tài liệu đồng ý tham gia. Không thay đổi số lượt sau khi xem kết quả.

## Ghi dữ liệu

Dùng `abx_results_template.csv`; một dòng là một lượt. `participant_id` là mã giả danh, không ghi
tên. `condition` chỉ nhận `usb` hoặc `peq`; `x_is` và `response` chỉ nhận `A`/`B`; `correct` là
`1` hoặc `0`. Nếu bỏ dở lượt, để trống `correct` và ghi lý do; lượt đó không vào phân tích nhưng
phải được báo số lượng. Không sửa câu trả lời sau khi mở khóa đáp án.

## Phân tích định trước

Chạy:

```text
python docs/thesis/scripts/eval_abx.py docs/thesis/eval/abx_results.csv
```

Với k câu đúng trên n lượt, p-value một phía là xác suất theo H0 có ít nhất k câu đúng:

```text
p = sum(C(n, i) * 0.5^n, i=k..n)
```

Script báo cho từng người × condition, gộp lượt theo condition và toàn bộ nhóm. Ngoài p-value
nhị thức trên các lượt gộp, script báo Fisher kết hợp p-value của từng người để giảm việc một người
có nhiều lượt chi phối kết luận. Ngưỡng mô tả là α=0,05; vì có hai condition, báo cả kết quả thô
và kết quả thận trọng Bonferroni α=0,025. Luôn báo k/n và khoảng tin cậy Wilson 95%, không chỉ báo
“có/không ý nghĩa”. Không loại người hoặc lượt dựa trên kết quả.

## Báo cáo sự cố và giới hạn

Ghi mọi underrun, thay đổi âm lượng, mất kết nối, người tham gia nhìn thấy route hoặc lỗi chuyển
đường. Đánh dấu và loại **trước khi mở đáp án** nếu lượt mất tính mù; nêu số lượt loại. Mẫu nhỏ,
thiết bị đơn lẻ và khác biệt thính lực làm giới hạn khả năng khái quát. Không thu âm người tham gia.

