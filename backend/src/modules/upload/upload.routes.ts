import { Router, Request, Response } from 'express';
import multer from 'multer';
import { uploadImage, isStorageConfigured } from '../../common/services/storage.service';
import { authenticate } from '../../common/middlewares/auth.middleware';
import { asyncHandler } from '../../common/middlewares/async-handler';
import { strictWriteLimiter } from '../../common/middlewares/rate-limit';
import { AppError, BadRequestError, ErrorCodes } from '../../common/errors';

export const uploadRouter = Router();

// Cấu hình Multer lưu tạm file trong RAM
const upload = multer({
  storage: multer.memoryStorage(),
  limits: {
    fileSize: 10 * 1024 * 1024, // Tối đa 10MB
  },
  fileFilter: (_req, file, cb) => {
    if (file.mimetype.startsWith('image/')) {
      cb(null, true);
    } else {
      cb(new BadRequestError('Chỉ hỗ trợ tải lên tệp tin hình ảnh (JPEG, PNG, WEBP, GIF).', ErrorCodes.INVALID_INPUT));
    }
  },
});

/**
 * POST /api/v1/upload/image
 * Upload ảnh lên Cloudinary kèm kiểm duyệt nội dung an toàn tự động
 */
uploadRouter.post(
  '/image',
  strictWriteLimiter,
  authenticate,
  upload.single('file'),
  asyncHandler(async (req: Request, res: Response) => {
    if (!req.file) {
      throw new BadRequestError('Vui lòng chọn một tệp hình ảnh để tải lên.', ErrorCodes.INVALID_INPUT);
    }

    if (!isStorageConfigured()) {
      return res.status(503).json({
        success: false,
        errorCode: ErrorCodes.STORAGE_UNAVAILABLE,
        message: 'Dịch vụ lưu trữ hình ảnh hiện chưa được cấu hình. Vui lòng thử lại sau.',
      });
    }

    try {
      const imageUrl = await uploadImage(req.file.buffer, {
        folder: 'food-social/recipes',
      });

      return res.status(200).json({
        success: true,
        message: 'Tải ảnh lên Cloudinary thành công.',
        data: {
          url: imageUrl,
        },
      });
    } catch (err: any) {
      // Nếu lỗi kiểm duyệt nội dung phản cảm
      // (ảnh vi phạm, ảnh hỏng, model kiểm duyệt không khả dụng) => giữ nguyên mã lỗi nghiệp vụ
      if (err instanceof AppError) {
        throw err;
      }

      console.error('Lỗi khi tải ảnh lên Cloudinary:', err);
      return res.status(503).json({
        success: false,
        errorCode: ErrorCodes.STORAGE_UNAVAILABLE,
        message: 'Không thể tải hình ảnh lên hệ thống lưu trữ. Vui lòng thử lại sau.',
      });
    }
  })
);
