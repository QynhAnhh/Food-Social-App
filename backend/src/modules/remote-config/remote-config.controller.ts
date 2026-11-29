import { Request, Response } from 'express';
import { z } from 'zod';
import { firebaseRemoteConfig } from '../../config/firebase';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ErrorCodes } from '../../common/errors';

const updateConfigSchema = z.object({
  key: z.string().trim().min(1).max(64),
  value: z.union([z.string(), z.number(), z.boolean()]),
  description: z.string().max(256).optional(),
});

// GET /api/v1/remote-config (Public — trả về toàn bộ cặp key-value mặc định hiện tại)
export const getRemoteConfig = async (_req: Request, res: Response) => {
  const template = await firebaseRemoteConfig.getTemplate();
  const config: Record<string, string> = {};

  for (const [key, param] of Object.entries(template.parameters)) {
    const defaultVal = param.defaultValue as { value?: string } | undefined;
    if (defaultVal?.value !== undefined) {
      config[key] = defaultVal.value;
    }
  }

  return res.status(200).json({
    success: true,
    message: 'Lấy cấu hình Remote Config thành công.',
    data: {
      versionNumber: template.version?.versionNumber ?? null,
      config,
    },
  });
};

// PUT /api/v1/remote-config (Chỉ ADMIN cập nhật & publish cấu hình từ xa)
export const updateRemoteConfigParam = async (
  req: AuthRequest,
  res: Response,
) => {
  if (req.user?.role !== 'ADMIN') {
    return res.status(403).json({
      success: false,
      errorCode: ErrorCodes.FORBIDDEN_RESOURCE,
      message: 'Chỉ quản trị viên mới có quyền thay đổi Remote Config.',
    });
  }

  const parsed = updateConfigSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const { key, value, description } = parsed.data;
  const template = await firebaseRemoteConfig.getTemplate();

  template.parameters[key] = {
    defaultValue: { value: String(value) },
    ...(description ? { description } : {}),
  };

  const validated = await firebaseRemoteConfig.validateTemplate(template);
  const published = await firebaseRemoteConfig.publishTemplate(validated);

  return res.status(200).json({
    success: true,
    message: `Đã cập nhật và publish cấu hình "${key}".`,
    data: {
      versionNumber: published.version?.versionNumber ?? null,
      key,
      value: String(value),
    },
  });
};