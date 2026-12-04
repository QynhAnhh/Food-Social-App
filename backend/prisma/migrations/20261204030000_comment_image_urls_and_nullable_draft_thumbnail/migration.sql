-- AlterTable recipes: allow nullable thumbnail_url for DRAFT recipes (required when PUBLISHED)
ALTER TABLE "recipes" ALTER COLUMN "thumbnail_url" DROP NOT NULL;

-- AlterTable recipe_comments: support up to 3 images per comment via image_urls TEXT[]
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'recipe_comments' AND column_name = 'image_urls'
    ) THEN
        ALTER TABLE "recipe_comments" ADD COLUMN "image_urls" TEXT[] NOT NULL DEFAULT ARRAY[]::TEXT[];
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'recipe_comments' AND column_name = 'image_url'
    ) THEN
        UPDATE "recipe_comments"
        SET "image_urls" = CASE
            WHEN "image_url" IS NOT NULL AND BTRIM("image_url") <> '' THEN ARRAY["image_url"]
            ELSE ARRAY[]::TEXT[]
        END
        WHERE COALESCE(array_length("image_urls", 1), 0) = 0;

        ALTER TABLE "recipe_comments" DROP COLUMN "image_url";
    END IF;
END $$;
