# Giai đoạn 3 · Đánh giá sẵn sàng

Tài liệu chuẩn bị nghiệm thu theo [kế hoạch](UI_IMPLEMENTATION_PLAN.md). Phạm vi bên dưới chỉ đánh giá trạng thái hiện tại trên Android với dữ liệu mẫu. Toàn ứng dụng chưa tích hợp API thật. Hợp đồng đối chiếu chỉ đọc tại `origin/develop@c00c1c5`, xem [danh mục Backend](re-audit/01_BACKEND_FUNCTION_INVENTORY.md).

| Phạm vi | Trạng thái | Hiện có và phần còn lại |
| --- | --- | --- |
| Dị ứng | Đã hoàn thành tại Android | Màn hồ sơ khai báo và bộ lọc theo ID, có fallback tên cho mẫu thiếu ID. Mặc định bật theo hồ sơ khi thiếu lựa chọn, có hướng dẫn thiết lập, giữ giá trị tường minh. Khi tích hợp cần dùng ID server và truyền boolean hiệu lực. |
| Avatar | Hoàn thành một phần | Photo Picker, xem trước và lưu ảnh trên thiết bị đã có. Chưa có luồng đồng bộ avatar theo tài khoản qua API đã định nghĩa. |
| Sửa/xóa công thức cá nhân | Đã hoàn thành tại Android | Công thức của tôi dùng nguồn món do tài khoản mẫu tạo, sửa qua form tái sử dụng và xóa có xác nhận. Chưa đồng bộ máy chủ. |
| Yêu thích | Đã hoàn thành tại Android | Có bật/tắt và danh sách yêu thích theo state mẫu. Phạm vi đồng bộ và quyền của khách cần chốt trước khi nối backend. |
| Tìm công thức, người dùng, nguyên liệu | Đã hoàn thành tại Android | Home tìm công thức/người dùng trong tab riêng. Tủ lạnh tìm nguyên liệu theo ngữ cảnh danh mục/tồn kho. Hợp đồng tìm đa trường và duyệt có lọc khác nhau, cần kiểm tra mapping lúc tích hợp. |
| Bộ lọc cá nhân | Đã hoàn thành tại Android | Tạo, chọn, dùng một mặc định hoặc tắt dùng mặc định. Preset lưu trên thiết bị và giữ lựa chọn dị ứng tường minh. |
| Sửa/xóa bộ lọc đã lưu | Đã hoàn thành tại Android | Sửa giữ ID, xóa có xác nhận và dọn liên kết đang áp dụng. Preset lưu cục bộ. |
| Đi chợ | Hoàn thành một phần | Có danh sách, thêm thủ công hoặc phần còn thiếu từ món, cập nhật lượng/đơn vị, đánh dấu và xóa từng mục. Chưa xác minh hợp đồng nguồn nhiều công thức, làm mới từ server, lỗi đồng bộ hoặc retry từ API. |
| Xóa hàng loạt mục đã mua | Đã hoàn thành tại Android | Xóa có xác nhận, giữ mục chưa mua. |
| Quyết định sau nghiệm thu | Cần xác nhận | Xác nhận mô hình nguồn nhiều công thức, gộp và quy đổi Đi chợ. Chốt phạm vi API và quyền khi tích hợp. |

Giai đoạn 3 đã triển khai trong phạm vi cục bộ. Theo dõi kiểm thử và giới hạn trong [báo cáo](PHASE_3_REPORT.md).