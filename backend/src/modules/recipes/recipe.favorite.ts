import { PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import { NotFoundError, ErrorCodes } from '../../common/errors';
import { syncRecipeFavoritesCount } from '../../common/services/realtime.service';

export interface ToggleFavoriteResult {
  recipeId: string;
  isFavorited: boolean;
  favoritesCount: number;
  message: string;
}

export interface FavoriteStatusResult {
  recipeId: string;
  isFavorited: boolean;
}

export interface UserFavoriteRecipesInput {
  page?: number;
  limit?: number;
}

export interface UserFavoriteRecipeItem {
  id: string;
  title: string;
  description: string | null;
  thumbnailUrl: string | null;
  servings: number;
  cookingTime: number;
  averageRating: number;
  author: {
    id: string;
    nickname: string | null;
    fullName: string;
    avatarUrl: string | null;
  };
  category: {
    id: number;
    name: string;
    slug: string;
  };
  dietaryTags: Array<{
    id: number;
    name: string;
    slug: string;
  }>;
  stats: {
    ratingsCount?: number;
    commentsCount?: number;
    reviewsCount: number;
    cooksnapsCount: number;
    favoritesCount: number;
  };
  favoritedAt: Date;
}

export interface UserFavoriteRecipesResult {
  total: number;
  page: number;
  limit: number;
  totalPages: number;
  data: UserFavoriteRecipeItem[];
}

/*
 * query thả tim / lưu công thức yêu thích
 */
export async function toggleFavoriteRecipe(
  userId: string,
  recipeId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<ToggleFavoriteResult> {
  // kiểm tra công thức nấu ăn có tồn tại trong hệ thống hay không
  const recipe = await prismaClient.recipe.findUnique({
    where: { id: recipeId },
    select: { id: true, title: true, status: true, authorId: true },
  });

  if (!recipe) {
    throw new NotFoundError(
      'Công thức không tồn tại hoặc đã bị xóa.',
      ErrorCodes.RECIPE_NOT_FOUND,
    );
  }

  // kiểm tra xem người dùng đã thả tim công thức này trước đó chưa
  const existingFavorite = await prismaClient.favoriteRecipe.findUnique({
    where: {
      userId_recipeId: {
        userId,
        recipeId,
      },
    },
  });

  // SEC03: Không cho người khác thả tim mới vào công thức DRAFT / HIDDEN của tác giả khác
  if (
    !existingFavorite &&
    recipe.status &&
    recipe.status !== 'PUBLISHED' &&
    recipe.authorId !== userId
  ) {
    throw new NotFoundError(
      'Công thức không tồn tại hoặc đã bị xóa.',
      ErrorCodes.RECIPE_NOT_FOUND,
    );
  }

  if (existingFavorite) {
    // đã thả tim -> xóa bản ghi trong bảng favorite_recipes 
    await prismaClient.favoriteRecipe.delete({
      where: {
        userId_recipeId: {
          userId,
          recipeId,
        },
      },
    });

    const favoritesCount = await prismaClient.favoriteRecipe.count({
      where: { recipeId },
    });

    void syncRecipeFavoritesCount(recipeId, favoritesCount);

    return {
      recipeId,
      isFavorited: false,
      favoritesCount,
      message: 'Đã hủy lưu công thức khỏi danh sách yêu thích.',
    };
  } else {
    // chưa thả tim -> tạo mới bản ghi trong bảng favorite_recipes
    await prismaClient.favoriteRecipe.create({
      data: {
        userId,
        recipeId,
      },
    });

    const favoritesCount = await prismaClient.favoriteRecipe.count({
      where: { recipeId },
    });

    void syncRecipeFavoritesCount(recipeId, favoritesCount);

    return {
      recipeId,
      isFavorited: true,
      favoritesCount,
      message: 'Đã lưu công thức vào danh sách yêu thích.',
    };
  }
}

/**
 * kiểm tra trạng thái đã thích
 * phục vụ hiển thị icon trái tim trên giao diện chi tiết hoặc danh sách công thức
 */
export async function checkFavoriteStatus(
  userId: string,
  recipeId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<FavoriteStatusResult> {
  const favorite = await prismaClient.favoriteRecipe.findFirst({
    where: {
      userId,
      recipeId,
      recipe: {
        OR: [
          { status: 'PUBLISHED' },
          { authorId: userId },
        ],
      },
    },
  });

  return {
    recipeId,
    isFavorited: !!favorite,
  };
}

/**
 * lấy danh sách các công thức người dùng đã lưu yêu thích
 * SEC03: Chỉ trả về công thức công khai (PUBLISHED) hoặc công thức do chính người dùng đó sở hữu.
 * Không lộ bản nháp (DRAFT) hoặc bài bị ẩn (HIDDEN) của tác giả khác.
 */
export async function getUserFavoriteRecipes(
  userId: string,
  options: UserFavoriteRecipesInput = {},
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<UserFavoriteRecipesResult> {
  const page = Math.max(1, options.page || 1);
  const limit = Math.min(50, Math.max(1, options.limit || 10));
  const skip = (page - 1) * limit;

  const visibleFavoritesWhere = {
    userId,
    recipe: {
      OR: [
        { status: 'PUBLISHED' as const },
        { authorId: userId },
      ],
    },
  };

  const [total, favorites] = await Promise.all([
    prismaClient.favoriteRecipe.count({
      where: visibleFavoritesWhere,
    }),
    prismaClient.favoriteRecipe.findMany({
      where: visibleFavoritesWhere,
      skip,
      take: limit,
      orderBy: { createdAt: 'desc' },
      include: {
        recipe: {
          include: {
            author: {
              select: {
                id: true,
                nickname: true,
                fullName: true,
                avatarUrl: true,
              },
            },
            category: {
              select: {
                id: true,
                name: true,
                slug: true,
              },
            },
            dietaryTags: {
              include: {
                dietaryRegime: {
                  select: {
                    id: true,
                    name: true,
                    slug: true,
                  },
                },
              },
            },
            _count: {
              select: {
                ratings: true,
                comments: true,
                favoritedBy: true,
              },
            },
          },
        },
      },
    }),
  ]);

  return {
    total,
    page,
    limit,
    totalPages: Math.ceil(total / limit),
    data: favorites.map((fav) => ({
      id: fav.recipe.id,
      title: fav.recipe.title,
      description: fav.recipe.description,
      thumbnailUrl: fav.recipe.thumbnailUrl,
      servings: fav.recipe.servings,
      cookingTime: fav.recipe.cookingTime,
      averageRating: fav.recipe.averageRating,
      author: fav.recipe.author,
      category: fav.recipe.category,
      dietaryTags: fav.recipe.dietaryTags.map((dt) => dt.dietaryRegime),
      stats: {
        ratingsCount: fav.recipe._count.ratings,
        commentsCount: fav.recipe._count.comments,
        reviewsCount: fav.recipe._count.ratings,
        cooksnapsCount: fav.recipe._count.comments,
        favoritesCount: fav.recipe._count.favoritedBy,
      },
      favoritedAt: fav.createdAt,
    })),
  };
}
