# CookMate · Báo cáo giai đoạn 1

## Cập nhật giao diện Login trước nghiệm thu

- Khôi phục bố cục Login theo Git `7ba461e` và `design-reference/login.png`, gồm nền kem `#F9EFE6`, nồi 124 dp, tiêu đề serif đậm, chữ COOKMATE đỏ `#781E26`, đường phân cách và nút khách. Bốn góc ảnh nồi trùng màu nền kem nên có thể dùng lại ảnh gốc.
- Nút Google trở lại dạng pill với xanh `#356245` của bản gốc, chữ trắng, logo Google và bóng nhẹ. Ghi chú mô phỏng nằm ngay dưới nút khách. Màu riêng của Login đặt trong `ui/theme/Color.kt`.
- Hộp thoại Google mô phỏng và các callback đăng nhập, tài khoản mới, tài khoản có hồ sơ và khách tiếp tục dùng logic giai đoạn 1. Phạm vi mã thay đổi gồm `features/auth/LoginScreen.kt` và `ui/theme/Color.kt`.
- `assembleDebug` thành công và 7/7 unit test đạt. Trên `emulator-5556` đã kiểm tra hủy Google, tài khoản mới và nickname trùng, tài khoản đã có hồ sơ, dùng thử và điều hướng về Login. APK cuối đang mở ở màn đăng nhập. [Ảnh Login khôi phục](screenshots/login-restored.png).

Giai đoạn 1 cung cấp UI tài khoản và hồ sơ chạy bằng dữ liệu mẫu, cùng Material 3 áp dụng trên toàn Android. Baseline nghiệp vụ là `origin/develop@c00c1c5`. Giữ 26 route cũ và thêm `settings/allergies`, tổng cộng 27 route.

## Nội dung bàn giao

- `LoginScreen` giữ logo Google. Hộp thoại mô phỏng có nhánh tài khoản mới, tài khoản đã có hồ sơ và hủy. Khách vẫn dùng thử được. Đăng nhập mới dẫn đến form nickname và họ tên; nhánh có hồ sơ đi thẳng vào Home.
- `ProfileSetupScreen` kiểm tra cú pháp tạo nickname 3–30 ký tự. Tra khả dụng mô phỏng theo quy tắc 3–20 ký tự và so sánh không phân biệt hoa thường. Từ 21–30 ký tự, form kiểm tra khi lưu theo luồng thiết lập. `chef_nhat` là nickname mẫu đã được dùng.
- `EditProfileScreen` hỗ trợ nickname, họ tên đến 80 ký tự, bio đến 300 ký tự, avatar mẫu hoặc xem trước ảnh chọn từ thiết bị. Giữ nickname 21–30 ký tự đã thiết lập khi chỉ sửa trường khác. `AvatarPhoto.kt` kiểm tra định dạng JPG/PNG/WebP và giới hạn 5 MB. Ảnh được đọc từ URI và dùng trong phiên mẫu.
- `AllergiesScreen` có tìm kiếm không dấu, chọn nhiều, trạng thái không tìm thấy, lưu và xóa toàn bộ lựa chọn. Vào từ Hồ sơ mẫu. ID dương cục bộ mô phỏng cấu trúc `ingredientIds`, không ánh xạ sang DB.
- `CookMateBottomBar` đổi Tiện ích thành Đi chợ với icon giỏ hàng theo yêu cầu đầu bài, giữ route `utilities`, back stack và hai tính năng mua sắm/nhật ký. Tạo món hiển thị nút tròn 48 dp với dấu cộng trắng 24 dp.
- `Color.kt`, `Theme.kt`, `Shape.kt` thay theme cũ. Chuẩn hóa nút, thẻ, tiêu đề, màu, icon và trường nhập trong các màn dùng chung, đồng thời thay màu riêng ở auth, tủ lạnh, chi tiết, hướng dẫn và nhật ký.

## Tệp thay đổi

Tệp mới trong Android gồm `ui/theme/{Color,Shape,Theme}.kt`, `features/profile/{AllergiesScreen,AvatarPhoto,ProfileContract}.kt` và `src/test/.../ProfileContractTest.kt`. `core/designsystem/CookMateTheme.kt` được thay bằng theme mới. Tệp sửa gồm `app/build.gradle.kts`, `MainActivity.kt`, `navigation/{AppDestination,AppNavHost}.kt`, `core/designsystem/{CookMateBottomBar,CookMateComponents,RecipeComponents}.kt` và các màn sau:

