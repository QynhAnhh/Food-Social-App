# CookMate · Đợt chỉnh sửa theo phản hồi nhóm trưởng

Nhánh `feature/ui-food-screen` · PR #9 · HEAD lúc bắt đầu `56728d2`. Phạm vi gồm bảy yêu cầu frontend trước giai đoạn 4.

## Thay đổi giao diện và hành vi

| Yêu cầu | Triển khai |
| --- | --- |
| Bộ lọc | Tám nhóm đúng thứ tự, chân bảng chứa Đặt lại và Áp dụng, phần nội dung cuộn. Áp dụng kết hợp danh mục, chế độ ăn theo OR, phút tối đa, điểm tối thiểu, dị ứng và thứ tự. Bản nháp giữ riêng với kết quả đã áp dụng. Khi có hồ sơ dị ứng, giá trị tự động bật trừ khi cấu hình chọn tắt. Đối chiếu ID trước và dùng tên đã chuẩn hóa cho dòng thiếu ID. Sửa dị ứng dùng màn hồ sơ hiện có. |
| Bộ lọc cá nhân | Lưu theo tài khoản mẫu trong SharedPreferences. Chọn preset nạp lại cấu hình, gồm chế độ thời gian tùy chỉnh. Chỉ một preset mặc định. Tắt mặc định và nhấn Áp dụng giữ nguyên preset. Cấu hình đã áp dụng giữ khi mở lại. |
| Tìm kiếm Home | Một SearchScreen có ba tab, debounce 250 ms, nút xóa truy vấn và nhóm kết quả riêng. Người dùng mẫu lấy từ tác giả công thức mẫu. Hồ sơ công khai chỉ hiện tên, nickname và avatar mẫu. Tra cứu nội bộ, có trạng thái nhập, chờ debounce và rỗng. |
| Tìm kiếm Tủ lạnh | Ô tìm chọn nguồn giữa Danh mục và Trong tủ lạnh, luôn dùng placeholder nguyên liệu. Form thêm gợi ý từ danh mục riêng. Luồng CRUD, số lượng, đơn vị, hạn và gợi ý công thức tiếp tục dùng FridgeInventory. |
| Chi tiết công thức | Chọn 1–5 sao, gửi và cập nhật một lượt theo tài khoản và món. Điểm tổng hợp dùng số lượt mẫu đã khai báo và giá trị chưa làm tròn khi lọc. Nhận xét kiểm tra nội dung, hiện avatar/tên và thời gian. Báo cáo mở theo công thức hoặc ID nhận xét cụ thể, yêu cầu có lý do, có Hủy và ghi nhận trong phiên mẫu. Khách cần đăng nhập để tương tác. |
| Nhật ký | Gỡ CTA, màn hình, route, mục Đi chợ, model, state, fixture thông báo và test chuyên biệt. Đi chợ tiếp tục dùng route utilities rồi mở danh sách mua sắm. |
| Avatar và Home | Photo Picker kế bên avatar, kiểm tra JPG/PNG/WebP và 5 MB, xem trước tròn, lưu ảnh trong thư mục riêng của ứng dụng. Hồ sơ và nhận xét của chính người dùng dùng ảnh đã lưu. Home bỏ hai hàng danh mục và lối tắt Tủ lạnh, giữ tìm kiếm, bộ lọc, các phần công thức và điều hướng đáy. |

## Route

- `recipe-search` và `recipe-search-filters` dùng chung SearchScreen. Điểm vào thứ hai mở tab Công thức và bảng lọc.
- Thêm `public-profile/{nickname}` cho tài khoản mẫu. `settings/allergies` mở được từ bảng lọc và quay lại màn đang chỉnh sửa.
- Xóa `food-diary?entry={entryId}` và các đích Nhật ký tương ứng của thông báo.
- Giữ năm điểm vào đáy `home`, `fridge`, `create`, `utilities`, `profile`.

## Hợp đồng đã đối chiếu

Đọc router, controller hoặc inventory tại ref chỉ đọc `origin/develop@c00c1c5` và ghi nhận phạm vi sau.

