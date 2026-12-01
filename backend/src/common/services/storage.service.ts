import { UploadApiResponse } from 'cloudinary';
import { cloudinary, isCloudinaryConfigured } from '../../config/cloudinary';
import { moderateImageBuffer } from './content-moderation.service';
import { BadRequestError } from '../errors/app-error';
import { ErrorCodes } from '../errors/error-codes';

export interface UploadImageOptions {
  folder: string;
  publicId?: string;
  transformation?: any[];
  skipModeration?: boolean;
}

export const isStorageConfigured = (): boolean => {
  return isCloudinaryConfigured();
};

/**
 * Trích xuất publicId từ một URL ảnh Cloudinary nếu hợp lệ.
 */
export const extractPublicIdFromUrl = (url?: string | null): string | null => {
  if (!url || !url.includes('cloudinary.com')) return null;
  const match = url.match(/\/upload\/(?:v\d+\/)?([^\.]+)/);
  return match ? match[1] : null;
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
    const moderation = await moderateImageBuffer(buffer);
    if (!moderation.isSafe) {
      throw new BadRequestError(
        moderation.reason || 'Hình ảnh vi phạm chính sách nội dung (chứa hình ảnh không phù hợp).',
        ErrorCodes.CONTENT_VIOLATION,
        moderation.scores ? [moderation.scores] : []
      );
    }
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
 * Xóa ảnh trên Cloudinary trực tiếp từ URL ảnh (tự động trích xuất publicId).
 */
export const deleteImageByUrl = async (url?: string | null): Promise<boolean> => {
  if (!url) return false;
  const publicId = extractPublicIdFromUrl(url);
  if (!publicId) return false;
  return deleteImage(publicId);
};
