-- Bổ sung 80 công thức nấu ăn chuẩn cấu trúc DB với tác giả Quynh Anh (@quynhanh)
DO $$
DECLARE
  v_author_id TEXT;
  v_cat_id INT;
  v_ing_id INT;
  v_diet_id INT;
BEGIN
  SELECT id INTO v_author_id FROM "users" WHERE id = '753a4473-7a0c-43a4-9eae-2815e6c6c5ff' OR lower(nickname) = 'quynhanh' OR lower(email) = 'irisdo.qa@gmail.com' LIMIT 1;
  IF v_author_id IS NULL THEN
    RETURN;
  END IF;

  -- Recipe 001: Sườn non ram mặn ngọt
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-001', v_author_id, v_cat_id, 'Sườn non ram mặn ngọt', 'Sườn non mềm rục, thấm đẫm sốt mặn ngọt óng ả, cực kỳ đưa cơm cho bữa tối gia đình.', 'https://images.unsplash.com/photo-1544025162-d76694265947?w=800', 3, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '560 minutes', NOW() - INTERVAL '560 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sườn non heo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-001-01', 'qa-recipe-001', v_ing_id, 500, 'chặt miếng vừa ăn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-001-02', 'qa-recipe-001', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-001-03', 'qa-recipe-001', v_ing_id, 3, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-001-04', 'qa-recipe-001', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường nâu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-001-05', 'qa-recipe-001', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-001-01', 'qa-recipe-001', 1, 'Chần sơ sườn non với nước sôi 3 phút rồi rửa sạch để khử mùi.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-001-02', 'qa-recipe-001', 2, 'Phi thơm hành tím và tỏi với chút dầu ăn, cho sườn vào đảo săn mặt.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-001-03', 'qa-recipe-001', 3, 'Thêm nước mắm, đường nâu và 150ml nước lọc, rim lửa nhỏ đến khi sốt sánh keo.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-001', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 002: Thịt nạc vai nướng sả mật ong
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-002', v_author_id, v_cat_id, 'Thịt nạc vai nướng sả mật ong', 'Thịt nạc vai mềm ẩm không bị khô, thơm nồng mùi sả và vị ngọt thanh từ mật ong nguyên chất.', 'https://images.unsplash.com/photo-1529692236671-f1f6cf9683ba?w=800', 3, 40, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '553 minutes', NOW() - INTERVAL '553 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt nạc vai heo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-002-01', 'qa-recipe-002', v_ing_id, 450, 'thái lát dày 1cm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-002-02', 'qa-recipe-002', v_ing_id, 3, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-002-03', 'qa-recipe-002', v_ing_id, 3, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-002-04', 'qa-recipe-002', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-002-05', 'qa-recipe-002', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-002-01', 'qa-recipe-002', 1, 'Ướp thịt nạc vai với sả, tỏi, mật ong và nước mắm trong 20 phút.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-002-02', 'qa-recipe-002', 2, 'Xếp thịt vào nồi chiên không dầu, nướng 180°C mỗi mặt 10 phút.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-002-03', 'qa-recipe-002', 3, 'Cắt miếng vừa ăn, dùng kèm rau sống và cơm nóng.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-002', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 003: Thịt cốt lết áp chảo sốt tiêu đen
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-003', v_author_id, v_cat_id, 'Thịt cốt lết áp chảo sốt tiêu đen', 'Miếng cốt lết mềm mọng áp chảo vàng đều, rưới sốt tiêu đen thơm cay đậm đà.', 'https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=800', 2, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '546 minutes', NOW() - INTERVAL '546 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt cốt lết heo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-003-01', 'qa-recipe-003', v_ing_id, 400, 'dần mềm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tiêu đen xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-003-02', 'qa-recipe-003', v_ing_id, 8, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu hào' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-003-03', 'qa-recipe-003', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-003-04', 'qa-recipe-003', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-003-05', 'qa-recipe-003', v_ing_id, 3, 'đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-003-01', 'qa-recipe-003', 1, 'Ướp cốt lết với tiêu đen, chút muối và dầu hào trong 15 phút.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-003-02', 'qa-recipe-003', 2, 'Áp chảo thịt với bơ lạt và tỏi đến khi vàng đều hai mặt.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-003-03', 'qa-recipe-003', 3, 'Đun sôi phần nước sốt tiêu đen còn lại rưới lên trên rồi thưởng thức.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-003', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-003', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 004: Thịt ba chỉ rang cháy cạnh hành lá
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-004', v_author_id, v_cat_id, 'Thịt ba chỉ rang cháy cạnh hành lá', 'Ba chỉ xém cạnh béo bùi, thơm nức mùi nước mắm tỏi và hành lá xanh mướt.', 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '539 minutes', NOW() - INTERVAL '539 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt ba chỉ heo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-004-01', 'qa-recipe-004', v_ing_id, 400, 'thái mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-004-02', 'qa-recipe-004', v_ing_id, 30, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-004-03', 'qa-recipe-004', v_ing_id, 2, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-004-04', 'qa-recipe-004', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-004-05', 'qa-recipe-004', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-004-01', 'qa-recipe-004', 1, 'Rang ba chỉ trên chảo nóng không dầu cho ra bớt mỡ và xém vàng các cạnh.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-004-02', 'qa-recipe-004', 2, 'Chắt bớt mỡ, phi thơm hành tím rồi nêm nước mắm và đường đảo đều.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-004-03', 'qa-recipe-004', 3, 'Cho hành lá vào đảo nhanh tay rồi tắt bếp.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-004', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 005: Sườn non hầm củ sen táo đỏ
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-005', v_author_id, v_cat_id, 'Sườn non hầm củ sen táo đỏ', 'Nước dùng ngọt thanh tự nhiên từ sườn non và củ sen bùi giòn, bổ dưỡng cho cả nhà.', 'https://images.unsplash.com/photo-1547592166-23ac45744acd?w=800', 4, 50, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '532 minutes', NOW() - INTERVAL '532 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sườn non heo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-005-01', 'qa-recipe-005', v_ing_id, 500, 'chặt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Củ sen' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-005-02', 'qa-recipe-005', v_ing_id, 300, 'gọt vỏ thái khoanh') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-005-03', 'qa-recipe-005', v_ing_id, 1, 'tỉa hoa') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-005-04', 'qa-recipe-005', v_ing_id, 20, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-005-05', 'qa-recipe-005', v_ing_id, 8, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-005-01', 'qa-recipe-005', 1, 'Chần sơ sườn non rồi cho vào nồi hầm với 1.5 lít nước trong 25 phút.', 1500) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-005-02', 'qa-recipe-005', 2, 'Cho củ sen và cà rốt vào hầm thêm 20 phút đến khi mềm vừa.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-005-03', 'qa-recipe-005', 3, 'Nêm muối, hạt nêm vừa miệng và rắc hành lá trước khi múc ra tô.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-005', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 006: Bò kho nạm mềm thơm ngũ vị
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-006', v_author_id, v_cat_id, 'Bò kho nạm mềm thơm ngũ vị', 'Thịt nạm bò gân mềm tan, nước sốt sánh đỏ thơm mùi sả và ngũ vị hương, ăn kèm bánh mì hoặc hủ tiếu.', 'https://images.unsplash.com/photo-1588168333986-5078d3ae3976?w=800', 4, 60, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '525 minutes', NOW() - INTERVAL '525 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt nạm bò' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-006-01', 'qa-recipe-006', v_ing_id, 600, 'cắt khối vuông') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-006-02', 'qa-recipe-006', v_ing_id, 2, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-006-03', 'qa-recipe-006', v_ing_id, 3, 'đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột ngũ vị hương' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-006-04', 'qa-recipe-006', v_ing_id, 8, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tương cà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-006-05', 'qa-recipe-006', v_ing_id, 40, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-006-01', 'qa-recipe-006', 1, 'Ướp thịt nạm bò với ngũ vị hương, gừng tỏi băm và tương cà trong 25 phút.', 1500) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-006-02', 'qa-recipe-006', 2, 'Xào săn thịt bò với sả đập dập, đổ nước ngập mặt và ninh lửa nhỏ 40 phút.', 2400) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-006-03', 'qa-recipe-006', 3, 'Cho cà rốt vào nấu thêm 15 phút đến khi mềm, nêm nếm lại cho đậm đà.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 007: Bắp bò luộc mắm gừng chấm rau sống
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-007', v_author_id, v_cat_id, 'Bắp bò luộc mắm gừng chấm rau sống', 'Bắp bò giòn sần sật, giữ nguyên vị ngọt thịt, chấm nước mắm gừng tỏi ớt cực cuốn.', 'https://images.unsplash.com/photo-1558030006-450675393462?w=800', 4, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '518 minutes', NOW() - INTERVAL '518 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt bắp bò' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-007-01', 'qa-recipe-007', v_ing_id, 500, 'để nguyên khối') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-007-02', 'qa-recipe-007', v_ing_id, 1, 'đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-007-03', 'qa-recipe-007', v_ing_id, 2, 'đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-007-04', 'qa-recipe-007', v_ing_id, 35, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-007-05', 'qa-recipe-007', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-007-01', 'qa-recipe-007', 1, 'Luộc bắp bò cùng gừng và sả đập dập trong 35 phút đến khi chín mềm.', 2100) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-007-02', 'qa-recipe-007', 2, 'Vớt bắp bò ngâm nước đá lạnh 5 phút để thịt săn giòn rồi thái lát mỏng.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-007-03', 'qa-recipe-007', 3, 'Pha nước mắm gừng tỏi ớt chanh đường rồi dọn ăn kèm rau thơm.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-007', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-007', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-007', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 008: Thịt bò xào bông cải xanh dầu hào
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-008', v_author_id, v_cat_id, 'Thịt bò xào bông cải xanh dầu hào', 'Thịt bò thăn mềm ngọt kết hợp bông cải xanh giòn rụm, giàu đạm và chất xơ.', 'https://images.unsplash.com/photo-1600891964092-4316c288032e?w=800', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '511 minutes', NOW() - INTERVAL '511 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt bò thăn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-008-01', 'qa-recipe-008', v_ing_id, 250, 'thái mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bông cải xanh (Súp lơ)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-008-02', 'qa-recipe-008', v_ing_id, 300, 'tách bông nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-008-03', 'qa-recipe-008', v_ing_id, 3, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu hào' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-008-04', 'qa-recipe-008', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-008-05', 'qa-recipe-008', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-008-01', 'qa-recipe-008', 1, 'Chần sơ bông cải xanh trong nước sôi có chút muối 2 phút rồi vớt ra.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-008-02', 'qa-recipe-008', 2, 'Xào nhanh thịt bò trên lửa lớn với tỏi băm cho chín tái rồi trút ra đĩa.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-008-03', 'qa-recipe-008', 3, 'Xào bông cải với dầu hào, cho thịt bò vào đảo đều 1 phút rồi tắt bếp.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-008', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-008', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 009: Thịt bò xào hành tây cần tây
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-009', v_author_id, v_cat_id, 'Thịt bò xào hành tây cần tây', 'Món xào quen thuộc đậm đà với thịt bò mềm, hành tây ngọt và cần tây thơm giòn.', 'https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=800', 3, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '504 minutes', NOW() - INTERVAL '504 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt bò thăn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-009-01', 'qa-recipe-009', v_ing_id, 300, 'thái lát mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tây' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-009-02', 'qa-recipe-009', v_ing_id, 1, 'thái múi cau') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Rau cần tây' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-009-03', 'qa-recipe-009', v_ing_id, 150, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-009-04', 'qa-recipe-009', v_ing_id, 3, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu hào' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-009-05', 'qa-recipe-009', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-009-01', 'qa-recipe-009', 1, 'Ướp thịt bò với dầu hào, tiêu đen và chút dầu ăn 10 phút.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-009-02', 'qa-recipe-009', 2, 'Phi thơm tỏi, xào thịt bò chín tái trên lửa lớn rồi vớt ra.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-009-03', 'qa-recipe-009', 3, 'Xào hành tây và cần tây vừa chín tới, trút bò vào đảo đều rồi dọn nóng.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-009', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-009', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 010: Thịt bò xào khổ qua giòn ngọt
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-010', v_author_id, v_cat_id, 'Thịt bò xào khổ qua giòn ngọt', 'Khổ qua thái mỏng bớt đắng kết hợp thịt bò xào mềm, thanh mát giải nhiệt ngày nóng.', 'https://images.unsplash.com/photo-1588168333986-5078d3ae3976?w=800', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '497 minutes', NOW() - INTERVAL '497 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt bò thăn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-010-01', 'qa-recipe-010', v_ing_id, 250, 'thái mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Khổ qua (Mướp đắng)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-010-02', 'qa-recipe-010', v_ing_id, 2, 'bỏ ruột thái lát mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-010-03', 'qa-recipe-010', v_ing_id, 3, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước tương (Xì dầu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-010-04', 'qa-recipe-010', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tiêu đen xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-010-05', 'qa-recipe-010', v_ing_id, 5, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-010-01', 'qa-recipe-010', 1, 'Ngâm khổ qua thái lát trong nước đá 10 phút để giảm đắng và tăng độ giòn.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-010-02', 'qa-recipe-010', 2, 'Xào nhanh thịt bò với tỏi băm cho chín tái.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-010-03', 'qa-recipe-010', 3, 'Cho khổ qua vào xào lửa lớn 3 phút, nêm nước tương và tiêu đen.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-010', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-010', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-010', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 011: Cánh gà chiên nước mắm tỏi ớt
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-011', v_author_id, v_cat_id, 'Cánh gà chiên nước mắm tỏi ớt', 'Cánh gà vỏ giòn rụm, áo lớp sốt nước mắm tỏi ớt sánh bóng thơm lừng.', 'https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=800', 3, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '490 minutes', NOW() - INTERVAL '490 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cánh gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-011-01', 'qa-recipe-011', v_ing_id, 500, 'chặt đôi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-011-02', 'qa-recipe-011', v_ing_id, 4, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-011-03', 'qa-recipe-011', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-011-04', 'qa-recipe-011', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-011-05', 'qa-recipe-011', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-011-01', 'qa-recipe-011', 1, 'Chiên cánh gà ngập dầu đến khi vàng giòn hai mặt rồi vớt ra giấy thấm dầu.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-011-02', 'qa-recipe-011', 2, 'Pha sốt gồm nước mắm, đường, tỏi ớt băm và 2 thìa nước lọc.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-011-03', 'qa-recipe-011', 3, 'Đun sôi sốt cho sánh lại, cho cánh gà vào xóc đều tay rồi bày ra đĩa.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-011', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 012: Cánh gà nướng mật ong bơ tỏi
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-012', v_author_id, v_cat_id, 'Cánh gà nướng mật ong bơ tỏi', 'Cánh gà nướng thơm béo vị bơ tỏi, da vàng óng ngọt nhẹ từ mật ong.', 'https://images.unsplash.com/photo-1562967914-608f82629710?w=800', 3, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '483 minutes', NOW() - INTERVAL '483 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cánh gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-012-01', 'qa-recipe-012', v_ing_id, 500, 'khía nhẹ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-012-02', 'qa-recipe-012', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-012-03', 'qa-recipe-012', v_ing_id, 25, 'đun chảy') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-012-04', 'qa-recipe-012', v_ing_id, 4, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước tương (Xì dầu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-012-05', 'qa-recipe-012', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-012-01', 'qa-recipe-012', 1, 'Ướp cánh gà với bơ tan chảy, tỏi, mật ong và nước tương trong 20 phút.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-012-02', 'qa-recipe-012', 2, 'Nướng nồi chiên không dầu ở 180°C trong 18 phút, lật giữa chừng.', 1080) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-012-03', 'qa-recipe-012', 3, 'Phết thêm lớp mật ong mỏng nướng thêm 3 phút cho bóng đẹp.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 013: Ức gà áp chảo sốt chanh mật ong
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-013', v_author_id, v_cat_id, 'Ức gà áp chảo sốt chanh mật ong', 'Ức gà mềm mọng không khô bã, quyện sốt chanh mật ong chua ngọt thanh nhẹ chuẩn Eat Clean.', 'https://images.unsplash.com/photo-1598103442097-8b74394b95c6?w=800', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '476 minutes', NOW() - INTERVAL '476 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ức gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-013-01', 'qa-recipe-013', v_ing_id, 300, 'khía caro') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chanh tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-013-02', 'qa-recipe-013', v_ing_id, 1, 'vắt lấy nước') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-013-03', 'qa-recipe-013', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-013-04', 'qa-recipe-013', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ô liu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-013-05', 'qa-recipe-013', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-013-01', 'qa-recipe-013', 1, 'Ướp ức gà với muối tiêu và dầu ô liu 10 phút.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-013-02', 'qa-recipe-013', 2, 'Áp chảo ức gà lửa vừa mỗi mặt 4 phút cho chín tới.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-013-03', 'qa-recipe-013', 3, 'Đổ hỗn hợp nước cốt chanh, mật ong, tỏi vào đun sệt rồi rưới lên gà.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-013', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 014: Đùi gà kho gừng sả đậm vị
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-014', v_author_id, v_cat_id, 'Đùi gà kho gừng sả đậm vị', 'Đùi gà săn chắc thơm nồng vị gừng sả, nước kho đậm đà ăn kèm cơm trắng nóng hổi.', 'https://images.unsplash.com/photo-1532550907401-a500c9a57435?w=800', 3, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '469 minutes', NOW() - INTERVAL '469 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đùi gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-014-01', 'qa-recipe-014', v_ing_id, 500, 'chặt miếng vừa ăn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-014-02', 'qa-recipe-014', v_ing_id, 1, 'thái sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-014-03', 'qa-recipe-014', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-014-04', 'qa-recipe-014', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường nâu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-014-05', 'qa-recipe-014', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-014-01', 'qa-recipe-014', 1, 'Ướp đùi gà với nước mắm, đường nâu, sả và gừng sợi 15 phút.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-014-02', 'qa-recipe-014', 2, 'Xào săn thịt gà trên lửa lớn cho thơm.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-014-03', 'qa-recipe-014', 3, 'Thêm 150ml nước lọc, kho lửa nhỏ 20 phút đến khi nước sánh lại.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 015: Vịt kho gừng thơm lừng kiểu miền Tây
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-015', v_author_id, v_cat_id, 'Vịt kho gừng thơm lừng kiểu miền Tây', 'Thịt vịt béo mềm không hôi, kho cùng gừng tươi và nước dừa đậm đà chuẩn vị cơm nhà.', 'https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=800', 4, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '462 minutes', NOW() - INTERVAL '462 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt vịt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-015-01', 'qa-recipe-015', v_ing_id, 700, 'chặt miếng vừa') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-015-02', 'qa-recipe-015', v_ing_id, 2, 'đập dập thái sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-015-03', 'qa-recipe-015', v_ing_id, 3, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-015-04', 'qa-recipe-015', v_ing_id, 40, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường nâu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-015-05', 'qa-recipe-015', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-015-01', 'qa-recipe-015', 1, 'Xát muối và gừng lên thịt vịt rồi rửa sạch để khử mùi.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-015-02', 'qa-recipe-015', 2, 'Phi thơm hành tím và gừng, cho thịt vịt vào đảo săn.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-015-03', 'qa-recipe-015', 3, 'Nêm nước mắm, đường nâu và kho lửa vừa 30 phút đến khi thịt mềm thấm.', 1800) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 016: Vịt om sả riềng đậm đà
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-016', v_author_id, v_cat_id, 'Vịt om sả riềng đậm đà', 'Thịt vịt om mềm với riềng, sả và nghệ tươi tạo màu vàng đẹp mắt, hương thơm quyến rũ.', 'https://images.unsplash.com/photo-1562967914-608f82629710?w=800', 4, 50, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '455 minutes', NOW() - INTERVAL '455 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt vịt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-016-01', 'qa-recipe-016', v_ing_id, 650, 'chặt miếng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Riềng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-016-02', 'qa-recipe-016', v_ing_id, 1, 'giã nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-016-03', 'qa-recipe-016', v_ing_id, 3, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nghệ tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-016-04', 'qa-recipe-016', v_ing_id, 1, 'giã nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-016-05', 'qa-recipe-016', v_ing_id, 35, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-016-01', 'qa-recipe-016', 1, 'Ướp thịt vịt với riềng, sả, nghệ và nước mắm trong 20 phút.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-016-02', 'qa-recipe-016', 2, 'Xào săn thịt vịt trong nồi sâu lòng.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-016-03', 'qa-recipe-016', 3, 'Đổ nước xâm xấp mặt thịt, om lửa nhỏ 35 phút đến khi mềm rục.', 2100) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-016', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 017: Cơm chiên lạp xưởng trứng muối
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-017', v_author_id, v_cat_id, 'Cơm chiên lạp xưởng trứng muối', 'Hạt cơm tơi vàng óng bọc trứng muối béo bùi, điểm xuyết lạp xưởng ngọt thơm.', 'https://images.unsplash.com/photo-1529692236671-f1f6cf9683ba?w=800', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '448 minutes', NOW() - INTERVAL '448 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gạo tẻ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-017-01', 'qa-recipe-017', v_ing_id, 250, 'nấu thành cơm nguội') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Lạp xưởng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-017-02', 'qa-recipe-017', v_ing_id, 150, 'thái hạt lựu') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng muối' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-017-03', 'qa-recipe-017', v_ing_id, 2, 'tán nhuyễn lòng đỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-017-04', 'qa-recipe-017', v_ing_id, 20, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-017-05', 'qa-recipe-017', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-017-01', 'qa-recipe-017', 1, 'Áp chảo lạp xưởng cho chín thơm rồi vớt ra đĩa.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-017-02', 'qa-recipe-017', 2, 'Xào lòng đỏ trứng muối tán nhuyễn với chút dầu cho sủi bọt thơm.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-017-03', 'qa-recipe-017', 3, 'Cho cơm nguội và lạp xưởng vào đảo đều trên lửa lớn 6 phút, rắc hành lá.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 018: Trứng cút kho thịt ba chỉ nước dừa
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-018', v_author_id, v_cat_id, 'Trứng cút kho thịt ba chỉ nước dừa', 'Thịt ba chỉ mềm béo kết hợp trứng cút thấm vị, kho liu riu đến khi lên màu cánh gián đẹp mắt.', 'https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=800', 4, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '441 minutes', NOW() - INTERVAL '441 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt ba chỉ heo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-018-01', 'qa-recipe-018', v_ing_id, 450, 'cắt khối') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng cút' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-018-02', 'qa-recipe-018', v_ing_id, 15, 'luộc bóc vỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-018-03', 'qa-recipe-018', v_ing_id, 35, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường nâu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-018-04', 'qa-recipe-018', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-018-05', 'qa-recipe-018', v_ing_id, 2, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-018-01', 'qa-recipe-018', 1, 'Luộc trứng cút 6 phút rồi bóc vỏ sạch.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-018-02', 'qa-recipe-018', 2, 'Ướp thịt ba chỉ với hành tím, nước mắm và đường nâu 15 phút.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-018-03', 'qa-recipe-018', 3, 'Kho thịt và trứng cút với lửa nhỏ 30 phút đến khi thịt mềm và nước sánh.', 1800) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 019: Xúc xích xào ớt chuông hành tây
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-019', v_author_id, v_cat_id, 'Xúc xích xào ớt chuông hành tây', 'Món xào nhanh gọn nhiều màu sắc với xúc xích thơm béo và ớt chuông giòn ngọt.', 'https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '434 minutes', NOW() - INTERVAL '434 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Xúc xích' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-019-01', 'qa-recipe-019', v_ing_id, 200, 'thái lát xéo') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt chuông' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-019-02', 'qa-recipe-019', v_ing_id, 2, 'cắt miếng vuông') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tây' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-019-03', 'qa-recipe-019', v_ing_id, 1, 'thái múi cau') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tương cà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-019-04', 'qa-recipe-019', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-019-05', 'qa-recipe-019', v_ing_id, 2, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-019-01', 'qa-recipe-019', 1, 'Phi thơm tỏi, cho xúc xích vào đảo vàng nhẹ.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-019-02', 'qa-recipe-019', 2, 'Cho hành tây và ớt chuông vào xào lửa lớn 3 phút.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-019-03', 'qa-recipe-019', 3, 'Thêm tương cà và chút tiêu đen, đảo đều 1 phút rồi tắt bếp.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 020: Giò lụa kho tiêu đen đưa cơm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-020', v_author_id, v_cat_id, 'Giò lụa kho tiêu đen đưa cơm', 'Giò lụa cắt lát kho nhanh với nước mắm tiêu đen, thơm cay nồng nàn cực tiện cho ngày bận rộn.', 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=800', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '427 minutes', NOW() - INTERVAL '427 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Giò lụa (Chả lụa)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-020-01', 'qa-recipe-020', v_ing_id, 300, 'cắt miếng dày 1cm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tiêu đen xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-020-02', 'qa-recipe-020', v_ing_id, 6, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-020-03', 'qa-recipe-020', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường nâu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-020-04', 'qa-recipe-020', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-020-05', 'qa-recipe-020', v_ing_id, 15, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-020-01', 'qa-recipe-020', 1, 'Áp chảo sơ giò lụa cho vàng nhẹ hai mặt.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-020-02', 'qa-recipe-020', 2, 'Thêm nước mắm, đường nâu và 50ml nước lọc, rim lửa nhỏ 8 phút.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-020-03', 'qa-recipe-020', 3, 'Rắc tiêu đen và hành lá rồi dọn ăn nóng.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-020', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 021: Cá thu sốt cà chua thì là
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-021', v_author_id, v_cat_id, 'Cá thu sốt cà chua thì là', 'Khúc cá thu chiên vàng săn chắc, rim trong nước sốt cà chua chua ngọt thơm mùi thì là.', 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=800', 3, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '420 minutes', NOW() - INTERVAL '420 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá thu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-021-01', 'qa-recipe-021', v_ing_id, 400, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà chua' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-021-02', 'qa-recipe-021', v_ing_id, 3, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thì là' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-021-03', 'qa-recipe-021', v_ing_id, 20, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-021-04', 'qa-recipe-021', v_ing_id, 2, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-021-05', 'qa-recipe-021', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-021-01', 'qa-recipe-021', 1, 'Chiên vàng đều hai mặt cá thu rồi vớt ra đĩa.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-021-02', 'qa-recipe-021', 2, 'Phi thơm hành tím, xào nhuyễn cà chua với nước mắm tạo sốt sánh.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-021-03', 'qa-recipe-021', 3, 'Cho cá thu vào rim 10 phút, thêm thì là rồi tắt bếp.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-021', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-021', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 022: Cá nục kho dứa (thơm) mềm xương
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-022', v_author_id, v_cat_id, 'Cá nục kho dứa (thơm) mềm xương', 'Cá nục thấm đẫm vị chua ngọt thanh của dứa, thịt chắc thơm đậm đà đúng vị miền Trung.', 'https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?w=800', 3, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '413 minutes', NOW() - INTERVAL '413 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá nục' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-022-01', 'qa-recipe-022', v_ing_id, 500, 'làm sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dứa (Thơm)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-022-02', 'qa-recipe-022', v_ing_id, 1, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-022-03', 'qa-recipe-022', v_ing_id, 3, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-022-04', 'qa-recipe-022', v_ing_id, 35, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-022-05', 'qa-recipe-022', v_ing_id, 2, 'đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-022-01', 'qa-recipe-022', 1, 'Chiên sơ cá nục cho săn thịt để kho không bị nát.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-022-02', 'qa-recipe-022', 2, 'Xếp dứa xuống đáy nồi, đặt cá lên trên cùng hành tím, ớt và nước mắm.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-022-03', 'qa-recipe-022', 3, 'Đổ nước ngập xăm xắp, kho lửa nhỏ 35 phút cho thấm đều.', 2100) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-022', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 023: Cá basa phi lê áp chảo sốt bơ chanh
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-023', v_author_id, v_cat_id, 'Cá basa phi lê áp chảo sốt bơ chanh', 'Phi lê cá basa béo mềm không xương, quyện sốt bơ chanh tỏi thơm ngậy thanh mát.', 'https://images.unsplash.com/photo-1565680018434-b513d5e5fd47?w=800', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '406 minutes', NOW() - INTERVAL '406 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá basa phi lê' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-023-01', 'qa-recipe-023', v_ing_id, 350, 'thấm khô') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-023-02', 'qa-recipe-023', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chanh tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-023-03', 'qa-recipe-023', v_ing_id, 1, 'vắt lấy nước') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-023-04', 'qa-recipe-023', v_ing_id, 3, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-023-05', 'qa-recipe-023', v_ing_id, 4, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-023-01', 'qa-recipe-023', 1, 'Ướp cá basa với muối và tiêu đen trong 10 phút.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-023-02', 'qa-recipe-023', 2, 'Áp chảo cá với bơ lạt mỗi mặt 3 phút cho vàng đều.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-023-03', 'qa-recipe-023', 3, 'Thêm tỏi băm và nước cốt chanh vào chảo bơ rưới đều lên cá.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-023', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-023', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-023', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 024: Cá lóc kho tộ tiêu xanh
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-024', v_author_id, v_cat_id, 'Cá lóc kho tộ tiêu xanh', 'Cá lóc kho tộ thịt trắng chắc, sốt màu cánh gián kẹo sánh, cay thơm vị tiêu và hành lá.', 'https://images.unsplash.com/photo-1559737558-2f5a35f4523b?w=800', 3, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '399 minutes', NOW() - INTERVAL '399 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá lóc (Cá quả)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-024-01', 'qa-recipe-024', v_ing_id, 500, 'cắt khoanh') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-024-02', 'qa-recipe-024', v_ing_id, 35, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường nâu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-024-03', 'qa-recipe-024', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-024-04', 'qa-recipe-024', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tiêu đen xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-024-05', 'qa-recipe-024', v_ing_id, 6, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-024-01', 'qa-recipe-024', 1, 'Ướp cá lóc với nước mắm, đường nâu và hành tím băm 15 phút.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-024-02', 'qa-recipe-024', 2, 'Đun sôi cá trên lửa lớn 3 phút rồi hạ nhỏ lửa kho liu riu 20 phút.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-024-03', 'qa-recipe-024', 3, 'Rắc tiêu và hành lá lên trên trước khi nhắc xuống.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-024', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 025: Cá rô phi chiên giòn chấm mắm tỏi ớt
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-025', v_author_id, v_cat_id, 'Cá rô phi chiên giòn chấm mắm tỏi ớt', 'Cá rô phi chiên vàng giòn rụm bên ngoài, thịt bên trong ngọt mềm, chấm nước mắm chua ngọt.', 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '392 minutes', NOW() - INTERVAL '392 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá rô phi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-025-01', 'qa-recipe-025', v_ing_id, 600, 'khía thân') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-025-02', 'qa-recipe-025', v_ing_id, 150, 'để chiên') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-025-03', 'qa-recipe-025', v_ing_id, 3, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-025-04', 'qa-recipe-025', v_ing_id, 2, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chanh tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-025-05', 'qa-recipe-025', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-025-01', 'qa-recipe-025', 1, 'Thấm thật khô cá rô phi, xát nhẹ chút muối tinh bên ngoài.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-025-02', 'qa-recipe-025', 2, 'Chiên ngập dầu lửa vừa 15 phút cho đến khi vàng giòn hai mặt.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-025-03', 'qa-recipe-025', 3, 'Pha nước mắm chanh tỏi ớt ăn kèm rau sống.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-025', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-025', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 026: Cá chép om dưa chua thì là
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-026', v_author_id, v_cat_id, 'Cá chép om dưa chua thì là', 'Cá chép béo ngọt om cùng cà chua và thì là, nước canh chua dịu cực kỳ hao cơm.', 'https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?w=800', 4, 40, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '385 minutes', NOW() - INTERVAL '385 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá chép' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-026-01', 'qa-recipe-026', v_ing_id, 700, 'làm sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà chua' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-026-02', 'qa-recipe-026', v_ing_id, 3, 'bổ múi cau') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thì là' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-026-03', 'qa-recipe-026', v_ing_id, 25, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-026-04', 'qa-recipe-026', v_ing_id, 25, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-026-05', 'qa-recipe-026', v_ing_id, 1, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-026-01', 'qa-recipe-026', 1, 'Chiên sơ cá chép cho vàng nhẹ hai mặt.', 420) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-026-02', 'qa-recipe-026', 2, 'Xào cà chua với gừng, thêm 1 lít nước đun sôi.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-026-03', 'qa-recipe-026', 3, 'Cho cá chép vào om 20 phút, nêm gia vị rồi thêm hành lá và thì là.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-026', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 027: Salad cá ngừ bơ sáp dầu ô liu
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-027', v_author_id, v_cat_id, 'Salad cá ngừ bơ sáp dầu ô liu', 'Món salad mát lành giàu omega-3 với cá ngừ, bơ sáp béo ngậy, xà lách giòn và dầu ô liu.', 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '378 minutes', NOW() - INTERVAL '378 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá ngừ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-027-01', 'qa-recipe-027', v_ing_id, 200, 'áp chảo chín tới') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ sáp' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-027-02', 'qa-recipe-027', v_ing_id, 1, 'cắt khối vuông') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Xà lách' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-027-03', 'qa-recipe-027', v_ing_id, 150, 'rửa sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà chua' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-027-04', 'qa-recipe-027', v_ing_id, 2, 'bổ múi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ô liu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-027-05', 'qa-recipe-027', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-027-01', 'qa-recipe-027', 1, 'Áp chảo cá ngừ với chút muối tiêu mỗi mặt 2 phút rồi cắt miếng vừa ăn.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-027-02', 'qa-recipe-027', 2, 'Trộn xà lách, cà chua, bơ sáp với dầu ô liu và nước cốt chanh.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-027-03', 'qa-recipe-027', 3, 'Xếp cá ngừ lên trên và thưởng thức ngay.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-027', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-027', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-027', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 028: Cá cơm khô rang tỏi ớt giòn rụm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-028', v_author_id, v_cat_id, 'Cá cơm khô rang tỏi ớt giòn rụm', 'Cá cơm khô rang giòn tan, áo lớp mắm đường tỏi ớt mặn ngọt cay nhẹ, để ăn dần rất tiện.', 'https://images.unsplash.com/photo-1559737558-2f5a35f4523b?w=800', 3, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '371 minutes', NOW() - INTERVAL '371 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cá cơm khô' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-028-01', 'qa-recipe-028', v_ing_id, 200, 'rửa sạch để ráo') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-028-02', 'qa-recipe-028', v_ing_id, 4, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-028-03', 'qa-recipe-028', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-028-04', 'qa-recipe-028', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-028-05', 'qa-recipe-028', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-028-01', 'qa-recipe-028', 1, 'Chiên hoặc rang cá cơm khô với chút dầu ăn đến khi vàng giòn.', 420) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-028-02', 'qa-recipe-028', 2, 'Phi thơm tỏi ớt, thêm nước mắm và đường đun sệt.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-028-03', 'qa-recipe-028', 3, 'Trút cá cơm vào đảo đều lửa nhỏ 2 phút cho thấm giòn rồi tắt bếp.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-028', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 029: Tôm thẻ rim bơ tỏi thơm béo
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-029', v_author_id, v_cat_id, 'Tôm thẻ rim bơ tỏi thơm béo', 'Tôm thẻ ngọt thịt rim cùng bơ lạt và tỏi phi vàng, hương thơm lan tỏa khắp gian bếp.', 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=800', 3, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '364 minutes', NOW() - INTERVAL '364 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tôm thẻ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-029-01', 'qa-recipe-029', v_ing_id, 350, 'cắt râu rút chỉ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-029-02', 'qa-recipe-029', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-029-03', 'qa-recipe-029', v_ing_id, 5, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-029-04', 'qa-recipe-029', v_ing_id, 15, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-029-05', 'qa-recipe-029', v_ing_id, 4, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-029-01', 'qa-recipe-029', 1, 'Đun chảy bơ lạt, phi thơm tỏi băm trên lửa vừa.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-029-02', 'qa-recipe-029', 2, 'Cho tôm thẻ vào đảo nhanh tay đến khi tôm chuyển đỏ cam.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-029-03', 'qa-recipe-029', 3, 'Nêm chút muối tiêu, rắc hành lá đảo đều rồi bày ra đĩa.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-029', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-029', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 030: Bạch tuộc nướng sa tế cay nồng
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-030', v_author_id, v_cat_id, 'Bạch tuộc nướng sa tế cay nồng', 'Bạch tuộc giòn sần sật thấm vị sa tế cay thơm, cực hợp cho những buổi tụ họp cuối tuần.', 'https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '357 minutes', NOW() - INTERVAL '357 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bạch tuộc' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-030-01', 'qa-recipe-030', v_ing_id, 450, 'làm sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sa tế' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-030-02', 'qa-recipe-030', v_ing_id, 35, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-030-03', 'qa-recipe-030', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-030-04', 'qa-recipe-030', v_ing_id, 3, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu hào' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-030-05', 'qa-recipe-030', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-030-01', 'qa-recipe-030', 1, 'Chần sơ bạch tuộc nước gừng 1 phút rồi để ráo.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-030-02', 'qa-recipe-030', 2, 'Ướp bạch tuộc với sa tế, sả, tỏi và dầu hào 15 phút.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-030-03', 'qa-recipe-030', 3, 'Nướng 190°C trong 12 phút đến khi chín giòn thơm phức.', 720) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-030', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-030', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-030', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 031: Sò điệp áp chảo bơ tỏi hành lá
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-031', v_author_id, v_cat_id, 'Sò điệp áp chảo bơ tỏi hành lá', 'Cồi sò điệp ngọt thanh áp chảo xém vàng cùng bơ tỏi, mềm mọng chuẩn vị nhà hàng.', 'https://images.unsplash.com/photo-1565680018434-b513d5e5fd47?w=800', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '350 minutes', NOW() - INTERVAL '350 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sò điệp' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-031-01', 'qa-recipe-031', v_ing_id, 300, 'thấm thật khô') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-031-02', 'qa-recipe-031', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-031-03', 'qa-recipe-031', v_ing_id, 3, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-031-04', 'qa-recipe-031', v_ing_id, 15, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tiêu đen xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-031-05', 'qa-recipe-031', v_ing_id, 4, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-031-01', 'qa-recipe-031', 1, 'Rắc nhẹ muối và tiêu đen lên hai mặt sò điệp.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-031-02', 'qa-recipe-031', 2, 'Áp chảo lửa lớn với bơ lạt mỗi mặt 90 giây cho xém vàng.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-031-03', 'qa-recipe-031', 3, 'Thêm tỏi và hành lá đảo nhanh 30 giây rồi múc ra đĩa nóng.', 30) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-031', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-031', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-031', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 032: Hàu tươi nướng mỡ hành đậu phộng
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-032', v_author_id, v_cat_id, 'Hàu tươi nướng mỡ hành đậu phộng', 'Hàu sữa béo ngậy nướng cùng mỡ hành thơm lừng và đậu phộng rang giòn bùi.', 'https://images.unsplash.com/photo-1559737558-2f5a35f4523b?w=800', 3, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '343 minutes', NOW() - INTERVAL '343 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hàu tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-032-01', 'qa-recipe-032', v_ing_id, 10, 'tách vỏ làm sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-032-02', 'qa-recipe-032', v_ing_id, 40, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-032-03', 'qa-recipe-032', v_ing_id, 40, 'rang giã dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-032-04', 'qa-recipe-032', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-032-05', 'qa-recipe-032', v_ing_id, 2, 'phi vàng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-032-01', 'qa-recipe-032', 1, 'Đun nóng dầu ăn rồi đổ vào chén hành lá làm mỡ hành.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-032-02', 'qa-recipe-032', 2, 'Rưới mỡ hành lên từng con hàu, nướng 190°C trong 8 phút.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-032-03', 'qa-recipe-032', 3, 'Rắc đậu phộng rang và hành phi lên trên, dùng nóng ngay.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-032', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-032', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 033: Ốc hương xào bơ tỏi chấm bánh mì
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-033', v_author_id, v_cat_id, 'Ốc hương xào bơ tỏi chấm bánh mì', 'Ốc hương giòn ngọt ngập trong sốt bơ tỏi sánh béo, thơm nức mũi.', 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=800', 3, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '336 minutes', NOW() - INTERVAL '336 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ốc hương' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-033-01', 'qa-recipe-033', v_ing_id, 400, 'ngâm rửa sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-033-02', 'qa-recipe-033', v_ing_id, 40, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-033-03', 'qa-recipe-033', v_ing_id, 5, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-033-04', 'qa-recipe-033', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-033-05', 'qa-recipe-033', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-033-01', 'qa-recipe-033', 1, 'Luộc sơ ốc hương với sả 3 phút rồi vớt ra để ráo.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-033-02', 'qa-recipe-033', 2, 'Đun chảy bơ lạt, phi vàng tỏi băm và ớt hiểm.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-033-03', 'qa-recipe-033', 3, 'Cho ốc hương vào đảo đều 5 phút với chút muối đường cho thấm sốt.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-033', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 034: Ghẹ biển hấp sả gừng chấm muối tiêu chanh
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-034', v_author_id, v_cat_id, 'Ghẹ biển hấp sả gừng chấm muối tiêu chanh', 'Ghẹ biển tươi sống hấp sả gừng giữ trọn vị ngọt tự nhiên, thịt chắc thơm.', 'https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '329 minutes', NOW() - INTERVAL '329 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ghẹ biển' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-034-01', 'qa-recipe-034', v_ing_id, 3, 'rửa sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-034-02', 'qa-recipe-034', v_ing_id, 4, 'đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-034-03', 'qa-recipe-034', v_ing_id, 1, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chanh tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-034-04', 'qa-recipe-034', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-034-05', 'qa-recipe-034', v_ing_id, 8, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-034-01', 'qa-recipe-034', 1, 'Xếp sả đập dập và gừng lát xuống đáy xửng hấp.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-034-02', 'qa-recipe-034', 2, 'Đặt ghẹ lên trên, hấp lửa lớn 15 phút đến khi vỏ đỏ au.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-034-03', 'qa-recipe-034', 3, 'Pha muối tiêu chanh ớt chấm kèm.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-034', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-034', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-034', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 035: Bún chả cá thì là cà chua
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-035', v_author_id, v_cat_id, 'Bún chả cá thì là cà chua', 'Tô bún chả cá nóng hổi với nước dùng chua thanh cà chua, chả cá dai giòn thơm mùi thì là.', 'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=800', 3, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '322 minutes', NOW() - INTERVAL '322 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chả cá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-035-01', 'qa-recipe-035', v_ing_id, 300, 'thái miếng vừa') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bún tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-035-02', 'qa-recipe-035', v_ing_id, 400, 'trụng nước sôi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà chua' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-035-03', 'qa-recipe-035', v_ing_id, 3, 'bổ múi cau') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thì là' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-035-04', 'qa-recipe-035', v_ing_id, 25, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-035-05', 'qa-recipe-035', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-035-01', 'qa-recipe-035', 1, 'Xào cà chua với hành tím băm rồi đổ 1.2 lít nước đun sôi.', 420) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-035-02', 'qa-recipe-035', 2, 'Thả chả cá vào nấu thêm 8 phút, nêm nước mắm và hạt nêm vừa ăn.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-035-03', 'qa-recipe-035', 3, 'Cho bún ra tô, chan nước dùng nóng và rắc thì là, hành lá.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 036: Canh rau mồng tơi nấu tôm thẻ
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-036', v_author_id, v_cat_id, 'Canh rau mồng tơi nấu tôm thẻ', 'Bát canh rau mồng tơi xanh mướt, ngọt thanh từ tôm thẻ tươi, giải nhiệt ngày hè.', 'https://images.unsplash.com/photo-1617093727343-374698b1b08d?w=800', 3, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '315 minutes', NOW() - INTERVAL '315 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Rau mồng tơi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-036-01', 'qa-recipe-036', v_ing_id, 250, 'nhặt rửa sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tôm thẻ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-036-02', 'qa-recipe-036', v_ing_id, 150, 'bóc vỏ băm sơ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-036-03', 'qa-recipe-036', v_ing_id, 1, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-036-04', 'qa-recipe-036', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hạt nêm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-036-05', 'qa-recipe-036', v_ing_id, 6, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-036-01', 'qa-recipe-036', 1, 'Phi thơm hành tím, xào sơ tôm với chút nước mắm rồi đổ 800ml nước đun sôi.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-036-02', 'qa-recipe-036', 2, 'Cho rau mồng tơi vào nấu sôi lại 2 phút.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-036-03', 'qa-recipe-036', 3, 'Nêm nếm vừa miệng rồi múc ra tô dùng nóng.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-036', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-036', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 037: Canh rau ngót nấu thịt heo xay
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-037', v_author_id, v_cat_id, 'Canh rau ngót nấu thịt heo xay', 'Món canh gia đình kinh điển với rau ngót mềm ngọt và thịt heo xay thơm bùi.', 'https://images.unsplash.com/photo-1547592166-23ac45744acd?w=800', 3, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '308 minutes', NOW() - INTERVAL '308 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Rau ngót' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-037-01', 'qa-recipe-037', v_ing_id, 250, 'tuốt lá vò nhẹ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt heo xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-037-02', 'qa-recipe-037', v_ing_id, 150, 'ướp chút tiêu') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-037-03', 'qa-recipe-037', v_ing_id, 1, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hạt nêm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-037-04', 'qa-recipe-037', v_ing_id, 6, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-037-05', 'qa-recipe-037', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-037-01', 'qa-recipe-037', 1, 'Xào săn thịt heo xay với hành tím rồi đổ 900ml nước đun sôi, hớt bọt.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-037-02', 'qa-recipe-037', 2, 'Cho rau ngót vào nấu lửa vừa 4 phút cho mềm.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-037-03', 'qa-recipe-037', 3, 'Nêm nước mắm và hạt nêm vừa ăn rồi tắt bếp.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-037', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-037', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 038: Canh bí đỏ nấu đậu phộng chay
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-038', v_author_id, v_cat_id, 'Canh bí đỏ nấu đậu phộng chay', 'Canh bí đỏ béo bùi kết hợp đậu phộng ninh mềm, ngọt tự nhiên thanh đạm hoàn toàn thuần chay.', 'https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?w=800', 3, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '301 minutes', NOW() - INTERVAL '301 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bí đỏ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-038-01', 'qa-recipe-038', v_ing_id, 350, 'cắt khối') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-038-02', 'qa-recipe-038', v_ing_id, 80, 'ngâm mềm giã sơ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ngò gai (Mùi tàu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-038-03', 'qa-recipe-038', v_ing_id, 15, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-038-04', 'qa-recipe-038', v_ing_id, 5, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-038-05', 'qa-recipe-038', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-038-01', 'qa-recipe-038', 1, 'Ninh đậu phộng trong 900ml nước khoảng 15 phút cho mềm.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-038-02', 'qa-recipe-038', 2, 'Cho bí đỏ vào nấu thêm 12 phút đến khi chín mềm.', 720) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-038-03', 'qa-recipe-038', 3, 'Nêm muối vừa ăn, rắc ngò gai cắt nhỏ lên trên.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-038', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-038', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-038', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 039: Canh bí đao nấu tôm khô thanh mát
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-039', v_author_id, v_cat_id, 'Canh bí đao nấu tôm khô thanh mát', 'Bí đao trong mềm, nước canh ngọt dịu từ tôm khô và thơm nhẹ mùi hành ngò.', 'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=800', 3, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '294 minutes', NOW() - INTERVAL '294 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bí đao' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-039-01', 'qa-recipe-039', v_ing_id, 400, 'gọt vỏ cắt miếng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tôm khô' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-039-02', 'qa-recipe-039', v_ing_id, 30, 'ngâm nở') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-039-03', 'qa-recipe-039', v_ing_id, 15, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ngò rí (Rau mùi)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-039-04', 'qa-recipe-039', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hạt nêm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-039-05', 'qa-recipe-039', v_ing_id, 6, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-039-01', 'qa-recipe-039', 1, 'Đun sôi 900ml nước với tôm khô ngâm nở trong 8 phút để lấy nước ngọt.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-039-02', 'qa-recipe-039', 2, 'Cho bí đao vào nấu thêm 7 phút đến khi bí trong mềm.', 420) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-039-03', 'qa-recipe-039', 3, 'Nêm gia vị vừa ăn, rắc hành ngò và tiêu đen.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-039', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-039', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 040: Canh mướp hương nấu nấm rơm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-040', v_author_id, v_cat_id, 'Canh mướp hương nấu nấm rơm', 'Mướp hương thơm dịu nấu cùng nấm rơm giòn ngọt, thanh nhẹ dễ tiêu hóa.', 'https://images.unsplash.com/photo-1617093727343-374698b1b08d?w=800', 3, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '287 minutes', NOW() - INTERVAL '287 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mướp hương' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-040-01', 'qa-recipe-040', v_ing_id, 2, 'gọt vỏ cắt vát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm rơm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-040-02', 'qa-recipe-040', v_ing_id, 150, 'cắt đôi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-040-03', 'qa-recipe-040', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hạt nêm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-040-04', 'qa-recipe-040', v_ing_id, 6, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-040-05', 'qa-recipe-040', v_ing_id, 10, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-040-01', 'qa-recipe-040', 1, 'Xào sơ nấm rơm với chút dầu ăn rồi thêm 800ml nước đun sôi.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-040-02', 'qa-recipe-040', 2, 'Cho mướp hương vào nấu sôi lại 3 phút.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-040-03', 'qa-recipe-040', 3, 'Nêm gia vị, thêm hành lá và tắt bếp.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-040', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-040', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-040', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 041: Cải thìa xào nấm đông cô dầu hào
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-041', v_author_id, v_cat_id, 'Cải thìa xào nấm đông cô dầu hào', 'Cải thìa xanh mướt giòn ngọt xào cùng nấm hương tươi thấm sốt dầu hào óng đẹp.', 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=800', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '280 minutes', NOW() - INTERVAL '280 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cải thìa (Cải chíp)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-041-01', 'qa-recipe-041', v_ing_id, 300, 'tách bẹ rửa sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm hương tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-041-02', 'qa-recipe-041', v_ing_id, 150, 'khía chữ thập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-041-03', 'qa-recipe-041', v_ing_id, 3, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu hào' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-041-04', 'qa-recipe-041', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu mè' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-041-05', 'qa-recipe-041', v_ing_id, 5, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-041-01', 'qa-recipe-041', 1, 'Chần sơ cải thìa trong nước sôi 1 phút rồi vớt ra đĩa.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-041-02', 'qa-recipe-041', 2, 'Phi thơm tỏi, xào nấm hương với dầu hào và chút nước 4 phút.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-041-03', 'qa-recipe-041', 3, 'Rưới dầu mè, xếp nấm và sốt lên trên cải thìa rồi thưởng thức.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-041', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-041', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 042: Cải bó xôi xào tỏi dầu ô liu
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-042', v_author_id, v_cat_id, 'Cải bó xôi xào tỏi dầu ô liu', 'Món rau giàu sắt và vitamin, chế biến nhanh gọn trong 10 phút giữ nguyên vị ngọt tự nhiên.', 'https://images.unsplash.com/photo-1540420773420-3366772f4999?w=800', 2, 10, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '273 minutes', NOW() - INTERVAL '273 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cải bó xôi (Rau chân vịt)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-042-01', 'qa-recipe-042', v_ing_id, 300, 'rửa sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-042-02', 'qa-recipe-042', v_ing_id, 4, 'đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ô liu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-042-03', 'qa-recipe-042', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-042-04', 'qa-recipe-042', v_ing_id, 3, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tiêu đen xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-042-05', 'qa-recipe-042', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-042-01', 'qa-recipe-042', 1, 'Đun nóng dầu ô liu, phi thơm tỏi đập dập.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-042-02', 'qa-recipe-042', 2, 'Cho cải bó xôi vào đảo nhanh lửa lớn 2 phút cho vừa chín tới.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-042-03', 'qa-recipe-042', 3, 'Nêm chút muối tiêu, trút ra đĩa dùng ngay.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-042', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-042', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-042', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-042', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-042', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 043: Đậu que xào thịt bò tỏi thơm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-043', v_author_id, v_cat_id, 'Đậu que xào thịt bò tỏi thơm', 'Đậu que giòn sần sật xào cùng thịt bò thăn mềm ngọt, đầy đủ dinh dưỡng.', 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800', 3, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '266 minutes', NOW() - INTERVAL '266 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu que (Đậu cô ve)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-043-01', 'qa-recipe-043', v_ing_id, 250, 'tước xơ cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt bò thăn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-043-02', 'qa-recipe-043', v_ing_id, 200, 'thái mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-043-03', 'qa-recipe-043', v_ing_id, 3, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu hào' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-043-04', 'qa-recipe-043', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-043-05', 'qa-recipe-043', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-043-01', 'qa-recipe-043', 1, 'Chần sơ đậu que 2 phút cho xanh giòn.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-043-02', 'qa-recipe-043', 2, 'Xào nhanh thịt bò chín tái với tỏi băm.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-043-03', 'qa-recipe-043', 3, 'Cho đậu que và dầu hào vào đảo đều 3 phút rồi tắt bếp.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-043', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-043', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 044: Cà tím nướng mỡ hành sốt tương tỏi
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-044', v_author_id, v_cat_id, 'Cà tím nướng mỡ hành sốt tương tỏi', 'Cà tím nướng mềm tan ngọt thịt, phủ mỡ hành và nước tương tỏi ớt thơm lừng.', 'https://images.unsplash.com/photo-1607532941433-304659e8198a?w=800', 2, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '259 minutes', NOW() - INTERVAL '259 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà tím' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-044-01', 'qa-recipe-044', v_ing_id, 2, 'để nguyên trái') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-044-02', 'qa-recipe-044', v_ing_id, 30, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước tương (Xì dầu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-044-03', 'qa-recipe-044', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-044-04', 'qa-recipe-044', v_ing_id, 3, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-044-05', 'qa-recipe-044', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-044-01', 'qa-recipe-044', 1, 'Nướng nguyên trái cà tím ở 200°C trong 18 phút đến khi mềm.', 1080) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-044-02', 'qa-recipe-044', 2, 'Xẻ dọc thân cà tím, phết mỡ hành lên mặt.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-044-03', 'qa-recipe-044', 3, 'Rưới nước tương pha tỏi ớt và thưởng thức nóng.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-044', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-044', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-044', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 045: Đậu hũ chiên sả ớt giòn rụm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-045', v_author_id, v_cat_id, 'Đậu hũ chiên sả ớt giòn rụm', 'Đậu hũ vàng giòn bên ngoài, mềm béo bên trong, phủ lớp sả ớt phi thơm cay.', 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=800', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '252 minutes', NOW() - INTERVAL '252 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu hũ trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-045-01', 'qa-recipe-045', v_ing_id, 3, 'cắt miếng vuông') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-045-02', 'qa-recipe-045', v_ing_id, 3, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-045-03', 'qa-recipe-045', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước tương (Xì dầu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-045-04', 'qa-recipe-045', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-045-05', 'qa-recipe-045', v_ing_id, 80, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-045-01', 'qa-recipe-045', 1, 'Chiên đậu hũ vàng giòn các mặt rồi vớt ra để ráo dầu.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-045-02', 'qa-recipe-045', 2, 'Phi vàng sả ớt băm với chút dầu, nêm nước tương và chút đường.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-045-03', 'qa-recipe-045', 3, 'Cho đậu hũ vào xóc đều với sả ớt rồi bày ra đĩa.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-045', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-045', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-045', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-045', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 046: Đậu hũ chiên nhồi thịt sốt cà chua
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-046', v_author_id, v_cat_id, 'Đậu hũ chiên nhồi thịt sốt cà chua', 'Miếng đậu hũ chiên nhồi nhân thịt heo xay mộc nhĩ, rim sốt cà chua đậm đà mềm ngon.', 'https://images.unsplash.com/photo-1544025162-d76694265947?w=800', 3, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '245 minutes', NOW() - INTERVAL '245 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu hũ chiên' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-046-01', 'qa-recipe-046', v_ing_id, 6, 'rạch giữa') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt heo xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-046-02', 'qa-recipe-046', v_ing_id, 200, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm mèo (Mộc nhĩ)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-046-03', 'qa-recipe-046', v_ing_id, 20, 'ngâm nở băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà chua' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-046-04', 'qa-recipe-046', v_ing_id, 3, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-046-05', 'qa-recipe-046', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-046-01', 'qa-recipe-046', 1, 'Trộn thịt heo xay với nấm mèo băm, hành tím và tiêu rồi nhồi vào đậu hũ.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-046-02', 'qa-recipe-046', 2, 'Áp chảo mặt nhân thịt cho chín săn.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-046-03', 'qa-recipe-046', 3, 'Xào sốt cà chua, cho đậu hũ vào rim 12 phút rồi rắc hành lá.', 720) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-046', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 047: Nấm bào ngư xào sả ớt chay
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-047', v_author_id, v_cat_id, 'Nấm bào ngư xào sả ớt chay', 'Nấm bào ngư dai ngọt tự nhiên, xào lửa lớn với sả ớt thơm cay cực kỳ đưa cơm.', 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '238 minutes', NOW() - INTERVAL '238 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm bào ngư' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-047-01', 'qa-recipe-047', v_ing_id, 300, 'xé miếng vừa') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sả tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-047-02', 'qa-recipe-047', v_ing_id, 2, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Ớt hiểm' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-047-03', 'qa-recipe-047', v_ing_id, 1, 'băm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước tương (Xì dầu)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-047-04', 'qa-recipe-047', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-047-05', 'qa-recipe-047', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-047-01', 'qa-recipe-047', 1, 'Rửa sạch nấm bào ngư, vắt nhẹ cho ráo nước.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-047-02', 'qa-recipe-047', 2, 'Phi thơm sả ớt với dầu ăn trên lửa vừa.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-047-03', 'qa-recipe-047', 3, 'Cho nấm vào xào lửa lớn 5 phút, nêm nước tương rồi tắt bếp.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-047', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-047', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-047', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-047', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 048: Phở bò nạm gừng nướng chuẩn vị
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-048', v_author_id, v_cat_id, 'Phở bò nạm gừng nướng chuẩn vị', 'Tô phở nóng hổi thơm lừng mùi gừng nướng và hành tây, thịt nạm bò mềm ngọt.', 'https://images.unsplash.com/photo-1617093727343-374698b1b08d?w=800', 4, 60, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '231 minutes', NOW() - INTERVAL '231 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bánh phở tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-048-01', 'qa-recipe-048', v_ing_id, 500, 'trụng nóng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt nạm bò' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-048-02', 'qa-recipe-048', v_ing_id, 450, 'thái lát mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành tây' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-048-03', 'qa-recipe-048', v_ing_id, 1, 'nướng thơm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-048-04', 'qa-recipe-048', v_ing_id, 1, 'nướng đập dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-048-05', 'qa-recipe-048', v_ing_id, 30, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-048-01', 'qa-recipe-048', 1, 'Nướng hành tây và gừng cho thơm rồi cho vào nồi ninh cùng nạm bò 45 phút.', 2700) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-048-02', 'qa-recipe-048', 2, 'Vớt nạm bò thái lát mỏng, nêm nước dùng với muối, nước mắm và đường phèn.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-048-03', 'qa-recipe-048', 3, 'Xếp bánh phở, thịt nạm, hành lá vào tô và chan nước dùng sôi.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 049: Miến xào cua biển nấm mèo
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-049', v_author_id, v_cat_id, 'Miến xào cua biển nấm mèo', 'Sợi miến dong dai tơi không dính, xào cùng thịt cua biển ngọt thơm và nấm mèo giòn.', 'https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '224 minutes', NOW() - INTERVAL '224 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Miến dong' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-049-01', 'qa-recipe-049', v_ing_id, 200, 'ngâm mềm cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cua biển' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-049-02', 'qa-recipe-049', v_ing_id, 1, 'luộc gỡ lấy thịt') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm mèo (Mộc nhĩ)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-049-03', 'qa-recipe-049', v_ing_id, 25, 'thái sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà rốt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-049-04', 'qa-recipe-049', v_ing_id, 1, 'thái sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-049-05', 'qa-recipe-049', v_ing_id, 20, 'cắt khúc') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-049-01', 'qa-recipe-049', 1, 'Ngâm miến dong nước ấm 10 phút rồi để ráo, trộn chút dầu ăn cho tơi.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-049-02', 'qa-recipe-049', 2, 'Xào thơm thịt cua, cà rốt và nấm mèo với chút nước mắm.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-049-03', 'qa-recipe-049', 3, 'Cho miến vào đảo đều lửa vừa 5 phút đến khi sợi miến trong săn, thêm hành lá.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 050: Mì Ý sốt bò bằm cà chua phô mai
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'bua-chinh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-050', v_author_id, v_cat_id, 'Mì Ý sốt bò bằm cà chua phô mai', 'Sợi mì Spaghetti dai ngon quyện sốt thịt bò bằm cà chua đậm đà và phô mai Parmesan béo thơm.', 'https://images.unsplash.com/photo-1588168333986-5078d3ae3976?w=800', 2, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '217 minutes', NOW() - INTERVAL '217 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mì Ý (Spaghetti)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-050-01', 'qa-recipe-050', v_ing_id, 200, 'luộc chín tới') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt bò xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-050-02', 'qa-recipe-050', v_ing_id, 250, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Cà chua' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-050-03', 'qa-recipe-050', v_ing_id, 3, 'băm nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tương cà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-050-04', 'qa-recipe-050', v_ing_id, 40, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Phô mai Parmesan' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-050-05', 'qa-recipe-050', v_ing_id, 25, 'bào sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-050-01', 'qa-recipe-050', 1, 'Luộc mì Ý trong nước sôi có muối khoảng 9 phút rồi vớt ra để ráo.', 540) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-050-02', 'qa-recipe-050', 2, 'Phi thơm tỏi, xào thịt bò xay với cà chua và tương cà 12 phút tạo sốt sánh.', 720) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-050-03', 'qa-recipe-050', 3, 'Trộn mì với sốt bò bằm, rắc phô mai Parmesan lên trên và dùng nóng.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 051: Chè đậu xanh nước cốt dừa
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-051', v_author_id, v_cat_id, 'Chè đậu xanh nước cốt dừa', 'Chè đậu xanh nấu mềm bùi không nát, chan nước cốt dừa béo thơm mát lạnh.', 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=800', 4, 40, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '210 minutes', NOW() - INTERVAL '210 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu xanh không vỏ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-051-01', 'qa-recipe-051', v_ing_id, 200, 'ngâm 2 giờ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-051-02', 'qa-recipe-051', v_ing_id, 200, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-051-03', 'qa-recipe-051', v_ing_id, 100, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột năng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-051-04', 'qa-recipe-051', v_ing_id, 20, 'hòa tan') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-051-05', 'qa-recipe-051', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-051-01', 'qa-recipe-051', 1, 'Nấu đậu xanh với 1 lít nước khoảng 25 phút đến khi mềm bùi.', 1500) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-051-02', 'qa-recipe-051', 2, 'Thêm đường và bột năng hòa tan khuấy đều cho chè sánh nhẹ.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-051-03', 'qa-recipe-051', 3, 'Nấu nước cốt dừa với chút muối và đường, chan lên chè khi ăn.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-051', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-051', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 052: Chè đậu đỏ cốt dừa béo ngậy
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-052', v_author_id, v_cat_id, 'Chè đậu đỏ cốt dừa béo ngậy', 'Hạt đậu đỏ bùi mềm thơm ngọt, hòa quyện nước cốt dừa sánh mịn giải nhiệt cực đã.', 'https://images.unsplash.com/photo-1551024506-0bccd828d307?w=800', 4, 50, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '203 minutes', NOW() - INTERVAL '203 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu đỏ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-052-01', 'qa-recipe-052', v_ing_id, 250, 'ngâm qua đêm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-052-02', 'qa-recipe-052', v_ing_id, 200, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường nâu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-052-03', 'qa-recipe-052', v_ing_id, 110, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột năng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-052-04', 'qa-recipe-052', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-052-05', 'qa-recipe-052', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-052-01', 'qa-recipe-052', 1, 'Ninh đậu đỏ với 1.2 lít nước khoảng 40 phút cho hạt chín mềm.', 2400) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-052-02', 'qa-recipe-052', 2, 'Cho đường nâu vào đun nhỏ lửa thêm 10 phút cho thấm ngọt.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-052-03', 'qa-recipe-052', 3, 'Chan nước cốt dừa nấu sánh lên trên, ăn nóng hoặc thêm đá lạnh.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-052', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-052', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 053: Chè đậu đen nước cốt dừa
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-053', v_author_id, v_cat_id, 'Chè đậu đen nước cốt dừa', 'Món chè truyền thống giải nhiệt mùa hè, đậu đen mềm tơi thơm ngọt.', 'https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=800', 4, 50, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '196 minutes', NOW() - INTERVAL '196 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu đen' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-053-01', 'qa-recipe-053', v_ing_id, 250, 'ngâm mềm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-053-02', 'qa-recipe-053', v_ing_id, 150, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-053-03', 'qa-recipe-053', v_ing_id, 100, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-053-04', 'qa-recipe-053', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-053-01', 'qa-recipe-053', 1, 'Ninh đậu đen với nước lọc 40 phút đến khi hạt bở mềm.', 2400) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-053-02', 'qa-recipe-053', 2, 'Xào sơ hạt đậu với đường 5 phút rồi đổ lại vào nước ninh đun sôi.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-053-03', 'qa-recipe-053', 3, 'Múc ra ly kèm đá bào và nước cốt dừa béo ngậy.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-053', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-053', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 054: Chè khoai môn nếp dẻo cốt dừa
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-054', v_author_id, v_cat_id, 'Chè khoai môn nếp dẻo cốt dừa', 'Khoai môn bùi thơm kết hợp gạo nếp dẻo sánh và nước cốt dừa đậm vị.', 'https://images.unsplash.com/photo-1587314168485-3236d6710814?w=800', 4, 40, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '189 minutes', NOW() - INTERVAL '189 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Khoai môn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-054-01', 'qa-recipe-054', v_ing_id, 2, 'cắt khối vuông') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gạo nếp' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-054-02', 'qa-recipe-054', v_ing_id, 100, 'vo sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-054-03', 'qa-recipe-054', v_ing_id, 200, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-054-04', 'qa-recipe-054', v_ing_id, 100, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Muối tinh' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-054-05', 'qa-recipe-054', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-054-01', 'qa-recipe-054', 1, 'Nấu gạo nếp với 1 lít nước khoảng 20 phút cho nở mềm.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-054-02', 'qa-recipe-054', 2, 'Cho khoai môn vào nấu thêm 15 phút đến khi khoai chín bùi.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-054-03', 'qa-recipe-054', 3, 'Thêm đường khuấy tan, chan nước cốt dừa khi thưởng thức.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-054', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-054', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 055: Chè chuối chưng nước cốt dừa đậu phộng
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-055', v_author_id, v_cat_id, 'Chè chuối chưng nước cốt dừa đậu phộng', 'Chuối chín dẻo ngọt hầm cùng nước cốt dừa thơm béo, rắc đậu phộng rang giòn.', 'https://images.unsplash.com/photo-1501443762994-82bd5dace89a?w=800', 4, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '182 minutes', NOW() - INTERVAL '182 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chuối chín' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-055-01', 'qa-recipe-055', v_ing_id, 5, 'cắt khoanh dày') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-055-02', 'qa-recipe-055', v_ing_id, 250, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-055-03', 'qa-recipe-055', v_ing_id, 40, 'rang giã dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-055-04', 'qa-recipe-055', v_ing_id, 60, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột năng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-055-05', 'qa-recipe-055', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-055-01', 'qa-recipe-055', 1, 'Ướp chuối với chút đường và muối 10 phút cho săn.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-055-02', 'qa-recipe-055', 2, 'Đun sôi nước cốt dừa pha loãng, cho chuối vào nấu 12 phút.', 720) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-055-03', 'qa-recipe-055', 3, 'Thêm bột năng tạo độ sánh, múc ra chén rắc đậu phộng rang.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-055', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-055', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 056: Chè nấm tuyết mật ong thanh mát
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-056', v_author_id, v_cat_id, 'Chè nấm tuyết mật ong thanh mát', 'Nấm tuyết giòn sần sật nấu thanh ngọt với mật ong, giúp đẹp da và giải nhiệt.', 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=800', 3, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '175 minutes', NOW() - INTERVAL '175 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nấm tuyết' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-056-01', 'qa-recipe-056', v_ing_id, 50, 'ngâm nở cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-056-02', 'qa-recipe-056', v_ing_id, 40, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-056-03', 'qa-recipe-056', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gừng tươi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-056-04', 'qa-recipe-056', v_ing_id, 1, 'thái vài lát mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-056-01', 'qa-recipe-056', 1, 'Ngâm nấm tuyết 20 phút cho nở mềm, cắt bỏ chân nấm.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-056-02', 'qa-recipe-056', 2, 'Đun nấm tuyết với 800ml nước và vài lát gừng trong 20 phút.', 1200) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-056-03', 'qa-recipe-056', 3, 'Tắt bếp để ấm rồi pha mật ong vào, dùng nóng hoặc ướp lạnh.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-056', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-056', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 057: Sữa chua xoài chín mật ong
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-057', v_author_id, v_cat_id, 'Sữa chua xoài chín mật ong', 'Tráng miệng mát lạnh bổ dưỡng với sữa chua mịn, xoài chín ngọt lịm và mật ong thơm.', 'https://images.unsplash.com/photo-1551024506-0bccd828d307?w=800', 2, 10, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '168 minutes', NOW() - INTERVAL '168 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa chua không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-057-01', 'qa-recipe-057', v_ing_id, 2, 'để lạnh') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Xoài chín' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-057-02', 'qa-recipe-057', v_ing_id, 1, 'cắt hạt lựu') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-057-03', 'qa-recipe-057', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Yến mạch' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-057-04', 'qa-recipe-057', v_ing_id, 30, 'rang giòn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-057-01', 'qa-recipe-057', 1, 'Cắt xoài chín thành khối vuông nhỏ đều nhau.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-057-02', 'qa-recipe-057', 2, 'Múc sữa chua ra ly, xếp xoài và yến mạch rang lên trên.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-057-03', 'qa-recipe-057', 3, 'Rưới mật ong nguyên chất và thưởng thức mát lạnh.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-057', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-057', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 058: Sinh tố bơ sáp sữa đặc béo mịn
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-058', v_author_id, v_cat_id, 'Sinh tố bơ sáp sữa đặc béo mịn', 'Ly sinh tố bơ sánh đặc, béo ngậy thơm mát với sữa tươi và sữa đặc có đường.', 'https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=800', 2, 10, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '161 minutes', NOW() - INTERVAL '161 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ sáp' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-058-01', 'qa-recipe-058', v_ing_id, 1, 'lấy thịt bơ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa đặc có đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-058-02', 'qa-recipe-058', v_ing_id, 40, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-058-03', 'qa-recipe-058', v_ing_id, 120, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-058-01', 'qa-recipe-058', 1, 'Nạo lấy phần thịt bơ sáp chín mềm.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-058-02', 'qa-recipe-058', 2, 'Cho bơ, sữa tươi, sữa đặc và đá viên vào máy xay nhuyễn mịn.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-058-03', 'qa-recipe-058', 3, 'Rót ra ly và thưởng thức ngay khi còn lạnh.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-058', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 059: Kem chuối sữa chua đậu phộng healthy
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-059', v_author_id, v_cat_id, 'Kem chuối sữa chua đậu phộng healthy', 'Món kem mát lạnh ít đường từ chuối chín, sữa chua không đường và đậu phộng bùi.', 'https://images.unsplash.com/photo-1587314168485-3236d6710814?w=800', 3, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '154 minutes', NOW() - INTERVAL '154 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chuối chín' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-059-01', 'qa-recipe-059', v_ing_id, 4, 'ép dẹt') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa chua không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-059-02', 'qa-recipe-059', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-059-03', 'qa-recipe-059', v_ing_id, 100, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-059-04', 'qa-recipe-059', v_ing_id, 40, 'rang giã dập') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-059-01', 'qa-recipe-059', 1, 'Trộn đều sữa chua không đường với nước cốt dừa.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-059-02', 'qa-recipe-059', 2, 'Phủ hỗn hợp lên lát chuối ép dẹt, rắc đậu phộng rang lên trên.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-059-03', 'qa-recipe-059', 3, 'Cấp đông tối thiểu 4 tiếng rồi cắt miếng thưởng thức.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-059', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-059', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 060: Panna Cotta xoài chín mềm tan
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-060', v_author_id, v_cat_id, 'Panna Cotta xoài chín mềm tan', 'Tráng miệng kiểu Ý mềm mịn béo thơm vị kem tươi, phủ sốt xoài chín vàng ươm.', 'https://images.unsplash.com/photo-1501443762994-82bd5dace89a?w=800', 4, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '147 minutes', NOW() - INTERVAL '147 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Kem tươi (Whipping cream)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-060-01', 'qa-recipe-060', v_ing_id, 250, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-060-02', 'qa-recipe-060', v_ing_id, 150, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Xoài chín' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-060-03', 'qa-recipe-060', v_ing_id, 1, 'xay nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-060-04', 'qa-recipe-060', v_ing_id, 50, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-060-01', 'qa-recipe-060', 1, 'Đun ấm kem tươi, sữa tươi và đường cho tan đều (không đun sôi).', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-060-02', 'qa-recipe-060', 2, 'Rót vào hũ thủy tinh để lạnh 3 tiếng cho đông mịn.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-060-03', 'qa-recipe-060', 3, 'Xay nhuyễn xoài chín làm sốt phủ lên mặt Panna Cotta.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-060', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 061: Yến mạch ngâm qua đêm chuối mật ong
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-061', v_author_id, v_cat_id, 'Yến mạch ngâm qua đêm chuối mật ong', 'Món tráng miệng hoặc bữa sáng Eat Clean siêu gọn, béo mịn và giàu chất xơ.', 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=800', 1, 10, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '140 minutes', NOW() - INTERVAL '140 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Yến mạch' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-061-01', 'qa-recipe-061', v_ing_id, 60, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-061-02', 'qa-recipe-061', v_ing_id, 150, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa chua không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-061-03', 'qa-recipe-061', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chuối chín' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-061-04', 'qa-recipe-061', v_ing_id, 1, 'thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-061-05', 'qa-recipe-061', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-061-01', 'qa-recipe-061', 1, 'Trộn yến mạch với sữa tươi và sữa chua trong hũ có nắp.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-061-02', 'qa-recipe-061', 2, 'Ủ lạnh trong ngăn mát tủ lạnh qua đêm (hoặc tối thiểu 4 giờ).', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-061-03', 'qa-recipe-061', 3, 'Xếp chuối thái lát và rưới mật ong lên trên trước khi ăn.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-061', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-061', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 062: Sữa chua dầm dứa mật ong thanh mát
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-062', v_author_id, v_cat_id, 'Sữa chua dầm dứa mật ong thanh mát', 'Vị chua ngọt tươi mới của dứa kết hợp sữa chua mát lạnh và mật ong dịu nhẹ.', 'https://images.unsplash.com/photo-1551024506-0bccd828d307?w=800', 2, 10, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '133 minutes', NOW() - INTERVAL '133 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa chua không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-062-01', 'qa-recipe-062', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dứa (Thơm)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-062-02', 'qa-recipe-062', v_ing_id, 1, 'cắt miếng nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-062-03', 'qa-recipe-062', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-062-01', 'qa-recipe-062', 1, 'Rim nhẹ dứa cắt hạt lựu với 1 thìa mật ong 3 phút rồi để nguội.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-062-02', 'qa-recipe-062', 2, 'Múc sữa chua ra ly, thêm dứa rim và phần mật ong còn lại.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-062-03', 'qa-recipe-062', 3, 'Trộn đều với đá viên và thưởng thức.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-062', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-062', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 063: Chè bí đỏ sữa tươi hạt sen béo mịn
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-063', v_author_id, v_cat_id, 'Chè bí đỏ sữa tươi hạt sen béo mịn', 'Bí đỏ nấu nhuyễn mịn quyện cùng sữa tươi không đường thơm nhẹ, cực tốt cho mắt.', 'https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '126 minutes', NOW() - INTERVAL '126 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bí đỏ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-063-01', 'qa-recipe-063', v_ing_id, 350, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-063-02', 'qa-recipe-063', v_ing_id, 250, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-063-03', 'qa-recipe-063', v_ing_id, 45, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Kem tươi (Whipping cream)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-063-04', 'qa-recipe-063', v_ing_id, 50, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-063-01', 'qa-recipe-063', 1, 'Hấp chín mềm bí đỏ trong 15 phút.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-063-02', 'qa-recipe-063', 2, 'Xay nhuyễn bí đỏ cùng sữa tươi và đường.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-063-03', 'qa-recipe-063', 3, 'Đun ấm lại trên lửa nhỏ 5 phút, rưới chút kem tươi lên mặt.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-063', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-063', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 064: Khoai lang mật nướng bơ mật ong
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-064', v_author_id, v_cat_id, 'Khoai lang mật nướng bơ mật ong', 'Khoai lang nướng dẻo ngọt tươm mật, phết chút bơ lạt và mật ong thơm nức.', 'https://images.unsplash.com/photo-1587314168485-3236d6710814?w=800', 2, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '119 minutes', NOW() - INTERVAL '119 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Khoai lang' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-064-01', 'qa-recipe-064', v_ing_id, 3, 'rửa sạch') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-064-02', 'qa-recipe-064', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-064-03', 'qa-recipe-064', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-064-01', 'qa-recipe-064', 1, 'Nướng khoai lang ở 200°C trong 30 phút đến khi chín mềm.', 1800) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-064-02', 'qa-recipe-064', 2, 'Xẻ dọc củ khoai khi còn nóng, phết bơ lạt và rưới mật ong lên trên.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-064-03', 'qa-recipe-064', 3, 'Thưởng thức ngay khi khoai còn nóng hổi.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-064', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-064', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 065: Xôi xoài nước cốt dừa kiểu Thái
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'mon-trang-mieng' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-065', v_author_id, v_cat_id, 'Xôi xoài nước cốt dừa kiểu Thái', 'Xôi nếp dẻo thơm trộn nước cốt dừa béo mặn nhẹ, ăn kèm xoài chín vàng ngọt lịm.', 'https://images.unsplash.com/photo-1501443762994-82bd5dace89a?w=800', 3, 40, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '112 minutes', NOW() - INTERVAL '112 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Gạo nếp' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-065-01', 'qa-recipe-065', v_ing_id, 250, 'ngâm 4 giờ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Xoài chín' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-065-02', 'qa-recipe-065', v_ing_id, 2, 'gọt vỏ thái lát') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-065-03', 'qa-recipe-065', v_ing_id, 200, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-065-04', 'qa-recipe-065', v_ing_id, 50, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đậu phộng (Lạc)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-065-05', 'qa-recipe-065', v_ing_id, 30, 'rang giã nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-065-01', 'qa-recipe-065', 1, 'Đồ chín gạo nếp trong 25 phút cho hạt xôi dẻo thơm.', 1500) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-065-02', 'qa-recipe-065', 2, 'Nấu nước cốt dừa với đường và chút muối, trộn 2/3 vào xôi nóng ủ 10 phút.', 600) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-065-03', 'qa-recipe-065', 3, 'Xếp xôi và xoài ra đĩa, rưới phần cốt dừa còn lại và đậu phộng rang.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-065', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-065', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 066: Bánh chuối yến mạch nướng không đường
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-066', v_author_id, v_cat_id, 'Bánh chuối yến mạch nướng không đường', 'Bánh chuối mềm thơm tự nhiên từ chuối chín và yến mạch, không dùng đường tinh luyện.', 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=800', 4, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '105 minutes', NOW() - INTERVAL '105 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Chuối chín' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-066-01', 'qa-recipe-066', v_ing_id, 3, 'nghiền nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Yến mạch' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-066-02', 'qa-recipe-066', v_ing_id, 150, 'xay mịn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-066-03', 'qa-recipe-066', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-066-04', 'qa-recipe-066', v_ing_id, 80, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-066-05', 'qa-recipe-066', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-066-01', 'qa-recipe-066', 1, 'Nghiền nhuyễn chuối chín rồi trộn đều với trứng gà, sữa tươi và mật ong.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-066-02', 'qa-recipe-066', 2, 'Trộn yến mạch xay vào hỗn hợp đến khi sánh mịn.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-066-03', 'qa-recipe-066', 3, 'Đổ vào khuôn lót giấy nến, nướng 175°C trong 28 phút.', 1680) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'eat-clean' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-066', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-066', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 067: Bánh kếp (Pancake) bơ sữa mật ong
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-067', v_author_id, v_cat_id, 'Bánh kếp (Pancake) bơ sữa mật ong', 'Bánh kếp xốp mềm thơm mùi bơ sữa, ăn sáng cùng mật ong và chuối cắt lát cực ngon.', 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=800', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '98 minutes', NOW() - INTERVAL '98 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-067-01', 'qa-recipe-067', v_ing_id, 150, 'rây mịn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-067-02', 'qa-recipe-067', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-067-03', 'qa-recipe-067', v_ing_id, 180, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-067-04', 'qa-recipe-067', v_ing_id, 25, 'đun chảy') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Mật ong nguyên chất' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-067-05', 'qa-recipe-067', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-067-01', 'qa-recipe-067', 1, 'Đánh tan trứng, sữa tươi, bơ đun chảy rồi trộn cùng bột mì cho mịn.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-067-02', 'qa-recipe-067', 2, 'Múc từng muôi bột rán trên chảo chống dính lửa nhỏ mỗi mặt 2 phút.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-067-03', 'qa-recipe-067', 3, 'Xếp chồng bánh ra đĩa, rưới mật ong và thưởng thức nóng.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-067', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 068: Bánh mì bơ tỏi phô mai kem
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-068', v_author_id, v_cat_id, 'Bánh mì bơ tỏi phô mai kem', 'Vỏ bánh giòn rụm thấm đẫm sốt bơ tỏi thơm lừng, nhân phô mai kem béo mịn.', 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '91 minutes', NOW() - INTERVAL '91 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-068-01', 'qa-recipe-068', v_ing_id, 200, 'hoặc dùng bánh mì sẵn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Phô mai kem (Cream cheese)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-068-02', 'qa-recipe-068', v_ing_id, 120, 'đánh mềm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-068-03', 'qa-recipe-068', v_ing_id, 50, 'đun chảy') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tỏi' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-068-04', 'qa-recipe-068', v_ing_id, 4, 'băm nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa đặc có đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-068-05', 'qa-recipe-068', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-068-01', 'qa-recipe-068', 1, 'Đánh mềm phô mai kem với sữa đặc để làm nhân béo mịn.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-068-02', 'qa-recipe-068', 2, 'Trộn bơ lạt tan chảy với tỏi băm và chút lá thơm.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-068-03', 'qa-recipe-068', 3, 'Bơm nhân phô mai, phết bơ tỏi rồi nướng 180°C trong 12 phút.', 720) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-068', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 069: Bánh phô mai cháy Basque Cheesecake
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-069', v_author_id, v_cat_id, 'Bánh phô mai cháy Basque Cheesecake', 'Mặt bánh cháy xém caramel quyến rũ, bên trong mềm tan béo ngậy chuẩn tiệm bánh.', 'https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=800', 6, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '84 minutes', NOW() - INTERVAL '84 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Phô mai kem (Cream cheese)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-069-01', 'qa-recipe-069', v_ing_id, 300, 'để nhiệt độ phòng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Kem tươi (Whipping cream)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-069-02', 'qa-recipe-069', v_ing_id, 180, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-069-03', 'qa-recipe-069', v_ing_id, 3, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-069-04', 'qa-recipe-069', v_ing_id, 80, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-069-05', 'qa-recipe-069', v_ing_id, 15, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-069-01', 'qa-recipe-069', 1, 'Đánh mịn phô mai kem với đường rồi cho từng quả trứng vào khuấy đều.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-069-02', 'qa-recipe-069', 2, 'Rót kem tươi và rây bột mì vào trộn nhẹ tay đến khi mịn mượt.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-069-03', 'qa-recipe-069', 3, 'Nướng 210°C trong 30 phút cho mặt vàng xém, để lạnh 4 giờ trước khi cắt.', 1800) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-069', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 070: Bánh bông lan trứng muối sốt bơ dầu
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-070', v_author_id, v_cat_id, 'Bánh bông lan trứng muối sốt bơ dầu', 'Cốt bánh bông lan mềm ẩm kết hợp trứng muối bùi mặn và lớp sốt phô mai béo thơm.', 'https://images.unsplash.com/photo-1586985289688-ca3cf47d3e6e?w=800', 6, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '77 minutes', NOW() - INTERVAL '77 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-070-01', 'qa-recipe-070', v_ing_id, 120, 'rây mịn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-070-02', 'qa-recipe-070', v_ing_id, 4, 'tách lòng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng muối' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-070-03', 'qa-recipe-070', v_ing_id, 4, 'nướng chín') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-070-04', 'qa-recipe-070', v_ing_id, 50, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-070-05', 'qa-recipe-070', v_ing_id, 70, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-070-01', 'qa-recipe-070', 1, 'Đánh bông lòng trắng trứng với đường, trộn nhẹ vào hỗn hợp lòng đỏ, sữa và bột mì.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-070-02', 'qa-recipe-070', 2, 'Nướng cốt bánh ở 160°C trong 32 phút đến khi chín vàng.', 1920) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-070-03', 'qa-recipe-070', 3, 'Phết sốt và xếp trứng muối lên mặt bánh rồi thưởng thức.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 071: Bánh quy bơ yến mạch giòn rụm
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-071', v_author_id, v_cat_id, 'Bánh quy bơ yến mạch giòn rụm', 'Bánh quy thơm phức mùi bơ lạt và đường nâu, giòn tan bùi vị yến mạch.', 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=800', 4, 30, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '70 minutes', NOW() - INTERVAL '70 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Yến mạch' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-071-01', 'qa-recipe-071', v_ing_id, 120, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-071-02', 'qa-recipe-071', v_ing_id, 100, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-071-03', 'qa-recipe-071', v_ing_id, 80, 'để mềm') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường nâu' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-071-04', 'qa-recipe-071', v_ing_id, 60, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-071-05', 'qa-recipe-071', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-071-01', 'qa-recipe-071', 1, 'Đánh mềm bơ lạt với đường nâu và trứng gà.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-071-02', 'qa-recipe-071', 2, 'Trộn bột mì và yến mạch vào thành khối bột dẻo, nặn viên ấn dẹt.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-071-03', 'qa-recipe-071', 3, 'Nướng 170°C trong 15 phút đến khi viền bánh vàng giòn.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-071', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 072: Bánh khoai môn chiên giòn bọc vừng
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-072', v_author_id, v_cat_id, 'Bánh khoai môn chiên giòn bọc vừng', 'Bánh khoai môn nghiền mềm ngọt, vỏ ngoài chiên vàng giòn rụm ăn vặt cực cuốn.', 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '63 minutes', NOW() - INTERVAL '63 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Khoai môn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-072-01', 'qa-recipe-072', v_ing_id, 2, 'hấp chín nghiền mịn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột năng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-072-02', 'qa-recipe-072', v_ing_id, 60, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-072-03', 'qa-recipe-072', v_ing_id, 45, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-072-04', 'qa-recipe-072', v_ing_id, 60, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-072-05', 'qa-recipe-072', v_ing_id, 150, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-072-01', 'qa-recipe-072', 1, 'Hấp chín khoai môn 15 phút rồi nghiền nhuyễn khi còn nóng.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-072-02', 'qa-recipe-072', 2, 'Nhồi khoai với bột năng, đường và nước cốt dừa rồi nặn viên dẹt.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-072-03', 'qa-recipe-072', 3, 'Chiên ngập dầu lửa vừa 6 phút cho đến khi vàng giòn.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-072', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-072', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 073: Bánh khoai lang kén giòn thơm cốt dừa
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-073', v_author_id, v_cat_id, 'Bánh khoai lang kén giòn thơm cốt dừa', 'Từng viên bánh khoai lang kén vàng ươm, giòn rụm bên ngoài, dẻo thơm bên trong.', 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=800', 3, 25, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '56 minutes', NOW() - INTERVAL '56 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Khoai lang' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-073-01', 'qa-recipe-073', v_ing_id, 3, 'hấp chín nghiền mịn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột năng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-073-02', 'qa-recipe-073', v_ing_id, 50, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-073-03', 'qa-recipe-073', v_ing_id, 50, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-073-04', 'qa-recipe-073', v_ing_id, 35, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Dầu ăn thực vật' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-073-05', 'qa-recipe-073', v_ing_id, 150, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-073-01', 'qa-recipe-073', 1, 'Nghiền mịn khoai lang hấp cùng đường, nước cốt dừa và bột năng.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-073-02', 'qa-recipe-073', 2, 'Vo viên hình kén nhỏ vừa ăn, lăn nhẹ qua lớp bột mỏng.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-073-03', 'qa-recipe-073', 3, 'Chiên vàng giòn đều các mặt rồi vớt ra giấy thấm dầu.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-073', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegan' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-073', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 074: Bánh xèo giòn nhân tôm thịt giá đỗ
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-074', v_author_id, v_cat_id, 'Bánh xèo giòn nhân tôm thịt giá đỗ', 'Vỏ bánh xèo vàng nghệ giòn tan nhờ nước cốt dừa, nhân tôm thẻ, thịt ba chỉ và giá đỗ tươi.', 'https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=800', 4, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '49 minutes', NOW() - INTERVAL '49 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-074-01', 'qa-recipe-074', v_ing_id, 180, 'pha cùng bột nghệ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột nghệ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-074-02', 'qa-recipe-074', v_ing_id, 5, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước cốt dừa' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-074-03', 'qa-recipe-074', v_ing_id, 100, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tôm thẻ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-074-04', 'qa-recipe-074', v_ing_id, 200, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Giá đỗ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-074-05', 'qa-recipe-074', v_ing_id, 150, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-074-01', 'qa-recipe-074', 1, 'Pha bột với nước cốt dừa, bột nghệ, hành lá và nước lọc để nghỉ 15 phút.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-074-02', 'qa-recipe-074', 2, 'Xào sơ tôm thẻ và thịt ba chỉ trên chảo nóng, tráng lớp bột mỏng đậy nắp 2 phút.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-074-03', 'qa-recipe-074', 3, 'Thêm giá đỗ, chiên thêm 2 phút cho vỏ giòn rụm rồi gập đôi.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 075: Bánh tráng nướng Đà Lạt trứng cút xúc xích
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-075', v_author_id, v_cat_id, 'Bánh tráng nướng Đà Lạt trứng cút xúc xích', 'Món ăn vặt quốc dân giòn tan với trứng cút, xúc xích, hành lá và tương ớt cay thơm.', 'https://images.unsplash.com/photo-1586985289688-ca3cf47d3e6e?w=800', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '42 minutes', NOW() - INTERVAL '42 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bánh tráng cuốn' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-075-01', 'qa-recipe-075', v_ing_id, 1, 'dùng 4 lá') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng cút' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-075-02', 'qa-recipe-075', v_ing_id, 6, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Xúc xích' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-075-03', 'qa-recipe-075', v_ing_id, 100, 'thái lát mỏng') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-075-04', 'qa-recipe-075', v_ing_id, 25, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tương ớt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-075-05', 'qa-recipe-075', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-075-01', 'qa-recipe-075', 1, 'Đặt bánh tráng lên chảo nóng lửa nhỏ, đập trứng cút và dàn đều với hành lá.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-075-02', 'qa-recipe-075', 2, 'Rắc xúc xích, hành phi và chút bơ lạt lên mặt bánh.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-075-03', 'qa-recipe-075', 3, 'Nướng đến khi bánh giòn rụm, rưới tương ớt và gập đôi thưởng thức.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 076: Bánh bột lọc nhân tôm thịt trong veo
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-076', v_author_id, v_cat_id, 'Bánh bột lọc nhân tôm thịt trong veo', 'Vỏ bánh bột năng dai trong lộ nhân tôm thịt rim đậm đà, chấm nước mắm ớt ngọt.', 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=800', 4, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '35 minutes', NOW() - INTERVAL '35 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột năng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-076-01', 'qa-recipe-076', v_ing_id, 250, 'nhồi nước sôi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tôm thẻ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-076-02', 'qa-recipe-076', v_ing_id, 200, 'rim mặn ngọt') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Thịt ba chỉ heo' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-076-03', 'qa-recipe-076', v_ing_id, 150, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-076-04', 'qa-recipe-076', v_ing_id, 20, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Nước mắm truyền thống' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-076-05', 'qa-recipe-076', v_ing_id, 30, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-076-01', 'qa-recipe-076', 1, 'Rim tôm và thịt ba chỉ cắt nhỏ với nước mắm, tiêu đến khi săn đỏ.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-076-02', 'qa-recipe-076', 2, 'Nhồi bột năng với nước sôi thành khối dẻo mịn, cán mỏng gói nhân.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-076-03', 'qa-recipe-076', 3, 'Luộc bánh trong nước sôi đến khi nổi lên và trong veo, vớt ra thoa mỡ hành.', 420) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
  END IF;

  -- Recipe 077: Bánh trứng nướng phô mai Cheddar
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-077', v_author_id, v_cat_id, 'Bánh trứng nướng phô mai Cheddar', 'Bánh trứng nướng xốp béo phủ phô mai Cheddar tan chảy, chuẩn bữa sáng nhanh gọn ít tinh bột.', 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=800', 2, 20, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '28 minutes', NOW() - INTERVAL '28 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-077-01', 'qa-recipe-077', v_ing_id, 4, 'đánh tan') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Phô mai Cheddar' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-077-02', 'qa-recipe-077', v_ing_id, 80, 'bào sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-077-03', 'qa-recipe-077', v_ing_id, 60, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Hành lá' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-077-04', 'qa-recipe-077', v_ing_id, 15, 'cắt nhỏ') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Tiêu đen xay' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-077-05', 'qa-recipe-077', v_ing_id, 3, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-077-01', 'qa-recipe-077', 1, 'Đánh đều trứng gà với sữa tươi, hành lá và chút muối tiêu.', 120) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-077-02', 'qa-recipe-077', 2, 'Đổ vào khuôn phết bơ, rắc phô mai Cheddar lên mặt.', 60) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-077-03', 'qa-recipe-077', 3, 'Nướng 180°C trong 15 phút đến khi phồng vàng thơm béo.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'keto' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-077', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'low-carb' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-077', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-077', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 078: Bánh mì áp chảo phô mai Mozzarella kéo sợi
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-078', v_author_id, v_cat_id, 'Bánh mì áp chảo phô mai Mozzarella kéo sợi', 'Bánh áp chảo bơ giòn vàng ươm, nhân phô mai Mozzarella tan chảy kéo sợi hấp dẫn.', 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=800', 2, 15, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '21 minutes', NOW() - INTERVAL '21 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-078-01', 'qa-recipe-078', v_ing_id, 150, 'hoặc bánh mì sandwich') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Phô mai Mozzarella' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-078-02', 'qa-recipe-078', v_ing_id, 120, 'bào sợi') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-078-03', 'qa-recipe-078', v_ing_id, 25, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-078-04', 'qa-recipe-078', v_ing_id, 60, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-078-05', 'qa-recipe-078', v_ing_id, 1, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-078-01', 'qa-recipe-078', 1, 'Trộn vỏ bánh hoặc kẹp nhân phô mai Mozzarella đầy đặn vào giữa.', 180) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-078-02', 'qa-recipe-078', 2, 'Áp chảo lửa nhỏ với bơ lạt mỗi mặt 3 phút cho vỏ giòn và phô mai chảy đều.', 360) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-078-03', 'qa-recipe-078', 3, 'Cắt đôi khi còn nóng để thưởng thức lớp phô mai kéo sợi.', NULL) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-078', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 079: Bánh bí đỏ hấp sữa đặc mềm mịn
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-079', v_author_id, v_cat_id, 'Bánh bí đỏ hấp sữa đặc mềm mịn', 'Bánh bí đỏ màu vàng cam tự nhiên, mềm xốp nhẹ nhàng với vị ngọt thanh từ sữa đặc.', 'https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=800', 4, 35, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '14 minutes', NOW() - INTERVAL '14 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bí đỏ' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-079-01', 'qa-recipe-079', v_ing_id, 300, 'hấp chín nghiền nhuyễn') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-079-02', 'qa-recipe-079', v_ing_id, 120, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-079-03', 'qa-recipe-079', v_ing_id, 2, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa đặc có đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-079-04', 'qa-recipe-079', v_ing_id, 50, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Sữa tươi không đường' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-079-05', 'qa-recipe-079', v_ing_id, 80, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-079-01', 'qa-recipe-079', 1, 'Hấp chín bí đỏ rồi nghiền mịn cùng sữa đặc và sữa tươi.', 900) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-079-02', 'qa-recipe-079', 2, 'Đánh tan trứng gà, trộn đều cùng bí đỏ và bột mì rây mịn.', 240) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-079-03', 'qa-recipe-079', 3, 'Đổ vào khuôn phết dầu, hấp lửa vừa 22 phút đến khi chín xốp.', 1320) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-079', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

  -- Recipe 080: Bánh su kem nhân kem tươi béo mát
  SELECT id INTO v_cat_id FROM "categories" WHERE slug = 'cac-loai-banh' LIMIT 1;
  IF v_cat_id IS NOT NULL THEN
    INSERT INTO "recipes" ("id", "author_id", "category_id", "title", "description", "thumbnail_url", "servings", "cooking_time", "avg_rating", "rating_count", "status", "created_at", "updated_at") VALUES ('qa-recipe-080', v_author_id, v_cat_id, 'Bánh su kem nhân kem tươi béo mát', 'Vỏ bánh su rỗng ruột thơm mùi bơ trứng, bơm đầy nhân kem tươi mát lạnh ngọt dịu.', 'https://images.unsplash.com/photo-1586985289688-ca3cf47d3e6e?w=800', 5, 45, 0, 0, 'PUBLISHED'::"RecipeStatus", NOW() - INTERVAL '7 minutes', NOW() - INTERVAL '7 minutes') ON CONFLICT ("id") DO NOTHING;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bột mì đa dụng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-080-01', 'qa-recipe-080', v_ing_id, 100, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Bơ lạt' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-080-02', 'qa-recipe-080', v_ing_id, 60, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Trứng gà' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-080-03', 'qa-recipe-080', v_ing_id, 3, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Kem tươi (Whipping cream)' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-080-04', 'qa-recipe-080', v_ing_id, 200, 'đánh bông') ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    SELECT id INTO v_ing_id FROM "ingredients" WHERE name = 'Đường trắng' LIMIT 1;
    IF v_ing_id IS NOT NULL THEN
      INSERT INTO "recipe_ingredients" ("id", "recipe_id", "ingredient_id", "quantity", "note") VALUES ('qa-ri-080-05', 'qa-recipe-080', v_ing_id, 35, NULL) ON CONFLICT ("recipe_id", "ingredient_id") DO NOTHING;
    END IF;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-080-01', 'qa-recipe-080', 1, 'Đun sôi 150ml nước với bơ lạt, cho bột mì vào khuấy ráo chảo rồi để nguội bớt và trộn từng quả trứng.', 480) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-080-02', 'qa-recipe-080', 2, 'Bắt bột lên khay, nướng 200°C trong 22 phút cho bánh nở vàng rỗng ruột.', 1320) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    INSERT INTO "recipe_steps" ("id", "recipe_id", "step_number", "instruction", "timer_seconds") VALUES ('qa-rs-080-03', 'qa-recipe-080', 3, 'Đánh bông kem tươi với đường rồi bơm đầy vào giữa từng chiếc bánh su.', 300) ON CONFLICT ("recipe_id", "step_number") DO NOTHING;
    SELECT id INTO v_diet_id FROM "dietary_regimes" WHERE slug = 'vegetarian' LIMIT 1;
    IF v_diet_id IS NOT NULL THEN
      INSERT INTO "recipe_dietary_tags" ("recipe_id", "dietary_regime_id") VALUES ('qa-recipe-080', v_diet_id) ON CONFLICT ("recipe_id", "dietary_regime_id") DO NOTHING;
    END IF;
  END IF;

END $$;
