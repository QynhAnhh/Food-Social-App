# CookMate · Tiến độ hiện tại

Phase 3.11 chuẩn hóa RecipeCard, thêm đánh giá có ảnh cục bộ và bỏ độ khó. Build debug, 32/32 test đạt. Emulator xác nhận chọn/đổi ảnh, xem lớn và lưu review khi khởi động lại. Đã xác nhận thẻ công thức mới không ảnh ở 360 dp. [Báo cáo](PHASE_3_11_REPORT.md) · [Dọn mã](FINAL_CODE_CLEANUP_REPORT.md).

Phase 3.10 thay thế quyết định cũ về ảnh nguyên liệu, kcal, Cộng đồng và Bài đăng. Các thao tác tài khoản yêu cầu phiên đăng nhập. Build debug và 30/30 unit test đạt. Xem [báo cáo](PHASE_3_10_REPORT.md) và [UI Quality Review](FINAL_UI_UX_REVIEW.md).

Phase 3.9 đã duyệt 196 ảnh ứng viên, tích hợp 57 ảnh mới và giữ 36 ảnh gốc. Hiện có 93/135 nguyên liệu có ảnh (68,9%), thuộc đủ 13 danh mục. [Báo cáo](INGREDIENT_IMAGES_REPORT.md) · [Checkpoint](INGREDIENT_IMAGES_CHECKPOINT.md).

Phase 3.7 + 3.8 triển khai Trang cá nhân/Hồ sơ, chia sẻ thành quả cục bộ và ba tab Home. Debug build thành công và 30/30 unit test đạt. Emulator xác nhận đăng ảnh thành quả, hồ sơ công khai và cập nhật bảng tin khi theo dõi/bỏ theo dõi. Xem [Phase 3.7](PHASE_3_7_REPORT.md), [Phase 3.8](PHASE_3_8_REPORT.md) và [đối chiếu ảnh](DESIGN_COMPARISON_REPORT.md).

## Phase 3.6 · Hồ sơ công khai

Đã triển khai hồ sơ công khai theo ảnh tham chiếu, lưới món theo tác giả ID, liên kết từ thẻ/chi tiết/tìm kiếm và theo dõi cục bộ đồng bộ với Home. Build debug và 29/29 unit test đạt. [Báo cáo](PHASE_3_6_REPORT.md) · [Checkpoint](PHASE_3_6_CHECKPOINT.md)

## Kiểm toán mạng xã hội nhiều người dùng

Android vận hành cục bộ. Backend tham chiếu có hồ sơ công khai, theo dõi và feed, còn thiếu luồng upload ảnh công thức và danh sách theo tác giả phân trang. Chưa nghiệm thu A/B trên hai thiết bị. [Báo cáo](MULTI_USER_SOCIAL_AUDIT.md)

## Phase 3.4 · Ảnh công thức

Đã liên kết ảnh cho 45/45 món mẫu, gồm 2 ảnh Wikimedia Commons và 43 minh họa mới. RecipeImage hỗ trợ URI, URL HTTPS, drawable và placeholder. Build debug thành công, 27/27 unit test đạt, emulator xác nhận ảnh đóng gói và placeholder khi offline. [Báo cáo](RECIPE_IMAGES_REPORT.md) · [Checkpoint](RECIPE_IMAGES_CHECKPOINT.md)

## Phase 3.3 · Chờ nghiệm thu

Đã triển khai CookMate AI với FAB trên Home, chat mẫu, lịch sử trên thiết bị và Photo Picker để xem trước. Build debug thành công, 25/25 unit test đạt. Emulator đã kiểm tra chat, lịch sử, ảnh, IME và các điểm vào trước đó. AI Python và Backend chưa tích hợp. [Báo cáo](PHASE_3_3_REPORT.md) · [Checkpoint](PHASE_3_3_CHECKPOINT.md)

## Phase 3.2 · Chờ nghiệm thu

Đã bổ sung dropdown đơn vị dùng chung, đổi tab thành Nguyên liệu, thêm đề xuất nguyên liệu lưu trên thiết bị và thay ba ảnh được cung cấp. Tủ lạnh giữ đơn vị chuẩn theo danh mục. Build debug thành công, 22/22 unit test đạt. [Báo cáo](PHASE_3_2_REPORT.md) · [Checkpoint](PHASE_3_2_CHECKPOINT.md)

## Phase 3.1 · Chờ nghiệm thu

Đã cập nhật hai tab Home, chi tiết và đánh giá, form công thức/nguyên liệu/bước nấu, và chỉnh sửa hồ sơ. Build debug thành công và 21/21 unit test đạt. Backend sạch, API vẫn dùng phạm vi cục bộ. [Báo cáo](PHASE_3_1_REPORT.md) · [Checkpoint](PHASE_3_1_CHECKPOINT.md)

## Giai đoạn 3 · Chờ nghiệm thu

