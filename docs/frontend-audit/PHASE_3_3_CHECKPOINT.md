# Phase 3.3 · Checkpoint

- feature/ui-food-screen, HEAD 78b59b4. Phase 3.2 APK và log build thành công, 22 test. Có sẵn thay đổi Phase 3.1/3.2 và ảnh đã stage. Backend sạch. Không tìm thấy thư mục Python chatbot ở root hoặc Master Context.
- Đã xem ai_ui_reference và bốn ảnh AI. Giao diện Compose theo bố cục chung, dùng nhận diện CookMate và các ảnh đầu bếp, nguyên liệu, avatar. Icon FAB dùng Rounded robot để hiển thị rõ ở 56 dp.
- Tiếp theo model, viewmodel, repository mock, lịch sử cục bộ, UI và kiểm thử.

- Đã triển khai model/UI state, ViewModel, repository mock và lưu lịch sử theo SharedPreferences. Luồng retry dùng lại tin nhắn cuối, xóa hội thoại hủy job tương ứng. Tiếp theo giao diện và navigation.

- UI chat, thẻ gợi ý, sao chép, trạng thái phản hồi, Photo Picker chỉ xem trước và lịch sử đã triển khai. Home thêm FAB, padding cuộn và hai route có chung ViewModel, Bottom Navigation ẩn trên cả hai route. Chờ build và emulator.

- Build đầu thành công với 25 test. Đã sửa bố cục tiêu đề cho màn nhỏ và chuyển sang LocalClipboard. Đang chạy build cuối và smoke test emulator.

- Build cuối thành công, 25/25 test. Emulator đã xác nhận FAB, ẩn Bottom Navigation, trạng thái Home khi đóng và gửi rỗng. Đang chạy lịch sử, Photo Picker và màn nhỏ.

- Phiên tiếp tục xác minh log đã đạt chat nhập tay, sao chép, lịch sử mở/đổi tên/xóa và Photo Picker xem trước/bỏ ảnh. APK cuối do AGP đặt ở intermediates, đã sao chép sang outputs để bàn giao; đang kiểm tra bản cuối trên 320 dp và hồi quy điểm vào.

- Khi xem lại ảnh bàn phím, thấy cửa sổ pan thanh nhập sát status bar. Đã đặt adjustResize cho MainActivity trong AndroidManifest và chạy lại build/test. APK test-only trên emulator cần pm install -r -t.

- Hoàn tất. Build adjustResize thành công, 25 test. Emulator đạt IME/Back, 320 dp, gợi ý thứ hai, ảnh đang xử lý, lịch sử sau khi mở lại và smoke test các điểm vào cũ. Bước tiếp theo là nghiệm thu và xác nhận hợp đồng AI Python.
