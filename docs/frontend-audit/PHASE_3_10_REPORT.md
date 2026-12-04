# Phase 3.10 · Final Frontend Cleanup

Nhánh feature/ui-food-screen, HEAD c708c92. Backend tham chiếu origin/develop c00c1c5 ở chế độ chỉ đọc. Đã đọc nhiệm vụ và xem trực tiếp ảnh tham chiếu trước khi triển khai.

| Yêu cầu | Triển khai và giới hạn |
| --- | --- |
| 1 · Tiện ích | Đổi nhãn và tiêu đề, giữ route utilities và các chức năng mua sắm/đề xuất nguyên liệu. |
| 2 · Ảnh nguyên liệu | Loại bỏ ảnh, placeholder, mapping, resource và credit nguyên liệu khỏi APK. Giữ nguyên ảnh công thức, banner, avatar và ảnh bước nấu. Thẻ Tủ lạnh dùng lưới chữ hai cột. |
| 3 · Kcal | Xóa model, phép tính, dữ liệu mẫu và cột kcal. Test sửa công thức vẫn kiểm tra metadata nguyên liệu bằng ghi chú. |
| 4 · Dị ứng | Nối Hồ sơ và bộ lọc qua cùng route. Giữ ID đã chọn, tìm kiếm, ưu tiên nhóm đã có và lưu theo phiên. Giữ mặc định dị ứng và lựa chọn tường minh. |
| 5 · Khách | Căn cứ vào khóa phiên dùng chung. Có màn Cá nhân dành cho khách và dialog đăng nhập khi thao tác cần tài khoản. Truy cập AI mẫu giữ như cũ, chưa có chính sách server. |
| 6 · Preset | Card riêng, tên đậm, nhãn mặc định/đang áp dụng và nút sửa/xóa ngắn. Khách có thể áp dụng lọc không lưu. |
| 7 · Cá nhân | Một lưới Công thức; bản nháp có khóa và nhãn riêng, chỉ chủ hồ sơ nhìn thấy. Hồ sơ quản lý giữ riêng. |
| 8 · Hoàn thành nấu | Có chia sẻ công thức hoặc lưu nháp, giữ nguồn gốc. Lưu cục bộ theo cặp tài khoản/công thức để tránh trùng, dùng snapshot cho công thức cục bộ. Bản nháp chia sẻ sửa được ảnh và cảm nhận. Biên tập toàn bộ nội dung công thức gốc của người khác không thuộc luồng này. |
| 9 · Cộng đồng | Gỡ tab, route bài, thao tác bài và UI cũ. Dữ liệu cũ trong preferences được giữ, chưa tự chuyển thành công thức. Home giữ Đề xuất và Đang theo dõi với công thức công khai. |

## Tệp và đối chiếu

- Navigation và auth: AppNavHost.kt, AppDestination.kt, HomeScreen.kt, RecipeFeedback.kt, UtilitiesScreen.kt.
- Thẻ chữ, preset và dị ứng: SmartFridgeScreen.kt, IngredientManagementScreen.kt, ShoppingListScreen.kt, RecipeCreationScreen.kt, AllergiesScreen.kt, RecipeFilterSheet.kt, SampleIngredients.kt và SamplePhotoResources.kt.
- Công thức: Recipe.kt, RecipeDraft.kt, SampleRecipes.kt, RecipeDetailScreen.kt, CookingGuideScreen.kt, PublicCookScreen.kt, CommunityStore.kt, ShareCookingScreen.kt, SharedRecipeSnapshot.kt và PersonalCookingStateTest.kt.
- Tài nguyên: xóa 93 WebP nguyên liệu từng được gắn vào drawable và các dòng credits tương ứng. Giữ các ảnh ứng viên do người dùng cung cấp.
- [Bàn giao](FRONTEND_HANDOVER.md) · [UI Quality Review](FINAL_UI_UX_REVIEW.md) · [Checkpoint](PHASE_3_10_CHECKPOINT.md).

## Kiểm thử

- Debug build sau vòng UI Review thành công và 30/30 unit test đạt, không lỗi hoặc bỏ qua. APK tại android/app/build/outputs/apk/debug/app-debug.apk.
- Emulator xác nhận nhãn Tiện ích, hai chức năng trong Tiện ích, thẻ chữ Tủ lạnh, đường đi Hồ sơ → Dị ứng, chọn và lưu dị ứng. Quay về Hồ sơ thấy số mục đã chọn.
- git diff --check đạt. Backend, Database và AI Python giữ nguyên. Giữ các tệp người dùng chưa theo dõi. Không commit, push, merge hoặc tích hợp API.

- APK cuối chạy trên emulator ở 360 dp, đổi kích thước thành 320 dp cho Trang chủ và Trang cá nhân. Đã xem trực tiếp ảnh hai kích thước sau chỉnh sửa. Đã hoàn thành ba bước nấu, lưu bản nháp, mở form từ bản nháp và đăng. Sau khi đăng, Đề xuất và hồ sơ thể hiện công thức của tài khoản chia sẻ, nhãn nháp biến mất. Đã chụp bằng chứng theo [UI Quality Review](FINAL_UI_UX_REVIEW.md).
- Chưa chạy đủ ma trận hồi quy, thay cỡ chữ hệ thống hoặc toàn bộ màn ở 393/411 dp. Chưa xác minh đầy đủ luồng hai tài khoản, ảnh mới qua Photo Picker, đổi nội dung bản nháp và bản nháp liên kết công thức cục bộ sau khi khởi động lại. Chưa tích hợp API thật.
- Emulator khách: Cá nhân không lộ hồ sơ riêng, trái tim mở yêu cầu đăng nhập và giữ trạng thái chưa lưu khi hủy. Tạo món, Tủ lạnh và Tiện ích đều mở dialog đăng nhập. Chưa chạy riêng từng thao tác khách được liệt kê trong yêu cầu 6.
- Đã lưu preset mẫu và xem tên, trạng thái đang chọn, Sửa/Xóa trên emulator. Sau khi force-stop rồi vào bằng chế độ khách, công thức mẫu đã chia sẻ vẫn hiện công khai trong Đề xuất. Chưa xác minh việc khôi phục bản nháp riêng tư qua restart.
