import { PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import {
  BadRequestError,
  ConflictError,
  NotFoundError,
  ErrorCodes,
} from '../../common/errors';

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

function normalizeNumberArray(values?: number[] | null): number[] {
  if (!Array.isArray(values)) return [];
  return Array.from(new Set(values.map(Number))).sort((a, b) => a - b);
}

function resolveDietaryIds(source: {
  dietaryIds?: number[];
  dietaryRegimeIds?: number[];
}): number[] {
  if (
    Array.isArray(source.dietaryRegimeIds) &&
    (source.dietaryRegimeIds.length > 0 ||
      !Array.isArray(source.dietaryIds) ||
      source.dietaryIds.length === 0)
  ) {
    return source.dietaryRegimeIds;
  }
  return source.dietaryIds ?? [];
}

function buildFilterConfigSignature(source: {
  categoryId?: number | null;
  dietaryIds?: number[];
  dietaryRegimeIds?: number[];
  excludedIngredientIds?: number[];
  maxCookingTime?: number | null;
  minRating?: number | null;
  excludeAllergies?: boolean;
  sortBy?: string | null;
}): string {
  return JSON.stringify({
    categoryId: source.categoryId ?? null,
    dietaryIds: normalizeNumberArray(resolveDietaryIds(source)),
    excludedIngredientIds: normalizeNumberArray(source.excludedIngredientIds),
    maxCookingTime: source.maxCookingTime ?? null,
    minRating:
      source.minRating !== undefined && source.minRating !== null
        ? Number(source.minRating)
        : null,
    excludeAllergies: Boolean(source.excludeAllergies),
    sortBy: source.sortBy || 'newest',
  });
}

/**
 * Chạy thao tác ghi bộ lọc trong một transaction và khóa dòng users của chủ sở hữu
 * (SELECT ... FOR UPDATE). Các request đồng thời của cùng một user sẽ xếp hàng tuần tự,
 * nên bước "bỏ mặc định cũ + đặt mặc định mới" không thể xen kẽ nhau và sinh ra
 * 2 bộ lọc mặc định. Chỉ transaction thôi là chưa đủ ở mức READ COMMITTED, vì hai
 * transaction vẫn có thể cùng đặt mặc định cho 2 dòng khác nhau.
 */
async function runWithUserFilterLock<T>(
  db: any,
  userId: string,
  work: (tx: any) => Promise<T>,
): Promise<T> {
  if (typeof db.$transaction !== 'function') {
    return work(db);
  }

  return db.$transaction(async (tx: any) => {
    if (typeof tx.$queryRaw === 'function') {
      await tx.$queryRaw`SELECT id FROM "users" WHERE id = ${userId} FOR UPDATE`;
    }
    return work(tx);
  });
}

async function assertNoDuplicateSavedFilter(
  db: any,
  userId: string,
  options: {
    name?: string;
    configSignature?: string;
    excludeFilterId?: string;
  },
): Promise<void> {
  const rawExisting = await db.savedFilter.findMany({
    where: options.excludeFilterId
      ? { userId, NOT: { id: options.excludeFilterId } }
      : { userId },
  });
  const existingFilters: any[] = Array.isArray(rawExisting) ? rawExisting : [];

  if (options.name !== undefined) {
    const normalizedName = options.name.trim().toLowerCase();
    const duplicateName = existingFilters.find((f) => {
      const n1 = f.name?.trim().toLowerCase();
      const n2 = f.filterName?.trim().toLowerCase();
      return n1 === normalizedName || n2 === normalizedName;
    });
    if (duplicateName) {
      throw new ConflictError(
        'Tên bộ lọc đã tồn tại, vui lòng chọn tên khác.',
        ErrorCodes.SAVED_FILTER_NAME_EXISTS,
      );
    }
  }

  if (options.configSignature !== undefined) {
    const duplicateConfig = existingFilters.find(
      (f) => buildFilterConfigSignature(f) === options.configSignature,
    );
    if (duplicateConfig) {
      const existingName =
        duplicateConfig.name || duplicateConfig.filterName || 'đã lưu';
      throw new ConflictError(
        `Cấu hình bộ lọc bị trùng với bộ lọc "${existingName}" đã lưu trước đó.`,
        ErrorCodes.SAVED_FILTER_CONFIG_EXISTS,
      );
    }
  }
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
  const trimmedName = rawName.trim();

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

  // Kiểm tra trùng tên hoặc trùng cấu hình bộ lọc của user trước khi cập nhật mặc định / tạo mới
  const configSignature = buildFilterConfigSignature({
    categoryId: categoryId ?? null,
    dietaryIds: checkDietaryIds,
    excludedIngredientIds,
    maxCookingTime: maxCookingTime ?? null,
    minRating: minRating ?? null,
    excludeAllergies: Boolean(excludeAllergies),
    sortBy: sortBy ?? null,
  });

  await assertNoDuplicateSavedFilter(db, userId, {
    name: trimmedName,
    configSignature,
  });

  // Nếu đặt làm bộ lọc mặc định, reset các bộ lọc mặc định cũ của user trong cùng transaction
  // (xem runWithUserFilterLock) để luôn chỉ có tối đa 1 bộ lọc mặc định.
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

  // Tạo bản ghi saved_filters mới (reset mặc định cũ + tạo mới là một thao tác nguyên tử)
  const savedFilter = await runWithUserFilterLock(db, userId, async (tx) => {
    if (isDefault) {
      await tx.savedFilter.updateMany({
        where: { userId, isDefault: true },
        data: { isDefault: false },
      });
    }

    return tx.savedFilter.create({
      data: createData,
      include: {
        category: {
          select: { id: true, name: true, slug: true },
        },
      },
    });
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

  const nextRawName =
    data.filterName !== undefined
      ? data.filterName
      : data.name !== undefined
        ? data.name
        : undefined;
  let trimmedName: string | undefined;
  if (nextRawName !== undefined) {
    trimmedName = nextRawName.trim();
    if (!trimmedName) {
      throw new BadRequestError(
        'Tên bộ lọc không được để trống.',
        ErrorCodes.VALIDATION_ERROR,
      );
    }
  }

  const hasConfigChanges =
    data.categoryId !== undefined ||
    data.dietaryIds !== undefined ||
    data.dietaryRegimeIds !== undefined ||
    data.excludedIngredientIds !== undefined ||
    data.maxCookingTime !== undefined ||
    data.minRating !== undefined ||
    data.excludeAllergies !== undefined ||
    data.sortBy !== undefined;

  let configSignature: string | undefined;
  if (hasConfigChanges) {
    const nextDietaryIds =
      data.dietaryRegimeIds !== undefined
        ? data.dietaryRegimeIds
        : data.dietaryIds !== undefined
          ? data.dietaryIds
          : resolveDietaryIds(existing);

    configSignature = buildFilterConfigSignature({
      categoryId:
        data.categoryId !== undefined ? data.categoryId : existing.categoryId,
      dietaryIds: nextDietaryIds,
      excludedIngredientIds:
        data.excludedIngredientIds !== undefined
          ? data.excludedIngredientIds
          : existing.excludedIngredientIds,
      maxCookingTime:
        data.maxCookingTime !== undefined
          ? data.maxCookingTime
          : existing.maxCookingTime,
      minRating:
        data.minRating !== undefined ? data.minRating : existing.minRating,
      excludeAllergies:
        data.excludeAllergies !== undefined
          ? data.excludeAllergies
          : existing.excludeAllergies,
      sortBy: data.sortBy !== undefined ? data.sortBy : existing.sortBy,
    });
  }

  if (trimmedName !== undefined || configSignature !== undefined) {
    await assertNoDuplicateSavedFilter(db, userId, {
      name: trimmedName,
      configSignature,
      excludeFilterId: filterId,
    });
  }

  const updateData: any = { ...data };
  if (trimmedName !== undefined) {
    if (data.name !== undefined) updateData.name = trimmedName;
    updateData.filterName = trimmedName;
  }
  if (data.dietaryRegimeIds !== undefined) {
    updateData.dietaryIds = data.dietaryRegimeIds;
  }

  return runWithUserFilterLock(db, userId, async (tx) => {
    if (data.isDefault === true) {
      await tx.savedFilter.updateMany({
        where: { userId, isDefault: true, NOT: { id: filterId } },
        data: { isDefault: false },
      });
    }

    return tx.savedFilter.update({
      where: { id: filterId },
      data: updateData,
      include: {
        category: { select: { id: true, name: true, slug: true } },
      },
    });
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

  return runWithUserFilterLock(db, userId, async (tx) => {
    await tx.savedFilter.updateMany({
      where: { userId, isDefault: true },
      data: { isDefault: false },
    });

    return tx.savedFilter.update({
      where: { id: filterId },
      data: { isDefault: true },
      include: {
        category: { select: { id: true, name: true, slug: true } },
      },
    });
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
