# CookMate · Phase 3.1

Nhánh feature/ui-food-screen tại 78b59b4. Android dùng state cục bộ. Backend được đọc tại worktree và tại origin/develop@c00c1c5, cả hai ở chế độ chỉ đọc.

| Nhóm | Kết quả |
| --- | --- |
| A · Trang chủ | Material 3 hiển thị Đang theo dõi và Đề xuất. Đang theo dõi lọc theo tác giả trong dữ liệu mẫu của tài khoản có sẵn. Khách và tài khoản mới có trạng thái phù hợp. Đề xuất giữ Món dễ nấu, tìm kiếm và bộ lọc. |
| B · Chi tiết | Bỏ tiêu đề Đánh giá cộng đồng và khối rỗng kèm divider. Giữ biểu mẫu, điểm trung bình, lượt đánh giá, nhận xét và rào đăng nhập. Nút Chi tiết công thức cuộn tới nguyên liệu trong màn hiện tại. |
| C · Tạo và sửa công thức | Form bỏ danh mục trang trí, ô chọn độ khó và lựa chọn ảnh mẫu. Nhóm danh mục giữ nguyên. Độ khó đã có vẫn hiển thị. Công thức mới chưa có độ khó. Photo Picker hỗ trợ chọn, xem, đổi và xóa ảnh bìa. |
| D · Nguyên liệu | Tên tra cứu trong danh mục, số lượng thập phân, dropdown đơn vị chuẩn và ghi chú riêng. Giữ dữ liệu cũ và Kcal khi tên/định lượng không đổi. |
| E · Bước nấu | Mô tả nhiều dòng, số thứ tự, thời gian tính bằng giây, ghi chú và Photo Picker theo từng bước. Xóa bước cập nhật chỉ số và giữ ảnh/hẹn giờ của bước còn lại. |
| F · Hồ sơ | Ảnh hiện tại hoặc avatar trung tính, nút Thay đổi ảnh đại diện, Họ và tên và Nickname. Kiểm tra tên/nickname theo hợp đồng, kiểm tra ảnh PNG/JPG/WebP tối đa 5 MB, xác nhận khi bỏ thay đổi. Tên cập nhật trên các công thức thuộc tài khoản cục bộ. |

## Hợp đồng cần lưu ý

- Backend trên origin/develop đăng ký GET /api/v1/social/feed và /news-feed có auth, scope=following hoặc all. Khi chưa theo dõi, controller trả món mới kèm isFollowingEmpty. Android dùng dữ liệu mẫu, tách trạng thái rỗng khỏi danh sách Đề xuất theo yêu cầu. Chưa thấy endpoint đề xuất Home cá nhân hóa riêng. Fridge recommendations dành cho Tủ lạnh.
- Social API nhận rating 1–5 và comment tùy chọn tối đa 1000; POST yêu cầu đăng nhập và mỗi người có một đánh giá trên món, PUT sửa theo reviewId. Android giữ cùng nghiệp vụ bằng state mẫu.
- Recipe transaction nhận categoryId, ingredientId, quantity và note. Đơn vị chuẩn đọc từ ingredient.standardUnit. Android không quy đổi hoặc tự gán đơn vị mới. Category ID và ingredient ID mẫu cần đối chiếu với dữ liệu server khi tích hợp.
- Bước nấu nhận instruction, timerSeconds và imageUrl. Ghi chú riêng và URI ảnh cục bộ là dữ liệu Android. Ảnh bìa URI cục bộ tách khỏi thumbnailUrl. Upload và kiểm tra nickname khả dụng toàn hệ thống chờ tích hợp.
- Users controller quy định nickname 3–20 ký tự ASCII chữ, số, chấm và gạch dưới, họ tên tối đa 80 ký tự. Hồ sơ vẫn lưu theo khóa tài khoản cục bộ.
- Phương án nghiệm thu cho nút Chi tiết công thức là cuộn tới nguyên liệu. Cần nhóm trưởng xác nhận điểm đến nếu muốn đặt nút ở điểm vào khác.

## Tệp Android thay đổi

