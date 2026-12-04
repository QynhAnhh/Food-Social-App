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
