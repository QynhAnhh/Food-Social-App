# 02 · Danh mục thao tác Android

Worktree `feature/ui-food-screen` trên `56728d2f3bd3cf21bfae3ded51bc395723625421`. Đường dẫn Kotlin bên dưới tính từ `android/app/src/main/java/com/foodsocial/app/`. Các route và callback được lần theo từ AppNavHost đến nơi xử lý, kể cả dialog và bottom sheet.

## Màn hình và route

| Nhóm | Điểm đến đăng ký | Chứng cứ trong navigation |
| --- | --- | --- |
| Phiên | `splash`, `onboarding`, `login`, `profile-setup` | `AppNavHost.kt:272–298` |
| Khám phá | `home`, `categories`, `recipe-search`, `recipe-search-filters`, `public-profile/{nickname}`, `category-recipes/{categoryName}`, `home-section/{sectionName}/{following}` | `AppNavHost.kt:300–358` |
| Công thức | `recipe-detail`, `cooking-guide`, `favorites`, `create`, `recipe-preview`, `my-recipes` | `AppNavHost.kt:359–400,449–487` |
| Tủ lạnh / Đi chợ | `fridge`, `fridge-management`, `recipe-recommendations`, `utilities`, `shopping-list` | `AppNavHost.kt:401–448,489–507` |
| Hồ sơ | `profile`, `edit-profile`, `settings/allergies`, `notifications`, `settings` | `AppNavHost.kt:509–612` |

**27 điểm đến, 24 mẫu màn hình.** Bốn route dùng cùng SearchScreen với tham số khác nhau là tìm kiếm, lọc, kết quả danh mục và nhóm Home. Hai route `categories` và `category-recipes` vẫn đăng ký, nhưng chuỗi này không có điểm vào đang dùng từ Home sau phản hồi nhóm trưởng. `openCategory` chỉ được truyền từ route `categories`. Các đối số mẫu của chi tiết/hướng dẫn món nằm ở AppNavHost.kt:69–77. Dialog/bottom sheet không tính thành màn hình. Màn fallback được tính trong shell.

## Danh mục thao tác

