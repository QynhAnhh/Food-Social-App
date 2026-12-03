# Phase 3.7 · Trang cá nhân và thành quả

Nhánh feature/ui-food-screen, HEAD a9016f1. Đã đọc nhiệm vụ 1–21 và xem trangcanhan.png, theodoi.png, congdong.png. Thay đổi Phase 3.6 có từ trước được tiếp tục trong worktree.

- Tab Cá nhân mở trang của tài khoản hiện tại. Hai tab Bài đăng và Công thức dùng lưới hai cột theo đúng ID. Hồ sơ quản lý riêng giữ Công thức của tôi, Món yêu thích, Thông báo, Dị ứng thực phẩm và Cài đặt. EditProfileScreen và Photo Picker hiện tại vẫn được dùng.
- Hồ sơ công khai dùng cùng bố cục với thao tác theo dõi và không có menu quản lý tài khoản của người khác. Giữ điều hướng theo ID và kiểm tra chủ sở hữu của Phase 3.6.
- CookingGuide mở form chia sẻ sau khi hoàn thành. Form có trạng thái, ảnh xem trước/đổi/bỏ và thẻ công thức. Bài thành quả trỏ recipeId gốc và lưu authorId riêng. Món mẫu và ảnh cục bộ được dùng lại.
- Bài đăng, lượt thích và bình luận lưu SharedPreferences trên thiết bị. Ảnh thành quả được sao vào bộ nhớ riêng. Công thức cá nhân vẫn thuộc ViewModel, được giữ khi đổi tài khoản trong cùng tiến trình. Sau khi tiến trình bị hủy, bài trỏ đến công thức do người dùng tạo có thể thiếu công thức liên kết. Bài trỏ fixture vẫn mở được.

Tệp chính: PublicCookScreen.kt, ProfileScreen.kt, AppDestination.kt, AppNavHost.kt, CookingGuideScreen.kt, PersonalCookingState.kt, LocalPhoto.kt, CommunityStore.kt và CommunityPost.kt.

Ảnh và kết quả đối chiếu ở [báo cáo thiết kế](DESIGN_COMPARISON_REPORT.md). Kết quả chạy chung ở [báo cáo Phase 3.8](PHASE_3_8_REPORT.md).

Emulator đã đi hết các bước của món mẫu, nhập trạng thái, chọn ảnh bằng Photo Picker, xem trước, đăng và mở Chi tiết bài đăng. Chi tiết hiển thị QA Cook là người chia sẻ và Bếp CookMate là tác giả công thức gốc.

Bài vừa đăng xuất hiện trong tab Bài đăng của Cá nhân, mở lại được theo ID và xuất hiện trong Cộng đồng. [Ảnh hồ sơ sau khi đăng](screenshots/phase-3-7/personal-profile-post.png).
