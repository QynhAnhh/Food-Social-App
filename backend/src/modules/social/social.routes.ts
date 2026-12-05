
import { Router } from 'express';
import {
  authenticate,
  optionalAuthenticate,
} from '../../common/middlewares/auth.middleware';
import { asyncHandler } from '../../common/middlewares/async-handler';
import { strictWriteLimiter } from '../../common/middlewares/rate-limit';

import {
  getNewsFeed,
  commentUpload,
  followUser,
  unfollowUser,
  getFollowers,
  getFollowing,
  rateRecipe,
  getMyRecipeRating,
  deleteMyRecipeRating,
  getRecipeComments,
  createRecipeComment,
  updateRecipeComment,
  deleteRecipeComment,
} from './social.controller';

export const socialRouter = Router();

// News Feed
socialRouter.get(
  '/feed',
  authenticate,
  asyncHandler(getNewsFeed),
);

socialRouter.get(
  '/news-feed',
  authenticate,
  asyncHandler(getNewsFeed),
);

// Follow
socialRouter.post(
  '/users/:userId/follow',
  authenticate,
  asyncHandler(followUser),
);

socialRouter.delete(
  '/users/:userId/follow',
  authenticate,
  asyncHandler(unfollowUser),
);

socialRouter.get(
  '/users/:userId/followers',
  optionalAuthenticate,
  asyncHandler(getFollowers),
);

socialRouter.get(
  '/users/:userId/following',
  optionalAuthenticate,
  asyncHandler(getFollowing),
);

// ==================== RATINGS (ĐÁNH GIÁ SAO) ====================
socialRouter.post(
  '/recipes/:recipeId/ratings',
  authenticate,
  asyncHandler(rateRecipe),
);

socialRouter.get(
  '/recipes/:recipeId/ratings/me',
  authenticate,
  asyncHandler(getMyRecipeRating),
);

socialRouter.delete(
  '/recipes/:recipeId/ratings/me',
  authenticate,
  asyncHandler(deleteMyRecipeRating),
);

// ==================== COMMENTS (BÌNH LUẬN ĐA PHƯƠNG TIỆN) ====================
socialRouter.get(
  '/recipes/:recipeId/comments',
  optionalAuthenticate,
  asyncHandler(getRecipeComments),
);

socialRouter.post(
  '/recipes/:recipeId/comments',
  strictWriteLimiter,
  authenticate,
  commentUpload.array('images', 3),
  asyncHandler(createRecipeComment),
);

socialRouter.patch(
  '/comments/:commentId',
  authenticate,
  commentUpload.array('images', 3),
  asyncHandler(updateRecipeComment),
);

socialRouter.delete(
  '/comments/:commentId',
  authenticate,
  asyncHandler(deleteRecipeComment),
);
