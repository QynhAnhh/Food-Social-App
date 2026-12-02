# Kiểm kê và thay đổi UI/UX

| Khu vực | Trước | Sau |
| --- | --- | --- |
| Toàn ứng dụng | Theme cũ dùng xanh neon/mint, kem và đỏ theo từng màn | 26 route hiện hữu dùng chung theme mới. Route dị ứng bổ sung cũng dùng theme này |
| Thanh điều hướng | Icon Canvas 22 dp, dấu cộng trên nền vuông bo góc, label có thể hai dòng | Home, Kitchen, Add, ShoppingCart, Person dạng Rounded; CTA tròn, dấu cộng trắng 24 dp. Các mục còn lại dùng pill xanh nhạt, nhãn active semibold |
| Đi chợ | Mục Tiện ích với icon lưới và thẻ chữ | Đổi nhãn thành Đi chợ, icon giỏ hàng. Danh sách mua sắm xếp trước nhật ký; giữ cả hai điểm vào |
| Splash, onboarding, login | Nền kem/mint, nút neon, chữ thương hiệu đỏ | Surface trắng và primary; artwork và logo Google giữ nguyên; login ghi rõ mô phỏng |
| Home, danh mục, search, category-results, home-section và favorites | Thành phần dùng chung, một số icon chữ | Hưởng typography/theme mới, header nút icon, favorite Rounded, card và rỗng chung. Search áp dụng shape input 12 dp |
| Chi tiết, hướng dẫn, nhật ký | Nền hoặc nút xanh bão hòa và cam cục bộ | Primary, container xanh nhạt, surface trung tính và accent tertiary. Giữ tương tác nấu, ghi nhật ký và mua sắm |
| Tủ lạnh, quản lý, gợi ý | Màu xanh ngọc và nền tile xám đặt trực tiếp | Theme primary và surfaceContainer; chip chọn có primaryContainer. Form nguyên liệu dùng shape input mới |
| Tạo, xem trước, món của tôi và danh sách mua sắm | Form với bo góc mặc định và thẻ theo từng màn | Form 12 dp, dùng nút chung, card và header theo theme. Dữ liệu mẫu và thao tác được giữ |
| Hồ sơ, chỉnh sửa, nickname, cài đặt, thông báo | Tên hiển thị cục bộ và avatar mẫu; màn chưa thống nhất | Form nickname/họ tên/bio; avatar có xem trước ảnh thiết bị; hồ sơ có mục Dị ứng thực phẩm; cài đặt/thông báo cùng kế thừa theme |

## Quét màu và icon

Loại bỏ các hex ngoài theme tại thanh điều hướng, tủ lạnh, chi tiết, hướng dẫn và nhật ký. Thay các màu thương hiệu cũ trong theme và các tham chiếu SplashCream, LoginCream, OnboardingMint, OnboardingGreen, BrandRed bằng token Material 3. Favorite, quay lại và nav dùng icon Rounded. Emoji của bộ avatar mẫu và tài nguyên có thương hiệu tiếp tục là nội dung mẫu.

Giữ những điểm vào, dữ liệu và luồng cũ. Các màn ngoài tài khoản được chuẩn hóa trực tiếp hoặc thông qua theme và component dùng chung. Inventory được đối chiếu bằng route ở `AppNavHost.kt`, không tính lại coverage chỉ dựa trên thay đổi thẩm mỹ.
