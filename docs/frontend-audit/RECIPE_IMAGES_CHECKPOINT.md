# Phase 3.4 · Checkpoint

- feature/ui-food-screen, HEAD 78b59b4. Đã kiểm tra Git và tài liệu trước khi sửa. Các thay đổi Phase 3.1–3.3 và ảnh staged có từ trước.
- 45 công thức mẫu, 2 drawable đang liên kết. Bốn PNG tham chiếu thiếu giấy phép theo inventory. SampleRecipes chỉ đọc map ảnh 2 mục; RecipeImage chưa đọc thumbnailUrl.
- Đã xác minh nguồn Wikimedia của hai ảnh liên kết. Đang tạo minh họa mới cho 43 món và triển khai thứ tự ưu tiên ảnh. Backend chỉ đọc.

- Đã thêm loader HTTPS giới hạn kích thước và cache bộ nhớ, dùng RecipeImage cho URI/URL/drawable/placeholder và Crop. Chưa tích hợp endpoint. Đang chờ minh họa để nối map và kiểm thử.

- Đã đối chiếu trực quan các bảng ảnh, nhập 42 ảnh WebP và credits. Một ảnh Mì trộn rau củ bị loại vì giống bún thịt; đang tạo lại ảnh đúng mì trứng, dưa leo, cà rốt, mè.

- Đã kiểm tra lại Mì trộn rau củ và nối đủ 45 drawable (43 mới). Inventory và credits đã cập nhật. Đang build và test APK.

- assembleDebug và testDebugUnitTest đạt 27/27. APK đã đóng gói đủ 45 ảnh. Đang chạy kiểm thử offline và placeholder trên emulator.

- Hoàn tất kiểm thử: 27 test, build debug, ảnh offline, fallback placeholder, tìm kiếm, yêu thích và gợi ý Tủ lạnh. URL từ Backend thật và điểm vào Công thức của tôi chưa chạy riêng. Đã cập nhật báo cáo và tài liệu. Backend sạch; chờ nghiệm thu.
