# Cấu hình Render để nhóm dùng sau

Từ repository Food-Social-App, chọn Blueprint path `ai/render-demo.yaml` cho **Web Service Free**. Blueprint đã đặt `rootDir: ai`, một worker và readiness `/health`. Bản `ai/render.yaml` giữ phương án Private Service làm tham chiếu và có thể phát sinh phí. Chỉ dùng một Blueprint khi quyết định triển khai.

Sau khi quyền chia sẻ được xác minh, đưa ZIP vào kho artifact riêng, cấp URL ký HTTPS cho lượt build và đặt `COOKMATE_ARTIFACT_URL`, `COOKMATE_ARTIFACT_SHA256` trong Render. Demo cần `COOKMATE_FIREBASE_PROJECT`. Private Service tham chiếu dùng `COOKMATE_SERVICE_TOKEN` giữa các dịch vụ. APK chỉ dùng Firebase ID token trong luồng Demo. URL AI, nếu được cấp sau, là base URL HTTPS của service; xem [hợp đồng Demo](AI_DEMO_API_CONTRACT.md).

Hướng dẫn này được bàn giao ở trạng thái chuẩn bị. Xác minh Firebase thật, quyền artifact và thử Render nằm ở lượt triển khai sau.
