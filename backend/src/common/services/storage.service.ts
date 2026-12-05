import { UploadApiResponse } from 'cloudinary';
import { cloudinary, isCloudinaryConfigured } from '../../config/cloudinary';
import { moderateImageBuffer } from './content-moderation.service';
import { BadRequestError, AppError } from '../errors/app-error';
import { ErrorCodes } from '../errors/error-codes';

export interface UploadImageOptions {
  folder: string;
  publicId?: string;
  transformation?: any[];
  skipModeration?: boolean;
}

export const OWNED_UPLOAD_FOLDERS = ['food-social/', 'recipe-comments/', 'avatars/'] as const;

export const isStorageConfigured = (): boolean => {
  return isCloudinaryConfigured();
};

/**
 * Chỉ khi MODERATION_FAIL_OPEN=true mới cho phép upload tiếp tục lúc model kiểm duyệt gặp sự cố.
 * Mặc định là fail-closed: không kiểm duyệt được thì không upload.
 */
export const isModerationFailOpen = (): boolean =>
  String(process.env.MODERATION_FAIL_OPEN || '').trim().toLowerCase() === 'true';

/**
 * Kiểm duyệt ảnh và ném lỗi phù hợp nếu không được phép upload.
 */
export const assertImageIsSafe = async (buffer: Buffer): Promise<void> => {
  const moderation = await moderateImageBuffer(buffer);
  if (moderation.isSafe) return;

  if (moderation.failure === 'INVALID_IMAGE') {
    throw new BadRequestError(
      moderation.reason || 'Tệp tải lên không phải hình ảnh hợp lệ.',
      ErrorCodes.INVALID_FILE_TYPE,
    );
  }

  if (moderation.failure === 'MODEL_UNAVAILABLE') {
    if (isModerationFailOpen()) {
      console.warn('[ContentModeration] MODERATION_FAIL_OPEN=true: cho phép upload khi model lỗi.');
      return;
    }
    throw new AppError(
      503,
      ErrorCodes.MODERATION_UNAVAILABLE,
      moderation.reason || 'Hệ thống kiểm duyệt hình ảnh tạm thời không khả dụng.',
    );
  }

  throw new BadRequestError(
    moderation.reason || 'Hình ảnh vi phạm chính sách nội dung (chứa hình ảnh không phù hợp).',
    ErrorCodes.CONTENT_VIOLATION,
    moderation.scores ? [moderation.scores] : [],
  );
};

/**
 * Trích xuất publicId từ một URL ảnh Cloudinary nếu hợp lệ.
 */
export const extractPublicIdFromUrl = (url?: string | null): string | null => {
  if (!url || !url.includes('cloudinary.com')) return null;
  let pathname = url;
  try {
    pathname = new URL(url.trim()).pathname;
  } catch {
    // Fallback to raw string if not a full URL
  }
  const match = pathname.match(/\/upload\/(?:v\d+\/)?(.+?)(?:\.[^/.]+)?$/);
  return match ? match[1] : null;
};

/**
 * Kiểm tra URL ảnh có thuộc tài khoản Cloudinary và thư mục upload hợp lệ của ứng dụng hay không.
 */
export const isOwnedUploadUrl = (url?: string | null): boolean => {
  if (!url || typeof url !== 'string') return false;
  const trimmed = url.trim();
  if (!trimmed || trimmed.includes('..')) return false;

  let parsed: URL;
  try {
    parsed = new URL(trimmed);
  } catch {
    return false;
  }

  if (parsed.protocol !== 'https:' || parsed.hostname !== 'res.cloudinary.com') {
    return false;
  }

  const pathSegments = parsed.pathname.split('/').filter(Boolean);
  // Định dạng chuẩn: /<cloud_name>/<resource_type>/upload/[v123/]<folder>/<public_id>.<ext>
  if (pathSegments.length < 4) {
    return false;
  }

  const configuredCloudName = process.env.CLOUDINARY_CLOUD_NAME?.trim();
  if (configuredCloudName && pathSegments[0] !== configuredCloudName) {
    return false;
  }

  const publicId = extractPublicIdFromUrl(parsed.href);
  if (!publicId || publicId.includes('..')) {
    return false;
  }

  return OWNED_UPLOAD_FOLDERS.some((prefix) => publicId.startsWith(prefix));
};

/**
 * Upload tệp ảnh dưới dạng Buffer lên Cloudinary.
 * Mặc định tự động tối ưu định dạng (WebP/AVIF) và chất lượng ảnh (q_auto, f_auto).
 */
export const uploadImage = async (
  buffer: Buffer,
  options: UploadImageOptions
): Promise<string> => {
  if (!isStorageConfigured()) {
    throw new Error('Cloudinary chưa được cấu hình đầy đủ các biến môi trường.');
  }

  // Tự động kiểm duyệt an toàn nội dung ảnh bằng AI (nsfwjs)
  if (!options.skipModeration) {
    await assertImageIsSafe(buffer);
  }

  return new Promise((resolve, reject) => {
    const uploadStream = cloudinary.uploader.upload_stream(
      {
        folder: options.folder,
        public_id: options.publicId,
        resource_type: 'image',
        overwrite: true,
        transformation: options.transformation || [
          { quality: 'auto', fetch_format: 'auto' },
        ],
      },
      (error, result: UploadApiResponse | undefined) => {
        if (error || !result) {
          return reject(error || new Error('Upload ảnh lên Cloudinary thất bại.'));
        }
        resolve(result.secure_url);
      }
    );

    uploadStream.end(buffer);
  });
};

/**
 * Xóa ảnh trên Cloudinary bằng publicId nếu cần dọn dẹp.
 */
export const deleteImage = async (publicId: string): Promise<boolean> => {
  if (!isStorageConfigured()) {
    return false;
  }

  try {
    const res = await cloudinary.uploader.destroy(publicId);
    return res.result === 'ok';
  } catch {
    return false;
  }
};

/**
 * Xóa ảnh trên Cloudinary trực tiếp từ URL ảnh (chỉ cho phép URL thuộc ứng dụng).
 */
export const deleteImageByUrl = async (url?: string | null): Promise<boolean> => {
  if (!url || !isOwnedUploadUrl(url)) return false;
  const publicId = extractPublicIdFromUrl(url);
  if (!publicId) return false;
  return deleteImage(publicId);
};
