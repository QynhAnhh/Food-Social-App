# Checkpoint · Frontend cleanup trước bước 3

- Nhánh `feature/ui-food-screen`, HEAD `56728d2`. Hợp đồng tham chiếu `origin/develop@c00c1c5` theo [ma trận](re-audit/03_FRONTEND_BACKEND_MAPPING.md).
- Khôi phục từ diff và `android/build/cleanup-build.log`: lượt trước đã xóa report công thức, report nhận xét và xóa đã đọc. Build và 14 test đạt. Terminal có `CLEANUP UI SMOKE OK`. Kcal, độ khó, Món dễ nấu còn trong mã sản phẩm.
- Lượt này đã áp dụng thay đổi cho 12 dòng E theo ma trận và điều chỉnh unit test, vẫn dùng fixture/state nội bộ. Hai dòng lệnh terminal lạc vào đầu build script đã được sửa.
- Hoàn thành. Build debug và 15/15 unit test đạt. Emulator xác nhận smoke cleanup, review, ba kiểu sắp xếp, Tủ lạnh và tạo/xem trước/lưu công thức. Lint offline thiếu lint-gradle:32.4.1.
- [Báo cáo](FRONTEND_CLEANUP_REPORT.md) đã ghi đủ 12 dòng và cách kiểm chứng. Đã cập nhật CURRENT_PROGRESS, NEXT_TASKS, PROJECT_CONTEXT. Backend và HEAD giữ nguyên, index rỗng.
- Bước tiếp theo là nghiệm thu APK hiện tại. Giữ bước 3 ngoài phạm vi cho tới khi có yêu cầu riêng.

## Final Cleanup Review

- F17 đã phục hồi mặc định theo hồ sơ, giữ trường nullable và ưu tiên lựa chọn tường minh. UI hướng dẫn thiết lập khi danh sách rỗng. Boolean gửi API sau này phải là giá trị hiệu lực. Đã bổ sung unit test, chờ chạy toàn bộ build/test.
- Ảnh công thức đã có Photo Picker, xem trước cục bộ và lưu món khi không nhập URL. Avatar dùng lại bộ kiểm tra/đọc ảnh chung và giữ thư mục ảnh lâu dài. URI cục bộ nằm ở trường riêng. Chờ xác minh APK mới.
- Tài liệu tiến độ đã đồng bộ các tính năng gỡ/giữ và phạm vi cục bộ. Giữ các mốc kiểm thử cũ trong báo cáo.
- Đã tạo PHASE_3_READINESS.md từ kế hoạch và kiểm tra riêng 9 mục được giao, chưa làm phần còn thiếu của giai đoạn 3.
- Build Final Review thành công, 16/16 unit test đạt. Lint offline vẫn thiếu lint-gradle:32.4.1.
- Emulator đã xác nhận chọn ảnh avatar, xem trước và lưu. Đã xác nhận tạo/xem trước/lưu công thức có ảnh không URL, mặc định và tùy chọn tắt dị ứng, cùng Kcal, Độ khó và Món dễ nấu trên cùng APK.
- Hoàn tất Final Review. Backend và HEAD giữ nguyên, index rỗng. Chờ nghiệm thu APK và xác nhận phạm vi giai đoạn 3.
