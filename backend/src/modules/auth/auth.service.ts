import { PrismaClient } from '@prisma/client';
import { firebaseAuth } from '../../config/firebase';
import { prisma as defaultPrisma } from '../../config/prisma';
import { BadRequestError, ErrorCodes } from '../../common/errors';

export interface GoogleAuthResult {
  user: {
    id: string;
    email: string;
    nickname: string | null;
    fullName: string;
    avatarUrl: string | null;
    bio: string | null;
    role: string;
    allergies: Array<{ id: number; name: string }>;
  };
  isNewUser: boolean;
  hasNickname: boolean;
  requireNicknameSetup: boolean;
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
    },
    create: {
      firebaseUid: uid,
      email,
      fullName: name || email.split('@')[0],
      avatarUrl: picture || null,
    },
    include: {
      allergies: {
        include: { ingredient: true },
      },
    },
  });

  return {
    user: {
      id: user.id,
      email: user.email,
      nickname: user.nickname,
      fullName: user.fullName,
      avatarUrl: user.avatarUrl,
      bio: user.bio,
      role: user.role,
      allergies: (user.allergies || []).map((a: any) => ({
        id: a.ingredient.id,
        name: a.ingredient.name,
      })),
    },
    isNewUser,
    hasNickname: Boolean(user.nickname),
    requireNicknameSetup: !user.nickname,
  };
}
