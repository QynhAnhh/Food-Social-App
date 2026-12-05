# Design system CookMate

`android/app/src/main/java/com/foodsocial/app/ui/theme/` định nghĩa Material 3 cho mọi route. `MainActivity.kt` áp dụng một Light ColorScheme cố định.

| Token | Giá trị | Sử dụng |
| --- | --- | --- |
| primary / onPrimary | #146C43 / #FFFFFF | CTA, icon và label đang chọn |
| primaryContainer / onPrimaryContainer | #D1F2E1 / #0A3822 | Pill điều hướng, thẻ nhấn và nội dung trên nền nhấn |
| surface / onSurface | #FFFFFF / #1F2937 | Nền trang và văn bản chính |
| onSurfaceVariant | #4B5563 | Văn bản phụ, icon và label chưa chọn |
| tertiaryContainer / onTertiaryContainer | #FFE8BA / #412900 | Nhấn ngữ cảnh khác CTA, chẳng hạn thao tác ghi nhật ký |
| error | Material 3 | Lỗi có thông báo chữ và supporting text |

Typography dùng các vai trò theo Material 3. Tựa màn dùng `headlineSmall`, tiêu đề nhóm dùng `titleMedium`, nội dung và gợi ý dùng `bodyMedium` và `bodySmall`, nhãn điều hướng dùng `labelSmall`. Mẫu spacing chính là 4, 8, 12, 16, 24 và 32 dp. Ảnh và vùng tương tác chuyên biệt có kích thước riêng.

Shape trong `ui/theme/Shape.kt`: 16 dp cho card và dialog; 12 dp cho đầu vào và nút chính dùng chung; CTA giữa 48 dp hình tròn. NavigationBarItem sử dụng pill của Material 3. Ưu tiên icon Rounded 24 dp và AutoMirrored cho mũi tên. Icon chức năng độc lập như Quay lại và Lưu món có mô tả tiếng Việt. Icon trang trí cạnh nhãn dùng nhãn làm thông tin truy cập.

Các nút `Button` và `OutlinedButton` đặt trực tiếp trong màn hình cũng lấy shape 12 dp từ `MaterialTheme.shapes.small`.

- `core/designsystem/CookMateBottomBar.kt` dùng NavigationBar và 5 NavigationBarItem. Mỗi mục dùng trọng số bố cục của Material 3. Tạo món có nền primary, dấu cộng onPrimary và nhãn phía dưới. Nhãn luôn hiện trên một dòng và dùng `labelSmall` làm cỡ tối đa. Khi ô quá hẹp, nhãn co vừa chiều rộng và vẫn cung cấp tên đầy đủ cho trình đọc màn hình.
- `core/designsystem/CookMateComponents.kt` chứa nút chính, artwork và trạng thái enabled. `RecipeComponents.kt` chứa header, placeholder, nút yêu thích, thẻ và trạng thái rỗng.
- `features/utilities/UtilitiesScreen.kt` dùng thẻ action cùng kích thước, danh sách dọc để hỗ trợ chữ lớn. Mục Đi chợ dùng giỏ hàng Rounded theo yêu cầu đầu bài. Route cũ là `utilities`.
- Logo Google và các ảnh minh họa đã có được giữ làm tài nguyên. Màu nội tại của ảnh không phải token giao diện.
