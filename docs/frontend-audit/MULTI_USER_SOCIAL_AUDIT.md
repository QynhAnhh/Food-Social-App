# CookMate · Kiểm toán chia sẻ công thức nhiều người dùng

**Kết luận:** Android có UI tạo, xem và quản lý công thức cục bộ. Chưa có luồng A đăng và B nhận trên thiết bị khác. Backend tham chiếu có danh tính, quyền sở hữu, đọc công thức, hồ sơ công khai và theo dõi. Hai phần cần chốt là danh sách đầy đủ theo tác giả và upload ảnh dành cho công thức.

## Phạm vi

Kiểm toán tĩnh Android và Backend worktree tại nhánh `feature/ui-food-screen`, HEAD `a9016f1`. Đối chiếu Backend tích hợp qua ref Git cục bộ `origin/develop@c00c1c5` ở chế độ chỉ đọc. Worktree chỉ mount auth/users/fridge/recipes tại `backend/src/app.ts:32`; Backend tham chiếu mount thêm social và search. Worktree có CRUD công thức và nhận URL ảnh, nhưng chưa có route hồ sơ công khai theo nickname, follow, feed hay global search như ref tích hợp. Không xác minh bản deploy, không gọi API và không chạy nghiệm thu hai thiết bị. Dùng [kiểm kê route trước đây](re-audit/01_BACKEND_FUNCTION_INVENTORY.md) để định vị mã.

## Backend tham chiếu

Các đường dẫn dưới đây có tiền tố `/api/v1`. File controller/router tính từ `backend/src/modules/`. Phản hồi nghiệp vụ thành công dùng envelope `success, message, data`.

| Chức năng | Request và quyền | Response và hành vi | Phân loại và bằng chứng |
| --- | --- | --- | --- |
| Danh tính | `POST /auth/google`, JSON `idToken`; `GET /users/me` dùng Bearer token | 200 Google trả user và cờ thiết lập nickname. Firebase UID xác định tài khoản, Prisma cấp ID riêng và giữ ID khi đăng nhập lại. GET me trả ID và hồ sơ phiên. | Backend hỗ trợ. `auth/auth.controller.ts:12–90`, `users/users.controller.ts:168`, `backend/prisma/schema.prisma:29`, auth middleware. |
| Tạo/đăng | `POST /recipes`, Bearer; JSON `categoryId, title, description?, thumbnailUrl, cookingTime, servings?, dietaryTagIds?, ingredients[{ingredientId, quantity, note?}], steps[{stepNumber, instruction, imageUrl?, timerSeconds?}]` | 201 trả bản ghi và quan hệ. Backend lấy authorId từ phiên, cấp recipeId riêng, kiểm tra danh mục, nguyên liệu và bước rồi ghi trong transaction. Yêu cầu thumbnail và ít nhất một nguyên liệu và bước. | Backend hỗ trợ. `recipes/recipes.routes.ts:62`, `recipes/recipes.controller.ts:382`, `recipes/recipe.transaction.ts:30–175`, schema `Recipe` và `User`. |
| Tìm A | `GET /search?q=…&type=users&page=1&limit=10`, auth tùy chọn | 200 nhóm users có dữ liệu công khai, ID và isFollowing theo phiên, cùng phân trang. | Backend tham chiếu hỗ trợ. `search/search.routes.ts:9`, `search/search.controller.ts:7,150–178`. |
| Hồ sơ A và trạng thái theo dõi | `GET /users/:nickname`, auth tùy chọn | 200 `id, nickname, fullName, avatarUrl, bio, stats{recipesCount,followersCount,followingCount}, isFollowing, recentRecipes`; 404 nếu không có. isFollowing là false khi khách hoặc tự xem. Nickname được đối chiếu không phân biệt hoa thường. | Backend tham chiếu hỗ trợ. `users/users.routes.ts:78`, `users/users.controller.ts:325–405`. |
| Các món của A | Cùng `GET /users/:nickname`; `GET /recipes` hỗ trợ lọc khác và phân trang | recentRecipes lấy tối đa 10 món mới nhất theo authorId, có ID, tên, mô tả, thumbnail, điểm, lượt đánh giá, thời gian và danh mục. Chưa thấy route danh sách tác giả riêng hoặc bộ lọc authorId trên GET recipes. | Backend hỗ trợ một phần. Cần nhóm trưởng chốt phạm vi 10 món hay hợp đồng phân trang theo tác giả. `users/users.controller.ts:352–403`, `recipes/recipes.controller.ts:17+`, `recipes/recipe.filter.ts`. |
| Chi tiết món | `GET /recipes/:id`, auth tùy chọn | 200 `id,title,description,thumbnailUrl,servings,cookingTime,averageRating,isFavorited,stats,author,category,dietaryTags,ingredients,steps,createdAt,updatedAt`. Nguyên liệu trả ID, tên, quantity, standardUnit, note, imageUrl. Bước trả số thứ tự, instruction, imageUrl, timerSeconds. Stats gồm reviewsCount. 404 khi không tồn tại. | Backend hỗ trợ. `recipes/recipes.routes.ts:56`, `recipes/recipes.controller.ts:245–380`. |
| Theo dõi/bỏ theo dõi | `POST /social/users/:userId/follow` và `DELETE /social/users/:userId/follow`; Bearer, ID đích từ path | 201/200 với followerId, followingId, isFollowing. POST kiểm tra đích, tự theo dõi và quan hệ trùng. Quan hệ có khóa ghép. GET followers/following cùng prefix trả danh sách phân trang. | Backend tham chiếu hỗ trợ. `social/social.routes.ts:41–64`, `social/social.controller.ts:234–409`, schema Follow:292. |
| Feed của B | `GET /social/feed`, alias `/social/news-feed` và `/recipes/feed`; Bearer; query page, limit, scope=following hoặc all | 200 `isFollowingEmpty, items, pagination`. Following lọc authorId theo quan hệ từ B và sắp mới nhất. Nếu B chưa theo dõi ai, trả danh sách cộng đồng cùng cờ isFollowingEmpty. | Backend tham chiếu hỗ trợ. `social/social.routes.ts:28–38`, `recipes/recipes.routes.ts:29`, `social/social.controller.ts:84–225`. Android cần giữ trạng thái rỗng đúng thiết kế bằng cờ này. |
| Upload ảnh bìa/bước | Tạo/sửa nhận `thumbnailUrl` và `steps[].imageUrl` | Lưu URL cùng công thức. Các route upload đã tìm thấy là avatar và Cooksnap, không có upload multipart riêng cho bìa hoặc bước công thức. | Backend hỗ trợ nhận URL, thiếu cơ chế upload tương ứng. Cần nhóm trưởng chốt dịch vụ hoặc hợp đồng upload. `recipes/recipe.transaction.ts:19–47,138–156`, `users/users.routes.ts:70`, `social/social.routes.ts:96–103`. |
| Quyền và công khai | `PUT /recipes/:id`, Bearer và các trường sửa; `DELETE /recipes/:id`, Bearer | PUT trả 200 và kiểm tra tác giả trong transaction, khác tác giả trả 403. DELETE trả 200 với ID, cho phép tác giả hoặc ADMIN. Đọc chi tiết/thư viện cho khách. Schema không có visibility, draft, moderation hoặc publish flag và profile đếm/lấy trực tiếp theo authorId. | Backend hỗ trợ quyền và đọc công khai. Thiếu trạng thái riêng tư hoặc nháp phía server. Nếu cần các trạng thái đó, phải chốt nghiệp vụ. `recipes/recipes.controller.ts:413,498+`, `recipes/recipe.transaction.ts:260`, schema Recipe:121. |

