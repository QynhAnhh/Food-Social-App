import { PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import { BadRequestError, NotFoundError, ErrorCodes } from '../../common/errors';

export interface CreateSavedFilterInput {
  name?: string;
  filterName?: string;
  categoryId?: number | null;
  dietaryIds?: number[];
  dietaryRegimeIds?: number[];
  excludedIngredientIds?: number[];
  maxCookingTime?: number | null;
  minRating?: number | null;
  excludeAllergies?: boolean;
  sortBy?: 'newest' | 'rating' | 'cooking_time' | string | null;
  isDefault?: boolean;
}

export interface SavedFilterItem {
  id: string;
  userId: string;
  name?: string | null;
  filterName?: string | null;
  categoryId: number | null;
  dietaryIds: number[];
  dietaryRegimeIds?: number[];
  excludedIngredientIds: number[];
  maxCookingTime: number | null;
  minRating?: number | null;
  excludeAllergies?: boolean;
  sortBy?: string | null;
  isDefault: boolean;
  category?: {
    id: number;
    name: string;
    slug: string;
  } | null;
  createdAt: Date;
  updatedAt?: Date;
}

/**
 * Tạo mới bộ lọc cá nhân
 */
export async function createSavedFilter(
  userId: string,
  data: CreateSavedFilterInput,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<SavedFilterItem> {
  const db: any = prismaClient;
  const rawName = data.filterName || data.name;

  if (!rawName || !rawName.trim()) {
    throw new BadRequestError('Tên bộ lọc không được để trống.', ErrorCodes.VALIDATION_ERROR);
  }

  const {
    categoryId,
    dietaryIds,
    dietaryRegimeIds,
    excludedIngredientIds = [],
    maxCookingTime,
    minRating,
    excludeAllergies,
    sortBy,
    isDefault = false,
  } = data;

  // Xác thực categoryId nếu có truyền
  if (categoryId) {
    const cat = await db.category.findUnique({ where: { id: categoryId } });
    if (!cat) {
      throw new NotFoundError('Danh mục không tồn tại.', ErrorCodes.CATEGORY_NOT_FOUND);
    }
  }

  // Xác thực các ID chế độ ăn kiêng nếu có truyền
  const checkDietaryIds = dietaryRegimeIds ?? dietaryIds ?? [];
  if (checkDietaryIds.length > 0) {
    const existingDietaries = await db.dietaryRegime.findMany({
      where: { id: { in: checkDietaryIds } },
      select: { id: true },
    });
    if (existingDietaries.length !== checkDietaryIds.length) {
      throw new NotFoundError('Một hoặc nhiều chế độ ăn không tồn tại.', ErrorCodes.DIETARY_REGIME_NOT_FOUND);
    }
  }

  // Nếu đặt làm bộ lọc mặc định, reset các bộ lọc mặc định cũ của user
  if (isDefault) {
    await db.savedFilter.updateMany({
      where: { userId, isDefault: true },
      data: { isDefault: false },
    });
  }

  const createData: any = {
    userId,
    categoryId: categoryId || null,
    isDefault,
  };

  if (data.filterName !== undefined) {
    createData.filterName = data.filterName.trim();
  }
  if (data.name !== undefined) {
    createData.name = data.name.trim();
    if (createData.filterName === undefined) {
      createData.filterName = data.name.trim();
    }
  }

  if (dietaryIds !== undefined) {
    createData.dietaryIds = dietaryIds;
  }
  if (dietaryRegimeIds !== undefined) {
    createData.dietaryRegimeIds = dietaryRegimeIds;
    if (createData.dietaryIds === undefined) {
      createData.dietaryIds = dietaryRegimeIds;
    }
  }

  if (excludedIngredientIds !== undefined) {
    createData.excludedIngredientIds = excludedIngredientIds;
  }
  if (maxCookingTime !== undefined) {
    createData.maxCookingTime = maxCookingTime;
  }
  if (minRating !== undefined) {
    createData.minRating = minRating;
  }
  if (excludeAllergies !== undefined) {
    createData.excludeAllergies = excludeAllergies;
  }
  if (sortBy !== undefined) {
    createData.sortBy = sortBy;
  }

  // Tạo bản ghi saved_filters mới
  const savedFilter = await db.savedFilter.create({
    data: createData,
    include: {
      category: {
        select: { id: true, name: true, slug: true },
      },
    },
  });

  return savedFilter;
}

/**
 * Lấy danh sách bộ lọc đã lưu của người dùng 
 */
export async function getUserSavedFilters(
  userId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<SavedFilterItem[]> {
  const db: any = prismaClient;

  const filters = await db.savedFilter.findMany({
    where: { userId },
    orderBy: [
      { isDefault: 'desc' },
      { createdAt: 'desc' },
    ],
    include: {
      category: {
        select: { id: true, name: true, slug: true },
      },
    },
  });

  return filters;
}

export const getSavedFilters = getUserSavedFilters;

/**
 * Cập nhật bộ lọc cá nhân
 */
export async function updateSavedFilter(
  userId: string,
  filterId: string,
  data: Partial<CreateSavedFilterInput>,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<SavedFilterItem> {
  const db: any = prismaClient;

  const existing = await db.savedFilter.findFirst({
    where: { id: filterId, userId },
  });

  if (!existing) {
    throw new NotFoundError('Bộ lọc không tồn tại.', ErrorCodes.SAVED_FILTER_NOT_FOUND);
  }

  if (data.categoryId) {
    const category = await db.category.findUnique({
      where: { id: data.categoryId },
    });
    if (!category) {
      throw new NotFoundError('Danh mục không tồn tại.', ErrorCodes.CATEGORY_NOT_FOUND);
    }
  }

  if (data.isDefault === true) {
    await db.savedFilter.updateMany({
      where: { userId, isDefault: true, NOT: { id: filterId } },
      data: { isDefault: false },
    });
  }

  const updateData: any = { ...data };
  if (data.name) updateData.filterName = data.name;
  if (data.dietaryRegimeIds) updateData.dietaryIds = data.dietaryRegimeIds;

  return db.savedFilter.update({
    where: { id: filterId },
    data: updateData,
    include: {
      category: { select: { id: true, name: true, slug: true } },
    },
  });
}

/**
 * Đặt một bộ lọc làm mặc định
 */
export async function setDefaultSavedFilter(
  userId: string,
  filterId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<SavedFilterItem> {
  const db: any = prismaClient;

  const existing = await db.savedFilter.findFirst({
    where: { id: filterId, userId },
  });

  if (!existing) {
    throw new NotFoundError('Bộ lọc không tồn tại.', ErrorCodes.SAVED_FILTER_NOT_FOUND);
  }

  await db.savedFilter.updateMany({
    where: { userId, isDefault: true },
    data: { isDefault: false },
  });

  return db.savedFilter.update({
    where: { id: filterId },
    data: { isDefault: true },
    include: {
      category: { select: { id: true, name: true, slug: true } },
    },
  });
}

/**
 * Xóa một bộ lọc đã lưu
 */
export async function deleteSavedFilter(
  userId: string,
  filterId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<{ message: string }> {
  const db: any = prismaClient;

  const filter = await db.savedFilter.findFirst({
    where: { id: filterId, userId },
  });

  if (!filter) {
    throw new NotFoundError('Bộ lọc đã lưu không tồn tại.', ErrorCodes.SAVED_FILTER_NOT_FOUND);
  }

  await db.savedFilter.delete({
    where: { id: filterId },
  });

  return { message: 'Đã xóa bộ lọc thành công.' };
}
