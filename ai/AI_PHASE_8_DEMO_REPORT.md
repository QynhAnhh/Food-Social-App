# AI.8 · Kết quả mở rộng kho cho demo

Đã nhập **20/20 công thức** từ đúng mảng `recipes20` trên GitHub `develop`, blob `3b87d0cab9c1933a605ee50840e7f2f254e045da`. Giữ ID gốc, danh mục, khẩu phần, mô tả, định lượng, đơn vị và thứ tự từng bước. Tất cả nguyên liệu đều có đơn vị đối chiếu được qua `ingredients.standardUnit` trong cùng seed. Cả 20 món có hướng dẫn, tổng cộng 80 bước có đồng hồ đếm, và cả 20 có mốc lọc dương theo dữ liệu đã rà. Tổng kho tăng từ **27.306 lên 27.326** tài liệu, riêng món từ **10.740 lên 10.760**. Giữ nguyên các món cũ và các biến thể có nội dung khác nhau. [Nguồn CookMate trên GitHub](https://github.com/QynhAnhh/Food-Social-App/blob/develop/backend/prisma/seed.ts)

Dữ liệu nhập qua bản chiếu chỉ chứa trường công thức và từ điển danh mục, đơn vị. Recipe vẫn dùng nhóm truy xuất món Việt, có ID namespace riêng và URL seed trong kết quả. Dựng lại Word và Character TF-IDF cho nhóm món. Engine tạo lại bảng tiêu đề, alias, vị trí đọc JSONL và danh sách tra theo nguyên liệu khi nạp. Các nhóm kiến thức khác dùng chỉ mục cũ.

### Cách lọc thời gian

Dùng mốc lớn hơn giữa `cookingTime` và tổng các bước có thời gian, làm tròn lên theo phút. Sửa trường hợp văn bản ghi thời gian lâu hơn đồng hồ của bước, gồm nấu hai mặt, nghỉ, ngâm, làm lạnh và đông. Ví dụ tôm hấp từ 15 lên 20 phút, salad ức gà từ 20 lên 30 phút, canh ngao từ 25 lên 132 phút theo khoảng ngâm tối đa ghi trong bước. Đây là mốc theo phần việc đã ghi thời gian, thời gian thực tế có thể còn phụ thuộc công đoạn không có đồng hồ hoặc nguyên liệu cần chuẩn bị sẵn. Danh sách định lượng bám theo seed, một số nguyên liệu chỉ xuất hiện trong lời hướng dẫn và giữ nguyên ở đó. Ba tên rút gọn được liên kết với đúng biến thể trong seed. Khi bản trùng tên trong kho cũ chỉ có nguyên liệu, tra tên rút gọn ưu tiên bản có các bước.

### Kiểm thử trên Engine và HTTP thật

Mỗi dòng chạy trên kho cũ và kho mới, trên Engine trực tiếp lẫn Uvicorn cục bộ. Sau giải nén ZIP thử nội bộ, `GET /health` trả HTTP 200, `ready: true`. Cả 12 lượt `POST /api/v1/chat` trả HTTP 200 và khớp nội dung cùng nguồn với Engine. Các khẳng định hậu kiểm xác nhận từng kết quả theo giới hạn thời gian, bốn công thức đúng ID có bốn bước và nguyên liệu định lượng, cùng ID món thứ hai ở phiên đang dùng.

| # | Câu hỏi | Trước | Sau |
|---|---|---|---|
| 1 | Món nào nấu trong 30 phút? | Thiếu dữ liệu | Sữa chua 10, pancake 20, cá hồi 25 phút |
| 2 | Món nào nấu trong 15 phút? | Thiếu dữ liệu | Sữa chua 10, bông cải xào nấm 15, trứng cuộn 15 phút |
| 3 | Có món nào nấu dưới 15 phút không? | Thiếu dữ liệu | Sữa chua dầm hoa quả mật ong, 10 phút |
| 4 | Cách làm tôm sú hấp sả gừng. | Thiếu dữ liệu | Tôm sú hấp sả gừng tươi, đủ bốn bước |
| 5 | Cách làm cá hồi áp chảo sốt bơ tỏi chanh. | Thiếu dữ liệu | Đúng món, đủ bốn bước |
| 6 | Cách làm trứng cuộn phô mai. | Chỉ có nguyên liệu | Trứng cuộn phô mai bơ tỏi, đủ bốn bước |
| 7 | Cách làm đậu hũ non sốt nấm. | Thiếu dữ liệu | Đậu hũ non sốt nấm xì dầu, đủ bốn bước |
| 8 | Tôi có tôm và sả thì nấu món gì? | Có gợi ý kho cũ | Tôm sú hấp sả gừng tươi đứng đầu, có nguồn |
| 9 | Gợi ý món từ thịt gà trong 30 phút. | Thiếu dữ liệu | Gà cuộn nấm 25, salad ức gà 30 phút |
| 10 | Cách làm món thứ hai. | Hỏi lại vì chưa có món | Đúng salad ức gà trong phiên trước |
| 11 | Bao quan ca da nau chin nhu the nao? | FoodKeeper | FoodKeeper, bản ghi 148 |
| 12 | Xin chào. | Chào hỏi | Chào hỏi |

Bộ unit regression hiện có **12/12 đạt** trên kho gốc với engine mới. `httpx` và dependency kiểm thử được lấy từ môi trường Anaconda có sẵn vào đường dẫn nạp riêng, phiên bản runtime của `.venv` giữ nguyên. Hai phép đo HTTP dưới đây là trung bình 12 lượt cục bộ, gồm nhiều kiểu câu hỏi với nhánh xử lý khác nhau.

| Chỉ số | Kho cũ | ZIP thử đã giải nén |
|---|---:|---:|
| Nạp Engine | 6,75 s | 6,90 s |
| Khởi động Uvicorn đến khi health trả về | 8,64 s | 8,59 s |
| Working set sau nạp, Windows | 225,53 MiB | 225,64 MiB |
| HTTP trung bình | 45,20 ms | 15,39 ms |

Working set cục bộ có dư địa so với 512 MB của Render Free. CPU của gói Free là 0,1 CPU. Cold start, giới hạn bộ nhớ đỉnh và độ trễ trên Linux/Render cần đo trên dịch vụ thật. Các kết quả HTTP ở đây dùng chế độ local, hồi quy Firebase dùng kiểm thử hiện có, với quy trình giữ nguyên cấu hình trong APK. [Giới hạn tài nguyên Render](https://render.com/docs/compute-plans)

### Runtime kiểm thử nội bộ

- `.jupyter-local/phase8/cookmate-runtime-v2-local-check.zip` · **47.591.361 byte**, khoảng **45,39 MiB**.
- SHA-256 `7c712392c35a31adaab3969f9cd2e73af03354185eb1c2de3e38cb082bf4974e`.
- Đã kiểm SHA, giải nén bằng đúng loader triển khai, chạy lại đầy đủ 12 lượt trên bản giải nén. Runtime cũ giữ SHA `3e2e1a194bf43e8b96340494d72bc994ea34a3af6040300ebf773206f5f63a6f`.
- Quyền tái sử dụng 20 công thức để phân phối chưa được nhóm xác nhận. ZIP trên chỉ dùng để kiểm thử nội bộ. File phát hành `cookmate-runtime-v2.zip` đang chờ xác nhận này. Phạm vi cần xác nhận gồm công thức seed và các nguồn cũ được đóng cùng runtime.

Xem lệnh, danh sách file Git và quy trình chuyển Render trong [checkpoint](AI_PHASE_8_CHECKPOINT.md).

### Bộ hồi quy 93 câu của AI.7

Các tiêu chí nguyên bản đạt 93/93 trên kho gốc với engine mới. Trên ZIP thử, 83/93 đạt nguyên trạng, 10 khác biệt gồm sáu câu lọc thời gian trước đây phải báo thiếu dữ liệu và bốn câu loại trừ trước đây chỉ kỳ vọng ID nguồn kho cũ. Đã kiểm tra lại cả 10 câu với kho mới: tất cả trả nguồn tồn tại, mốc thời gian đáp ứng đúng toán tử và nguyên liệu loại trừ không xuất hiện trong danh sách nguồn theo phép so khớp của Engine. Phép kiểm tra loại trừ chỉ dựa vào danh sách nguyên liệu kê khai.
