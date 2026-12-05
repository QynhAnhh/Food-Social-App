# 🍲 CookMate — Food Social App

> **Mạng xã hội ẩm thực thông minh tích hợp Tủ lạnh thông minh (Smart Fridge), Danh sách đi chợ tự động cộng dồn, Trợ lý nấu ăn CookMate AI và Bảng điều khiển Quản trị (Admin Console).**

---

## 📱 Tải ứng dụng & Hệ thống triển khai (Live Demo)

| Thành phần | Liên kết triển khai | Ghi chú |
| :--- | :--- | :--- |
| **Android App (APK)** | [Tải bản phát hành mới nhất (GitHub Releases)](https://github.com/QynhAnhh/Food-Social-App/releases/latest) | Android 7.0+ (API 24+) |
| **Admin Console (Web)** | https://food-social-admin.onrender.com | React + Vite (Render Static Site) |
| **Backend REST API** | https://food-social-app-0el2.onrender.com/health | Node.js + Express + Prisma (Render) |
| **CookMate AI Service** | https://cookmate-ai-demo.onrender.com/health | Python FastAPI TF-IDF Engine (Render) |

### Quét mã QR để tải ứng dụng Android
<p align="left">
  <img src="android/CookMate-QR.png" alt="Quét mã QR tải CookMate APK" width="220" />
</p>

---

## 1. Giới thiệu tổng quan

**CookMate (Food Social App)** là nền tảng ẩm thực đa thành phần dành cho cộng đồng yêu nấu ăn, giải quyết trực tiếp các bài toán thực tế hằng ngày trong căn bếp:

- **"Hôm nay nấu gì từ những nguyên liệu đang có?"** → **Tủ lạnh thông minh (Smart Fridge)** cho phép chọn chính xác các nguyên liệu muốn dùng và xếp hạng công thức có tỷ lệ khớp cao nhất.
- **"Đi chợ mua bao nhiêu khi nấu nhiều món?"** → **Danh sách đi chợ (Smart Shopping List)** tự động cộng dồn khối lượng theo đơn vị chuẩn và truy vết nguyên liệu thuộc món ăn nào.
- **"Làm sao tránh món chứa nguyên liệu gây dị ứng?"** → **Hồ sơ dị ứng & Bộ lọc cá nhân (Saved Filters)** tự động loại trừ món chứa chất gây dị ứng và lưu tổ hợp lọc 1 chạm.
- **"Cần hỏi nhanh mẹo nấu ăn hay gợi ý thực đơn?"** → **CookMate AI** hỗ trợ trò chuyện tiếng Việt, đối chiếu nguyên liệu và trả lời kèm nguồn tham khảo.
- **"Đảm bảo nội dung cộng đồng sạch và chuẩn hóa?"** → **Kiểm duyệt ảnh tự động (NSFWJS)**, hệ thống **Báo cáo vi phạm** và **Admin Console** cho quản trị viên.

---

## 2. Các tính năng chính

### 📱 Ứng dụng Android (Kotlin + Jetpack Compose)
- **Xác thực & Hồ sơ cá nhân:** Đăng nhập Google (Credential Manager + Firebase Auth), tự động khôi phục phiên đăng nhập khi mở lại app (`AuthSessionStore`), thiết lập `nickname` độc nhất, cập nhật ảnh đại diện và danh sách dị ứng.
- **Khám phá & Tìm kiếm công thức:** Bảng tin cộng đồng / đang theo dõi, lọc đa tầng (danh mục, chế độ ăn kiêng, thời gian nấu, điểm đánh giá, loại trừ dị ứng), lưu bộ lọc cá nhân và tìm kiếm đồng thời công thức & đầu bếp.
- **Tạo & Quản lý công thức:** Tạo/chỉnh sửa công thức nhiều bước kèm hẹn giờ nấu (`timerSeconds`), tải ảnh lên Cloudinary, hỗ trợ trạng thái `PUBLISHED` (Công khai), `DRAFT` (Bản nháp) và `HIDDEN` (Bị ẩn bởi Admin).
- **Tủ lạnh thông minh (Smart Fridge):** Quản lý tồn kho và hạn sử dụng, chọn nhanh các nguyên liệu muốn nấu để nhận gợi ý món ăn phù hợp, đồng thời cho phép người dùng tự thêm nguyên liệu mới và sử dụng ngay.
- **Danh sách đi chợ thông minh:** Thêm nguyên liệu từ công thức hoặc tủ lạnh, tự động gộp khối lượng cùng đơn vị chuẩn và xem nguồn món ăn.
- **Tương tác mạng xã hội:** Theo dõi (Follow) đầu bếp, xem danh sách Người theo dõi / Đang theo dõi theo thời gian thực, yêu thích món ăn (đồng bộ Firebase Realtime DB), chấm sao (1–5 sao), bình luận kèm tối đa 3 ảnh thành quả và báo cáo vi phạm.
- **Trợ lý nấu ăn CookMate AI:** Chat tiếng Việt trực tiếp trong app, xác thực qua Firebase ID Token, lưu lịch sử trò chuyện trên thiết bị.
- **Thông báo & Giám sát:** Push Notification (FCM), Remote Config, Firebase Analytics, Crashlytics và Performance Monitoring.

### 🖥️ Trang quản trị Admin Console (React + Vite)
- Đăng nhập bảo mật bằng Google (chỉ tài khoản thuộc `ADMIN_EMAILS` / vai trò `ADMIN` mới truy cập được).
- **Từ điển & Danh mục:** Quản lý (thêm, sửa, ẩn/hiện, xóa) Danh mục món ăn, Chế độ ăn kiêng và Từ điển nguyên liệu chuẩn hóa.
- **Duyệt nguyên liệu:** Xem và duyệt/chuẩn hóa các nguyên liệu mới do người dùng đóng góp.
- **Báo cáo vi phạm:** Xử lý báo cáo công thức và bình luận (ẩn công thức, xóa bình luận kèm tự động cập nhật lại điểm đánh giá, hoặc bác bỏ báo cáo).

### 🤖 Dịch vụ CookMate AI (Python + FastAPI)
- Engine truy xuất thông tin dùng **Character & Word TF-IDF + Cosine Similarity** chạy độc lập, trả lời câu hỏi nấu ăn tiếng Việt có trích dẫn nguồn.
- Hỗ trợ xác thực Firebase ID Token ở chế độ demo/production và quản lý phiên hội thoại (`session_id`).

---

## 3. Kiến trúc hệ thống & Công nghệ sử dụng

```mermaid
flowchart TD
    subgraph Clients [Clients]
        Android[Android App<br/>Kotlin · Jetpack Compose · OkHttp]
        Admin[Admin Console<br/>React 18 · Vite · Tailwind CSS]
    end

    subgraph Services [Backend Services - Render]
        API[Backend REST API<br/>Node.js · Express · TypeScript · Prisma]
        AI[CookMate AI<br/>Python 3.12 · FastAPI · TF-IDF]
    end

    subgraph Infra [Database & Cloud]
        PG[(PostgreSQL)]
        CLD[Cloudinary<br/>Media Storage]
        FB[Firebase<br/>Auth · Realtime DB · FCM · Remote Config · Crashlytics]
    end

    Android -->|REST API + Firebase ID Token| API
    Admin -->|REST API + Firebase ID Token| API
    Android -->|POST /api/v1/chat + ID Token| AI
    API --> PG
    API --> CLD
    API --> FB
    Android -.-> FB
    Admin -.-> FB
```

### Chi tiết Tech Stack

| Thành phần | Công nghệ thực tế trong dự án |
| :--- | :--- |
| **Android Client** | Kotlin 2.2, Jetpack Compose (BOM 2026.02), Material 3, Navigation Compose, OkHttp, AndroidX Credentials (Google Sign-In), Firebase SDKs (Auth, Realtime DB, Remote Config, FCM, Analytics, Crashlytics, Perf) |
| **Admin Web** | React 18, TypeScript, Vite 5, Tailwind CSS 3, Lucide Icons, Firebase Web SDK |
| **Backend API** | Node.js, Express 4, TypeScript, Prisma ORM 6, Zod, Multer, Sharp, NSFWJS + TensorFlow.js, Cloudinary SDK, Firebase Admin SDK, Jest + Supertest |
| **AI Service** | Python 3.12, FastAPI, Uvicorn, scikit-learn / joblib / NumPy / SciPy (TF-IDF Retrieval), Firebase Auth verification |
| **Cơ sở dữ liệu** | PostgreSQL (Prisma Migrations + Seed) |
| **Triển khai** | Render (`render.yaml` cho Backend/Admin/PostgreSQL, `ai/render-demo.yaml` cho AI), GitHub Releases cho Android APK |

---

## 4. Cấu trúc thư mục dự án

```text
Food-Social-App/
├── android/                                 # Ứng dụng Android Native (Kotlin + Jetpack Compose)
│   ├── CookMate-QR.png                      # Mã QR tải nhanh APK mới nhất
│   ├── app/
│   │   ├── build.gradle.kts                 # Cấu hình API_BASE_URL, AI_BASE_URL, release signing
│   │   └── src/main/java/com/foodsocial/app/
│   │       ├── core/                        # designsystem, firebase, media, network
│   │       ├── data/local/                  # Dữ liệu mẫu & catalog fallback
│   │       ├── domain/model/                # Ingredient, Recipe, ShoppingItem & logic matching
│   │       ├── features/                    # ai_assistant, auth, feed, notification, profile,
│   │       │                                # recipe_creation, recipe_detail, search_filter,
│   │       │                                # settings, shopping_list, smart_fridge, utilities
│   │       ├── navigation/                  # AppDestination, AppNavHost
│   │       └── ui/theme/                    # Color, Shape, Theme, AiTheme
│   └── docs/                                # Tài liệu tích hợp AI & audit frontend
│
├── backend/                                 # Máy chủ REST API (Node.js + Express + Prisma)
│   ├── prisma/                              # schema.prisma, migrations/, seed.ts
│   ├── tests/                               # Bộ kiểm thử Jest + Supertest
│   └── src/
│       ├── app.ts & index.ts                # Khởi tạo Express app & gắn các route /api/v1/*
│       ├── config/                          # cloudinary.ts, firebase.ts, prisma.ts
│       ├── common/                          # errors/, middlewares/, services/ (moderation, realtime, storage)
│       └── modules/                         # auth, users, master-data, recipes, fridge,
│                                            # shopping-list, search, social, notifications,
│                                            # reports, remote-config, upload
│
├── admin/                                   # Trang quản trị Admin Console (React + Vite)
│   └── src/
│       ├── App.tsx                          # Giao diện Dashboard, Từ điển, Duyệt nguyên liệu, Báo cáo
│       └── services/                        # api.ts, firebase.ts
│
├── ai/                                      # Dịch vụ trợ lý nấu ăn CookMate AI (Python + FastAPI)
│   ├── app/                                 # main.py, demo.py, demo_auth.py, chatbot_engine.py, artifacts.py, schemas.py
│   ├── tests/                               # Unit & smoke tests
│   └── render-demo.yaml                     # Cấu hình deploy Render
│
├── docs/                                    # Tài liệu đặc tả API, luồng nghiệp vụ, bảo mật, mock-data
├── render.yaml                              # Render Blueprint (Backend + Admin + PostgreSQL)
├── CONTRIBUTING.md                          # Quy chuẩn Git, Branching & Commit
└── README.md
```

---

## 5. Hướng dẫn cài đặt & Khởi chạy cục bộ

### Yêu cầu môi trường
- **Node.js**: 20.x trở lên
- **PostgreSQL**: 14.x trở lên (hoặc Docker Compose có sẵn trong `backend/docker-compose.yml`)
- **Python**: 3.12 (cho dịch vụ `ai/`)
- **Android Studio**: JDK 21, Android SDK 37 (`minSdk 24`)

### 5.1. Khởi chạy Backend API (`backend/`)
```bash
cd backend
npm install
cp .env.example .env
# Điền DATABASE_URL, Firebase Admin, Cloudinary và ADMIN_EMAILS vào .env
npx prisma migrate deploy
npx prisma db seed
npm run dev
```
Chạy kiểm thử Backend:
```bash
npm test
```

### 5.2. Khởi chạy Admin Console (`admin/`)
```bash
cd admin
npm install
cp .env.example .env
# Điền VITE_API_BASE_URL và cấu hình Firebase Web SDK vào .env
npm run dev
```

### 5.3. Khởi chạy CookMate AI (`ai/`)
Xem hướng dẫn chi tiết nạp artifact và khởi chạy FastAPI tại [ai/README.md](ai/README.md):
```powershell
cd ai
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements-api.txt
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8000 --workers 1
```

### 5.4. Build & Chạy Android App (`android/`)
1. Mở thư mục `android/` bằng **Android Studio** (hoặc dùng Gradle CLI với JDK 21).
2. Đảm bảo có file `android/app/google-services.json`.
3. Để trỏ về Backend/AI local khi debug, có thể ghi đè trong `android/local.properties`:
   ```properties
   COOKMATE_API_BASE_URL=http://10.0.2.2:3000/api/v1
   COOKMATE_AI_BASE_URL=http://10.0.2.2:8000
   ```
4. Bấm **Run** trên Emulator/thiết bị thật (Android 7.0+ / API 24+), hoặc build bản APK release đã ký:
   ```powershell
   cd android
   .\gradlew.bat assembleRelease
   ```

---

## 6. Tài liệu kỹ thuật & Quy chuẩn cộng tác

- **[Quy chuẩn xử lý lỗi & Bảng mã lỗi](docs/conventions/error-handling-codes.md)**
- **[Kiến trúc Xác thực & Phân quyền](docs/security/auth-and-permissions.md)**
- **[Đặc tả luồng Auth & Profile](docs/business-flows/auth-and-profile-flow.md)**
- **[Hợp đồng API](docs/api/auth-user-api.md)** & **[Tài liệu CookMate AI](ai/README.md)**
- **[Quy chuẩn đóng góp mã nguồn (CONTRIBUTING.md)](./CONTRIBUTING.md)**

---

## 7. Bản quyền (License)

Dự án được phân phối dưới giấy phép **MIT License**. Xem chi tiết tại [LICENSE](./LICENSE).
