# Ma trận Frontend–Backend

Các bảng kiểm toán bên dưới là baseline trước triển khai. Cập nhật phạm vi và số liệu giai đoạn 1 nằm cuối tài liệu.

Một đơn vị đếm là một khả năng nghiệp vụ hoặc một nhóm thao tác liên quan cùng đối tượng. Alias, CRUD trong cùng nhóm và hạ tầng health không làm tăng mẫu số. **A** UI đủ thao tác chính; **B** UI một phần; **C** thiếu UI nghiệp vụ; **D** UI đang có thiếu khả năng Backend tương ứng; **E** UI có điểm vào nhưng lệch dữ liệu hoặc luồng; **F** thiếu chứng cứ. Mỗi dòng có một phân loại chính. Các hàng A có thể thiếu ánh xạ kỹ thuật khi chuyển khỏi mock.

| Nghiệp vụ | API Backend | Căn cứ Backend | Màn hình / Kotlin | Mức | Thiếu UI và trường dữ liệu | Đề xuất | Ưu tiên | Tích hợp |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Đăng nhập Google | POST /auth/google | `backend/src/modules/auth/auth.controller.ts` | [LoginScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/auth/LoginScreen.kt) | B | Phiên Firebase, requireNicknameSetup, lỗi đăng nhập | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Kiểm tra và thiết lập nickname | GET /users/check-nickname<br>POST /users/setup-nickname | `backend/src/modules/users/users.controller.ts` | [ProfileSetupScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/profile/ProfileSetupScreen.kt) | E | Nickname riêng, kiểm tra trùng, phân nhánh lần đầu | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Hồ sơ cá nhân | GET /users/me<br>PUT /users/me; PUT /users/profile | `backend/src/modules/users/users.controller.ts` | [ProfileScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/profile/ProfileScreen.kt), [EditProfileScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/profile/EditProfileScreen.kt) | B | Nickname, họ tên, bio, URL avatar, thống kê | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Quản lý dị ứng | GET /users/me/allergies<br>PUT /users/me/allergies | `backend/src/modules/users/users.controller.ts` | [SettingsScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/settings/SettingsScreen.kt) | C | ingredientIds và danh mục dị ứng | Thêm mục trong màn hiện có hoặc route con | P1 | 0 · mock hoặc chưa có |
| Tải ảnh đại diện | POST /users/avatar | `backend/src/modules/users/users.controller.ts` | [EditProfileScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/profile/EditProfileScreen.kt) | E | Chọn ảnh thiết bị, multipart avatar, URL | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P1 | 0 · mock hoặc chưa có |
| Hồ sơ công khai | GET /users/:nickname | `backend/src/modules/users/users.controller.ts` | — | C | Nickname, bio, danh sách món, số theo dõi | Thêm mục trong màn hiện có hoặc route con | P1 | 0 · mock hoặc chưa có |
| Danh mục món ăn | GET /categories | `backend/src/modules/master-data/master-data.controller.ts` | [RecipeCategoriesScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/feed/RecipeCategoriesScreen.kt) | A | Ánh xạ ID/slug và tiêu đề từ server | Giữ bố cục, ánh xạ dữ liệu API | P0 | 0 · mock hoặc chưa có |
| Danh mục chế độ ăn | GET /dietary-regimes | `backend/src/modules/master-data/master-data.controller.ts` | [RecipeFilterSheet.kt](../../android/app/src/main/java/com/foodsocial/app/features/search_filter/RecipeFilterSheet.kt) | C | Chọn nhiều dietaryRegimeIds | Thêm mục trong màn hiện có hoặc route con | P1 | 0 · mock hoặc chưa có |
| Từ điển, nhóm và chi tiết nguyên liệu | GET /ingredients<br>GET /ingredients/categories<br>GET /ingredients/:id | `backend/src/modules/master-data/master-data.controller.ts` | [SmartFridgeScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/smart_fridge/SmartFridgeScreen.kt) | B | ID số, đơn vị chuẩn, ảnh và cờ dị ứng | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Tìm kiếm toàn cục | GET /search | `backend/src/modules/search/search.controller.ts` | [SearchScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/search_filter/SearchScreen.kt) | E | Tab người dùng/nguyên liệu, phân trang từng nhóm | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P1 | 0 · mock hoặc chưa có |
| Danh sách và lọc công thức | GET /recipes | `backend/src/modules/recipes/recipes.controller.ts` | [HomeScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/feed/HomeScreen.kt), [RecipeFilterSheet.kt](../../android/app/src/main/java/com/foodsocial/app/features/search_filter/RecipeFilterSheet.kt) | E | Bộ lọc mặc định, chế độ ăn, điểm, sắp xếp và loại dị ứng | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Chi tiết và bước nấu | GET /recipes/:id | `backend/src/modules/recipes/recipes.controller.ts` | [RecipeDetailScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_detail/RecipeDetailScreen.kt), [CookingGuideScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_detail/CookingGuideScreen.kt) | B | Ảnh URL, timerSeconds, thống kê và trạng thái yêu thích | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Tạo công thức | POST /recipes | `backend/src/modules/recipes/recipes.controller.ts` | [RecipeCreationScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_creation/RecipeCreationScreen.kt), [RecipePreviewScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_creation/RecipePreviewScreen.kt) | E | ID danh mục/nguyên liệu, URL ảnh, mô tả, thẻ ăn kiêng và trạng thái lưu | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Sửa và xóa công thức | PUT /recipes/:id<br>DELETE /recipes/:id | `backend/src/modules/recipes/recipes.controller.ts` | [MyRecipesScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/profile/MyRecipesScreen.kt) | C | Nạp bản ghi, checks quyền, xác nhận xóa và trạng thái bản ghi | Thêm mục trong màn hiện có hoặc route con | P1 | 0 · mock hoặc chưa có |
| Yêu thích công thức | POST /recipes/:id/favorite<br>GET /recipes/:id/favorite<br>GET /recipes/favorites/my | `backend/src/modules/recipes/recipes.controller.ts` | [FavoriteRecipesScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/profile/FavoriteRecipesScreen.kt), [RecipeDetailScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_detail/RecipeDetailScreen.kt) | A | Đồng bộ isFavorited và phân trang | Giữ bố cục, ánh xạ dữ liệu API | P1 | 0 · mock hoặc chưa có |
| Quản lý tủ lạnh | GET /fridge; GET /fridge/items<br>POST /fridge/items<br>PUT /fridge/items/:id<br>DELETE /fridge/items/:id | `backend/src/modules/fridge/fridge.controller.ts` | [SmartFridgeScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/smart_fridge/SmartFridgeScreen.kt), [IngredientEditorSheet.kt](../../android/app/src/main/java/com/foodsocial/app/features/smart_fridge/IngredientEditorSheet.kt) | E | ingredientId, quantity, expiryDate và đơn vị chuẩn | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Gợi ý từ tủ lạnh | GET /fridge/recommendations; GET /fridge/suggestions; POST /fridge/suggestions | `backend/src/modules/fridge/fridge.controller.ts` | [RecipeRecommendationsScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/smart_fridge/RecipeRecommendationsScreen.kt) | E | Kết quả server theo tủ đã lưu, đủ/thiếu, điểm khớp | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P0 | 0 · mock hoặc chưa có |
| Quản lý bộ lọc đã lưu | GET /saved-filters<br>POST /saved-filters<br>PUT /saved-filters/:id<br>PATCH /saved-filters/:id/default<br>DELETE /saved-filters/:id | `backend/src/modules/search/saved-filters.controller.ts` | [RecipeFilterSheet.kt](../../android/app/src/main/java/com/foodsocial/app/features/search_filter/RecipeFilterSheet.kt) | C | Tên bộ lọc, CRUD và mặc định | Thêm mục trong màn hiện có hoặc route con | P1 | 0 · mock hoặc chưa có |
| Quản lý mục mua sắm | GET /shopping-list<br>POST /shopping-list<br>PATCH /shopping-list/:id/toggle<br>PATCH /shopping-list/:id<br>DELETE /shopping-list/checked<br>DELETE /shopping-list/:id | `backend/src/modules/shopping-list/shopping-list.controller.ts` | [ShoppingListScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/shopping_list/ShoppingListScreen.kt), [ShoppingItemEditorSheet.kt](../../android/app/src/main/java/com/foodsocial/app/features/shopping_list/ShoppingItemEditorSheet.kt) | B | Ghi chú, nguồn, lọc đã mua, xóa hàng loạt | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P1 | 0 · mock hoặc chưa có |
| Thêm nguyên liệu thiếu từ công thức | POST /shopping-list/from-recipe/:recipeId | `backend/src/modules/shopping-list/shopping-list.controller.ts` | [RecipeDetailScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_detail/RecipeDetailScreen.kt), [ShoppingListScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/shopping_list/ShoppingListScreen.kt) | E | Trừ lượng tủ lạnh, hệ số khẩu phần, nguồn công thức | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P1 | 0 · mock hoặc chưa có |
| Bảng tin theo dõi | GET /social/feed; GET /social/news-feed; GET /recipes/feed | `backend/src/modules/social/social.controller.ts` | [HomeScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/feed/HomeScreen.kt) | B | Scope theo dõi, phân trang và tác giả thật | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P1 | 0 · mock hoặc chưa có |
| Theo dõi và danh sách quan hệ | POST /social/users/:userId/follow<br>DELETE /social/users/:userId/follow<br>GET /social/users/:userId/followers<br>GET /social/users/:userId/following | `backend/src/modules/social/social.controller.ts` | — | C | Theo dõi/bỏ theo dõi, followers, following | Thêm mục trong màn hiện có hoặc route con | P1 | 0 · mock hoặc chưa có |
| Đọc và quản lý đánh giá | GET /social/recipes/:recipeId/reviews<br>POST /social/recipes/:recipeId/reviews<br>PUT /social/recipes/:recipeId/reviews/:reviewId<br>DELETE /social/recipes/:recipeId/reviews/:reviewId | `backend/src/modules/social/social.controller.ts` | [RecipeDetailScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_detail/RecipeDetailScreen.kt) | C | Rating, comment, tác giả, sửa/xóa theo quyền | Thêm mục trong màn hiện có hoặc route con | P1 | 0 · mock hoặc chưa có |
| Quản lý ảnh Cooksnap | GET /social/recipes/:recipeId/cooksnaps<br>POST /social/recipes/:recipeId/cooksnaps<br>DELETE /social/cooksnaps/:cooksnapId | `backend/src/modules/social/social.controller.ts` | [RecipeDetailScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_detail/RecipeDetailScreen.kt) | C | Gallery, ảnh thiết bị hoặc URL, caption, quyền xóa | Thêm mục trong màn hiện có hoặc route con | P2 | 0 · mock hoặc chưa có |
| Hộp thông báo và đánh dấu đọc | GET /notifications<br>PATCH /notifications/:id/read<br>PATCH /notifications/read-all | `backend/src/modules/notifications/notifications.controller.ts` | [NotificationScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/notification/NotificationScreen.kt) | B | Unread count, phân trang, loại/link từ server | Mở rộng màn hiện có và chuẩn hóa hợp đồng | P1 | 0 · mock hoặc chưa có |
| Đăng ký và hủy thiết bị FCM | POST /notifications/device-token<br>DELETE /notifications/device-token | `backend/src/modules/notifications/notifications.controller.ts` | — | C | Vòng đời token, quyền hệ thống và điều hướng khi nhấn | Thêm mục trong màn hiện có hoặc route con | P1 | 0 · mock hoặc chưa có |
| Đọc cấu hình từ xa | GET /remote-config | `backend/src/modules/remote-config/remote-config.controller.ts` | — | C | Ứng dụng cấu hình với mặc định cục bộ | Thêm mục trong màn hiện có hoặc route con | P2 | 0 · mock hoặc chưa có |
| Chỉnh cấu hình quản trị | PUT /remote-config | `backend/src/modules/remote-config/remote-config.controller.ts` | — | C | Key, value có kiểu, mô tả, quyền ADMIN | Thêm mục trong màn hiện có hoặc route con | P3 | 0 · mock hoặc chưa có |