- HomeRecipeSection.kt, HomeScreen.kt, AppNavHost.kt.
- RecipeDetailScreen.kt, RecipeFeedback.kt, CookingGuideScreen.kt.
- RecipeCreationScreen.kt, RecipeDraft.kt, Recipe.kt, RecipeComponents.kt, PersonalCookingState.kt.
- EditProfileScreen.kt, ProfileComponents.kt, ProfileScreen.kt.
- Test RecipeAndFridgeTest.kt và PersonalCookingStateTest.kt.

## Bảo toàn và Git

Giữ dị ứng, tìm kiếm, preset, Tủ lạnh, Đi chợ, Yêu thích, quyền sửa/xóa món, lưu nháp, Kcal, Độ khó và hẹn giờ. Nhật ký, báo cáo công thức/nhận xét, xóa thông báo đã đọc và hàng danh mục cũ vẫn vắng mặt. AGENTS.md và design-reference/ có từ trước và được giữ nguyên. Không commit, push, đổi nhánh hoặc sửa Backend. Giai đoạn 4 chờ nghiệm thu và giao phạm vi.

## Kiểm thử


- Build debug cuối và toàn bộ unit test chạy thành công trực tiếp với cấu hình dự án. 21 đạt, 0 thất bại, 0 lỗi. Bản chạy đầu dùng Gradle init cục bộ để đọc bản sao vì file build khi bắt đầu có tiền tố lỗi. Tiền tố đã biến mất trong quá trình làm việc và file không còn Git diff cuối; đợt chỉnh Android này không ghi vào file đó.
- Lint offline đã chạy đến lintAnalyzeDebug và thiếu dependency com.android.tools.lint:lint-gradle:32.4.1.
- APK debug ở android/app/build/outputs/apk/debug/app-debug.apk.
- Emulator Small_Phone xác nhận chuyển hai tab Home, thấy Món dễ nấu và nhãn Độ khó, và xác nhận tab theo dõi của khách hiển thị hướng dẫn đăng nhập. Trong chi tiết đã xác nhận nút cuộn tới nguyên liệu, tổng Kcal của món mẫu, tiêu đề/khối đánh giá thừa đã bỏ và tài khoản mẫu gửi sao kèm nhận xét được.
- Emulator đã chọn/đổi/xóa ảnh bìa, điền lượng 1,5 và chọn đơn vị chuẩn, nhập mô tả, 120 giây, ghi chú, chọn ảnh bước và lưu món qua màn xem trước.

- Emulator đã chọn ảnh đại diện, xem trước, đổi họ tên và nickname, lưu và kiểm tra hồ sơ hiển thị dữ liệu mới. Các lựa chọn avatar mẫu đã bỏ khỏi form.

- Hướng dẫn nấu trên emulator đã chạy, tạm dừng và đặt lại hẹn giờ mẫu 2:00. Đã bật Yêu thích và kiểm tra điểm vào Tủ lạnh, Đi chợ và bộ lọc.
- Khi mở lại form sửa, emulator thấy định lượng, ghi chú và ảnh bước được điền sẵn. Kịch bản tự động chưa xác nhận thao tác lưu lần hai vì không cuộn được đến đúng nút Xem trước. Unit test cập nhật cùng ID và kiểm tra dữ liệu bước đã đạt.
- Chưa chạy đủ các nhánh chọn ảnh lỗi/hủy, chỉnh sửa hồ sơ rồi bỏ thay đổi, xóa nguyên liệu/bước qua UI, CRUD Tủ lạnh/Đi chợ và toàn bộ preset trên emulator. Logic đơn vị, số lượng, giữ dữ liệu bước khi xóa bước khác, quyền sửa món, bộ lọc và Đi chợ có unit test.

## Ảnh emulator

- [A · Trang chủ Đang theo dõi](screenshots/phase-3-1/a-home-following.png)
- [B · Chi tiết công thức](screenshots/phase-3-1/b-recipe-detail.png)
- [C · Ảnh bìa công thức](screenshots/phase-3-1/c-recipe-photo.png)
- [D · Trường nguyên liệu](screenshots/phase-3-1/d-ingredient-fields.png)
- [E · Trường bước nấu](screenshots/phase-3-1/e-step-fields.png)
- [F · Chỉnh sửa hồ sơ](screenshots/phase-3-1/f-edit-profile.png)