| API dưới /api/v1 | Đối chiếu Android |
| --- | --- |
| `GET /categories`, `GET /dietary-regimes` | Danh mục dạng id/name/slug/iconUrl, chế độ ăn dạng id/name/slug/description. Enum miền hiện có dùng ID mẫu và nhãn hiển thị. Cần đối chiếu ID production khi tích hợp. |
| `GET /recipes` | Controller dùng OR với dietaryRegimeIds, điều kiện lte/gte, loại dị ứng theo ID. Controller mặc định excludeAllergies=false khi thiếu query và preset, trong khi helper recipe.filter.ts mặc định true. Android theo yêu cầu nhóm trưởng. API duyệt và preset hiện có newest/rating/cooking_time. Oldest hỗ trợ cục bộ, cần thống nhất hợp đồng API khi tích hợp. |
| `GET /search`, `GET /users/:nickname`, `GET /ingredients` | Search API có các kiểu công thức, người dùng, nguyên liệu. Android Home dùng hai nhóm công thức/người, danh mục nguyên liệu phục vụ biểu mẫu tủ lạnh. Hồ sơ công khai chỉ dùng trường công khai. |
| `GET/PUT /users/me/allergies`, `GET/POST/PUT/DELETE /saved-filters`, `PATCH /saved-filters/:id/default` | Dị ứng và preset dùng hồ sơ/kho cục bộ. Tên preset tối đa 60 ký tự và chỉ một mặc định. |
| `GET/POST /social/recipes/:recipeId/reviews`, `PUT/DELETE /social/recipes/:recipeId/reviews/:reviewId` | Backend review có rating bắt buộc và comment tùy chọn, một review mỗi tài khoản. Android có hai thao tác sao/nhận xét riêng trong ViewModel mẫu. Cần thống nhất cách ánh xạ một review và khu vực nhiều nhận xét trước khi kết nối. |
| Báo cáo | Router đã đối chiếu chưa có endpoint báo cáo công thức/nhận xét và chưa có danh mục lý do. Android dùng lý do mẫu, ghi trong bộ nhớ và giữ nguyên nội dung được báo cáo. |
| `PUT /users/me`, `POST /users/avatar` | Backend có multipart avatar. Bản này giữ dữ liệu trong kho Android theo tài khoản mẫu và đọc lại khi vào tài khoản. |

## Phạm vi lưu trữ

- Hồ sơ, ID dị ứng, avatar và preset lưu cục bộ. Khóa tài khoản mẫu lấy từ nickname ban đầu hoặc phiên khách.
- Sao, nhận xét và báo cáo trong ViewModel của phiên chạy. Mốc ngày của fixture được gán theo thứ tự bộ mẫu để dùng cả Mới nhất và Cũ nhất. Điểm mẫu đã có được giữ và bổ sung tổng số lượt tương ứng; món chưa có điểm giữ trạng thái chưa đánh giá.
- Lọc dị ứng phụ thuộc danh sách nguyên liệu của công thức. Các ID mẫu và danh sách nguyên liệu chưa đầy đủ cần được xác minh khi chuyển nguồn dữ liệu.

## Danh sách tệp

Đường dẫn Kotlin bên dưới tính từ `android/app/src/main/java/com/foodsocial/app/`.

