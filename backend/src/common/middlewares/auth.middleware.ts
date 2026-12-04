import { Request, Response, NextFunction } from 'express';
import { firebaseAuth } from '../../config/firebase';
import { prisma } from '../../config/prisma';
import { ErrorCodes } from '../errors/error-codes';

export interface AuthRequest extends Request {
  user?: {
    id: string;
    firebaseUid: string;
    email: string;
    nickname: string | null;
    role: string;
  };
}

export const authenticate = async (
  req: AuthRequest,
  res: Response,
  next: NextFunction,
) => {
  try {
    const authHeader = req.headers.authorization;
    if (!authHeader?.startsWith('Bearer ')) {
      return res.status(401).json({
        success: false,
        errorCode: ErrorCodes.AUTH_MISSING_TOKEN,
        message: 'Vui lòng đăng nhập để tiếp tục.',
      });
    }

    const token = authHeader.split(' ')[1];

    const decodedToken = await firebaseAuth.verifyIdToken(token);

    const user = await prisma.user.findUnique({
      where: { firebaseUid: decodedToken.uid },
    });

    if (!user) {
      return res.status(401).json({
        success: false,
        errorCode: ErrorCodes.AUTH_USER_NOT_FOUND,
        message: 'Tài khoản chưa được đồng bộ trên hệ thống.',
      });
    }

    req.user = {
      id: user.id,
      firebaseUid: user.firebaseUid,
      email: user.email,
      nickname: user.nickname,
      role: user.role,
    };
    next();
  } catch (error) {
    return res.status(401).json({
      success: false,
      errorCode: ErrorCodes.AUTH_INVALID_TOKEN,
      message: 'Token không hợp lệ hoặc đã hết hạn.',
    });
  }
};

export const optionalAuthenticate = async (
  req: AuthRequest,
  _res: Response,
  next: NextFunction,
) => {
  try {
    const authHeader = req.headers.authorization;
    if (!authHeader?.startsWith('Bearer ')) {
      return next();
    }

    const token = authHeader.split(' ')[1];

    const decodedToken = await firebaseAuth.verifyIdToken(token);

    const user = await prisma.user.findUnique({
      where: { firebaseUid: decodedToken.uid },
    });

    if (user) {
      req.user = {
        id: user.id,
        firebaseUid: user.firebaseUid,
        email: user.email,
        nickname: user.nickname,
        role: user.role,
      };
    }
  } catch {
    // Bỏ qua lỗi token đối với route cho phép truy cập không cần đăng nhập
  }
  return next();
};

export const requireAdmin = (
  req: AuthRequest,
  res: Response,
  next: NextFunction,
) => {
  if (req.user?.role !== 'ADMIN') {
    return res.status(403).json({
      success: false,
      errorCode: ErrorCodes.FORBIDDEN_RESOURCE,
      message: 'Bạn không có quyền quản trị viên để thực hiện thao tác này.',
    });
  }
  return next();
};
