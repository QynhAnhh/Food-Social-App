import { Response } from 'express';
import { z } from 'zod';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ErrorCodes } from '../../common/errors';
import * as shoppingListService from './shopping-list.service';

const addItemSchema = z
  .object({
    ingredientId: z.number().int().positive().optional(),
    customName: z.string().trim().min(1).max(100).optional(),
    quantity: z.number().positive('Số lượng phải lớn hơn 0').default(1),
    unit: z.string().trim().max(30).optional(),
    sourceRecipeId: z.string().uuid().optional(),
    note: z.string().trim().max(200).optional(),
  })
  .refine((d) => Boolean(d.ingredientId || d.customName), {
    message: 'Phải cung cấp ingredientId hoặc customName.',
  });

const updateItemSchema = z.object({
  quantity: z.number().positive().optional(),
  unit: z.string().trim().max(30).nullable().optional(),
  note: z.string().trim().max(200).nullable().optional(),
  isChecked: z.boolean().optional(),
});

const addFromRecipeSchema = z.object({
  subtractFridge: z.boolean().optional().default(true),
  servingsMultiplier: z.number().positive().optional().default(1),
});

// GET /api/v1/shopping-list?isChecked=true|false&sourceRecipeId=uuid
export const getShoppingList = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const isCheckedQuery = req.query.isChecked;
  const sourceRecipeId = req.query.sourceRecipeId
    ? String(req.query.sourceRecipeId)
    : undefined;

  const data = await shoppingListService.getShoppingListItems(userId, {
    isChecked: isCheckedQuery !== undefined ? String(isCheckedQuery) === 'true' : undefined,
    sourceRecipeId,
  });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách đi chợ thành công.',
    data,
  });
};

// POST /api/v1/shopping-list
export const addShoppingItem = async (req: AuthRequest, res: Response) => {
  const parsed = addItemSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const userId = req.user!.id;
  const { item, aggregated } = await shoppingListService.addShoppingItemEntry(userId, parsed.data);

  return res.status(aggregated ? 200 : 201).json({
    success: true,
    message: aggregated
      ? 'Đã cộng dồn số lượng vào giỏ đi chợ.'
      : 'Thêm nguyên liệu vào giỏ đi chợ thành công.',
    data: item,
  });
};

// POST /api/v1/shopping-list/from-recipe/:recipeId
export const addMissingFromRecipe = async (req: AuthRequest, res: Response) => {
  const parsed = addFromRecipeSchema.safeParse(req.body ?? {});
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const userId = req.user!.id;
  const recipeId = String(req.params.recipeId);
  const { recipeTitle, addedItems } = await shoppingListService.addMissingFromRecipeService(
    userId,
    recipeId,
    parsed.data,
  );

  return res.status(201).json({
    success: true,
    message:
      addedItems.length > 0
        ? `Đã thêm ${addedItems.length} nguyên liệu từ "${recipeTitle}" vào giỏ đi chợ.`
        : 'Bạn đã có đủ nguyên liệu trong tủ lạnh cho món này.',
    data: addedItems,
  });
};

// PATCH /api/v1/shopping-list/:id/toggle
export const toggleShoppingItem = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const itemId = String(req.params.id);
  const isChecked = typeof req.body?.isChecked === 'boolean' ? req.body.isChecked : undefined;

  const item = await shoppingListService.toggleShoppingItemService(userId, itemId, isChecked);

  return res.status(200).json({
    success: true,
    message: item.isChecked
      ? 'Đã đánh dấu đã mua.'
      : 'Đã bỏ đánh dấu đã mua.',
    data: item,
  });
};

// PATCH /api/v1/shopping-list/:id
export const updateShoppingItem = async (req: AuthRequest, res: Response) => {
  const parsed = updateItemSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const userId = req.user!.id;
  const itemId = String(req.params.id);
  const updated = await shoppingListService.updateShoppingItemEntry(userId, itemId, parsed.data);

  return res.status(200).json({
    success: true,
    message: 'Cập nhật mục đi chợ thành công.',
    data: updated,
  });
};

// DELETE /api/v1/shopping-list/checked
export const clearCheckedShoppingItems = async (
  req: AuthRequest,
  res: Response,
) => {
  const userId = req.user!.id;
  const { deletedCount } = await shoppingListService.clearCheckedShoppingItemsService(userId);

  return res.status(200).json({
    success: true,
    message: `Đã xóa ${deletedCount} mục đã mua khỏi giỏ đi chợ.`,
    data: { deletedCount },
  });
};

// DELETE /api/v1/shopping-list/:id
export const deleteShoppingItem = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const itemId = String(req.params.id);
  const { message } = await shoppingListService.deleteShoppingItemEntry(userId, itemId);

  return res.status(200).json({
    success: true,
    message,
  });
};
