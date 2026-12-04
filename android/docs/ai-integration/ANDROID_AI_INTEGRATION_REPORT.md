# Phase AI.4 · Tích hợp CookMate AI trên Android

Nhánh `feature/cookmate-ai-integration`. Luồng CookMate AI sử dụng `RemoteAiChatRepository`. Mock nằm trong nguồn unit test. Nghiệm thu Android đang chờ build và chạy trên emulator.

## Hợp đồng và phạm vi

- FastAPI `GET /health` trả HTTP 200 với `ready=true`. OpenAPI xác nhận `POST /api/v1/chat` nhận JSON UTF-8 gồm `message` dài 1–700 ký tự sau khi trim và `session_id` tùy chọn. Android đọc `answer`, `session_id` và nhãn nguồn từ `sources`. Các trạng thái nghiệp vụ như `partial` và `insufficient_data` vẫn được hiển thị như câu trả lời.
- `app/build.gradle.kts` và `app/src/debug/` cấu hình riêng AI tại `http://10.0.2.2:8000`. Chính sách Debug cho HTTP đến host emulator đã dùng cho Backend chính và áp dụng theo host. Release để trống AI URL.
- `AppNavHost.kt` nối repository thật vào màn hình hiện tại. Các tệp trong `features/ai_assistant/` giữ giao diện, lịch sử theo tài khoản, phiên API theo từng cuộc trò chuyện và nguồn tham khảo trong tin nhắn. Ảnh vẫn chỉ xem trước trên thiết bị.
- OkHttp riêng đọc tối đa 15 giây, xử lý lỗi kết nối, 422, 429, 500, 503 và 504. Với 404 `session_not_found`, gửi lại một lần để tạo phiên mới. Android hủy HTTP khi ViewModel bị hủy hoặc cuộc trò chuyện bị xóa. Retry do người dùng bấm giữ tin nhắn đã gửi. Không đính kèm Firebase token hoặc dữ liệu tài khoản.

## Kiểm tra trực tiếp trên máy phát triển

| Câu hỏi gửi đến FastAPI | Trạng thái | Trích yếu phản hồi |
| --- | --- | --- |
| Xin chào | `ok` | Chào và giới thiệu gợi ý món, dinh dưỡng, bảo quản |
| Tôi có trứng và cà chua thì nấu món gì? | `ok` | Bánh mì sandwich trứng chiên xúc xích, cà chua nướng trứng và trứng hấp cà chua |
| Cá thu nấu với món gì? | `ok` | Cá thu chiên nước mắm tỏi ớt, chả cá thu và cá thu chiên nước mắm |
| Tôi có cà chua và hành lá | `ok` | Thịt viên sốt cà chua, cá ngừ sốt cà chua và cà chua nhồi thịt chiên |
| Hướng dẫn tôi nấu thịt kho trứng | `partial` | Liệt kê nguyên liệu của ba biến thể và báo nguồn thiếu bước nấu |
| Giải phương trình bậc hai | `out_of_scope` | Hỏi người dùng muốn tìm món hay tra nguyên liệu |
| Tìm công thức zqxjv | `insufficient_data` | Báo chưa có đủ dữ liệu và đề nghị cung cấp tên cụ thể |

Câu trắng và 701 ký tự đều trả HTTP 422. Sau câu hỏi trứng và cà chua, “Món thứ nhất cần gì?” trả `ok` trong cùng phiên và `clarify` trong phiên mới. Phiên mới nhận ID khác.

## Kiểm tra Android

- `git diff --check` đạt.
- Biên dịch riêng repository, model, history store và UI state bằng Kotlin CLI với Android SDK và dependency sẵn có thành công.
- Gradle dừng trước biên dịch tại plugin `com.google.gms.google-services:4.4.4` ở cả hai lượt chạy offline và online. Chưa có kết quả build Debug hoặc unit test Android.
- ADB server báo danh sách thiết bị trống. ADB CLI bị từ chối khi tạo `\.android`. AVD gốc bị từ chối tạo snapshot lock. AVD tạm trong workspace chưa đăng ký được với ADB.
- Còn chờ xác minh Android qua HTTP, đối chiếu response hiển thị, loading, nhấn liên tiếp, câu trắng và quá dài, lỗi khi FastAPI ngừng, retry, quay lại màn hình, phiên mới, IME, ảnh xem trước và hồi quy đăng nhập, Home, Tủ lạnh, Đi chợ, Hồ sơ.
- Sandbox chỉ cho ghi trong `android/`. Báo cáo và tiến độ được lưu tại đây. Tài liệu gốc tại thư mục cha đang chờ đồng bộ, thư mục ảnh chưa có ảnh emulator.
