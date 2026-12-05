# Checkpoint · Giai đoạn 3

- Nhánh `feature/ui-food-screen`, HEAD `56728d2`. Worktree có các thay đổi Final Review từ trước và `NEXT_TASKS.zip`. Backend sạch. Tham chiếu chỉ đọc `origin/develop@c00c1c5`.
- Đã đọc tài liệu và hợp đồng đích. Sửa công thức kiểm tra tác giả, xóa Backend cho tác giả/admin nhưng UI giai đoạn này chỉ tác giả. Khách giữ luồng tạo món mẫu trong phiên và không quản lý món theo quyền tài khoản.
- Preset Backend cập nhật/xóa theo user và ID. Xóa default không tự đặt default mới. Route Đi chợ gắn controller lưu một sourceRecipeId mỗi mục, cộng dồn theo nguyên liệu/nguồn khi mục chưa mua. Đang triển khai A, sau đó B và C. Chưa chạy build giai đoạn 3.

- A đã triển khai. PersonalCookingState theo dõi ID chủ sở hữu cục bộ và giữ nháp chỉnh sửa riêng với nháp tạo. Công thức của tôi, RecipeDraft/Creation/Preview, AppNavHost/Destination, RecipeComponents và RecipeInteractions đã được cập nhật. Xóa bỏ ID khỏi Yêu thích và dọn review nội bộ. Chờ build/test. Tiếp theo là B.

- B đã triển khai. FilterStore có ID ổn định và migration ID cho JSON cũ; SearchScreen giữ liên kết preset đang áp dụng và xóa tham chiếu khi xóa preset. RecipeFilterSheet tái sử dụng điều kiện nâng cao cho chỉnh sửa, lưu cùng ID, xác nhận xóa và giữ giá trị dị ứng nullable. Hành vi default giữ một preset và không tự chọn mặc định kế tiếp. Chờ build/test. Tiếp theo C.

- C1 và C3 đã triển khai. ShoppingListScreen có đếm mục đã mua, nút và dialog xóa hàng loạt. PersonalCookingState lọc đúng purchased và trả số mục đã xóa.
- C2 giữ hành vi cũ. Controller from-recipe đang gắn theo sourceRecipeId từng mục chưa mua, Prisma lại unique theo user/ingredient và có bảng sources cho service khác. Chưa có quy tắc quy đổi đơn vị chung. Cần nhóm trưởng xác nhận nguồn nhiều món, gộp và quy đổi. Không thêm trường nguồn vào state local khi hợp đồng còn mâu thuẫn.
- D giữ các luồng đã hoàn thành, không chỉnh riêng các màn ngoài A/B/C. Tiếp theo test quyền, lưu/xóa, preset và bulk delete.

- Build debug thành công và 19/19 unit test đạt. Lint offline dừng ở lintAnalyzeDebug vì thiếu lint-gradle:32.4.1. APK đã cài trên emulator-5554. Đang kiểm thử luồng giao diện.

- A chạy trên emulator và đạt từ tạo món, sửa, hủy thay đổi đến hủy và xác nhận xóa. Đang chạy B/C và kiểm tra lại Home/chi tiết món.

- B/C chạy trên emulator và đạt. B tạo/sửa/chọn/áp dụng/hủy xóa/xóa preset. C thêm hai mục, đánh dấu một, hủy bulk delete rồi xác nhận mục chưa mua được giữ.

- Hoàn tất bàn giao. Emulator xác nhận mặc định tắt tạm giữ sau khi áp dụng, Món dễ nấu, Độ khó và Kcal ở chi tiết. Đã cập nhật PHASE_3_REPORT.md, PHASE_3_READINESS.md, CURRENT_PROGRESS.md, NEXT_TASKS.md và PROJECT_CONTEXT.md. Git status Backend trống. Tiếp theo người dùng nghiệm thu, nhóm trưởng xác nhận nguồn nhiều công thức. Giai đoạn 4 chưa bắt đầu.
