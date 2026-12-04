import { prisma } from '../../config/prisma';
import { NotFoundError, ConflictError, BadRequestError } from '../../common/errors/app-error';
import { ErrorCodes } from '../../common/errors/error-codes';
import { deleteUnusedOwnedImage, recalculateRecipeRating } from '../social/social.service';
import { syncRecipeLiveStats } from '../../common/services/realtime.service';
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
  if (query.type) {
    where.type = query.type;
  }

  const allReports = await prisma.report.findMany({
    where,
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
  });

  // Nếu 1 người dùng báo cáo nhiều lần cùng 1 công thức hoặc bình luận, chỉ giữ lại lần báo cáo cuối cùng
  const seenKeys = new Set<string>();
  const latestReports = allReports.filter((rep) => {
    const targetId = rep.type === ReportType.RECIPE ? rep.recipeId : rep.commentId;
    const dedupKey = rep.reporterId && targetId ? `${rep.reporterId}:${rep.type}:${targetId}` : rep.id;
    if (seenKeys.has(dedupKey)) {
      return false;
    }
    seenKeys.add(dedupKey);
    return true;
  });

  const filteredReports = query.status
    ? latestReports.filter((rep) => rep.status === query.status)
    : latestReports;

  const totalItems = filteredReports.length;
  const reports = filteredReports.slice(skip, skip + limit);

  return {
    items: reports,
    pagination: {
      page,
      limit,
      total: totalItems,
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

  const adminNote = input.adminNote?.trim() || null;
  // Khi từ chối báo cáo (DISMISSED), không thực thi các hành động ẩn bài hay xóa bình luận
  const effectiveAction = input.status === 'DISMISSED' ? 'NONE' : (input.action || 'NONE');

  const { updatedReport, deletedCommentImages, updatedRatingSync } = await prisma.$transaction(async (tx) => {
    // 1. Cập nhật báo cáo hiện tại TRƯỚC khi xóa bình luận (tránh cascade delete gây lỗi P2025)
    const updated = await tx.report.update({
      where: { id: reportId },
      data: {
        status: input.status,
        adminNote,
      },
    });

    // 2. Đồng bộ trạng thái các báo cáo PENDING khác cùng nhắm vào comment/recipe này
    if (input.status === 'RESOLVED') {
      if (report.commentId) {
        await tx.report.updateMany({
          where: {
            commentId: report.commentId,
            status: ReportStatus.PENDING,
            id: { not: reportId },
          },
          data: {
            status: ReportStatus.RESOLVED,
            adminNote,
          },
        });
      } else if (report.recipeId) {
        await tx.report.updateMany({
          where: {
            recipeId: report.recipeId,
            status: ReportStatus.PENDING,
            id: { not: reportId },
          },
          data: {
            status: ReportStatus.RESOLVED,
            adminNote,
          },
        });
      }
    }

    // 3. Thực thi hành động tương ứng nếu admin yêu cầu
    let commentImages: string[] = [];
    let ratingSync: { recipeId: string; averageRating: number; ratingsCount: number } | null = null;
    if (effectiveAction === 'HIDE_RECIPE' && report.recipeId) {
      await tx.recipe.update({
        where: { id: report.recipeId },
        data: { status: 'HIDDEN' },
      });
    } else if (effectiveAction === 'DELETE_COMMENT' && report.commentId) {
      commentImages = Array.isArray(report.comment?.imageUrls)
        ? report.comment.imageUrls
        : [];
      await tx.recipeComment.delete({
        where: { id: report.commentId },
      });
      // Khi Admin xóa bình luận, xóa luôn lượt chấm sao của người đó cho công thức này và tính lại số sao
      if (report.comment?.userId && report.comment?.recipeId && tx.recipeRating?.deleteMany) {
        await tx.recipeRating.deleteMany({
          where: {
            userId: report.comment.userId,
            recipeId: report.comment.recipeId,
          },
        });
        const stats = await recalculateRecipeRating(tx, report.comment.recipeId);
        ratingSync = {
          recipeId: report.comment.recipeId,
          averageRating: stats.averageRating,
          ratingsCount: stats.ratingCount,
        };
      }
    }

    return { updatedReport: updated, deletedCommentImages: commentImages, updatedRatingSync: ratingSync };
  });

  // 4. Chỉ xóa ảnh trên Cloudinary & đồng bộ Realtime DB sau khi transaction DB thành công
  for (const url of deletedCommentImages) {
    void deleteUnusedOwnedImage(url, prisma);
  }
  if (updatedRatingSync) {
    void syncRecipeLiveStats(updatedRatingSync.recipeId, {
      averageRating: updatedRatingSync.averageRating,
      ratingsCount: updatedRatingSync.ratingsCount,
    });
  }

  return updatedReport;
}
