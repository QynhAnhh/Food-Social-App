import { Request, Response } from 'express';
import { z } from 'zod';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ForbiddenError, ErrorCodes } from '../../common/errors';
import {
  getCategoriesService,
  getDietaryRegimesService,
  getIngredientsService,
  getIngredientCategoriesService,
  getIngredientByIdService,
  createCustomIngredientService,
  getUnverifiedIngredientsService,
  verifyIngredientService,
  createCategoryService,
  updateCategoryService,
  deleteCategoryService,
  createDietaryRegimeService,
  updateDietaryRegimeService,
  deleteDietaryRegimeService,
  updateIngredientService,
  deleteIngredientService,
  INGREDIENT_CATEGORIES,
  CATEGORY_MAP,
  normalizeCategory,
} from './master-data.service';

export { INGREDIENT_CATEGORIES, CATEGORY_MAP, normalizeCategory };

const createCustomIngredientSchema = z.object({
  name: z.string().trim().min(2, 'Tên nguyên liệu phải có ít nhất 2 ký tự').max(80, 'Tên nguyên liệu tối đa 80 ký tự'),
  category: z.string().trim().optional(),
  standardUnit: z.string().trim().optional(),
  isAllergenCommon: z.boolean().optional(),
});

const verifyIngredientSchema = z.object({
  name: z.string().trim().min(2).max(80).optional(),
  category: z.string().trim().optional(),
  standardUnit: z.string().trim().optional(),
  isAllergenCommon: z.boolean().optional(),
});

const updateCategorySchema = z.object({
  name: z.string().trim().min(1, 'Tên danh mục không được để trống.').optional(),
  slug: z.string().trim().min(1).optional(),
  iconUrl: z.string().trim().nullable().optional(),
  isHidden: z.boolean().optional(),
});

const updateDietaryRegimeSchema = z.object({
  name: z.string().trim().min(1, 'Tên chế độ ăn không được để trống.').optional(),
  slug: z.string().trim().min(1).optional(),
  description: z.string().trim().nullable().optional(),
  isHidden: z.boolean().optional(),
});

const updateIngredientSchema = z.object({
  name: z.string().trim().min(1, 'Tên nguyên liệu không được để trống.').optional(),
  category: z.string().trim().optional(),
  standardUnit: z.string().trim().optional(),
  isAllergenCommon: z.boolean().optional(),
  imageUrl: z.string().trim().nullable().optional(),
  isVerified: z.boolean().optional(),
  isHidden: z.boolean().optional(),
});

const shouldIncludeHidden = (req: AuthRequest): boolean =>
  req.user?.role === 'ADMIN' && String(req.query.includeHidden).toLowerCase() === 'true';

// GET /api/v1/categories - lấy toàn bộ danh mục món ăn chuẩn
export const getCategories = async (req: AuthRequest, res: Response) => {
  const data = await getCategoriesService({ includeHidden: shouldIncludeHidden(req) });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh mục thành công',
    data,
  });
};

// GET /api/v1/dietary-regimes - lấy danh sách các chế độ ăn kiêng tiêu chuẩn
export const getDietaryRegimes = async (req: AuthRequest, res: Response) => {
  const data = await getDietaryRegimesService({ includeHidden: shouldIncludeHidden(req) });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách chế độ ăn thành công',
    data,
  });
};

// GET /api/v1/ingredients - tìm kiếm hoặc tải danh sách nguyên liệu chuẩn từ từ điển
export const getIngredients = async (req: AuthRequest, res: Response) => {
  const data = await getIngredientsService({
    q: String(req.query.q || req.query.query || '').trim(),
    category: String(req.query.category || req.query.group || '').trim(),
    isAllergenCommon: req.query.isAllergenCommon as any,
    isVerified: req.query.isVerified as any,
    limit: Number(req.query.limit),
    sort: String(req.query.sort || req.query.sortBy || '').trim(),
    includeHidden: shouldIncludeHidden(req),
  });

  return res.status(200).json({
    success: true,
    message: 'Tìm kiếm nguyên liệu thành công',
    data,
  });
};

// GET /api/v1/ingredients/categories - danh mục các nhóm nguyên liệu chuẩn
export const getIngredientCategories = async (_req: Request, res: Response) => {
  const data = getIngredientCategoriesService();

  return res.status(200).json({
    success: true,
    message: 'Lấy danh mục nguyên liệu thành công',
    data,
  });
};

// GET /api/v1/ingredients/:id - lấy chi tiết 1 nguyên liệu
export const getIngredientById = async (req: Request, res: Response) => {
  const data = await getIngredientByIdService(req.params.id);

  return res.status(200).json({
    success: true,
    message: 'Lấy chi tiết nguyên liệu thành công',
    data,
  });
};

