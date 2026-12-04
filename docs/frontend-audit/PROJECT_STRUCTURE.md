# Cấu trúc dự án và phạm vi kiểm toán CookMate

| Nguồn | Phiên bản | Vai trò trong báo cáo |
| --- | --- | --- |
| Android từ worktree | `feature/ui-food-screen`, `HEAD 7ba461e` | Baseline UI, navigation, dữ liệu mẫu và logic cục bộ |
| Backend từ Git | `origin/develop c00c1c5` | Baseline hợp đồng API và schema |
| Backend trong HEAD | `7ba461e` | Có auth/users/recipes/fridge, nhưng ảnh chụp mã cũ hơn develop |
| Ref mặc định | `origin/main 0164bd5` | Kiểm tra vị trí nhánh; không dùng làm hợp đồng đích |

`git ls-tree`, `git show`, `git diff` và kiểm tra quan hệ tổ tiên được dùng ở chế độ chỉ đọc. `git branch -r --no-merged origin/develop` chỉ liệt kê nhánh Android hiện tại và nhánh khởi tạo Android. Các nhánh Backend remote-tracking sau đã nằm trong lịch sử develop, vì vậy không cộng route lịch sử thành tính năng riêng.

| Nhóm ref | Ref và SHA ngắn |
| --- | --- |
| Auth, hồ sơ và dữ liệu gốc | `origin/feat/backend-auth-profile-fridge-recipes d4a17d1`, `origin/feat/backend-master-data-search-and-profile 4048061`, `origin/feat/search-and-ingredient-categories 5f1023d` |
| Lọc, mua sắm và xã hội | `origin/feat/week_3-filters-allergies-shopping-list-favorites 05f5bd1`, `origin/feat/week_4-social-notifications-feed-seed a9cf1f6`, `origin/feature/backend-recipes-social-fcm 8011e75` |
| Dịch vụ ngoài | `origin/feat/firebase-realtime d8fbc4a`, `origin/feature/firebase-integration 1c55904`, `origin/feat/storage-cloudinary dae501a` |
| Schema và công thức | `origin/feature/fsa-6-foundation-db-schema 18c9e69`, `origin/feature/fsa-7-seed-data-prisma-studio 25ae977`, `origin/feature/fsa-14-recipe-schema-cascade-delete 6a5a570`, `origin/week_2-fsa-15-fsa-23-recipe-transaction-fridge-matching 0d0f90f` |

Các SHA là ref có sẵn tại thời điểm kiểm toán. Báo cáo không xác minh GitHub live hoặc môi trường triển khai.

| Khu vực | Căn cứ và vai trò |
| --- | --- |
| Android | `android/app/src/main/java/com/foodsocial/app/` gồm MainActivity, navigation, features, core/designsystem, domain/model, data/local. Nguồn build ở `android/app/build.gradle.kts`. |
| Backend | `backend/src/index.ts` khởi tạo server. `src/app.ts` gắn Express routes, CORS, JSON/form, 404 và error middleware. `src/modules/` có auth, users, recipes, fridge, master-data, search/preset, shopping-list, social, notifications, remote-config. |
| DTO và truy cập DB | Prisma models ở `backend/prisma/schema.prisma`. Controller dùng Prisma trực tiếp hoặc gọi helper/service theo nghiệp vụ. DTO gồm schema Zod, TypeScript interface và projection trong controller; không có tầng Repository thống nhất. |
| Xác thực và phân quyền | `backend/src/common/middlewares/auth.middleware.ts` xác thực Firebase ID token, tra user theo UID, gắn id/role; controller giới hạn sở hữu tài nguyên hoặc ADMIN khi áp dụng. |
| Kiểm thử | `backend/tests/` có auth, users, recipes/transaction/filter/favorites, fridge, search, master-data, saved-filter, shopping-list, social, realtime và middleware. Đây là nguồn tham chiếu tĩnh; chưa chạy test hoặc kiểm chứng E2E. |
| Hạ tầng | `backend/docker-compose.yml`, `render.yaml` trên develop, Prisma PostgreSQL, Firebase Auth/FCM/realtime/Remote Config và Cloudinary. |
| Tài liệu | `README.md`, `CONTRIBUTING.md`, `docs/api/auth-user-api.md`, `docs/business-flows/auth-and-profile-flow.md`, `docs/security/auth-and-permissions.md`, `docs/conventions/error-handling-codes.md`, `docs/mock-data/`, thư mục Postman. API inventory ưu tiên hợp đồng từ source. |
| Tham chiếu UI | `design-reference/` có 14 PNG hiện diện trong worktree, gồm splash/giới thiệu/login, home, chi tiết công thức, hai ảnh nhật ký và năm ảnh tủ lạnh. Kiểm kê tên ảnh, chưa đối chiếu pixel hay xác nhận quyền truy cập Figma gốc. `android/SAMPLE_PHOTO_INVENTORY.md` ghi ảnh mẫu của app. |

## PostgreSQL và migration

| Thành phần | Mô hình hoặc migration |
| --- | --- |
| Nền tảng | User, Category, DietaryRegime, Ingredient, UserAllergy |
| Công thức và tủ | Recipe, RecipeStep, RecipeIngredient, RecipeDietaryTag, UserFridgeItem |
| Lọc và mua sắm | SavedFilter, FavoriteRecipe, ShoppingListItem, ShoppingListRecipeSource |
| Cộng đồng và thiết bị | Review, Cooksnap, Follow, UserDevice, Notification |
| 5 migration theo thứ tự | `20261102113224_init_foundation_tables`, `20261108173000_create_recipes_and_fridge_tables`, `20261108182800_add_pending_review_to_recipe_status`, `20261120064305_add_filters_shopping_social_fcm`, `20261122203000_social_notifications_user_devices_and_rating_trigger` |
| Ràng buộc đáng chú ý | Khóa duy nhất theo cặp user/nguyên liệu trong tủ, cặp recipe/stepNumber, cặp recipe/ingredient, cặp recipe/user với review. Khóa ngoại có cascade hoặc set-null theo đối tượng. Role USER/ADMIN. RecipeStatus DRAFT/PENDING_REVIEW/PUBLISHED/HIDDEN, mặc định PUBLISHED; enum không xác lập một endpoint duyệt. Migration cuối có trigger rating. Seed nằm ở `backend/prisma/seed.ts`. |

Phạm vi loại trừ gồm giá trị bí mật, cấu hình thông tin xác thực, dữ liệu DB thật, cache, dependencies, sản phẩm build và tệp nhị phân ngoài kiểm kê tên tham chiếu.
