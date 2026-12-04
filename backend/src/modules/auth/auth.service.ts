import { PrismaClient } from '@prisma/client';
import { firebaseAuth } from '../../config/firebase';
import { prisma as defaultPrisma } from '../../config/prisma';
import { BadRequestError, ErrorCodes, NotFoundError } from '../../common/errors';

export interface AuthUserProfile {
  id: string;
  email: string;
  nickname: string | null;
  fullName: string;
  avatarUrl: string | null;
  bio: string | null;
  role: string;
  allergies: Array<{ id: number; name: string }>;
}

export interface GoogleAuthResult {
  user: AuthUserProfile;
  isNewUser: boolean;
  hasNickname: boolean;
  requireNicknameSetup: boolean;
}

/**
 * Danh sách email được tự động cấp quyền ADMIN khi đăng nhập Google (biến môi trường ADMIN_EMAILS,
 * phân tách bằng dấu phẩy). Chỉ dùng để "bootstrap" admin đầu tiên; quyền ADMIN cũng có thể
 * được gán trực tiếp trong DB (users.role = 'ADMIN'). Email không nằm trong danh sách sẽ KHÔNG bị hạ quyền.
 */
export function getBootstrapAdminEmails(): Set<string> {
  return new Set(
    (process.env.ADMIN_EMAILS || '')
      .split(',')
      .map((e) => e.trim().toLowerCase())
      .filter(Boolean),
  );
}

function toAuthUserProfile(user: any): AuthUserProfile {
  return {
    id: user.id,
    email: user.email,
    nickname: user.nickname,
    fullName: user.fullName,
    avatarUrl: user.avatarUrl ?? null,
    bio: user.bio ?? null,
    role: user.role,
    allergies: (user.allergies || []).map((a: any) => ({
      id: a.ingredient.id,
      name: a.ingredient.name,
    })),
  };
}

/**
 * Xử lý xác thực Google ID Token và đồng bộ tài khoản người dùng
 */
export async function loginWithGoogleService(
  idToken: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<GoogleAuthResult> {
  const db: any = prismaClient;

  // Xác thực Firebase ID Token
  const decoded = await firebaseAuth.verifyIdToken(idToken);
  const { uid, email, name, picture } = decoded;

  if (!email) {
    throw new BadRequestError('Tài khoản Google không cung cấp địa chỉ email.', ErrorCodes.AUTH_EMAIL_REQUIRED);
  }

  // Chỉ tự cấp quyền ADMIN cho email đã được Google xác minh và nằm trong ADMIN_EMAILS
  const shouldPromoteToAdmin =
    decoded.email_verified === true && getBootstrapAdminEmails().has(email.trim().toLowerCase());

  // Tìm người dùng đã tồn tại
  const existingUser = await db.user.findUnique({
    where: { firebaseUid: uid },
    include: {
      allergies: {
        include: { ingredient: true },
      },
    },
  });

  const isNewUser = !existingUser;

  // Tạo mới hoặc cập nhật người dùng
  const user = await db.user.upsert({
    where: { firebaseUid: uid },
    update: {
      email,
      ...(existingUser && !existingUser.avatarUrl ? { avatarUrl: picture } : {}),
      ...(shouldPromoteToAdmin ? { role: 'ADMIN' } : {}),
    },
    create: {
      firebaseUid: uid,
      email,
      fullName: name || email.split('@')[0],
      avatarUrl: picture || null,
      ...(shouldPromoteToAdmin ? { role: 'ADMIN' } : {}),
    },
    include: {
      allergies: {
        include: { ingredient: true },
      },
    },
  });

  return {
    user: toAuthUserProfile(user),
    isNewUser,
    hasNickname: Boolean(user.nickname),
    requireNicknameSetup: !user.nickname,
  };
}

/**
 * Lấy hồ sơ của người dùng đang đăng nhập (dùng cho GET /api/v1/auth/me).
 * Admin Dashboard dùng API này để khôi phục phiên và kiểm tra quyền ADMIN.
 */
export async function getCurrentUserService(
  userId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<AuthUserProfile> {
  const db: any = prismaClient;
  const user = await db.user.findUnique({
    where: { id: userId },
    include: {
      allergies: {
        include: { ingredient: true },
      },
    },
  });

  if (!user) {
    throw new NotFoundError('Không tìm thấy tài khoản người dùng.', ErrorCodes.AUTH_USER_NOT_FOUND);
  }

  return toAuthUserProfile(user);
}