| ID | Màn hình | Thao tác | Nguồn state | Vị trí Android | Chi tiết |
| --- | --- | --- | --- | --- | --- |
| F01 | Splash | Khởi động và chờ local | Cục bộ | features/auth/SplashScreen.kt:20 | Màn khởi động, layout và khoảng trễ Android. |
| F02 | Onboarding | Chuyển trang, bỏ qua, tiếp tục | Cục bộ | features/auth/OnboardingScreen.kt:50 | Giữ UI trợ giúp ban đầu. |
| F03 | Login | Đăng nhập Google | Mẫu | features/auth/LoginScreen.kt:103 / navigation/AppNavHost.kt:278 | Hai kết quả mẫu, chưa có Firebase token hoặc lỗi mạng. |
| F04 | Login | Dùng thử khách | Cục bộ | features/auth/LoginScreen.kt:89 / navigation/AppNavHost.kt:208 | Khách là UI mode. Khi nối API chỉ dùng route P/O cho thao tác server. |
| F05 | Thiết lập nickname | Kiểm tra khả dụng | Mẫu | features/profile/ProfileSetupScreen.kt:17 / features/profile/ProfileContract.kt:28 | Kiểm tra fixture và debounce, cần dùng kết quả server. |
| F06 | Thiết lập nickname | Lưu nickname lần đầu | Mẫu | features/profile/ProfileSetupScreen.kt:32 / navigation/AppNavHost.kt:290 | Full name cần vào hồ sơ B05, nickname dùng contract setup riêng. |
| F07 | Home | Tab Đang theo dõi | Mẫu | features/feed/HomeRecipeSection.kt:13 / features/feed/HomeScreen.kt:28 | Cờ fixture, khách cũng xem được. Server cần auth, fallback cộng đồng khi chưa theo dõi. |
| F08 | Home | Nhóm Đề xuất, Phổ biến, Nhanh, Khám phá và Xem tất cả | Mẫu | features/feed/HomeRecipeSection.kt:9 / navigation/AppNavHost.kt:351 | Phân đoạn tại client, phổ biến là ID biên tập. Không hàm ý thuật toán cá nhân. |
| F09 | Home / Tìm kiếm | Tìm công thức theo tên, mô tả, nguyên liệu | Mẫu | features/search_filter/SearchScreen.kt:68 / domain/model/Recipe.kt:72 | Tìm không dấu cục bộ, server chứa chuỗi không phân biệt hoa thường, cần chốt accent. |
| F10 | Home / Tìm kiếm | Tìm người theo tên/nickname | Mẫu | features/search_filter/SearchScreen.kt:27 / features/search_filter/SearchScreen.kt:71 | Fixture dựng từ tác giả công thức, server trả người dùng DB và ID thật. |
| F11 | Tìm kiếm | Ba tab, debounce, xóa truy vấn, bàn phím, kết quả rỗng | Cục bộ | features/search_filter/SearchScreen.kt:64 | Loading hiện tại là chờ debounce. Trạng thái lỗi mạng cần khi có API. |
| F12 | Tìm kiếm + lọc | Kết hợp tìm theo mọi trường với bộ lọc công thức | Mẫu | features/search_filter/SearchScreen.kt:68 / features/search_filter/RecipeFilterSheet.kt:46 | /search tìm đa trường nhưng thiếu bộ lọc nâng cao, /recipes lọc nhưng q chỉ title. |
| F13 | Bộ lọc / Danh mục | Chọn một danh mục / Tất cả | Mẫu | features/search_filter/RecipeFilterSheet.kt:115 / domain/model/Recipe.kt:36 | Enum mẫu, có API lấy động cần ánh xạ ID. |
| F14 | Bộ lọc | Chọn nhiều chế độ ăn theo OR | Mẫu | features/search_filter/RecipeFilterSheet.kt:36 / features/search_filter/RecipeFilterSheet.kt:117 | Enum, chưa tải danh sách server. |
| F15 | Bộ lọc | Thời gian tối đa và tùy chỉnh hợp lệ | Mẫu | features/search_filter/RecipeFilterSheet.kt:58 / features/search_filter/RecipeFilterSheet.kt:131 | UI nhập phút nguyên dương, server so lte khi >0. |
| F16 | Bộ lọc | Điểm đánh giá tối thiểu | Mẫu | features/search_filter/RecipeFilterSheet.kt:35 / features/search_filter/RecipeFilterSheet.kt:137 | Ngưỡng dương loại công thức chưa đánh giá. DTO cần chuyển averageRating/ratingCount. |
| F17 | Bộ lọc | Loại món chứa dị ứng | Mẫu+cục bộ | features/search_filter/RecipeFilterSheet.kt:37 / features/search_filter/RecipeFilterSheet.kt:98 | Android mặc định bật nếu đã khai báo, Backend mặc định false nếu thiếu query/preset. |
| F18 | Bộ lọc | Mới nhất, điểm cao nhất, nhanh nhất, cũ nhất | Mẫu | features/search_filter/RecipeFilterSheet.kt:19 / features/search_filter/RecipeFilterSheet.kt:51 | Cũ nhất không hợp lệ trong browse/preset đã gắn. Client chỉ sắp đủ chính xác nếu có toàn dataset. |
| F19 | Bộ lọc | Liệt kê và chọn preset | Preferences | features/search_filter/FilterStore.kt:18 / features/search_filter/RecipeFilterSheet.kt:142 | Android chọn payload local; backend cho đọc danh sách riêng của user. |
| F20 | Bộ lọc | Tạo preset có tên | Preferences | features/search_filter/FilterStore.kt:30 / features/search_filter/RecipeFilterSheet.kt:172 | Chuẩn dữ liệu preset cần map, thứ tự Cũ nhất xử lý ở F18. |
| F21 | Bộ lọc | Một mặc định và áp dụng mặc định | Preferences | features/search_filter/FilterStore.kt:18 | Android ưu tiên applied đã lưu. Server lấy mặc định rồi override từng tham số. |
| F22 | Bộ lọc | Tắt mặc định mà giữ preset | Preferences | features/search_filter/RecipeFilterSheet.kt:151 / features/search_filter/FilterStore.kt:25 | Tùy chọn thiết bị có thể chuyển thành useDefaultFilter=false khi gọi. |
| F23 | Bộ lọc | Nháp, đặt lại, áp dụng, đóng không áp dụng | Cục bộ | features/search_filter/RecipeFilterSheet.kt:76 / features/search_filter/RecipeFilterSheet.kt:163 | State trình bày. Đừng để thiết lập server làm thay đổi thao tác đóng nháp. |
| F24 | Danh mục | Xem danh mục và mở kết quả danh mục | Mẫu | features/feed/RecipeCategoriesScreen.kt:19 / navigation/AppNavHost.kt:316 | Route còn đăng ký nhưng lối vào Home đã gỡ, bộ lọc vẫn tới được. |
| F25 | Chi tiết | Xem mô tả, nguyên liệu, bước và định lượng | Mẫu | features/recipe_detail/RecipeDetailScreen.kt:47 / navigation/AppNavHost.kt:359 | Ảnh, ID, trường thời gian cần chuyển từ DTO. |
| F26 | Chi tiết | Kcal theo nguyên liệu và tổng | Mẫu | features/recipe_detail/RecipeDetailScreen.kt:87 / features/recipe_detail/RecipeDetailScreen.kt:109 | DTO và schema không có nguồn kcal. Tổng chỉ tính khi fixture đủ số. |
| F27 | Chi tiết / Home / Tạo món | Độ khó, nhóm Món dễ nấu, chọn độ khó khi tạo | Mẫu | domain/model/Recipe.kt:22 / features/feed/HomeRecipeSection.kt:18 / features/recipe_creation/RecipeCreationScreen.kt:56 | Backend không lưu/trả difficulty. Đây là dữ liệu sản phẩm, khác việc bố trí nhóm local. |
| F28 | Hướng dẫn nấu | Đi tới/lùi bước, hoàn tất hướng dẫn | Cục bộ | features/recipe_detail/CookingGuideScreen.kt:20 | Luồng hiển thị, không ghi món đã nấu. |
| F29 | Hướng dẫn nấu | Bắt đầu, dừng và đặt lại timer | Cục bộ | features/recipe_detail/CookingGuideScreen.kt:97 | Bước có timerSeconds, vận hành timer thuộc Android. |
| F30 | Món yêu thích | Đọc trạng thái và bật/tắt | State phiên | navigation/AppNavHost.kt:155 / core/designsystem/RecipeComponents.kt:132 | UI local khách có thể bấm, server chỉ ghi khi auth. Phải chốt giữ bookmark khách local hay yêu cầu login. |
| F31 | Món yêu thích | Liệt kê công thức đã lưu | State phiên | features/profile/FavoriteRecipesScreen.kt:11 / navigation/AppNavHost.kt:395 | Tập ID cục bộ, server phân trang theo user. |
| F32 | Đánh giá | Xem trung bình và số lượt | Mẫu+state phiên | features/recipe_detail/RecipeFeedback.kt:42 / features/recipe_detail/RecipeInteractions.kt:28 | Android tính tổng từ fixture và lượt mẫu, lấy số liệu server khi tích hợp. |
| F33 | Đánh giá | Gửi/cập nhật 1–5 sao | State phiên | features/recipe_detail/RecipeFeedback.kt:43 / features/recipe_detail/RecipeInteractions.kt:24 | Một sao mỗi tài khoản/món. Lần đầu POST, lần sau PUT theo reviewId. |
| F34 | Nhận xét | Đọc/gửi nhiều nhận xét không gắn sao | State phiên | features/recipe_detail/RecipeFeedback.kt:60 / features/recipe_detail/RecipeInteractions.kt:37 | Backend chỉ comment trong Review, cần rating và mỗi user/món một bản ghi. |
| F35 | Chi tiết | Báo cáo công thức, lý do và nội dung thêm | State phiên | features/recipe_detail/RecipeFeedback.kt:37 / features/recipe_detail/RecipeInteractions.kt:46 | Dialog ghi báo cáo phiên mẫu, không có hợp đồng report. |
| F36 | Nhận xét | Báo cáo nhận xét của người khác | State phiên | features/recipe_detail/RecipeFeedback.kt:84 / features/recipe_detail/RecipeInteractions.kt:46 | Gắn commentId local, server không có commentId độc lập hoặc API report review. |
| F37 | Chi tiết / Đi chợ | Thêm tất cả nguyên liệu món | State phiên | features/recipe_detail/RecipeDetailScreen.kt:39 / navigation/AppNavHost.kt:379 | Backend mặc định chỉ thêm phần thiếu. Dùng subtractFridge=false để khớp nút hiện tại. |
| F38 | Tạo món | Tạo và lưu công thức | State phiên | features/recipe_creation/RecipeDraft.kt:44 / navigation/AppNavHost.kt:458 | APK dùng ảnh resource/tùy chọn, chấp nhận nguyên liệu tên tự do và định lượng văn bản. Server cần thumbnail, IDs và quantity số. |
| F39 | Tạo món | Nháp, xác nhận bỏ, xem trước | Cục bộ | features/recipe_creation/RecipePreviewScreen.kt:11 / navigation/AppNavHost.kt:189 | Toàn bộ là chuẩn bị trước lưu. Chưa phải Draft server. |
| F40 | Tạo món | Chọn ảnh mẫu cho món/bước | Mẫu | features/recipe_creation/RecipeCreationScreen.kt:73 / features/recipe_creation/RecipeCreationScreen.kt:165 | Chọn resource local. B18 yêu cầu giá trị hợp đồng khi xuất bản, xem F38. |
| F41 | Công thức của tôi | Danh sách tất cả món đã lưu trong phiên | State phiên | features/profile/MyRecipesScreen.kt:13 / navigation/AppNavHost.kt:479 | GET me có đếm, public profile có tối đa 10 món gần đây, không có list sở hữu đầy đủ. |
| F42 | Tủ lạnh | Xem/tìm danh mục và nhóm nguyên liệu | Mẫu | features/smart_fridge/SmartFridgeScreen.kt:36 / features/smart_fridge/IngredientEditorSheet.kt:72 | Danh mục cục bộ, server có query và ID chuẩn. |
| F43 | Tủ lạnh | Đọc tồn kho cá nhân | Saveable | features/smart_fridge/FridgeInventory.kt:13 / navigation/AppNavHost.kt:401 | Không đồng bộ; route server yêu cầu auth. |
| F44 | Tủ lạnh | Tìm và lọc tồn kho đã tải | Cục bộ | features/smart_fridge/SmartFridgeScreen.kt:41 | FE lọc danh sách riêng từ B24, không cần endpoint khác. |
| F45 | Tủ lạnh | Thêm nguyên liệu catalog hoặc tự đặt tên | Saveable | features/smart_fridge/IngredientEditorSheet.kt:61 / features/smart_fridge/IngredientEditorSheet.kt:111 | Server bắt ingredientId. POST upsert thay lượng theo user/ingredient; FE kiểm tra trùng tên. |
| F46 | Tủ lạnh | Sửa tên/loại, lượng, đơn vị hiển thị, hạn dùng | Saveable | features/smart_fridge/IngredientEditorSheet.kt:31 / navigation/AppNavHost.kt:428 | Server chỉ sửa lượng và hạn UTC datetime; không đổi nguyên liệu, unit theo standardUnit. |
| F47 | Tủ lạnh | Xóa một mục, xác nhận | Saveable | features/smart_fridge/IngredientManagementScreen.kt:80 / navigation/AppNavHost.kt:433 | Cần dùng ID mục của server và xác thực chủ sở hữu. |
| F48 | Tủ lạnh | Chọn/bỏ chọn các mục tồn kho | Saveable | features/smart_fridge/SmartFridgeScreen.kt:107 / navigation/AppNavHost.kt:412 | Selection UI. |
| F49 | Gợi ý món | Đối chiếu toàn bộ hoặc mục đã chọn, thiếu lượng/không rõ đơn vị | Mẫu+cục bộ | features/smart_fridge/RecipeRecommendationsScreen.kt:27 / domain/model/Ingredient.kt:59 | Backend lấy toàn tủ, dùng ID/đơn vị chuẩn và % khớp theo có mặt. Không nhận subset trong POST alias. |
| F50 | Tủ lạnh → Đi chợ | Thêm các mục đang chọn vào Đi chợ | State phiên | navigation/AppNavHost.kt:415 | Orchestration client qua thao tác thêm B35. Hiện tạo 1 mỗi tên và đơn vị rỗng. |
| F51 | Đi chợ | Điểm vào và danh sách cá nhân | State phiên | features/utilities/UtilitiesScreen.kt:16 / navigation/AppNavHost.kt:494 | Màn có tổng cơ bản, chưa có lọc sourceRecipeId và checked từ API. |
| F52 | Đi chợ | Thêm/gộp mục, số lượng, đơn vị | State phiên | features/shopping_list/ShoppingItemEditorSheet.kt:53 / features/utilities/PersonalCookingState.kt:19 | Backend hỗ trợ customName và master ID. Cần map quy tắc merge. |
| F53 | Đi chợ | Sửa tên, lượng và đơn vị | State phiên | features/shopping_list/ShoppingItemEditorSheet.kt:63 / features/utilities/PersonalCookingState.kt:23 | PATCH cho quantity/unit/note/isChecked, không nhận tên. |
| F54 | Đi chợ | Đánh dấu đã mua | State phiên | features/shopping_list/ShoppingListScreen.kt:53 | Khi tích hợp dùng isChecked tường minh để tránh toggle lại khi retry. |
| F55 | Đi chợ | Xóa một mục | State phiên | features/shopping_list/ShoppingListScreen.kt:94 | Xác nhận local; server xóa mục thuộc user. |
| F56 | Hồ sơ | Xem hồ sơ cá nhân, thống kê cơ bản | Preferences+phiên | navigation/AppNavHost.kt:509 / features/profile/ProfileScreen.kt:16 | Thống kê local, chưa lấy hồ sơ DB. |
| F57 | Hồ sơ | Sửa họ tên, nickname và bio | Preferences | features/profile/EditProfileScreen.kt:56 / navigation/AppNavHost.kt:539 | Validation mẫu và payload server không đồng nhất hoàn toàn, không gửi file URI vào avatarUrl. |
| F58 | Hồ sơ | Mở Photo Picker, kiểm tra ảnh, xem trước | Cục bộ | features/profile/EditProfileScreen.kt:39 / features/profile/AvatarPhoto.kt:16 | Picker, MIME, 5 MiB, hủy và xem trước do Android. |
| F59 | Hồ sơ | Lưu ảnh app-private và dùng lại khi mở app | Tệp+Preferences | features/profile/AvatarPhoto.kt:60 / navigation/AppNavHost.kt:549 | Giữ luồng offline. file URI không phải URL có thể chia sẻ. |
| F60 | Hồ sơ | Có thao tác đổi avatar, chưa upload | Tệp+Preferences | features/profile/EditProfileScreen.kt:71 / navigation/AppNavHost.kt:545 | Có UI chọn/lưu, chưa có phần multipart, lỗi storage, đồng bộ URL. |
| F61 | Dị ứng | Đọc/tìm danh sách dị ứng, ưu tiên dị nguyên phổ biến | Mẫu+Preferences | features/profile/AllergiesScreen.kt:20 / navigation/AppNavHost.kt:115 | Android lọc trên catalog mẫu, server có cờ isAllergenCommon. |
| F62 | Dị ứng | Chọn và lưu/thay toàn bộ danh sách | Preferences | features/profile/AllergiesScreen.kt:55 / navigation/AppNavHost.kt:558 | Cần ID chuẩn. Luồng dành cho phiên có hồ sơ. |
| F63 | Hồ sơ công khai | Mở hồ sơ, hiển thị tên/nickname/avatar | Mẫu | features/search_filter/SearchScreen.kt:34 / navigation/AppNavHost.kt:335 | Backend có bio, stats, recentRecipes, isFollowing; ít trường UI chưa phải lỗi bảo mật. |
| F64 | Thông báo | Danh sách và số chưa đọc | Mẫu | features/notification/NotificationScreen.kt:31 / navigation/AppNavHost.kt:575 | Fixture, server trả inbox user có phân trang và unreadCount. |
| F65 | Thông báo | Đánh dấu một mục đã đọc | Saveable | features/notification/NotificationScreen.kt:86 / navigation/AppNavHost.kt:242 | Cần ID thật và kiểm tra ownership. |
| F66 | Thông báo | Đánh dấu tất cả đã đọc | Saveable | features/notification/NotificationScreen.kt:43 / navigation/AppNavHost.kt:595 | Đang áp dụng tập fixture. |
| F67 | Thông báo | Mở nội dung liên quan | Mẫu | features/notification/NotificationScreen.kt:58 / navigation/AppNavHost.kt:586 | Chỉ có target Recipe. Backend còn NEW_FOLLOWER/NEW_REVIEW/NEW_COOKSNAP/SYSTEM, cần map type/data. |
| F68 | Thông báo | Xóa tất cả đã đọc | Saveable | features/notification/NotificationScreen.kt:48 / navigation/AppNavHost.kt:598 | Chỉ ẩn fixture theo ID phiên. Không có xóa/ẩn inbox tài khoản trên server. |
| F69 | Cài đặt | Chữ lớn, phiên bản và thông tin chế độ | Cục bộ | features/settings/SettingsScreen.kt:24 / navigation/AppNavHost.kt:80 | Thiết lập hiển thị local, không cần Firebase Remote Config. |
| F70 | Cài đặt | Xác nhận đăng xuất phiên mẫu | Cục bộ | features/settings/SettingsScreen.kt:48 / navigation/AppNavHost.kt:226 | Reset state phiên, hồ sơ và preset Preferences không bị xóa. Firebase sign-out sau tích hợp là SDK client. |
| F71 | Hồ sơ | Nguồn ảnh mẫu và mở ảnh/giấy phép ngoài app | Tệp APK | features/profile/SamplePhotoCredits.kt:16 / features/profile/SamplePhotoCredits.kt:35 | Đọc credits asset, mở trình xử lý URI. Không phải HTTP client nghiệp vụ. |
| F72 | Toàn ứng dụng | Bottom nav, Back, tabs và fallback thiếu dữ liệu | Cục bộ | core/designsystem/CookMateBottomBar.kt:23 / navigation/AppNavHost.kt:175 | Thuộc shell Android. |
| F73 | Hồ sơ khách | Đặt tên/ảnh riêng trên thiết bị | Preferences+tệp | navigation/AppNavHost.kt:539 / features/profile/EditProfileScreen.kt:34 | Hồ sơ khách là local, không phải update tài khoản từ xa. |

