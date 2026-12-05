# AI.8 · Checkpoint

Đã chạy xong bản thử nội bộ gồm 20 công thức `recipes20`, đạt 12/12 lượt Engine và HTTP sau giải nén, và 12/12 unit test bộ cũ. Chờ nhóm xác nhận quyền tái sử dụng nội dung trước khi tạo ZIP phát hành hoặc đưa runtime lên nơi lưu trữ. Xem [báo cáo demo](AI_PHASE_8_DEMO_REPORT.md).

## Tiếp tục trên máy phát triển

Bản chiếu sạch và kết quả nằm trong thư mục bỏ qua bởi Git `.jupyter-local/phase8/` gồm `seed-projection.json`, `before.json`, `after-unpack.json`, `after-unpack.log` và ZIP thử nội bộ. Dùng lại runtime đã giải nén để kiểm thử, không cần chạy Notebook.

```powershell
$env:PYTHONPATH = "$PWD"
.venv/Scripts/python.exe tests/phase8_smoke.py after .jupyter-local/phase8/unpacked .jupyter-local/phase8/recheck.json 18082
```

Để dựng lại trong thư mục mới, truyền bản chiếu hoặc bản `seed.ts` khớp Git blob đã rà. Bản seed checkout trên máy có blob khác, nên lấy đúng bản GitHub đã rà. Script chỉ phân tích literal và lọc trường công thức khi đọc TypeScript.

```powershell
.venv/Scripts/python.exe import_cookmate_recipes20.py .jupyter-local/phase8/seed-projection.json .jupyter-local/phase8/rebuild
```

## File chuyển sang repository chính

| Workspace AI | Đích trong Food-Social-App |
|---|---|
| `app/chatbot_engine.py` | `ai/app/chatbot_engine.py` |
| `import_cookmate_recipes20.py` | `ai/import_cookmate_recipes20.py` |
| `tests/phase8_smoke.py` | `ai/tests/phase8_smoke.py` |
| `AI_PHASE_8_DEMO_REPORT.md` | `ai/AI_PHASE_8_DEMO_REPORT.md` |
| `AI_PHASE_8_CHECKPOINT.md` | `ai/AI_PHASE_8_CHECKPOINT.md` |

Khi chuẩn bị cập nhật, đối chiếu engine với bản đang deploy và áp dụng phần thay đổi AI.8 trên bản mới nhất của nhóm. `PROJECT_PROGRESS.md` được cập nhật tại workspace gốc. ZIP và bản chiếu seed nằm ngoài danh sách Git.

## Chuyển Render sau khi quyền sử dụng được xác nhận

1. Đóng gói `cookmate-runtime-v2.zip` từ runtime được duyệt bằng `app.artifacts.pack` với thư mục staged làm root. Xác minh SHA-256 của chính file phát hành và thử `app.artifacts.unpack` trong thư mục rỗng. Xác nhận trạng thái giấy phép trong metadata nguồn nếu nội dung được duyệt.
2. Đưa ZIP phát hành lên kho được nhóm phép dùng và lấy URL HTTPS đọc được lúc build. Trên Web Service AI đang sử dụng, lưu cặp cũ để quay lui, rồi cập nhật `COOKMATE_ARTIFACT_URL` và `COOKMATE_ARTIFACT_SHA256` bằng URL và SHA mới.
3. Deploy commit chứa engine AI.8 bằng cấu hình một worker hiện tại. Kiểm tra build tải và xác minh đúng ZIP, `GET /health` báo `ready: true`, rồi kiểm tra một câu nấu ăn và một lượt tiếp nối từ APK với phiên Firebase thật.
4. Nếu cần quay lui, phục hồi commit và cặp URL/SHA trước đó rồi chạy kiểm tra health. Giữ URL Render và API contract hiện tại để APK đã cài tiếp tục kết nối. Chưa xác minh bước này trên thiết bị thật sau AI.8.

Chưa commit, push, triển khai Render hoặc tạo APK trong Phase AI.8.

## AI.8.1 · Bàn giao cuối

