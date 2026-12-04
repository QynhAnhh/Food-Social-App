# Phase 3.2 · Checkpoint

- feature/ui-food-screen tại 78b59b4. Phase 3.1 và ba PNG đã có trong worktree/index. Backend sạch. Build baseline log ghi thành công, 21 test.
- origin/develop master-data chỉ đăng ký GET nguyên liệu/danh mục/chi tiết; Prisma standardUnit là String, category là String?, isAllergenCommon là Boolean. Recipe và Tủ lạnh lấy đơn vị theo danh mục; Shopping có trường unit riêng. Triển khai đề xuất lưu riêng trong thiết bị.

- Nhiệm vụ 1: dropdown dùng chung 25 đơn vị, recipe giữ đơn vị theo dòng, shopping dùng dropdown và giữ giá trị cũ. Tủ lạnh chỉ hiển thị đơn vị chuẩn theo hợp đồng. Chờ test.

- Nhiệm vụ 2: tab Nguyên liệu và icon mới, giữ route utilities; bổ sung route new-ingredient.
- Nhiệm vụ 3: NewIngredientScreen có bốn trường, kiểm tra trùng chuẩn hóa và lưu SharedPreferences riêng. Không đổi danh mục hệ thống hay dị ứng hồ sơ.
- Nhiệm vụ 4: Onboarding và SmartFridgeScreen dùng ba resource gốc theo thứ tự yêu cầu, tỷ lệ gốc và Fit. Giữ nguyên PNG.
- Nhiệm vụ 5: dùng Material3 và biểu tượng Rounded, giữ các màn ngoài phạm vi. Tiếp theo build và test.

- Build cuối và 22 unit test đạt. Đã xác nhận ảnh gốc đúng thứ tự trên emulator; chỉnh chiều cao Onboarding để vừa mô tả. Đang kiểm thử cuộn dropdown và lưu lại đơn vị.

- Emulator đã xác nhận cuộn tới tép, form đề xuất và kiểm tra trùng, Switch và lưu cục bộ, Hủy, mua sắm và xóa hàng loạt. Đã xem lại ba ảnh. Đang xác minh mở lại công thức giữ đơn vị.

- Hoàn tất Phase 3.2. Emulator xác nhận chọn kg, xem trước, lưu và mở lại form sửa giữ kg. Báo cáo và ảnh đã lưu. Backend sạch. Bước tiếp theo là người dùng nghiệm thu, chưa bắt đầu Phase 4.