## Nghiệp vụ UI thiếu hợp đồng tương ứng

| Nghiệp vụ | API và căn cứ | Màn hình / Kotlin | Mức | Khoảng thiếu và đề xuất | Ưu tiên |
| --- | --- | --- | --- | --- | --- |
| Nhật ký món ăn | Không có route chuyên biệt trong backend/src/app.ts và router liên quan | [FoodDiaryScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/food_diary/FoodDiaryScreen.kt) | D | Lưu và xóa nhật ký cục bộ, cần hợp đồng dữ liệu riêng nếu đồng bộ | P3 |
| Xóa thông báo đã đọc | Không có route chuyên biệt trong backend/src/app.ts và router liên quan | [NotificationScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/notification/NotificationScreen.kt) | D | UI lọc ẩn mục đã đọc; Backend có đánh dấu đọc | P2 |
| Độ khó và lọc theo độ khó | Không có route chuyên biệt trong backend/src/app.ts và router liên quan | [RecipeFilterSheet.kt](../../android/app/src/main/java/com/foodsocial/app/features/search_filter/RecipeFilterSheet.kt), [RecipeDraft.kt](../../android/app/src/main/java/com/foodsocial/app/features/recipe_creation/RecipeDraft.kt) | D | Không có trường difficulty tương ứng trong API công thức; chốt cách giữ hoặc điều chỉnh trước khi đồng bộ | P2 |
| Thêm mục đã chọn từ Tủ lạnh sang mua sắm | Không có route chuyên biệt trong backend/src/app.ts và router liên quan | [SmartFridgeScreen.kt](../../android/app/src/main/java/com/foodsocial/app/features/smart_fridge/SmartFridgeScreen.kt) | D | Luồng chọn nhiều cục bộ; có thể gọi POST từng mục, chưa có API batch riêng | P2 |

