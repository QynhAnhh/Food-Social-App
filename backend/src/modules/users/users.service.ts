import { PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import {
  BadRequestError,
  NotFoundError,
  ConflictError,
  AppError,
  ErrorCodes,
} from '../../common/errors';
import {
  uploadImage,
  isStorageConfigured,
  deleteImageByUrl,
} from '../../common/services/storage.service';

export const nicknameRegex = /^[a-z0-9._]{3,30}$/;

export function isValidNicknameFormat(rawNickname: string): boolean {
  const nickname = rawNickname.trim();
  return (
    nicknameRegex.test(nickname) &&
    !nickname.startsWith('.') &&
    !nickname.endsWith('.')
  );
}

export interface UserStats {
  recipesCount: number;
  followersCount: number;
  followingCount: number;
}

export interface UserAllergyItem {
  id: number;
  name: string;
  standardUnit: string;
}

export interface UserProfileDto {
  id: string;
  email: string;
  nickname: string | null;
  fullName: string;
  avatarUrl: string | null;
  bio: string | null;
  role: string;
  stats: UserStats;
  allergies: UserAllergyItem[];
  createdAt: Date;
}

export interface UpdatedUserDto {
  id: string;
  email: string;
  nickname: string | null;
  fullName: string;
  avatarUrl: string | null;
  bio: string | null;
  allergies: UserAllergyItem[];
  updatedAt: Date;
}

export interface UpdateProfileInput {
  nickname?: string;
  fullName?: string;
  avatarUrl?: string | null;
  bio?: string | null;
  allergyIngredientIds?: number[];
}

export interface PublicUserProfileDto {
  id: string;
  nickname: string | null;
  fullName: string;
  avatarUrl: string | null;
  bio: string | null;
  stats: UserStats;
  isFollowing: boolean;
  recentRecipes: Array<{
    id: string;
    title: string;
    description: string | null;
    thumbnailUrl: string | null;
    averageRating: number;
    ratingCount: number;
    cookingTime: number;
    category: { id: number; name: string } | null;
  }>;
}

export interface CheckNicknameResult {
  nickname: string;
  isAvailable: boolean;
}

export interface SetupNicknameResult {
  id: string;
  nickname: string | null;
  fullName: string;
  updatedAt: Date;
}

export interface UploadAvatarResult {
  avatarUrl: string;
}

/**
 * Kiểm tra tính khả dụng của nickname
 */
export async function checkNicknameAvailability(
  rawNickname: string,
  currentUserId?: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<CheckNicknameResult> {
  const db: any = prismaClient;
  const nickname = rawNickname.trim();

  if (!isValidNicknameFormat(nickname)) {
    throw new BadRequestError(
      'Nickname chỉ gồm chữ thường không dấu, số, dấu chấm hoặc gạch dưới (3-30 ký tự, không bắt đầu/kết thúc bằng dấu chấm).',
      ErrorCodes.USER_INVALID_NICKNAME_FORMAT,
    );
  }

  const existing = await db.user.findFirst({
    where: {
      nickname: {
        equals: nickname,
        mode: 'insensitive',
      },
      ...(currentUserId ? { NOT: { id: currentUserId } } : {}),
    },
    select: { id: true },
  });

  return {
    nickname,
    isAvailable: !existing,
  };
}

/**
 * Thiết lập nickname lần đầu cho người dùng sau khi đăng nhập Google
 */
export async function setupNicknameService(
  userId: string,
  currentNickname: string | null | undefined,
  nickname: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<SetupNicknameResult> {
  const db: any = prismaClient;

  if (currentNickname) {
    throw new BadRequestError(
      'Tài khoản đã có nickname, không được phép gọi lại API này.',
      ErrorCodes.NICKNAME_ALREADY_SET,
    );
  }

  const taken = await db.user.findFirst({
    where: {
      nickname: {
        equals: nickname,
        mode: 'insensitive',
      },
      NOT: { id: userId },
    },
  });

  if (taken) {
    throw new ConflictError(
      'Nickname này đã được sử dụng. Vui lòng chọn nickname khác.',
      ErrorCodes.DUPLICATE_NICKNAME,
    );
  }

  const updated = await db.user.update({
    where: { id: userId },
    data: { nickname },
  });

  return {
    id: updated.id,
    nickname: updated.nickname,
    fullName: updated.fullName,
    updatedAt: updated.updatedAt,
  };
}

/**
 * Lấy thông tin hồ sơ của tài khoản đang đăng nhập kèm thống kê
 */
export async function getUserProfileService(
  userId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<UserProfileDto> {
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
    throw new NotFoundError(
      'Không tìm thấy thông tin người dùng trong cơ sở dữ liệu.',
      ErrorCodes.USER_NOT_FOUND,
    );
  }

  const [recipesCount, followersCount, followingCount] = await Promise.all([
    db.recipe.count({ where: { authorId: userId } }),
    db.follow.count({ where: { followingId: userId } }),
    db.follow.count({ where: { followerId: userId } }),
  ]);

  return {
    id: user.id,
    email: user.email,
    nickname: user.nickname,
    fullName: user.fullName,
    avatarUrl: user.avatarUrl,
    bio: user.bio,
    role: user.role,
    stats: {
      recipesCount,
      followersCount,
      followingCount,
    },
    allergies: (user.allergies || []).map((a: any) => ({
      id: a.ingredient.id,
      name: a.ingredient.name,
      standardUnit: a.ingredient.standardUnit,
    })),
    createdAt: user.createdAt,
  };
}

/**
 * Cập nhật hồ sơ cá nhân và danh sách dị ứng
 */
export async function updateUserProfileService(
  userId: string,
  data: UpdateProfileInput,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<UpdatedUserDto> {
  const db: any = prismaClient;
  const { nickname, fullName, avatarUrl, bio, allergyIngredientIds } = data;

  // Kiểm tra nickname đã được người khác sử dụng chưa
  if (nickname) {
    const taken = await db.user.findFirst({
      where: {
        nickname: {
          equals: nickname,
          mode: 'insensitive',
        },
        NOT: { id: userId },
      },
    });

    if (taken) {
      throw new ConflictError(
        'Nickname này đã được sử dụng, vui lòng chọn tên khác.',
        ErrorCodes.USER_NICKNAME_TAKEN,
      );
    }
  }

  // Cập nhật thông tin và danh sách dị ứng trong transaction
  const updatedUser = await db.$transaction(async (tx: any) => {
    if (allergyIngredientIds !== undefined) {
      await tx.userAllergy.deleteMany({
        where: { userId },
      });

      if (allergyIngredientIds.length > 0) {
        await tx.userAllergy.createMany({
          data: allergyIngredientIds.map((ingredientId: number) => ({
            userId,
            ingredientId,
          })),
          skipDuplicates: true,
        });
      }
    }

    return tx.user.update({
      where: { id: userId },
      data: {
        ...(nickname !== undefined && { nickname }),
        ...(fullName !== undefined && { fullName }),
        ...(avatarUrl !== undefined && { avatarUrl }),
        ...(bio !== undefined && { bio }),
      },
      include: {
        allergies: {
          include: { ingredient: true },
        },
      },
    });
  });

  return {
    id: updatedUser.id,
    email: updatedUser.email,
    nickname: updatedUser.nickname,
    fullName: updatedUser.fullName,
    avatarUrl: updatedUser.avatarUrl,
    bio: updatedUser.bio,
    allergies: (updatedUser.allergies || []).map((a: any) => ({
      id: a.ingredient.id,
      name: a.ingredient.name,
      standardUnit: a.ingredient.standardUnit,
    })),
    updatedAt: updatedUser.updatedAt,
  };
}

/**
 * Lấy hồ sơ công khai của một người dùng theo nickname
 */
export async function getPublicProfileService(
  nickname: string,
  currentUserId?: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<PublicUserProfileDto> {
  const db: any = prismaClient;
  const trimmed = nickname.trim();

  const user = await db.user.findFirst({
    where: {
      nickname: {
        equals: trimmed,
        mode: 'insensitive',
      },
    },
    include: {
      allergies: {
        include: { ingredient: true },
      },
    },
  });

  if (!user) {
    throw new NotFoundError(
      'Không tìm thấy thông tin người dùng trong cơ sở dữ liệu',
      ErrorCodes.USER_NOT_FOUND,
    );
  }

  const [recipesCount, followersCount, followingCount, recentRecipes, isFollowing] =
    await Promise.all([
      db.recipe.count({ where: { authorId: user.id, status: 'PUBLISHED' } }),
      db.follow.count({ where: { followingId: user.id } }),
      db.follow.count({ where: { followerId: user.id } }),
      db.recipe.findMany({
        where: { authorId: user.id, status: 'PUBLISHED' },
        take: 10,
        orderBy: { createdAt: 'desc' },
        include: {
          category: true,
        },
      }),
      currentUserId && currentUserId !== user.id
        ? db.follow
            .findUnique({
              where: {
                followerId_followingId: {
                  followerId: currentUserId,
                  followingId: user.id,
                },
              },
            })
            .then(Boolean)
        : Promise.resolve(false),
    ]);

  return {
    id: user.id,
    nickname: user.nickname,
    fullName: user.fullName,
    avatarUrl: user.avatarUrl,
    bio: user.bio,
    stats: {
      recipesCount,
      followersCount,
      followingCount,
    },
    isFollowing,
    recentRecipes: recentRecipes.map((r: any) => ({
      id: r.id,
      title: r.title,
      description: r.description,
      thumbnailUrl: r.thumbnailUrl,
      averageRating: Number(r.averageRating),
      ratingCount: r.ratingCount,
      cookingTime: r.cookingTime,
      category: r.category ? { id: r.category.id, name: r.category.name } : null,
    })),
  };
}

/**
 * Lấy danh sách nguyên liệu dị ứng của người dùng
 */
export async function getUserAllergiesService(
  userId: string,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<UserAllergyItem[]> {
  const db: any = prismaClient;
  const allergies = await db.userAllergy.findMany({
    where: { userId },
    include: { ingredient: true },
    orderBy: { ingredientId: 'asc' },
  });

  return allergies.map((a: any) => ({
    id: a.ingredient.id,
    name: a.ingredient.name,
    standardUnit: a.ingredient.standardUnit,
  }));
}

/**
 * Cập nhật danh sách nguyên liệu dị ứng của người dùng
 */
export async function updateUserAllergiesService(
  userId: string,
  ingredientIds: number[],
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<{ totalAllergies: number; ingredientIds: number[] }> {
  const db: any = prismaClient;

  await db.$transaction(async (tx: any) => {
    await tx.userAllergy.deleteMany({
      where: { userId },
    });

    if (ingredientIds.length > 0) {
      await tx.userAllergy.createMany({
        data: ingredientIds.map((ingredientId: number) => ({
          userId,
          ingredientId,
        })),
        skipDuplicates: true,
      });
    }
  });

  return {
    totalAllergies: ingredientIds.length,
    ingredientIds,
  };
}

/**
 * Upload ảnh đại diện người dùng lên Cloudinary
 */
export async function uploadAvatarService(
  userId: string,
  file: { buffer: Buffer; mimetype: string },
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<UploadAvatarResult> {
  const db: any = prismaClient;

  if (!isStorageConfigured()) {
    throw new AppError(
      503,
      ErrorCodes.INTERNAL_SERVER_ERROR,
      'Chức năng upload ảnh đại diện hiện chưa được cấu hình.',
    );
  }

  const allowedMimeTypes = ['image/jpeg', 'image/png', 'image/webp'];
  if (!allowedMimeTypes.includes(file.mimetype)) {
    throw new BadRequestError(
      'Chỉ chấp nhận định dạng ảnh JPG, PNG hoặc WEBP.',
      ErrorCodes.INVALID_FILE_TYPE,
    );
  }

  const publicId = `${userId}_${Date.now()}`;
  const publicUrl = await uploadImage(file.buffer, {
    folder: 'avatars',
    publicId,
  });

  const previousUser = await db.user.findUnique({
    where: { id: userId },
    select: { avatarUrl: true },
  });

  await db.user.update({
    where: { id: userId },
    data: { avatarUrl: publicUrl },
  });

  if (previousUser?.avatarUrl && previousUser.avatarUrl !== publicUrl) {
    void deleteImageByUrl(previousUser.avatarUrl);
  }

  return { avatarUrl: publicUrl };
}
