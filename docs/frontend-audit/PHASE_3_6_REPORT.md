# Phase 3.6 · Hồ sơ công khai

Nhánh feature/ui-food-screen, HEAD a9016f1. Triển khai Android cục bộ theo [kiểm toán đa người dùng](MULTI_USER_SOCIAL_AUDIT.md).

- PublicCookScreen dùng toolbar trắng, avatar mint tròn, tên/nickname/bio căn giữa, ba cột thống kê, nút Forest Green, divider và lưới cố định hai cột. RecipeImage hiển thị ảnh tỷ lệ 4:3 với Crop. Menu ba chấm sao chép nickname. Trang cuộn dọc và không có thanh điều hướng hay FAB.
- Ba fixture Bếp nhà An, Bếp CookMate và Góc bếp Minh có ID và bài đăng riêng. Món công khai được chọn bằng authorId và isPublic. RecipeCard và chi tiết cho mở tác giả, tìm kiếm mở qua ID, lưới mở RecipeDetailScreen theo recipeId.
- Quan hệ follow lưu trong hồ sơ cục bộ theo tài khoản đang xem. Nút và bộ đếm dùng cùng state với tab Đang theo dõi. Khách nhận hướng dẫn đăng nhập và không thể tự theo dõi. Quyền sửa/xóa vẫn được kiểm tra bằng map sở hữu trong ViewModel.
- Số món dựa trên danh sách thật của fixture. Số người theo dõi/đang theo dõi nền là dữ liệu mẫu. Ảnh, tên món, điểm và thời gian lấy từ dữ liệu CookMate đang có. Ảnh tham chiếu chỉ dùng để đối chiếu UI.

## Tệp

PublicCook.kt, PublicCookScreen.kt, SearchScreen.kt, AppNavHost.kt, RecipeComponents.kt, RecipeDetailScreen.kt, HomeScreen.kt, HomeRecipeSection.kt, Recipe.kt, SampleRecipes.kt, VietnameseRecipes.kt, PersonalCookingState.kt, PublicCookTest.kt và RecipeAndFridgeTest.kt. Báo cáo, checkpoint và tài liệu tiến độ nằm trong docs/frontend-audit.

## Phạm vi tích hợp

Backend, Database và AI Python giữ nguyên. Không nối API. ID giả lập tách từ đầu với ID người dùng thật. Việc ánh xạ API hồ sơ, feed và follow, hợp đồng danh sách phân trang theo tác giả và upload ảnh chờ được giao. Các bài mới do tài khoản hiện tại tạo vẫn thuộc phiên cục bộ. Chưa có đồng bộ nhiều thiết bị.

## Kiểm thử

- assembleDebug và testDebugUnitTest thành công. 29/29 test đạt. Test kiểm tra ba tác giả, loại công thức riêng tư, trạng thái follow/bỏ follow, không tự theo dõi và quyền sửa/xóa chủ sở hữu.
- Emulator 360 dp xác nhận mở Bếp nhà An từ tên tác giả trên Home, theo dõi tăng 128 → 129 và cập nhật Home. Bỏ theo dõi đưa về 128, món tương ứng rời Following. Lưới mở đúng chi tiết, chi tiết mở lại tác giả, UI của người xem không có thao tác sửa/xóa.
- So với ảnh tham chiếu đã xem trực tiếp, bố cục giữ các khối và lề tương ứng. Sau ảnh kiểm tra đầu, đã thu avatar 96 → 90 dp và giảm khoảng cách dọc. Ảnh máy có thanh trạng thái hệ thống, khác chiều cao viewport và dùng món/số lượng từ fixture. [Ảnh hồ sơ 360 dp](screenshots/phase-3-6/public-profile.png).
- Tìm người dùng theo nickname trên emulator mở đúng Góc bếp Minh và chỉ có Trứng chiên thịt bằm. Ở 320 dp, toolbar, ba cột và nút theo dõi hiển thị rõ, phần lưới cuộn phía dưới. [Ảnh 320 dp](screenshots/phase-3-6/public-profile-320dp.png).
- APK debug ở android/app/build/outputs/apk/debug/app-debug.apk. git diff --check đạt. Các thay đổi còn trong worktree, backend không có diff. Phase 4 chưa bắt đầu.
