# Phase 3.11 · RecipeCard, review và dọn mã

Đã đọc đến END OF TASK. Nhánh feature/ui-food-screen, HEAD b0c0a6e. Ba ảnh đã mở trực tiếp: recipe-card-layout-error.png, recipe-review-reference.png, design-reference.png.

- Thẻ lệch do hàng độ khó chỉ xuất hiện khi có giá trị và tiêu đề/tác giả lấy chiều cao theo nội dung. Shared RecipeCard giữ hai dòng tiêu đề, một dòng tác giả, một hàng sao và một hàng thời gian kể cả khi thiếu dữ liệu. Ảnh và placeholder dùng cùng tỷ lệ theo layout. Nút yêu thích giữ vị trí cuối hàng danh mục. Lưới hồ sơ có mục đích riêng và dùng chung hiển thị rating.
- Review cho phép chọn 1–5 sao, nhận xét tùy chọn và tối đa 3 ảnh, 5 MB mỗi ảnh. Tái sử dụng Photo Picker, kiểm tra ảnh, lưu tệp riêng. Lưu và cập nhật theo cặp công thức/tài khoản. Review có tên, avatar, ngày giờ tiếng Việt, thumbnail và xem lớn. Sao dùng RatingGold. Ảnh và metadata của review đã gửi lưu trên thiết bị.
- Bỏ độ khó khỏi UI, model, dữ liệu mẫu và snapshot mới. Snapshot cũ vẫn đọc được. Gộp nhóm món dễ vào nhóm Món nấu nhanh dưới 30 phút. Không tạo giá trị độ khó thay thế.
- Bỏ tham số RecipeCard còn sót của feed cũ và helper lọc bài cũ. Xem [Final Code Cleanup](FINAL_CODE_CLEANUP_REPORT.md).

## Tệp thay đổi

RecipeComponents.kt, RecipeRating.kt, RatingColor.kt, LocalPhoto.kt, RecipeFeedback.kt, RecipeInteractions.kt, PersonalCookingState.kt, AppNavHost.kt, SampleRecipes.kt, VietnameseRecipes.kt, Recipe.kt, RecipeDraft.kt, SharedRecipeSnapshot.kt, CommunityStore.kt, HomeScreen.kt, HomeRecipeSection.kt, PublicCookScreen.kt, RecipeDetailScreen.kt và ba tệp test RecipeReviewTest.kt, CommunityPostTest.kt, RecipeAndFridgeTest.kt. Không xóa resource.

[UI Quality Review](FINAL_UI_UX_REVIEW.md) · [Bàn giao](FRONTEND_HANDOVER.md) · [Checkpoint](PHASE_3_11_CHECKPOINT.md).

Backend tham chiếu origin/develop c00c1c5. Review hiện hỗ trợ rating/comment. Chờ chốt contract ảnh review và upload. Các ảnh lưu cục bộ, chưa đồng bộ API. Không thay đổi Backend, Database hoặc AI Python.

## Kiểm thử và bộ bàn giao

- Final debug build và toàn bộ 32 unit test đạt. APK tại android/app/build/outputs/apk/debug/app-debug.apk.
- Android Lint đã được gọi. Gradle offline thiếu com.android.tools.lint:lint-gradle:32.4.1, nên chưa chạy được phân tích.
- Emulator vòng đầu xác nhận chọn ảnh, gửi, mở xem lớn, force-stop rồi vào bằng khách vẫn đọc được ảnh review đã lưu. Khách thấy CTA đăng nhập và không có nút gửi.
- git diff --check đạt. Nhánh feature/ui-food-screen giữ nguyên HEAD b0c0a6e. Chưa commit, push, merge hay bắt đầu Phase 4.
- Emulator bản cuối xác nhận bỏ ảnh cũ, chọn ảnh món ăn từ Photo Picker, xem preview, cập nhật review và mở ảnh lớn. Điểm và số lượt không tăng khi thay ảnh review cũ. Đã xem ảnh thực tế của form và card sau vòng chỉnh. Trang chủ và bộ lọc đã chụp và kiểm tra ở 320 dp.

## Khôi phục kiểm thử

`phase311-create2.log` ghi AssertionError tại nhãn “Thời gian nấu (phút)”. Nhãn thật là “Thời gian nấu (giờ/phút)”. Runner tiếp tục vượt qua bước này nhưng gặp StopIteration khi tìm chip “Cà chua”. Form tự nhận “ca chua” là mục danh mục khớp chính xác sau chuẩn hóa, vì vậy chip chỉ xuất hiện cho kết quả khớp một phần. Đây là hai lỗi selector của automation. Runner tiếp tục dùng nhãn ổn định và nhập số lượng ngay sau tên khớp chính xác.

Đã đọc log Gradle và XML của APK hiện tại để dùng lại kết quả build và 32 test do mã Android giữ nguyên trong phiên khôi phục. Lint bị chặn bởi dependency chưa có trong cache. Đã kiểm tra kết nối Google Maven và cổng HTTPS không truy cập được từ terminal hiện tại.

Emulator tiếp tục xác nhận công thức tên dài không ảnh tạo được sau khi chọn lại nguyên liệu đúng và đóng bàn phím trước khi cuộn. Bản nhập automation từng là “c chua”; validation đã chặn bản nhập sai. Công thức lưu xuất hiện trong Đề xuất, có sao vàng, placeholder và nhãn Chưa đánh giá. Mở chi tiết và Back đạt. Chưa chạy toàn bộ ma trận hồi quy, gồm đăng công thức mới có ảnh và kiểm tra font scale lớn trên mọi màn.
Smoke bổ sung đã mở Đang theo dõi, Tìm kiếm, bộ lọc Dị ứng và Tiện ích. Tab Cá nhân khôi phục stack Công thức của tôi, mở Sửa và quay về hồ sơ bằng Back. Form sửa không có độ khó. Chưa xác nhận thay đổi follow hoặc lưu chỉnh sửa trong lượt smoke này.
