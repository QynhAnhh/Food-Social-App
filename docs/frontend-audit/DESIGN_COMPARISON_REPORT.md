# Phase 3.7 + 3.8 · Đối chiếu thiết kế

Đã mở trực tiếp ba ảnh mẫu và ảnh chụp emulator lượt đầu. Giữ Material 3 và dữ liệu thật của phiên mô phỏng. Thanh tìm kiếm, logo, lọc, lời chào, FAB và Bottom Navigation được giữ theo yêu cầu, nên bố cục dọc trên emulator khác ảnh tham chiếu cắt khung.

| Màn hình | Ảnh mẫu | Ảnh emulator | Điểm tương đồng và điều chỉnh | Khác biệt |
| --- | --- | --- | --- | --- |
| Trang cá nhân | trangcanhan.png | screenshots/phase-3-7/personal-profile-360dp.png | Toolbar có Back và cài đặt, avatar tròn, thông tin giữa, thống kê ba cột, CTA xanh, Hồ sơ, hai tab. Avatar thu còn 76 dp và hàng Hồ sơ có icon. | Avatar theo hồ sơ thực tế có thể thay icon mint. ID, số món và bài đăng đọc từ dữ liệu. Phiên chưa đăng bài có trạng thái rỗng. |
| Đang theo dõi | theodoi.png | screenshots/phase-3-8/following-feed-360dp.png | Hai cột mint, ảnh vuông bo góc, tác giả với avatar nhỏ, đánh giá và thời gian. Đã thu spacing và đổi vị trí yêu thích trong thẻ để tránh FAB. | Có độ khó và danh mục theo đặc tả, tên món và tác giả theo fixture. Chỉ chứa nội dung người đã theo dõi. |
| Cộng đồng | congdong.png | screenshots/phase-3-8/community-feed-360dp.png | Một cột, avatar/tên/thời gian bên trái, follow bên phải, trạng thái, ảnh 4:3, nguyên liệu mint và mục Cách nấu. | Thời gian hiển thị theo ngày giờ phiên. Do giữ thanh Home và nav, nguyên liệu và thao tác nằm dưới vùng cuộn đầu. |

### Lượt kiểm tra bản build cuối

Đã mở trực tiếp sáu ảnh chụp emulator ở 360 dp và 320 dp. Ba bố cục giữ số cột, thứ tự nội dung và cách trình bày đã đối chiếu. Ở 320 dp, ô tìm kiếm và trạng thái dài xuống dòng, nội dung phía dưới đọc được khi cuộn. FAB AI vẫn phủ một phần ảnh hoặc dòng phụ ở mép phải của viewport Home, tùy vị trí cuộn. Các nội dung và điều khiển có thể cuộn ra khỏi vị trí FAB.

- Trang cá nhân [360 dp](screenshots/phase-3-7/personal-profile-360dp.png) · [320 dp](screenshots/phase-3-7/personal-profile-320dp.png)
- Đang theo dõi [360 dp](screenshots/phase-3-8/following-feed-360dp.png) · [320 dp](screenshots/phase-3-8/following-feed-320dp.png)
- Cộng đồng [360 dp](screenshots/phase-3-8/community-feed-360dp.png) · [320 dp](screenshots/phase-3-8/community-feed-320dp.png) · [phần cách nấu](screenshots/phase-3-8/community-feed-scroll.png)

Kết quả đối chiếu của Codex đã ghi trong bảng. Nghiệm thu thiết kế cuối thuộc người dùng.
