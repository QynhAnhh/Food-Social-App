import { Response } from 'express';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ErrorCodes } from '../../common/errors';
import { prisma } from '../../config/prisma';
import * as recipesService from './recipes.service';

/**
 * GET /api/v1/recipes
 * Danh sách công thức nấu ăn với phân trang và bộ lọc
 */
export const getRecipes = async (req: AuthRequest, res: Response) => {
  try {
    const currentUserId = req.user?.id;
    const page = req.query.page ? Number(req.query.page) : undefined;
    const limit = req.query.limit ? Number(req.query.limit) : undefined;

    const parsePositiveIntList = (rawParam: unknown): number[] | undefined => {
      if (rawParam === undefined) return undefined;
      const raw = String(rawParam).trim();
      return raw
        ? raw
            .split(',')
            .map((v) => Number(v.trim()))
            .filter((n) => Number.isInteger(n) && n > 0)
        : [];
    };

    const dietaryRegimeIds = parsePositiveIntList(req.query.dietaryRegimeIds);
    const excludedIngredientIds = parsePositiveIntList(req.query.excludedIngredientIds);

    const data = await recipesService.getRecipesList({
      currentUserId,
      currentUserRole: req.user?.role,
      authorId: req.query.authorId ? String(req.query.authorId).trim() : undefined,
      status: req.query.status ? String(req.query.status).trim().toUpperCase() : undefined,
      page,
      limit,
      useDefaultFilter: req.query.useDefaultFilter as string | undefined,
      q: req.query.q as string | undefined,
      search: req.query.search as string | undefined,
      categoryId: req.query.categoryId ? Number(req.query.categoryId) : undefined,
      categorySlug: req.query.categorySlug as string | undefined,
      dietaryRegimeIds,
      excludedIngredientIds,
      maxCookingTime: req.query.maxCookingTime ? Number(req.query.maxCookingTime) : undefined,
      minRating: req.query.minRating ? Number(req.query.minRating) : undefined,
      excludeAllergies:
        req.query.excludeAllergies !== undefined
          ? String(req.query.excludeAllergies) === 'true'
          : undefined,
      sortBy: req.query.sortBy as string | undefined,
    });

    return res.status(200).json({
      success: true,
      message: 'Lấy danh sách công thức thành công.',
      data,
    });
  } catch (error) {
    console.error('Get recipes error:', error);
    return res.status(500).json({
      success: false,
      errorCode: ErrorCodes.INTERNAL_SERVER_ERROR,
      message: 'Đã có lỗi xảy ra khi lấy danh sách công thức.',
    });
  }
};

/**
 * GET /api/v1/recipes/:id
 * Chi tiết công thức nấu ăn
 */
export const getRecipeById = async (req: AuthRequest, res: Response) => {
  const recipeId = String(req.params.id);
  const currentUserId = req.user?.id;
  const currentUserRole = req.user?.role;

  const data = await recipesService.getRecipeDetail(recipeId, currentUserId, currentUserRole);

  return res.status(200).json({
    success: true,
    message: 'Lấy chi tiết công thức thành công.',
    data,
  });
};

/**
 * POST /api/v1/recipes
 * Tạo công thức mới qua Transaction ACID
 */
export const createRecipe = async (req: AuthRequest, res: Response) => {
  try {
    const userRole = req.user!.role;
    const authorId = userRole === 'ADMIN' && req.body.authorId
      ? String(req.body.authorId)
      : req.user!.id;

    // Tự động chuẩn hóa steps và ingredients nếu tạo nhanh từ Admin
    const steps = (Array.isArray(req.body.steps) && req.body.steps.length > 0)
      ? req.body.steps
      : [
          { stepNumber: 1, instruction: 'Sơ chế sạch sẽ các nguyên liệu chuẩn bị nấu.' },
          { stepNumber: 2, instruction: 'Tiến hành chế biến món ăn và điều chỉnh gia vị vừa ăn.' },
        ];

    let ingredients = req.body.ingredients;
    if (!Array.isArray(ingredients) || ingredients.length === 0) {
      const defaultIng = await prisma.ingredient.findFirst();
      ingredients = [{ ingredientId: defaultIng ? defaultIng.id : 1, quantity: 100, note: 'Định lượng chuẩn' }];
    }

    const recipe = await recipesService.createRecipeTransaction({
      ...req.body,
      authorId,
      userRole,
      steps,
      ingredients,
    });

    return res.status(201).json({
      success: true,
      message: 'Tạo công thức thành công.',
      data: recipe,
    });
  } catch (error: any) {
    if (error instanceof recipesService.RecipeTransactionError) {
      return res.status(error.statusCode).json({
        success: false,
        errorCode: error.errorCode,
        message: error.message,
      });
    }

    console.error('Loi tao cong thuc mon an:', error);
    return res.status(500).json({
      success: false,
      errorCode: ErrorCodes.INTERNAL_SERVER_ERROR,
      message: 'Đã có lỗi xảy ra khi tạo công thức.',
    });
  }
};

