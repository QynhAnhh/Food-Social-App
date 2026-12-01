import { Response } from 'express';
import multer from 'multer';
import { z } from 'zod';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ErrorCodes } from '../../common/errors';
import { BadRequestError } from '../../common/errors/app-error';
import { uploadImage, isStorageConfigured } from '../../common/services/storage.service';
import * as socialService from './social.service';

export const commentUpload = multer({
  storage: multer.memoryStorage(),
  limits: { fileSize: 5 * 1024 * 1024 }, // 5MB
  fileFilter: (_req, file, cb) => {
    if (file.mimetype.startsWith('image/')) {
      cb(null, true);
    } else {
      cb(new BadRequestError('Chỉ cho phép tải lên tệp hình ảnh cho bình luận.', ErrorCodes.INVALID_FILE_TYPE));
    }
  },
});

const ratingSchema = z.object({
  rating: z
    .number()
    .int('Số sao phải là số nguyên')
    .min(1, 'Đánh giá tối thiểu 1 sao')
    .max(5, 'Đánh giá tối đa 5 sao'),
});

// ==================== NEWS FEED ====================

// GET /api/v1/social/feed (hoặc /api/v1/social/news-feed)
export const getNewsFeed = async (req: AuthRequest, res: Response) => {
  const currentUserId = req.user?.id;
  if (!currentUserId) {
    return res.status(401).json({
      success: false,
      errorCode: ErrorCodes.AUTH_TOKEN_MISSING,
      message: 'Vui lòng đăng nhập để xem bảng tin News Feed.',
    });
  }

  const page = Math.max(1, parseInt(String(req.query.page || '1'), 10) || 1);
  const limit = Math.min(50, Math.max(1, parseInt(String(req.query.limit || '10'), 10) || 10));
  const scope = String(req.query.scope || 'following').toLowerCase();

  const data = await socialService.getNewsFeedService(currentUserId, { page, limit, scope });

  return res.status(200).json({
    success: true,
    message:
      data.isFollowingEmpty && scope === 'following'
        ? 'Bạn chưa theo dõi đầu bếp nào. Dưới đây là gợi ý các món ăn mới nhất từ cộng đồng.'
        : 'Lấy bảng tin News Feed thành công.',
    data,
  });
};

// ==================== FOLLOW ====================

// POST /api/v1/social/users/:userId/follow
export const followUser = async (req: AuthRequest, res: Response) => {
  const followerId = req.user!.id;
  const followingId = String(req.params.userId);

  const result = await socialService.followUserService(followerId, followingId);

  return res.status(201).json({
    success: true,
    message: 'Đã theo dõi người dùng thành công.',
    data: result,
  });
};

// DELETE /api/v1/social/users/:userId/follow
export const unfollowUser = async (req: AuthRequest, res: Response) => {
  const followerId = req.user!.id;
  const followingId = String(req.params.userId);

  const result = await socialService.unfollowUserService(followerId, followingId);

  return res.status(200).json({
    success: true,
    message: 'Đã hủy theo dõi người dùng.',
    data: result,
  });
};

// GET /api/v1/social/users/:userId/followers
export const getFollowers = async (req: AuthRequest, res: Response) => {
  const userId = String(req.params.userId);
  const page = Math.max(1, parseInt(String(req.query.page || '1'), 10) || 1);
  const limit = Math.min(50, Math.max(1, parseInt(String(req.query.limit || '20'), 10) || 20));

  const data = await socialService.getFollowersService(userId, { page, limit });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách người theo dõi thành công.',
    data,
  });
};

// GET /api/v1/social/users/:userId/following
export const getFollowing = async (req: AuthRequest, res: Response) => {
  const userId = String(req.params.userId);
  const page = Math.max(1, parseInt(String(req.query.page || '1'), 10) || 1);
  const limit = Math.min(50, Math.max(1, parseInt(String(req.query.limit || '20'), 10) || 20));

  const data = await socialService.getFollowingService(userId, { page, limit });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách đang theo dõi thành công.',
    data,
  });
};

// ==================== RATINGS (ĐÁNH GIÁ SAO) ====================

// POST /api/v1/social/recipes/:recipeId/ratings
export const rateRecipe = async (req: AuthRequest, res: Response) => {
  const parsed = ratingSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.INVALID_RATING_SCORE,
      message: parsed.error.errors[0].message,
    });
  }

  const userId = req.user!.id;
  const recipeId = String(req.params.recipeId);

  const result = await socialService.upsertRecipeRatingService(userId, recipeId, parsed.data.rating);

  return res.status(200).json({
    success: true,
    message: 'Đánh giá công thức thành công.',
    data: result,
  });
};

// GET /api/v1/social/recipes/:recipeId/ratings/me
export const getMyRecipeRating = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const recipeId = String(req.params.recipeId);

  const result = await socialService.getUserRecipeRatingService(userId, recipeId);

  return res.status(200).json({
    success: true,
    message: 'Lấy đánh giá cá nhân thành công.',
    data: result,
  });
};

// DELETE /api/v1/social/recipes/:recipeId/ratings/me
export const deleteMyRecipeRating = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const recipeId = String(req.params.recipeId);

  const result = await socialService.deleteRecipeRatingService(userId, recipeId);

  return res.status(200).json({
    success: true,
    message: 'Đã xóa đánh giá sao của bạn.',
    data: result,
  });
};

// ==================== COMMENTS (BÌNH LUẬN ĐA PHƯƠNG TIỆN) ====================

// GET /api/v1/social/recipes/:recipeId/comments
export const getRecipeComments = async (req: AuthRequest, res: Response) => {
  const recipeId = String(req.params.recipeId);
  const page = Math.max(1, parseInt(String(req.query.page || '1'), 10) || 1);
  const limit = Math.min(50, Math.max(1, parseInt(String(req.query.limit || '15'), 10) || 15));
  const hasImage = req.query.hasImage === 'true';

  const data = await socialService.getRecipeCommentsService(recipeId, { page, limit, hasImage });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách bình luận thành công.',
    data,
  });
};

// POST /api/v1/social/recipes/:recipeId/comments
export const createRecipeComment = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const recipeId = String(req.params.recipeId);
  const content = req.body?.content ? String(req.body.content).trim() : null;

  if (content && content.length > 1000) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: 'Nội dung bình luận tối đa 1000 ký tự.',
    });
  }

  let imageUrl = req.body?.imageUrl ? String(req.body.imageUrl).trim() : null;

  if (req.file) {
    if (!isStorageConfigured()) {
      return res.status(503).json({
        success: false,
        message: 'Chức năng upload ảnh hiện chưa được cấu hình.',
      });
    }

    const publicId = `${userId}_${Date.now()}`;
    imageUrl = await uploadImage(req.file.buffer, {
      folder: `recipe-comments/${recipeId}`,
      publicId,
    });
  }

  if (!content && !imageUrl) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.INVALID_INPUT,
      message: 'Vui lòng nhập nội dung bình luận hoặc đính kèm hình ảnh.',
    });
  }

  const comment = await socialService.createRecipeCommentService(userId, recipeId, {
    content,
    imageUrl,
  });

  return res.status(201).json({
    success: true,
    message: 'Đăng bình luận thành công.',
    data: comment,
  });
};

// DELETE /api/v1/social/comments/:commentId
export const deleteRecipeComment = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const userRole = req.user!.role;
  const commentId = String(req.params.commentId);

  const result = await socialService.deleteRecipeCommentService(userId, userRole, commentId);

  return res.status(200).json({
    success: true,
    message: result.message,
  });
};
