-- AlterTable recipes: allow nullable thumbnail_url for DRAFT recipes (required when PUBLISHED)
ALTER TABLE "recipes" ALTER COLUMN "thumbnail_url" DROP NOT NULL;

-- AlterTable recipe_comments: support up to 3 images per comment via image_urls TEXT[]
-- Guarded with table existence check so fresh databases deploying migrations in order do not fail
-- before recipe_comments is created in the subsequent schema synchronization migration.
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.tables
        WHERE table_schema = 'public' AND table_name = 'recipe_comments'
    ) THEN
        IF NOT EXISTS (
            SELECT 1
            FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = 'recipe_comments' AND column_name = 'image_urls'
        ) THEN
            ALTER TABLE "recipe_comments" ADD COLUMN "image_urls" TEXT[] NOT NULL DEFAULT ARRAY[]::TEXT[];
        END IF;

        IF EXISTS (
            SELECT 1
            FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = 'recipe_comments' AND column_name = 'image_url'
        ) THEN
            UPDATE "recipe_comments"
            SET "image_urls" = CASE
                WHEN "image_url" IS NOT NULL AND BTRIM("image_url") <> '' THEN ARRAY["image_url"]
                ELSE ARRAY[]::TEXT[]
            END
            WHERE COALESCE(array_length("image_urls", 1), 0) = 0;

            ALTER TABLE "recipe_comments" DROP COLUMN "image_url";
        END IF;
    END IF;
END $$;
