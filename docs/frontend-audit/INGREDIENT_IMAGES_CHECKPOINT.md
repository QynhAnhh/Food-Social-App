# Phase 3.9 · Checkpoint

- Đã kiểm kê danh mục, resource và credits. Nhánh feature/ui-food-screen, HEAD a9016f1.
- Wikimedia Commons tìm được trang nguồn nhưng terminal không kết nối được máy chủ trang và ảnh. Giữ ảnh gốc và placeholder.
- Tiếp theo: dùng chung mapping ảnh, kiểm tra resource, build và kiểm thử offline.

- Lô kiểm kê: 36/135 ảnh WebP đã kiểm tra mapping, định dạng, credits và không trùng SHA-256. 99 mục thiếu đã liệt kê theo nhóm trong báo cáo.
- Lô tích hợp: dùng chung IngredientThumbnail. Đang build và chuẩn bị kiểm thử emulator.

- Build debug và 30/30 unit test đạt. Đã xem bảng ảnh của 36 tệp, sửa ID Mồng tơi trong credits. Còn 99 ảnh chưa tải được. Tiếp tục với danh sách theo nhóm trong báo cáo khi có tệp nguồn hợp lệ.

- Emulator offline đã kiểm tra Thịt bò có ảnh và Cà rốt giữ placeholder. Dừng lô tại 36/135 vì thiếu tệp ảnh mới có thể tải và kiểm tra.

- Tiếp tục từ thư mục ingredient-image-candidates. Đã mở 196 ứng viên của 99 mục và chọn 57 mục. Đã cập nhật mapping, credits và drawable. Bao phủ 93/135, còn 42 mục. Tiếp theo: kiểm tra resource toàn bộ, build và emulator.

- Đã kiểm lại 93 drawable/mapping/credits. Build debug thành công, 30/30 unit test đạt. Kiểm tra emulator đang chạy.

- Emulator offline xác nhận ảnh Cà rốt mới, ảnh Bắp và placeholder Bắp cải. Đã lưu ảnh kiểm thử. Batch hoàn tất ở 93/135, còn 42 mục theo danh sách báo cáo. Tiếp theo cần ảnh nguồn hợp lệ cho các mục còn thiếu.
