-- ==============================================================================
-- Migration: 20261204074500_add_ratings_comments_reports_and_sync_schema
-- Fix DB01 (P0): Đảm bảo chuỗi migration tạo đầy đủ bảng recipe_ratings,
-- recipe_comments, reports, enums và cột khớp 100% với prisma/schema.prisma
-- khi triển khai trên Database mới bằng `prisma migrate deploy`.
-- ==============================================================================

-- 1. Create missing Report enums
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'ReportType') THEN
        CREATE TYPE "ReportType" AS ENUM ('RECIPE', 'COMMENT');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'ReportStatus') THEN
        CREATE TYPE "ReportStatus" AS ENUM ('PENDING', 'RESOLVED', 'DISMISSED');
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'ReportReason') THEN
        CREATE TYPE "ReportReason" AS ENUM (
            'INAPPROPRIATE_CONTENT',
            'SPAM',
            'HARASSMENT',
            'FALSE_INFORMATION',
            'COPYRIGHT',
            'OTHER'
        );
    END IF;
END $$;

-- 2. Sync NotificationType enum (NEW_REVIEW -> NEW_RATING, NEW_COOKSNAP -> NEW_COMMENT)
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM pg_enum e
        JOIN pg_type t ON e.enumtypid = t.oid
        WHERE t.typname = 'NotificationType'
          AND e.enumlabel IN ('NEW_REVIEW', 'NEW_COOKSNAP')
    ) THEN
        CREATE TYPE "NotificationType_new" AS ENUM ('NEW_FOLLOWER', 'NEW_RATING', 'NEW_COMMENT', 'SYSTEM');

        ALTER TABLE "notifications"
            ALTER COLUMN "type" TYPE "NotificationType_new"
            USING (
                CASE "type"::text
                    WHEN 'NEW_REVIEW' THEN 'NEW_RATING'
                    WHEN 'NEW_COOKSNAP' THEN 'NEW_COMMENT'
                    ELSE "type"::text
                END
            )::"NotificationType_new";

        ALTER TYPE "NotificationType" RENAME TO "NotificationType_old";
        ALTER TYPE "NotificationType_new" RENAME TO "NotificationType";
        DROP TYPE "NotificationType_old";
    END IF;
END $$;

-- 3. Sync ingredients columns & indexes
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'ingredients' AND column_name = 'category'
    ) THEN
        ALTER TABLE "ingredients" ADD COLUMN "category" TEXT;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'ingredients' AND column_name = 'is_verified'
    ) THEN
        ALTER TABLE "ingredients" ADD COLUMN "is_verified" BOOLEAN NOT NULL DEFAULT true;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'ingredients' AND column_name = 'created_by'
    ) THEN
        ALTER TABLE "ingredients" ADD COLUMN "created_by" TEXT;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'ingredients' AND column_name = 'created_at'
    ) THEN
        ALTER TABLE "ingredients" ADD COLUMN "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'ingredients' AND column_name = 'updated_at'
    ) THEN
        ALTER TABLE "ingredients" ADD COLUMN "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP;
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS "ingredients_category_idx" ON "ingredients"("category");
CREATE INDEX IF NOT EXISTS "ingredients_is_verified_idx" ON "ingredients"("is_verified");

-- 4. Sync saved_filters & user_devices constraints/nullability
DO $$
BEGIN
    ALTER TABLE "saved_filters" ALTER COLUMN "name" DROP NOT NULL;

    UPDATE "saved_filters" SET "dietary_ids" = ARRAY[]::INTEGER[] WHERE "dietary_ids" IS NULL;
    ALTER TABLE "saved_filters" ALTER COLUMN "dietary_ids" SET NOT NULL;

    UPDATE "saved_filters" SET "excluded_ingredient_ids" = ARRAY[]::INTEGER[] WHERE "excluded_ingredient_ids" IS NULL;
    ALTER TABLE "saved_filters" ALTER COLUMN "excluded_ingredient_ids" SET NOT NULL;

    ALTER TABLE "user_devices" ALTER COLUMN "platform" DROP NOT NULL;

    IF EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'device_tokens_pkey' AND conrelid = '"user_devices"'::regclass
    ) THEN
        ALTER TABLE "user_devices" RENAME CONSTRAINT "device_tokens_pkey" TO "user_devices_pkey";
    END IF;

    IF EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'device_tokens_user_id_fkey' AND conrelid = '"user_devices"'::regclass
    ) THEN
        IF EXISTS (
            SELECT 1 FROM pg_constraint
            WHERE conname = 'user_devices_user_id_fkey' AND conrelid = '"user_devices"'::regclass
        ) THEN
            ALTER TABLE "user_devices" DROP CONSTRAINT "device_tokens_user_id_fkey";
        ELSE
            ALTER TABLE "user_devices" RENAME CONSTRAINT "device_tokens_user_id_fkey" TO "user_devices_user_id_fkey";
        END IF;
    END IF;

    IF EXISTS (SELECT 1 FROM pg_indexes WHERE tablename = 'user_devices' AND indexname = 'device_tokens_token_key') THEN
        DROP INDEX "device_tokens_token_key";
    END IF;

    IF EXISTS (SELECT 1 FROM pg_indexes WHERE tablename = 'user_devices' AND indexname = 'device_tokens_user_id_idx') THEN
        DROP INDEX "device_tokens_user_id_idx";
    END IF;