## Số liệu

| Chỉ số | Tử số và mẫu số | Kết quả |
| --- | --- | --- |
| Khả năng Backend phát hiện | Các hàng Backend phía trên | **28** |
| UI đủ | A | **2** |
| UI có một phần | B + E (7 + 8) | **15** |
| UI chưa có | C | **11** |
| UI thiếu khả năng Backend tương ứng | D, nằm ngoài mẫu số Backend | **4** |
| Bao phủ UI theo điểm vào nghiệp vụ | (A + B + E) / 28 | **60.71%** |
| UI đầy đủ | A / 28 | **7.14%** |
| Tích hợp API thực tế trong mã | Nhóm có đường gọi API nghiệp vụ từ app / 28 | **0/28 · 0%** |
| F trong các khả năng đã phát hiện | Hàng thiếu chứng cứ để chấm UI | **0** |

Bốn hàng D được tính theo luồng/khả năng cụ thể, gồm cả các thao tác UI mở rộng vượt hợp đồng. Splash, onboarding, cỡ chữ, điều hướng và thời gian trên máy là hành vi bản địa hoặc trình bày. Chưa xác minh bằng runtime Firebase/FCM, Cloudinary, DB đã migrate, Remote Config đang publish, hay khả năng tương thích với Figma gốc. Đăng ký bằng mật khẩu, quên mật khẩu, chatbot và bài đăng độc lập chưa có bằng chứng route hoặc UI hoàn chỉnh, nên nằm ngoài mẫu số.

