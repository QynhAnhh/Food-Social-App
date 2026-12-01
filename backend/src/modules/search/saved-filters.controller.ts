import { Response } from 'express';
import { z } from 'zod';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ErrorCodes } from '../../common/errors';
import * as savedFilterService from './saved-filter.service';

const savedFilterSchema = z.object({
  name: z.string().trim().min(1, 'Tên bộ lọc không được để trống').max(60),
  categoryId: z.number().int().positive().nullable().optional(),
  dietaryRegimeIds: z.array(z.number().int().positive()).optional().default([]),
  maxCookingTime: z.number().int().positive().nullable().optional(),
  minRating: z.number().min(0).max(5).nullable().optional(),
  excludeAllergies: z.boolean().optional().default(false),
  sortBy: z.enum(['newest', 'rating', 'cooking_time']).nullable().optional(),
  isDefault: z.boolean().optional().default(false),
});

const updateSavedFilterSchema = savedFilterSchema.partial();

// GET /api/v1/saved-filters
export const getSavedFilters = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const filters = await savedFilterService.getUserSavedFilters(userId);

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách bộ lọc cá nhân thành công.',
    data: filters,
  });
};

// POST /api/v1/saved-filters
export const createSavedFilter = async (req: AuthRequest, res: Response) => {
  const parsed = savedFilterSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const userId = req.user!.id;
  const created = await savedFilterService.createSavedFilter(userId, parsed.data);

  return res.status(201).json({
    success: true,
    message: 'Lưu bộ lọc cá nhân thành công.',
    data: created,
  });
};

// PUT /api/v1/saved-filters/:id
export const updateSavedFilter = async (req: AuthRequest, res: Response) => {
  const parsed = updateSavedFilterSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const userId = req.user!.id;
  const filterId = String(req.params.id);
  const updated = await savedFilterService.updateSavedFilter(userId, filterId, parsed.data);

  return res.status(200).json({
    success: true,
    message: 'Cập nhật bộ lọc thành công.',
    data: updated,
  });
};

// PATCH /api/v1/saved-filters/:id/default
export const setDefaultSavedFilter = async (
  req: AuthRequest,
  res: Response,
) => {
  const userId = req.user!.id;
  const filterId = String(req.params.id);
  const updated = await savedFilterService.setDefaultSavedFilter(userId, filterId);

  return res.status(200).json({
    success: true,
    message: 'Đã đặt bộ lọc làm mặc định.',
    data: updated,
  });
};

// DELETE /api/v1/saved-filters/:id
export const deleteSavedFilter = async (req: AuthRequest, res: Response) => {
  const userId = req.user!.id;
  const filterId = String(req.params.id);
  await savedFilterService.deleteSavedFilter(userId, filterId);

  return res.status(200).json({
    success: true,
    message: 'Đã xóa bộ lọc cá nhân.',
  });
};
