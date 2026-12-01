import { Router } from 'express';
import {
  authenticate,
  optionalAuthenticate,
} from '../../common/middlewares/auth.middleware';
import { asyncHandler } from '../../common/middlewares/async-handler';

import {
  getRecipes,
  getRecipeById,
  createRecipe,
  updateRecipe,
  updateRecipeStatus,
  deleteRecipe,
  toggleFavorite,
  getFavoriteStatus,
  getMyFavoriteRecipes,
} from './recipes.controller';
import { getNewsFeed } from '../social/social.controller';

export const recipesRouter = Router();

recipesRouter.get(
  '/',
  optionalAuthenticate,
  asyncHandler(getRecipes),
);

// Bảng tin News Feed từ các đầu bếp đang theo dõi (phải đặt trước /:id)
recipesRouter.get(
  '/feed',
  authenticate,
  asyncHandler(getNewsFeed),
);

// Danh sách công thức yêu thích của tôi (phải đặt trước /:id)
recipesRouter.get(
  '/favorites/my',
  authenticate,
  asyncHandler(getMyFavoriteRecipes),
);

// Thả tim / Hủy thả tim công thức
recipesRouter.post(
  '/:id/favorite',
  authenticate,
  asyncHandler(toggleFavorite),
);

// Kiểm tra trạng thái đã thả tim
recipesRouter.get(
  '/:id/favorite',
  authenticate,
  asyncHandler(getFavoriteStatus),
);

recipesRouter.get(
  '/:id',
  optionalAuthenticate,
  asyncHandler(getRecipeById),
);

recipesRouter.post(
  '/',
  optionalAuthenticate,
  asyncHandler(createRecipe),
);

recipesRouter.put(
  '/:id',
  optionalAuthenticate,
  asyncHandler(updateRecipe),
);

// xóa công thức (chỉ tác giả hoặc admin)
recipesRouter.delete(
  '/:id',
  optionalAuthenticate,
  asyncHandler(deleteRecipe),
);

// Cập nhật trạng thái công thức (PUBLISHED, HIDDEN)
recipesRouter.patch(
  '/:id/status',
  optionalAuthenticate,
  asyncHandler(updateRecipeStatus),
);

