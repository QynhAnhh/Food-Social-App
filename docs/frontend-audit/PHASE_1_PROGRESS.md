# CookMate · Bàn giao tiến độ giai đoạn 1

**Trạng thái: bản giai đoạn 1 ngày 02/12/2026 chờ người dùng nghiệm thu.** Worktree `D:\Food-Social-App`, nhánh `feature/ui-food-screen`, baseline Android `7ba461e`; tham chiếu Backend chỉ đọc `origin/develop@c00c1c5`. Các thay đổi vẫn ở worktree, chưa commit hoặc push.

## Đã hoàn thành

- Khôi phục nhận diện Login từ `7ba461e`: nền kem trùng nền ảnh nồi, tiêu đề serif, COOKMATE đỏ đậm, nút Google xanh Forest Green dạng pill và bố cục gốc. Giữ logic đăng nhập mô phỏng, khách và nickname. Thay đổi trong `features/auth/LoginScreen.kt` và `ui/theme/Color.kt`.
- Kiểm tra sau khôi phục Login: build thành công, 7/7 unit test đạt. Emulator xác nhận hủy, tài khoản mới và nickname trùng, tài khoản đã có hồ sơ và dùng thử. Đã mở lại màn Login trên `emulator-5556` để chờ nghiệm thu. [Ảnh đối chiếu](screenshots/login-restored.png).

- Đọc kiểm toán, đối chiếu Android và hợp đồng Backend. Router thực tế dùng `POST /api/v1/auth/google`; tài liệu cũ ghi `/auth/google-login`.
- Áp dụng Material 3 Forest Green toàn ứng dụng qua theme và các component dùng chung. Chuẩn hóa nút, ô nhập, header, thẻ công thức, placeholder, trạng thái rỗng và icon điều hướng. Giữ hình ảnh và dữ liệu mẫu.
- **Yêu cầu mới nhất đã áp dụng:** đổi tên **Tiện ích** thành **Đi chợ**, dùng `Icons.Rounded.ShoppingCart` thay icon lưới 2×2. Giữ route `utilities`, năm vị trí điều hướng và hai điểm vào Danh sách mua sắm, Nhật ký món ăn. **Tạo món** dùng nút tròn 48 dp, dấu cộng trắng 24 dp.
- Google mô phỏng có nhánh tài khoản mới, tài khoản đã có hồ sơ và hủy; khách vẫn dùng thử được. Form thiết lập nickname báo đang kiểm tra, khả dụng hoặc trùng từ dữ liệu mẫu. Setup giới hạn 3–30 ký tự; kiểm tra khả dụng và đổi nickname giới hạn 3–20.
- Xem và chỉnh sửa họ tên, nickname, tiểu sử, avatar mẫu hoặc xem trước ảnh thiết bị. Route mới `settings/allergies` cho tìm và chọn nhiều nguyên liệu dị ứng bằng ID mẫu. Tổng số route là 27.
- Thêm **Bỏ chọn tất cả** cho dị ứng, kiểm chứng lưu mảng rỗng và đồng bộ số mục trên Hồ sơ mẫu. Các nút Material 3 còn dùng bo mặc định đã chuyển về shape 12 dp.
- Lỗi chọn ảnh quá cỡ được đưa vào vùng nhìn thấy và thông báo qua live region. Đã xác nhận trên emulator rằng ảnh PNG hợp lệ xem trước được, nội dung form vẫn có sau khi xoay và lưu được.
- UI theo điểm vào đạt 18/28 (64,29%), trước đó 17/28 (60,71%). UI đầy đủ đạt 4/28 (14,29%), trước đó 2/28 (7,14%). Tích hợp API 0/28. Cách tính ở [ma trận bao phủ](FRONTEND_BACKEND_COVERAGE.md).

## Đang dở và chưa thực hiện

