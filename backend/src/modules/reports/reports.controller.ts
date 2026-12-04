import { Response } from 'express';
import { z } from 'zod';
import { AuthRequest } from '../../common/middlewares/auth.middleware';
import { BadRequestError } from '../../common/errors/app-error';
import { ErrorCodes } from '../../common/errors/error-codes';
import * as reportsService from './reports.service';
import { ReportReason, ReportStatus, ReportType } from '@prisma/client';

const reportSchema = z.object({
  reason: z.enum([
    'INAPPROPRIATE_CONTENT',
    'SPAM',
    'HARASSMENT',
    'FALSE_INFORMATION',
    'COPYRIGHT',
    'OTHER',
  ], {
    errorMap: () => ({ message: 'Lý do báo cáo không hợp lệ.' }),
  }),
  details: z.string().trim().max(1000, 'Chi tiết không được vượt quá 1000 ký tự.').optional(),
});

const resolveReportSchema = z.object({
  status: z.enum(['RESOLVED', 'DISMISSED'], {
    errorMap: () => ({ message: 'Trạng thái xử lý phải là RESOLVED hoặc DISMISSED.' }),
  }),
  adminNote: z.string().trim().max(1000, 'Ghi chú không được vượt quá 1000 ký tự.').optional(),
  action: z.enum(['HIDE_RECIPE', 'DELETE_COMMENT', 'NONE']).optional(),
});

/**
 * POST /api/v1/reports/recipes/:recipeId
 */
export const reportRecipe = async (req: AuthRequest, res: Response) => {
  const userId = req.user?.id;
  if (!userId) {
    throw new BadRequestError('Vui lòng đăng nhập để thực hiện báo cáo.', ErrorCodes.AUTH_TOKEN_MISSING);
  }

  const { recipeId } = req.params;
  const parseResult = reportSchema.safeParse(req.body);
  if (!parseResult.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parseResult.error.errors[0]?.message || 'Dữ liệu không hợp lệ.',
      errors: parseResult.error.errors,
    });
  }

  const result = await reportsService.createRecipeReportService(userId, recipeId, {
    reason: parseResult.data.reason as ReportReason,
    details: parseResult.data.details,
  });

  return res.status(201).json({
    success: true,
    message: 'Báo cáo công thức đã được gửi thành công. Đội ngũ kiểm duyệt sẽ xem xét sớm nhất.',
    data: result,
  });
};

/**
 * POST /api/v1/reports/comments/:commentId
 */
export const reportComment = async (req: AuthRequest, res: Response) => {
  const userId = req.user?.id;
  if (!userId) {
    throw new BadRequestError('Vui lòng đăng nhập để thực hiện báo cáo.', ErrorCodes.AUTH_TOKEN_MISSING);
  }

  const { commentId } = req.params;
  const parseResult = reportSchema.safeParse(req.body);
  if (!parseResult.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parseResult.error.errors[0]?.message || 'Dữ liệu không hợp lệ.',
      errors: parseResult.error.errors,
    });
  }

  const result = await reportsService.createCommentReportService(userId, commentId, {
    reason: parseResult.data.reason as ReportReason,
    details: parseResult.data.details,
  });

  return res.status(201).json({
    success: true,
    message: 'Báo cáo bình luận đã được gửi thành công.',
    data: result,
  });
};

const VALID_REPORT_STATUSES = ['PENDING', 'RESOLVED', 'DISMISSED'] as const;
const VALID_REPORT_TYPES = ['RECIPE', 'COMMENT'] as const;

/**
 * GET /api/v1/reports/admin (Dành cho Admin)
 */
export const getAdminReports = async (req: AuthRequest, res: Response) => {
  const page = parseInt(String(req.query.page || '1'), 10);
  const limit = parseInt(String(req.query.limit || '20'), 10);
  const rawStatus = req.query.status !== undefined ? String(req.query.status).trim() : undefined;
  const rawType = req.query.type !== undefined ? String(req.query.type).trim() : undefined;

  if (rawStatus && !VALID_REPORT_STATUSES.includes(rawStatus as any)) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: 'Trạng thái báo cáo không hợp lệ (chỉ chấp nhận PENDING, RESOLVED, DISMISSED).',
    });
  }

  if (rawType && !VALID_REPORT_TYPES.includes(rawType as any)) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: 'Loại báo cáo không hợp lệ (chỉ chấp nhận RECIPE, COMMENT).',
    });
  }

  const status = (rawStatus || undefined) as ReportStatus | undefined;
  const type = (rawType || undefined) as ReportType | undefined;

  const result = await reportsService.getReportsService({
    page,
    limit,
    status,
    type,
  });

  return res.status(200).json({
    success: true,
    message: 'Lấy danh sách báo cáo vi phạm thành công.',
    data: {
      items: result.items,
      pagination: result.pagination,
    },
  });
};

/**
 * PATCH /api/v1/reports/admin/:reportId/resolve (Dành cho Admin)
 */
export const resolveAdminReport = async (req: AuthRequest, res: Response) => {
  const { reportId } = req.params;

  const parseResult = resolveReportSchema.safeParse(req.body);
  if (!parseResult.success) {
    return res.status(400).json({
      success: false,
      errorCode: ErrorCodes.VALIDATION_ERROR,
      message: parseResult.error.errors[0]?.message || 'Dữ liệu không hợp lệ.',
      errors: parseResult.error.errors,
    });
  }

  const result = await reportsService.resolveReportService(reportId, parseResult.data);

  return res.status(200).json({
    success: true,
    message: 'Xử lý báo cáo vi phạm thành công.',
    data: result,
  });
};
