# 03 · Ma trận Frontend và Backend

A tương thích chức năng ở mức nghiệp vụ, B chồng lấn một phần, C chưa thấy Backend hỗ trợ, D còn thiếu luồng Android, E lệch hợp đồng hoặc hành vi, F xử lý tại Android, G chưa thể kết luận ngay cả trên phạm vi cây mã. Mỗi thao tác Android có đúng một lớp chính. A/B/E không có nghĩa đã gọi API. Các ID B tương ứng 01 và ID F tương ứng 02.

| Android | Thao tác | Lớp | Backend | Căn cứ và khoảng lệch |
| --- | --- | --- | --- | --- |
| F01 | Splash · Khởi động và chờ local | F | — | Màn khởi động, layout và khoảng trễ Android. |
| F02 | Onboarding · Chuyển trang, bỏ qua, tiếp tục | F | — | Giữ UI trợ giúp ban đầu. |
| F03 | Login · Đăng nhập Google | A | B01 | Hai kết quả mẫu, chưa có Firebase token hoặc lỗi mạng. |
| F04 | Login · Dùng thử khách | F | — | Khách là UI mode. Khi nối API chỉ dùng route P/O cho thao tác server. |
| F05 | Thiết lập nickname · Kiểm tra khả dụng | A | B02 | Kiểm tra fixture và debounce, cần dùng kết quả server. |
| F06 | Thiết lập nickname · Lưu nickname lần đầu | A | B03 | Full name cần vào hồ sơ B05, nickname dùng contract setup riêng. |
| F07 | Home · Tab Đang theo dõi | E | B41 | Cờ fixture, khách cũng xem được. Server cần auth, fallback cộng đồng khi chưa theo dõi. |
| F08 | Home · Nhóm Đề xuất, Phổ biến, Nhanh, Khám phá và Xem tất cả | F | — | Phân đoạn tại client, phổ biến là ID biên tập. Không hàm ý thuật toán cá nhân. |
| F09 | Home / Tìm kiếm · Tìm công thức theo tên, mô tả, nguyên liệu | A | B15 | Tìm không dấu cục bộ, server chứa chuỗi không phân biệt hoa thường, cần chốt accent. |
| F10 | Home / Tìm kiếm · Tìm người theo tên/nickname | A | B15 | Fixture dựng từ tác giả công thức, server trả người dùng DB và ID thật. |
| F11 | Tìm kiếm · Ba tab, debounce, xóa truy vấn, bàn phím, kết quả rỗng | F | — | Loading hiện tại là chờ debounce. Trạng thái lỗi mạng cần khi có API. |
| F12 | Tìm kiếm + lọc · Kết hợp tìm theo mọi trường với bộ lọc công thức | E | B15,B16 | /search tìm đa trường nhưng thiếu bộ lọc nâng cao, /recipes lọc nhưng q chỉ title. |
| F13 | Bộ lọc / Danh mục · Chọn một danh mục / Tất cả | A | B10,B16 | Enum mẫu, có API lấy động cần ánh xạ ID. |
| F14 | Bộ lọc · Chọn nhiều chế độ ăn theo OR | A | B11,B16 | Enum, chưa tải danh sách server. |
| F15 | Bộ lọc · Thời gian tối đa và tùy chỉnh hợp lệ | A | B16 | UI nhập phút nguyên dương, server so lte khi >0. |
| F16 | Bộ lọc · Điểm đánh giá tối thiểu | A | B16 | Ngưỡng dương loại công thức chưa đánh giá. DTO cần chuyển averageRating/ratingCount. |
| F17 | Bộ lọc · Loại món chứa dị ứng | E | B06,B16 | Android mặc định bật nếu đã khai báo, Backend mặc định false nếu thiếu query/preset. |
| F18 | Bộ lọc · Mới nhất, điểm cao nhất, nhanh nhất, cũ nhất | E | B16,B30 | Cũ nhất không hợp lệ trong browse/preset đã gắn. Client chỉ sắp đủ chính xác nếu có toàn dataset. |
| F19 | Bộ lọc · Liệt kê và chọn preset | A | B29 | Android chọn payload local; backend cho đọc danh sách riêng của user. |
| F20 | Bộ lọc · Tạo preset có tên | A | B30 | Chuẩn dữ liệu preset cần map, thứ tự Cũ nhất xử lý ở F18. |
| F21 | Bộ lọc · Một mặc định và áp dụng mặc định | E | B30,B32,B16 | Android ưu tiên applied đã lưu. Server lấy mặc định rồi override từng tham số. |
| F22 | Bộ lọc · Tắt mặc định mà giữ preset | A | B16 | Tùy chọn thiết bị có thể chuyển thành useDefaultFilter=false khi gọi. |
| F23 | Bộ lọc · Nháp, đặt lại, áp dụng, đóng không áp dụng | F | — | State trình bày. Đừng để thiết lập server làm thay đổi thao tác đóng nháp. |
| F24 | Danh mục · Xem danh mục và mở kết quả danh mục | A | B10,B16 | Route còn đăng ký nhưng lối vào Home đã gỡ, bộ lọc vẫn tới được. |
| F25 | Chi tiết · Xem mô tả, nguyên liệu, bước và định lượng | A | B17 | Ảnh, ID, trường thời gian cần chuyển từ DTO. |
| F26 | Chi tiết · Kcal theo nguyên liệu và tổng | C | — | DTO và schema không có nguồn kcal. Tổng chỉ tính khi fixture đủ số. |
| F27 | Chi tiết / Home / Tạo món · Độ khó, nhóm Món dễ nấu, chọn độ khó khi tạo | C | — | Backend không lưu/trả difficulty. Đây là dữ liệu sản phẩm, khác việc bố trí nhóm local. |
| F28 | Hướng dẫn nấu · Đi tới/lùi bước, hoàn tất hướng dẫn | F | — | Luồng hiển thị, không ghi món đã nấu. |
| F29 | Hướng dẫn nấu · Bắt đầu, dừng và đặt lại timer | F | — | Bước có timerSeconds, vận hành timer thuộc Android. |
| F30 | Món yêu thích · Đọc trạng thái và bật/tắt | A | B21,B22 | UI local khách có thể bấm, server chỉ ghi khi auth. Phải chốt giữ bookmark khách local hay yêu cầu login. |
| F31 | Món yêu thích · Liệt kê công thức đã lưu | A | B23 | Tập ID cục bộ, server phân trang theo user. |
| F32 | Đánh giá · Xem trung bình và số lượt | A | B17,B46 | Android tính tổng từ fixture và lượt mẫu, lấy số liệu server khi tích hợp. |
| F33 | Đánh giá · Gửi/cập nhật 1–5 sao | A | B47,B48 | Một sao mỗi tài khoản/món. Lần đầu POST, lần sau PUT theo reviewId. |
| F34 | Nhận xét · Đọc/gửi nhiều nhận xét không gắn sao | E | B46,B47,B48 | Backend chỉ comment trong Review, cần rating và mỗi user/món một bản ghi. |
| F35 | Chi tiết · Báo cáo công thức, lý do và nội dung thêm | C | — | Dialog ghi báo cáo phiên mẫu, không có hợp đồng report. |
| F36 | Nhận xét · Báo cáo nhận xét của người khác | C | — | Gắn commentId local, server không có commentId độc lập hoặc API report review. |
| F37 | Chi tiết / Đi chợ · Thêm tất cả nguyên liệu món | E | B36 | Backend mặc định chỉ thêm phần thiếu. Dùng subtractFridge=false để khớp nút hiện tại. |
| F38 | Tạo món · Tạo và lưu công thức | E | B18 | APK dùng ảnh resource/tùy chọn, chấp nhận nguyên liệu tên tự do và định lượng văn bản. Server cần thumbnail, IDs và quantity số. |
| F39 | Tạo món · Nháp, xác nhận bỏ, xem trước | F | — | Toàn bộ là chuẩn bị trước lưu. Chưa phải Draft server. |
| F40 | Tạo món · Chọn ảnh mẫu cho món/bước | F | — | Chọn resource local. B18 yêu cầu giá trị hợp đồng khi xuất bản, xem F38. |
| F41 | Công thức của tôi · Danh sách tất cả món đã lưu trong phiên | B | B04,B09 | GET me có đếm, public profile có tối đa 10 món gần đây, không có list sở hữu đầy đủ. |
| F42 | Tủ lạnh · Xem/tìm danh mục và nhóm nguyên liệu | A | B12,B13,B15 | Danh mục cục bộ, server có query và ID chuẩn. |
| F43 | Tủ lạnh · Đọc tồn kho cá nhân | A | B24 | Không đồng bộ; route server yêu cầu auth. |
| F44 | Tủ lạnh · Tìm và lọc tồn kho đã tải | F | — | FE lọc danh sách riêng từ B24, không cần endpoint khác. |
| F45 | Tủ lạnh · Thêm nguyên liệu catalog hoặc tự đặt tên | E | B25 | Server bắt ingredientId. POST upsert thay lượng theo user/ingredient; FE kiểm tra trùng tên. |
| F46 | Tủ lạnh · Sửa tên/loại, lượng, đơn vị hiển thị, hạn dùng | E | B26 | Server chỉ sửa lượng và hạn UTC datetime; không đổi nguyên liệu, unit theo standardUnit. |
| F47 | Tủ lạnh · Xóa một mục, xác nhận | A | B27 | Cần dùng ID mục của server và xác thực chủ sở hữu. |
| F48 | Tủ lạnh · Chọn/bỏ chọn các mục tồn kho | F | — | Selection UI. |
| F49 | Gợi ý món · Đối chiếu toàn bộ hoặc mục đã chọn, thiếu lượng/không rõ đơn vị | E | B28 | Backend lấy toàn tủ, dùng ID/đơn vị chuẩn và % khớp theo có mặt. Không nhận subset trong POST alias. |
| F50 | Tủ lạnh → Đi chợ · Thêm các mục đang chọn vào Đi chợ | F | — | Orchestration client qua thao tác thêm B35. Hiện tạo 1 mỗi tên và đơn vị rỗng. |
| F51 | Đi chợ · Điểm vào và danh sách cá nhân | A | B34 | Màn có tổng cơ bản, chưa có lọc sourceRecipeId và checked từ API. |
| F52 | Đi chợ · Thêm/gộp mục, số lượng, đơn vị | A | B35 | Backend hỗ trợ customName và master ID. Cần map quy tắc merge. |
| F53 | Đi chợ · Sửa tên, lượng và đơn vị | E | B38 | PATCH cho quantity/unit/note/isChecked, không nhận tên. |
| F54 | Đi chợ · Đánh dấu đã mua | A | B37 | Khi tích hợp dùng isChecked tường minh để tránh toggle lại khi retry. |
| F55 | Đi chợ · Xóa một mục | A | B40 | Xác nhận local; server xóa mục thuộc user. |
| F56 | Hồ sơ · Xem hồ sơ cá nhân, thống kê cơ bản | A | B04 | Thống kê local, chưa lấy hồ sơ DB. |
| F57 | Hồ sơ · Sửa họ tên, nickname và bio | A | B05 | Validation mẫu và payload server không đồng nhất hoàn toàn, không gửi file URI vào avatarUrl. |
| F58 | Hồ sơ · Mở Photo Picker, kiểm tra ảnh, xem trước | F | — | Picker, MIME, 5 MiB, hủy và xem trước do Android. |
| F59 | Hồ sơ · Lưu ảnh app-private và dùng lại khi mở app | F | — | Giữ luồng offline. file URI không phải URL có thể chia sẻ. |
| F60 | Hồ sơ · Có thao tác đổi avatar, chưa upload | B | B08 | Có UI chọn/lưu, chưa có phần multipart, lỗi storage, đồng bộ URL. |
| F61 | Dị ứng · Đọc/tìm danh sách dị ứng, ưu tiên dị nguyên phổ biến | A | B06,B12 | Android lọc trên catalog mẫu, server có cờ isAllergenCommon. |
| F62 | Dị ứng · Chọn và lưu/thay toàn bộ danh sách | A | B07 | Cần ID chuẩn. Luồng dành cho phiên có hồ sơ. |
| F63 | Hồ sơ công khai · Mở hồ sơ, hiển thị tên/nickname/avatar | B | B09 | Backend có bio, stats, recentRecipes, isFollowing; ít trường UI chưa phải lỗi bảo mật. |
| F64 | Thông báo · Danh sách và số chưa đọc | A | B53 | Fixture, server trả inbox user có phân trang và unreadCount. |
| F65 | Thông báo · Đánh dấu một mục đã đọc | A | B54 | Cần ID thật và kiểm tra ownership. |
| F66 | Thông báo · Đánh dấu tất cả đã đọc | A | B55 | Đang áp dụng tập fixture. |
| F67 | Thông báo · Mở nội dung liên quan | B | B53,B17 | Chỉ có target Recipe. Backend còn NEW_FOLLOWER/NEW_REVIEW/NEW_COOKSNAP/SYSTEM, cần map type/data. |
| F68 | Thông báo · Xóa tất cả đã đọc | C | — | Chỉ ẩn fixture theo ID phiên. Không có xóa/ẩn inbox tài khoản trên server. |
| F69 | Cài đặt · Chữ lớn, phiên bản và thông tin chế độ | F | — | Thiết lập hiển thị local, không cần Firebase Remote Config. |
| F70 | Cài đặt · Xác nhận đăng xuất phiên mẫu | F | — | Reset state phiên, hồ sơ và preset Preferences không bị xóa. Firebase sign-out sau tích hợp là SDK client. |
| F71 | Hồ sơ · Nguồn ảnh mẫu và mở ảnh/giấy phép ngoài app | F | — | Đọc credits asset, mở trình xử lý URI. Không phải HTTP client nghiệp vụ. |
| F72 | Toàn ứng dụng · Bottom nav, Back, tabs và fallback thiếu dữ liệu | F | — | Thuộc shell Android. |
| F73 | Hồ sơ khách · Đặt tên/ảnh riêng trên thiết bị | F | — | Hồ sơ khách là local, không phải update tài khoản từ xa. |

