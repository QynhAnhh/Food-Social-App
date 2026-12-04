import { PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import { NotFoundError, ErrorCodes } from '../../common/errors';
import { matchFridgeRecipes } from './fridge.matching';

export * from './fridge.matching';

export interface FridgeItemDto {
  id: string;
  ingredientId: number;
  name: string;
  category: string | null;
  quantity: number;
  unit: string;
  imageUrl?: string | null;
  expiryDate?: Date | null;
  updatedAt?: Date;
}

export interface AddFridgeItemInput {
  ingredientId: number;
  quantity: number;
  expiryDate?: string | null;
}

export interface UpdateFridgeItemInput {
  quantity: number;
  expiryDate?: string | null;
}

/**
 * Lấy danh sách nguyên liệu trong tủ lạnh của người dùng
 */
export async function getFridgeItemsService(
  userId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<FridgeItemDto[]> {
  const db: any = prismaClient;
  const items = await db.userFridgeItem.findMany({
    where: { userId },
    include: { ingredient: true },
    orderBy: { updatedAt: 'desc' },
  });

  return items.map((item: any) => ({
    id: item.id,
    ingredientId: item.ingredientId,
    name: item.ingredient.name,
    category: item.ingredient.category ?? null,
    quantity: item.quantity,
    unit: item.ingredient.standardUnit,
    imageUrl: item.ingredient.imageUrl,
    expiryDate: item.expiryDate,
    updatedAt: item.updatedAt,
  }));
}

/**
 * Thêm hoặc cộng dồn nguyên liệu trong tủ lạnh
 */
export async function addFridgeItemService(
  userId: string,
  data: AddFridgeItemInput,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const { ingredientId, quantity, expiryDate } = data;

  const existing = typeof db.userFridgeItem.findUnique === 'function'
    ? await db.userFridgeItem.findUnique({
        where: { userId_ingredientId: { userId, ingredientId } },
      })
    : null;

  const item = existing
    ? await db.userFridgeItem.update({
        where: { id: existing.id },
        data: {
          quantity: Number((existing.quantity + quantity).toFixed(2)),
          ...(expiryDate !== undefined && {
            expiryDate: expiryDate ? new Date(expiryDate) : null,
          }),
        },
        include: { ingredient: true },
      })
    : await db.userFridgeItem.upsert({
        where: {
          userId_ingredientId: { userId, ingredientId },
        },
        update: {
          quantity,
          ...(expiryDate !== undefined && {
            expiryDate: expiryDate ? new Date(expiryDate) : null,
          }),
        },
        create: {
          userId,
          ingredientId,
          quantity,
          expiryDate: expiryDate ? new Date(expiryDate) : null,
        },
        include: { ingredient: true },
      });

  return {
    id: item.id,
    ingredientId: item.ingredientId,
    name: item.ingredient.name,
    category: item.ingredient.category ?? null,
    quantity: item.quantity,
    unit: item.ingredient.standardUnit,
    expiryDate: item.expiryDate,
  };
}

/**
 * Cập nhật số lượng hoặc hạn sử dụng của nguyên liệu trong tủ lạnh
 */
export async function updateFridgeItemService(
  userId: string,
  itemId: string,
  data: UpdateFridgeItemInput,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const existing = await db.userFridgeItem.findFirst({
    where: {
      id: itemId,
      userId,
    },
  });

  if (!existing) {
    throw new NotFoundError(
      'Không tìm thấy nguyên liệu này trong tủ lạnh của bạn.',
      ErrorCodes.FRIDGE_ITEM_NOT_FOUND,
    );
  }

  const updated = await db.userFridgeItem.update({
    where: { id: itemId },
    data: {
      quantity: data.quantity,
      ...(data.expiryDate !== undefined && {
        expiryDate: data.expiryDate ? new Date(data.expiryDate) : null,
      }),
    },
    include: { ingredient: true },
  });

  return {
    id: updated.id,
    ingredientId: updated.ingredientId,
    name: updated.ingredient.name,
    category: updated.ingredient.category ?? null,
    quantity: updated.quantity,
    unit: updated.ingredient.standardUnit,
    expiryDate: updated.expiryDate,
  };
}

/**
 * Xóa nguyên liệu khỏi tủ lạnh
 */
export async function deleteFridgeItemService(
  userId: string,
  itemId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;

  const deleted = await db.userFridgeItem.deleteMany({
    where: {
      id: itemId,
      userId,
    },
  });

  if (deleted.count === 0) {
    throw new NotFoundError(
      'Không tìm thấy nguyên liệu cần xóa.',
      ErrorCodes.FRIDGE_ITEM_NOT_FOUND,
    );
  }

  return { id: itemId };
}

/**
 * Gợi ý công thức từ nguyên liệu tủ lạnh (kết hợp giải thuật matching)
 */
export async function getFridgeRecommendationsService(
  userId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  return matchFridgeRecipes(userId, prismaClient);
}