Đã chuẩn bị bộ mã nguồn tại `handover/phase8/ai/` từ GitHub develop. Giữ bản render-demo.yaml trên GitHub có cấu hình Firebase của nhóm. Sau khi xác minh hai SHA, đã giải nén ZIP thử sang thư mục tách riêng và chạy bộ mã bàn giao trên đó. `/health` sẵn sàng, 12/12 lượt Engine và HTTP đạt, 3/3 unit test Demo đạt (claim, cách ly phiên, quota). Commit đang chạy trên Render cần đối chiếu tại Dashboard trước khi cập nhật. Chờ xác nhận quyền phân phối để tạo ZIP phát hành. Xem mục Runtime demo AI.8 trong [README](README.md). Lệnh chuyển mã từ workspace AI nằm trong PHASE8_HANDOVER_COMMANDS.md tại gốc workspace CookmateAI.


## AI.8.1 · Xác nhận quyền dữ liệu

Người dùng xác nhận nhóm trưởng đồng ý sử dụng 20 công thức từ `backend/prisma/seed.ts` của nhóm để tích hợp vào CookMate AI phục vụ demo. Phạm vi xác nhận là 20 công thức CookMate và mục đích demo.

Đã kiểm trực tiếp ZIP thử gồm 21 mục, CRC hợp lệ.

| Nguồn trong ZIP | Bản ghi | Kết quả rà soát |
|---|---:|---|
| CookMate seed | 20 | Nhóm trưởng đồng ý sử dụng cho demo. Nhãn trong ZIP phản ánh thời điểm tạo bản thử. |
| USDA FoodData Central SR Legacy | 7.793 | USDA công bố CC0 1.0 và đề nghị ghi nguồn. |
| FSIS FoodKeeper | 661 | Data.gov xác nhận bản JSON tiếng Anh do FSIS công bố công khai. Danh mục dự án ghi CC0, nhưng trang metadata chính thức không hiển thị giấy phép CC0 rõ ràng. Cần căn cứ chính thức cho quyền phân phối lại bản dữ liệu này trước khi phát hành trọn gói. |
| Vietnamese Recipe Dataset | 10.740 món và 8.112 bản ghi nguyên liệu | Cả hai tệp có trường license để trống. Repo công khai của PTIT-KLTN ghi dữ liệu thu thập từ Điện Máy Xanh, nhưng chưa tìm thấy giấy phép cho việc tái phân phối dữ liệu đã xử lý và chỉ mục TF-IDF tương ứng. |

[Nguồn USDA FoodData Central](https://fdc.nal.usda.gov/) · [Metadata Data.gov cho FSIS FoodKeeper](https://catalog.data.gov/dataset/fsis-foodkeeper-data) · [Nguồn Vietnamese Recipe Dataset](https://github.com/PTIT-KLTN/vietnamese_recipe_dataset/)

Food.com và RecipeQA nằm ngoài ZIP. Giữ bản thử tại `.jupyter-local/phase8/cookmate-runtime-v2-local-check.zip` (**47.591.361 byte**), SHA-256 `7c712392c35a31adaab3969f9cd2e73af03354185eb1c2de3e38cb082bf4974e`. Giữ bản rollback cục bộ `.jupyter-local/cookmate-runtime.zip` (**47.567.983 byte**), SHA-256 `3e2e1a194bf43e8b96340494d72bc994ea34a3af6040300ebf773206f5f63a6f`.

Chưa tạo `cookmate-runtime-v2.zip`. Bước còn lại là lấy văn bản cho phép phân phối từ bên có quyền với dữ liệu Điện Máy Xanh và bộ dữ liệu biên soạn, cùng căn cứ quyền phân phối cho FoodKeeper. Nếu không xác minh được, phương án thay thế là tạo một runtime riêng chỉ với các nguồn đã được duyệt, loại cả tệp dữ liệu lẫn chỉ mục liên quan, rồi kiểm thử gói đó. Danh sách bảy file mã nguồn bàn giao giữ nguyên.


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
