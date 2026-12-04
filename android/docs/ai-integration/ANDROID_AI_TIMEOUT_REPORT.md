# CookMate AI · Điều tra timeout Android

## Nguyên nhân

APK đang chạy trên emulator-5556 dùng targetSdk 37, thiết bị báo API 37, đã có INTERNET và chưa khai báo ACCESS_LOCAL_NETWORK. Bấm “Thử lại” tái hiện SYN-SENT tới 10.0.2.2:8000. Chạy cùng GET /health bằng toybox nc dưới shell trả 200, chạy dưới UID app với run-as com.foodsocial.app thì hết thời gian kết nối. Điều này định vị lỗi trước khi gửi HTTP. Android 17 chặn kết nối TCP mạng cục bộ theo ứng dụng khi chưa có quyền runtime. [Android Developers](https://developer.android.com/privacy-and-security/local-network-permission?hl=en)

## Đối chiếu HTTP và Android

| Câu hỏi | HTTP trực tiếp trên máy | Thời gian đầu cuối | Inference do API trả |
|---|---:|---:|---:|
| Xin chào | 200 | 47 ms | 0,83 ms |
| Tôi có trứng và cà chua thì nấu món gì? | 200 | 313 ms | 299 ms |
| Toi co trung va ca chua thi nau mon gi? | 200 | 109 ms | 91 ms |

GET /health và POST /api/v1/chat từ shell của cả hai emulator nhận 200 từ Uvicorn. Câu không dấu có phản hồi thật, tuy kết quả gợi ý khác câu có dấu. Chất lượng truy xuất nằm ngoài sửa timeout.

OpenAPI live và AI_API_CONTRACT.md khớp với RemoteAiChatRepository. Android dùng POST riêng trên AI_BASE_URL, JSON UTF-8 với message và session_id tùy chọn, đọc answer, session_id và sources. OkHttp client riêng không có interceptor dùng chung với Backend, dùng proxy hệ thống mặc định, thiết lập proxy toàn cục trên emulator trả null. Debug cho cleartext tới 10.0.2.2. Connect 5 giây, read 15 giây, write mặc định OkHttp 10 giây, không có deadline coroutine riêng; coroutine hủy call khi bị hủy. Đây là timeout bắt tay TCP, khác HTTP 504 từ inference. Logcat cũ không ghi HTTP của repo. Socket quan sát được chưa hoàn tất bắt tay, còn các lần thử trực tiếp có HTTP 200 xác nhận FastAPI đã nhận và trả lời.

## Sửa

Debug manifest khai báo ACCESS_LOCAL_NETWORK. Trên API 37+, màn AI Debug xin quyền khi người dùng gửi, chọn câu gợi ý hoặc bấm thử lại vào endpoint emulator. Sau khi cấp quyền, bấm lại để gửi. Draft và lượt retry còn nguyên. Nếu từ chối, màn hình chỉ cách mở quyền Thiết bị ở gần trong Cài đặt. Debug log ghi mã HTTP hoặc loại lỗi, không ghi câu hỏi, phản hồi hoặc ID phiên. Các giá trị timeout, URL và hợp đồng giữ nguyên.

## Chạy lại từ Terminal Local

Mở terminal cho FastAPI đang chạy để quan sát dòng POST /api/v1/chat trả 200. Nếu cần khởi động lại dịch vụ, giữ một instance duy nhất.

```powershell
Set-Location D:\python\CookmateAI
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8000 --workers 1 --access-log
```

Trong terminal khác, chọn đúng emulator từ danh sách. Ví dụ thiết bị tái hiện là emulator-5556.

```powershell
Set-Location D:\Food-Social-App\android
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices -l
& $adb -s emulator-5556 install -r .\app\build\outputs\apk\debug\app-debug.apk
& $adb -s emulator-5556 logcat -s CookMateAI:D
```

Mở CookMate AI, gửi “Xin chào”, cấp quyền Thiết bị ở gần rồi bấm gửi lại. Thử thêm hai câu trong bảng. Kiểm ba phản hồi hiển thị, ba dòng HTTP 200 trong Logcat và ba dòng POST 200 tại Uvicorn. Có thể xác minh trạng thái quyền trong terminal thứ ba với lệnh dưới đây.

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s emulator-5556 shell dumpsys package com.foodsocial.app | Select-String ACCESS_LOCAL_NETWORK
```


Logcat của APK cũ không có log HTTP riêng cho AI. Không đọc được stdout của tiến trình Uvicorn đã khởi động bên ngoài phiên này. Phản hồi HTTP có header server: uvicorn xác nhận các POST kiểm chứng đã đến API. Lệnh ở trên giúp đối chiếu access log khi chạy APK mới.

## Kết quả sau sửa

- Gradle hoàn thành :app:assembleDebug và :app:testDebugUnitTest. Kết quả XML có 32 test, 0 lỗi, 0 fail. Phiên dùng Gradle distribution và thư mục user trong workspace, với dependency cache chỉ đọc. Kotlin daemon bị chặn ghi cache nhưng fallback đã biên dịch thành công.
- Cài APK mới trên emulator-5554 (API 37) để giữ nguyên app đang tái hiện trên emulator-5556. Mở AI ở chế độ khách, lần gửi đầu hiển thị hộp thoại Thiết bị ở gần. Sau khi cấp quyền, dumpsys xác nhận ACCESS_LOCAL_NETWORK granted=true.
- UI gửi “Hôm nay tôi nên nấu món gì?”, “Toi co trung va ca chua thi nau Mon gi” và “Xin chao”. Cả ba lần Logcat ghi POST /api/v1/chat HTTP 200 và UI hiện nội dung từ FastAPI. Câu chào hiện “Chào bạn! Mình là CookMate AI.” Câu có dấu hiển thị cả danh sách nguồn.
- Câu “Xin chào” đúng dấu được kiểm tra trực tiếp qua HTTP. Lệnh input text của ADB không nhập được chữ à vào app, nên lượt chào UI dùng “Xin chao”.