## Cập nhật giai đoạn 1

| Nhóm | Hợp đồng Backend | Căn cứ Android | Trước → Sau | Phần còn thiếu |
| --- | --- | --- | --- | --- |
| Google | POST /auth/google | `features/auth/LoginScreen.kt`, `navigation/AppNavHost.kt` | B → B | Hai nhánh hồ sơ mẫu và thao tác hủy đã có; chưa có phiên Firebase, truyền ID token, lỗi mạng/xác thực hoặc làm mới phiên |
| Nickname | GET /users/check-nickname, POST /users/setup-nickname | `features/profile/{ProfileSetupScreen,ProfileContract,ProfileComponents}.kt` | E → A | Có nhập, lỗi, đang kiểm tra, khả dụng/trùng và hoàn tất bằng dữ liệu mẫu. Backend phải xác nhận tính duy nhất khi kết nối |
| Hồ sơ cá nhân | GET/PUT /users/me | `features/profile/{ProfileScreen,EditProfileScreen,ProfileContract}.kt` | B → B | Họ tên, nickname và bio đã có; còn thông tin/chỉ số server và đồng bộ liên phiên |
| Dị ứng | GET/PUT /users/me/allergies, GET /ingredients | `features/profile/AllergiesScreen.kt`, `navigation/AppNavHost.kt` | C → A | Chọn nhiều, tìm, rỗng và lưu danh sách gồm cả danh sách trống. ID số trong Android chỉ đại diện cho catalog mẫu |
| Avatar | POST /users/avatar | `features/profile/{EditProfileScreen,ProfileComponents,AvatarPhoto}.kt` | E → B | Picker, xem trước và kiểm tra JPG/PNG/WebP ≤5 MB; còn multipart `avatar`, tiến trình upload và avatarUrl |

