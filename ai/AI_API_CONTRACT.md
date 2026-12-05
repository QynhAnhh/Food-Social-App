# Hợp đồng CookMate AI API v1

Địa chỉ máy phát triển là `http://127.0.0.1:8000`. Dùng JSON UTF-8.

## GET /health

HTTP 200 với `{"status":"ok","ready":true,"model_load_ms":9881.29}` khi artifact đã nạp. Giá trị là thời gian nạp đo được khi chạy HTTP, sẽ thay đổi mỗi lần khởi động. HTTP 503 với `status="unavailable"`, `ready=false` và thời gian khởi tạo đã thử khi artifact thiếu hoặc không hợp lệ. Không kết nối được nghĩa là chưa có dịch vụ HTTP phản hồi.

## POST /api/v1/chat

```json
{"message":"Tôi có trứng và cà chua thì nấu món gì?"}
```

`message` phải là chuỗi 1–700 ký tự sau khi bỏ khoảng trắng đầu/cuối. `session_id` tùy chọn, là chuỗi 32 ký tự hex chữ thường do API cấp. Bỏ trường này để tạo một phiên mới. Giữ ID cùng một cuộc trò chuyện cho lượt kế tiếp và bỏ ID khi bắt đầu chat mới. Phiên trong RAM mất khi tiến trình khởi động lại hoặc khi bị loại khỏi giới hạn 32 phiên.

HTTP 200 có `answer` (chuỗi), `intent` (mảng chuỗi), `sources` (mảng gồm citation, document_id, source, source_record_id, title, url), `retrieved_documents` (document_id, title, source, similarity_score có thể null), `retrieval_backend`, `generation_backend`, `response_time_ms`, `status` và `session_id`. Trạng thái nghiệp vụ gồm `ok`, `partial`, `clarify`, `insufficient_data`, `out_of_scope`, `conflict`. Thiếu công thức là một phản hồi nghiệp vụ. ID nguồn thuộc dataset AI, không dùng làm recipe ID của Backend.

| HTTP | code | Xử lý ở client |
|---|---|---|
| 404 | session_not_found | Bỏ ID phiên cũ và bắt đầu phiên mới |
| 422 | invalid_request | Kiểm tra độ dài, kiểu và JSON |
| 429 | busy | Hiển thị bận, cho người dùng thử lại |
| 500 | inference_failed | Hiển thị lỗi xử lý chung |
| 503 | not_ready | Hiển thị dịch vụ chưa sẵn sàng |
| 504 | timeout | Báo hết thời gian, tránh tự động gửi lại cùng lượt |

Các lỗi Chat dùng `{"code":"...","message":"..."}`. Một lượt inference chạy tại một thời điểm. Server đợi tối đa 10 giây; CPU có thể tiếp tục hoàn tất lượt cũ sau khi HTTP trả 504. Client nên đặt timeout đọc 15 giây cho lần thử cục bộ. Giữ session ID như thông tin truy cập phiên cục bộ; xác thực người dùng thuộc lớp Backend khi triển khai.

