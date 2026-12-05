# Phase 3.8 · Trang chủ và bảng tin

- Home có Đang theo dõi, Đề xuất và Cộng đồng. Đang theo dõi có thẻ mint hai cột, lọc công thức và bài thành quả theo ID tác giả. Đề xuất giữ nhóm cuộn ngang và quy tắc chọn công thức, thêm avatar/tên người đăng. Cộng đồng dùng LazyColumn và khóa bài ổn định.
- Bài hiển thị người chia sẻ, trạng thái, ảnh 4:3, thông tin món, nguyên liệu, bước nấu/hẹn giờ, mở hướng dẫn, thích/bình luận/lưu. Chi tiết bài dùng lại khối này và có thao tác thêm phần thiếu vào mua sắm. Chi tiết công thức thông thường tiếp tục dùng RecipeDetailScreen.
- Cùng một CommunityStore phục vụ các màn. Quan hệ follow tiếp tục dùng SharedPreferences theo viewer. Không có phân trang trong nguồn mẫu hữu hạn.
- Tham chiếu origin/develop có API Cooksnap theo recipeId (GET/POST multipart image và DELETE), feed theo dõi từ công thức, review và favorite công thức. Chưa thấy API bảng tin bài thành quả tổng hợp và like/comment riêng của bài theo contract mong muốn. Khi được giao Phase 4, chốt DTO bài đăng, upload/hiển thị, nguồn recipe bền vững, phân trang và đồng bộ follow. Chưa triển khai API.

Tệp chính: HomeScreen.kt, RecipeComponents.kt, CommunityStore.kt, CommunityPost.kt, AppNavHost.kt và CommunityPostTest.kt. Backend, Database và AI Python giữ nguyên. Chưa commit, push, merge hoặc bắt đầu Phase 4.

## Bằng chứng kiểm thử

- Gradle offline chạy `:app:assembleDebug :app:testDebugUnitTest` thành công. Kết quả XML là 30 đạt, 0 lỗi, 0 thất bại. APK tại `android/app/build/outputs/apk/debug/app-debug.apk`.
- Emulator xác nhận màn Cá nhân và năm mục Hồ sơ, chuyển Đang theo dõi/Cộng đồng, mở Cách nấu và vào Hướng dẫn nấu từ bài Cộng đồng. Lưu và xem trực tiếp ảnh ở 360/320 dp. [Đối chiếu bố cục](DESIGN_COMPARISON_REPORT.md).
- Git vẫn ở `feature/ui-food-screen` tại `a9016f1`. Worktree gồm thay đổi Phase 3.6 có sẵn và thay đổi Android/tài liệu của hai phase. `git diff --check` đạt. Phạm vi kiểm tra Git của backend, database và python không có mục thay đổi.


- Kiểm thử emulator dùng một tài khoản đăng nhập và các tác giả mẫu. Chưa chạy trọn kịch bản đổi phiên A/B, toàn bộ ma trận hồi quy Login/Onboarding, CRUD công thức, Tủ lạnh, Nguyên liệu, mua sắm, thông báo, dị ứng và AI trên bản build này. Chưa kiểm tra riêng từng thao tác thích và bình luận. Xem giới hạn lưu công thức sau restart trong báo cáo Phase 3.7.

- Emulator xác nhận mở đúng hồ sơ Bếp nhà An từ bảng tin, theo dõi tăng số từ 128 lên 129, nội dung của An xuất hiện ở Đang theo dõi và biến mất sau khi bỏ theo dõi.

- Smoke hồi quy bổ sung xác nhận Đề xuất vẫn có Món dễ nấu, mở được CookMate AI, Tủ lạnh và Nguyên liệu/Danh sách mua sắm. Phần thao tác nghiệp vụ trong các màn đó chưa được chạy lại toàn bộ.
