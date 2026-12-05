import { PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import { NotFoundError, ErrorCodes } from '../../common/errors';

// ==========================================
// TẦNG NGHIỆP VỤ GIỎ ĐI CHỢ (3-TIER LAYER)
// ==========================================

export const formatShoppingItem = (item: any) => ({
  id: item.id,
  name: item.ingredient ? item.ingredient.name : item.customName,
  ingredientId: item.ingredientId,
  imageUrl: item.ingredient?.imageUrl ?? null,
  quantity: item.quantity,
  unit: item.unit ?? item.ingredient?.standardUnit ?? '',
  isChecked: item.isChecked,
  note: item.note,
  source: item.sourceRecipe
    ? {
        type: 'RECIPE' as const,
        recipeId: item.sourceRecipe.id,
        title: item.sourceRecipe.title,
        thumbnailUrl: item.sourceRecipe.thumbnailUrl,
      }
    : {
        type: 'MANUAL' as const,
        recipeId: null,
        title: 'Thêm thủ công',
        thumbnailUrl: null,
      },
  sources: Array.isArray(item.sources)
    ? item.sources.map((s: any) => ({
        recipeId: s.recipe?.id ?? s.recipeId,
        recipeTitle: s.recipe?.title ?? null,
        recipeThumbnail: s.recipe?.thumbnailUrl ?? null,
        addedQuantity: s.addedQuantity,
      }))
    : [],
  createdAt: item.createdAt,
  updatedAt: item.updatedAt,
});

const SHOPPING_ITEM_INCLUDE = {
  ingredient: {
    select: { id: true, name: true, standardUnit: true, imageUrl: true },
  },
  sourceRecipe: {
    select: { id: true, title: true, thumbnailUrl: true },
  },
  sources: {
    include: {
      recipe: {
        select: { id: true, title: true, thumbnailUrl: true },
      },
    },
  },
};

async function upsertRecipeSourceContribution(
  tx: any,
  shoppingItemId: string,
  recipeId: string,
  addedQuantity: number,
) {
  const existingSource = await tx.shoppingListRecipeSource.findUnique({
    where: {
      shoppingItemId_recipeId: { shoppingItemId, recipeId },
    },
  });

  if (existingSource) {
    await tx.shoppingListRecipeSource.update({
      where: {
        shoppingItemId_recipeId: { shoppingItemId, recipeId },
      },
      data: {
        addedQuantity: Number((existingSource.addedQuantity + addedQuantity).toFixed(2)),
      },
    });
  } else {
    await tx.shoppingListRecipeSource.create({
      data: {
        shoppingItemId,
        recipeId,
        addedQuantity,
      },
    });
  }
}

export async function getShoppingListItems(
  userId: string,
  filter?: { isChecked?: boolean; sourceRecipeId?: string },
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const items = await db.shoppingListItem.findMany({
    where: {
      userId,
      ...(filter?.isChecked !== undefined && { isChecked: filter.isChecked }),
      ...(filter?.sourceRecipeId && {
        OR: [
          { sourceRecipeId: filter.sourceRecipeId },
          { sources: { some: { recipeId: filter.sourceRecipeId } } },
        ],
      }),
    },
    include: SHOPPING_ITEM_INCLUDE,
    orderBy: [{ isChecked: 'asc' }, { createdAt: 'desc' }],
  });

  const formatted = items.map(formatShoppingItem);
  const checkedCount = formatted.filter((i: any) => i.isChecked).length;

  return {
    summary: {
      total: formatted.length,
      checkedCount,
      uncheckedCount: formatted.length - checkedCount,
    },
    items: formatted,
  };
}

export async function addShoppingItemEntry(
  userId: string,
  data: {
    ingredientId?: number;
    customName?: string;
    quantity: number;
    unit?: string;
    sourceRecipeId?: string;
    note?: string;
  },
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const { ingredientId, customName, quantity, unit, sourceRecipeId, note } = data;
  let resolvedUnit = unit ?? null;

  if (ingredientId) {
    const ingredient = await db.ingredient.findUnique({
      where: { id: ingredientId },
    });
    if (!ingredient) {
      throw new NotFoundError('Nguyên liệu không tồn tại.', ErrorCodes.INGREDIENT_NOT_FOUND);
    }
    resolvedUnit = unit ?? ingredient.standardUnit;
  }

  if (sourceRecipeId) {
    const recipe = await db.recipe.findUnique({
      where: { id: sourceRecipeId },
      select: { id: true },
    });
    if (!recipe) {
      throw new NotFoundError('Công thức nguồn không tồn tại.', ErrorCodes.RECIPE_NOT_FOUND);
    }
  }

  if (ingredientId) {
    return db.$transaction(async (tx: any) => {
      const existing = await tx.shoppingListItem.findUnique({
        where: {
          userId_ingredientId: {
            userId,
            ingredientId,
          },
        },
      });

      if (existing) {
        const nextQty = Number(((existing.quantity ?? 0) + quantity).toFixed(2));
        await tx.shoppingListItem.update({
          where: { id: existing.id },
          data: {
            quantity: nextQty,
            totalQuantity: nextQty,
            isChecked: false,
            isPurchased: false,
            ...(sourceRecipeId && !existing.sourceRecipeId ? { sourceRecipeId } : {}),
            ...(note !== undefined && { note }),
          },
        });

        if (sourceRecipeId) {
          await upsertRecipeSourceContribution(tx, existing.id, sourceRecipeId, quantity);
        }

        const refreshed = await tx.shoppingListItem.findUnique({
          where: { id: existing.id },
          include: SHOPPING_ITEM_INCLUDE,
        });

        return {
          item: formatShoppingItem(refreshed),
          aggregated: true,
        };
      }

      const created = await tx.shoppingListItem.create({
        data: {
          userId,
          ingredientId,
          customName: null,
          quantity,
          totalQuantity: quantity,
          unit: resolvedUnit,
          sourceRecipeId: sourceRecipeId ?? null,
          note: note ?? null,
        },
      });

      if (sourceRecipeId) {
        await upsertRecipeSourceContribution(tx, created.id, sourceRecipeId, quantity);
      }

      const refreshed = await tx.shoppingListItem.findUnique({
        where: { id: created.id },
        include: SHOPPING_ITEM_INCLUDE,
      });

      return {
        item: formatShoppingItem(refreshed),
        aggregated: false,
      };
    });
  }

  const created = await db.shoppingListItem.create({
    data: {
      userId,
      ingredientId: null,
      customName: customName ?? null,
      quantity,
      totalQuantity: quantity,
      unit: resolvedUnit,
      sourceRecipeId: sourceRecipeId ?? null,
      note: note ?? null,
    },
    include: SHOPPING_ITEM_INCLUDE,
  });

  return {
    item: formatShoppingItem(created),
    aggregated: false,
  };
}

export async function addMissingFromRecipeService(
  userId: string,
  recipeId: string,
  options: { subtractFridge?: boolean; servingsMultiplier?: number } = {},
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const { subtractFridge = true, servingsMultiplier = 1 } = options;

  const recipe = await db.recipe.findUnique({
    where: { id: recipeId },
    include: {
      ingredients: {
        include: { ingredient: true },
      },
    },
  });

  if (!recipe) {
    throw new NotFoundError('Công thức không tồn tại.', ErrorCodes.RECIPE_NOT_FOUND);
  }

  const fridgeMap = new Map<number, number>();
  if (subtractFridge) {
    const fridgeItems = await db.userFridgeItem.findMany({
      where: { userId },
      select: { ingredientId: true, quantity: true },
    });
    fridgeItems.forEach((f: any) => fridgeMap.set(f.ingredientId, f.quantity));
  }

  const addedItems = await db.$transaction(async (tx: any) => {
    const results: any[] = [];

    for (const ri of recipe.ingredients) {
      const requiredQty = ri.quantity * servingsMultiplier;
      const availableQty = subtractFridge ? fridgeMap.get(ri.ingredientId) ?? 0 : 0;
      const missingQty = Number((requiredQty - availableQty).toFixed(2));

      if (missingQty <= 0) continue;

      const existing = await tx.shoppingListItem.findUnique({
        where: {
          userId_ingredientId: {
            userId,
            ingredientId: ri.ingredientId,
          },
        },
      });

      let savedId: string;
      if (existing) {
        const nextQty = Number(((existing.quantity ?? 0) + missingQty).toFixed(2));
        await tx.shoppingListItem.update({
          where: { id: existing.id },
          data: {
            quantity: nextQty,
            totalQuantity: nextQty,
            isChecked: false,
            isPurchased: false,
            ...(!existing.sourceRecipeId && { sourceRecipeId: recipeId }),
          },
        });
        savedId = existing.id;
      } else {
        const created = await tx.shoppingListItem.create({
          data: {
            userId,
            ingredientId: ri.ingredientId,
            quantity: missingQty,
            totalQuantity: missingQty,
            unit: ri.ingredient.standardUnit,
            sourceRecipeId: recipeId,
            note: ri.note,
          },
        });
        savedId = created.id;
      }

      await upsertRecipeSourceContribution(tx, savedId, recipeId, missingQty);

      const saved = await tx.shoppingListItem.findUnique({
        where: { id: savedId },
        include: SHOPPING_ITEM_INCLUDE,
      });

      results.push(formatShoppingItem(saved));
    }

    return results;
  });

  return {
    recipeTitle: recipe.title,
    addedItems,
  };
}

export async function toggleShoppingItemService(
  userId: string,
  itemId: string,
  isChecked?: boolean,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const existing = await db.shoppingListItem.findFirst({
    where: { id: itemId, userId },
  });

  if (!existing) {
    throw new NotFoundError('Mục giỏ đi chợ không tồn tại.', ErrorCodes.SHOPPING_ITEM_NOT_FOUND);
  }

  const explicitValue = typeof isChecked === 'boolean' ? isChecked : !existing.isChecked;

  const updated = await db.shoppingListItem.update({
    where: { id: itemId },
    data: { isChecked: explicitValue, isPurchased: explicitValue },
    include: SHOPPING_ITEM_INCLUDE,
  });

  return formatShoppingItem(updated);
}

export async function updateShoppingItemEntry(
  userId: string,
  itemId: string,
  data: any,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const existing = await db.shoppingListItem.findFirst({
    where: { id: itemId, userId },
  });

  if (!existing) {
    throw new NotFoundError('Mục giỏ đi chợ không tồn tại.', ErrorCodes.SHOPPING_ITEM_NOT_FOUND);
  }

  const payload = {
    ...data,
    ...(data.quantity !== undefined && { totalQuantity: data.quantity }),
    ...(data.isChecked !== undefined && { isPurchased: data.isChecked }),
  };

  const updated = await db.shoppingListItem.update({
    where: { id: itemId },
    data: payload,
    include: SHOPPING_ITEM_INCLUDE,
  });

  return formatShoppingItem(updated);
}

export async function clearCheckedShoppingItemsService(
  userId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const result = await db.shoppingListItem.deleteMany({
    where: { userId, isChecked: true },
  });
  return { deletedCount: result.count };
}

export async function deleteShoppingItemEntry(
  userId: string,
  itemId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
) {
  const db: any = prismaClient;
  const existing = await db.shoppingListItem.findFirst({
    where: { id: itemId, userId },
  });

  if (!existing) {
    throw new NotFoundError('Mục giỏ đi chợ không tồn tại.', ErrorCodes.SHOPPING_ITEM_NOT_FOUND);
  }

  await db.shoppingListItem.delete({ where: { id: itemId } });
  return { message: 'Đã xóa mục khỏi giỏ đi chợ.' };
}