## D · Nghiệp vụ Backend chưa có

| Backend | Nghiệp vụ | Lớp |
| --- | --- | --- |
| B14 | Chi tiết nguyên liệu độc lập | D |
| B19 | Sửa công thức đã lưu | D |
| B20 | Xóa công thức | D |
| B31 | Cập nhật preset đã lưu | D |
| B33 | Xóa preset | D |
| B39 | Xóa hàng loạt mục đã mua | D |
| B42 | Theo dõi người dùng | D |
| B43 | Bỏ theo dõi người dùng | D |
| B44 | Danh sách người theo dõi | D |
| B45 | Danh sách người đang theo dõi | D |
| B49 | Xóa review của mình | D |
| B50 | Danh sách ảnh Cooksnap | D |
| B51 | Tạo Cooksnap | D |
| B52 | Xóa Cooksnap | D |
| B56 | Đăng ký token thiết bị | D |
| B57 | Hủy token thiết bị | D |
| B58 | Đọc Remote Config | D |
| B59 | Xuất bản Remote Config (ADMIN) | D |

Các cạnh B dùng để tính bao phủ có ý nghĩa luồng UI tương ứng. Ví dụ `F41→B04/B09` còn thiếu danh sách đầy đủ, không tạo thêm nghiệp vụ Backend. B35 có CTA tương đương từ Đi chợ và Tủ lạnh, B36 được nối với nút thêm từ công thức, nhưng Android chưa có biến thể chỉ thêm phần thiếu và nhân khẩu phần. `B58/B59` xuất hiện ở danh mục khoảng trống kỹ thuật và quản trị, chưa mặc định là màn bắt buộc cho người dùng CookMate.

