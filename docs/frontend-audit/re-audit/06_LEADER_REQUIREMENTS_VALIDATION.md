# 06 · Xác minh yêu cầu nhóm trưởng

“Có” dưới đây nghĩa là hành vi có mã Android trong worktree. Lượt này đọc mã nguồn, không chạy emulator. Bằng chứng smoke test trước đây vẫn nằm trong báo cáo cũ. Hợp đồng được kiểm theo ref Backend trong 01.

| Yêu cầu | Trạng thái Android | Trạng thái Backend và quyết định |
| --- | --- | --- |
| Dị ứng thực phẩm | Có switch đầu bảng lọc, tóm tắt, đường vào hồ sơ, quay lại qua back stack. Match ID trước, fallback tên khi thiếu ID. F17/F61/F62 | B06/B07/B16 có. Android mặc định bật khi có dị ứng, Backend mặc định false nếu bỏ query và preset. Gửi boolean tường minh. |
| Danh mục động GET /categories | Có lựa chọn đúng ba nhóm và Tất cả. Chưa lấy động tại thời điểm chạy, enum mẫu F13/F24 | B10 đã gắn và truy vấn Prisma. Seed có ba nhóm ở schema dữ liệu, ID mẫu không thay ID response. |
| Chế độ ăn GET /dietary-regimes | Có nhiều chip, bỏ hết tương đương tất cả, match OR. Chưa lấy động, enum mẫu F14 | B11 và B16 hỗ trợ. `dietaryTags.some + in` là OR. |
| Thời gian nấu tối đa | Có 15/30/60 và nhập phút nguyên dương, lỗi chặn áp dụng. F15 | B16 dùng `lte`; khi map chuỗi custom chỉ gửi số hợp lệ. |
| Điểm tối thiểu | Có tất cả/3/4/4,5 và bỏ món chưa có đánh giá khi đặt ngưỡng. F16 | B16 dùng `gte`, cần bảo toàn phân biệt chưa đánh giá qua ratingCount. |
| Sắp xếp | Có bốn kiểu và dữ liệu được sắp thật tại client. F18 | B16/B30 có ba kiểu. Cũ nhất chưa nối ở browse/preset. Helper có sortDirection không làm phát sinh endpoint. |
| Bộ lọc cá nhân | Có lưu tên, liệt kê, khôi phục, giới hạn 60 ký tự trong UI và SharedPreferences. F19/F20 | B29/B30 có. Sửa/xóa preset là nghiệp vụ Backend thiếu UI, không thuộc phạm vi yêu cầu lưu/chọn ban đầu. |
| Bộ lọc mặc định | Có một mặc định, tắt tạm và giữ preset, phân biệt nháp và áp dụng. F21–F23 | B30/B32/B16 có. Backend lấy mặc định tự động cho request, các query override. Android ưu tiên applied cục bộ. Chốt chính sách lần mở mới. |
| Home tìm công thức/người dùng | Có ba tab, debounce, xóa truy vấn, mở món/hồ sơ công khai, bộ lọc không tác động kết quả người. F09–F12/F63 | B15 tìm hai nhóm và thành phần. Tìm đa trường + toàn bộ lọc chưa có một query thống nhất. Các xử lý lỗi thật/phiên mạng chưa được nối. |
| Tủ lạnh chỉ tìm nguyên liệu | Có danh mục, tồn kho và ô tên trong editor, không có kết quả user/recipe trong ô tìm; gợi ý món là luồng riêng. F42–F49 | B12/B15 cung cấp catalog. Tồn kho lọc tại client sau B24. Đơn vị/date/raw name và gợi ý subset có lệch như 04. |
| Đánh giá 1–5 sao | Có trung bình, số lượt, gửi/cập nhật và gate khách. F32/F33 | B46–B49 có, một review mỗi user/món, update theo reviewId. Android chưa ghi server. |
| Nhận xét công thức | Có danh sách, gửi nội dung khác rỗng, avatar/tên/thời gian. Android cho nhận xét riêng. F34 | Backend có comment trong review với sao bắt buộc và một review mỗi user/món. Chưa tương thích nghiệp vụ gửi nhiều nhận xét độc lập. |
| Báo cáo công thức | Có dialog/lý do/ghi chú và xử lý chỉ trong phiên. F35 | Chưa có route/model nhận báo cáo. |
| Báo cáo nhận xét | Có menu cho nhận xét người khác và ghi đúng ID local. F36 | Chưa có route/model report hoặc ID comment server độc lập. |
| Bỏ Nhật ký | Hoàn thành tại worktree. Route/model/screen và state chuyên dụng đã gỡ, thông báo không còn mục Nhật ký | Không có nghiệp vụ tương ứng trong mount/routes/schema đã đọc. |
| Avatar từ thiết bị | Có Photo Picker, hủy/validation 5 MiB, preview tròn, lưu tệp app-private cùng profile. F58–F60 | Thao tác picker là Android. B08 có multipart avatar cho trường hợp đồng bộ, chưa nối theo yêu cầu giữ local. |
| Bỏ hai hàng danh mục và Mở Tủ lạnh ở Home | Hoàn thành. Search/Lọc, phần công thức và Bottom Navigation còn trong HomeScreen/AppNavHost | Quyết định UI. `categories` và `category-recipes` còn đăng ký nhưng chuỗi không còn lối từ Home, xem 02. |

**Kết luận.** Android đã xây dựng các điểm vào/cách xử lý local của đợt phản hồi. Lấy dữ liệu danh mục và chế độ ăn động vẫn chờ tích hợp, nhận xét độc lập và Cũ nhất còn lệch nghiệp vụ, hai báo cáo chưa có Backend. Các khác biệt bổ sung và quyết định trước bước 3 ở 04/08.

