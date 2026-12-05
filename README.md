# CookMate — Food Social App

CookMate là nền tảng mạng xã hội ẩm thực gồm ứng dụng Android, hệ thống REST API, trang quản trị web và dịch vụ trợ lý nấu ăn AI. Hệ thống hỗ trợ người dùng chia sẻ công thức, gợi ý món ăn từ nguyên liệu sẵn có, lập danh sách mua sắm và cá nhân hóa chế độ ăn theo hồ sơ dị ứng.

---

## Môi trường triển khai

| Thành phần | Địa chỉ | Ghi chú |
| :--- | :--- | :--- |
| Ứng dụng Android (APK) | [GitHub Releases](https://github.com/QynhAnhh/Food-Social-App/releases/latest) | Yêu cầu Android 7.0 (API 24) trở lên |
| Trang quản trị (Admin Console) | https://food-social-admin.onrender.com | React và Vite, triển khai dạng Static Site trên Render |
| Backend REST API | https://food-social-app-0el2.onrender.com/health | Node.js, Express và Prisma, triển khai trên Render |
| Dịch vụ CookMate AI | https://cookmate-ai-demo.onrender.com/health | Python và FastAPI, triển khai trên Render |

Mã QR tải bản phát hành mới nhất của ứng dụng Android:

<p align="left">
  <img src="android/CookMate-QR.png" alt="Mã QR tải ứng dụng CookMate" width="220" />
</p>

Lưu ý: Backend và dịch vụ AI sử dụng gói miễn phí của Render nên sẽ tạm ngừng sau khoảng 15 phút không có yêu cầu. Lần truy cập đầu tiên sau thời gian này có thể mất từ 30 đến 60 giây để khởi động lại.

---

## 1. Tổng quan

Dự án được xây dựng nhằm giải quyết các nhu cầu thực tế trong quá trình nấu ăn hằng ngày:

- **Gợi ý món ăn từ nguyên liệu sẵn có:** Người dùng chọn các nguyên liệu muốn sử dụng trong tủ lạnh, hệ thống đối chiếu và xếp hạng công thức theo tỷ lệ khớp nguyên liệu.
- **Lập danh sách mua sắm:** Nguyên liệu từ nhiều công thức được tự động cộng dồn theo đơn vị đo chuẩn, đồng thời lưu vết công thức nguồn của từng mục.
- **Cá nhân hóa theo hồ sơ dị ứng:** Hệ thống tự động loại trừ công thức chứa nguyên liệu gây dị ứng và cho phép lưu các tổ hợp bộ lọc thường dùng.
- **Hỗ trợ tra cứu bằng trí tuệ nhân tạo:** Dịch vụ CookMate AI trả lời câu hỏi nấu ăn bằng tiếng Việt kèm nguồn tham khảo.
- **Kiểm duyệt nội dung cộng đồng:** Hình ảnh tải lên được kiểm duyệt tự động, người dùng có thể báo cáo vi phạm và quản trị viên xử lý tập trung qua trang quản trị.

---

## 2. Chức năng chính

### 2.1. Ứng dụng Android

- **Xác thực và hồ sơ người dùng:** Đăng nhập bằng tài khoản Google thông qua Credential Manager và Firebase Authentication. Phiên đăng nhập được duy trì khi khởi động lại ứng dụng. Người dùng thiết lập nickname duy nhất, ảnh đại diện và danh sách nguyên liệu dị ứng.
- **Khám phá và tìm kiếm công thức:** Bảng tin cộng đồng và bảng tin người đang theo dõi; bộ lọc theo danh mục, chế độ ăn, thời gian nấu, điểm đánh giá và loại trừ dị ứng; lưu bộ lọc cá nhân; tìm kiếm đồng thời công thức và người dùng.
- **Quản lý công thức:** Tạo và chỉnh sửa công thức gồm nhiều bước, hỗ trợ hẹn giờ cho từng bước và tải ảnh lên Cloudinary. Công thức có ba trạng thái: công khai (`PUBLISHED`), bản nháp (`DRAFT`) và bị ẩn bởi quản trị viên (`HIDDEN`).
- **Tủ lạnh thông minh:** Quản lý nguyên liệu tồn kho và hạn sử dụng, chọn nguyên liệu cần dùng để nhận gợi ý món ăn. Người dùng có thể đề xuất nguyên liệu mới và sử dụng ngay mà không cần chờ phê duyệt.
- **Danh sách mua sắm:** Thêm nguyên liệu từ công thức hoặc tủ lạnh, tự động gộp khối lượng theo đơn vị và hiển thị công thức nguồn.
- **Tương tác cộng đồng:** Theo dõi người dùng, xem danh sách người theo dõi và đang theo dõi, lưu công thức yêu thích (đồng bộ qua Firebase Realtime Database), chấm điểm từ 1 đến 5 sao, bình luận kèm tối đa 3 ảnh và báo cáo vi phạm.
- **Trợ lý CookMate AI:** Trò chuyện bằng tiếng Việt ngay trong ứng dụng, xác thực bằng Firebase ID Token và lưu lịch sử hội thoại trên thiết bị.
- **Thông báo và giám sát:** Thông báo đẩy qua Firebase Cloud Messaging; tích hợp Remote Config, Analytics, Crashlytics và Performance Monitoring.

### 2.2. Trang quản trị (Admin Console)

- Đăng nhập bằng tài khoản Google; chỉ tài khoản có vai trò `ADMIN` hoặc thuộc danh sách `ADMIN_EMAILS` được phép truy cập.
- **Quản lý dữ liệu danh mục:** Thêm, sửa, ẩn, hiện và xóa danh mục món ăn, chế độ ăn và từ điển nguyên liệu.
- **Duyệt nguyên liệu:** Kiểm tra, chuẩn hóa và phê duyệt nguyên liệu do người dùng đóng góp.
- **Xử lý báo cáo vi phạm:** Ẩn công thức, xóa bình luận (đồng thời cập nhật lại điểm đánh giá của công thức) hoặc bác bỏ báo cáo. Mỗi cặp người báo cáo và đối tượng bị báo cáo chỉ hiển thị lần báo cáo gần nhất.

### 2.3. Dịch vụ CookMate AI

- Bộ máy truy xuất thông tin sử dụng TF-IDF ở mức ký tự và mức từ kết hợp độ tương đồng cosine, trả lời câu hỏi nấu ăn tiếng Việt kèm trích dẫn nguồn.
- Hỗ trợ xác thực Firebase ID Token ở môi trường triển khai và quản lý phiên hội thoại thông qua `session_id`.

---

## 3. Kiến trúc hệ thống

```mermaid
flowchart TD
    subgraph Clients [Ứng dụng phía người dùng]
        Android[Ứng dụng Android<br/>Kotlin, Jetpack Compose, OkHttp]
        Admin[Trang quản trị<br/>React 18, Vite, Tailwind CSS]
    end

    subgraph Services [Dịch vụ phía máy chủ - Render]
        API[Backend REST API<br/>Node.js, Express, TypeScript, Prisma]
        AI[CookMate AI<br/>Python 3.12, FastAPI, TF-IDF]
    end

    subgraph Infra [Cơ sở dữ liệu và dịch vụ đám mây]
        PG[(PostgreSQL)]
        CLD[Cloudinary<br/>Lưu trữ hình ảnh]
        FB[Firebase<br/>Auth, Realtime DB, FCM, Remote Config, Crashlytics]
    end

    Android -->|REST API và Firebase ID Token| API
    Admin -->|REST API và Firebase ID Token| API
    Android -->|POST /api/v1/chat và ID Token| AI
    API --> PG
    API --> CLD
    API --> FB
    Android -.-> FB
    Admin -.-> FB
```

### Công nghệ sử dụng

| Thành phần | Công nghệ |
| :--- | :--- |
| Ứng dụng Android | Kotlin 2.2, Jetpack Compose, Material 3, Navigation Compose, OkHttp, AndroidX Credentials, Firebase SDK (Auth, Realtime Database, Remote Config, Cloud Messaging, Analytics, Crashlytics, Performance) |
| Trang quản trị | React 18, TypeScript, Vite 5, Tailwind CSS 3, Lucide, Firebase Web SDK |
| Backend API | Node.js, Express 4, TypeScript, Prisma ORM 6, Zod, Multer, Sharp, NSFWJS và TensorFlow.js, Cloudinary SDK, Firebase Admin SDK, Jest, Supertest |
| Dịch vụ AI | Python 3.12, FastAPI, Uvicorn, scikit-learn, joblib, NumPy, SciPy |
| Cơ sở dữ liệu | PostgreSQL, quản lý lược đồ bằng Prisma Migrations |
| Triển khai | Render (`render.yaml` cho Backend, Admin và PostgreSQL; `ai/render-demo.yaml` cho dịch vụ AI), GitHub Releases cho tệp APK |

---

## 4. Cấu trúc thư mục

```text
Food-Social-App/
├── android/                         Ứng dụng Android (Kotlin, Jetpack Compose)
│   ├── CookMate-QR.png              Mã QR tải bản phát hành mới nhất
│   ├── app/
│   │   ├── build.gradle.kts         Cấu hình API_BASE_URL, AI_BASE_URL và ký bản phát hành
│   │   └── src/main/java/com/foodsocial/app/
│   │       ├── core/                designsystem, firebase, media, network
│   │       ├── data/local/          Dữ liệu mẫu và danh mục dự phòng
│   │       ├── domain/model/        Mô hình dữ liệu và thuật toán đối chiếu nguyên liệu
│   │       ├── features/            ai_assistant, auth, feed, notification, profile,
│   │       │                        recipe_creation, recipe_detail, search_filter,
│   │       │                        settings, shopping_list, smart_fridge, utilities
│   │       ├── navigation/          Định nghĩa điều hướng ứng dụng
│   │       └── ui/theme/            Màu sắc, hình dạng và giao diện
│   └── docs/                        Tài liệu tích hợp AI
│
├── backend/                         REST API (Node.js, Express, Prisma)
│   ├── prisma/                      schema.prisma, migrations, seed.ts
│   ├── tests/                       Kiểm thử Jest và Supertest
│   └── src/
│       ├── app.ts, index.ts         Khởi tạo ứng dụng và đăng ký các route /api/v1
│       ├── config/                  Cấu hình Cloudinary, Firebase và Prisma
│       ├── common/                  Xử lý lỗi, middleware, dịch vụ kiểm duyệt, realtime và lưu trữ
│       └── modules/                 auth, users, master-data, recipes, fridge,
│                                    shopping-list, search, social, notifications,
│                                    reports, remote-config, upload
│
├── admin/                           Trang quản trị (React, Vite)
│   └── src/
│       ├── App.tsx                  Giao diện quản lý danh mục, duyệt nguyên liệu và báo cáo
│       └── services/                Kết nối API và Firebase
│
├── ai/                              Dịch vụ CookMate AI (Python, FastAPI)
│   ├── app/                         Mã nguồn dịch vụ và bộ máy truy xuất
│   ├── tests/                       Kiểm thử đơn vị
│   └── render-demo.yaml             Cấu hình triển khai trên Render
│
├── docs/                            Đặc tả API, luồng nghiệp vụ, bảo mật và dữ liệu mẫu
├── render.yaml                      Render Blueprint cho Backend, Admin và PostgreSQL
├── CONTRIBUTING.md                  Quy chuẩn Git, đặt tên nhánh và commit
└── README.md
```

---

## 5. Hướng dẫn cài đặt

### Yêu cầu môi trường

- Node.js 20 trở lên
- PostgreSQL 14 trở lên (hoặc sử dụng `backend/docker-compose.yml`)
- Python 3.12 (dành cho dịch vụ AI)
- Android Studio với JDK 21 và Android SDK 37 (`minSdk` 24)

### 5.1. Backend API

```bash
cd backend
npm install
cp .env.example .env
# Cập nhật DATABASE_URL, thông tin Firebase Admin, Cloudinary và ADMIN_EMAILS trong tệp .env
npx prisma migrate deploy
npx prisma db seed
npm run dev
```

Chạy kiểm thử:

```bash
npm test
```

### 5.2. Trang quản trị

```bash
cd admin
npm install
cp .env.example .env
# Cập nhật VITE_API_BASE_URL và cấu hình Firebase Web SDK trong tệp .env
npm run dev
```

### 5.3. Dịch vụ CookMate AI

Dịch vụ yêu cầu tệp dữ liệu runtime được cung cấp riêng. Hướng dẫn chi tiết về cách nạp dữ liệu và khởi chạy được trình bày tại [ai/README.md](ai/README.md).

```powershell
cd ai
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements-api.txt
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8000 --workers 1
```

### 5.4. Ứng dụng Android

1. Mở thư mục `android/` bằng Android Studio.
2. Đảm bảo tệp `android/app/google-services.json` đã tồn tại.
3. Khi cần kết nối tới Backend và dịch vụ AI chạy cục bộ, bổ sung cấu hình sau vào `android/local.properties`:

   ```properties
   COOKMATE_API_BASE_URL=http://10.0.2.2:3000/api/v1
   COOKMATE_AI_BASE_URL=http://10.0.2.2:8000
   ```

4. Chạy ứng dụng trên trình giả lập hoặc thiết bị thật (Android 7.0 trở lên). Để tạo bản phát hành đã ký:

   ```powershell
   cd android
   .\gradlew.bat assembleRelease
   ```

---

## 6. Tài liệu kỹ thuật

- [Quy chuẩn xử lý lỗi và bảng mã lỗi](docs/conventions/error-handling-codes.md)
- [Kiến trúc xác thực và phân quyền](docs/security/auth-and-permissions.md)
- [Đặc tả luồng xác thực và hồ sơ người dùng](docs/business-flows/auth-and-profile-flow.md)
- [Đặc tả API](docs/api/auth-user-api.md)
- [Tài liệu dịch vụ CookMate AI](ai/README.md)
- [Quy chuẩn đóng góp mã nguồn](./CONTRIBUTING.md)

---

## 7. Giấy phép

Dự án được phân phối theo giấy phép MIT. Chi tiết xem tại tệp [LICENSE](./LICENSE).
