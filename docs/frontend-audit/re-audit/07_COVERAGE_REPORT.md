# 07 · Báo cáo bao phủ kiểm toán tĩnh

Đếm từ mount, router, navigation và từng thao tác trong 01–03. Không dùng mốc phần trăm ở báo cáo cũ.

| Chỉ số | Kết quả | Quy tắc tính |
| --- | ---: | --- |
| Endpoint Backend | **66** | 65 cặp HTTP method/path nghiệp vụ, cộng 1 health. Alias được đếm riêng ở chỉ số endpoint. |
| Nghiệp vụ Backend | **59** | Một handler đã đăng ký là một nghiệp vụ, gộp các alias. Không tính health, helper không gắn, trigger và client SDK. |
| Màn hình Android | **27 route / 24 mẫu màn hình** | 26 AppDestination và 1 hồ sơ công khai gắn trực tiếp. Bốn route dùng cùng SearchScreen. Hai đường dẫn danh mục còn đăng ký nhưng không có lối vào Home. Dialog/sheet tính vào thao tác, không phải màn riêng. |
| Chức năng Android | **73** | Một dòng F cho mỗi tác vụ, hoặc nhóm bước phụ cùng mục đích. Một nút được tái dùng nhiều màn chỉ tính một tác vụ. Tách bước thao tác thiết bị và năng lực đồng bộ avatar. |
| A · Tương thích nghiệp vụ | **32** | Có luồng tương ứng, mô hình/mock và DTO chưa là tích hợp. |
| B · Hỗ trợ một phần | **4** | Còn thiếu phần nghiệp vụ/biểu diễn ở một phía, chưa tương đương toàn phạm vi. |
| C · Frontend thừa so với Backend | **5** | Chưa thấy hợp đồng cho chức năng hiện diện. Các tính năng local hợp lý F không nằm ở mẫu số này. |
| D · Backend chưa có luồng Android | **18** | Tính trên 59 handler, không cộng vào 73 thao tác Android. Bao gồm bốn mục hạ tầng/quản trị B56–B59. |
| E · Lệch hợp đồng | **12** | Có nghiệp vụ gần tương ứng nhưng khác semantics, dữ liệu bắt buộc, mặc định hoặc phạm vi. |
| F · Chỉ cần Android | **20** | Bố cục, điều hướng hoặc nghiệp vụ có thể xử lý cục bộ. |
| G · Chưa đủ bằng chứng phân loại source | **0** | Tất cả dòng trong phạm vi ref và worktree được phân loại. Điều này không xác nhận runtime hoặc phiên bản từ xa mới hơn. |
| Đã tích hợp API thật | **0** | Không có luồng gọi HTTP CookMate nối từ Android. |

## Tỷ lệ

- **Bao phủ UI theo nghiệp vụ Backend: 41 / 59 = 69,49%.** Lấy hợp các ID B có hàng Android tương ứng A/B/E trong 03. Đây là tỷ lệ có luồng hoặc điểm vào, kể cả mô phỏng/có lệch. 18 mục D tạo phần bù đầy đủ.
- **Có ít nhất một luồng A tương ứng: 31 / 59 = 52,54%.** Một handler có thể có cả cạnh A và cạnh E cho các cách sử dụng khác nhau. Chỉ số này không nói hợp đồng của tất cả biến thể đã đầy đủ.
- **Tích hợp API theo nghiệp vụ: 0 / 59 = 0%.** Theo method/path nghiệp vụ cũng là 0 / 65. Không lấy số thao tác Android làm mẫu số của mức tích hợp Backend.
- **Tương thích trong các thao tác Android: 32 / 73 = 43,84%.** Dùng để đọc phân bố A cùng B/C/E/F, không thay thế tỷ lệ bao phủ UI ở trên.

Danh sách 41 ID có UI: `B01`, `B02`, `B03`, `B04`, `B05`, `B06`, `B07`, `B08`, `B09`, `B10`, `B11`, `B12`, `B13`, `B15`, `B16`, `B17`, `B18`, `B21`, `B22`, `B23`, `B24`, `B25`, `B26`, `B27`, `B28`, `B29`, `B30`, `B32`, `B34`, `B35`, `B36`, `B37`, `B38`, `B40`, `B41`, `B46`, `B47`, `B48`, `B53`, `B54`, `B55`. Có thể tái tính từ cột Backend trong 03.

