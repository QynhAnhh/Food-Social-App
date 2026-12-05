# CookMate AI

Dịch vụ AI chạy độc lập với notebook. Engine dùng Character TF-IDF, cosine sparse, đối chiếu nguyên liệu và trích xuất có nguồn. Startup nạp một lần các JSONL và chỉ mục full. Gói mã nguồn này chạy với Python 3.12; phiên bản kiểm thử là 3.12.7.

## Chạy sau khi clone Food-Social-App

Dùng PowerShell từ thư mục gốc repo:

```powershell
Set-Location ai
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements-api.txt
```

### Bổ sung artifact qua kênh được nhóm phê duyệt

Mã nguồn trên GitHub cần ZIP runtime tương thích để trả lời chat. Bản gốc nội bộ có **21 tệp**, ZIP **45,36 MiB** và SHA-256 `3e2e1a194bf43e8b96340494d72bc994ea34a3af6040300ebf773206f5f63a6f`. Gói gồm 4 JSONL trong `data/processed/full/`, một manifest và 16 tệp joblib/NPZ trong `data/retrieval/full/` cho Word và Character của bốn nhóm. Danh sách chính xác nằm trong [app/artifacts.py](app/artifacts.py).

Liên hệ người quản lý dữ liệu của nhóm để nhận ZIP và checksum qua kênh riêng sau khi xác minh quyền chia sẻ. USDA/FoodKeeper có CC0 theo danh mục nguồn. Giấy phép phân phối dữ liệu món Việt chưa được xác minh, nên artifact đầy đủ chưa được bàn giao qua GitHub. Chỉ nạp joblib tin cậy do nhóm phát hành. Giữ nguyên byte JSONL, manifest và thứ tự hàng. Kiểm tra hash rồi giải nén đúng cấu trúc bằng:

```powershell
.\.venv\Scripts\python.exe -m app.artifacts unpack 'C:\path\cookmate-runtime.zip' . --sha256 '3e2e1a194bf43e8b96340494d72bc994ea34a3af6040300ebf773206f5f63a6f'
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8000 --workers 1
curl.exe http://127.0.0.1:8000/health
```

Thay đường dẫn ZIP trong ví dụ bằng bản đã được duyệt. Dùng checksum đi kèm nếu nhóm phát hành ZIP phiên bản khác. Khi thiếu artifact, API Debug trả health 503. Sau khi ready, mở `http://127.0.0.1:8000/docs` để thử Chat tiếng Việt. Các tệp runtime được xác định tương đối với thư mục `ai/` qua vị trí module.

## Kiểm thử và cấu hình

```powershell
.\.venv\Scripts\python.exe -m pip install -r requirements-test.txt
.\.venv\Scripts\python.exe -m unittest discover -s tests -v
```

Chạy test sau khi có ZIP hợp lệ. Bộ test dùng artifact và một số ID nguồn làm mốc hồi quy. Test xác thực Demo dùng bộ xác minh thay thế và engine thật.

- [Hợp đồng API Debug](AI_API_CONTRACT.md) và [hợp đồng Demo](AI_DEMO_API_CONTRACT.md).
- [Cấu hình triển khai tham khảo](DEPLOYMENT.md) và [checkpoint bàn giao](AI_HANDOVER_CHECKPOINT.md).
- Giữ dữ liệu, ZIP, notebook, bản sao, môi trường ảo và file bí mật ngoài Git. Lớp triển khai Demo cần thêm `requirements-demo.txt`. Debug chỉ cần `requirements-api.txt`.

## Runtime demo AI.8

Bản ZIP kiểm thử nội bộ có 47.591.361 byte, khoảng 45,39 MiB. SHA-256 là `7c712392c35a31adaab3969f9cd2e73af03354185eb1c2de3e38cb082bf4974e`. Nhóm trưởng đã đồng ý dùng 20 công thức seed cho demo. Bản phát hành còn chờ xác minh quyền phân phối Vietnamese Recipe Dataset và căn cứ đối với FoodKeeper. Sau khi toàn bộ gói được duyệt, bản sao nguyên byte `cookmate-runtime-v2.zip` dùng cùng SHA. Đặt ZIP ngoài Git. Runtime rollback cũ giữ SHA `3e2e1a194bf43e8b96340494d72bc994ea34a3af6040300ebf773206f5f63a6f`.

Chạy tại thư mục `ai/` trong Python 3.12.7. Giải nén vào bản checkout sạch dành cho AI.8. Nếu đã có artifact cũ, dùng thư mục thử riêng để giữ bản rollback.

```powershell
python -m pip install -r requirements-demo.txt
python -m app.artifacts unpack 'D:/artifacts/cookmate-runtime-v2.zip' . --sha256 7c712392c35a31adaab3969f9cd2e73af03354185eb1c2de3e38cb082bf4974e
python -m uvicorn app.main:app --host 127.0.0.1 --port 8000 --workers 1
```

