import { prisma } from '../../config/prisma';
import { NotFoundError, ConflictError, BadRequestError } from '../../common/errors/app-error';
import { ErrorCodes } from '../../common/errors/error-codes';
import { deleteImageByUrl } from '../../common/services/storage.service';
import { ReportType, ReportStatus, ReportReason } from '@prisma/client';

export interface CreateReportInput {
  reason: ReportReason;
  details?: string;
}

export interface GetReportsQuery {
  page?: number;
  limit?: number;
  status?: ReportStatus;
  type?: ReportType;
}

export interface ResolveReportInput {
  status: 'RESOLVED' | 'DISMISSED';
  adminNote?: string;
  action?: 'HIDE_RECIPE' | 'DELETE_COMMENT' | 'NONE';
}

/**
 * Người dùng báo cáo một công thức nấu ăn
 */
export async function createRecipeReportService(
  userId: string,
  recipeId: string,
  input: CreateReportInput,
) {
  const recipe = await prisma.recipe.findUnique({
    where: { id: recipeId },
  });

  if (!recipe) {
    throw new NotFoundError('Công thức không tồn tại hoặc đã bị xóa.', ErrorCodes.RECIPE_NOT_FOUND);
  }

  if (recipe.authorId === userId) {
    throw new BadRequestError('Bạn không thể tự báo cáo công thức của chính mình.');
  }

  // Kiểm tra xem người dùng đã có báo cáo đang chờ xử lý cho công thức này chưa
  const existingPendingReport = await prisma.report.findFirst({
    where: {
      reporterId: userId,
      recipeId,
      status: ReportStatus.PENDING,
    },
  });

  if (existingPendingReport) {
    throw new ConflictError(
      'Bạn đã gửi báo cáo cho công thức này và báo cáo đang được chờ xét duyệt.',
      ErrorCodes.REPORT_ALREADY_EXISTS,
    );
  }

  const report = await prisma.report.create({
    data: {
      reporterId: userId,
      type: ReportType.RECIPE,
      recipeId,
      reason: input.reason,
      details: input.details?.trim() || null,
      status: ReportStatus.PENDING,
    },
    include: {
      recipe: {
        select: {
          id: true,
          title: true,
          thumbnailUrl: true,
          author: {
            select: { id: true, nickname: true, fullName: true },
          },
        },
      },
    },
  });

  return report;
}

/**
 * Người dùng báo cáo một bình luận (RecipeComment)
 */
export async function createCommentReportService(
  userId: string,
  commentId: string,
  input: CreateReportInput,
) {
  const comment = await prisma.recipeComment.findUnique({
    where: { id: commentId },
  });

  if (!comment) {
    throw new NotFoundError('Bình luận không tồn tại hoặc đã bị xóa.', ErrorCodes.INVALID_INPUT);
  }

  if (comment.userId === userId) {
    throw new BadRequestError('Bạn không thể tự báo cáo bình luận của chính mình.');
  }

  const existingPendingReport = await prisma.report.findFirst({
    where: {
      reporterId: userId,
      commentId,
      status: ReportStatus.PENDING,
    },
  });

  if (existingPendingReport) {
    throw new ConflictError(
      'Bạn đã gửi báo cáo cho bình luận này và đang được chờ xét duyệt.',
      ErrorCodes.REPORT_ALREADY_EXISTS,
    );
  }

  const report = await prisma.report.create({
    data: {
      reporterId: userId,
      type: ReportType.COMMENT,
      commentId,
      reason: input.reason,
      details: input.details?.trim() || null,
      status: ReportStatus.PENDING,
    },
    include: {
      comment: {
        select: {
          id: true,
          content: true,
          imageUrls: true,
          recipeId: true,
          user: {
            select: { id: true, nickname: true, fullName: true },
          },
        },
      },
    },
  });

  return report;
}

/**
 * Quản trị viên lấy danh sách các báo cáo kèm phân trang và lọc
 */
export async function getReportsService(query: GetReportsQuery) {
  const page = Math.max(1, Number(query.page) || 1);
  const limit = Math.min(100, Math.max(1, Number(query.limit) || 20));
  const skip = (page - 1) * limit;

  const where: any = {};
  if (query.status) {
    where.status = query.status;
  }
  if (query.type) {
    where.type = query.type;
  }

  const [totalItems, reports] = await Promise.all([
    prisma.report.count({ where }),
    prisma.report.findMany({
      where,
      skip,
      take: limit,
      orderBy: { createdAt: 'desc' },
      include: {
        reporter: {
          select: {
            id: true,
            fullName: true,
            nickname: true,
            avatarUrl: true,
            email: true,
          },
        },
        recipe: {
          select: {
            id: true,
            title: true,
            thumbnailUrl: true,
            status: true,
            author: {
              select: { id: true, fullName: true, nickname: true },
            },
          },
        },
        comment: {
          select: {
            id: true,
            content: true,
            imageUrls: true,
            recipeId: true,
            user: {
              select: { id: true, fullName: true, nickname: true },
            },
          },
        },
      },
    }),
  ]);

  return {
    items: reports,
    pagination: {
      page,
      limit,
      totalItems,
      totalPages: Math.ceil(totalItems / limit),
    },
  };
}

/**
 * Quản trị viên xử lý và duyệt báo cáo
 */
export async function resolveReportService(reportId: string, input: ResolveReportInput) {
  const report = await prisma.report.findUnique({
    where: { id: reportId },
    include: {
      recipe: true,
      comment: true,
    },
  });

  if (!report) {
    throw new NotFoundError('Báo cáo không tồn tại.', ErrorCodes.REPORT_NOT_FOUND);
  }

  // Thực thi hành động tương ứng nếu admin yêu cầu
  if (input.action === 'HIDE_RECIPE' && report.recipeId) {
    await prisma.recipe.update({
      where: { id: report.recipeId },
      data: { status: 'HIDDEN' },
    });
  } else if (input.action === 'DELETE_COMMENT' && report.commentId) {
    const commentImageUrls: string[] = Array.isArray(report.comment?.imageUrls)
      ? report.comment.imageUrls
      : [];
    for (const url of commentImageUrls) {
      void deleteImageByUrl(url);
    }
    await prisma.recipeComment.delete({
      where: { id: report.commentId },
    });
  }

  // Cập nhật trạng thái báo cáo
  const updatedReport = await prisma.report.update({
    where: { id: reportId },
    data: {
      status: input.status,
      adminNote: input.adminNote?.trim() || null,
    },
  });

  return updatedReport;
}
