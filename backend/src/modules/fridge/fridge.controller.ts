import { Response } from 'express';
import { z } from 'zod';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ErrorCodes } from '../../common/errors';
import * as fridgeService from './fridge.service';

const addFridgeItemSchema = z.object({
  ingredientId: z.number().int().positive(),
  quantity: z.number().positive('Số lượng phải lớn hơn 0'),
  expiryDate: z.string().datetime().nullable().optional(),
});

const updateFridgeItemSchema = z.object({
  quantity: z.number().positive('Số lượng phải lớn hơn 0'),
  expiryDate: z.string().datetime().nullable().optional(),
});

// GET /api/v1/fridge/items
// Lấy danh sách nguyên liệu trong tủ lạnh
export const getFridgeItems = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const items = await fridgeService.getFridgeItemsService(userId);

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách nguyên liệu tủ lạnh thành công.',
    data: items,
  });
};

// POST /api/v1/fridge/items
// Thêm hoặc cập nhật nguyên liệu trong tủ lạnh
export const addFridgeItem = async (req: AuthRequest, res: Response) => {
  const parsed = addFridgeItemSchema.safeParse(req.body);

  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const userId = req.user!.id;
  const data = await fridgeService.addFridgeItemService(userId, parsed.data);

  return res.status(201).json({
    success: true,
    message: 'Đã lưu nguyên liệu vào tủ lạnh.',
    data,
  });
};

// PUT /api/v1/fridge/items/:id
// Sửa định lượng và hạn sử dụng nguyên liệu
export const updateFridgeItem = async (req: AuthRequest, res: Response) => {
  const parsed = updateFridgeItemSchema.safeParse(req.body);

  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const userId = req.user!.id;
  const itemId = String(req.params.id);
  const data = await fridgeService.updateFridgeItemService(userId, itemId, parsed.data);

  return res.status(200).json({
    success: true,
    message: 'Cập nhật nguyên liệu thành công.',
    data,
  });
};

// DELETE /api/v1/fridge/items/:id
// Xóa nguyên liệu khỏi tủ lạnh
export const deleteFridgeItem = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const itemId = String(req.params.id);
  const data = await fridgeService.deleteFridgeItemService(userId, itemId);

  return res.status(200).json({
    success: true,
    message: 'Đã xóa nguyên liệu khỏi tủ lạnh.',
    data,
  });
};

// GET /api/v1/fridge/recommendations
// Gợi ý công thức từ nguyên liệu trong tủ lạnh (Task FSA-23)
export const getFridgeRecommendations = async (
  req: AuthRequest,
  res: Response,
) => {
  const userId = req.user!.id;
  const result = await fridgeService.getFridgeRecommendationsService(userId);

  return res.status(200).json({
    success: true,
    message: result.message,
    data: result.data,
  });
};
