# Kế hoạch triển khai theo giai đoạn

Mỗi giai đoạn có thể nghiệm thu riêng. Kế hoạch dưới đây là đầu ra kiểm toán, chờ phê duyệt trước khi thiết kế hoặc viết mã.

| Giai đoạn | Ưu tiên | Phạm vi | Điều kiện nghiệm thu |
| --- | --- | --- | --- |
| 1. Phiên và hợp đồng dữ liệu | P0 | Đối chiếu route/cờ auth, mô hình phiên khách, mapping DTO, các state tải/rỗng/lỗi, đăng nhập Google và nickname, hồ sơ cá nhân | Tài khoản mới/cũ đi đúng nhánh; thông báo nickname trùng; phiên hết hạn phục hồi; quay lại từ Google; hồ sơ cập nhật nhất quán |
| 2. Hành trình công thức và tủ lạnh | P0 | Danh mục, danh sách/chi tiết, hướng dẫn, tạo công thức, từ điển nguyên liệu, CRUD tủ và gợi ý | Hành trình khám phá → chi tiết → nấu; CRUD theo quyền; dữ liệu rỗng và lỗi; kiểm thử lượng, hạn, bước, ID và retry. Xác nhận nguồn thumbnail để nghiệm thu tạo món |
| 3. Cá nhân hóa và mua sắm | P1 | Dị ứng, avatar, sửa/xóa món, favorites, tìm kiếm 3 nhóm, preset, mua sắm từ món và tick/xóa | Bộ lọc mặc định hoạt động; không làm mất nháp khi lỗi; kiểm thử số lượng trừ từ tủ, nhiều nguồn và refresh; xác nhận phạm vi My Recipes |
| 4. Cộng đồng và thông báo | P1–P2 | Feed, hồ sơ công khai, follow, review, inbox, token thiết bị, Cooksnap | Kiểm thử hai tài khoản, đọc và phân trang, quyền sửa/xóa, badge/read-all, chuyển tài khoản, quyền thông báo, upload và deep link đích không còn |
| 5. Trải nghiệm và mở rộng | P2–P3 | Cấu hình qua Remote Config khi có key được chốt, UX nguồn mua sắm, độ khó, nhật ký, khả năng quản trị | Có fallback khi offline; chọn rõ phạm vi giữ cục bộ hay hợp đồng mới. Có phê duyệt nghiệp vụ trước khi thêm màn quản trị hoặc đồng bộ nhật ký |

Trình tự kỹ thuật sau phê duyệt gồm chốt contract với nhóm Backend, tạo ViewModel/UiState theo nhóm màn, ánh xạ ID/URL/số lượng/thời gian, nối từng luồng từ điểm vào thật rồi kiểm thử contract và thiết bị. Luồng ghi cần kiểm tra lỗi validation, 401/403/404/409 khi áp dụng, chống bấm gửi hai lần và giữ dữ liệu nhập khi có thể thử lại. Không đồng bộ nháp hay dữ liệu của khách sang tài khoản cho đến khi nhóm chốt quy tắc nghiệp vụ.

Bộ kiểm thử giao diện cần bao phủ dữ liệu rỗng, mạng chậm/mất mạng, URL ảnh lỗi, nút quay lại, xoay màn hình và cỡ chữ lớn. Đối với thay đổi có API, đối chiếu trạng thái hiển thị với dữ liệu server sau tải lại. Bắt đầu từ giai đoạn 1 sau khi chủ dự án phê duyệt.
