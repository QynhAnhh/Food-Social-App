# Frontend cleanup · Báo cáo trước bước 3

Nhánh `feature/ui-food-screen`, HEAD `56728d2`. Phạm vi chuẩn hóa theo 12 dòng E trong [ma trận kiểm toán](re-audit/03_FRONTEND_BACKEND_MAPPING.md), đối chiếu Backend chỉ đọc tại `origin/develop@c00c1c5`. Nội dung vẫn chạy trên fixture/state cục bộ.

## Ba thao tác đã gỡ và phần được giữ

| Nội dung | Thay đổi |
| --- | --- |
| Báo cáo công thức | Đã gỡ nút, dialog, model/state báo cáo và test chỉ dành cho báo cáo. |
| Báo cáo nhận xét | Đã gỡ action và menu riêng cho report. Đọc/ghi review tiếp tục ở phần chi tiết món. |
| Xóa thông báo đã đọc | Đã gỡ nút, hộp xác nhận, callback và state danh sách ẩn. Vẫn đánh dấu đọc từng mục hoặc tất cả. |
| Kcal từng nguyên liệu và tổng | Giữ nguồn số hiện có trong fixture. Tổng chỉ hiện khi đủ số liệu. |
| Độ khó và Món dễ nấu | Giữ model, lựa chọn khi tạo món, hiển thị thẻ/chi tiết và nhóm Home. |

## 12 thao tác chuẩn hóa

| ID | Hành vi Android sau cleanup | Bằng chứng chính |
| --- | --- | --- |
| F07 | Khách chỉ thấy Đề xuất. Phiên có tài khoản mở tab Đang theo dõi, dùng quan hệ mẫu và fallback món mới từ cộng đồng khi chưa có tác giả theo dõi. | HomeScreen, HomeRecipeSection, AppNavHost |
| F12 | Tìm đa trường ở truy vấn công thức thông thường. Khi có điều kiện browse, tìm phần công thức theo tên và hiện gợi ý phạm vi. Tab người dùng không đổi. | SearchScreen, RecipeFilterSheet |
| F17 | Mặc định theo hồ sơ nếu query/preset chưa có lựa chọn. Giá trị tường minh giữ ưu tiên. Switch và đối chiếu ID có fallback tên cho dữ liệu mẫu thiếu ID. | RecipeFilterSheet |
| F18 | Chỉ Mới nhất, Đánh giá cao nhất, Nấu nhanh nhất. Giá trị kiểu sắp xếp cũ không còn hợp lệ sẽ đọc về Mới nhất, các điều kiện preset khác vẫn được đọc. | RecipeFilterSheet, FilterStore |
| F21 | Mở lại luồng lọc ưu tiên mặc định còn bật. Tùy chọn đang áp dụng tiếp tục có hiệu lực trong lượt tìm kiếm hiện tại. Khi không dùng preset mặc định, Android dùng kiểu đã áp dụng lưu cục bộ nếu có. | FilterStore, SearchScreen |
| F34 | Một review mỗi tài khoản/món. Sao 1–5 là bắt buộc, nhận xét tùy chọn và tối đa 1.000 ký tự. Cập nhật đè cùng review và giữ nguyên số lượt. | RecipeFeedback, RecipeInteractions |
| F37 | Nút Đi chợ từ công thức thêm phần thiếu theo tồn kho, ưu tiên ID. Với định lượng/đơn vị dữ liệu mẫu không đối chiếu được, app thông báo số mục cần kiểm tra. | RecipeDetailScreen, ShoppingItem, AppNavHost |
| F38 | Bản nháp tạo mới dùng nguyên liệu danh mục có ID và lượng dương theo đơn vị chuẩn. Có thể chọn ảnh thiết bị, ảnh tài nguyên hoặc dùng hình giữ chỗ. URI dùng riêng cho preview/lưu cục bộ, thumbnailUrl là trường dành cho hợp đồng Backend sau này. Độ khó và Kcal trong dữ liệu mẫu giữ nguyên. | RecipeDraft, RecipeCreationScreen, Recipe |
| F45 | Thêm nguyên liệu từ danh mục. Thêm lại cùng ID cập nhật lượng/hạn và giữ ID mục tồn kho. | IngredientEditorSheet, FridgeInventory |
| F46 | Mục tồn kho đã lưu chỉ đổi lượng và hạn. Hạn nhập theo ngày được lưu dạng UTC ISO. UI đọc được ngày lưu kiểu cũ. | IngredientEditorSheet, IngredientManagementScreen, Ingredient |
| F49 | Gợi ý dùng toàn bộ tủ, chấm theo nguyên liệu có mặt rồi ưu tiên ít thiếu và điểm cao hơn. Phần hiển thị vẫn phân biệt chưa đủ lượng hoặc chưa so được đơn vị từ fixture. | RecipeRecommendationsScreen, Ingredient |
| F53 | Tên mục Đi chợ chỉ đọc khi sửa. Sửa lượng và đơn vị cập nhật chính mục đó thay vì gộp với bản ghi khác. | ShoppingItemEditorSheet, PersonalCookingState |

## Khôi phục và giới hạn