| Thao tác | Tệp |
| --- | --- |
| Thêm | `features/search_filter/FilterStore.kt`, `features/recipe_detail/RecipeFeedback.kt`, `features/recipe_detail/RecipeInteractions.kt`, `android/app/src/test/.../phase2/LeaderFeedbackTest.kt`. |
| Sửa dữ liệu | `data/local/SampleRecipes.kt`, `data/local/VietnameseRecipes.kt`, `domain/model/Recipe.kt`, `features/recipe_creation/RecipeDraft.kt`. |
| Sửa UI/state | `features/feed/HomeScreen.kt`, `features/search_filter/{RecipeFilterSheet,SearchScreen}.kt`, `features/smart_fridge/{SmartFridgeScreen,IngredientEditorSheet}.kt`, `features/profile/{AvatarPhoto,EditProfileScreen,ProfileComponents}.kt`, `features/recipe_detail/RecipeDetailScreen.kt`, `features/utilities/{PersonalCookingState,UtilitiesScreen}.kt`, `features/notification/{NotificationScreen,SampleNotifications}.kt`. |
| Sửa route/test | `navigation/{AppDestination,AppNavHost}.kt`, `android/app/src/test/.../utilities/PersonalCookingStateTest.kt`. |
| Xóa | `domain/model/FoodDiaryEntry.kt`, `features/food_diary/FoodDiaryScreen.kt`. |
| Tài liệu | `LEADER_FEEDBACK_PROGRESS.md`, `LEADER_FEEDBACK_REPORT.md`, `CURRENT_PROGRESS.md`, `NEXT_TASKS.md`, `PROJECT_CONTEXT.md`. Không tìm thấy `COOKMATE_MASTER_CONTEXT.md` trong worktree. |

## Kiểm tra

- `:app:assembleDebug :app:testDebugUnitTest --offline` thành công. 14/14 test đạt, gồm 4 test hồi quy mới về lọc kết hợp, thứ tự, thời gian tùy chỉnh, cập nhật sao và đối tượng báo cáo.
- APK ở `android/app/build/outputs/apk/debug/app-debug.apk`.
- Lint offline dừng ở dependency `material-icons-extended-desktop:1.7.8` chưa có trong cache. Lint online dừng ở lỗi chứng chỉ PKIX khi kết nối kho Maven. Thử kho Windows cũng không thành công vì JBR không khởi tạo được ngữ cảnh SSL.

## Smoke test trên emulator

Thiết bị Small_Phone emulator-5554, khung 640 × 1280 px ở mật độ 320 dpi, chiều rộng **320 dp**. Thao tác UI qua ADB và UI Automator. [Ảnh nghiệm thu](screenshots/leader-feedback/).

| Luồng | Quan sát thực tế |
| --- | --- |
| Home và truy cập | Qua onboarding, đăng nhập tài khoản mẫu cũ, cuộn Home. Hai hàng danh mục và lối tắt Tủ lạnh đã biến mất. Thanh tìm kiếm, nút Lọc và năm mục điều hướng còn hiển thị. |
| Bộ lọc | Mở bảng khi hồ sơ chưa có dị ứng, chọn Bữa chính, lưu Trứng gà qua màn chọn dị ứng rồi quay lại. Bữa chính vẫn được chọn và Switch dị ứng bật. Nhập thời gian tùy chỉnh bằng 0 hiện lỗi và nút Áp dụng ở trạng thái vô hiệu. |
| Preset | Tắt lọc dị ứng, lưu cấu hình Các loại bánh thành mặc định, áp dụng và thấy kết quả rỗng. Mở lại, tắt mặc định, áp dụng và thấy danh sách công thức trở lại. Chọn preset rồi đóng bảng để xác nhận kết quả giữ nguyên. Mở lại, áp dụng preset và đặt lại để xác nhận hai hành động cập nhật kết quả đúng. |
| Tìm kiếm và công thức | Mở tìm kiếm từ Home, xác nhận hai nhóm kết quả đồng thời với truy vấn `an`, đổi qua cả ba tab, tìm Bếp CookMate và mở hồ sơ công khai. Xóa truy vấn, tìm Phở bò tại nhà, mở chi tiết, mở rồi hủy báo cáo công thức, gửi 5 sao rồi đổi thành 4 sao với tổng lượt giữ ở 1, gửi nhận xét, chọn báo cáo nhận xét mẫu và thấy thông báo ghi nhận cục bộ. |
| Tài khoản khách | Vào phiên khách, tìm và mở Phở bò. Nút Báo cáo yêu cầu đăng nhập và phần đánh giá/nhận xét hiện thông báo đăng nhập. |
| Tủ lạnh | Tìm không dấu `ca chua` và thấy nguyên liệu Cà chua trong Danh mục. Bấm thẻ để thêm vào tủ, số mục tồn kho tăng lên 1. Kiểm tra kết quả ở tab Trong tủ lạnh, mở gợi ý món và quay lại Home. |
| Điều hướng hồi quy | Mở Đi chợ và danh sách mua sắm, mở Tạo món và quay lại, vào Món yêu thích từ Hồ sơ. Nhật ký vắng trong Đi chợ và không còn tham chiếu trong mã nguồn ứng dụng. |
| Avatar | Mở rồi hủy Photo Picker, thử PNG quá 5 MB và thấy lỗi, chọn PNG hợp lệ, xoay màn hình khi đang sửa tên và có ảnh nháp, lưu và thấy avatar mới trong Hồ sơ. Cài APK cuối, khởi động lại, vào lại tài khoản mẫu và xác nhận ảnh cùng tên đã lưu vẫn hiển thị. |

