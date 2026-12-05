# Phase 3.1 · Checkpoint

- Nhánh feature/ui-food-screen, HEAD 78b59b4. Backend sạch trước chỉnh sửa. Có build.gradle.kts, AGENTS.md và design-reference/ từ trước.
- Hợp đồng đọc tại worktree: recipe transaction yêu cầu categoryId, ingredientId, quantity và note; đơn vị từ standardUnit; bước dùng timerSeconds và imageUrl. Users controller kiểm tra nickname 3–20 ký tự ASCII chữ/số/chấm/gạch dưới. Bản Backend trong worktree thiếu module social. origin/develop@c00c1c5 có GET social/feed và news-feed (scope=following/all, auth, isFollowingEmpty), cùng route review. Chưa thấy recommendation Home riêng; fridge recommendations dành cho Tủ lạnh.
- Đang triển khai A–F. Chưa chạy build.

- A đã sửa HomeScreen, HomeRecipeSection và AppNavHost. Tab theo dõi dùng tập tác giả mẫu của tài khoản có sẵn, khách/tài khoản mới có trạng thái riêng. B đã sửa RecipeFeedback và RecipeDetailScreen; nút cuộn đến nguyên liệu trong cùng màn. Chờ kiểm thử.

- C đã bỏ danh mục trang trí, chọn độ khó và ảnh mẫu trong RecipeCreationScreen. Công thức mới dùng độ khó nullable; ảnh bìa chọn/đổi/xóa bằng Photo Picker.
- D đã tách số lượng và đơn vị trong RecipeIngredientDraft và form; chỉ cho chọn standardUnit của nguyên liệu, không quy đổi. Test và hồi quy còn chờ.
- E thêm ghi chú và URI ảnh theo từng bước vào RecipeStepMedia, giữ giây và khóa bước ổn định khi chọn ảnh. Chi tiết và hướng dẫn nấu hiển thị dữ liệu đó. Chờ build/test.

- F hoàn tất triển khai EditProfileScreen, ProfileComponents, ProfileScreen và kết nối state. Đổi ảnh bằng Photo Picker, avatar mặc định trung tính, xác nhận khi rời hồ sơ chưa lưu. Nickname kiểm tra cục bộ; khóa tài khoản hiện tại giữ nguyên khi đổi.

- Build debug thành công, 21/21 unit test đạt qua bản sao build.gradle.kts bỏ dòng tiền tố có sẵn; tệp nguồn giữ nguyên. Emulator headless đã boot sau khi đặt ANDROID_EMULATOR_HOME trong workspace. Đang chạy smoke test và lint.


- Đã chạy build debug cuối bằng cấu hình dự án, 21/21 unit test đạt. Lint thiếu lint-gradle:32.4.1 trong cache.

- Emulator A/B đã xác nhận tab Home, nút cuộn nguyên liệu, Kcal và review. Đang chạy C–F.

- Emulator C/D đã xác nhận chọn/đổi/xóa ảnh bìa, ô số lượng thập phân và dropdown đơn vị chuẩn. Đã lưu ảnh nhóm A–D. E/F đang chạy.

- E/F trên emulator đã lưu món có ảnh bước, ghi chú và 120 giây, đổi/lưu ảnh đại diện và hai trường hồ sơ. Đủ 6 ảnh. Đang chạy hồi quy sửa lại món và hẹn giờ.

- Bàn giao tại HEAD 78b59b4. Build debug thành công, 21/21 test, sáu ảnh emulator. Guest Home, đánh giá, form mới, hồ sơ, hẹn giờ, Yêu thích và điểm vào Tủ lạnh/Đi chợ/bộ lọc đã kiểm tra. Form sửa xác nhận điền lại dữ liệu, chưa xác nhận lưu lại bằng UI. Backend Git sạch, không stage/commit/push. Chờ người dùng nghiệm thu và nhóm trưởng xác nhận vị trí nút Chi tiết công thức cùng nguồn đề xuất tương lai. Phase 4 chưa bắt đầu. Không tìm thấy Master Context.
