import { Request, Response } from 'express';
import { z } from 'zod';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ForbiddenError, ErrorCodes } from '../../common/errors';
import {
  getRemoteConfigService,
  updateRemoteConfigParamService,
} from './remote-config.service';

const updateConfigSchema = z.object({
  key: z.string().trim().min(1).max(64),
  value: z.union([z.string(), z.number(), z.boolean()]),
  description: z.string().max(256).optional(),
});

// GET /api/v1/remote-config (Public — trả về toàn bộ cặp key-value mặc định hiện tại)
export const getRemoteConfig = async (_req: Request, res: Response) => {
  const result = await getRemoteConfigService();

  return res.status(200).json({
    success: true,
    message: 'Lấy cấu hình Remote Config thành công.',
    data: result,
  });
};

// PUT /api/v1/remote-config (Chỉ ADMIN cập nhật & publish cấu hình từ xa)
export const updateRemoteConfigParam = async (
  req: AuthRequest,
  res: Response,
) => {
  if (req.user?.role !== 'ADMIN') {
    throw new ForbiddenError(
      'Chỉ quản trị viên mới có quyền thay đổi Remote Config.',
      ErrorCodes.FORBIDDEN_RESOURCE,
    );
  }

  const parsed = updateConfigSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const result = await updateRemoteConfigParamService(parsed.data);

  return res.status(200).json({
    success: true,
    message: `Đã cập nhật và publish cấu hình "${result.key}".`,
    data: result,
  });
};
