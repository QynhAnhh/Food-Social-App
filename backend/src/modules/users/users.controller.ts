import { Response } from 'express';
import multer from 'multer';
import { z } from 'zod';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { ErrorCodes } from '../../common/errors';
import { BadRequestError } from '../../common/errors/app-error';
import {
  nicknameRegex,
  checkNicknameAvailability,
  setupNicknameService,
  getUserProfileService,
  updateUserProfileService,
  getPublicProfileService,
  getUserAllergiesService,
  updateUserAllergiesService,
  uploadAvatarService,
} from './users.service';

const upload = multer({
  storage: multer.memoryStorage(),
  limits: { fileSize: 5 * 1024 * 1024 }, // Giới hạn 5MB
  fileFilter: (_req, file, cb) => {
    if (file.mimetype.startsWith('image/')) {
      cb(null, true);
    } else {
      cb(new BadRequestError('Chỉ cho phép tải lên tệp hình ảnh.', ErrorCodes.INVALID_FILE_TYPE));
    }
  },
});

const setupNicknameSchema = z.object({
  nickname: z
    .string()
    .min(3, 'Nickname phải có tối thiểu 3 ký tự.')
    .max(30, 'Nickname không được vượt quá 30 ký tự.')
    .regex(
      /^[a-z0-9._]+$/,
      'Nickname chỉ được chứa chữ thường, số, dấu chấm và dấu gạch dưới.',
    )
    .refine(
      (val) => !val.startsWith('.') && !val.endsWith('.'),
      'Nickname không được bắt đầu hoặc kết thúc bằng dấu chấm.',
    ),
});

const updateProfileSchema = z.object({
  nickname: z
    .string()
    .regex(
      nicknameRegex,
      'Nickname chỉ chứa chữ cái, số, dấu chấm hoặc gạch dưới (3-20 ký tự)',
    )
    .optional(),

  fullName: z
    .string()
    .min(1, 'Họ tên không được để trống')
    .max(80)
    .optional(),

  avatarUrl: z
    .string()
    .url('Đường dẫn avatar không hợp lệ')
    .nullable()
    .optional(),

  bio: z
    .string()
    .max(300, 'Tiểu sử tối đa 300 ký tự')
    .nullable()
    .optional(),

  allergyIngredientIds: z
    .array(z.number().int().positive())
    .optional(),
});

const updateAllergiesSchema = z.object({
  ingredientIds: z.array(z.number().int().positive()),
});

// GET /api/v1/users/check-nickname?nickname=chef_nhat
export const checkNickname = async (
  req: AuthRequest,
  res: Response,
) => {
  const result = await checkNicknameAvailability(
    String(req.query.nickname || ''),
    req.user?.id,
  );

  return res.status(200).json({
    success: true,
    message: result.isAvailable
      ? 'Nickname khả dụng.'
      : 'Nickname đã có người sử dụng.',
    data: result,
  });
};

// POST /api/v1/users/setup-nickname
export const setupNickname = async (
  req: AuthRequest,
  res: Response,
) => {
  const parsed = setupNicknameSchema.safeParse(req.body);

  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.INVALID_NICKNAME_FORMAT,
      message: parsed.error.errors[0].message,
    });
  }

  const result = await setupNicknameService(
    req.user!.id,
    req.user!.nickname,
    parsed.data.nickname,
  );

  return res.status(200).json({
    success: true,
    message: 'Thiết lập nickname thành công',
    data: result,
  });
};

// GET /api/v1/users/me
export const getMe = async (
  req: AuthRequest,
  res: Response,
) => {
  const profile = await getUserProfileService(req.user!.id);

  return res.status(200).json({
    success: true,
    message: 'Lấy thông tin hồ sơ thành công',
    data: profile,
  });
};

// PUT /api/v1/users/me & PUT /api/v1/users/profile
export const updateProfile = async (
  req: AuthRequest,
  res: Response,
) => {
  const parsed = updateProfileSchema.safeParse(req.body);

  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const profile = await updateUserProfileService(req.user!.id, parsed.data);

  return res.status(200).json({
    success: true,
    message: 'Cập nhật hồ sơ thành công.',
    data: profile,
  });
};

// GET /api/v1/users/:nickname - xem hồ sơ công khai của đầu bếp
export const getUserByNickname = async (
  req: AuthRequest,
  res: Response,
) => {
  const nickname = String(req.params.nickname || '').trim();
  const profile = await getPublicProfileService(nickname, req.user?.id);

  return res.status(200).json({
    success: true,
    message: 'Lấy thông tin hồ sơ công khai thành công',
    data: profile,
  });
};

// GET /api/v1/users/me/allergies - lấy danh sách nguyên liệu dị ứng
export const getMyAllergies = async (
  req: AuthRequest,
  res: Response,
) => {
  const allergies = await getUserAllergiesService(req.user!.id);

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách dị ứng thành công',
    data: allergies,
  });
};

// PUT /api/v1/users/me/allergies - cập nhật toàn bộ danh sách dị ứng
export const updateMyAllergies = async (
  req: AuthRequest,
  res: Response,
) => {
  const parsed = updateAllergiesSchema.safeParse(req.body);

  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const result = await updateUserAllergiesService(
    req.user!.id,
    parsed.data.ingredientIds,
  );

  return res.status(200).json({
    success: true,
    message: 'Cập nhật danh sách dị ứng thành công',
    data: result,
  });
};

// POST /api/v1/users/avatar
// Multipart Form-Data: field "avatar"
export const uploadAvatar = async (
  req: AuthRequest,
  res: Response,
) => {
  if (!req.file) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.FILE_REQUIRED,
      message: 'Vui lòng đính kèm file ảnh trong trường "avatar".',
    });
  }

  const result = await uploadAvatarService(req.user!.id, req.file);

  return res.status(200).json({
    success: true,
    message: 'Tải ảnh đại diện thành công.',
    data: result,
  });
};

// Export middleware upload để routes sử dụng
export { upload };
