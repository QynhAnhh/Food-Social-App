# CookMate · Tiến độ giai đoạn 2

Nhánh `feature/ui-food-screen`. Android dùng dữ liệu cục bộ. Nguồn hợp đồng Backend là ref chỉ đọc `origin/develop`.

- Đã đối chiếu tám tài liệu, worktree, hợp đồng công thức/tủ lạnh và ảnh Login gốc.
- Phạm vi giai đoạn 2 gồm nhận diện, danh mục, lọc/tìm công thức, chi tiết, hướng dẫn nấu, tạo công thức, từ điển và CRUD tủ lạnh, gợi ý.
- Tìm kiếm ba nhóm, preset, sửa/xóa công thức cá nhân thuộc giai đoạn 3. Review và tương tác xã hội thuộc giai đoạn 4.
- Nhận diện đã nối vào Splash, Onboarding, Login, Thiết lập hồ sơ, Trang chủ, khung launch Android và icon launcher. Dùng `login_pot.png` gốc; thời lượng Splash vẫn 900 ms. Foreground adaptive dùng inset theo tỷ lệ để giữ vùng an toàn cả khi hệ thống hiển thị icon nhỏ.
- Tủ lạnh có ID danh mục mẫu, số lượng, đơn vị, hạn tùy chọn, kiểm tra form và ghi/đọc state cũ. Gợi ý giữ chế độ chọn trước đây, có thể dùng cả tủ và loại tên dị ứng. Hiện rõ thiếu lượng hoặc đơn vị chưa đối chiếu được.
- Tạo/xem trước/chi tiết đã có mô tả, tag chế độ ăn, ghi chú nguyên liệu, kiểm tra trùng và lượng dương, ảnh mẫu và hẹn giờ từng bước. Giữ luồng nháp và lưu cục bộ; ảnh vẫn lấy từ tài nguyên kèm APK.
- Khám phá dùng cả mẫu và món vừa lưu. Tìm công thức có debounce, trạng thái tải và rỗng; bộ lọc thêm giới hạn thời gian, điểm, thẻ ăn, loại dị ứng và sắp xếp. Giữ bộ lọc độ khó cục bộ.
- Danh mục có ba nhóm mẫu chuẩn theo ID/slug và giữ các loại món Việt. Build offline đã thành công, 11/11 unit test đạt. Đang xác minh APK trên emulator.
- Emulator đã kiểm tra nhận diện Splash hệ thống/Onboarding/Login, nickname trùng và khách, nhóm Bữa chính, tìm kiếm rỗng, điểm lọc ngoài 0–5, thêm Cà chua, gợi ý từ cả tủ, hạn sai và lưu hạn nhuận hợp lệ, xác nhận xóa.
- Đã thử tạo/xem trước/lưu công thức, điều hướng nấu đến hoàn thành, bắt đầu/tạm dừng/đặt lại hẹn giờ và Back. Adaptive icon đã được xác nhận sau khi nới lề khỏi mặt nạ tròn. Đã build lại và cài APK cuối.
- APK cuối đã qua smoke bàn phím và Back ở 320 dp. Đã khôi phục kích thước emulator và mở lại Login. Giai đoạn 2 chờ người dùng nghiệm thu.

## Tiếp tục nếu phiên gián đoạn

1. Giữ nhánh `feature/ui-food-screen` và thay đổi hiện có. Xem [báo cáo](PHASE_2_REPORT.md) và `git status --short -b`.
2. Từ `android`, chạy `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --offline`. APK tại `android/app/build/outputs/apk/debug/app-debug.apk`.
3. Dùng ảnh `screenshots/phase2-*.png` và mục kiểm thử trong báo cáo để biết lượt nào đã xác nhận. Sau nghiệm thu, giữ phạm vi ở giai đoạn 2 cho tới khi có phê duyệt mới.
