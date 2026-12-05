# CookMate · Báo cáo Giai đoạn 3

Nhánh `feature/ui-food-screen`, HEAD `56728d2`. Hợp đồng Backend đối chiếu chỉ đọc từ `origin/develop@c00c1c5`. Android vẫn dùng dữ liệu cục bộ. Giai đoạn 4 chờ nghiệm thu và giao phạm vi.

| Nhóm | Kết quả |
| --- | --- |
| A · Công thức cá nhân | Nguồn Công thức của tôi theo ID tài khoản mô phỏng; Yêu thích dùng dữ liệu riêng. Chủ sở hữu sửa qua form tạo món với dữ liệu điền sẵn, ảnh cục bộ và xem trước. Lưu giữ ID và nháp chỉnh sửa khi dữ liệu lỗi; có xác nhận rời form. Xóa có xác nhận, cập nhật các danh sách cùng state, dọn mục tương tác liên quan. Khách vẫn tạo món trong phiên mẫu; quyền quản lý theo chủ sở hữu yêu cầu tài khoản. |
| B · Preset | Tạo, chọn, sửa và xóa theo ID ổn định; JSON cũ được đọc với ID tương thích. Giới hạn một mặc định, hỗ trợ tắt tạm và giữ lựa chọn dị ứng tường minh. Xóa preset đang áp dụng chuyển về điều kiện cơ bản và giải phóng liên kết; xóa mặc định để trống mặc định. |
| C · Đi chợ | Xóa hàng loạt sau xác nhận, có bộ đếm và vô hiệu hóa khi chưa mua mục nào. Giữ thêm thủ công, thêm từ công thức, sửa lượng/đơn vị, đánh dấu mua và xóa từng mục. |
| D · Hồi quy | Giữ Photo Picker, avatar cục bộ, bộ lọc nâng cao, dị ứng, tìm kiếm, Yêu thích, Kcal, Độ khó, Món dễ nấu, hẹn giờ và lưu nháp. Các tính năng đã dọn trong Cleanup tiếp tục vắng mặt. |

## Hợp đồng và quyết định còn mở

- `backend/src/modules/recipes/recipes.routes.ts`, `recipes.controller.ts:413–530` và transaction cập nhật kiểm tra tác giả. Xóa Backend còn cho admin. Android chỉ cấp thao tác cho chủ sở hữu cục bộ.
- `backend/src/modules/search/saved-filters.routes.ts` và controller cập nhật/xóa theo người dùng và ID. Xóa preset mặc định để trống mặc định. Việc tắt tạm là tùy chọn trên thiết bị.
- `backend/src/modules/shopping-list/shopping-list.controller.ts:406+` có thao tác xóa mục đã mua. Controller gắn route `from-recipe` ghi `sourceRecipeId` trên mục và tìm mục chưa mua theo nguyên liệu/nguồn. `backend/prisma/schema.prisma:255–289` đặt unique trên cặp user/nguyên liệu và có `ShoppingListRecipeSource` cho logic nguồn trong service song song. Giai đoạn này giữ cách lấy phần còn thiếu và gộp theo đơn vị hiện có. Cần nhóm trưởng chốt nguồn có thẩm quyền, cách hiển thị nhiều nguồn, quy tắc gộp, quy đổi và trừ tồn kho.
- Công thức và Đi chợ theo vòng đời ViewModel hiện tại. Preset lưu trên thiết bị. Đồng bộ tài khoản, upload và API thật nằm ngoài giai đoạn này.

## Kiểm thử

- `:app:assembleDebug` và `:app:testDebugUnitTest` chạy thành công. XML ghi 19 test, 0 lỗi, 0 thất bại. Test mới kiểm tra quyền và cập nhật công thức cùng ID, giữ nháp khi lưu lỗi, xóa công thức, cập nhật/xóa preset, lựa chọn dị ứng tường minh và giữ mục Đi chợ chưa mua.
- `:app:lintDebug --offline` đến `lintAnalyzeDebug` rồi dừng vì cache thiếu `com.android.tools.lint:lint-gradle:32.4.1`.
- APK tại `android/app/build/outputs/apk/debug/app-debug.apk`.
- Emulator Small_Phone (720 × 1280, mật độ 320, chiều rộng 360 dp) đã xác nhận tạo công thức, dữ liệu tên điền sẵn, xác nhận bỏ thay đổi, lưu chỉnh sửa, hủy xóa và xác nhận xóa. Đi chợ đã kiểm tra thêm hai mục thủ công, đánh dấu một mục, hủy xóa hàng loạt và xác nhận chỉ mục đã mua bị xóa. Preset đã kiểm tra tạo, sửa tên, chọn và áp dụng, hủy xóa rồi xác nhận xóa preset đang áp dụng. Emulator đã xác nhận tạo mặc định và tùy chọn tắt tạm giữ sau khi Áp dụng rồi mở lại bộ lọc. Một mặc định và giá trị dị ứng tường minh được kiểm tra bằng unit test. Home vẫn hiển thị nhóm Món dễ nấu và nhãn Độ khó. Chi tiết công thức mẫu hiển thị tổng Kcal và Kcal từng nguyên liệu.

- Chưa chạy lại đầy đủ Photo Picker, avatar, tìm người dùng, CRUD Tủ lạnh, hẹn giờ, xoay màn hình và quyền khách bằng thao tác UI. Các trường hợp quyền và lỗi được kiểm tra bằng unit test như trên. Chưa thử thiết bị thật hay API.
- Log cục bộ nằm dưới `android/build/` với tiền tố `phase3-`.

## Tệp thay đổi trong đợt này

- Android · `core/designsystem/RecipeComponents.kt`, `features/profile/MyRecipesScreen.kt`, `features/recipe_creation/{RecipeCreationScreen,RecipeDraft,RecipePreviewScreen}.kt`, `features/recipe_detail/RecipeInteractions.kt`, `features/search_filter/{FilterStore,SearchScreen,RecipeFilterSheet}.kt`, `features/shopping_list/ShoppingListScreen.kt`, `features/utilities/PersonalCookingState.kt`, `navigation/{AppDestination,AppNavHost}.kt`.
- Test · `features/phase2/LeaderFeedbackTest.kt` và `features/utilities/PersonalCookingStateTest.kt`.
- Tài liệu · `PHASE_3_REPORT.md`, `PHASE_3_CHECKPOINT.md`, `PHASE_3_READINESS.md`, `CURRENT_PROGRESS.md`, `NEXT_TASKS.md`, `PROJECT_CONTEXT.md`. Không tìm thấy Master Context.
- Route cục bộ mới · `EditRecipe` và `EditRecipePreview`.

## Git và phạm vi tiếp theo

Các chỉnh sửa Android và tài liệu có sẵn được giữ trong worktree. Git status và diff theo đường dẫn `backend/` trống trước và sau triển khai. HEAD giữ nguyên. Đề xuất Giai đoạn 4 xác nhận phạm vi Feed và tương tác cộng đồng như theo dõi, hồ sơ công khai, review, Cooksnap và thông báo theo kế hoạch, sau khi nhóm trưởng nghiệm thu Giai đoạn 3.