## Android hiện tại

Các đường dẫn Kotlin tính từ `android/app/src/main/java/com/foodsocial/app/`.

| Luồng | Kết quả tĩnh | Bằng chứng |
| --- | --- | --- |
| A tạo công thức có ảnh và bước | **Đã hoàn thành Frontend cục bộ · Chưa tích hợp API.** Create và Preview lưu bằng ViewModel. ID cục bộ `personal-UUID`; tác giả hiển thị là chuỗi và quyền sở hữu tra qua map theo khóa phiên mẫu, không có server userId. Photo Picker trả URI cục bộ cho bìa và bước. | `navigation/AppNavHost.kt:229,521–535`, `features/utilities/PersonalCookingState.kt:50–82`, `features/recipe_creation/RecipeDraft.kt:92+`, `RecipeCreationScreen.kt`. |
| B thấy bài của A | **Frontend còn thiếu · Chưa tích hợp API.** Nguồn đọc gồm công thức của tài khoản mẫu hiện tại và fixture, state tạo được xóa khi đăng xuất. Đổi phiên mẫu hoặc cài trên thiết bị khác không đọc được món A vừa lưu. | `AppNavHost.kt:144–162,249–256`, `PersonalCookingState.kt:58,111+`. |
| Chạm tên/avatar A | **Frontend một phần.** Tìm kiếm có tab Người dùng và route `public-profile/{nickname}`. Nickname sinh từ tên tác giả fixture kèm chỉ số, avatar là enum. Tác giả trong thẻ/chi tiết là Text và chưa có link sang hồ sơ. | `features/search_filter/SearchScreen.kt:25–41`, `AppNavHost.kt:382–392`, `core/designsystem/RecipeComponents.kt:148`, `RecipeDetailScreen.kt:86`. |
| Hồ sơ và lưới món A | **Frontend còn thiếu.** PublicCookScreen có avatar mẫu, tên và nickname. Thiếu bio, ba bộ đếm, nút theo dõi và lưới bài đăng. RecipeGrid có thể tái dùng, hiện dùng cột thích ứng 144 dp. | `SearchScreen.kt:25–41`, `RecipeComponents.kt:104–125`. |
| Mở và xem chi tiết theo recipeId | **Đã hoàn thành Frontend cục bộ · Chưa tích hợp API.** Route theo ID, tra từ map cục bộ. Có ảnh bìa, tên, mô tả, tác giả, khẩu phần, thời gian, định lượng, bước, ảnh bước và review mẫu. Lượng/đơn vị hiển thị chung trong amount. Bìa có loader HTTPS; ảnh bước mới hỗ trợ URI/resource cục bộ. | `AppNavHost.kt:89,162,180,415–447`, `features/recipe_detail/RecipeDetailScreen.kt:74–173`, `RecipeFeedback.kt`, `domain/model/Recipe.kt`, `RecipeComponents.kt:41`. |
| Theo dõi đồng bộ với Home | **Frontend còn thiếu · Chưa tích hợp API.** Tab Đang theo dõi có UI và trạng thái khách/rỗng, nhưng `bep_nha` được cấp tập tên tác giả từ fixture followedAuthor. Không có thao tác follow/unfollow hoặc refresh theo quan hệ server. | `AppNavHost.kt:146–149`, `features/feed/HomeRecipeSection.kt`, `HomeScreen.kt`. |
| B không sửa/xóa món của A | **Đã hoàn thành bảo vệ Frontend cục bộ · Chưa nghiệm thu quyền trên hai tài khoản thật.** MyRecipes chỉ nhận món của khóa hiện tại. ViewModel kiểm tra quyền khi mở, lưu và xóa. Món mẫu không có quyền quản lý. Backend riêng có kiểm tra tác giả. | `AppNavHost.kt:585–601`, `PersonalCookingState.kt:58–108`, `PersonalCookingStateTest.kt`. |