## Phần kiểm thử còn lại

- Các ngưỡng thời gian, OR giữa chế độ ăn, điểm tối thiểu, bốn kiểu sắp xếp và báo cáo đúng ID có bằng chứng unit test. Chưa chạy riêng mọi tổ hợp chip và từng thứ tự trên emulator.
- Chưa kiểm thử trên thiết bị vật lý. Các khác biệt hợp đồng về Cũ nhất, review và báo cáo cần được thống nhất trước khi tích hợp ở giai đoạn sau.

## Phạm vi Git

Backend giữ nguyên. HEAD và nhánh giữ nguyên, các thay đổi của lượt này nằm trong worktree. `sample-photo-credits.tsv` và `design-reference/` có thay đổi từ trước.

## Kiểm thử bổ sung sau khi mở lại phiên

Chạy trên emulator API 37, 1080 × 2400 px ở 420 dpi, với APK frontend đã cài sẵn.

- Tủ lạnh: qua màn Quản lý nguyên liệu, thêm mục thử với 125 g và hạn 15/03/2027, sửa thành 250 g và hạn 20/04/2027, xác nhận hai trường trong danh sách rồi xóa. Sau khi xác nhận xóa, mục thử không còn thao tác sửa/xóa trong danh sách. [Ảnh sau khi sửa](screenshots/leader-feedback/13-tu-lanh-crud.png).
- Công thức cá nhân: nhập tên, thời gian 21 phút, hai khẩu phần, một nguyên liệu có định lượng 100 g và một bước nấu. Mở bản xem trước, lưu rồi xác nhận công thức xuất hiện trong Công thức của tôi. [Ảnh công thức đã lưu](screenshots/leader-feedback/14-cong-thuc-ca-nhan-da-luu.png).
- Báo cáo công thức: mở chi tiết công thức vừa lưu, chọn Spam và gửi. Ứng dụng thông báo đã ghi nhận trong phiên mẫu. [Ảnh phản hồi cục bộ](screenshots/leader-feedback/15-bao-cao-cong-thuc-cuc-bo.png).
- Bộ lọc kết hợp: chọn Bữa chính, Keto và Thuần chay, nhập thời gian tùy chỉnh 25 phút, chọn điểm từ 4,5 và Nấu nhanh nhất. Kết quả có Đậu hũ sốt cà chua và loại hai món trứng dùng để đối chiếu. Sau đó đặt lại và áp dụng. [Ảnh kết quả](screenshots/leader-feedback/16-loc-ket-hop.png).
- Tạo lại APK thiếu ở đường dẫn bàn giao bằng Gradle offline, với bản sao Gradle và cache đặt trong thư mục build của workspace. `:app:assembleDebug` thành công.
- Chạy lại `:app:lintDebug --offline` sau khi build được APK. Lint dừng tại `:app:lintAnalyzeDebug` vì cache thiếu `com.android.tools.lint:lint-gradle:32.4.1`.
- Chạy lại toàn bộ `:app:testDebugUnitTest --rerun`, 14/14 test đạt. Cài đè APK vừa dựng lên emulator thành công, mở ứng dụng đến Home và mở bảng lọc.