- Lượt trước có `BUILD SUCCESSFUL`, 14/14 unit test và terminal `CLEANUP UI SMOKE OK` cho ba thao tác đã gỡ và hồi quy phần được giữ.
- Hai dòng lệnh terminal chèn nhầm trước khối plugins của `android/app/build.gradle.kts` đã được loại khỏi script, đưa tệp về đúng nội dung khai báo của HEAD.
- Chuẩn hóa ở tầng hành vi Android. Chưa nối HTTP và Firebase, chưa đổi Backend, chưa triển khai bước 3. Khi tích hợp cần giải quyết nguồn URL ảnh theo hợp đồng. Photo Picker hiện chỉ dùng để chọn và xem trước trên thiết bị.

## Kiểm thử đợt Cleanup trước Final Review

- Gradle offline `:app:assembleDebug :app:testDebugUnitTest` thành công. **15/15 unit test đạt**, gồm truy vấn thường và truy vấn có lọc, dị ứng để mặc định, cập nhật review, validation bản nháp, tính phần mua thiếu, đơn vị/hạn và cập nhật tồn kho theo ID.
- Cài APK thành công lên Small_Phone API 37.2 (720 × 1.280 px, 320 dpi). Terminal xuất `CLEANUP UI SMOKE OK` và `CLEANUP CONTRACT UI SMOKE OK`. Đã kiểm tra nhóm Món dễ nấu, kcal trong chi tiết, ba thao tác đã gỡ, đánh dấu tất cả đã đọc, gửi review kèm nhận xét và bộ ba kiểu sắp xếp. Độ khó được xác nhận còn ở model, form tạo, thẻ và chi tiết.
- Lint offline dừng ở `:app:lintAnalyzeDebug` do cache chưa có `com.android.tools.lint:lint-gradle:32.4.1`.
- APK bàn giao ở `android/app/build/outputs/apk/debug/app-debug.apk`. Nhật ký kiểm thử của lượt này là `android/build/cleanup-final-build.log`, `cleanup-final-ui.log` và `cleanup-final-lint.log`.
- Kiểm tra Git cho thấy Backend giữ nguyên, index rỗng, HEAD vẫn `56728d2`. Những thay đổi Android từ lượt trước giữ trong worktree. Không tìm thấy file Master Context riêng, đã cập nhật `PROJECT_CONTEXT.md`, `CURRENT_PROGRESS.md` và `NEXT_TASKS.md`.
- Hồi quy Tủ lạnh trên APK cuối có `CLEANUP FRIDGE UI OK`. Thêm Cà chua từ danh mục với 2 quả và hạn 20/04/2027. Sửa cùng mục thành 3 quả và hạn 22/04/2027, xác nhận dữ liệu hiển thị đúng sau mỗi lần lưu.
- Hồi quy tạo món trên APK cuối có `CLEANUP RECIPE CREATE UI OK`. Nhập URL hợp lệ, nguyên liệu Cà chua và lượng dương, mở xem trước, lưu và xác nhận món thử xuất hiện trong Công thức của tôi.

## Final Cleanup Review trước giai đoạn 3

- F17 dùng chung một quy tắc cho switch, lọc thực tế và chế độ duyệt. Có khai báo dị ứng và không có lựa chọn nghĩa là bật. Giá trị tường minh từ người dùng/preset được giữ. Hồ sơ rỗng có hướng dẫn thiết lập. Hợp đồng Backend giữ nguyên. Khi tích hợp cần truyền boolean hiệu lực `excludeAllergies` tường minh.
- Photo Picker dùng cùng bộ kiểm tra ảnh JPG, PNG, WebP và giới hạn 5 MiB cho avatar và ảnh bìa công thức. Avatar lưu thư mục riêng lâu dài. Ảnh công thức dùng cache vì món mẫu chỉ tồn tại trong phiên. Thumbnail cục bộ xuất hiện trong form, bản xem trước và thẻ món đã lưu. Ảnh theo bước vẫn dùng tài nguyên mẫu.
- Có thể tạo và lưu cục bộ mà không nhập URL, kể cả khi dùng hình giữ chỗ. URI cục bộ tách khỏi `thumbnailUrl`. Backend tạo món vẫn yêu cầu giá trị `thumbnailUrl` theo hợp đồng khi tích hợp và URI chỉ có thể mở trên thiết bị hiện tại. Lượt này không upload.
- APK Final Review build thành công, **16/16 unit test đạt**. Lint offline thử lại và dừng vì thiếu `com.android.tools.lint:lint-gradle:32.4.1`. Emulator đã kiểm tra Photo Picker avatar, xem trước và lưu thành công.
- [Đánh giá sẵn sàng giai đoạn 3](PHASE_3_READINESS.md) ghi trạng thái và quyết định còn mở, ở phạm vi lập kế hoạch.
- Emulator đã sử dụng Photo Picker cho ảnh công thức, xem trước trong form và màn công thức, rồi lưu vào Công thức của tôi mà không nhập URL. Nhật ký kiểm thử `android/build/final-review-recipe.log` ghi `FINAL REVIEW RECIPE PHOTO WITHOUT URL OK`.
- F17 trên emulator đã xác nhận lọc Trứng gà bật theo hồ sơ, đổi switch sang tắt, áp dụng để món xuất hiện trở lại và mở bộ lọc vẫn giữ lựa chọn. Unit test bao phủ cả true/false tường minh và hồ sơ rỗng.
- Hồi quy trên cùng APK đã xác nhận Món dễ nấu trên Home và Độ khó cùng tổng Kcal trong chi tiết công thức. Chưa chạy trên thiết bị vật lý hoặc kiểm lại mọi biến thể preset qua UI.
