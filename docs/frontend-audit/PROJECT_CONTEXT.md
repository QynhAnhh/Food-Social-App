# CookMate · Ngữ cảnh dự án

Phase 3.11 dùng RecipeRating và RatingGold ở Android. RecipeInteractions lưu review theo khóa công thức/tài khoản, ảnh trong filesDir. Độ khó đã bỏ khỏi UI và model. Home phân nhóm món nhanh theo thời gian. Ảnh review giới hạn cục bộ 3 ảnh, mỗi ảnh tối đa 5 MB.

Phase 3.10 bỏ ảnh nguyên liệu, kcal, Cộng đồng và Bài đăng trên hồ sơ. Kho chia sẻ cục bộ giữ dữ liệu cũ, bản chia sẻ mới liên kết công thức gốc và khóa tài khoản. Xem [bàn giao](FRONTEND_HANDOVER.md).

Ảnh nguyên liệu Android dùng mapping drawable tập trung trong SamplePhotoResources.kt, tra từ catalogId/ID hoặc tên chuẩn hóa qua SampleIngredients.kt. IngredientThumbnail tái sử dụng ảnh đóng gói ở các màn liên quan. Nguồn và giấy phép trong assets/sample-photo-credits.tsv.

Phase 3.7 + 3.8 dùng PublicCookScreen cho hồ sơ cá nhân/công khai theo ID, ProfileScreen cho quản lý, CommunityStore cho bài thành quả cục bộ. Feed theo dõi lọc theo ID tác giả, bài thành quả giữ recipeId gốc. Chưa tích hợp API. Công thức tự tạo hiện phụ thuộc state phiên khi mở lại bài sau restart.

Root Android là `android/`. Mã Kotlin ở `android/app/src/main/java/com/foodsocial/app/` và test JVM ở `android/app/src/test/`.

| Khi làm việc với | Bắt đầu tại |
| --- | --- |
| Điểm vào, route, back stack | `MainActivity.kt`, `navigation/{AppDestination,AppNavHost}.kt` |
| UI và token | `features/`, `core/designsystem/`, `ui/theme/` |
| Dữ liệu mock | `domain/model/`, `data/local/`; `PersonalCookingState` quản lý nháp, công thức, mua sắm và tương tác mẫu; `FridgeInventory` lưu số lượng, đơn vị, hạn dùng và lựa chọn |
| Chức năng đã bàn giao và số liệu | [Tiến độ hiện tại](CURRENT_PROGRESS.md), [danh mục màn hình baseline](FRONTEND_SCREEN_INVENTORY.md), [ma trận Frontend–Backend](FRONTEND_BACKEND_COVERAGE.md) |

## Hợp đồng và quyết định kiến trúc

- Backend dùng Express/TypeScript, Prisma/PostgreSQL, Firebase và Cloudinary. Nguồn kiểm toán là ref chỉ đọc `origin/develop@c00c1c5`; dùng router/controller để xác nhận đường dẫn và quyền. Prefix `/api/v1`; Google thực tế là `POST /auth/google`, trong khi tài liệu cũ ghi `/auth/google-login`. [Cấu trúc dự án](PROJECT_STRUCTURE.md) · [Danh mục API](BACKEND_API_INVENTORY.md).
- Android hiện dùng fixture và state cục bộ. ID danh mục/nguyên liệu mẫu chưa xác nhận là ID production; ảnh công thức có thể dùng tài nguyên APK hoặc Photo Picker; ảnh theo bước dùng tài nguyên APK. Kiểm tra nickname lần đầu 3–30 ký tự; kiểm tra khả dụng và chỉnh sửa 3–20.
- Sau cleanup trước bước 3, thêm nguyên liệu Tủ lạnh theo danh mục và cập nhật theo ID. Khi sửa mục chỉ đổi lượng/hạn, lưu hạn mới dạng UTC ISO. Gợi ý lấy toàn bộ tủ và chấm theo số nguyên liệu khớp. Dữ liệu mẫu chưa chuẩn đơn vị vẫn có chú thích khi không đối chiếu được. Hẹn giờ theo bước dùng thời gian đơn điệu và hỗ trợ tạm dừng, đặt lại.

Tiến độ, kiểm thử và ảnh cụ thể nằm trong báo cáo từng giai đoạn. Phạm vi các giai đoạn tiếp theo nằm trong [kế hoạch](UI_IMPLEMENTATION_PLAN.md).

Bản chỉnh sửa trước giai đoạn 4 dùng SharedPreferences theo tài khoản mẫu cho hồ sơ, dị ứng và bộ lọc. Avatar dùng thư mục riêng Android. Android đã gỡ route Nhật ký. [Báo cáo phản hồi nhóm trưởng](LEADER_FEEDBACK_REPORT.md).

Review cục bộ gồm sao và nhận xét tùy chọn trong cùng bản ghi. Duyệt có bộ lọc tìm theo tên, loại dị ứng mặc định bật theo hồ sơ nếu thiếu lựa chọn, preset mặc định còn bật được ưu tiên khi mở luồng mới. Đã loại bỏ báo cáo công thức, báo cáo nhận xét, xóa thông báo đã đọc, Nhật ký và kiểu sắp xếp Cũ nhất. Giữ Kcal, Độ khó và Món dễ nấu. Chưa tích hợp API thật. [Báo cáo cleanup](FRONTEND_CLEANUP_REPORT.md).

Avatar dùng thư mục riêng lâu dài. Ảnh công thức chọn từ thiết bị dùng cache cục bộ trong phiên mẫu. URI nội bộ nằm ở trường riêng với thumbnailUrl và chưa qua upload. [Sẵn sàng giai đoạn 3](PHASE_3_READINESS.md).

## Giai đoạn 3 · Android cục bộ

Công thức cá nhân gắn ID tài khoản mô phỏng trong ViewModel. Tạo và chỉnh sửa có bản nháp độc lập. Sửa giữ ID công thức và các màn đọc cùng state. Preset SharedPreferences giữ ID, một mặc định và lựa chọn dị ứng tường minh. Xóa hàng loạt Đi chợ chỉ loại mục đã mua. Dữ liệu công thức và Đi chợ vẫn theo vòng đời state cục bộ trong phiên. Chưa tích hợp API. Cách lưu nhiều nguồn Đi chợ chờ chốt do controller và schema khác nhau. [Báo cáo](PHASE_3_REPORT.md).
## Phase 3.1 · Phản hồi nhóm trưởng

Home tách Đang theo dõi theo tài khoản mẫu và Đề xuất. Form dùng danh mục Backend, đơn vị chuẩn nguyên liệu, số lượng thập phân và ảnh Photo Picker. Công thức mới chưa có độ khó. Bước giữ timerSeconds, ghi chú và URI ảnh trong state Android. Hồ sơ giữ khóa tài khoản khi sửa nickname và cập nhật tác giả trên món cá nhân. [Báo cáo](PHASE_3_1_REPORT.md).

## Phase 3.4 · Ảnh công thức

RecipeImage dùng ảnh URI cục bộ, thumbnail HTTPS, drawable mẫu và placeholder. Ảnh mẫu đóng gói offline, ghi nguồn tại sample-photo-credits.tsv. Chưa nối API công thức. [Báo cáo](RECIPE_IMAGES_REPORT.md).

## Phase 3.6 · Hồ sơ công khai

PublicCook mang ID cục bộ ổn định. Recipe mang authorId và isPublic. Quan hệ theo dõi lưu theo tài khoản mẫu; hồ sơ và Following dùng chung state. [Báo cáo](PHASE_3_6_REPORT.md).
