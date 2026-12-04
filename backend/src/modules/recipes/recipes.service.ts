import { Prisma, PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import { BadRequestError, NotFoundError, ForbiddenError, ErrorCodes } from '../../common/errors';
import { deleteImageByUrl } from '../../common/services/storage.service';

export * from './recipe.transaction';
export * from './recipe.favorite';
export * from './recipe.filter';

export interface GetRecipesOptions {
  currentUserId?: string;
  currentUserRole?: string;
  authorId?: string;
  status?: string;
  page?: number;
  limit?: number;
  useDefaultFilter?: boolean | string;
  q?: string;
  search?: string;
  categoryId?: number;
  categorySlug?: string;
  dietaryRegimeIds?: number[];
  excludedIngredientIds?: number[];
  maxCookingTime?: number;
  minRating?: number;
  excludeAllergies?: boolean;
  sortBy?: 'newest' | 'rating' | 'cooking_time' | 'cookingTime' | string;
}

/**
 * Lấy danh sách công thức với phân trang, lọc nâng cao và bộ lọc mặc định cá nhân
 */
export async function getRecipesList(
  options: GetRecipesOptions,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const currentUserId = options.currentUserId;
  const page = Math.max(1, options.page || 1);
  const limit = Math.min(50, Math.max(1, options.limit || 10));
  const skip = (page - 1) * limit;

  // Lấy bộ lọc mặc định của user (nếu đã đăng nhập & không tắt bằng useDefaultFilter=false)
  const shouldApplyDefault =
    Boolean(currentUserId) && String(options.useDefaultFilter) !== 'false';

  const defaultFilter = shouldApplyDefault
    ? await db.savedFilter.findFirst({
        where: { userId: currentUserId!, isDefault: true },
      })
    : null;

  // Hợp nhất tham số URL (ưu tiên hơn) với bộ lọc mặc định
  const searchKeyword = String(options.q ?? options.search ?? '').trim();

  const queryCategoryId =
    options.categoryId !== undefined
      ? Number(options.categoryId)
      : defaultFilter?.categoryId ?? undefined;

  const categorySlug = options.categorySlug
    ? String(options.categorySlug).trim()
    : undefined;

  let dietaryRegimeIds: number[] =
    options.dietaryRegimeIds ??
    defaultFilter?.dietaryRegimeIds ??
    defaultFilter?.dietaryIds ??
    [];

  const excludedIngredientIds: number[] =
    options.excludedIngredientIds ?? defaultFilter?.excludedIngredientIds ?? [];

  const maxCookingTime =
    options.maxCookingTime !== undefined
      ? Number(options.maxCookingTime)
      : defaultFilter?.maxCookingTime ?? undefined;

  const minRating =
    options.minRating !== undefined
      ? Number(options.minRating)
      : defaultFilter?.minRating ?? undefined;

  const excludeAllergies =
    options.excludeAllergies !== undefined
      ? Boolean(options.excludeAllergies)
      : defaultFilter?.excludeAllergies ?? false;

  const sortBy = String(
    options.sortBy ?? defaultFilter?.sortBy ?? 'newest',
  );

  // Xây dựng điều kiện WHERE
  const where: Prisma.RecipeWhereInput = {};

  if (options.authorId) {
    where.authorId = options.authorId;
  }

  const isOwnRecipes = Boolean(
    options.authorId && currentUserId && options.authorId === currentUserId,
  );
  const isAdmin = options.currentUserRole === 'ADMIN';
  const requestedStatus = options.status ? String(options.status).trim().toUpperCase() : undefined;

  if (requestedStatus && (isOwnRecipes || isAdmin)) {
    if (
      requestedStatus !== 'ALL' &&
      ['DRAFT', 'PUBLISHED', 'HIDDEN'].includes(requestedStatus)
    ) {
      where.status = requestedStatus as any;
    }
  } else {
    where.status = 'PUBLISHED';
  }

  if (searchKeyword) {
    where.OR = [
      { title: { contains: searchKeyword, mode: 'insensitive' } },
      { description: { contains: searchKeyword, mode: 'insensitive' } },
      {
        ingredients: {
          some: {
            ingredient: {
              name: { contains: searchKeyword, mode: 'insensitive' },
            },
          },
        },
      },
    ];
  }

  if (queryCategoryId && !Number.isNaN(queryCategoryId)) {
    where.categoryId = queryCategoryId;
  } else if (categorySlug) {
    where.category = { slug: categorySlug };
  }

  if (dietaryRegimeIds.length > 0) {
    where.dietaryTags = {
      some: {
        dietaryRegimeId: { in: dietaryRegimeIds },
      },
    };
  }

  if (maxCookingTime && !Number.isNaN(maxCookingTime) && maxCookingTime > 0) {
    where.cookingTime = { lte: maxCookingTime };
  }

  if (minRating !== undefined && !Number.isNaN(minRating) && minRating > 0) {
    where.averageRating = { gte: minRating };
  }

  // Loại trừ món chứa nguyên liệu user bị dị ứng hoặc nằm trong excludedIngredientIds
  let allergyIds: number[] = [];
  if (excludeAllergies && currentUserId) {
    const allergies = await db.userAllergy.findMany({
      where: { userId: currentUserId },
      select: { ingredientId: true },
    });
    allergyIds = allergies.map((a: any) => a.ingredientId);
  }

  const allExcludedIds = Array.from(new Set([...allergyIds, ...excludedIngredientIds]));
  if (allExcludedIds.length > 0) {
    where.ingredients = {
      none: {
        ingredientId: { in: allExcludedIds },
      },
    };
  }

  // Sắp xếp
  let orderBy: Prisma.RecipeOrderByWithRelationInput = { updatedAt: 'desc' };
  if (sortBy === 'oldest') {
    orderBy = { updatedAt: 'asc' };
  } else if (sortBy === 'newest') {
    orderBy = { updatedAt: 'desc' };
  } else if (sortBy === 'rating') {
    orderBy = { averageRating: 'desc' };
  } else if (sortBy === 'cooking_time' || sortBy === 'cookingTime') {
    orderBy = { cookingTime: 'asc' };
  }

  // Query song song danh sách + tổng số bản ghi
  const [recipes, total] = await Promise.all([
    db.recipe.findMany({
      where,
      orderBy,
      skip,
      take: limit,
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
            iconUrl: true,
          },
        },
        dietaryTags: {
          include: {
            dietaryRegime: {
              select: { id: true, name: true, slug: true },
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
    }),
    db.recipe.count({ where }),
  ]);

  // Check trạng thái yêu thích hàng loạt cho user đang đăng nhập
  let favoritedSet = new Set<string>();
  if (currentUserId && recipes.length > 0) {
    const favs = await db.favoriteRecipe.findMany({
      where: {
        userId: currentUserId,
        recipeId: { in: recipes.map((r: any) => r.id) },
      },
      select: { recipeId: true },
    });
    favoritedSet = new Set(favs.map((f: any) => f.recipeId));
  }

  const totalPages = Math.ceil(total / limit);

  return {
    items: recipes.map((r: any) => ({
      id: r.id,
      title: r.title,
      description: r.description,
      thumbnailUrl: r.thumbnailUrl,
      servings: r.servings,
      cookingTime: r.cookingTime,
      averageRating: r.averageRating,
      isFavorited: favoritedSet.has(r.id),
      author: r.author,
      category: r.category,
      dietaryTags: r.dietaryTags.map((t: any) => t.dietaryRegime),
      stats: {
        ratingsCount: r._count.ratings,
        commentsCount: r._count.comments,
        reviewsCount: r._count.ratings,
        cooksnapsCount: r._count.comments,
        favoritesCount: r._count.favoritedBy,
      },
      status: r.status,
      createdAt: r.createdAt,
      updatedAt: r.updatedAt,
    })),
    pagination: {
      page,
      limit,
      total,
      totalPages,
      hasNextPage: page < totalPages,
      hasPrevPage: page > 1,
    },
    appliedDefaultFilter: defaultFilter
      ? {
          id: defaultFilter.id,
          name: defaultFilter.name,
        }
      : null,
  };
}

/**
 * Lấy chi tiết công thức nấu ăn kèm kiểm tra trạng thái thả tim
 */
export async function getRecipeDetail(
  recipeId: string,
  currentUserId?: string,
  currentUserRole?: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const recipe = await db.recipe.findUnique({
    where: { id: recipeId },
    include: {
      author: {
        select: {
          id: true,
          nickname: true,
          fullName: true,
          avatarUrl: true,
          bio: true,
        },
      },
      category: {
        select: {
          id: true,
          name: true,
          slug: true,
          iconUrl: true,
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
      ingredients: {
        include: {
          ingredient: {
            select: {
              id: true,
              name: true,
              standardUnit: true,
              imageUrl: true,
            },
          },
        },
      },
      steps: {
        orderBy: {
          stepNumber: 'asc',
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
  });

  if (!recipe) {
    throw new NotFoundError(
      'Công thức nấu ăn không tồn tại hoặc đã bị xóa.',
      ErrorCodes.RECIPE_NOT_FOUND,
    );
  }

  if (
    recipe.status &&
    recipe.status !== 'PUBLISHED' &&
    recipe.authorId !== currentUserId &&
    currentUserRole !== 'ADMIN'
  ) {
    throw new NotFoundError(
      'Công thức nấu ăn không tồn tại hoặc đã bị xóa.',
      ErrorCodes.RECIPE_NOT_FOUND,
    );
  }

  let isFavorited = false;
  if (currentUserId) {
    const fav = await db.favoriteRecipe.findUnique({
      where: {
        userId_recipeId: {
          userId: currentUserId,
          recipeId,
        },
      },
    });
    isFavorited = Boolean(fav);
  }

  return {
    id: recipe.id,
    title: recipe.title,
    description: recipe.description,
    thumbnailUrl: recipe.thumbnailUrl,
    servings: recipe.servings,
    cookingTime: recipe.cookingTime,
    averageRating: recipe.averageRating,
    status: recipe.status,
    isFavorited,
    stats: {
      ratingsCount: recipe._count.ratings,
      commentsCount: recipe._count.comments,
      reviewsCount: recipe._count.ratings,
      cooksnapsCount: recipe._count.comments,
      favoritesCount: recipe._count.favoritedBy,
    },
    author: recipe.author,
    category: recipe.category,
    dietaryTags: recipe.dietaryTags.map((t: any) => t.dietaryRegime),
    ingredients: recipe.ingredients.map((ri: any) => ({
      id: ri.id,
      ingredientId: ri.ingredient.id,
      name: ri.ingredient.name,
      quantity: ri.quantity,
      unit: ri.ingredient.standardUnit,
      note: ri.note,
      imageUrl: ri.ingredient.imageUrl,
    })),
    steps: recipe.steps.map((s: any) => ({
      id: s.id,
      stepNumber: s.stepNumber,
      instruction: s.instruction,
      imageUrl: s.imageUrl,
      timerSeconds: s.timerSeconds,
    })),
    createdAt: recipe.createdAt,
    updatedAt: recipe.updatedAt,
  };
}

/**
 * Xóa công thức nấu ăn, các quan hệ liên quan và dọn dẹp ảnh thumbnail
 */
export async function deleteRecipeService(
  recipeId: string,
  userId: string,
  userRole?: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const recipe = await db.recipe.findUnique({
    where: { id: recipeId },
    include: {
      steps: { select: { imageUrl: true } },
      comments: { select: { imageUrls: true } },
    },
  });

  if (!recipe) {
    throw new NotFoundError(
      'Không tìm thấy công thức cần xóa.',
      ErrorCodes.RECIPE_NOT_FOUND,
    );
  }

  if (recipe.authorId !== userId && userRole !== 'ADMIN') {
    throw new ForbiddenError(
      'Bạn không có quyền xóa công thức này.',
      ErrorCodes.NOT_RECIPE_OWNER,
    );
  }

  await db.$transaction(async (tx: any) => {
    await tx.recipeStep.deleteMany({ where: { recipeId } });
    await tx.recipeIngredient.deleteMany({ where: { recipeId } });
    await tx.recipeDietaryTag.deleteMany({ where: { recipeId } });
    await tx.favoriteRecipe.deleteMany({ where: { recipeId } });
    await tx.recipeRating.deleteMany({ where: { recipeId } });
    await tx.recipeComment.deleteMany({ where: { recipeId } });
    await tx.shoppingListRecipeSource.deleteMany({ where: { recipeId } });
    await tx.recipe.delete({ where: { id: recipeId } });
  });

  if (recipe.thumbnailUrl) {
    void deleteImageByUrl(recipe.thumbnailUrl);
  }
  if (Array.isArray(recipe.steps)) {
    for (const step of recipe.steps) {
      if (step?.imageUrl) {
        void deleteImageByUrl(step.imageUrl);
      }
    }
  }
  if (Array.isArray(recipe.comments)) {
    for (const comment of recipe.comments) {
      if (Array.isArray(comment?.imageUrls)) {
        for (const url of comment.imageUrls) {
          void deleteImageByUrl(url);
        }
      }
    }
  }

  return { id: recipeId };
}

/**
 * Cập nhật trạng thái công thức (DRAFT, PUBLISHED, HIDDEN)
 * - Tác giả chỉ được chuyển đổi qua lại giữa DRAFT <-> PUBLISHED
 * - Công thức đã bị ADMIN ẩn (HIDDEN) thì chỉ ADMIN mới có quyền sửa hoặc mở lại
 */
export async function updateRecipeStatusService(
  recipeId: string,
  status: 'DRAFT' | 'PUBLISHED' | 'HIDDEN',
  userId?: string,
  userRole?: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  if (!['DRAFT', 'PUBLISHED', 'HIDDEN'].includes(status)) {
    throw new BadRequestError(
      'Trạng thái công thức không hợp lệ (chỉ chấp nhận PUBLISHED, DRAFT hoặc HIDDEN cho quản trị viên).',
      ErrorCodes.VALIDATION_ERROR,
    );
  }
  const db: any = prismaClient;
  const recipe = await db.recipe.findUnique({ where: { id: recipeId } });
  if (!recipe) {
    throw new NotFoundError('Không tìm thấy công thức.', ErrorCodes.RECIPE_NOT_FOUND);
  }
  const isAdmin = userRole === 'ADMIN';
  if (userId && recipe.authorId !== userId && !isAdmin) {
    throw new ForbiddenError('Bạn không có quyền thay đổi trạng thái công thức này.', ErrorCodes.FORBIDDEN_RESOURCE);
  }
  if (recipe.status === 'HIDDEN' && !isAdmin) {
    throw new ForbiddenError(
      'Công thức này đã bị quản trị viên ẩn, bạn không thể tự công khai hoặc thay đổi trạng thái.',
      ErrorCodes.FORBIDDEN_RESOURCE,
    );
  }
  if (status === 'HIDDEN' && !isAdmin) {
    throw new ForbiddenError(
      'Chỉ quản trị viên mới có quyền ẩn công thức. Vui lòng dùng trạng thái DRAFT để lưu nháp.',
      ErrorCodes.FORBIDDEN_RESOURCE,
    );
  }
  if (
    status === 'PUBLISHED' &&
    recipe.thumbnailUrl !== undefined &&
    (!recipe.thumbnailUrl || !recipe.thumbnailUrl.trim())
  ) {
    throw new BadRequestError(
      'Công thức phải có ảnh bìa trước khi đăng công khai.',
      ErrorCodes.INVALID_INPUT,
    );
  }
  return db.recipe.update({
    where: { id: recipeId },
    data: { status },
  });
}