## Kịch bản nghiệm thu hai tài khoản

1. Sau khi tích hợp, dùng hai thiết bị độc lập trỏ cùng môi trường test. Đăng nhập A và B, đối chiếu `GET /users/me` để xác nhận hai ID khác nhau. B bắt đầu ở trạng thái chưa theo dõi A.
2. A chọn ảnh bìa và ảnh bước qua Photo Picker, đăng món có tiêu đề duy nhất, mô tả riêng, định lượng, khẩu phần và thời gian dễ đối chiếu. Xác minh upload theo hợp đồng đã chốt và phản hồi tạo trả recipeId, authorId của A. Mở lại món sau khi khởi động lại.
3. Trên thiết bị B, tìm nickname A, mở kết quả người dùng. Đối chiếu hồ sơ và bộ đếm, tìm món vừa đăng trong lưới. Mở từ lưới và chạm tác giả để quay về hồ sơ A. So recipeId và nội dung, ảnh bìa/ảnh bước, nguyên liệu/đơn vị, thời gian, khẩu phần và đánh giá với dữ liệu A đã đăng.
4. B theo dõi A, xác nhận nút đổi trạng thái, số người theo dõi và feed Following có bài A sau refresh. B bỏ theo dõi, tải lại và xác nhận món rời feed Following. Nếu feed trả fallback kèm isFollowingEmpty, kiểm tra UI trạng thái rỗng theo thiết kế.
5. B vẫn xem được món công khai. Giao diện không hiện sửa/xóa cho B, kiểm thử API bằng phiên B kỳ vọng 403 và dữ liệu nguyên vẹn. A sửa rồi xóa món, xác nhận hồ sơ/feed của B phản ánh thay đổi khi tải lại và chi tiết trả 404 sau xóa.
6. Trên bản hiện tại chỉ có thể mô phỏng tạo/xem, hồ sơ fixture, chuyển tab và quyền cục bộ. Kịch bản A/B và upload chưa được thực hiện.

## Ưu tiên tiếp theo

1. Xác nhận ref triển khai Backend, contract ảnh bìa và ảnh bước, giới hạn lưới 10 món hay phân trang. Chốt có cần nháp/riêng tư phía server.
2. Khi được giao tích hợp, ánh xạ userId, recipeId, authorId và DTO theo API. Tái dùng SearchScreen, PublicCookScreen, RecipeGrid, RecipeDetailScreen và form/preview. Nickname phục vụ tra hồ sơ theo contract, userId dùng cho follow và quyền.
3. Nối nút tác giả, hồ sơ công khai và follow với state dùng chung theo userId. Làm mới feed và số đếm khi thay đổi theo dõi. Hoàn thành upload theo hợp đồng rồi chạy kịch bản hai thiết bị.

Chỉ thay đổi báo cáo và tài liệu tiến độ. Không thay đổi Android, Backend, Database hay AI Python.
