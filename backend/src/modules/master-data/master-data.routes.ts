import { Router } from 'express';
import { authenticate } from '../../common/middlewares/auth.middleware';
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
categoriesRouter.post('/', asyncHandler(createCategory));
categoriesRouter.put('/:id', asyncHandler(updateCategory));
categoriesRouter.delete('/:id', asyncHandler(deleteCategory));

// router cho dietary-regimes
export const dietaryRegimesRouter = Router();
dietaryRegimesRouter.get('/', asyncHandler(getDietaryRegimes));
dietaryRegimesRouter.post('/', asyncHandler(createDietaryRegime));
dietaryRegimesRouter.put('/:id', asyncHandler(updateDietaryRegime));
dietaryRegimesRouter.delete('/:id', asyncHandler(deleteDietaryRegime));

// router cho ingredients
export const ingredientsRouter = Router();
ingredientsRouter.get('/categories', asyncHandler(getIngredientCategories));
ingredientsRouter.get('/unverified', authenticate, asyncHandler(getUnverifiedIngredients));
ingredientsRouter.get('/', asyncHandler(getIngredients));
ingredientsRouter.post('/', authenticate, asyncHandler(createCustomIngredient));
ingredientsRouter.patch('/:id/verify', authenticate, asyncHandler(verifyIngredient));
ingredientsRouter.put('/:id', asyncHandler(updateIngredient));
ingredientsRouter.delete('/:id', asyncHandler(deleteIngredient));
ingredientsRouter.get('/:id', asyncHandler(getIngredientById));
