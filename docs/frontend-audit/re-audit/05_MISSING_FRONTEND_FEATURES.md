# 05 · Backend chưa có luồng Android

Danh sách nhóm D gồm **18 nghiệp vụ** từ 01/03. Mỗi hàng là một handler đã gắn. Không tính trùng các alias. Không xem UI mô phỏng hiện có là tích hợp. Các tính năng hạ tầng không nhất thiết cần một màn hình.

| ID | Nghiệp vụ và endpoint dưới /api/v1 | Bằng chứng Android / Backend | Đề xuất phạm vi |
| --- | --- | --- | --- |
| B14 | Chi tiết nguyên liệu · GET /ingredients/:id | master-data.routes.ts:23, controller:165. SmartFridgeScreen.kt:151 chỉ hiển thị thẻ và thêm/chọn | Chỉ mở màn nếu cần thông tin ngoài dữ liệu catalog. |
| B19 | Sửa công thức · PUT /recipes/:id | recipes.routes.ts:68, recipe.transaction.ts:219. MyRecipesScreen.kt:13 và AppNavHost.kt:479 chỉ mở/tạo/favorite | Ưu tiên nếu quản lý món cá nhân thuộc phạm vi được giao. |
| B20 | Xóa công thức · DELETE /recipes/:id | recipes.routes.ts:75, controller:498. MyRecipesScreen.kt không có action xóa | Chốt xác nhận và quyền tác giả/admin. |
| B31 | Sửa preset · PUT /saved-filters/:id | saved-filters.routes.ts:20, controller:102. FilterStore.kt:30 chỉ thêm mới | Gắn cùng quản lý preset. |
| B33 | Xóa preset · DELETE /saved-filters/:id | saved-filters.routes.ts:25, controller:196. RecipeFilterSheet.kt:142 chỉ chọn/lưu/đổi mặc định | Chốt tác động nếu xóa mặc định. |
| B39 | Xóa mục đã mua hàng loạt · DELETE /shopping-list/checked | shopping-list.routes.ts:26, controller:406. ShoppingListScreen.kt:94 chỉ xóa một | Bổ sung khi yêu cầu Đi chợ được duyệt. |
| B42 | Theo dõi · POST /social/users/:userId/follow | social.routes.ts:41, controller:234. Hồ sơ công khai chỉ tên/nickname/avatar, SearchScreen.kt:34 | Làm cùng hồ sơ công khai và feed. |
| B43 | Bỏ theo dõi · DELETE /social/users/:userId/follow | social.routes.ts:47, controller:302. Không có nút tương ứng | Đồng bộ trạng thái isFollowing. |
| B44 | Danh sách follower · GET /social/users/:userId/followers | social.routes.ts:53, controller:334. Không có route danh sách trong AppNavHost | Phân trang, mở hồ sơ đích. |
| B45 | Danh sách đang follow · GET /social/users/:userId/following | social.routes.ts:59, controller:372. Android chỉ có tab feed fixture | Không dùng tab Home thay cho danh sách quan hệ. |
| B49 | Xóa review · DELETE /social/recipes/:recipeId/reviews/:reviewId | social.routes.ts:84, controller:598. RecipeFeedback.kt chỉ gửi/cập nhật sao, không có nút xóa của mình | Quyết định sau khi chốt một review có/không có comment. |
| B50 | Xem Cooksnap · GET /social/recipes/:recipeId/cooksnaps | social.routes.ts:91, controller:639. RecipeDetail/Feedback không có phần Cooksnap | Bắt đầu bằng danh sách phân trang. |
| B51 | Tạo Cooksnap · POST /social/recipes/:recipeId/cooksnaps | social.routes.ts:97, controller:688. Photo Picker hiện chỉ sửa hồ sơ | Dùng đúng ngữ cảnh ảnh món đã nấu, caption và quyền. |
| B52 | Xóa Cooksnap · DELETE /social/cooksnaps/:cooksnapId | social.routes.ts:104, controller:781. Không có menu ảnh kết quả nấu | Chỉ hiện tác vụ theo quyền server. |
| B56 | Đăng ký token · POST /notifications/device-token | notifications.routes.ts:18, controller:17. Android app/Gradle không nối Firebase Messaging | Tích hợp khi có Firebase, account và vòng đời token. |
| B57 | Hủy token · DELETE /notifications/device-token | notifications.routes.ts:23, controller:45. AppNavHost.kt:226 chỉ reset phiên mẫu | Hủy token phù hợp lúc đăng xuất/cập nhật thiết bị. |
| B58 | Đọc tham số · GET /remote-config | remote-config.routes.ts:11, controller:14. SettingsScreen.kt:24 đọc package version và state chữ lớn | Xác nhận tham số sản phẩm nào thực sự cần; không tự thay cài đặt local. |
| B59 | Xuất bản tham số · PUT /remote-config, ADMIN | remote-config.routes.ts:12, controller:36. Không có giao diện admin Android | Để ngoài app người dùng trừ khi được giao công cụ quản trị. |

## Backend có thêm phạm vi trong các luồng đã có một phần

Không cộng vào 18 ở trên. **B09** có bio, thống kê, isFollowing, recentRecipes. **B32** có đổi preset đã tồn tại thành mặc định, UI chỉ đặt lúc lưu mới và bật/tắt dùng. **B34** có filter isChecked/sourceRecipeId và tổng hợp. **B36** có trừ tồn kho và nhân khẩu phần. **B53** có inbox phân trang do Backend tạo, nhiều loại target và dữ liệu đích, Android chỉ thông báo fixture target món. **B08** có upload avatar, hiện Android chỉ có picker/lưu local. **B41** có trang feed dựa trên quan hệ và fallback. **B15** có search ingredients trong response riêng; Android dùng API-ngữ-cảnh tương đương ở catalog Tủ lạnh. Xem 01, 02 và 03.

Các hook trong `shopping-list.service.ts` có thao tác xóa nguồn công thức hoặc dọn toàn giỏ, và helper realtime có xử lý nội bộ. Không ghi thành D vì không thấy router tương ứng. Xem `shopping-list.routes.ts:20–35` và `app.ts:43–55`.