Trên Web Service Render hiện có, lưu commit đang chạy và cặp biến runtime cũ trước khi đổi. Cập nhật `COOKMATE_ARTIFACT_URL` bằng URL HTTPS của ZIP được duyệt và `COOKMATE_ARTIFACT_SHA256` bằng SHA của chính ZIP đó. Manual Deploy commit chứa engine mới, đợi `GET /health` báo `ready: true`, rồi kiểm tra chat từ APK. Nếu lỗi, khôi phục cặp biến cũ và deploy lại commit đã ghi. Firebase, rate limit, session, URL và contract tiếp tục theo cấu hình hiện tại.

[Báo cáo demo](AI_PHASE_8_DEMO_REPORT.md) và [checkpoint](AI_PHASE_8_CHECKPOINT.md) ghi kết quả và trạng thái quyền phân phối.


## AI.8.1 · Runtime demo rút gọn

**ZIP dùng cho demo:** `D:\python\CookmateAI\.jupyter-local\cookmate-runtime-v2-demo.zip`, **27.448.959 byte (26,18 MiB)**, SHA-256 `bcce4548aebb504efc41fa0d4751ebf7bc1e3c14dc43b20ce46c04d1d06272f2`. Đã xác minh SHA và CRC, rồi giải nén bằng loader để kiểm thử. Giữ nguyên ZIP đầy đủ nội bộ và ZIP rollback.

| Dữ liệu | Số bản ghi | Căn cứ |
|---|---:|---|
| CookMate | 20 | `recipes20` của nhóm, Git blob seed `3b87d0cab9c1933a605ee50840e7f2f254e045da` trên develop. Bản chiếu chỉ chứa trường công thức, đơn vị và danh mục. Nhóm trưởng đã đồng ý dùng cho demo. |
| USDA FoodData Central | 7.793 | CC0 1.0, giữ nguyên dữ liệu và index nguồn. |
| FSIS FoodKeeper | 661 | Hai danh mục cùng định danh `usda-fsis-006` và cùng trỏ tới tài nguyên JSON tiếng Anh của FSIS. AmeriGEOSS ghi CC0 1.0 ở cả dataset và tài nguyên. Bản địa phương là workbook v128, ghi ngày 06/09/2018 trong bảng Version, trước ngày tài nguyên JSON được đăng ký năm 2020. Quyền được đối chiếu theo định danh và tài nguyên chính thức. Máy kiểm thử chưa tải được endpoint FSIS để so SHA với bản trực tuyến. |
| Vietnamese Recipe Dataset | 0 | Loại 10.740 món, 8.112 bản ghi nguyên liệu/từ đồng nghĩa và toàn bộ chỉ mục tương ứng. Chỉ mục món mới huấn luyện lại từ 20 món nhóm. |

[Nguồn seed](https://github.com/QynhAnhh/Food-Social-App/blob/develop/backend/prisma/seed.ts) · [USDA CC0](https://fdc.nal.usda.gov/) · [FoodKeeper tại Data.gov](https://catalog.data.gov/dataset/fsis-foodkeeper-data) · [FoodKeeper JSON CC0 tại AmeriGEOSS](https://data.amerigeoss.org/dataset/fsis-foodkeeper-data1/resource/2128aebe-b3dd-4b4d-8315-e88d106bd741)

**Kiểm thử:** 12/12 câu demo qua Engine và HTTP thật sau giải nén. `/health` báo ready, HTTP trung bình 9,39 ms, sẵn sàng trong 5,41 giây, working set 118,94 MiB trên Windows. 3/3 unit test Demo với verifier giả lập đạt, gồm request rỗng HTTP 422, xác thực, cách ly phiên và quota. Kiểm thử tích hợp thật trên Render/Firebase còn lại sau deploy. Log cục bộ nằm ở `.jupyter-local/phase8/demo-final-test.json`.

**Ảnh hưởng độ phủ:** tra công thức, lọc thời gian, gợi ý nguyên liệu và món tương tự chỉ có 20 công thức. Ví dụ truy vấn cá thu viết sai không còn kết quả như kho đầy đủ. Tra cứu nguyên liệu/từ đồng nghĩa chuyên biệt mất kho cũ, còn từ thông dụng trong code và tên nguyên liệu trong 20 món. Dinh dưỡng và bảo quản giữ nguyên dữ liệu nguồn.

**Triển khai:** đưa ZIP demo đã duyệt lên nơi lưu trữ có URL HTTPS tải được trực tiếp trong lúc build. Đặt `COOKMATE_ARTIFACT_URL` và `COOKMATE_ARTIFACT_SHA256` theo ZIP demo. Phải deploy commit có cả engine và `app/artifacts.py` đã cập nhật, vì loader cũ chỉ chấp nhận cấu trúc ZIP đầy đủ. Giữ commit và cặp biến của deploy đang chạy để rollback. APK, Firebase và API contract giữ nguyên. ZIP đầy đủ trước đây vẫn là bản nội bộ chờ quyền dữ liệu món Việt.