// POST /api/v1/ingredients - Người dùng tự tạo nguyên liệu mới khi từ điển chưa có
export const createCustomIngredient = async (req: AuthRequest, res: Response) => {
  const parsed = createCustomIngredientSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const result = await createCustomIngredientService({
    ...parsed.data,
    isVerified: req.user?.role === 'ADMIN',
    createdBy: req.user!.id,
  });

  return res.status(result.isNewlyCreated ? 201 : 200).json({
    success: true,
    message: result.isNewlyCreated
      ? 'Thêm nguyên liệu mới thành công (đang chờ duyệt).'
      : 'Nguyên liệu này đã tồn tại trong hệ thống.',
    data: result.ingredient,
  });
};

// GET /api/v1/ingredients/admin/unverified - ADMIN xem danh sách nguyên liệu do người dùng tạo chờ duyệt
export const getUnverifiedIngredients = async (req: AuthRequest, res: Response) => {
  if (req.user?.role !== 'ADMIN') {
    throw new ForbiddenError(
      'Chỉ quản trị viên mới có quyền xem danh sách nguyên liệu chờ duyệt.',
      ErrorCodes.FORBIDDEN_RESOURCE,
    );
  }

  const data = await getUnverifiedIngredientsService();

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách nguyên liệu chờ duyệt thành công.',
    data,
  });
};

// PATCH /api/v1/ingredients/:id/verify - ADMIN duyệt và chuẩn hóa nguyên liệu
export const verifyIngredient = async (req: AuthRequest, res: Response) => {
  if (req.user?.role !== 'ADMIN') {
    throw new ForbiddenError(
      'Chỉ quản trị viên mới có quyền duyệt nguyên liệu.',
      ErrorCodes.FORBIDDEN_RESOURCE,
    );
  }

  const parsed = verifyIngredientSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const data = await verifyIngredientService(req.params.id, parsed.data);

  return res.status(200).json({
    success: true,
    message: 'Duyệt nguyên liệu thành công.',
    data,
  });
};

// ================= ADMIN CRUD CATEGORIES =================
export const createCategory = async (req: Request, res: Response) => {
  const { name, slug, iconUrl } = req.body;
  if (!name?.trim()) {
    return res.status(400).json({ success: false, message: 'Tên danh mục không được để trống.' });
  }
  const data = await createCategoryService({ name, slug, iconUrl });
  return res.status(201).json({ success: true, message: 'Tạo danh mục thành công.', data });
};

export const updateCategory = async (req: Request, res: Response) => {
  const id = Number(req.params.id);
  const parsed = updateCategorySchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0]?.message || 'Dữ liệu danh mục không hợp lệ.',
    });
  }
  const data = await updateCategoryService(id, parsed.data);
  return res.status(200).json({ success: true, message: 'Cập nhật danh mục thành công.', data });
};

export const deleteCategory = async (req: Request, res: Response) => {
  const id = Number(req.params.id);
  await deleteCategoryService(id);
  return res.status(200).json({ success: true, message: 'Xóa danh mục thành công.' });
};

// ================= ADMIN CRUD DIETARY REGIMES =================
export const createDietaryRegime = async (req: Request, res: Response) => {
  const { name, slug, description } = req.body;
  if (!name?.trim()) {
    return res.status(400).json({ success: false, message: 'Tên chế độ ăn không được để trống.' });
  }
  const data = await createDietaryRegimeService({ name, slug, description });
  return res.status(201).json({ success: true, message: 'Tạo chế độ ăn thành công.', data });
};

export const updateDietaryRegime = async (req: Request, res: Response) => {
  const id = Number(req.params.id);
  const parsed = updateDietaryRegimeSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0]?.message || 'Dữ liệu chế độ ăn không hợp lệ.',
    });
  }
  const data = await updateDietaryRegimeService(id, parsed.data);
  return res.status(200).json({ success: true, message: 'Cập nhật chế độ ăn thành công.', data });
};

export const deleteDietaryRegime = async (req: Request, res: Response) => {
  const id = Number(req.params.id);
  await deleteDietaryRegimeService(id);
  return res.status(200).json({ success: true, message: 'Xóa chế độ ăn thành công.' });
};

// ================= ADMIN CRUD INGREDIENTS =================
export const updateIngredient = async (req: Request, res: Response) => {
  const id = Number(req.params.id);
  const parsed = updateIngredientSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0]?.message || 'Dữ liệu nguyên liệu không hợp lệ.',
    });
  }
  const data = await updateIngredientService(id, parsed.data);
  return res.status(200).json({ success: true, message: 'Cập nhật nguyên liệu thành công.', data });
};

export const deleteIngredient = async (req: Request, res: Response) => {
  const id = Number(req.params.id);
  await deleteIngredientService(id);
  return res.status(200).json({ success: true, message: 'Xóa nguyên liệu thành công.' });
};