Android có sửa/xóa công thức theo chủ sở hữu cục bộ, quản lý preset đã lưu và xóa hàng loạt mục đã mua. Build debug thành công, 19/19 unit test đạt. Chưa tích hợp API thật. Cần chốt hợp đồng nguồn nhiều công thức trong Đi chợ. [Báo cáo](PHASE_3_REPORT.md) · [Checkpoint](PHASE_3_CHECKPOINT.md)


## Cleanup trước bước 3

Frontend Cleanup đã hoàn thành trên nhánh `feature/ui-food-screen` tại HEAD `56728d2`. Đã loại bỏ báo cáo công thức, báo cáo nhận xét, xóa thông báo đã đọc, Nhật ký và kiểu sắp xếp Cũ nhất. Giữ Kcal, Độ khó và Món dễ nấu. Chưa tích hợp API thật. Final Review đã khôi phục mặc định dị ứng theo hồ sơ, thêm chọn ảnh công thức từ thiết bị và cho lưu cục bộ không nhập URL. Build thành công, 16/16 unit test đạt. Emulator kiểm tra avatar, ảnh công thức, lọc dị ứng và Kcal/Độ khó/Món dễ nấu. Lint offline thiếu dependency. [Báo cáo](FRONTEND_CLEANUP_REPORT.md) · [Checkpoint](FRONTEND_CLEANUP_CHECKPOINT.md) · [Sẵn sàng giai đoạn 3](PHASE_3_READINESS.md).

## Phản hồi nhóm trưởng trước giai đoạn 4

Đã triển khai bộ lọc và preset, tìm kiếm công thức/người dùng ở Home, tìm nguyên liệu trong Tủ lạnh, tương tác công thức mô phỏng, bỏ Nhật ký, cập nhật avatar cục bộ và tinh gọn Home. Build debug thành công và 14/14 unit test đạt. Smoke test Small_Phone 320 dp đã chạy. Sau khi mở lại phiên, đã tạo lại APK, cài kiểm tra trên emulator, chạy lại 14/14 unit test và kiểm thử bổ sung CRUD Tủ lạnh, tạo và lưu công thức, gửi báo cáo công thức và lọc kết hợp. Lint offline vẫn thiếu dependency. Nhánh `feature/ui-food-screen` giữ HEAD `56728d2`, thay đổi để trong worktree. [Tiến độ đợt chỉnh sửa](LEADER_FEEDBACK_PROGRESS.md) · [Báo cáo và kiểm thử](LEADER_FEEDBACK_REPORT.md).

## Bàn giao giai đoạn 1 và 2

**Đã hoàn thành triển khai frontend giai đoạn 1 và 2, đang chờ nhóm trưởng kiểm thử.** Theo cập nhật của người dùng, bản triển khai đã được push lên `feature/ui-food-screen` và [PR #9](https://github.com/QynhAnhh/Food-Social-App/pull/9) đã được cập nhật. Kiểm tra tại chỗ xác nhận `HEAD` và ref theo dõi `origin/feature/ui-food-screen` cùng ở `56728d2`; trạng thái PR do người dùng cung cấp. `design-reference/` là dữ liệu tham chiếu chưa theo dõi có sẵn.

| Đã bàn giao | Chi tiết |
| --- | --- |
| Giai đoạn 1 | Đăng nhập Google mô phỏng và khách, thiết lập/kiểm tra nickname, hồ sơ, avatar xem trước cục bộ, dị ứng; chuẩn hóa UI Material 3 và khôi phục Login theo thiết kế gốc. |
| Giai đoạn 2 | Chuẩn hóa nhận diện và launcher; nâng cấp danh mục, tìm/lọc công thức, tạo/xem trước/lưu, chi tiết và hẹn giờ khi nấu; CRUD tủ lạnh, số lượng/hạn và gợi ý theo tồn kho. |

**Kiểm thử gần nhất đã ghi nhận:** `assembleDebug` thành công, **11/11 unit test** đạt. Smoke test emulator chọn lọc gồm luồng tài khoản mẫu, công thức, tủ lạnh, icon adaptive, bàn phím và Back ở 320 dp. APK build tại `android/app/build/outputs/apk/debug/app-debug.apk`. Lệnh từ `android/`: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --offline`.

Sau giai đoạn 2 có 27 route, UI theo điểm vào **19/28 (67,86%)**, UI đầy đủ **5/28 (17,86%)**, tích hợp API **0/28**. Đây là kết quả bàn giao với dữ liệu mẫu. [Báo cáo giai đoạn 1](PHASE_1_REPORT.md) · [Báo cáo giai đoạn 2 và ảnh](PHASE_2_REPORT.md) · [Ma trận](FRONTEND_BACKEND_COVERAGE.md).

Lượt cập nhật này chỉ thiết lập bộ nhớ dự án và kiểm tra Git; kết quả build ở trên lấy từ báo cáo bàn giao. Việc kế tiếp nằm trong [NEXT_TASKS.md](NEXT_TASKS.md).
