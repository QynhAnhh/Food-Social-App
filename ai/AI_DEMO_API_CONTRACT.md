# Hợp đồng CookMate AI Demo cho Android Release

- Base URL `https://<service>.onrender.com`. Android hiện nối `/api/v1/chat`; tránh cấu hình lặp hậu tố.
- `GET /health` không cần token. HTTP 200 với `ready:true` mới cho gửi Chat. Cold start có thể trả HTML hoặc lỗi gateway trước khi ứng dụng bắt đầu nghe cổng.
- `POST /api/v1/chat` gửi JSON UTF-8 và header `Authorization: Bearer <Firebase ID token>`. Lấy token động từ Firebase SDK của người đang đăng nhập. APK không chứa Service Token, khóa ký hay credentials. Dịch vụ kiểm chữ ký và thời hạn bằng Google Auth, audience và issuer theo project, cùng subject và thời điểm xác thực. Cert công khai được cache. Thiết kế này kiểm token theo thời hạn; kiểm thu hồi sớm chưa thuộc phạm vi bản demo. [Firebase Verify ID Tokens](https://firebase.google.com/docs/auth/admin/verify-id-tokens) · [Google Auth](https://google-auth.readthedocs.io/en/latest/reference/google.oauth2.id_token.html)

```json
{"message":"Tôi có trứng và cà chua thì nấu món gì?"}
```

Gửi thêm `session_id` nhận từ lượt trước khi tiếp tục một cuộc hội thoại của cùng tài khoản. Bỏ ID khi mở cuộc mới, đăng xuất hoặc đổi tài khoản. Body phản hồi 200 giữ các trường hiện tại trong [hợp đồng gốc](AI_API_CONTRACT.md), gồm `answer`, `session_id`, `status`, `sources` và metadata.

| HTTP | Hành vi client |
|---|---|
| 401 | Làm mới Firebase token, thử lại tối đa một lần; nếu tiếp tục lỗi, yêu cầu đăng nhập |
| 404 `session_not_found` | Bỏ ID lưu cục bộ, vì phiên không còn hoặc không thuộc tài khoản |
| 422 | Thông báo kiểm tra đầu vào 1–700 ký tự |
| 429 | Đang bận hoặc chạm hạn mức; tôn trọng `Retry-After` nếu có |
| 503/502, timeout hoặc nội dung chưa phải JSON | Chuyển sang “AI đang khởi động” nếu health chưa ready; nếu health đã ready thì báo dịch vụ tạm gián đoạn |
| 504 | Thông báo hết thời gian; để người dùng quyết định gửi lại |

Demo giới hạn 6 lượt/phút theo tài khoản, 30 lượt/phút toàn dịch vụ và một inference tại một thời điểm. Quota và liên kết chủ sở hữu phiên lưu trong RAM; restart sẽ xóa chúng. Dùng connect timeout khoảng 5 giây, đọc Chat khoảng 20 giây sau khi ready, và một vòng dò Health có backoff với tổng ngân sách khoảng 90 giây. Tắt log authorization/body trong Release. Các ngưỡng client là đề xuất để kiểm lại bằng thiết bị thật.

Các file Android cần phối hợp ở lượt sau gồm `android/app/build.gradle.kts` (Release AI_BASE_URL), `RemoteAiChatRepository.kt` (Firebase bearer, readiness, lỗi và timeout), và state holder của màn hình AI để hiển thị trạng thái khởi động. Không đổi URL Debug hoặc Firebase project khi nối demo.
