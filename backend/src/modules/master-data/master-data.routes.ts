import { Router } from 'express';
import { authenticate, requireAdmin } from '../../common/middlewares/auth.middleware';
import { asyncHandler } from '../../common/middlewares/async-handler';
import {
  getCategories,
  createCategory,
  updateCategory,
  deleteCategory,
  getDietaryRegimes,
  createDietaryRegime,
  updateDietaryRegime,
  deleteDietaryRegime,
  getIngredients,
  getIngredientCategories,
  getIngredientById,
  createCustomIngredient,
  getUnverifiedIngredients,
  verifyIngredient,
  updateIngredient,
  deleteIngredient,
} from './master-data.controller';

// router cho categories
export const categoriesRouter = Router();
categoriesRouter.get('/', asyncHandler(getCategories));
categoriesRouter.post('/', authenticate, requireAdmin, asyncHandler(createCategory));
categoriesRouter.put('/:id', authenticate, requireAdmin, asyncHandler(updateCategory));
categoriesRouter.delete('/:id', authenticate, requireAdmin, asyncHandler(deleteCategory));

// router cho dietary-regimes
export const dietaryRegimesRouter = Router();
dietaryRegimesRouter.get('/', asyncHandler(getDietaryRegimes));
dietaryRegimesRouter.post('/', authenticate, requireAdmin, asyncHandler(createDietaryRegime));
dietaryRegimesRouter.put('/:id', authenticate, requireAdmin, asyncHandler(updateDietaryRegime));
dietaryRegimesRouter.delete('/:id', authenticate, requireAdmin, asyncHandler(deleteDietaryRegime));

// router cho ingredients
export const ingredientsRouter = Router();
ingredientsRouter.get('/categories', asyncHandler(getIngredientCategories));
ingredientsRouter.get('/unverified', authenticate, asyncHandler(getUnverifiedIngredients));
ingredientsRouter.get('/', asyncHandler(getIngredients));
ingredientsRouter.post('/', authenticate, asyncHandler(createCustomIngredient));
ingredientsRouter.patch('/:id/verify', authenticate, asyncHandler(verifyIngredient));
ingredientsRouter.put('/:id', authenticate, requireAdmin, asyncHandler(updateIngredient));
ingredientsRouter.delete('/:id', authenticate, requireAdmin, asyncHandler(deleteIngredient));
ingredientsRouter.get('/:id', asyncHandler(getIngredientById));