END $$;

-- 5. CreateTable recipe_ratings (Rating - Đánh giá sao)
CREATE TABLE IF NOT EXISTS "recipe_ratings" (
    "id" TEXT NOT NULL,
    "recipe_id" TEXT NOT NULL,
    "user_id" TEXT NOT NULL,
    "rating" INTEGER NOT NULL,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "recipe_ratings_pkey" PRIMARY KEY ("id")
);

CREATE UNIQUE INDEX IF NOT EXISTS "recipe_ratings_recipe_id_user_id_key" ON "recipe_ratings"("recipe_id", "user_id");

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'recipe_ratings_recipe_id_fkey'
    ) THEN
        ALTER TABLE "recipe_ratings" ADD CONSTRAINT "recipe_ratings_recipe_id_fkey"
            FOREIGN KEY ("recipe_id") REFERENCES "recipes"("id") ON DELETE CASCADE ON UPDATE CASCADE;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'recipe_ratings_user_id_fkey'
    ) THEN
        ALTER TABLE "recipe_ratings" ADD CONSTRAINT "recipe_ratings_user_id_fkey"
            FOREIGN KEY ("user_id") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;
    END IF;
END $$;

-- 6. CreateTable recipe_comments (Comment - Bình luận kèm tối đa 3 ảnh)
CREATE TABLE IF NOT EXISTS "recipe_comments" (
    "id" TEXT NOT NULL,
    "recipe_id" TEXT NOT NULL,
    "user_id" TEXT NOT NULL,
    "content" TEXT,
    "image_urls" TEXT[] NOT NULL DEFAULT ARRAY[]::TEXT[],
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "recipe_comments_pkey" PRIMARY KEY ("id")
);

CREATE INDEX IF NOT EXISTS "recipe_comments_recipe_id_created_at_idx" ON "recipe_comments"("recipe_id", "created_at");

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'recipe_comments_recipe_id_fkey'
    ) THEN
        ALTER TABLE "recipe_comments" ADD CONSTRAINT "recipe_comments_recipe_id_fkey"
            FOREIGN KEY ("recipe_id") REFERENCES "recipes"("id") ON DELETE CASCADE ON UPDATE CASCADE;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'recipe_comments_user_id_fkey'
    ) THEN
        ALTER TABLE "recipe_comments" ADD CONSTRAINT "recipe_comments_user_id_fkey"
            FOREIGN KEY ("user_id") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;
    END IF;
END $$;

-- 7. CreateTable reports (Report - Báo cáo vi phạm công thức & bình luận)
CREATE TABLE IF NOT EXISTS "reports" (
    "id" TEXT NOT NULL,
    "reporter_id" TEXT NOT NULL,
    "type" "ReportType" NOT NULL,
    "reason" "ReportReason" NOT NULL,
    "details" TEXT,
    "status" "ReportStatus" NOT NULL DEFAULT 'PENDING',
    "admin_note" TEXT,
    "recipe_id" TEXT,
    "comment_id" TEXT,
    "created_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT "reports_pkey" PRIMARY KEY ("id")
);

