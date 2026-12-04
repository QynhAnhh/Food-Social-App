import { PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import {
  BadRequestError,
  ConflictError,
  NotFoundError,
  ErrorCodes,
} from '../../common/errors';

export interface CategoryDto {
  id: number;
  name: string;
  slug: string;
  iconUrl: string | null;
  isHidden: boolean;
}

export interface DietaryRegimeDto {
  id: number;
  name: string;
  slug: string;
  description: string | null;
  isHidden: boolean;
}

export interface IngredientDto {
  id: number;
  name: string;
  category: string | null;
  standardUnit: string;
  imageUrl: string | null;
  isAllergenCommon: boolean;
  isVerified?: boolean;
  isHidden: boolean;
  createdBy?: string | null;
  createdAt?: Date | string;
  updatedAt?: Date | string;
}

export interface IngredientCategoryItem {
  key: string;
  label: string;
  glyph: string;
}

export interface SearchIngredientsQuery {
  q?: string;
  category?: string;
  isAllergenCommon?: string | boolean;
  isVerified?: string | boolean;
  limit?: number;
  sort?: string;
  includeHidden?: boolean;
}

export interface CreateCustomIngredientInput {
  name: string;
  category?: string;
  standardUnit?: string;
  isAllergenCommon?: boolean;
  isVerified?: boolean;
  createdBy: string;
}

export interface VerifyIngredientInput {
  name?: string;
  category?: string;
  standardUnit?: string;
  isAllergenCommon?: boolean;
}

// Danh sách các danh mục nguyên liệu chuẩn (khớp với IngredientCategory trên Android)
export const INGREDIENT_CATEGORIES: IngredientCategoryItem[] = [
  { key: 'Greens', label: 'Rau', glyph: '🥬' },
  { key: 'Roots', label: 'Củ', glyph: '🥕' },
  { key: 'Fruits', label: 'Quả', glyph: '🍅' },
  { key: 'Meat', label: 'Thịt', glyph: '🥩' },
  { key: 'Fish', label: 'Cá', glyph: '🐟' },
  { key: 'Seafood', label: 'Hải sản', glyph: '🦐' },
  { key: 'Eggs', label: 'Trứng', glyph: '🥚' },
  { key: 'Dairy', label: 'Sữa', glyph: '🥛' },
  { key: 'Mushrooms', label: 'Nấm', glyph: '🍄' },
  { key: 'Beans', label: 'Đậu', glyph: '🫘' },
  { key: 'Grains', label: 'Ngũ cốc', glyph: '🌾' },
  { key: 'Seasoning', label: 'Gia vị', glyph: '🧂' },
  { key: 'Other', label: 'Khác', glyph: '🥣' },
];

export const CATEGORY_MAP: Record<string, string> = {
  // English keys
  greens: 'Greens',
  roots: 'Roots',
  fruits: 'Fruits',
  meat: 'Meat',
  fish: 'Fish',
  seafood: 'Seafood',
  eggs: 'Eggs',
  dairy: 'Dairy',
  mushrooms: 'Mushrooms',
  beans: 'Beans',
  grains: 'Grains',
  seasoning: 'Seasoning',
  other: 'Other',

  // Vietnamese labels
  rau: 'Greens',
  cu: 'Roots',
  'củ': 'Roots',
  qua: 'Fruits',
  'quả': 'Fruits',
  thit: 'Meat',
  'thịt': 'Meat',
  ca: 'Fish',
  'cá': 'Fish',
  'hai san': 'Seafood',
  'hải sản': 'Seafood',
  trung: 'Eggs',
  'trứng': 'Eggs',
  sua: 'Dairy',
  'sữa': 'Dairy',
  nam: 'Mushrooms',
  'nấm': 'Mushrooms',
  dau: 'Beans',
  'đậu': 'Beans',
  'ngu coc': 'Grains',
  'ngũ cốc': 'Grains',
  'gia vi': 'Seasoning',
  'gia vị': 'Seasoning',
  khac: 'Other',
  'khác': 'Other',
};

export const normalizeCategory = (input?: string): string | undefined => {
  if (!input) return undefined;
  const clean = input.trim().toLowerCase();
  return CATEGORY_MAP[clean] || input.trim();
};

/**
 * Lấy toàn bộ danh mục món ăn chuẩn
 */
export async function getCategoriesService(
  options: { includeHidden?: boolean } = {},
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<CategoryDto[]> {
  const db: any = prismaClient;
  const where = options.includeHidden ? {} : { isHidden: false };
  const categories = await db.category.findMany({
    where,
    orderBy: { id: 'asc' },
  });

  return categories.map((cat: any) => ({
    id: cat.id,
    name: cat.name,
    slug: cat.slug,
    iconUrl: cat.iconUrl,
    isHidden: Boolean(cat.isHidden),
  }));
}

/**
 * Lấy danh sách các chế độ ăn kiêng tiêu chuẩn
 */
export async function getDietaryRegimesService(
  options: { includeHidden?: boolean } = {},
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<DietaryRegimeDto[]> {
  const db: any = prismaClient;
  const where = options.includeHidden ? {} : { isHidden: false };
  const regimes = await db.dietaryRegime.findMany({
    where,
    orderBy: { id: 'asc' },
  });

  return regimes.map((r: any) => ({
    id: r.id,
    name: r.name,
    slug: r.slug,
    description: r.description,
    isHidden: Boolean(r.isHidden),
  }));
}

/**
 * Tìm kiếm hoặc tải danh sách nguyên liệu chuẩn từ từ điển
 */
export async function getIngredientsService(
  query: SearchIngredientsQuery,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<IngredientDto[]> {
  const db: any = prismaClient;
  const q = String(query.q || '').trim();
  const rawCategory = String(query.category || '').trim();
  const isAllergenCommonParam = query.isAllergenCommon;
  const isVerifiedParam = query.isVerified;
  const limit = Math.min(Math.max(Number(query.limit) || 50, 1), 200);

  const where: any = {};

  if (!query.includeHidden) {
    where.isHidden = false;
  }

  if (q) {
    where.name = {
      contains: q,
      mode: 'insensitive',
    };
  }

  if (rawCategory && rawCategory.toLowerCase() !== 'all' && rawCategory.toLowerCase() !== 'tất cả') {
    const matched = normalizeCategory(rawCategory);
    where.category = {
      equals: matched,
      mode: 'insensitive',
    };
  }

  if (isAllergenCommonParam !== undefined) {
    where.isAllergenCommon = String(isAllergenCommonParam).toLowerCase() === 'true';
  }

  if (isVerifiedParam !== undefined) {
    where.isVerified = String(isVerifiedParam).toLowerCase() === 'true';
  }

  const sortOrder = query.sort === 'oldest' ? 'asc' : 'desc';

  const ingredients = await db.ingredient.findMany({
    where,
    take: limit,
    orderBy: [
      { updatedAt: sortOrder },
      { id: sortOrder },
    ],
  });

  return ingredients.map((ing: any) => ({
    id: ing.id,
    name: ing.name,
    category: ing.category,
    standardUnit: ing.standardUnit,
    imageUrl: ing.imageUrl,
    isAllergenCommon: ing.isAllergenCommon,
    isVerified: ing.isVerified,
    isHidden: Boolean(ing.isHidden),
    createdBy: ing.createdBy,
    createdAt: ing.createdAt,
    updatedAt: ing.updatedAt,
  }));
}

/**
 * Lấy danh mục các nhóm nguyên liệu chuẩn
 */
export function getIngredientCategoriesService(): IngredientCategoryItem[] {
  return INGREDIENT_CATEGORIES;
}

/**
 * Lấy chi tiết một nguyên liệu theo ID
 */
export async function getIngredientByIdService(
  rawId: number | string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<IngredientDto> {
  const id = Number(rawId);
  if (isNaN(id)) {
    throw new BadRequestError('ID nguyên liệu không hợp lệ', ErrorCodes.INVALID_INPUT);
  }

  const db: any = prismaClient;
  const ingredient = await db.ingredient.findUnique({
    where: { id },
  });

  if (!ingredient) {
    throw new NotFoundError('Không tìm thấy nguyên liệu', ErrorCodes.INGREDIENT_NOT_FOUND);
  }

  return {
    id: ingredient.id,
    name: ingredient.name,
    category: ingredient.category,
    standardUnit: ingredient.standardUnit,
    imageUrl: ingredient.imageUrl,
    isAllergenCommon: ingredient.isAllergenCommon,
    isVerified: ingredient.isVerified,
    isHidden: Boolean(ingredient.isHidden),
    createdBy: ingredient.createdBy,
  };
}

/**
 * Cho phép người dùng tự tạo nguyên liệu mới khi từ điển chưa có
 * Tự động gắn cờ isVerified = false để đăng công thức ngay lập tức (Admin duyệt sau)
 */
export async function createCustomIngredientService(
  input: CreateCustomIngredientInput,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<{ ingredient: IngredientDto; isNewlyCreated: boolean }> {
  const db: any = prismaClient;
  const trimmedName = input.name.trim();

  if (!trimmedName || trimmedName.length < 2) {
    throw new BadRequestError('Tên nguyên liệu phải có tối thiểu 2 ký tự.', ErrorCodes.INVALID_INPUT);
  }
  if (trimmedName.length > 80) {
    throw new BadRequestError('Tên nguyên liệu không vượt quá 80 ký tự.', ErrorCodes.INVALID_INPUT);
  }

  // 1. Kiểm tra nguyên liệu đã tồn tại trong từ điển chưa (không phân biệt chữ hoa/thường)
  const existing = await db.ingredient.findFirst({
    where: {
      name: {
        equals: trimmedName,
        mode: 'insensitive',
      },
    },
  });

  if (existing) {
    return {
      ingredient: {
        id: existing.id,
        name: existing.name,
        category: existing.category,
        standardUnit: existing.standardUnit,
        imageUrl: existing.imageUrl,
        isAllergenCommon: existing.isAllergenCommon,
        isVerified: existing.isVerified,
        isHidden: Boolean(existing.isHidden),
        createdBy: existing.createdBy,
      },
      isNewlyCreated: false,
    };
  }

  // 2. Tạo nguyên liệu mới (mặc định isVerified = false, gắn ID người tạo)
  const category = input.category ? normalizeCategory(input.category) || input.category.trim() : 'Other';
  const standardUnit = (input.standardUnit || 'gram').trim();

  const created = await db.ingredient.create({
    data: {
      name: trimmedName,
      category,
      standardUnit,
      isAllergenCommon: Boolean(input.isAllergenCommon),
      isVerified: input.isVerified ?? false,
      createdBy: input.createdBy,
    },
  });

  return {
    ingredient: {
      id: created.id,
      name: created.name,
      category: created.category,
      standardUnit: created.standardUnit,
      imageUrl: created.imageUrl,
      isAllergenCommon: created.isAllergenCommon,
      isVerified: created.isVerified,
      isHidden: Boolean(created.isHidden),
      createdBy: created.createdBy,
    },
    isNewlyCreated: true,
  };
}

/**
 * Lấy danh sách nguyên liệu người dùng tự thêm cần Admin duyệt (isVerified = false)
 */
export async function getUnverifiedIngredientsService(
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<IngredientDto[]> {
  const db: any = prismaClient;
  const items = await db.ingredient.findMany({
    where: { isVerified: false },
    orderBy: { id: 'desc' },
  });

  return items.map((ing: any) => ({
    id: ing.id,
    name: ing.name,
    category: ing.category,
    standardUnit: ing.standardUnit,
    imageUrl: ing.imageUrl,
    isAllergenCommon: ing.isAllergenCommon,
    isVerified: ing.isVerified,
    isHidden: Boolean(ing.isHidden),
    createdBy: ing.createdBy,
  }));
}

/**
 * Quản trị viên (ADMIN) duyệt và chuẩn hóa nguyên liệu người dùng gửi lên
 */
export async function verifyIngredientService(
  rawId: number | string,
  input: VerifyIngredientInput = {},
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<IngredientDto> {
  const id = Number(rawId);
  if (isNaN(id)) {
    throw new BadRequestError('ID nguyên liệu không hợp lệ', ErrorCodes.INVALID_INPUT);
  }

  const db: any = prismaClient;
  const existing = await db.ingredient.findUnique({ where: { id } });
  if (!existing) {
    throw new NotFoundError('Không tìm thấy nguyên liệu để duyệt.', ErrorCodes.INGREDIENT_NOT_FOUND);
  }

  const updateData: any = {
    isVerified: true,
  };

  if (input.name && input.name.trim()) {
    updateData.name = input.name.trim();
  }
  if (input.category) {
    updateData.category = normalizeCategory(input.category) || input.category.trim();
  }
  if (input.standardUnit) {
    updateData.standardUnit = input.standardUnit.trim();
  }
  if (input.isAllergenCommon !== undefined) {
    updateData.isAllergenCommon = Boolean(input.isAllergenCommon);
  }

  const updated = await db.ingredient.update({
    where: { id },
    data: updateData,
  });

  return {
    id: updated.id,
    name: updated.name,
    category: updated.category,
    standardUnit: updated.standardUnit,
    imageUrl: updated.imageUrl,
    isAllergenCommon: updated.isAllergenCommon,
    isVerified: updated.isVerified,
    isHidden: Boolean(updated.isHidden),
    createdBy: updated.createdBy,
  };
}

/**
 * Thêm danh mục món ăn mới
 */
export async function createCategoryService(data: { name: string; slug?: string; iconUrl?: string | null }) {
  const slug = data.slug?.trim() || data.name.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/[^a-z0-9]+/g, "-").replace(/(^-|-$)+/g, "");
  return defaultPrisma.category.create({
    data: {
      name: data.name.trim(),
      slug,
      iconUrl: data.iconUrl?.trim() || null,
    },
  });
}

/**
 * Cập nhật danh mục món ăn
 */
export async function updateCategoryService(
  id: number,
  data: { name?: string; slug?: string; iconUrl?: string | null; isHidden?: boolean },
) {
  const updateData: any = {};
  if (data.name) updateData.name = data.name.trim();
  if (data.slug) updateData.slug = data.slug.trim();
  if (data.iconUrl !== undefined) updateData.iconUrl = data.iconUrl?.trim() || null;
  if (data.isHidden !== undefined) updateData.isHidden = Boolean(data.isHidden);
  return defaultPrisma.category.update({
    where: { id },
    data: updateData,
  });
}

/**
 * Xóa danh mục món ăn
 */
export async function deleteCategoryService(id: number) {
  try {
    return await defaultPrisma.category.delete({
      where: { id },
    });
  } catch (err: any) {
    if (err?.code === 'P2003') {
      throw new ConflictError(
        'Danh mục đang được sử dụng trong công thức, không thể xoá.',
        ErrorCodes.CONFLICT,
      );
    }
    if (err?.code === 'P2025') {
      throw new NotFoundError('Không tìm thấy danh mục.', ErrorCodes.CATEGORY_NOT_FOUND);
    }
    throw err;
  }
}

/**
 * Thêm chế độ ăn mới
 */
export async function createDietaryRegimeService(data: { name: string; slug?: string; description?: string | null }) {
  const slug = data.slug?.trim() || data.name.toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/[^a-z0-9]+/g, "-").replace(/(^-|-$)+/g, "");
  return defaultPrisma.dietaryRegime.create({
    data: {
      name: data.name.trim(),
      slug,
      description: data.description?.trim() || null,
    },
  });
}

/**
 * Cập nhật chế độ ăn
 */
export async function updateDietaryRegimeService(
  id: number,
  data: { name?: string; slug?: string; description?: string | null; isHidden?: boolean },
) {
  const updateData: any = {};
  if (data.name) updateData.name = data.name.trim();
  if (data.slug) updateData.slug = data.slug.trim();
  if (data.description !== undefined) updateData.description = data.description?.trim() || null;
  if (data.isHidden !== undefined) updateData.isHidden = Boolean(data.isHidden);
  return defaultPrisma.dietaryRegime.update({
    where: { id },
    data: updateData,
  });
}

/**
 * Xóa chế độ ăn
 */
export async function deleteDietaryRegimeService(id: number) {
  try {
    return await defaultPrisma.dietaryRegime.delete({
      where: { id },
    });
  } catch (err: any) {
    if (err?.code === 'P2003') {
      throw new ConflictError(
        'Chế độ ăn đang được sử dụng trong công thức, không thể xoá.',
        ErrorCodes.CONFLICT,
      );
    }
    if (err?.code === 'P2025') {
      throw new NotFoundError('Không tìm thấy chế độ ăn.', ErrorCodes.DIETARY_REGIME_NOT_FOUND);
    }
    throw err;
  }
}

/**
 * Cập nhật nguyên liệu
 */
export async function updateIngredientService(
  id: number,
  data: {
    name?: string;
    category?: string;
    standardUnit?: string;
    isAllergenCommon?: boolean;
    imageUrl?: string | null;
    isVerified?: boolean;
    isHidden?: boolean;
  },
) {
  const updateData: any = {};
  if (data.name) updateData.name = data.name.trim();
  if (data.category) updateData.category = normalizeCategory(data.category) || data.category.trim();
  if (data.standardUnit) updateData.standardUnit = data.standardUnit.trim();
  if (data.isAllergenCommon !== undefined) updateData.isAllergenCommon = Boolean(data.isAllergenCommon);
  if (data.imageUrl !== undefined) updateData.imageUrl = data.imageUrl?.trim() || null;
  if (data.isVerified !== undefined) updateData.isVerified = Boolean(data.isVerified);
  if (data.isHidden !== undefined) updateData.isHidden = Boolean(data.isHidden);
  return defaultPrisma.ingredient.update({
    where: { id },
    data: updateData,
  });
}

/**
 * Xóa nguyên liệu
 */
export async function deleteIngredientService(id: number) {
  try {
    return await defaultPrisma.ingredient.delete({
      where: { id },
    });
  } catch (err: any) {
    if (err?.code === 'P2003') {
      throw new ConflictError(
        'Nguyên liệu đang được sử dụng trong công thức, không thể xoá.',
        ErrorCodes.CONFLICT,
      );
    }
    if (err?.code === 'P2025') {
      throw new NotFoundError('Không tìm thấy nguyên liệu.', ErrorCodes.INGREDIENT_NOT_FOUND);
    }
    throw err;
  }
}
