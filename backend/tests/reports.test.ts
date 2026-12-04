import request from 'supertest';
import { app } from '../src/app';
import { prismaMock, deleteImageByUrlMock, getTestCloudName } from './setup';
import { ErrorCodes } from '../src/common/errors';

const AUTH_HEADER = { Authorization: 'Bearer valid-token' };

describe('Reports APIs (Báo cáo công thức & bình luận)', () => {
  const currentUserId = 'user-uuid-1';
  const otherUserId = 'user-uuid-2';
  const recipeId = 'recipe-uuid-1';
  const commentId = 'comment-uuid-1';
  const reportId = 'report-uuid-1';

  describe('User Report Endpoints', () => {
    it('1. POST /api/v1/reports/recipes/:recipeId - Trả về 401 nếu chưa đăng nhập', async () => {
      const res = await request(app)
        .post(`/api/v1/reports/recipes/${recipeId}`)
        .send({ reason: 'SPAM' });

      expect(res.status).toBe(401);
    });

    it('2. POST /api/v1/reports/recipes/:recipeId - Từ chối lý do báo cáo không hợp lệ (400)', async () => {
      const res = await request(app)
        .post(`/api/v1/reports/recipes/${recipeId}`)
        .set(AUTH_HEADER)
        .send({ reason: 'INVALID_REASON' });

      expect(res.status).toBe(400);
      expect(res.body.errorCode).toBe(ErrorCodes.VALIDATION_ERROR);
    });

    it('3. POST /api/v1/reports/recipes/:recipeId - Trả về 404 nếu công thức không tồn tại', async () => {
      prismaMock.recipe.findUnique.mockResolvedValueOnce(null);

      const res = await request(app)
        .post(`/api/v1/reports/recipes/${recipeId}`)
        .set(AUTH_HEADER)
        .send({ reason: 'SPAM' });

      expect(res.status).toBe(404);
      expect(res.body.errorCode).toBe(ErrorCodes.RECIPE_NOT_FOUND);
    });

    it('4. POST /api/v1/reports/recipes/:recipeId - Chặn tự báo cáo công thức của chính mình (400)', async () => {
      prismaMock.recipe.findUnique.mockResolvedValueOnce({
        id: recipeId,
        authorId: currentUserId,
      });

      const res = await request(app)
        .post(`/api/v1/reports/recipes/${recipeId}`)
        .set(AUTH_HEADER)
        .send({ reason: 'SPAM' });

      expect(res.status).toBe(400);
    });

    it('5. POST /api/v1/reports/recipes/:recipeId - Báo lỗi 409 nếu đã có báo cáo PENDING trước đó', async () => {
      prismaMock.recipe.findUnique.mockResolvedValueOnce({
        id: recipeId,
        authorId: otherUserId,
      });
      prismaMock.report.findFirst.mockResolvedValueOnce({
        id: reportId,
        status: 'PENDING',
      });

      const res = await request(app)
        .post(`/api/v1/reports/recipes/${recipeId}`)
        .set(AUTH_HEADER)
        .send({ reason: 'FALSE_INFORMATION' });

      expect(res.status).toBe(409);
      expect(res.body.errorCode).toBe(ErrorCodes.REPORT_ALREADY_EXISTS);
    });

    it('6. POST /api/v1/reports/recipes/:recipeId - Tạo báo cáo công thức thành công (201)', async () => {
      prismaMock.recipe.findUnique.mockResolvedValueOnce({
        id: recipeId,
        authorId: otherUserId,
      });
      prismaMock.report.findFirst.mockResolvedValueOnce(null);
      prismaMock.report.create.mockResolvedValueOnce({
        id: reportId,
        reporterId: currentUserId,
        type: 'RECIPE',
        recipeId,
        reason: 'INAPPROPRIATE_CONTENT',
        details: 'Nội dung không phù hợp',
        status: 'PENDING',
        recipe: {
          id: recipeId,
          title: 'Món ăn vi phạm',
          thumbnailUrl: 'https://example.com/thumb.jpg',
          author: { id: otherUserId, nickname: 'other', fullName: 'Other' },
        },
      });

      const res = await request(app)
        .post(`/api/v1/reports/recipes/${recipeId}`)
        .set(AUTH_HEADER)
        .send({ reason: 'INAPPROPRIATE_CONTENT', details: 'Nội dung không phù hợp' });

      expect(res.status).toBe(201);
      expect(res.body.success).toBe(true);
      expect(res.body.data.type).toBe('RECIPE');
      expect(res.body.data.status).toBe('PENDING');
    });

    it('7. POST /api/v1/reports/comments/:commentId - Chặn tự báo cáo bình luận của chính mình (400)', async () => {
      prismaMock.recipeComment.findUnique.mockResolvedValueOnce({
        id: commentId,
        userId: currentUserId,
      });

      const res = await request(app)
        .post(`/api/v1/reports/comments/${commentId}`)
        .set(AUTH_HEADER)
        .send({ reason: 'HARASSMENT' });

      expect(res.status).toBe(400);
    });

    it('8. POST /api/v1/reports/comments/:commentId - Tạo báo cáo bình luận thành công (201)', async () => {
      prismaMock.recipeComment.findUnique.mockResolvedValueOnce({
        id: commentId,
        userId: otherUserId,
      });
      prismaMock.report.findFirst.mockResolvedValueOnce(null);
      prismaMock.report.create.mockResolvedValueOnce({
        id: 'report-comment-1',
        reporterId: currentUserId,
        type: 'COMMENT',
        commentId,
        reason: 'SPAM',
        details: 'Spam link',
        status: 'PENDING',
        comment: {
          id: commentId,
          content: 'Link quảng cáo',
          imageUrls: [],
          recipeId,
          user: { id: otherUserId, nickname: 'spammer', fullName: 'Spammer' },
        },
      });

      const res = await request(app)
        .post(`/api/v1/reports/comments/${commentId}`)
        .set(AUTH_HEADER)
        .send({ reason: 'SPAM', details: 'Spam link' });

      expect(res.status).toBe(201);
      expect(res.body.success).toBe(true);
      expect(res.body.data.type).toBe('COMMENT');
    });
  });

  describe('Admin Report Management Endpoints', () => {
    it('9. GET /api/v1/reports/admin - Chặn người dùng thường (403)', async () => {
      const res = await request(app)
        .get('/api/v1/reports/admin')
        .set(AUTH_HEADER);

      expect(res.status).toBe(403);
      expect(res.body.errorCode).toBe(ErrorCodes.FORBIDDEN_RESOURCE);
    });

    it('10. GET /api/v1/reports/admin - ADMIN lấy danh sách báo cáo có phân trang (200)', async () => {
      prismaMock.user.findUnique.mockResolvedValueOnce({
        id: 'admin-1',
        firebaseUid: 'firebase-uid-123',
        email: 'admin@cookmate.vn',
        nickname: 'admin',
        fullName: 'Admin',
        role: 'ADMIN',
      });
      prismaMock.report.count.mockResolvedValueOnce(1);
      prismaMock.report.findMany.mockResolvedValueOnce([
        {
          id: reportId,
          type: 'RECIPE',
          status: 'PENDING',
          reason: 'SPAM',
        },
      ]);

      const res = await request(app)
        .get('/api/v1/reports/admin?status=PENDING&type=RECIPE')
        .set(AUTH_HEADER);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.items).toHaveLength(1);
      expect(res.body.data.pagination.total).toBe(1);
      expect(res.body.data.pagination.totalItems).toBe(1);
    });

    it('10b. GET /api/v1/reports/admin - Trả về 400 nếu query status không hợp lệ (M1)', async () => {
      prismaMock.user.findUnique.mockResolvedValueOnce({
        id: 'admin-1',
        firebaseUid: 'firebase-uid-123',
        email: 'admin@cookmate.vn',
        nickname: 'admin',
        fullName: 'Admin',
        role: 'ADMIN',
      });

      const res = await request(app)
        .get('/api/v1/reports/admin?status=INVALID_STATUS')
        .set(AUTH_HEADER);

      expect(res.status).toBe(400);
      expect(res.body.errorCode).toBe(ErrorCodes.VALIDATION_ERROR);
    });

    it('10c. GET /api/v1/reports/admin - Chỉ giữ lại báo cáo mới nhất nếu 1 người báo cáo nhiều lần cùng 1 mục tiêu', async () => {
      prismaMock.user.findUnique.mockResolvedValueOnce({
        id: 'admin-1',
        firebaseUid: 'firebase-uid-123',
        email: 'admin@cookmate.vn',
        nickname: 'admin',
        fullName: 'Admin',
        role: 'ADMIN',
      });
      prismaMock.report.findMany.mockResolvedValueOnce([
        {
          id: 'report-latest',
          reporterId: currentUserId,
          type: 'COMMENT',
          commentId,
          status: 'PENDING',
          reason: 'HARASSMENT',
          createdAt: new Date('2026-12-05T00:20:00Z'),
        },
        {
          id: 'report-older',
          reporterId: currentUserId,
          type: 'COMMENT',
          commentId,
          status: 'DISMISSED',
          reason: 'SPAM',
          createdAt: new Date('2026-12-05T00:10:00Z'),
        },
        {
          id: 'report-other-user',
          reporterId: otherUserId,
          type: 'COMMENT',
          commentId,
          status: 'PENDING',
          reason: 'INAPPROPRIATE_CONTENT',
          createdAt: new Date('2026-12-05T00:15:00Z'),
        },
      ]);

      const res = await request(app)
        .get('/api/v1/reports/admin')
        .set(AUTH_HEADER);

      expect(res.status).toBe(200);
      expect(res.body.data.items).toHaveLength(2);
      expect(res.body.data.items.map((r: any) => r.id)).toEqual(['report-latest', 'report-other-user']);
      expect(res.body.data.pagination.totalItems).toBe(2);
    });

    it('11. PATCH /api/v1/reports/admin/:reportId/resolve - ADMIN duyệt báo cáo và ẩn công thức (HIDE_RECIPE)', async () => {
      prismaMock.user.findUnique.mockResolvedValueOnce({
        id: 'admin-1',
        firebaseUid: 'firebase-uid-123',
        email: 'admin@cookmate.vn',
        nickname: 'admin',
        fullName: 'Admin',
        role: 'ADMIN',
      });
      prismaMock.report.findUnique.mockResolvedValueOnce({
        id: reportId,
        type: 'RECIPE',
        recipeId,
        commentId: null,
        recipe: { id: recipeId, status: 'PUBLISHED' },
        comment: null,
      });
      prismaMock.recipe.update.mockResolvedValueOnce({
        id: recipeId,
        status: 'HIDDEN',
      });
      prismaMock.report.update.mockResolvedValueOnce({
        id: reportId,
        status: 'RESOLVED',
        adminNote: 'Đã ẩn bài vi phạm',
      });

      const res = await request(app)
        .patch(`/api/v1/reports/admin/${reportId}/resolve`)
        .set(AUTH_HEADER)
        .send({
          status: 'RESOLVED',
          action: 'HIDE_RECIPE',
          adminNote: 'Đã ẩn bài vi phạm',
        });

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(prismaMock.recipe.update).toHaveBeenCalledWith({
        where: { id: recipeId },
        data: { status: 'HIDDEN' },
      });
      expect(res.body.data.status).toBe('RESOLVED');
    });

    it('12. PATCH /api/v1/reports/admin/:reportId/resolve - ADMIN duyệt báo cáo và xóa bình luận (DELETE_COMMENT)', async () => {
      const badImageUrl = `https://res.cloudinary.com/${getTestCloudName()}/image/upload/v1/recipe-comments/rec-1/bad.jpg`;
      prismaMock.user.findUnique.mockResolvedValueOnce({
        id: 'admin-1',
        firebaseUid: 'firebase-uid-123',
        email: 'admin@cookmate.vn',
        nickname: 'admin',
        fullName: 'Admin',
        role: 'ADMIN',
      });
      prismaMock.report.findUnique.mockResolvedValueOnce({
        id: 'report-comment-1',
        type: 'COMMENT',
        recipeId: null,
        commentId,
        recipe: null,
        comment: {
          id: commentId,
          imageUrls: [badImageUrl],
        },
      });
      const callOrder: string[] = [];
      prismaMock.report.update.mockImplementationOnce(async () => {
        callOrder.push('report.update');
        return {
          id: 'report-comment-1',
          status: 'RESOLVED',
          adminNote: 'Đã xóa bình luận spam',
        };
      });
      prismaMock.report.updateMany.mockImplementationOnce(async () => {
        callOrder.push('report.updateMany');
        return { count: 1 };
      });
      prismaMock.recipeComment.delete.mockImplementationOnce(async () => {
        callOrder.push('recipeComment.delete');
        return {};
      });

      const res = await request(app)
        .patch('/api/v1/reports/admin/report-comment-1/resolve')
        .set(AUTH_HEADER)
        .send({
          status: 'RESOLVED',
          action: 'DELETE_COMMENT',
          adminNote: 'Đã xóa bình luận spam',
        });

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.status).toBe('RESOLVED');
      expect(callOrder).toEqual(['report.update', 'report.updateMany', 'recipeComment.delete']);
      expect(prismaMock.recipeComment.delete).toHaveBeenCalledWith({
        where: { id: commentId },
      });
      await new Promise((r) => setImmediate(r));
      expect(deleteImageByUrlMock).toHaveBeenCalledWith(badImageUrl);
    });

    it('13. PATCH /api/v1/reports/admin/:reportId/resolve - Khi DISMISSED không thực thi HIDE_RECIPE hoặc DELETE_COMMENT (C2)', async () => {
      prismaMock.user.findUnique.mockResolvedValueOnce({
        id: 'admin-1',
        firebaseUid: 'firebase-uid-123',
        email: 'admin@cookmate.vn',
        nickname: 'admin',
        fullName: 'Admin',
        role: 'ADMIN',
      });
      prismaMock.report.findUnique.mockResolvedValueOnce({
        id: 'report-comment-2',
        type: 'COMMENT',
        recipeId: null,
        commentId,
        recipe: null,
        comment: { id: commentId, imageUrls: [] },
      });
      prismaMock.report.update.mockResolvedValueOnce({
        id: 'report-comment-2',
        status: 'DISMISSED',
        adminNote: 'Không vi phạm',
      });

      const res = await request(app)
        .patch('/api/v1/reports/admin/report-comment-2/resolve')
        .set(AUTH_HEADER)
        .send({
          status: 'DISMISSED',
          action: 'DELETE_COMMENT',
          adminNote: 'Không vi phạm',
        });

      expect(res.status).toBe(200);
      expect(res.body.data.status).toBe('DISMISSED');
      expect(prismaMock.recipeComment.delete).not.toHaveBeenCalled();
      expect(prismaMock.recipe.update).not.toHaveBeenCalled();
    });
  });
});