CREATE INDEX IF NOT EXISTS "reports_status_idx" ON "reports"("status");
CREATE INDEX IF NOT EXISTS "reports_type_idx" ON "reports"("type");

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'reports_recipe_id_fkey'
    ) THEN
        ALTER TABLE "reports" ADD CONSTRAINT "reports_recipe_id_fkey"
            FOREIGN KEY ("recipe_id") REFERENCES "recipes"("id") ON DELETE CASCADE ON UPDATE CASCADE;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'reports_comment_id_fkey'
    ) THEN
        ALTER TABLE "reports" ADD CONSTRAINT "reports_comment_id_fkey"
            FOREIGN KEY ("comment_id") REFERENCES "recipe_comments"("id") ON DELETE CASCADE ON UPDATE CASCADE;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints
        WHERE constraint_name = 'reports_reporter_id_fkey'
    ) THEN
        ALTER TABLE "reports" ADD CONSTRAINT "reports_reporter_id_fkey"
            FOREIGN KEY ("reporter_id") REFERENCES "users"("id") ON DELETE CASCADE ON UPDATE CASCADE;
    END IF;
END $$;

-- 8. Migrate any legacy data from reviews/cooksnaps (if present), then drop legacy tables
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'public' AND table_name = 'reviews'
    ) THEN
        INSERT INTO "recipe_ratings" ("id", "recipe_id", "user_id", "rating", "created_at", "updated_at")
        SELECT "id", "recipe_id", "user_id", "rating", "created_at", "created_at"
        FROM "reviews"
        ON CONFLICT ("recipe_id", "user_id") DO NOTHING;

        DROP TRIGGER IF EXISTS trigger_update_recipe_avg_rating ON "reviews";
        DROP TABLE "reviews";
    END IF;

    IF EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'public' AND table_name = 'cooksnaps'
    ) THEN
        INSERT INTO "recipe_comments" ("id", "recipe_id", "user_id", "content", "image_urls", "created_at", "updated_at")
        SELECT
            "id",
            "recipe_id",
            "user_id",
            "caption",
            CASE
                WHEN "image_url" IS NOT NULL AND BTRIM("image_url") <> '' THEN ARRAY["image_url"]
                ELSE ARRAY[]::TEXT[]
            END,
            "created_at",
            "created_at"
        FROM "cooksnaps"
        ON CONFLICT ("id") DO NOTHING;

        DROP TABLE "cooksnaps";
    END IF;
END $$;

-- 9. Align updated_at defaults with Prisma @updatedAt (no DB default on Prisma-managed updated_at)
ALTER TABLE "recipe_ratings" ALTER COLUMN "updated_at" DROP DEFAULT;
ALTER TABLE "recipe_comments" ALTER COLUMN "updated_at" DROP DEFAULT;
ALTER TABLE "reports" ALTER COLUMN "updated_at" DROP DEFAULT;

-- 10. Update rating trigger to operate on recipe_ratings instead of legacy reviews
CREATE OR REPLACE FUNCTION update_recipe_avg_rating()
RETURNS TRIGGER AS $$
BEGIN
    IF (TG_OP = 'DELETE' OR TG_OP = 'UPDATE') THEN
        UPDATE "recipes"
        SET "avg_rating" = COALESCE((
            SELECT ROUND(AVG("rating")::numeric, 2)
            FROM "recipe_ratings"
            WHERE "recipe_id" = OLD."recipe_id"
        ), 0.0),
        "rating_count" = (
            SELECT COUNT(*)
            FROM "recipe_ratings"
            WHERE "recipe_id" = OLD."recipe_id"
        ),
        "updated_at" = CURRENT_TIMESTAMP
        WHERE "id" = OLD."recipe_id";
    END IF;

    IF (TG_OP = 'INSERT' OR TG_OP = 'UPDATE') THEN
        UPDATE "recipes"
        SET "avg_rating" = COALESCE((
            SELECT ROUND(AVG("rating")::numeric, 2)
            FROM "recipe_ratings"
            WHERE "recipe_id" = NEW."recipe_id"
        ), 0.0),
        "rating_count" = (
            SELECT COUNT(*)
            FROM "recipe_ratings"
            WHERE "recipe_id" = NEW."recipe_id"
        ),
        "updated_at" = CURRENT_TIMESTAMP
        WHERE "id" = NEW."recipe_id";
    END IF;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_update_recipe_avg_rating ON "recipe_ratings";
CREATE TRIGGER trigger_update_recipe_avg_rating
AFTER INSERT OR UPDATE OR DELETE ON "recipe_ratings"
FOR EACH ROW
EXECUTE FUNCTION update_recipe_avg_rating();
