# Phase 3.9 · Ảnh nguyên liệu

Đã chọn **57 ảnh thật mới** từ 196 ứng viên của 99 nguyên liệu, giữ **36 ảnh cũ**. Hiện có **93/135 nguyên liệu có ảnh (68.9%)**, còn **42** mục dùng hiển thị mặc định. Cần thêm **15 ảnh** để đạt 80%. Ảnh mới tổng cộng **666,878 byte**. Có ảnh ở cả 13 danh mục.

## Nguồn và kiểm tra lô ảnh

Đã mở năm bảng ảnh và đối chiếu toàn bộ 196 ứng viên với tên, nguồn và credits cục bộ. Bỏ những ảnh sai chủ thể, món phối nhiều thành phần không nhận diện rõ, ảnh chỉ thấy hộp đựng hoặc ảnh chất lượng thấp. Một số ảnh được chọn thể hiện đúng nguyên liệu ở trạng thái đã nấu hoặc sơ chế, chẳng hạn bắp nướng và mực phơi. Ảnh mới giữ tỷ lệ và WebP từ nguồn tải, cạnh dài tối đa 256 px, từng tệp dưới 50 KB.

Đối chiếu mã nguyên liệu, credit và license theo từng mục. Kiểm tra tính duy nhất của nguồn và SHA-256 với ảnh đã tích hợp. Nguồn, tác giả, giấy phép và thông tin chuyển đổi nằm trong `android/app/src/main/assets/sample-photo-credits.tsv`. Giữ giấy phép gốc cho các bản thu nhỏ. Không tải lại tệp.

## Bao phủ

| Danh mục | Tổng | Ảnh cũ | Ảnh thêm | Bao phủ |
| --- | ---: | ---: | ---: | ---: |
| Rau | 17 | 6 | 6 | 12/17 (70.6%) |
| Củ | 10 | 3 | 6 | 9/10 (90.0%) |
| Quả | 19 | 10 | 6 | 16/19 (84.2%) |
| Thịt | 11 | 1 | 3 | 4/11 (36.4%) |
| Cá | 9 | 2 | 6 | 8/9 (88.9%) |
| Hải sản | 8 | 2 | 4 | 6/8 (75.0%) |
| Trứng | 4 | 0 | 3 | 3/4 (75.0%) |
| Sữa | 5 | 2 | 2 | 4/5 (80.0%) |
| Nấm | 6 | 2 | 1 | 3/6 (50.0%) |
| Đậu | 8 | 3 | 4 | 7/8 (87.5%) |
| Ngũ cốc | 11 | 2 | 3 | 5/11 (45.5%) |
| Gia vị | 19 | 2 | 8 | 10/19 (52.6%) |
| Khác | 8 | 1 | 5 | 6/8 (75.0%) |

## Còn thiếu

- **Rau**. Bắp cải (`cabbage`), Thì là (`dill`), Húng quế (`basil`), Bông cải xanh (`broccoli`), Bông cải trắng (`cauliflower`).
- **Củ**. Su hào (`kohlrabi`).
- **Quả**. Đu đủ (`papaya`), Bí đỏ (`pumpkin`), Su su (`chayote`).
- **Thịt**. Thịt heo (`pork`), Thịt vịt (`duck`), Thịt heo bằm (`minced-pork`), Sườn heo (`pork-ribs`), Đùi gà (`chicken-thigh`), Thịt trâu (`buffalo`), Thịt dê (`goat`).
- **Cá**. Cá (`fish`).
- **Hải sản**. Tôm (`shrimp`), Ốc (`snail`).
- **Trứng**. Trứng cút (`quail-eggs`).
- **Sữa**. Bơ lạt (`butter`).
- **Nấm**. Nấm hương (`shiitake`), Nấm kim châm (`enoki`), Nấm đùi gà (`king-oyster`).
- **Đậu**. Đậu đen (`black-beans`).
- **Ngũ cốc**. Yến mạch (`oats`), Bột mì (`flour`), Bún tươi (`rice-noodles`), Bánh phở (`pho-noodles`), Miến (`vermicelli`), Mì trứng (`egg-noodles`).
- **Gia vị**. Dầu ăn (`oil`), Đường (`sugar`), Tiêu (`pepper`), Gừng (`ginger`), Sả (`lemongrass`), Giấm (`vinegar`), Nghệ (`turmeric`), Mắm tôm (`shrimp-paste`), Lá chanh (`lime-leaves`).
- **Khác**. Bánh tráng (`rice-paper`), Rong biển (`seaweed`).

## Tích hợp

Bổ sung drawable và mapping theo ID tại SamplePhotoResources.kt. Ảnh mới tự dùng chung qua IngredientThumbnail tại Tủ lạnh, tìm kiếm danh mục, Quản lý nguyên liệu, form tạo công thức, chi tiết, Cộng đồng, mua sắm và danh sách dị ứng. Giữ metadata nguyên liệu và 36 tệp gốc. Giữ toàn bộ ứng viên ở thư mục người dùng cung cấp.

## Lịch sử trước khi có ảnh ứng viên

Lần đầu đã xác minh 36 ảnh, build debug và chạy 30/30 unit test. Emulator trước đó kiểm tra ảnh Thịt bò và placeholder Cà rốt. Đợt này Cà rốt đã có ảnh.


## Build, unit test và Git

- Gradle `:app:assembleDebug :app:testDebugUnitTest` thành công trên bản tích hợp. XML xác nhận 30/30 unit test đạt.
- Kiểm tra toàn bộ 93 drawable và 93 dòng ingredient credits, không có khóa dư hoặc thiếu. Tổng dung lượng 1.230.466 byte, ảnh mới lớn nhất 22.936 byte.
- `git diff --check` đạt. Nhánh `feature/ui-food-screen`, HEAD `a9016f1`. Giữ thay đổi có sẵn. Backend, Database và AI Python không có thay đổi. Chưa commit, push, merge hoặc bắt đầu Phase 4.
- Emulator ở chế độ máy bay, tắt Wi-Fi và dữ liệu di động. Đã xem trực tiếp [ảnh Cà rốt mới](screenshots/phase-3-9/carrots-with-photo-offline.png) và [placeholder Bắp cải cạnh ảnh Đậu bắp/Bắp](screenshots/phase-3-9/cabbage-placeholder-offline.png) tại danh mục Tủ lạnh. Đã phục hồi kết nối. Các màn hình còn lại được kiểm tra qua mapping chung và build, chưa chạy từng màn trên emulator.
