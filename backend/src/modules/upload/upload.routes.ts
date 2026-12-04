import { Router, Request, Response } from 'express';
import multer from 'multer';
import { uploadImage, isStorageConfigured } from '../../common/services/storage.service';
import { authenticate } from '../../common/middlewares/auth.middleware';
import { asyncHandler } from '../../common/middlewares/async-handler';
import { BadRequestError, ErrorCodes } from '../../common/errors';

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
  authenticate,
  upload.single('file'),
  asyncHandler(async (req: Request, res: Response) => {
    if (!req.file) {
      throw new BadRequestError('Vui lòng chọn một tệp hình ảnh để tải lên.', ErrorCodes.INVALID_INPUT);
    }

    try {
      if (isStorageConfigured()) {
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
      } else {
        // Fallback Base64 Data URL nếu Cloudinary chưa cấu hình
        const base64 = req.file.buffer.toString('base64');
        const mimeType = req.file.mimetype;
        const dataUrl = `data:${mimeType};base64,${base64}`;

        return res.status(200).json({
          success: true,
          message: 'Tải ảnh hoàn tất (Local Data URL).',
          data: {
            url: dataUrl,
          },
        });
      }
    } catch (err: any) {
      // Nếu lỗi kiểm duyệt nội dung phản cảm
      if (err instanceof BadRequestError) {
        throw err;
      }

      console.error('Lỗi khi tải ảnh lên Cloudinary:', err);
      // Fallback Data URL nếu mạng Cloudinary chập chờn
      const base64 = req.file.buffer.toString('base64');
      const mimeType = req.file.mimetype;
      const dataUrl = `data:${mimeType};base64,${base64}`;

      return res.status(200).json({
        success: true,
        message: 'Tải ảnh hoàn tất (dự phòng).',
        data: {
          url: dataUrl,
        },
      });
    }
  })
);
