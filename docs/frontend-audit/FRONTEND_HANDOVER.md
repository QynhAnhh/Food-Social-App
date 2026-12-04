# CookMate · Bàn giao Frontend

Đối chiếu refs chỉ đọc. Frontend feature/ui-food-screen tại c708c92; Backend tham chiếu origin/develop tại c00c1c5. Các route bên dưới đối chiếu từ app.ts và router được mount dưới /api/v1. Xác thực vẫn là phiên mẫu Android theo accountKey, chưa có Backend session. Một phiên bỏ qua Login dùng GuestAccount.

| Màn hình và route Android | State Frontend | Backend tham chiếu |
| --- | --- | --- |
| Login, ProfileSetup, Splash, Onboarding | Phiên mẫu và thiết lập hồ sơ | auth.routes.ts. Chốt app credential và luồng đăng nhập trước tích hợp. |
| Home, HomeSection, Search, SearchFilters | Recipe, RecipeFilters, FilterStore, feed theo authorId | GET /recipes, GET /search, GET /recipes/feed có authenticate, /saved-filters có authenticate. Chưa xác minh endpoint đề xuất riêng hay danh sách đầy đủ theo tác giả. |
| Profile, profile-management, public-profile/{userId}, EditProfile, settings/allergies | PublicCook và preferences theo tài khoản | GET /users/:nickname, PUT /users/profile, GET và PUT /users/me/allergies, POST /users/avatar multipart avatar. Android ID cục bộ phải được thay bằng ID server. |
| RecipeDetail, CookingGuide, Create, RecipePreview, EditRecipe, MyRecipes | PersonalCookingState, RecipeDraft, Recipe | GET /recipes/:id, POST /recipes, PUT và DELETE /recipes/:id. Server lấy tác giả từ req.user.id; transaction so quyền tác giả trước khi sửa. |
| share-cooking/{recipeId} | Bản chia sẻ hoặc nháp liên kết recipeId, có authorId riêng và ảnh thiết bị | Chưa xác minh API chia sẻ lại, PATCH /recipes/:id/status hoặc POST /upload/image được mount trên ref. API Cooksnap nhận multipart image theo recipeId tại social.routes.ts, có nghiệp vụ riêng. |
| Favorites, Follow, Reviews | favoriteIds, follow ID theo hồ sơ, RecipeInteractionStore | /recipes/:id/favorite, /recipes/favorites/my, /social/users/:userId/follow, /social/recipes/:recipeId/reviews. |
| Fridge, FridgeManagement, Recommendations, Utilities, ShoppingList, NewIngredient, Notifications | Tủ lạnh, mua sắm và đề xuất nguyên liệu thuộc phiên cục bộ | Router fridge, shopping-list, ingredients và notifications. Kiểm tra DTO và quyền của từng thao tác khi tích hợp. |
| AiAssistant, AiChatHistory | MockAiChatRepository, lịch sử cục bộ | Chưa có hợp đồng AI được xác nhận. Giữ truy cập trợ lý mẫu trong phạm vi hiện có. |

Khách có thể xem công thức công khai, tìm kiếm, hồ sơ công khai, lọc không lưu và hướng dẫn nấu. Các thao tác tài khoản cần đăng nhập. Frontend guard không thay thế kiểm tra quyền server. Login hiện tại có thiết lập hồ sơ mẫu, chưa có route đăng ký Backend riêng để gắn CTA.

Tách URI ảnh cục bộ khỏi thumbnailUrl. recipes transaction yêu cầu thumbnailUrl khi tạo. Chốt upload ảnh món và ảnh bước nấu rồi mới gửi URL theo DTO. Chốt API truy xuất theo tác giả, vòng đời DRAFT/PUBLISHED, phạm vi chia sẻ lại có dẫn nguồn và chính sách restore bản nháp. UI cục bộ không gọi API hoặc nhân bản nội dung của tác giả khác qua POST /recipes. Nội dung Cộng đồng cũ được giữ trong preferences, không tự chuyển thành công thức đã đăng.

Ưu tiên tích hợp theo thứ tự auth → hồ sơ và quyền → đọc recipes/feed → ghi dữ liệu và upload theo hợp đồng đã chốt. Kết quả kiểm thử và giới hạn được ghi trong PHASE_3_10_REPORT.md.

### Cập nhật Phase 3.11

Trên origin/develop, social.routes.ts đăng ký GET/POST /social/recipes/:recipeId/reviews và PUT theo reviewId. social.controller.ts kiểm tra rating 1–5, comment tối đa 1000 ký tự và cập nhật trung bình. Prisma Review có khóa duy nhất recipeId/userId, không có trường ảnh. Cooksnap có imageUrl riêng. Android review dùng SharedPreferences và ảnh riêng trong filesDir, tối đa tạm thời 3 ảnh, mỗi ảnh 5 MB. Khi tích hợp cần chốt DTO ảnh, endpoint upload, quyền xóa ảnh, giới hạn và vòng đời tệp. Không thấy trường difficulty trong Prisma/backend/src của ref đã đối chiếu. Không truyền giá trị thay thế.

Kiểm thử khôi phục đã xác nhận tạo công thức không ảnh, Đề xuất, chi tiết và Back trên APK debug. Lint còn chờ dependency. Xem PHASE_3_11_REPORT.md và FINAL_UI_UX_REVIEW.md để biết phạm vi đã kiểm thử.
