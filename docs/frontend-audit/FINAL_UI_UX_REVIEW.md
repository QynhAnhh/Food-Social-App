# CookMate · UI Quality Review Phase 3.10

Đã mở trực tiếp trangcanhan.png, theodoi.png, home.png, recipe-detail.png, recipe-detail2.png, smart-fridge.png trước khi sửa.

| Tham chiếu | Đối chiếu và thay đổi |
| --- | --- |
| trangcanhan.png | Giữ avatar tròn giữa, phân cấp tên và nickname, ba cột thống kê, CTA và dòng Hồ sơ. Lưới hai cột nằm sau tiêu đề Công thức. Dữ liệu tài khoản quyết định nội dung và trạng thái rỗng. |
| theodoi.png và home.png | Giữ màu mint cho lưới Follow, ảnh món vuông, avatar và tác giả nhỏ. Hai tab cân đối. Đề xuất giữ các nhóm cuộn ngang, ưu tiên ảnh món thay vì hình trang trí mới. |
| recipe-detail.png và recipe-detail2.png | Giữ ảnh lớn, tên món và nhóm thông tin. Bảng hai cột thẳng hàng, tên ưu tiên chiều rộng. Màn hoàn thành phân cấp Filled, Outlined, Text. Bỏ kcal theo yêu cầu mới. |
| smart-fridge.png | Giữ banner, tìm kiếm và lưới hai cột. Thẻ chữ giữ shape medium, phần trạng thái và màu chọn, bỏ vùng 54 dp dành cho ảnh. |
| Dị ứng, bộ lọc và cửa vào khách | Dùng hệ thống Material 3 đang có. Dị ứng có hướng dẫn, số lượng và CTA cố định. Preset có tên đậm và trạng thái rõ. Cửa vào khách dùng logo và nhóm hành động theo thứ bậc. |

Ảnh trước chỉnh sửa có trong screenshots/phase-3-7, screenshots/phase-3-8 và screenshots/phase-3-9. Ảnh Phase 3.10 lưu dưới screenshots/phase-3-10.

## Vòng kiểm tra trên emulator

- [Trang chủ trước vòng sửa](screenshots/phase-3-10/home-before-review.png): nút AI nổi che vùng chạm gần mép dưới của thẻ và nút xem thêm. Đặt nút AI trong hàng chào có vùng chạm 48 dp và bỏ khoảng dành riêng cho nút nổi ở cuối danh sách.
- [Trang cá nhân trước vòng sửa](screenshots/phase-3-10/profile-before-review.png): toolbar và lưới bị đặt chung một Row, làm tiêu đề dồn thành từng chữ. Đã tách toolbar và cho lưới chiếm phần chiều cao còn lại.
- [Tủ lạnh](screenshots/phase-3-10/fridge-360.png): sau khi cuộn, ba hàng thẻ chữ nhìn được trên cùng màn hình. Nền, hình khối và trạng thái giữ rõ, không còn chỗ trống cho ảnh.
- [Tiện ích](screenshots/phase-3-10/utilities-360.png), [Hồ sơ](screenshots/phase-3-10/management-360.png) và [Dị ứng](screenshots/phase-3-10/allergies-360.png): đã xem trên emulator. Nhãn điều hướng, mục quản lý, số lượng và CTA lưu rõ.

- Đã mở thêm design-reference.png, public_profile_reference.png và smart-fridge2–5.png. Ảnh mới xác nhận hướng thẻ chữ 2 cột và preset riêng. Khác mẫu ở việc giữ banner và hai nút chức năng Tủ lạnh đang dùng, cùng cấu trúc Material 3 của preset.
- [Trang chủ 360 dp](screenshots/phase-3-10/home-360.png), [Đang theo dõi](screenshots/phase-3-10/following-360.png) và [Trang chủ 320 dp](screenshots/phase-3-10/home-320.png): nút AI ở hàng chào và không phủ nút yêu thích. Ở 320 dp ô tìm kiếm xuống hai dòng, hàng thẻ vẫn cuộn ngang.
- [Trang cá nhân 360 dp](screenshots/phase-3-10/profile-360.png) và [320 dp](screenshots/phase-3-10/profile-320.png): toolbar đọc trên một hàng, thống kê ba cột và CTA đúng thứ bậc. Danh sách có thể cuộn dưới phần thông tin ở 320 dp. Avatar xanh trơn là ảnh đã lưu của tài khoản QA trên thiết bị.
- [Chi tiết món](screenshots/phase-3-10/recipe-360.png), [Hoàn thành nấu](screenshots/phase-3-10/cooking-complete-360.png) và [Bản nháp](screenshots/phase-3-10/draft-360.png): ảnh món co đúng tỷ lệ, CTA hoàn thành phân biệt về hình thức, nháp có biểu tượng khóa.
- [Cá nhân khi là khách](screenshots/phase-3-10/guest-profile-360.png) có logo, tiêu đề, CTA và lối về Trang chủ. [Yêu cầu đăng nhập](screenshots/phase-3-10/guest-guard-360.png) dùng một dialog chung.
- [Bộ lọc cá nhân](screenshots/phase-3-10/preset-360.png): đã tạo preset thử nghiệm, cuộn để xem đầy đủ tên xanh đậm, trạng thái, Sửa/Xóa và hai nút cuối cố định. Khác mẫu ở nền sheet và viền card theo theme.


## Phase 3.11 · Thẻ công thức và đánh giá

Đã mở ba ảnh recipe-card-layout-error.png, recipe-review-reference.png và design-reference.png. Ảnh thẻ xác định các hàng cần căn theo nhau gồm ảnh, tiêu đề, tác giả, đánh giá và thao tác. Ảnh review định hướng sao vàng, ô nhận xét đa dòng, thumbnail vuông và CTA xanh. Ảnh design-reference cung cấp bối cảnh giữ lại thẻ chữ nguyên liệu và bộ lọc đã lưu từ Phase 3.10.

[Trang chủ 411 dp](screenshots/phase-3-11/home-411.png) cho thấy các thẻ cùng hàng căn đúng, tên có vùng hai dòng và món chưa đánh giá có sao vàng. So với [Phase 3.10](screenshots/phase-3-10/home-360.png), hàng độ khó đã được thay bằng bố cục rating/thời gian nhất quán. Review emulator vòng đầu cho thấy khi chỉ có một ảnh, preview bị kéo quá rộng. Đã sửa thumbnail vuông cỡ cố định trong form và danh sách, vẫn giữ dialog xem lớn.

Đã build lại, xem trực tiếp [form có thumbnail](screenshots/phase-3-11/review-preview-411.png) và [review đã lưu](screenshots/phase-3-11/review-card-411.png). Ảnh form 76 dp và ảnh card 64 dp, CTA xanh, vị trí thêm/bỏ ảnh theo hàng riêng để giữ vùng chạm. Có thể phóng to qua dialog. [Trang chủ 320 dp](screenshots/phase-3-11/home-320.png) và [Bộ lọc 320 dp](screenshots/phase-3-11/filter-320.png) giữ các nút trong viewport. Nửa thẻ tiếp theo ở mép danh sách ngang là điểm bắt đầu cuộn.

Phiên khôi phục đã xem trực tiếp [thẻ công thức mới và thẻ có ảnh cạnh nhau ở 360 dp](screenshots/phase-3-11/new-unrated-card.png). Hai thẻ cùng chiều cao, vị trí avatar, sao, thời gian và yêu thích thẳng hàng. Tên dài chiếm hai dòng, placeholder giữ đúng khung ảnh.
