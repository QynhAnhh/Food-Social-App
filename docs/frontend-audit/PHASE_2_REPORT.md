# CookMate · Báo cáo giai đoạn 2

## Phạm vi bàn giao

Giai đoạn 2 sử dụng Android Kotlin/Compose và dữ liệu mẫu. Đối chiếu `origin/develop` ở chế độ chỉ đọc với các route `/categories`, `/dietary-regimes`, `/ingredients`, `/recipes`, `/recipes/:id`, `/fridge/items` và `/fridge/recommendations` dưới tiền tố `/api/v1`. Màn hình tập trung vào khám phá, tạo và nấu theo công thức, quản lý tủ lạnh và nhận diện. Tìm kiếm đa nhóm, preset, sửa/xóa công thức thuộc giai đoạn 3 trong kế hoạch. Review và tương tác thuộc giai đoạn 4.

| Khu vực | Thay đổi có thể sử dụng |
| --- | --- |
| Khám phá | Danh mục mẫu có ID/slug của ba nhóm từ hợp đồng và giữ phân loại món Việt hiện có. Trang chủ, danh mục, tìm kiếm và gợi ý dùng cả công thức người dùng vừa lưu. |
| Tìm công thức | Tìm không dấu, debounce kèm báo đang tìm, kết quả rỗng. Lọc số phút tối đa, điểm tối thiểu, nhiều chế độ ăn, dị ứng đã lưu, sắp xếp theo thứ tự mẫu/món vừa lưu, điểm hoặc thời gian. Vẫn giữ bộ lọc thời gian theo nhóm và độ khó ở phía client. |
| Tạo và xem trước | Mô tả, nhóm danh mục, thẻ ăn, gợi ý nguyên liệu từ danh mục, lượng dương, ghi chú, ảnh mẫu và hẹn giờ tùy chọn theo bước. Lượng sai, nguyên liệu trùng hoặc bước trống chặn xem trước. Vẫn lưu nháp và công thức cục bộ theo luồng cũ. |
| Chi tiết và nấu | Hiện tác giả, mô tả, thẻ, ghi chú và ảnh/hẹn giờ nếu có dữ liệu. Bộ hẹn giờ có bắt đầu, tạm dừng, tiếp tục, đặt lại và hết giờ. Sau khi đổi bước, hẹn giờ bắt đầu lại ở thời lượng của bước đó. Có trạng thái không có bước. |
| Tủ lạnh | Thêm/sửa/xóa theo luồng cũ; bổ sung đơn vị mẫu, lượng dương, ngày hạn tùy chọn đúng lịch, tìm/chọn từ điển. Form cũ vẫn cho nhập nguyên liệu riêng để bảo toàn luồng cục bộ. |
| Gợi ý | Đối chiếu toàn bộ tủ hoặc danh sách đánh dấu; loại công thức trùng dị ứng đã lưu. So lượng khi đơn vị tương thích; hiển thị mục thiếu và mục chưa đối chiếu đơn vị bằng các nhãn riêng. |

Không thêm route mới. Các route đang có bao gồm Splash, Onboarding, Login, Profile Setup, Home, danh mục, tìm kiếm/bộ lọc, tạo/xem trước, chi tiết/hướng dẫn nấu và các route tủ lạnh được nâng cấp. Năm mục điều hướng và icon giỏ hàng của Đi chợ vẫn được dùng.

## Nhận diện

Tái sử dụng `drawable-nodpi/login_pot.png` thông qua `CookMateLogo` tại Splash, Onboarding, Login, Thiết lập hồ sơ và header Trang chủ. Splash dùng cùng nền kem và wordmark đỏ với Login, giữ slogan và thời lượng 900 ms. Native splash Android dùng cùng nền kem để nối với ba màn nhận diện. Launcher và round icon dùng tên CookMate. Foreground adaptive dùng inset theo tỷ lệ, chiếm 46% chiều rộng và 40% chiều cao vùng vẽ để có lề cho mặt nạ. Minh họa trang giới thiệu, ảnh món/nguyên liệu, avatar và logo Google được giữ theo chức năng ban đầu. Không tìm thấy màn About riêng đang dùng logo trong mã Android.

## Tệp giai đoạn 2