- **Chờ người dùng nghiệm thu:** đã xác nhận chọn/hủy ảnh, tệp vượt 5 MB, giữ ảnh và tiểu sử qua xoay màn hình rồi lưu, xóa hết lựa chọn dị ứng, xác nhận bỏ nháp với Back, tạo–xem trước–lưu công thức và thêm/đánh dấu/xóa mục mua sắm. Còn kiểm tra sâu các tổ hợp dữ liệu và bố cục khi IME đang mở ở những kích thước thiết bị khác. Chưa có lỗi ứng dụng đang mở được xác nhận.
- **Chưa thực hiện theo phạm vi:** API và Firebase thật, làm mới phiên, nickname kiểm tra trên server, multipart avatar, số liệu hồ sơ từ server, đồng bộ dữ liệu giữa thiết bị và toàn bộ nghiệp vụ giai đoạn 2. Chờ nhóm xác nhận hợp đồng trước khi tích hợp. Backend và database chưa thay đổi.

## Build và lỗi gần nhất

- Chạy từ `android`: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --offline`. Bản cuối **BUILD SUCCESSFUL**, 7 test đạt, gồm 3 test hợp đồng hồ sơ và 4 test hồi quy dữ liệu cục bộ. APK tại `android/app/build/outputs/apk/debug/app-debug.apk`.
- Các lượt smoke của giai đoạn 1 đã mở đủ 27 route. Bản cuối đã cài trên emulator kiểm thử và được đưa về màn đăng nhập. Báo cáo ghi các thao tác đã chạy chi tiết và các giới hạn còn lại.
- `git diff --check` đạt. Quét Kotlin ngoài theme cho 0 kết quả `Color(0x…)` và 0 icon thuộc bốn nhóm bị cấm.
- Đã sửa lệch nhãn **Tạo món** và cắt nhãn **Trang chủ** ở màn hẹp. Đã xem ảnh bản cuối ở 320 dp với chữ 130% và 480 dp chữ chuẩn. Một lượt lấy cây UI qua ADB sau khi đổi kích thước bị thoát mã 137; đã chụp trực tiếp thành công và phục hồi cấu hình emulator. Cảnh báo cấu hình Git `safe.directory` xuất hiện khi kiểm tra trạng thái, các lệnh Git vẫn chạy.

## Danh sách tệp

Các đường dẫn Kotlin dưới đây tính từ `android/app/src/main/java/com/foodsocial/app/`.

| Trạng thái | Tệp |
| --- | --- |
| Sửa cấu hình | `android/app/build.gradle.kts` |
| Sửa khởi tạo và điều hướng | `MainActivity.kt`, `navigation/AppDestination.kt`, `navigation/AppNavHost.kt` |
| Sửa component chung | `core/designsystem/CookMateBottomBar.kt`, `core/designsystem/CookMateComponents.kt`, `core/designsystem/RecipeComponents.kt` |
| Thay theme | Xóa `core/designsystem/CookMateTheme.kt`; thêm `ui/theme/Color.kt`, `ui/theme/Shape.kt`, `ui/theme/Theme.kt` |
| Sửa auth | `features/auth/LoginScreen.kt`, `features/auth/OnboardingScreen.kt`, `features/auth/SplashScreen.kt` |
| Sửa hồ sơ | `features/profile/EditProfileScreen.kt`, `features/profile/ProfileComponents.kt`, `features/profile/ProfileScreen.kt`, `features/profile/ProfileSetupScreen.kt` |
| Thêm cho hồ sơ | `features/profile/AllergiesScreen.kt`, `features/profile/AvatarPhoto.kt`, `features/profile/ProfileContract.kt` |
| Sửa công thức và tìm kiếm | `features/recipe_creation/RecipeCreationScreen.kt`, `features/recipe_detail/CookingGuideScreen.kt`, `features/recipe_detail/RecipeDetailScreen.kt`, `features/search_filter/SearchScreen.kt` |
| Sửa Đi chợ và tủ lạnh | `features/food_diary/FoodDiaryScreen.kt`, `features/shopping_list/ShoppingItemEditorSheet.kt`, `features/smart_fridge/IngredientEditorSheet.kt`, `features/smart_fridge/SmartFridgeScreen.kt`, `features/utilities/UtilitiesScreen.kt` |
| Thêm test | `android/app/src/test/java/com/foodsocial/app/features/profile/ProfileContractTest.kt` |
| Bổ sung lượt 02/12 | `features/feed/HomeScreen.kt`, `features/settings/SettingsScreen.kt`, `features/smart_fridge/{SmartFridgeScreen,IngredientManagementScreen}.kt`, `features/profile/{AllergiesScreen,EditProfileScreen,ProfileScreen,MyRecipesScreen}.kt`, `features/recipe_creation/RecipeCreationScreen.kt`, `features/recipe_detail/{RecipeDetailScreen,CookingGuideScreen}.kt`; thêm `android/app/src/test/java/com/foodsocial/app/features/utilities/PersonalCookingStateTest.kt` |
| Tài liệu giai đoạn 1 | `docs/frontend-audit/{DESIGN_SYSTEM,UI_DESIGN_AUDIT,PHASE_1_REPORT,FRONTEND_BACKEND_COVERAGE,PHASE_1_PROGRESS}.md`; ảnh trước/sau ở `docs/frontend-audit/screenshots/` |

Các báo cáo kiểm toán trước giai đoạn 1 và thư mục ảnh `design-reference/` vẫn nằm trong worktree. Giữ lại khi kiểm tra tệp chưa theo dõi.

## Quy tắc Material 3 đã thống nhất

- Dùng `MaterialTheme.colorScheme`, palette cố định, không dynamic color. `primary #146C43`, `onPrimary #FFFFFF`, `primaryContainer #D1F2E1`, `onPrimaryContainer #0A3822`, `surface #FFFFFF`, `onSurface #1F2937`, `onSurfaceVariant #4B5563`. Màu ngữ nghĩa cho lỗi và cảnh báo khai báo tập trung; giữ logo Google.
- Không đặt hex `Color(0x…)` trong UI ngoài theme. Dùng `Icons.Rounded` hoặc `Icons.AutoMirrored.Rounded`; tránh `Default`, `Sharp`, `Outlined`, `Filled`. Icon chức năng chuẩn 24 dp, vùng bấm tối thiểu 48 dp và mô tả truy cập cho nút icon.
- Card/dialog 16 dp, input và nút chính 12 dp, CTA giữa hình tròn, chỉ báo mục chọn dạng pill. Ưu tiên spacing 4/8/12/16/24/32 dp và typography từ theme.
- Dùng Material 3 `NavigationBar` và `NavigationBarItem`, năm mục chia đều, nền trắng, giữ system insets. Pill dùng `primaryContainer`, nhãn/icon chọn dùng `primary`, mục chưa chọn dùng `onSurfaceVariant`. Nhãn `labelSmall`, một dòng, chọn dùng SemiBold và co theo chiều rộng khi cần.

## Tiếp tục ở phiên sau

1. Mở file này và [báo cáo giai đoạn 1](PHASE_1_REPORT.md). Kiểm tra `git status --short -b` để nhận diện thay đổi mới. Dùng lại worktree và APK hiện có; nếu mã đã đổi thì chạy lại lệnh build/test ghi trên.
2. Người dùng chạy APK trên Android Emulator để nghiệm thu các luồng và bố cục trong [báo cáo giai đoạn 1](PHASE_1_REPORT.md). Ghi lại route, bước tái hiện, dữ liệu mẫu và kích thước thiết bị nếu thấy lỗi.
3. Chỉ sửa lỗi nghiệm thu sau khi người dùng tiếp tục công việc. Chờ phê duyệt riêng trước khi chuyển sang giai đoạn 2 hoặc kết nối API/Firebase.
