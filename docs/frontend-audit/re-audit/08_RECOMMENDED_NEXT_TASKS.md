# 08 · Khuyến nghị sau kiểm toán

## Cần nhóm trưởng quyết định trước khi lập phạm vi bước 3

1. **Báo cáo và nhận xét.** Duyệt ẩn hai thao tác report khỏi bản dùng dữ liệu thật, giữ nhãn demo nếu cần nghiệm thu nội bộ. Chốt dùng một Review gồm sao và comment tùy chọn hoặc yêu cầu nghiệp vụ comment độc lập và moderation. Bằng chứng ở 04/F34–F36.
2. **Xóa thông báo đã đọc.** Ưu tiên bỏ tác vụ xóa khỏi inbox đồng bộ nếu chưa có nghiệp vụ. Nếu chỉ muốn dọn màn thiết bị, đổi UX thành ẩn cục bộ và duyệt quy tắc lưu. Xem F68.
3. **Dữ liệu kcal và độ khó.** Giữ số liệu demo có nguồn xác định, ẩn trên dữ liệu thật thiếu trường. Chốt độ khó do tác giả khai báo hay logic Android, và nguồn dữ liệu dinh dưỡng trước khi hiển thị. Xem F26/F27.
4. **Hợp đồng bộ lọc và công thức.** Chốt Cũ nhất, tìm đa trường kết hợp lọc, mặc định dị ứng và độ ưu tiên preset, độ nhạy dấu, giới hạn hiển thị theo status. Chốt luồng tạo món từ ID/định lượng chuẩn và nơi cấp URL ảnh món/bước. Xem F12/F17/F18/F21/F38 và phần rủi ro status trong 01.
5. **Tủ lạnh và Đi chợ.** Quyết định nguyên liệu tự đặt tên chỉ local hay đồng bộ. Chốt cho đổi nguyên liệu, đơn vị chuẩn, timezone của hạn dùng, gợi ý subset, và nút thêm từ món là thêm tất cả hay chỉ phần thiếu. Xem F37/F45/F46/F49/F53.
6. **Phạm vi tài khoản và dữ liệu.** Khách chỉ đọc P/O hay có lưu local riêng. Chốt hồ sơ công khai, danh sách công thức của tôi đầy đủ, theo dõi, và các phần có thể hoãn như Remote Config quản trị hoặc Cooksnap. Backend hiện có nhiều quyền ghi T.

## Trình tự đề xuất sau khi có phê duyệt

| Ưu tiên | Tác vụ | Điều kiện đầu vào |
| --- | --- | --- |
| P0 | Xác minh lại ref develop mới nhất và hợp đồng áp dụng. Chạy contract test đúng router, trạng thái công khai, scope/quyền và pagination trong môi trường được cấp riêng | Có quyền cập nhật ref hoặc Backend xác nhận commit, cấu hình test và dữ liệu dự kiến. |
| P0 | Xác nhận phương án C cùng các lệch E, chốt danh sách giữ local và ẩn ở bản tích hợp | Nhóm trưởng duyệt 04, xác nhận moderation và dữ liệu công thức. |
| P1 | Định biên xác thực và catalog chuẩn trước luồng đọc | Chốt token, ID, envelope lỗi, category/diet/allergen và fixture không lộ sang môi trường thật. |
| P1 | Thiết kế tích hợp tìm/lọc và preset, cùng gợi ý/đề xuất dựa trên hợp đồng | Quyết định order, quyền, mặc định và biến thể được giữ. |
| P2 | Bổ sung UI tác vụ Backend còn thiếu theo phạm vi: sửa/xóa công thức, preset, Đi chợ, hồ sơ/quan hệ hoặc review/Cooksnap | Phân thứ tự từ 05. Hạ tầng FCM/Remote Config cần giao việc riêng. |

Giữ Splash, Onboarding, nháp/xem trước, timer, Photo Picker, tìm nội bộ, chữ lớn và điều hướng. Giữ quyết định đã gỡ Nhật ký và hai hàng Home. Dọn hai route danh mục không có lối vào chỉ khi nhóm trưởng xác nhận không còn cần màn danh mục riêng. Các bước trên là đề xuất, chưa thực hiện.