- `AndroidManifest.xml`, `res/values{,-v31}/cookmate_brand.xml`, `res/drawable/cookmate_launcher{,_foreground}.xml`, `res/drawable-v26/cookmate_launcher.xml`.
- `core/designsystem/CookMateLogo.kt`; `features/auth/{SplashScreen,OnboardingScreen,LoginScreen}.kt`; `features/profile/ProfileSetupScreen.kt`; `features/feed/{HomeScreen,RecipeCategoriesScreen}.kt`; `navigation/AppNavHost.kt`.
- `domain/model/{Recipe,Ingredient}.kt`; `data/local/{SampleRecipes,SampleIngredients}.kt`; `features/search_filter/{RecipeFilterSheet,SearchScreen}.kt`; `features/recipe_creation/{RecipeCreationScreen,RecipeDraft}.kt`; `features/recipe_detail/{CookingGuideScreen,RecipeDetailScreen}.kt`.
- `features/smart_fridge/{FridgeInventory,IngredientEditorSheet,IngredientManagementScreen,SmartFridgeScreen,RecipeRecommendationsScreen}.kt`; `src/test/.../features/phase2/RecipeAndFridgeTest.kt`.
- Tiến độ, báo cáo, ma trận và các ảnh có tiền tố `phase2-` ở thư mục kiểm toán.

## Kiểm thử và giới hạn

- `assembleDebug` thành công. `testDebugUnitTest` đạt **11/11** gồm 7 bài giai đoạn 1 và 4 bài mới về lọc/sắp xếp, gợi ý và dị ứng, ngày hạn, validation cùng dữ liệu draft. `git diff --check` đạt.
- Emulator xác nhận luồng khách và nickname trùng, mở nhóm Bữa chính, tìm kiếm rỗng, điểm lọc ngoài khoảng, cuộn form tạo và lưu công thức có mô tả/thẻ/ghi chú/timer, mở chi tiết và nấu đến hoàn thành, thử bắt đầu/tạm dừng/đặt lại hẹn giờ rồi Back về chi tiết. Tủ lạnh đã thử thêm, gợi ý từ toàn bộ tủ, từ chối ngày lỗi, nhập lại ngày nhuận hợp lệ và xác nhận xóa. Adaptive icon đã được xem trong App info sau khi chỉnh inset.
- APK cuối đã xác nhận thanh điều hướng, tìm kiếm với bàn phím và thao tác Back ở viewport 320 dp. Các lượt hồi quy là smoke test chọn lọc trên một emulator; chưa bao phủ mọi kích thước, launcher OEM hoặc nhánh lỗi.
- Mẫu số kiểm toán giữ ở 28 nhóm. Danh mục chế độ ăn chuyển C → A vì có giao diện xem/chọn các thẻ chuẩn trong tạo món và bộ lọc. Tỷ lệ có điểm vào từ **18/28 (64,29%)** lên **19/28 (67,86%)**; UI đầy đủ từ **4/28 (14,29%)** lên **5/28 (17,86%)**. Tích hợp API **0/28**. [Ma trận bao phủ](FRONTEND_BACKEND_COVERAGE.md).
- ID/đơn vị dùng fixture Android. Ảnh là tài nguyên APK nên chưa có URL CDN/upload. Từ điển Backend là read-only; nguyên liệu riêng của người dùng vẫn cục bộ. Sắp xếp mới nhất ở danh sách mẫu dựa trên thứ tự fixture; chưa có phân trang hay retry mạng. Tính nhất quán về ngày giờ của expiry và chuyển đổi đơn vị cần hợp đồng thật khi tích hợp.
- Khi tiếp tục, xem [tiến độ giai đoạn 2](PHASE_2_PROGRESS.md). Chạy build từ `android` và lấy APK ở `app/build/outputs/apk/debug/app-debug.apk`.

## Ảnh nghiệm thu

- Nhận diện [Splash Compose](screenshots/phase2-splash.png), [Splash Android](screenshots/phase2-splash-system.png), [Onboarding](screenshots/phase2-onboarding.png), [Login](screenshots/phase2-login.png), [Thiết lập hồ sơ](screenshots/phase2-profile-setup.png) và [icon hệ thống](screenshots/phase2-launcher.png).
- Nghiệp vụ [Bộ lọc và validation](screenshots/phase2-recipe-filter.png), [Chi tiết](screenshots/phase2-recipe-detail.png), [Hẹn giờ](screenshots/phase2-cooking-timer.png), [Xem trước công thức](screenshots/phase2-recipe-preview.png), [Gợi ý từ tủ](screenshots/phase2-fridge-matches.png) và [Validation hạn dùng](screenshots/phase2-fridge-expiry.png).
- Màn hẹp [Trang chủ 320 dp](screenshots/phase2-home-320dp.png) và [Tìm kiếm khi mở bàn phím](screenshots/phase2-search-320dp-keyboard.png).
