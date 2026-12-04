import { Request, Response } from 'express';
import { z } from 'zod';
import { ErrorCodes } from '../../common/errors';
import * as authService from './auth.service';

const googleLoginSchema = z.object({
  idToken: z.string().min(1, 'idToken không được để trống'),
});

const adminLoginSchema = z.object({
  email: z.string().min(1, 'Vui lòng nhập email quản trị'),
  password: z.string().min(1, 'Vui lòng nhập mật khẩu'),
});

export const adminLogin = async (req: Request, res: Response) => {
  const parsed = adminLoginSchema.safeParse(req.body);
  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  const data = await authService.loginAdminService(parsed.data.email, parsed.data.password);

  return res.status(200).json({
    success: true,
    message: 'Đăng nhập quản trị thành công.',
    data,
  });
};

export const googleLogin = async (req: Request, res: Response) => {
  const parsed = googleLoginSchema.safeParse(req.body);

  if (!parsed.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parsed.error.errors[0].message,
    });
  }

  try {
    const { idToken } = parsed.data;
    const data = await authService.loginWithGoogleService(idToken);

    return res.status(200).json({
      success: true,
      message: 'Đăng nhập thành công.',
      data,
    });
  } catch (error: any) {
    if (error?.errorCode === ErrorCodes.AUTH_EMAIL_REQUIRED) {
      return res.status(400).json({
        success: false,
        errorCode: error.errorCode,
        message: error.message,
      });
    }

    console.error('Loi dang nhap Google:', error);
    return res.status(401).json({
      success: false,
      errorCode: ErrorCodes.AUTH_INVALID_GOOGLE_TOKEN,
      message: 'Token Google không hợp lệ hoặc đã hết hạn.',
    });
  }
};
