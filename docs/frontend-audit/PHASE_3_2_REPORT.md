# CookMate · Báo cáo Phase 3.2

- Nhánh feature/ui-food-screen tại 78b59b4. Các thay đổi Phase 3.1 và ba ảnh đã được cung cấp từ trước. Backend và chatbot chỉ đọc. Không stage, commit, push hay đổi nhánh.
- Công thức và mua sắm dùng danh sách 25 đơn vị trong dropdown Material 3 cuộn được. Công thức giữ đơn vị trên từng dòng khi sửa. Số lượng và đơn vị lưu riêng trong form; Tủ lạnh giữ đơn vị chuẩn từ danh mục. Đối chiếu tồn kho tiếp tục so sánh đúng đơn vị, không quy đổi.
- Tab Nguyên liệu giữ vị trí và route utilities, dùng biểu tượng mới. Hai mục mở Danh sách mua sắm và Thêm nguyên liệu mới. Luồng mua sắm giữ nguyên thêm từ công thức, chỉnh mục, đánh dấu, xóa từng mục và xóa hàng loạt.
- Đề xuất nguyên liệu có tên, loại nguyên liệu, đơn vị mặc định, cờ dễ gây dị ứng. Tên chuẩn hóa khoảng trắng và kiểm tra trùng với danh mục lẫn đề xuất đã lưu theo khóa không phân biệt hoa/thường và dấu. SharedPreferences lưu đề xuất trên thiết bị. Đề xuất nằm riêng khỏi danh mục và danh sách dị ứng cá nhân.
- Hai màn Onboarding dùng anhmanghinhgioithieu1 và anhmanghinhgioithieu theo thứ tự. Banner Tủ lạnh dùng tulanh. Giữ nguyên PNG gốc, tỷ lệ gốc, Fit và bo góc. Onboarding dùng lớp phối màu kem hiện có để hòa vùng viền gần trắng. Login giữ nguyên.

## Hợp đồng Backend

- origin/develop@c00c1c5, backend/src/modules/master-data/master-data.routes.ts và backend/src/app.ts chỉ đăng ký GET /ingredients, /ingredients/categories và /ingredients/:id. Schema Ingredient có name duy nhất, standardUnit kiểu String, category kiểu String? và isAllergenCommon kiểu Boolean. Chưa có route tạo để xác định quyền hoặc DTO ghi.
- Recipe transaction chỉ nhận ingredientId, quantity và note cho từng dòng. Fridge controller đọc standardUnit từ nguyên liệu. Đơn vị tùy chọn của công thức chỉ dùng cục bộ. Khi tích hợp cần chốt cách xử lý lượng ghi bằng đơn vị khác chuẩn.
- Shopping controller hỗ trợ unit kiểu chuỗi tối đa 30 ký tự. Không gọi API trong Phase 3.2.
- Cần nhóm trưởng xác nhận quy trình duyệt đề xuất nguyên liệu và ánh xạ đơn vị trước khi đồng bộ.

## Tệp thay đổi

- core/designsystem: IngredientUnitPicker.kt, CookMateBottomBar.kt.
- utilities: NewIngredientScreen.kt, UtilitiesScreen.kt.
- recipe_creation: RecipeDraft.kt, RecipeCreationScreen.kt. recipe_detail: RecipeDetailScreen.kt.
- smart_fridge: IngredientEditorSheet.kt, SmartFridgeScreen.kt. shopping_list: ShoppingItemEditorSheet.kt.
- auth: OnboardingScreen.kt. navigation: AppDestination.kt, AppNavHost.kt.
- Test: RecipeAndFridgeTest.kt.
- Tài liệu: báo cáo, checkpoint, CURRENT_PROGRESS và NEXT_TASKS.

## Kiểm thử

- Gradle assembleDebug và testDebugUnitTest offline đã hoàn thành. 22 test đạt, 0 thất bại, 0 lỗi. Bao gồm giữ đơn vị khác đơn vị chuẩn khi mở lại draft và kiểm tra tên đề xuất trùng.
- APK debug ở android/app/build/outputs/apk/debug/app-debug.apk.
- Ảnh kiểm thử emulator trong [screenshots/phase-3-2](screenshots/phase-3-2/).
- Emulator 360 dp xác nhận tab Nguyên liệu và hai mục, nhập thiếu và trùng danh mục, cuộn đến tép, đóng menu sau chọn, bật cờ dị ứng, lưu đề xuất rồi bắt trùng khi mở lại, Hủy quay về tab. Mua sắm xác nhận thêm mục 2 kg, đánh dấu và xóa hàng loạt.
- Đã xem ảnh chụp hai trang Onboarding của APK cuối và banner Tủ lạnh. Ảnh đúng thứ tự, nội dung chính không bị cắt hay kéo giãn. Vùng trắng Onboarding hòa với nền kem và mô tả hiển thị đủ ở 360 dp.
- Emulator đã đổi đơn vị trong công thức từ quả sang kg, xem trước và lưu công thức 1,5 kg, rồi mở lại mục Sửa và xác nhận kg được giữ.
- Các unit test Phase 3 và 3.1 đều được chạy lại. Chưa chạy lại toàn bộ các kịch bản UI của hai phase đó, gồm Photo Picker, hồ sơ, hẹn giờ, bộ lọc cá nhân và thao tác thêm món thiếu vào danh sách mua sắm.

## Trạng thái bàn giao

Git giữ feature/ui-food-screen tại 78b59b4. Backend sạch trước và sau. Ba resource PNG đã staged từ trước và giữ nguyên. Thay đổi Phase 3.2 còn trong worktree cùng các thay đổi Phase 3.1. Phase 4 chưa bắt đầu. Không tìm thấy Master Context.
