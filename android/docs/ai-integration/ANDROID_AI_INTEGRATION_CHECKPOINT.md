# Checkpoint Phase AI.4

Cập nhật timeout Android 17. Đã tái hiện SYN-SENT và phân lập theo UID. Sửa quyền ACCESS_LOCAL_NETWORK tại Debug và màn AI. HTTP 3/3 trả 200 từ host. Build Debug và 32/32 unit test đạt. Emulator-5554 API 37 kiểm hộp thoại, quyền granted, 3 HTTP 200 và phản hồi thật trong UI. Câu Xin chào đúng dấu đã kiểm qua HTTP host. [Báo cáo và lệnh local](ANDROID_AI_TIMEOUT_REPORT.md).

- Đã thay điểm cấp repository của màn hình CookMate AI và xác nhận hợp đồng với FastAPI đang chạy.
- HTTP từ máy phát triển xác minh câu tiếng Việt, nguồn, 422 và cách ly phiên. Kết quả chi tiết trong [báo cáo](ANDROID_AI_INTEGRATION_REPORT.md).
- Chờ build Debug, unit test, emulator, bằng chứng HTTP từ Android và hồi quy. Bắt đầu lại bằng việc khôi phục khả năng phân giải plugin Google Services và xác nhận ADB thấy emulator ở trạng thái `device`.
- Nhánh `feature/cookmate-ai-integration` có thay đổi trong worktree. Các tệp tham chiếu và kiểm toán đã có được giữ nguyên. Chưa commit, push hoặc merge.
