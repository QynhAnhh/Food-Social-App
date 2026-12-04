# Phase 3.11 · Checkpoint

- Đọc đến END OF TASK, xem trực tiếp recipe-card-layout-error.png, recipe-review-reference.png và design-reference.png. HEAD b0c0a6e.
- Đã chuẩn hóa layout RecipeCard, thêm token sao và gỡ độ khó khỏi Android. Tiếp theo: ảnh review và kiểm thử.

- Đã thêm Photo Picker, giới hạn 3 ảnh, lưu ảnh và review theo tài khoản/công thức, hiển thị thumbnail và xem lớn. Đang xác minh build và Backend chỉ đọc.

- Xong vòng cleanup theo phạm vi, thêm test update review và quyền sở hữu dữ liệu chia sẻ. Đã đối chiếu Prisma Review và router. Đang chạy Gradle/scripts emulator.

- Build vòng đầu và 32/32 unit test đạt. Emulator xác nhận gửi review có ảnh, phóng to, restart và khách xem review. Review trực quan thấy một ảnh bị kéo rộng, đã sửa thumbnail vuông kích thước nhất quán và đang build lại. Lint offline thiếu lint-gradle:32.4.1.

- Bản cuối build thành công, 32 unit test đạt. Emulator xác nhận bỏ/đổi ảnh, cập nhật, xem lớn. Đã đối chiếu ảnh sau sửa và kiểm tra Home/bộ lọc ở 320 dp.

- Phiên tiếp tục giữ HEAD b0c0a6e và diff hiện tại. create2 thất bại do nhãn thời gian cũ. create3 gọi chip không xuất hiện khi tên đã khớp danh mục sau chuẩn hóa. Đã sửa runner và khởi động lại AVD trong workspace để xác minh end-to-end.

Đã sửa kịch bản chọn nguyên liệu và cuộn khi bàn phím mở. Emulator xác nhận tạo, lưu, hiển thị thẻ chưa đánh giá, mở chi tiết và Back trên APK đã kiểm thử. Xem báo cáo để nghiệm thu các ca còn thiếu.
Smoke bổ sung đã xác nhận đường vào form sửa và Back qua Công thức của tôi. Đã cập nhật tài liệu bàn giao và danh sách ca chờ nghiệm thu.
