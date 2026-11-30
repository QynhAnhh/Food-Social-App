import { Router } from 'express';
import { asyncHandler } from '../../common/middlewares/async-handler';
import {
  getCategories,
  getDietaryRegimes,
  getIngredients,
  getIngredientCategories,
  getIngredientById,
} from './master-data.controller';

// router cho categories
export const categoriesRouter = Router();
categoriesRouter.get('/', asyncHandler(getCategories));

// router cho dietary-regimes
export const dietaryRegimesRouter = Router();
dietaryRegimesRouter.get('/', asyncHandler(getDietaryRegimes));

// router cho ingredients
export const ingredientsRouter = Router();
ingredientsRouter.get('/categories', asyncHandler(getIngredientCategories));
ingredientsRouter.get('/', asyncHandler(getIngredients));
ingredientsRouter.get('/:id', asyncHandler(getIngredientById));
