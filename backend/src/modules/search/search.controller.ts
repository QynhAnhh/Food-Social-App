import { Response } from 'express';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { globalSearchService } from './search.service';

// GET /api/v1/search - tìm kiếm toàn cục (global search) cho 2 tab công thức & người dùng
export const globalSearch = async (req: AuthRequest, res: Response) => {
  const q = String(req.query.q || req.query.keyword || '').trim();
  const type = String(req.query.type || 'all').toLowerCase();
  const page = Math.max(Number(req.query.page) || 1, 1);
  const limit = Math.min(Math.max(Number(req.query.limit) || 10, 1), 50);

  const result = await globalSearchService({
    q,
    type,
    page,
    limit,
    category: req.query.category as string,
    group: req.query.group as string,
    currentUserId: req.user?.id,
  });

  return res.status(200).json({
    success: true,
    message: result.keyword || req.query.category || req.query.group
      ? 'Tìm kiếm thành công'
      : 'Vui lòng cung cấp từ khóa tìm kiếm',
    data: result,
  });
};
