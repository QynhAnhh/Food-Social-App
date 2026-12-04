# Bàn giao triển khai CookMate AI

## Môi trường phát triển

Chạy FastAPI từ `D:\python\CookmateAI` bằng `.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8000 --workers 1`. Xác nhận `GET http://127.0.0.1:8000/health` có `ready=true`. Build `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` từ thư mục Android, cài APK Debug và mở CookMate AI từ Home. Emulator dùng `http://10.0.2.2:8000`. Đối chiếu nội dung câu trả lời với HTTP và ghi ảnh tại `screenshots/`.

## Phương án production cần thống nhất với nhóm Backend

- Android gọi một endpoint HTTPS trên Backend chính theo luồng Firebase hiện có. Backend xác thực token, kiểm tra quyền sở hữu hội thoại, giới hạn theo tài khoản và chỉ chuyển câu hỏi cùng ID phiên không định danh đến AI.
- Đặt FastAPI trên mạng nội bộ. Cấu hình URL và thông tin xác thực dịch vụ trên Backend. Thống nhất timeout và xử lý 429, 503, 504 giữa Android, Backend và AI. Giới hạn phiên RAM 32 và cách phục hồi sau restart cần được xác nhận trước khi triển khai.
- Chốt URL HTTPS, chính sách dữ liệu và quyền phân phối artifact tiếng Việt, tải dự kiến và cách giám sát mã lỗi, độ trễ. Bản Release hiện chưa có đích AI.