## Nguồn dữ liệu và khả năng tích hợp

- `navigation/AppNavHost.kt:115–148` tạo fixture, state saveable và hai SharedPreferences theo tài khoản mẫu. `features/utilities/PersonalCookingState.kt` giữ nháp, món và mua sắm trong ViewModel. `features/smart_fridge/FridgeInventory.kt` có Saver cho tồn kho. `RecipeInteractions` giữ sao, nhận xét, report trong phiên. Hồ sơ, dị ứng, preset và ảnh app-private có lưu qua lần mở app.
- Các thành phần làm việc với `data/local/` và `domain/model/` dùng danh mục, công thức, ảnh tài nguyên và tên chuẩn hóa. Không tìm thấy gọi API CookMate, HTTP client nghiệp vụ hoặc Firebase SDK được nối trong Kotlin/Gradle/Manifest của Android. Mở URL nguồn ảnh là Android URI handler.
- Route thiếu ở Android gồm Cooksnap, theo dõi/bỏ theo dõi, sửa/xóa công thức đã lưu và quản lý preset đã lưu ngoài tạo/áp dụng. Đối chiếu đầy đủ ở 05. Nhật ký đã bỏ khỏi mã sản phẩm, test riêng và route trong diff worktree. Không tính là chức năng hiện tại.

