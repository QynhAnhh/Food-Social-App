# CookMate · Phase 3.3

Nhánh feature/ui-food-screen tại 78b59b4. Baseline Phase 3.2 có build debug và 22 unit test đạt. Phản hồi Phase 3.3 là dữ liệu mẫu và lịch sử trên thiết bị.

## Chức năng

- Trang chủ có FAB robot 56 dp trên thanh điều hướng, mở CookMate AI. Route Home giữ tab và vị trí cuộn bằng saveable state của Navigation Compose.
- CookMate AI có tiêu đề Beta, nút đóng, lịch sử, tạo chat mới, nền gradient từ theme và hai thẻ gợi ý. Ảnh đầu bếp, nguyên liệu và avatar dùng resource người dùng cung cấp. Asset ai_ui_reference chỉ dùng đối chiếu. FAB dùng biểu tượng Rounded để tránh thu nhỏ cả ảnh tham khảo chứa tiêu đề và nền.
- Chat có ô nhập nhiều dòng, gửi nội dung hợp lệ, mở luồng từ gợi ý, trạng thái gửi/đang xử lý/lỗi/thử lại, tự cuộn và sao chép câu trả lời. Công thức mẫu hiển thị tên món, nguyên liệu và bước nấu.
- Photo Picker kiểm tra JPG/PNG/WebP tối đa 5 MB theo cơ chế hiện có. Ảnh chỉ được xem trước trong composer và có thể bỏ. Ảnh không lưu vào lịch sử, không chuyển tới repository và không tạo kết quả nhận diện.
- Lịch sử có mở, đổi tên, tạo mới và xóa có xác nhận. Tuyến AI và lịch sử ẩn Bottom Navigation.

## Kiến trúc

AiAssistantScreen, AiAssistantComponents và AiChatHistoryScreen nhận AiAssistantViewModel theo back stack AI. AiAssistantUiState và AiChatMessage phân biệt draft, hội thoại, vai trò và trạng thái phản hồi. AiChatHistoryStore ghi SharedPreferences theo tài khoản mẫu hoặc khách. AiChatRepository tách khỏi UI. MockAiChatRepository đọc dữ liệu công thức sẵn có và trả câu trả lời mẫu. Khi thay bằng repository thật cần hợp đồng AI Python đã xác nhận, xử lý xác thực, lỗi, stream nếu có và khả năng đính kèm ảnh. Chưa định nghĩa URL, port hay định dạng request/response.

## Tệp thay đổi

- features/ai_assistant: AiAssistantScreen.kt, AiAssistantComponents.kt, AiChatHistoryScreen.kt, AiAssistantViewModel.kt, AiAssistantUiState.kt, AiChatMessage.kt, AiChatHistoryStore.kt và AiChatRepository.kt.
- HomeScreen.kt, AppDestination.kt, AppNavHost.kt, LocalPhoto.kt, AndroidManifest.xml và ui/theme/AiTheme.kt.
- Test AiAssistantTest.kt. Tài liệu PHASE_3_3_REPORT.md, PHASE_3_3_CHECKPOINT.md, CURRENT_PROGRESS.md và NEXT_TASKS.md.
- Hai route mới cookmate-ai và cookmate-ai/history. Giữ nguyên các route hiện có.

## Kiểm thử

- Gradle assembleDebug và testDebugUnitTest offline thành công. 25 test đạt, 0 thất bại, 0 lỗi. Test mới kiểm tra prompt trống/dài, khả năng thử lại hội thoại đang chờ và phản hồi công thức mẫu.
- APK tại android/app/build/outputs/apk/debug/app-debug.apk.
- Emulator xác nhận FAB đúng trang, AI ẩn Bottom Navigation, hai thẻ hiển thị, gửi rỗng không tạo tin nhắn và đóng AI về vị trí cuộn cũ. Ảnh chụp lưu ở [screenshots/phase-3-3](screenshots/phase-3-3/).
- Log emulator phiên trước xác nhận gửi từ gợi ý và nhập tay, chạm sao chép, tạo chat mới, mở lại/đổi tên/xóa có xác nhận, chọn ảnh và bỏ ảnh. Ảnh kiểm tra ban đầu cho thấy Android pan cửa sổ khi mở IME. Đã đặt adjustResize cho MainActivity và rebuild.
- Retry được kiểm tra ở lớp trạng thái bằng unit test. Kịch bản lỗi từ dịch vụ thật nằm ngoài phạm vi vì repository hiện dùng dữ liệu mẫu.
- APK debug cuối có tại outputs/apk/debug/app-debug.apk.

- APK cuối trên emulator 320 dp xác nhận tiêu đề, Beta và hai nút, gửi gợi ý Gợi ý món và hiển thị trạng thái đang xử lý trước phản hồi. Mở lại route AI và lịch sử vẫn đọc được hội thoại vừa lưu.
- APK cuối giữ tiêu đề và thanh nhập khi IME mở. Back hệ thống đóng bàn phím rồi quay về Home. Smoke test xác nhận vào Tủ lạnh, Nguyên liệu, danh sách mua sắm, Hồ sơ, Tạo món và bộ lọc từ Home. Toàn bộ unit test cũ vẫn đạt. Chưa chạy lại đầy đủ CRUD và các luồng ảnh ngoài CookMate AI.

## Bàn giao

HEAD 78b59b4 trên feature/ui-food-screen. Backend sạch theo Git. Không có thay đổi dự án AI Python, Gradle hoặc dependency. Tám ảnh trong thư mục Phase 3.3. Phase 3.4 và Giai đoạn 4 chưa bắt đầu.
