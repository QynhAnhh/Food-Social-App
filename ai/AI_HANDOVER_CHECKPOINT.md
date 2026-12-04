# Checkpoint bàn giao mã nguồn CookMate AI

Gói này gồm engine, API Debug và Demo, schema, công cụ nạp artifact, unit test và hai cấu hình Render. Các module engine/API được sao chép từ bản đã chạy. Trong bản bàn giao, cấu hình Render trỏ rootDir về `ai`, và test hồi quy dùng ID nguồn thay cho báo cáo notebook.

Đã chạy 10/10 nhóm unittest từ thư mục clone mô phỏng dạng `Food-Social-App/ai` trên Python 3.12.7, với ZIP runtime đã được cấp nội bộ chỉ cho phép thử. Engine tải artifact trong 7,49 giây. Test demo dùng bộ xác minh Firebase thay thế. TestClient dùng httpx 0.27.0 và các phụ thuộc từ bản sao tạm ở môi trường kiểm thử. Kết quả không chứng nhận Firebase thật hoặc Render.

Gói GitHub chứa mã và tài liệu. Gói ZIP và mọi dữ liệu/mô hình cần inference được bàn giao qua kênh riêng sau khi quyền chia sẻ được xác minh. Xem [README](README.md).
