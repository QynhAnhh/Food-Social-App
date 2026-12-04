# CookMate · Ảnh công thức Phase 3.4

## Kiểm kê và nguyên nhân

SampleRecipes.kt tạo 4 công thức riêng, sau đó ghép 41 công thức từ VietnameseRecipes.kt. Khi tạo danh sách, SampleRecipes gán Recipe.image từ recipeSamplePhotos. Trước Phase 3.4, map chỉ có thịt kho trứng và phở bò. Bốn PNG công thức trong drawable-nodpi là ảnh tham chiếu nhỏ, đã được tháo khỏi map vì thiếu thông tin giấy phép. Các PNG này vẫn còn trong workspace. Drawable thường và assets không cung cấp thêm ảnh món đã xác minh.

Hai ảnh giữ nguyên là [Thịt kho trứng](https://commons.wikimedia.org/wiki/File:Caramelized_Pork_and_Eggs.jpg) của Kingofthepings và [Phở bò](https://commons.wikimedia.org/wiki/File:Ph%E1%BB%9F_b%C3%B2,_C%E1%BA%A7u_Gi%E1%BA%A5y,_H%C3%A0_N%E1%BB%99i.jpg) của Codename5281, cùng CC BY-SA 3.0. Ảnh mới là minh họa tổng hợp tạo riêng cho CookMate bằng ImageGen, được kiểm tra theo nội dung từng món và ghi nguồn trong sample-photo-credits.tsv. Không gán giấy phép Creative Commons cho ảnh tổng hợp.

## Tích hợp

- RecipeImage dùng URI cục bộ, ảnh thumbnailUrl HTTPS khi tải được, drawable mẫu rồi placeholder. URL lỗi hoặc ảnh vượt giới hạn rơi về nguồn dự phòng. Loader chạy ngoài UI thread, giới hạn 5 MiB mỗi ảnh, có timeout và cache bộ nhớ.
- RecipeCard, chi tiết/xem trước/hướng dẫn nấu và gợi ý Tủ lạnh dùng chung RecipeImage. Ảnh dùng Crop, giữ tỷ lệ và góc bo. Công thức cá nhân thiếu ảnh tiếp tục có placeholder.
- Android khai báo quyền Internet để đọc URL ảnh khi có dữ liệu đồng bộ. Chưa kết nối API, không thêm dependency.

## Tệp

- SamplePhotoResources.kt, RecipeComponents.kt, RemoteRecipePhoto.kt, SamplePhotoCredits.kt, AndroidManifest.xml, RecipeImagesTest.kt.
- drawable-nodpi/sample_recipe_*.webp, assets/sample-photo-credits.tsv và android/SAMPLE_PHOTO_INVENTORY.md.
- Tài liệu tiến độ, báo cáo và checkpoint cùng ảnh nghiệm thu nếu có.

## Số lượng và dung lượng

| Chỉ số | Kết quả |
| --- | --- |
| Tổng công thức mẫu | 45 |
| Ảnh đã liên kết trước đợt này | 2 |
| Bổ sung | 43 WebP |
| Công thức mẫu còn thiếu ảnh | 0 |
| Ảnh bổ sung | 2.048.028 byte |
| Ảnh đang liên kết | 2.103.844 byte |
| Kích thước minh họa mới | 42 ảnh 412 × 412 và 1 ảnh 800 × 800 |

Các ảnh 412 px giữ độ phân giải gốc sau khi cắt ô, tránh nội suy lên 640 px. Ảnh 800 px được tạo riêng cho Mì trộn rau củ sau khi loại ảnh có chi tiết không khớp nguyên liệu.

## Kiểm thử

- assembleDebug và testDebugUnitTest offline thành công, 27/27 test đạt. Hai test mới xác nhận đủ 45 drawable riêng và kiểm tra URL HTTPS.
- APK debug tại android/app/build/outputs/apk/debug/app-debug.apk.
- Emulator 360 dp với Wi‑Fi và dữ liệu di động tắt xác nhận ảnh Trang chủ/Đề xuất, Món Việt phổ biến, Món dễ nấu và Chi tiết. Đã xem ảnh chụp để kiểm tra món đúng, không kéo giãn và vẫn có bo góc.
- Ảnh kiểm thử trong [screenshots/phase-3-4](screenshots/phase-3-4/).
- Bản nháp không ảnh vẫn hiển thị placeholder ở màn Xem trước khi offline.

- Tìm kiếm Đậu hũ và danh sách Món yêu thích đều hiển thị ảnh công thức trên emulator.
- Gợi ý từ Tủ lạnh hiển thị ảnh Đậu hũ sốt cà chua, Canh chua cá lóc và Bún tôm cà chua sau khi chọn Cà chua. Công thức của tôi dùng chung RecipeGrid/RecipeImage theo kiểm tra mã; chưa lưu bản nháp và mở lại từ danh sách này trong đợt test. Tải thumbnail từ URL đồng bộ thật chưa kiểm tra vì dữ liệu mẫu dùng drawable.

## Bàn giao

Nhánh feature/ui-food-screen tại HEAD 78b59b4. git diff --check đạt. Git status và diff staged/unstaged của Backend không có thay đổi. AI Assistant và dự án AI Python giữ nguyên. Các tệp và ảnh staged từ trước được giữ lại. Chờ nghiệm thu Phase 3.4.
