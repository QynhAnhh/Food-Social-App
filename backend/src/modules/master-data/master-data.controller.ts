import { Request, Response } from 'express';
import { prisma } from '../../config/prisma';

// get /api/v1/categories - lấy toàn bộ danh mục món ăn chuẩn
export const getCategories = async (_req: Request, res: Response) => {
  const categories = await prisma.category.findMany({
    orderBy: { id: 'asc' },
  });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh mục thành công',
    data: categories.map((cat) => ({
      id: cat.id,
      name: cat.name,
      slug: cat.slug,
      iconUrl: cat.iconUrl,
    })),
  });
};

// get /api/v1/dietary-regimes - lấy danh sách các chế độ ăn kiêng tiêu chuẩn
export const getDietaryRegimes = async (_req: Request, res: Response) => {
  const regimes = await prisma.dietaryRegime.findMany({
    orderBy: { id: 'asc' },
  });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách chế độ ăn thành công',
    data: regimes.map((r) => ({
      id: r.id,
      name: r.name,
      slug: r.slug,
      description: r.description,
    })),
  });
};

// Danh sách các danh mục nguyên liệu chuẩn (khớp với IngredientCategory trên Android)
export const INGREDIENT_CATEGORIES = [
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

// get /api/v1/ingredients - tìm kiếm hoặc tải danh sách nguyên liệu chuẩn từ từ điển
export const getIngredients = async (req: Request, res: Response) => {
  const q = String(req.query.q || req.query.query || '').trim();
  const rawCategory = String(req.query.category || req.query.group || '').trim();
  const isAllergenCommonParam = req.query.isAllergenCommon;
  const limit = Math.min(Math.max(Number(req.query.limit) || 50, 1), 200);

  const where: any = {};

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

  const ingredients = await prisma.ingredient.findMany({
    where,
    take: limit,
    orderBy: { id: 'asc' },
  });

  return res.status(200).json({
    success: true,
    message: 'Tìm kiếm nguyên liệu thành công',
    data: ingredients.map((ing) => ({
      id: ing.id,
      name: ing.name,
      category: ing.category,
      standardUnit: ing.standardUnit,
      imageUrl: ing.imageUrl,
      isAllergenCommon: ing.isAllergenCommon,
    })),
  });
};

// get /api/v1/ingredients/categories - danh mục các nhóm nguyên liệu chuẩn
export const getIngredientCategories = async (_req: Request, res: Response) => {
  return res.status(200).json({
    success: true,
    message: 'Lấy danh mục nguyên liệu thành công',
    data: INGREDIENT_CATEGORIES,
  });
};

// get /api/v1/ingredients/:id - lấy chi tiết 1 nguyên liệu
export const getIngredientById = async (req: Request, res: Response) => {
  const id = Number(req.params.id);
  if (isNaN(id)) {
    return res.status(400).json({
      success: false,
      message: 'ID nguyên liệu không hợp lệ',
    });
  }

  const ingredient = await prisma.ingredient.findUnique({
    where: { id },
  });

  if (!ingredient) {
    return res.status(404).json({
      success: false,
      message: 'Không tìm thấy nguyên liệu',
    });
  }

  return res.status(200).json({
    success: true,
    message: 'Lấy chi tiết nguyên liệu thành công',
    data: {
      id: ingredient.id,
      name: ingredient.name,
      category: ingredient.category,
      standardUnit: ingredient.standardUnit,
      imageUrl: ingredient.imageUrl,
      isAllergenCommon: ingredient.isAllergenCommon,
    },
  });
};
