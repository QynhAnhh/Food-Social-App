# Phase 3.11 · Final Code Cleanup

- Bỏ enum, trường model, nhánh render, dữ liệu mẫu và trường snapshot độ khó. Snapshot cũ vẫn giải mã vì JSON bỏ qua trường dư. Bộ lọc hiện tại không có trường độ khó. Nhóm Món nấu nhanh sử dụng tiêu chí dưới 30 phút của nhóm nhanh hiện có, bỏ nhóm theo độ khó để tránh lặp.
- Bỏ nhánh ảnh thẻ tùy biến và vị trí yêu thích riêng từ luồng Home cũ. RecipeCard dùng cùng ảnh/placeholder, avatar dự phòng, hai dòng tên, một dòng tác giả, đánh giá, thời gian và hành động nhất quán. Profile giữ lưới riêng vì có nghiệp vụ nháp/khóa.
- Thay helper lọc bài Cộng đồng chỉ còn test tham chiếu bằng phép chọn các chia sẻ công thức hiện dùng. Giữ kho preferences và trường đọc dữ liệu cũ để bảo toàn bài trước 3.10. Giữ các route chia sẻ, quyền khách và quyền chủ sở hữu hiện hành.
- Rà soát production Android: không còn tham chiếu tới kcal, độ khó, mapping ảnh nguyên liệu và route community-post. Không xóa resource trong đợt này. Cơ chế ảnh tiếp tục dùng Photo Picker và helper lưu ảnh hiện có.
- Review dùng một RecipeInteractions do ViewModel sở hữu. Mỗi cặp công thức/tài khoản có một bản ghi, dùng chung aggregate cho các màn. Auth vẫn lấy accountKey từ AppNavHost. Các nguồn riêng của hồ sơ, tủ lạnh, preset, mua sắm và danh mục không được nhân bản.

Phiên tiếp tục đã kiểm tra diff và quét Kotlin/XML cho kcal, độ khó, ảnh nguyên liệu, Cộng đồng và Bài đăng. File ai_ingredients.png thuộc CookMate AI. Giữ tài nguyên này và dữ liệu lưu cục bộ.