| Chỉ số | Trước | Sau |
| --- | ---: | ---: |
| Nhóm Backend | 28 | 28 |
| UI đầy đủ A | 2 | 4 |
| UI một phần B + E | 15 | 14 |
| UI chưa có C | 11 | 10 |
| UI thiếu Backend D, ngoài mẫu số | 4 | 4 |
| Bao phủ theo điểm vào (A + B + E) / 28 | 17/28 · 60,71% | 18/28 · 64,29% |
| UI đầy đủ A / 28 | 2/28 · 7,14% | 4/28 · 14,29% |
| Đường gọi API Android có thật / 28 | 0% | 0% |

Không đổi điểm cho các nhóm chỉ được cập nhật màu, typography, icon, bố cục hoặc component. Các bước kiểm thử mô phỏng ghi ở [PHASE_1_REPORT.md](PHASE_1_REPORT.md).

## Cập nhật giai đoạn 2

| Nhóm | Thay đổi có căn cứ | Giai đoạn 1 → Giai đoạn 2 |
| --- | --- | --- |
| Danh mục món | ID/slug mẫu và điều hướng theo nhóm chuẩn, giữ loại món cũ | A → A |
| Chế độ ăn | Danh sách thẻ theo fixture xuất hiện trong form và bộ lọc công thức | C → A |
| Từ điển nguyên liệu | Gợi ý từ catalog, ID mẫu, nhóm và đơn vị; chưa có cờ/dữ liệu allergen chuẩn đầy đủ | B → B |
| Danh sách và lọc món | Thêm lọc thời gian, điểm, thẻ, dị ứng, sort; thiếu phân trang và preset | E → B |
| Chi tiết và bước nấu | Mô tả, tác giả, tag, ảnh mẫu, hẹn giờ và ghi chú; chưa có thống kê server và ảnh URL | B → B |
| Tạo công thức | Metadata, danh mục, thẻ, validation và preview; ảnh local, tên riêng có thể chưa có ingredientId | E → B |
| Tủ lạnh | Số lượng, đơn vị, hạn dùng và CRUD cục bộ; dùng fixture và hỗ trợ tên tự nhập | E → B |
| Gợi ý | Toàn bộ tủ hoặc danh sách chọn, lọc dị ứng, thiếu lượng và không đối chiếu được đơn vị | E → B |

Sau khi ghi nhận giao diện danh mục chế độ ăn, UI theo điểm vào là **19/28 (67,86%)** so với **18/28 (64,29%)** ở giai đoạn 1. UI đầy đủ là **5/28 (17,86%)** so với **4/28 (14,29%)**; UI một phần 14, chưa có UI 9. Hai tỷ lệ dùng mẫu số 28 và cách chấm UI như giai đoạn 1. Tích hợp API vẫn **0/28**. Tìm kiếm đa nhóm, preset, sửa/xóa công thức và đánh giá thuộc các giai đoạn sau. Xem [báo cáo giai đoạn 2](PHASE_2_REPORT.md).