| Nhóm | Tệp chỉnh sửa |
| --- | --- |
| Auth | LoginScreen, OnboardingScreen, SplashScreen |
| Hồ sơ | ProfileSetupScreen, ProfileScreen, ProfileComponents, EditProfileScreen |
| Công thức | RecipeDetailScreen, CookingGuideScreen, RecipeCreationScreen, SearchScreen |
| Tủ lạnh | SmartFridgeScreen, IngredientEditorSheet |
| Tiện ích | UtilitiesScreen, FoodDiaryScreen, ShoppingItemEditorSheet |

## Hợp đồng và mức độ hoàn thiện

Tài liệu cũ ghi `POST /auth/google-login`; router gắn `POST /auth/google`. Kiểm tra khả dụng và cập nhật nickname dùng giới hạn 20, trong khi setup cho tối đa 30. Khi tích hợp cần chốt cách xử lý nickname cũ và lấy trạng thái duy nhất từ Backend. Hồ sơ chưa nhận số liệu thực, picker chưa gửi multipart/nhận avatarUrl, và chưa có phiên hay lỗi mạng Firebase. Không có thay đổi Backend, DB hay nhánh Git.

Bao phủ UI theo điểm vào tăng **60,71% → 64,29%**; UI đầy đủ **7,14% → 14,29%** trên 28 nhóm Backend. Tích hợp API **0%**. Căn cứ và cách tính trong [ma trận](FRONTEND_BACKEND_COVERAGE.md).

## Kiểm thử thủ công

1. Chạy `.\gradlew.bat :app:assembleDebug --offline` từ thư mục `android` hoặc mở Android Studio và chạy cấu hình app.
2. Bỏ qua onboarding. Mở Google mô phỏng và thử Hủy, Tài khoản đã có hồ sơ, Tài khoản mới. Nhập `chef_nhat` để thấy lỗi trùng, nhập `chef_moi` để thấy khả dụng, rồi nhập họ tên và tiếp tục.
3. Bấm đủ năm mục Trang chủ, Tủ lạnh, Tạo món, Đi chợ, Hồ sơ. Vào Đi chợ, mở lần lượt danh sách mua sắm và nhật ký rồi dùng Back. Kiểm tra cảnh báo bỏ nháp chỉ xuất hiện khi đã sửa nháp.
4. Trong Hồ sơ thử thay bio, nhập nickname sai hoặc trùng, chọn hoặc hủy chọn ảnh. Thử file hợp lệ và file vượt 5 MB. Vào Dị ứng, tìm “tom”, chọn Tôm, lưu, mở lại và bỏ chọn rồi lưu.
5. Thử màn hình hẹp và rộng hơn, chữ lớn, xoay màn hình, bàn phím mở trên nickname, sửa hồ sơ và tìm nguyên liệu. Kiểm tra vùng chạm, nhãn một dòng, nút lưu và điều hướng khi IME hiện.

## Kết quả kiểm thử

- `assembleDebug` thành công với cả APK baseline và bản cập nhật. Lệnh cuối là `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --offline`. 3 test validation chạy qua, 0 lỗi.
- Quét Kotlin do dự án quản lý cho kết quả 0 hex `Color(0x…)` ngoài theme, 0 lần dùng `Icons.Default`, `Icons.Sharp`, `Icons.Outlined`, `Icons.Filled`; kiểm tra 27 đăng ký composable và `git diff --check`.
- Đã chạy trên Android Emulator và kiểm tra đăng nhập mẫu/hủy, nickname trùng và khả dụng, nhập họ tên với bàn phím, lưu bio qua form cuộn, tìm và lưu dị ứng, mở danh sách mua sắm và nhật ký rồi dùng Back.
- Đã mở cả năm mục điều hướng, xác nhận Tủ lạnh và Tạo món dẫn đến màn tương ứng, và kiểm tra nhánh đăng nhập có sẵn hồ sơ. Ảnh APK cuối xác nhận năm nhãn xuất hiện trọn vẹn ở 320 dp với cỡ chữ 130% và 480 dp với cỡ chữ chuẩn. Cấu hình emulator được phục hồi sau chụp.
- Kiểm tra thiết bị là kiểm tra chọn lọc. Chưa chạy toàn bộ 27 route trên thiết bị, chưa kiểm chứng upload thật, tệp ảnh vượt 5 MB hay đồng bộ qua thiết bị. Đối chiếu `design-reference/home.png` cho cấu trúc 5 mục và `design-reference/login.png` cho artwork, nút Google và điểm vào khách. Ảnh trước/sau lấy từ APK baseline và APK cập nhật trên cùng emulator.

