-- Tạo 4 tài khoản người dùng cộng đồng mới và 20 công thức chuẩn DB kèm ảnh Cloudinary đúng từng món
DO $$
DECLARE
  v_cat_id INT;
  v_ing_id INT;
  v_diet_id INT;
BEGIN

  INSERT INTO "users" ("id", "firebase_uid", "email", "nickname", "full_name", "avatar_url", "bio", "role", "created_at", "updated_at") VALUES ('u-comm-haidang-01', 'firebase-comm-haidang-01', 'haidang.kitchen@foodsocial.app', 'bep_haidang', 'Nguyễn Hải Đăng', 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=300', 'Đam mê món nướng, hải sản và ẩm thực đường phố ba miền Việt Nam.', 'USER'::"Role", NOW(), NOW()) ON CONFLICT ("id") DO NOTHING;
  INSERT INTO "users" ("id", "firebase_uid", "email", "nickname", "full_name", "avatar_url", "bio", "role", "created_at", "updated_at") VALUES ('u-comm-thaochi-02', 'firebase-comm-thaochi-02', 'thaochi.eatclean@foodsocial.app', 'thaochi_clean', 'Lê Thảo Chi', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=300', 'Chia sẻ các món gỏi thanh mát, bữa ăn Eat Clean và thực đơn giữ dáng mỗi ngày.', 'USER'::"Role", NOW(), NOW()) ON CONFLICT ("id") DO NOTHING;
  INSERT INTO "users" ("id", "firebase_uid", "email", "nickname", "full_name", "avatar_url", "bio", "role", "created_at", "updated_at") VALUES ('u-comm-duykhang-03', 'firebase-comm-duykhang-03', 'duykhang.cook@foodsocial.app', 'khang_bepnha', 'Trần Duy Khang', 'https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=300', 'Yêu cơm nhà giản dị, canh ngọt và các món mặn đưa cơm cho gia đình.', 'USER'::"Role", NOW(), NOW()) ON CONFLICT ("id") DO NOTHING;
  INSERT INTO "users" ("id", "firebase_uid", "email", "nickname", "full_name", "avatar_url", "bio", "role", "created_at", "updated_at") VALUES ('u-comm-myduyen-04', 'firebase-comm-myduyen-04', 'myduyen.bakery@foodsocial.app', 'duyen_banhngot', 'Phạm Mỹ Duyên', 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=300', 'Mê nấu cháo bổ dưỡng, xôi chè truyền thống và các món ăn nhẹ lành mạnh.', 'USER'::"Role", NOW(), NOW()) ON CONFLICT ("id") DO NOTHING;

  -- Community Recipe 001: Nghêu hấp sả ớt thơm lừng
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-001', 'u-comm-haidang-01', v_cat_id, 'Nghêu hấp sả ớt thơm lừng', 'Nghêu tươi mở miệng ngọt thịt, nước hấp thơm nồng mùi sả gừng và chút cay nhẹ của ớt hiểm.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444248/cookmate/recipes/comm-recipe-001.jpg', 3, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '220 minutes', NOW() - INTERVAL '220 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nghêu (Ngao)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-001-01', 'comm-recipe-001', v_ing_id, 800, 'ngâm sạch cát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-001-02', 'comm-recipe-001', v_ing_id, 4, 'đập dập cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-001-03', 'comm-recipe-001', v_ing_id, 1, 'thái sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-001-04', 'comm-recipe-001', v_ing_id, 2, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chanh tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-001-05', 'comm-recipe-001', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-001-01', 'comm-recipe-001', 1, 'Ngâm nghêu với nước có vài lát ớt khoảng 1 giờ để nhả sạch cát rồi rửa kỹ.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-001-02', 'comm-recipe-001', 2, 'Cho sả đập dập, gừng sợi, ớt và 100ml nước vào nồi đun sôi cho dậy mùi.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-001-03', 'comm-recipe-001', 3, 'Đổ nghêu vào đậy nắp hấp lửa lớn 4 phút đến khi nghêu mở miệng đều rồi tắt bếp.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-001', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-001', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-001', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 002: Nem rán nhân thịt mộc nhĩ giòn rụm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-002', 'u-comm-haidang-01', v_cat_id, 'Nem rán nhân thịt mộc nhĩ giòn rụm', 'Cuốn nem rán vàng ruộm giòn tan, nhân thịt heo xay quyện miến dong, cà rốt và nấm mèo thơm phức.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444250/cookmate/recipes/comm-recipe-002.jpg', 4, 40, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '209 minutes', NOW() - INTERVAL '209 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bánh tráng cuốn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-002-01', 'comm-recipe-002', v_ing_id, 1, 'loại gói nem') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt heo xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-002-02', 'comm-recipe-002', v_ing_id, 300, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm mèo (Mộc nhĩ)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-002-03', 'comm-recipe-002', v_ing_id, 25, 'ngâm nở băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Miến dong' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-002-04', 'comm-recipe-002', v_ing_id, 50, 'ngâm mềm cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-002-05', 'comm-recipe-002', v_ing_id, 1, 'bào sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-002-01', 'comm-recipe-002', 1, 'Trộn đều thịt heo xay, nấm mèo, miến dong, cà rốt, trứng gà và tiêu đen làm nhân.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-002-02', 'comm-recipe-002', 2, 'Trải bánh tráng, cho nhân vào cuốn chặt tay thành từng cuốn đều nhau.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-002-03', 'comm-recipe-002', 3, 'Chiên ngập dầu lửa vừa 12 phút đến khi vàng giòn đều hai mặt.', 720) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Community Recipe 003: Gà xào sả ớt cay nồng đưa cơm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-003', 'u-comm-haidang-01', v_cat_id, 'Gà xào sả ớt cay nồng đưa cơm', 'Thịt đùi gà săn mềm áo lớp sả ớt phi vàng thơm nức mũi, mặn ngọt hài hòa cực kỳ hao cơm.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444251/cookmate/recipes/comm-recipe-003.jpg', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '198 minutes', NOW() - INTERVAL '198 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đùi gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-003-01', 'comm-recipe-003', v_ing_id, 500, 'lọc xương cắt miếng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-003-02', 'comm-recipe-003', v_ing_id, 4, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-003-03', 'comm-recipe-003', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-003-04', 'comm-recipe-003', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột nghệ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-003-05', 'comm-recipe-003', v_ing_id, 3, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-003-01', 'comm-recipe-003', 1, 'Ướp thịt gà với nước mắm, bột nghệ, chút đường và nửa phần sả băm 15 phút.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-003-02', 'comm-recipe-003', 2, 'Phi thơm phần sả ớt còn lại trên chảo dầu nóng.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-003-03', 'comm-recipe-003', 3, 'Cho gà vào xào lửa lớn đến khi săn vàng và thấm đều gia vị.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-003', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 004: Gà luộc lá chanh da vàng giòn
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-004', 'u-comm-haidang-01', v_cat_id, 'Gà luộc lá chanh da vàng giòn', 'Thịt gà luộc chín tới mọng nước, lớp da vàng óng giòn sần sật chấm muối tiêu chanh.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444252/cookmate/recipes/comm-recipe-004.jpg', 4, 40, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '187 minutes', NOW() - INTERVAL '187 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đùi gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-004-01', 'comm-recipe-004', v_ing_id, 700, 'để nguyên miếng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-004-02', 'comm-recipe-004', v_ing_id, 1, 'đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-004-03', 'comm-recipe-004', v_ing_id, 3, 'nướng sơ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-004-04', 'comm-recipe-004', v_ing_id, 8, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chanh tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-004-05', 'comm-recipe-004', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-004-01', 'comm-recipe-004', 1, 'Cho gà vào nồi nước lạnh cùng gừng, hành tím và chút muối đun sôi rồi hạ nhỏ lửa.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-004-02', 'comm-recipe-004', 2, 'Luộc liu riu 20 phút, tắt bếp đậy nắp ủ thêm 10 phút cho thịt chín ngọt.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-004-03', 'comm-recipe-004', 3, 'Vớt gà ngâm nước đá lạnh 5 phút cho da săn giòn rồi chặt miếng vừa ăn.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-004', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-004', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-004', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 005: Bánh mì trứng ốp la dưa leo buổi sáng
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-005', 'u-comm-haidang-01', v_cat_id, 'Bánh mì trứng ốp la dưa leo buổi sáng', 'Bữa sáng quốc dân giòn rụm với trứng ốp la lòng đào béo ngậy, dưa leo mát giòn và tương ớt.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444254/cookmate/recipes/comm-recipe-005.jpg', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '176 minutes', NOW() - INTERVAL '176 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-005-01', 'comm-recipe-005', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dưa leo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-005-02', 'comm-recipe-005', v_ing_id, 1, 'thái lát mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ngò rí (Rau mùi)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-005-03', 'comm-recipe-005', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước tương (Xì dầu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-005-04', 'comm-recipe-005', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tương ớt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-005-05', 'comm-recipe-005', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-005-01', 'comm-recipe-005', 1, 'Ốp la trứng gà trên chảo chống dính với chút dầu hoặc bơ cho lòng trắng giòn viền.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-005-02', 'comm-recipe-005', 2, 'Rạch dọc bánh mì nóng giòn, xếp dưa leo, ngò rí và trứng ốp la vào trong.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-005-03', 'comm-recipe-005', 3, 'Rưới nước tương, tương ớt và rắc chút tiêu đen rồi thưởng thức ngay.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Community Recipe 006: Gỏi gà xé phay bắp cải rau răm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-006', 'u-comm-thaochi-02', v_cat_id, 'Gỏi gà xé phay bắp cải rau răm', 'Thịt ức gà xé phay mềm ngọt trộn bắp cải bào giòn, hành tây và rau răm thơm nức vị chua ngọt.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444255/cookmate/recipes/comm-recipe-006.jpg', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '165 minutes', NOW() - INTERVAL '165 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ức gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-006-01', 'comm-recipe-006', v_ing_id, 350, 'luộc chín xé sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bắp cải trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-006-02', 'comm-recipe-006', v_ing_id, 250, 'bào mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Rau răm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-006-03', 'comm-recipe-006', v_ing_id, 25, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chanh tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-006-04', 'comm-recipe-006', v_ing_id, 1, 'vắt lấy nước') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-006-05', 'comm-recipe-006', v_ing_id, 30, 'rang giã dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-006-01', 'comm-recipe-006', 1, 'Luộc chín ức gà với chút gừng rồi xé sợi vừa ăn.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-006-02', 'comm-recipe-006', 2, 'Pha nước mắm chanh đường tỏi ớt chua ngọt vừa miệng.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-006-03', 'comm-recipe-006', 3, 'Trộn đều bắp cải, ức gà, rau răm với nước trộn gỏi và rắc đậu phộng rang.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-006', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-006', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 007: Gỏi ngó sen tôm thịt giòn mát
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-007', 'u-comm-thaochi-02', v_cat_id, 'Gỏi ngó sen tôm thịt giòn mát', 'Củ sen giòn tan trắng đẹp kết hợp tôm thẻ ngọt thịt, ba chỉ luộc và nước mắm chua ngọt.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444256/cookmate/recipes/comm-recipe-007.jpg', 4, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '154 minutes', NOW() - INTERVAL '154 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Củ sen' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-007-01', 'comm-recipe-007', v_ing_id, 300, 'thái lát mỏng ngâm chanh') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tôm thẻ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-007-02', 'comm-recipe-007', v_ing_id, 200, 'luộc bóc vỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt ba chỉ heo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-007-03', 'comm-recipe-007', v_ing_id, 150, 'luộc thái mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-007-04', 'comm-recipe-007', v_ing_id, 1, 'bào sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-007-05', 'comm-recipe-007', v_ing_id, 35, 'rang giã sơ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-007-01', 'comm-recipe-007', 1, 'Ngâm củ sen thái mỏng với nước pha chanh và chút đường để giữ độ trắng giòn.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-007-02', 'comm-recipe-007', 2, 'Luộc chín tôm thẻ và thịt ba chỉ, cắt miếng vừa ăn.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-007-03', 'comm-recipe-007', 3, 'Trộn củ sen, cà rốt, tôm thịt với nước mắm chua ngọt và rắc đậu phộng.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-007', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 008: Gỏi dưa leo tôm khô đậu phộng giòn thanh
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-008', 'u-comm-thaochi-02', v_cat_id, 'Gỏi dưa leo tôm khô đậu phộng giòn thanh', 'Món gỏi chống ngán cực bắt miệng với dưa leo, cà rốt giòn sần sật và tôm khô đậm vị.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444257/cookmate/recipes/comm-recipe-008.jpg', 3, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '143 minutes', NOW() - INTERVAL '143 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dưa leo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-008-01', 'comm-recipe-008', v_ing_id, 3, 'bỏ ruột bào sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-008-02', 'comm-recipe-008', v_ing_id, 1, 'bào sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tôm khô' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-008-03', 'comm-recipe-008', v_ing_id, 40, 'ngâm mềm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chanh tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-008-04', 'comm-recipe-008', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-008-05', 'comm-recipe-008', v_ing_id, 30, 'rang giã dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-008-01', 'comm-recipe-008', 1, 'Ngâm tôm khô nước ấm 10 phút cho mềm rồi để ráo.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-008-02', 'comm-recipe-008', 2, 'Pha sốt trộn gồm nước mắm, đường, nước cốt chanh và tỏi ớt băm.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-008-03', 'comm-recipe-008', 3, 'Trộn đều dưa leo, cà rốt, tôm khô với nước sốt và rắc đậu phộng rang.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-008', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-008', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 009: Gỏi cuốn chay đậu hũ bún rau sống
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-009', 'u-comm-thaochi-02', v_cat_id, 'Gỏi cuốn chay đậu hũ bún rau sống', 'Gỏi cuốn thanh đạm đầy sắc màu với đậu hũ chiên vàng, bún tươi, xà lách và dưa leo giòn mát.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444258/cookmate/recipes/comm-recipe-009.jpg', 3, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '132 minutes', NOW() - INTERVAL '132 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bánh tráng cuốn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-009-01', 'comm-recipe-009', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu hũ chiên' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-009-02', 'comm-recipe-009', v_ing_id, 4, 'thái thanh dài') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bún tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-009-03', 'comm-recipe-009', v_ing_id, 200, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Xà lách' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-009-04', 'comm-recipe-009', v_ing_id, 150, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dưa leo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-009-05', 'comm-recipe-009', v_ing_id, 1, 'thái thanh') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-009-01', 'comm-recipe-009', 1, 'Rửa sạch xà lách, cắt thanh dài đậu hũ chiên và dưa leo.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-009-02', 'comm-recipe-009', 2, 'Nhúng bánh tráng sơ qua nước lọc, xếp rau, bún, đậu hũ vào cuốn chắc tay.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-009-03', 'comm-recipe-009', 3, 'Pha nước tương đậu phộng béo bùi để chấm kèm.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-009', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-009', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-009', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 010: Su su cà rốt luộc chấm muối đậu phộng
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-010', 'u-comm-thaochi-02', v_cat_id, 'Su su cà rốt luộc chấm muối đậu phộng', 'Rau củ luộc chín tới giữ trọn vị ngọt tự nhiên, thanh nhẹ giải ngán cho bữa cơm gia đình.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444259/cookmate/recipes/comm-recipe-010.jpg', 3, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '121 minutes', NOW() - INTERVAL '121 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Su su' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-010-01', 'comm-recipe-010', v_ing_id, 2, 'gọt vỏ cắt miếng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-010-02', 'comm-recipe-010', v_ing_id, 2, 'gọt vỏ cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-010-03', 'comm-recipe-010', v_ing_id, 50, 'rang giã nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-010-04', 'comm-recipe-010', v_ing_id, 4, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-010-01', 'comm-recipe-010', 1, 'Đun sôi nồi nước với chút muối tinh để rau củ giữ màu tươi.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-010-02', 'comm-recipe-010', 2, 'Cho cà rốt vào luộc trước 4 phút, sau đó cho su su vào luộc thêm 4 phút.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-010-03', 'comm-recipe-010', 3, 'Vớt ra để ráo, ăn kèm muối đậu phộng rang thơm bùi.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-010', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-010', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-010', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 011: Canh khổ qua nhồi thịt thanh mát
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-011', 'u-comm-duykhang-03', v_cat_id, 'Canh khổ qua nhồi thịt thanh mát', 'Khổ qua ninh mềm dịu vị đắng, nhân thịt heo xay mộc nhĩ dai ngọt, nước canh trong veo bổ mát.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444261/cookmate/recipes/comm-recipe-011.jpg', 4, 40, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '110 minutes', NOW() - INTERVAL '110 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Khổ qua (Mướp đắng)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-011-01', 'comm-recipe-011', v_ing_id, 3, 'cắt khúc bỏ ruột') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt heo xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-011-02', 'comm-recipe-011', v_ing_id, 250, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm mèo (Mộc nhĩ)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-011-03', 'comm-recipe-011', v_ing_id, 20, 'ngâm nở băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-011-04', 'comm-recipe-011', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hạt nêm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-011-05', 'comm-recipe-011', v_ing_id, 8, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-011-01', 'comm-recipe-011', 1, 'Trộn thịt heo xay với nấm mèo băm, hành tím, tiêu và hạt nêm rồi nhồi chặt vào khổ qua.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-011-02', 'comm-recipe-011', 2, 'Đun sôi 1.2 lít nước, thả khổ qua vào nấu lửa vừa 25 phút cho mềm.', 1500) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-011-03', 'comm-recipe-011', 3, 'Hớt bọt kỹ cho nước trong, nêm lại gia vị rồi rắc hành lá và tiêu.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-011', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-011', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 012: Cá hấp gừng hành nấm hương
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-012', 'u-comm-duykhang-03', v_cat_id, 'Cá hấp gừng hành nấm hương', 'Cá hấp chín tới ngọt thịt mềm mịn, thơm nức mùi gừng sợi, hành lá và nước tương dầu mè.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444262/cookmate/recipes/comm-recipe-012.jpg', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '99 minutes', NOW() - INTERVAL '99 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá rô phi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-012-01', 'comm-recipe-012', v_ing_id, 600, 'làm sạch khía thân') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-012-02', 'comm-recipe-012', v_ing_id, 1, 'thái sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-012-03', 'comm-recipe-012', v_ing_id, 30, 'tước sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm hương tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-012-04', 'comm-recipe-012', v_ing_id, 80, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước tương (Xì dầu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-012-05', 'comm-recipe-012', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-012-01', 'comm-recipe-012', 1, 'Xát chút muối và gừng lên thân cá, đặt nấm hương và gừng sợi lên trên.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-012-02', 'comm-recipe-012', 2, 'Hấp cách thủy lửa lớn 15 phút đến khi cá chín đều.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-012-03', 'comm-recipe-012', 3, 'Rưới nước tương pha chút dầu mè và rắc hành lá sợi lên trên.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-012', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-012', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-012', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 013: Trứng chiên thịt bằm hành lá vàng ươm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-013', 'u-comm-duykhang-03', v_cat_id, 'Trứng chiên thịt bằm hành lá vàng ươm', 'Món ăn quốc dân thơm phức, trứng chiên phồng mềm quyện thịt heo bằm đậm vị và hành lá.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444263/cookmate/recipes/comm-recipe-013.jpg', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '88 minutes', NOW() - INTERVAL '88 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-013-01', 'comm-recipe-013', v_ing_id, 3, 'đánh tan') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt heo xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-013-02', 'comm-recipe-013', v_ing_id, 120, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-013-03', 'comm-recipe-013', v_ing_id, 20, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-013-04', 'comm-recipe-013', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-013-05', 'comm-recipe-013', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-013-01', 'comm-recipe-013', 1, 'Xào sơ thịt heo xay với hành tím băm và chút tiêu cho chín thơm.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-013-02', 'comm-recipe-013', 2, 'Đánh tan trứng gà với nước mắm, hành lá rồi trộn thịt bằm vào.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-013-03', 'comm-recipe-013', 3, 'Chiên trên chảo nóng lửa vừa mỗi mặt 3 phút đến khi vàng đều.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-013', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-013', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 014: Trứng xào cà chua mềm béo đưa cơm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-014', 'u-comm-duykhang-03', v_cat_id, 'Trứng xào cà chua mềm béo đưa cơm', 'Trứng tơi mềm béo quyện sốt cà chua chín đỏ chua ngọt dịu nhẹ, nấu cực nhanh trong 10 phút.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444264/cookmate/recipes/comm-recipe-014.jpg', 2, 12, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '77 minutes', NOW() - INTERVAL '77 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-014-01', 'comm-recipe-014', v_ing_id, 3, 'đánh tan') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà chua' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-014-02', 'comm-recipe-014', v_ing_id, 3, 'bổ múi cau') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-014-03', 'comm-recipe-014', v_ing_id, 15, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-014-04', 'comm-recipe-014', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-014-05', 'comm-recipe-014', v_ing_id, 3, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-014-01', 'comm-recipe-014', 1, 'Tráng sơ trứng gà cho vừa đông mềm rồi múc ra bát riêng.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-014-02', 'comm-recipe-014', 2, 'Xào cà chua với chút dầu và muối đến khi ra nước sốt sánh đỏ.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-014-03', 'comm-recipe-014', 3, 'Cho trứng vào đảo nhẹ tay 1 phút, rắc hành lá và tắt bếp.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-014', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-014', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 015: Canh trứng cà chua hành lá nhanh gọn
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-015', 'u-comm-duykhang-03', v_cat_id, 'Canh trứng cà chua hành lá nhanh gọn', 'Tô canh mây trứng bồng bềnh đẹp mắt, vị chua thanh từ cà chua tươi cực dễ ăn.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444265/cookmate/recipes/comm-recipe-015.jpg', 3, 12, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '66 minutes', NOW() - INTERVAL '66 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-015-01', 'comm-recipe-015', v_ing_id, 2, 'đánh tan') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà chua' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-015-02', 'comm-recipe-015', v_ing_id, 2, 'bổ múi cau') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-015-03', 'comm-recipe-015', v_ing_id, 20, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hạt nêm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-015-04', 'comm-recipe-015', v_ing_id, 6, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-015-05', 'comm-recipe-015', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-015-01', 'comm-recipe-015', 1, 'Xào sơ cà chua với chút dầu cho lên màu đẹp rồi đổ 800ml nước đun sôi.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-015-02', 'comm-recipe-015', 2, 'Nêm hạt nêm và muối, rót từ từ trứng đánh tan theo vòng tròn khuấy nhẹ tạo vân mây.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-015-03', 'comm-recipe-015', 3, 'Rắc hành lá và tiêu đen rồi tắt bếp ngay.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-015', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-015', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-015', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 016: Trứng hấp mộc nhĩ mềm mịn kiểu Nhật
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-016', 'u-comm-myduyen-04', v_cat_id, 'Trứng hấp mộc nhĩ mềm mịn kiểu Nhật', 'Trứng hấp mềm tan mịn như đậu hũ non, điểm xuyết nấm mèo giòn và hành lá thơm nhẹ.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444266/cookmate/recipes/comm-recipe-016.jpg', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '55 minutes', NOW() - INTERVAL '55 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-016-01', 'comm-recipe-016', v_ing_id, 3, 'đánh tan lọc qua rây') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm mèo (Mộc nhĩ)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-016-02', 'comm-recipe-016', v_ing_id, 15, 'thái sợi nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-016-03', 'comm-recipe-016', v_ing_id, 15, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước tương (Xì dầu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-016-04', 'comm-recipe-016', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu mè' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-016-05', 'comm-recipe-016', v_ing_id, 5, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-016-01', 'comm-recipe-016', 1, 'Đánh tan trứng với 180ml nước ấm theo tỷ lệ 1:1.5 rồi lọc qua rây cho mịn.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-016-02', 'comm-recipe-016', 2, 'Đậy màng bọc thực phẩm châm lỗ nhỏ, hấp lửa nhỏ 12 phút.', 720) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-016-03', 'comm-recipe-016', 3, 'Rưới nước tương, dầu mè, thêm nấm mèo và hành lá hấp thêm 2 phút.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-016', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-016', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-016', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 017: Cháo gà đậu xanh hành gừng bổ dưỡng
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-017', 'u-comm-myduyen-04', v_cat_id, 'Cháo gà đậu xanh hành gừng bổ dưỡng', 'Nồi cháo sánh mịn ngọt thanh từ thịt gà và đậu xanh bùi, thêm gừng sợi ấm bụng.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444267/cookmate/recipes/comm-recipe-017.jpg', 4, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '44 minutes', NOW() - INTERVAL '44 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gạo tẻ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-017-01', 'comm-recipe-017', v_ing_id, 150, 'vo sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu xanh không vỏ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-017-02', 'comm-recipe-017', v_ing_id, 50, 'ngâm mềm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ức gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-017-03', 'comm-recipe-017', v_ing_id, 250, 'luộc xé sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-017-04', 'comm-recipe-017', v_ing_id, 1, 'thái sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-017-05', 'comm-recipe-017', v_ing_id, 25, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-017-01', 'comm-recipe-017', 1, 'Luộc ức gà với 1.5 lít nước rồi vớt gà ra xé sợi.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-017-02', 'comm-recipe-017', 2, 'Cho gạo tẻ và đậu xanh vào nước luộc gà ninh lửa nhỏ 30 phút cho nhừ sánh.', 1800) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-017-03', 'comm-recipe-017', 3, 'Nêm gia vị vừa ăn, múc cháo ra tô thêm gà xé, hành lá và gừng sợi.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-017', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 018: Cháo nấm hương cà rốt chay thanh đạm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-018', 'u-comm-myduyen-04', v_cat_id, 'Cháo nấm hương cà rốt chay thanh đạm', 'Cháo trắng ninh nhừ quyện nấm hương tươi thơm nức và cà rốt ngọt dịu, nhẹ bụng dễ tiêu.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444268/cookmate/recipes/comm-recipe-018.jpg', 3, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '33 minutes', NOW() - INTERVAL '33 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gạo tẻ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-018-01', 'comm-recipe-018', v_ing_id, 140, 'vo sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm hương tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-018-02', 'comm-recipe-018', v_ing_id, 120, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-018-03', 'comm-recipe-018', v_ing_id, 1, 'thái hạt lựu') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-018-04', 'comm-recipe-018', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu mè' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-018-05', 'comm-recipe-018', v_ing_id, 5, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-018-01', 'comm-recipe-018', 1, 'Ninh gạo tẻ với 1.2 lít nước trong 25 phút cho hạt gạo nở bung.', 1500) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-018-02', 'comm-recipe-018', 2, 'Xào sơ nấm hương và cà rốt với chút hạt nêm rồi trút vào nồi cháo nấu thêm 8 phút.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-018-03', 'comm-recipe-018', 3, 'Múc cháo ra tô, nhỏ vài giọt dầu mè và rắc hành lá.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-018', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-018', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-018', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 019: Xôi đậu xanh hành phi dẻo thơm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-019', 'u-comm-myduyen-04', v_cat_id, 'Xôi đậu xanh hành phi dẻo thơm', 'Hạt xôi nếp căng bóng dẻo mềm bọc lớp đậu xanh đồ tơi bùi, thơm nức mùi hành tím phi vàng.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444269/cookmate/recipes/comm-recipe-019.jpg', 4, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '22 minutes', NOW() - INTERVAL '22 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gạo nếp' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-019-01', 'comm-recipe-019', v_ing_id, 300, 'ngâm 4 giờ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu xanh không vỏ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-019-02', 'comm-recipe-019', v_ing_id, 150, 'ngâm 2 giờ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-019-03', 'comm-recipe-019', v_ing_id, 4, 'thái lát phi vàng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-019-04', 'comm-recipe-019', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-019-05', 'comm-recipe-019', v_ing_id, 4, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-019-01', 'comm-recipe-019', 1, 'Trộn gạo nếp và đậu xanh với chút muối tinh rồi cho vào xửng đồ chín 30 phút.', 1800) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-019-02', 'comm-recipe-019', 2, 'Phi vàng giòn hành tím thái lát với dầu ăn.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-019-03', 'comm-recipe-019', 3, 'Rưới dầu hành vào xôi đảo tơi, múc ra đĩa rắc hành phi vàng rụm.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-019', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-019', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Community Recipe 020: Mì trộn rau củ nấm đông cô dầu mè
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('comm-recipe-020', 'u-comm-myduyen-04', v_cat_id, 'Mì trộn rau củ nấm đông cô dầu mè', 'Sợi mì dai ngon trộn sốt nước tương dầu mè thơm lừng cùng nấm hương, cải ngọt và cà rốt giòn.', 'https://res.cloudinary.com/xnyywmdm/image/upload/v1796444270/cookmate/recipes/comm-recipe-020.jpg', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '11 minutes', NOW() - INTERVAL '11 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mì Ý (Spaghetti)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-020-01', 'comm-recipe-020', v_ing_id, 160, 'luộc chín tới') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm hương tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-020-02', 'comm-recipe-020', v_ing_id, 80, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cải ngọt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-020-03', 'comm-recipe-020', v_ing_id, 150, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-020-04', 'comm-recipe-020', v_ing_id, 1, 'thái sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu mè' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('comm-ri-020-05', 'comm-recipe-020', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-020-01', 'comm-recipe-020', 1, 'Luộc mì chín tới, chần sơ cải ngọt và cà rốt sợi rồi vớt ra để ráo.', 540) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-020-02', 'comm-recipe-020', 2, 'Xào thơm nấm hương với nước tương và chút đường.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('comm-rs-020-03', 'comm-recipe-020', 3, 'Trộn mì cùng rau củ, nấm và dầu mè, rắc thêm chút tiêu đen thưởng thức nóng.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-020', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-020', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('comm-recipe-020', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

END $$;
