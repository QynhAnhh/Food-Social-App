# Bàn giao triển khai CookMate AI

## Môi trường phát triển

Chạy FastAPI từ `D:\python\CookmateAI` bằng `.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8000 --workers 1`. Xác nhận `GET http://127.0.0.1:8000/health` có `ready=true`. Build `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` từ thư mục Android, cài APK Debug và mở CookMate AI từ Home. Emulator dùng `http://10.0.2.2:8000`. Đối chiếu nội dung câu trả lời với HTTP và ghi ảnh tại `screenshots/`.

## Phương án production cần thống nhất với nhóm Backend

- Android gọi một endpoint HTTPS trên Backend chính theo luồng Firebase hiện có. Backend xác thực token, kiểm tra quyền sở hữu hội thoại, giới hạn theo tài khoản và chỉ chuyển câu hỏi cùng ID phiên không định danh đến AI.
- Đặt FastAPI trên mạng nội bộ. Cấu hình URL và thông tin xác thực dịch vụ trên Backend. Thống nhất timeout và xử lý 429, 503, 504 giữa Android, Backend và AI. Giới hạn phiên RAM 32 và cách phục hồi sau restart cần được xác nhận trước khi triển khai.
- Chốt URL HTTPS, chính sách dữ liệu và quyền phân phối artifact tiếng Việt, tải dự kiến và cách giám sát mã lỗi, độ trễ.

## Cấu hình hiện tại cho bản Release (luồng Demo)

- **URL AI** được đọc theo thứ tự: `-PCOOKMATE_AI_BASE_URL=...` → `COOKMATE_AI_BASE_URL` trong `android/local.properties` → mặc định.
  - Debug mặc định: `http://10.0.2.2:8000` (FastAPI chạy local, `app.main:app`).
  - Release mặc định: `https://cookmate-ai-demo.onrender.com` (Render Web Service Free, `app.demo:app`, Blueprint `ai/render-demo.yaml`).
- **Xác thực:** `RemoteAiChatRepository` gửi `Authorization: Bearer <Firebase ID Token>` lấy từ `FirebaseAuthManager.getFreshIdToken()`. Khi server trả 401, app làm mới token và thử lại đúng 1 lần; người chưa đăng nhập nhận thông báo cần đăng nhập Google.
- **Render (`cookmate-ai-demo`):** `COOKMATE_FIREBASE_PROJECT=food-social-app-e4c50` đã đặt sẵn trong Blueprint; cần bổ sung `COOKMATE_ARTIFACT_URL` và `COOKMATE_ARTIFACT_SHA256` trước khi build. Nếu đổi tên service, cập nhật lại `COOKMATE_AI_BASE_URL` khi build APK.
- Phương án Backend proxy ở trên vẫn là hướng dài hạn khi cần giới hạn theo tài khoản và lưu phiên bền vững.