/**
 * PUT /api/v1/recipes/:id
 * Cập nhật công thức và đồng bộ nguyên liệu, các bước
 */
export const updateRecipe = async (req: AuthRequest, res: Response) => {
  try {
    const recipeId = String(req.params.id);
    const authorId = req.user!.id;
    const userRole = req.user!.role;

    const updatedRecipe = await recipesService.updateRecipeTransaction(recipeId, {
      ...req.body,
      authorId,
      userRole,
    });

    return res.status(200).json({
      success: true,
      message: 'Cập nhật công thức thành công.',
      data: updatedRecipe,
    });
  } catch (error: any) {
    if (error instanceof recipesService.RecipeTransactionError) {
      return res.status(error.statusCode).json({
        success: false,
        errorCode: error.errorCode,
        message: error.message,
      });
    }

    console.error('Loi cap nhat cong thuc mon an:', error);
    return res.status(500).json({
      success: false,
      errorCode: ErrorCodes.INTERNAL_SERVER_ERROR,
      message: 'Đã có lỗi xảy ra khi cập nhật công thức.',
    });
  }
};

/**
 * POST /api/v1/recipes/:id/favorite
 * Thả tim / Hủy thả tim công thức
 */
export const toggleFavorite = async (req: AuthRequest, res: Response) => {
  const recipeId = String(req.params.id);
  const userId = req.user!.id;

  const result = await recipesService.toggleFavoriteRecipe(userId, recipeId);

  return res.status(200).json({
    success: true,
    message: result.message,
    data: result,
  });
};

/**
 * GET /api/v1/recipes/:id/favorite
 * Kiểm tra trạng thái đã thả tim của người dùng hiện tại
 */
export const getFavoriteStatus = async (req: AuthRequest, res: Response) => {
  const recipeId = String(req.params.id);
  const userId = req.user!.id;

  const result = await recipesService.checkFavoriteStatus(userId, recipeId);

  return res.status(200).json({
    success: true,
    data: result,
  });
};

/**
 * GET /api/v1/recipes/favorites/my
 * Lấy danh sách toàn bộ công thức người dùng đã lưu yêu thích
 */
export const getMyFavoriteRecipes = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const page = req.query.page ? Number(req.query.page) : 1;
  const limit = req.query.limit ? Number(req.query.limit) : 10;

  const result = await recipesService.getUserFavoriteRecipes(userId, { page, limit });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách món ăn yêu thích thành công.',
    data: {
      items: result.data,
      pagination: {
        page: result.page,
        limit: result.limit,
        total: result.total,
        totalPages: result.totalPages,
      },
    },
  });
};

/**
 * DELETE /api/v1/recipes/:id
 * Xóa công thức nấu ăn và các dữ liệu liên quan
 */
export const deleteRecipe = async (req: AuthRequest, res: Response) => {
  const recipeId = String(req.params.id);
  const userId = req.user!.id;
  const userRole = req.user!.role;

  await recipesService.deleteRecipeService(recipeId, userId, userRole);

  return res.status(200).json({
    success: true,
    message: 'Đã xóa công thức thành công.',
    data: { id: recipeId },
  });
};

/**
 * PATCH /api/v1/recipes/:id/status
 * Cập nhật trạng thái công thức (PUBLISHED, DRAFT, hoặc HIDDEN cho ADMIN)
 */
export const updateRecipeStatus = async (req: AuthRequest, res: Response) => {
  const recipeId = String(req.params.id);
  const { status } = req.body;
  const userId = req.user!.id;
  const userRole = req.user!.role;

  if (!status || !['DRAFT', 'PUBLISHED', 'HIDDEN'].includes(status)) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: 'Trạng thái công thức không hợp lệ (chỉ chấp nhận PUBLISHED, DRAFT hoặc HIDDEN cho quản trị viên).',
    });
  }

  const updated = await recipesService.updateRecipeStatusService(recipeId, status, userId, userRole);
  return res.status(200).json({
    success: true,
    message: 'Cập nhật trạng thái công thức thành công.',
    data: updated,
  });
};
