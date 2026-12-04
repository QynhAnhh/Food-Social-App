import { Prisma, PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import {
  BadRequestError,
  NotFoundError,
  ForbiddenError,
  ConflictError,
  ErrorCodes,
} from '../../common/errors';
import { notifyUser } from '../notifications/notifications.service';
import { syncRecipeLiveStats } from '../../common/services/realtime.service';
import {
  deleteImageByUrl,
  isOwnedUploadUrl,
} from '../../common/services/storage.service';

/**
 * Chỉ xóa ảnh trên Cloudinary nếu URL thuộc hệ thống lưu trữ của ứng dụng
 * và không còn được tham chiếu ở công thức, bước nấu, ảnh đại diện hoặc bình luận khác.
 */
export async function deleteUnusedOwnedImage(
  url?: string | null,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<boolean> {
  if (!url || !isOwnedUploadUrl(url)) {
    return false;
  }

  const db: any = prismaClient;
  const [recipeRef, stepRef, userRef, commentRef] = await Promise.all([
    typeof db.recipe?.findFirst === 'function'
      ? db.recipe.findFirst({ where: { thumbnailUrl: url }, select: { id: true } })
      : null,
    typeof db.recipeStep?.findFirst === 'function'
      ? db.recipeStep.findFirst({ where: { imageUrl: url }, select: { id: true } })
      : null,
    typeof db.user?.findFirst === 'function'
      ? db.user.findFirst({ where: { avatarUrl: url }, select: { id: true } })
      : null,
    typeof db.recipeComment?.findFirst === 'function'
      ? db.recipeComment.findFirst({ where: { imageUrls: { has: url } }, select: { id: true } })
      : null,
  ]);

  if (recipeRef || stepRef || userRef || commentRef) {
    return false;
  }

  return deleteImageByUrl(url);
}

/**
 * Tính toán lại số sao trung bình và số lượt đánh giá của công thức sau khi có rating mới, sửa hoặc xóa
 */
export const recalculateRecipeRating = async (
  tx: Prisma.TransactionClient,
  recipeId: string,
): Promise<{ averageRating: number; ratingCount: number }> => {
  const agg = await tx.recipeRating.aggregate({
    where: { recipeId },
    _avg: { rating: true },
    _count: { id: true },
  });

  const averageRating = agg._avg.rating ? Number(agg._avg.rating.toFixed(2)) : 0;
  const ratingCount = agg._count.id || 0;

  await tx.recipe.update({
    where: { id: recipeId },
    data: { averageRating, ratingCount },
  });

  return { averageRating, ratingCount };
};

// ==================== NEWS FEED ====================

export interface GetNewsFeedOptions {
  page?: number;
  limit?: number;
  scope?: string;
}

export async function getNewsFeedService(
  currentUserId: string,
  options: GetNewsFeedOptions = {},
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const page = Math.max(1, options.page || 1);
  const limit = Math.min(50, Math.max(1, options.limit || 10));
  const skip = (page - 1) * limit;
  const scope = String(options.scope || 'following').toLowerCase();

  const followingList = await db.follow.findMany({
    where: { followerId: currentUserId },
    select: { followingId: true },
  });

  const followingIds = followingList.map((f: any) => f.followingId);
  const isFollowingEmpty = followingIds.length === 0;

  if (scope === 'following' && isFollowingEmpty) {
    return {
      isFollowingEmpty: true,
      scope,
      items: [],
      pagination: {
        page,
        limit,
        total: 0,
        totalPages: 0,
        hasNextPage: false,
        hasPrevPage: false,
      },
    };
  }

  const where: Prisma.RecipeWhereInput = {
    status: 'PUBLISHED',
    ...(scope === 'following' ? { authorId: { in: followingIds } } : {}),
  };

  const [recipes, total] = await Promise.all([
    db.recipe.findMany({
      where,
      orderBy: { createdAt: 'desc' },
      skip,
      take: limit,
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
              select: { id: true, name: true, slug: true },
            },
          },
        },
        comments: {
          where: { imageUrls: { isEmpty: false } },
          take: 1,
          orderBy: { createdAt: 'desc' },
          select: {
            id: true,
            imageUrls: true,
            content: true,
            user: {
              select: { id: true, nickname: true, fullName: true, avatarUrl: true },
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

  let favoritedSet = new Set<string>();
  if (recipes.length > 0) {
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
    isFollowingEmpty,
    scope,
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
        ratingsCount: r._count?.ratings ?? 0,
        commentsCount: r._count?.comments ?? 0,
        reviewsCount: r._count?.ratings ?? 0,
        cooksnapsCount: r._count?.comments ?? 0,
        favoritesCount: r._count?.favoritedBy ?? 0,
      },
      latestComment: r.comments?.[0] ?? null,
      createdAt: r.createdAt,
    })),
    pagination: {
      page,
      limit,
      total,
      totalPages,
      hasNextPage: page < totalPages,
      hasPrevPage: page > 1,
    },
  };
}

// ==================== FOLLOW ====================

export async function followUserService(
  followerId: string,
  followingId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  if (followerId === followingId) {
    throw new BadRequestError('Bạn không thể tự theo dõi chính mình.', ErrorCodes.CANNOT_FOLLOW_SELF);
  }

  const targetUser = await db.user.findUnique({
    where: { id: followingId },
    select: { id: true, fullName: true, nickname: true },
  });

  if (!targetUser) {
    throw new NotFoundError('Người dùng không tồn tại.', ErrorCodes.USER_NOT_FOUND);
  }

  const existing = await db.follow.findUnique({
    where: {
      followerId_followingId: { followerId, followingId },
    },
  });

  if (existing) {
    throw new ConflictError('Bạn đã theo dõi người dùng này rồi.', ErrorCodes.ALREADY_FOLLOWING);
  }

  await db.follow.create({
    data: { followerId, followingId },
  });

  const actor = await db.user.findUnique({
    where: { id: followerId },
    select: { fullName: true, nickname: true },
  });

  const actorName = actor?.nickname || actor?.fullName || 'Một người dùng';

  void notifyUser({
    recipientId: followingId,
    actorId: followerId,
    type: 'NEW_FOLLOWER',
    referenceId: followerId,
    title: 'Người theo dõi mới',
    body: `${actorName} vừa bắt đầu theo dõi bạn.`,
    data: { followerId },
  });

  return { followerId, followingId, isFollowing: true };
}

export async function unfollowUserService(
  followerId: string,
  followingId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const existing = await db.follow.findUnique({
    where: {
      followerId_followingId: { followerId, followingId },
    },
  });

  if (!existing) {
    throw new NotFoundError('Bạn chưa theo dõi người dùng này.', ErrorCodes.NOT_FOLLOWING);
  }

  await db.follow.delete({
    where: {
      followerId_followingId: { followerId, followingId },
    },
  });

  return { followerId, followingId, isFollowing: false };
}

export async function getFollowersService(
  userId: string,
  options: { page?: number; limit?: number } = {},
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const page = Math.max(1, options.page || 1);
  const limit = Math.min(50, Math.max(1, options.limit || 20));
  const skip = (page - 1) * limit;

  const [rows, total] = await Promise.all([
    db.follow.findMany({
      where: { followingId: userId },
      include: {
        follower: {
          select: { id: true, nickname: true, fullName: true, avatarUrl: true, bio: true },
        },
      },
      orderBy: { createdAt: 'desc' },
      skip,
      take: limit,
    }),
    db.follow.count({ where: { followingId: userId } }),
  ]);

  return {
    items: rows.map((r: any) => ({
      ...r.follower,
      followedAt: r.createdAt,
    })),
    pagination: { page, limit, total, totalPages: Math.ceil(total / limit) },
  };
}

export async function getFollowingService(
  userId: string,
  options: { page?: number; limit?: number } = {},
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const page = Math.max(1, options.page || 1);
  const limit = Math.min(50, Math.max(1, options.limit || 20));
  const skip = (page - 1) * limit;

  const [rows, total] = await Promise.all([
    db.follow.findMany({
      where: { followerId: userId },
      include: {
        following: {
          select: { id: true, nickname: true, fullName: true, avatarUrl: true, bio: true },
        },
      },
      orderBy: { createdAt: 'desc' },
      skip,
      take: limit,
    }),
    db.follow.count({ where: { followerId: userId } }),
  ]);

  return {
    items: rows.map((r: any) => ({
      ...r.following,
      followedAt: r.createdAt,
    })),
    pagination: { page, limit, total, totalPages: Math.ceil(total / limit) },
  };
}

// ==================== REVIEWS ====================

// ==================== RATINGS (ĐÁNH GIÁ SAO) ====================

/**
 * Đánh giá hoặc cập nhật số sao (1-5) cho công thức (mỗi người dùng 1 đánh giá, có thể chỉnh sửa)
 */
export async function upsertRecipeRatingService(
  userId: string,
  recipeId: string,
  rating: number,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  if (!Number.isInteger(rating) || rating < 1 || rating > 5) {
    throw new BadRequestError('Số sao đánh giá phải là số nguyên từ 1 đến 5.', ErrorCodes.INVALID_INPUT);
  }

  const recipe = await db.recipe.findUnique({
    where: { id: recipeId },
    select: { id: true, title: true, authorId: true, status: true },
  });

  if (!recipe || recipe.status !== 'PUBLISHED') {
    throw new NotFoundError('Công thức không tồn tại.', ErrorCodes.RECIPE_NOT_FOUND);
  }

  if (recipe.authorId === userId) {
    throw new BadRequestError(
      'Bạn không thể tự đánh giá công thức của chính mình.',
      ErrorCodes.INVALID_INPUT,
    );
  }

  const { savedRating, averageRating, ratingCount } = await db.$transaction(async (tx: any) => {
    const r = await tx.recipeRating.upsert({
      where: {
        recipeId_userId: { recipeId, userId },
      },
      create: {
        recipeId,
        userId,
        rating,
      },
      update: {
        rating,
      },
      include: {
        user: {
          select: { id: true, nickname: true, fullName: true, avatarUrl: true },
        },
      },
    });

    const stats = await recalculateRecipeRating(tx, recipeId);
    return { savedRating: r, averageRating: stats.averageRating, ratingCount: stats.ratingCount };
  });

  // Gửi thông báo cho tác giả công thức nếu người đánh giá không phải tác giả
  if (recipe.authorId !== userId) {
    const actorName = savedRating.user.nickname || savedRating.user.fullName;
    void notifyUser({
      recipientId: recipe.authorId,
      actorId: userId,
      type: 'NEW_RATING',
      referenceId: recipeId,
      title: 'Đánh giá sao mới cho công thức!',
      body: `${actorName} vừa đánh giá ${rating}⭐ cho món "${recipe.title}".`,
      data: { recipeId, ratingId: savedRating.id },
    });
  }

  void syncRecipeLiveStats(recipeId, { averageRating, ratingsCount: ratingCount });

  return { rating: savedRating, averageRating, ratingCount };
}

/**
 * Lấy đánh giá sao của chính người dùng hiện tại đối với công thức
 */
export async function getUserRecipeRatingService(
  userId: string,
  recipeId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const userRating = await db.recipeRating.findUnique({
    where: {
      recipeId_userId: { recipeId, userId },
    },
  });

  return userRating;
}

/**
 * Xóa đánh giá sao của người dùng
 */
export async function deleteRecipeRatingService(
  userId: string,
  recipeId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const existing = await db.recipeRating.findUnique({
    where: {
      recipeId_userId: { recipeId, userId },
    },
  });

  if (!existing) {
    throw new NotFoundError('Bạn chưa đánh giá công thức này.', ErrorCodes.INVALID_INPUT);
  }

  const { averageRating, ratingCount } = await db.$transaction(async (tx: any) => {
    await tx.recipeRating.delete({
      where: { id: existing.id },
    });
    return recalculateRecipeRating(tx, recipeId);
  });

  void syncRecipeLiveStats(recipeId, { averageRating, ratingsCount: ratingCount });

  return { averageRating, ratingCount };
}

// ==================== COMMENTS (BÌNH LUẬN ĐA PHƯƠNG TIỆN) ====================

export interface GetRecipeCommentsOptions {
  page?: number;
  limit?: number;
  hasImage?: boolean;
  requesterId?: string;
  requesterRole?: string;
}

/**
 * Lấy danh sách bình luận của công thức (hỗ trợ lọc bình luận có ảnh chụp món ăn)
 */
export async function getRecipeCommentsService(
  recipeId: string,
  options: GetRecipeCommentsOptions = {},
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const recipe = await db.recipe.findUnique({
    where: { id: recipeId },
    select: { id: true, authorId: true, status: true },
  });

  if (
    !recipe ||
    (recipe.status !== 'PUBLISHED' &&
      recipe.authorId !== options.requesterId &&
      options.requesterRole !== 'ADMIN')
  ) {
    throw new NotFoundError('Công thức không tồn tại.', ErrorCodes.RECIPE_NOT_FOUND);
  }

  const page = Math.max(1, options.page || 1);
  const limit = Math.min(50, Math.max(1, options.limit || 15));
  const skip = (page - 1) * limit;

  const where: any = { recipeId };
  if (options.hasImage) {
    where.imageUrls = { isEmpty: false };
  }

  const [comments, total] = await Promise.all([
    db.recipeComment.findMany({
      where,
      orderBy: { createdAt: 'desc' },
      skip,
      take: limit,
      include: {
        user: {
          select: { id: true, nickname: true, fullName: true, avatarUrl: true },
        },
      },
    }),
    db.recipeComment.count({ where }),
  ]);

  const totalPages = Math.ceil(total / limit);

  return {
    items: comments,
    pagination: {
      page,
      limit,
      total,
      totalPages,
      hasNextPage: page < totalPages,
      hasPrevPage: page > 1,
    },
  };
}

/**
 * Tạo bình luận mới cho công thức (cho phép chữ, tối đa 3 ảnh, hoặc cả hai; không giới hạn số lần)
 */
export async function createRecipeCommentService(
  userId: string,
  recipeId: string,
  data: { content?: string | null; imageUrls?: string[] },
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const { content, imageUrls = [] } = data;

  const trimmedContent = content?.trim() || null;
  const normalizedUrls = imageUrls.map((u) => u.trim()).filter(Boolean);

  if (normalizedUrls.length > 3) {
    throw new BadRequestError(
      'Mỗi bình luận chỉ được đính kèm tối đa 3 hình ảnh.',
      ErrorCodes.VALIDATION_ERROR,
    );
  }

  if (!trimmedContent && normalizedUrls.length === 0) {
    throw new BadRequestError('Bình luận phải có nội dung chữ hoặc hình ảnh.');
  }

  if (normalizedUrls.some((url) => !isOwnedUploadUrl(url))) {
    throw new BadRequestError(
      'URL hình ảnh không hợp lệ hoặc không thuộc hệ thống lưu trữ của ứng dụng.',
      ErrorCodes.INVALID_INPUT,
    );
  }

  const recipe = await db.recipe.findUnique({
    where: { id: recipeId },
    select: { id: true, title: true, authorId: true, status: true },
  });

  if (!recipe || recipe.status !== 'PUBLISHED') {
    throw new NotFoundError('Công thức không tồn tại.', ErrorCodes.RECIPE_NOT_FOUND);
  }

  const comment = await db.recipeComment.create({
    data: {
      recipeId,
      userId,
      content: trimmedContent,
      imageUrls: normalizedUrls,
    },
    include: {
      user: {
        select: { id: true, nickname: true, fullName: true, avatarUrl: true },
      },
    },
  });

  // Gửi thông báo cho tác giả công thức nếu người bình luận không phải tác giả
  if (recipe.authorId !== userId) {
    const actorName = comment.user.nickname || comment.user.fullName;
    void notifyUser({
      recipientId: recipe.authorId,
      actorId: userId,
      type: 'NEW_COMMENT',
      referenceId: recipeId,
      title: 'Bình luận mới trong công thức của bạn',
      body: `${actorName} vừa bình luận về món "${recipe.title}".`,
      data: { recipeId, commentId: comment.id },
    });
  }

  void (async () => {
    try {
      const commentsCount = await db.recipeComment.count({ where: { recipeId } });
      await syncRecipeLiveStats(recipeId, { commentsCount });
    } catch (err) {
      console.warn('[RealtimeDB] sync comment count failed:', err);
    }
  })();

  return comment;
}

/**
 * Cập nhật bình luận (Chỉ người đăng bình luận mới có quyền chỉnh sửa)
 */
export async function updateRecipeCommentService(
  userId: string,
  commentId: string,
  data: { content?: string | null; imageUrls?: string[] },
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const existing = await db.recipeComment.findUnique({
    where: { id: commentId },
  });

  if (!existing) {
    throw new NotFoundError('Bình luận không tồn tại hoặc đã bị xóa.', ErrorCodes.INVALID_INPUT);
  }

  if (existing.userId !== userId) {
    throw new ForbiddenError('Bạn không có quyền chỉnh sửa bình luận này.', ErrorCodes.FORBIDDEN_RESOURCE);
  }

  const nextContent =
    data.content !== undefined ? data.content?.trim() || null : existing.content;
  const previousUrls: string[] = Array.isArray(existing.imageUrls) ? existing.imageUrls : [];
  const nextImageUrls =
    data.imageUrls !== undefined
      ? data.imageUrls.map((u) => u.trim()).filter(Boolean)
      : previousUrls;

  if (nextImageUrls.length > 3) {
    throw new BadRequestError(
      'Mỗi bình luận chỉ được đính kèm tối đa 3 hình ảnh.',
      ErrorCodes.VALIDATION_ERROR,
    );
  }

  if (data.imageUrls !== undefined && nextImageUrls.some((url) => !isOwnedUploadUrl(url))) {
    throw new BadRequestError(
      'URL hình ảnh không hợp lệ hoặc không thuộc hệ thống lưu trữ của ứng dụng.',
      ErrorCodes.INVALID_INPUT,
    );
  }

  if (!nextContent && nextImageUrls.length === 0) {
    throw new BadRequestError(
      'Bình luận phải có nội dung chữ hoặc hình ảnh.',
      ErrorCodes.INVALID_INPUT,
    );
  }

  const updated = await db.recipeComment.update({
    where: { id: commentId },
    data: {
      content: nextContent,
      imageUrls: nextImageUrls,
    },
    include: {
      user: {
        select: { id: true, nickname: true, fullName: true, avatarUrl: true },
      },
    },
  });

  if (data.imageUrls !== undefined) {
    const removedUrls = previousUrls.filter((url) => !nextImageUrls.includes(url));
    for (const url of removedUrls) {
      void deleteUnusedOwnedImage(url, db);
    }
  }

  return updated;
}

/**
 * Xóa bình luận (Người đăng, tác giả công thức hoặc Admin đều có quyền xóa)
 */
export async function deleteRecipeCommentService(
  userId: string,
  userRole: string,
  commentId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const existing = await db.recipeComment.findUnique({
    where: { id: commentId },
    include: { recipe: { select: { id: true, authorId: true } } },
  });

  if (!existing) {
    throw new NotFoundError('Bình luận không tồn tại hoặc đã bị xóa.', ErrorCodes.INVALID_INPUT);
  }

  const canDelete =
    existing.userId === userId ||
    existing.recipe.authorId === userId ||
    userRole === 'ADMIN';

  if (!canDelete) {
    throw new ForbiddenError('Bạn không có quyền xóa bình luận này.', ErrorCodes.FORBIDDEN_RESOURCE);
  }

  await db.recipeComment.delete({ where: { id: commentId } });

  // Khi Admin xóa bình luận, xóa luôn lượt chấm sao của người đó cho món ăn này và tính lại số sao
  let ratingUpdate: { averageRating: number; ratingsCount: number } | null = null;
  if (userRole === 'ADMIN' && existing.userId && existing.recipeId && db.recipeRating?.deleteMany) {
    await db.recipeRating.deleteMany({
      where: { userId: existing.userId, recipeId: existing.recipeId },
    });
    const stats = await recalculateRecipeRating(db, existing.recipeId);
    ratingUpdate = { averageRating: stats.averageRating, ratingsCount: stats.ratingCount };
  }

  const imageUrls: string[] = Array.isArray(existing.imageUrls) ? existing.imageUrls : [];
  for (const url of imageUrls) {
    void deleteUnusedOwnedImage(url, db);
  }

  void (async () => {
    try {
      const commentsCount = await db.recipeComment.count({ where: { recipeId: existing.recipeId } });
      await syncRecipeLiveStats(existing.recipeId, {
        commentsCount,
        ...(ratingUpdate ?? {}),
      });
    } catch (err) {
      console.warn('[RealtimeDB] sync comment count on delete failed:', err);
    }
  })();

  return { message: 'Đã xóa bình luận thành công.' };
}
