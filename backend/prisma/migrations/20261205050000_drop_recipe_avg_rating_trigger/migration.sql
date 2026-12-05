-- Migration: 20261205050000_drop_recipe_avg_rating_trigger
-- Gỡ trigger tính avg_rating / rating_count ở tầng DB.
-- Lý do: điểm trung bình đang được tính ở 2 nơi (trigger + hàm recalculateRecipeRating
-- trong social.service.ts). Giữ lại tầng ứng dụng làm nguồn sự thật duy nhất vì nó chạy
-- trong cùng transaction, trả về số liệu mới để đồng bộ Firebase Realtime Database và
-- được bao phủ bởi unit test.
-- Dữ liệu hiện có không thay đổi: trigger đã giữ các cột này nhất quán tới thời điểm gỡ.

DROP TRIGGER IF EXISTS trigger_update_recipe_avg_rating ON "recipe_ratings";
DROP FUNCTION IF EXISTS update_recipe_avg_rating();