| Màn | Trước | Sau |
| --- | --- | --- |
| Login | [Ảnh](screenshots/before-login.png) | [Ảnh](screenshots/after-login.png) |
| Home và điều hướng | [Ảnh](screenshots/before-home.png) | [Ảnh](screenshots/after-home.png) |
| Tiện ích / Đi chợ | [Ảnh](screenshots/before-utilities.png) | [Ảnh](screenshots/after-shopping-hub.png) |
| Validation nickname | — | [Ảnh](screenshots/after-nickname-taken.png) |
| Dị ứng | — | [Ảnh](screenshots/after-allergies.png) |
| Hồ sơ mẫu | — | [Ảnh](screenshots/after-profile.png) |
| Đi chợ, 320 dp, chữ 130% | — | [Ảnh](screenshots/after-shopping-320dp-large-text.png) |
| Đi chợ, 480 dp | — | [Ảnh](screenshots/after-shopping-480dp.png) |

## Nghiệm thu tiếp nối ngày 02/12/2026

- Màn Dị ứng có nút **Bỏ chọn tất cả**, khả dụng khi đã chọn ít nhất một nguyên liệu. Nút xóa lựa chọn trong form; **Lưu dị ứng** ghi danh sách rỗng vào phiên mẫu. Đã thử chọn Tôm, lưu, mở lại, bỏ chọn tất cả và xác nhận hồ sơ hiển thị 0 nguyên liệu.
- Phản hồi kiểm tra ảnh đại diện tự cuộn vào vùng nhìn thấy khi báo lỗi và dùng live region để trình đọc màn hình nhận thay đổi. APK cuối đã thử PNG 113.284 byte cho xem trước và từ chối PNG 5.883.258 byte ngay tại form, không phải cuộn để tìm lỗi.
- Áp dụng shape 12 dp cho các nút Material 3 còn dùng shape mặc định ở Trang chủ, Cài đặt, Hồ sơ, Công thức của tôi, Tạo công thức, Chi tiết, Hướng dẫn nấu, Tủ lạnh và Quản lý nguyên liệu. Giữ layout và hành vi của các nút.
- Thêm `PersonalCookingStateTest.kt` với bốn kịch bản hồi quy nháp/công thức, thêm–gộp–sửa–đánh dấu–xóa mục mua sắm, nhật ký chống ghi trùng trong ngày và cập nhật/xóa nguyên liệu đã chọn. Tỷ lệ bao phủ API và nghiệp vụ giữ nguyên.
- Build cuối `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --offline` thành công, **7/7 unit test đạt**. Quét mã xác nhận 27 route và không có màu hex ngoài theme hoặc icon Material thuộc nhóm bị cấm.
- Trên emulator đã thử hủy picker, ảnh hợp lệ và quá cỡ, nhập tiểu sử bằng bàn phím, xoay ngang rồi về dọc, giữ nội dung và ảnh đã chọn, sau đó lưu hồ sơ. Đã thử giữ/bỏ nháp qua xác nhận, phản hồi số lượng mua sắm thiếu, thêm/đánh dấu/xóa mục, mở nhật ký rồi Back. Đã mở danh mục, danh sách theo danh mục, tìm kiếm, bộ lọc cuộn, chi tiết món và hướng dẫn nấu.
- Kiểm tra thêm mục xem tất cả trên Trang chủ, Quản lý nguyên liệu và Gợi ý món từ một nguyên liệu đã chọn, Món yêu thích, Công thức của tôi, Thông báo và đánh dấu đọc, Cài đặt. Các lượt chạy kết hợp smoke test điều hướng với unit test, chưa bao phủ hết tổ hợp dữ liệu và kích thước màn hình.
- Đã điền nháp hợp lệ, mở **Xem trước công thức**, lưu và xác nhận món xuất hiện trong **Công thức của tôi**.
- Kiểm tra cuối nhánh tài khoản mới xác nhận báo nickname mẫu đã tồn tại và Back về đăng nhập. Kết hợp các lượt smoke ở giai đoạn 1, đã mở đủ 27 route. Emulator đang ở màn đăng nhập của APK cuối để nghiệm thu tiếp.


