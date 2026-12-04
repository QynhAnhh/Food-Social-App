import request from 'supertest';
import { app } from '../src/app';
import {
  prismaMock,
  firebaseAuthMock,
  uploadImageMock,
  deleteImageByUrlMock,
  getTestCloudName,
} from './setup';
import { ErrorCodes } from '../src/common/errors';

describe('Social, News Feed, Reviews Trigger & Notifications (Week 4: FSA-31, FSA-32)', () => {
  const currentUserId = 'user-uuid-1';
  const chefId = 'chef-uuid-2';
  const recipeId = 'recipe-uuid-1';
  const reviewId = 'review-uuid-1';
  const cooksnapId = 'cooksnap-uuid-1';
  const token = 'Bearer mock-firebase-token';

  beforeEach(() => {
    firebaseAuthMock.verifyIdToken.mockResolvedValue({
      uid: 'firebase-uid-123',
      email: 'nhat.android@gmail.com',
      name: 'Minh Nhất',
    });

    prismaMock.user.findUnique.mockResolvedValue({
      id: currentUserId,
      firebaseUid: 'firebase-uid-123',
      email: 'nhat.android@gmail.com',
      nickname: 'chef_nhat',
      fullName: 'Minh Nhất',
      role: 'USER',
    });
  });

  // ==================== 1. NEWS FEED ====================
  describe('News Feed API (FSA-32)', () => {
    it('1. GET /api/v1/social/feed - Lấy bảng tin từ các đầu bếp đang theo dõi', async () => {
      // User đang follow chefId
      (prismaMock.follow.findMany as jest.Mock).mockResolvedValue([
        { followingId: chefId },
      ]);

      const mockRecipes = [
        {
          id: recipeId,
          title: 'Phở bò tái lăn Hà Nội',
          description: 'Hương vị truyền thống thơm ngon',
          thumbnailUrl: 'https://example.com/pho.jpg',
          servings: 2,
          cookingTime: 45,
          averageRating: 4.9,
          createdAt: new Date(),
          author: {
            id: chefId,
            nickname: 'chef_tuan',
            fullName: 'Nguyễn Anh Tuấn',
            avatarUrl: 'https://example.com/tuan.jpg',
            bio: 'Đầu bếp 10 năm kinh nghiệm',
          },
          category: {
            id: 1,
            name: 'Bữa chính',
            slug: 'bua-chinh',
            iconUrl: null,
          },
          dietaryTags: [
            { dietaryRegime: { id: 1, name: 'Eat Clean', slug: 'eat-clean' } },
          ],
          comments: [
            {
              id: cooksnapId,
              imageUrls: ['https://example.com/cooksnap1.jpg'],
              content: 'Nấu theo công thức siêu chuẩn!',
              user: {
                id: 'other-user',
                nickname: 'foodie_lan',
                fullName: 'Lan Hương',
                avatarUrl: null,
              },
            },
          ],
          _count: {
            ratings: 5,
            comments: 2,
            favoritedBy: 10,
          },
        },
      ];

      (prismaMock.recipe.findMany as jest.Mock).mockResolvedValue(mockRecipes);
      (prismaMock.recipe.count as jest.Mock).mockResolvedValue(1);
      (prismaMock.favoriteRecipe.findMany as jest.Mock).mockResolvedValue([
        { recipeId },
      ]);

      const res = await request(app)
        .get('/api/v1/social/feed?page=1&limit=10')
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.isFollowingEmpty).toBe(false);
      expect(res.body.data.items).toHaveLength(1);
      expect(res.body.data.items[0].id).toBe(recipeId);
      expect(res.body.data.items[0].isFavorited).toBe(true);
      expect(res.body.data.items[0].stats.ratingsCount).toBe(5);
      expect(res.body.data.items[0].stats.commentsCount).toBe(2);
      expect(res.body.data.items[0].latestComment).not.toBeNull();
      expect(res.body.data.pagination.total).toBe(1);
    });

    it('2. GET /api/v1/social/feed - Trả về mảng rỗng khi người dùng chưa follow ai (scope=following)', async () => {
      (prismaMock.follow.findMany as jest.Mock).mockResolvedValue([]);

      const res = await request(app)
        .get('/api/v1/social/feed')
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.isFollowingEmpty).toBe(true);
      expect(res.body.data.items).toEqual([]);
      expect(res.body.data.pagination.total).toBe(0);
      expect(prismaMock.recipe.findMany).not.toHaveBeenCalled();
      expect(res.body.message).toContain('chưa theo dõi đầu bếp nào');
    });

    it('3. GET /api/v1/recipes/feed - Hoạt động trên alias route recipes/feed', async () => {
      (prismaMock.follow.findMany as jest.Mock).mockResolvedValue([]);

      const res = await request(app)
        .get('/api/v1/recipes/feed')
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.items).toEqual([]);
    });

    it('4. GET /api/v1/social/feed - Trả về 401 nếu chưa đăng nhập', async () => {
      const res = await request(app).get('/api/v1/social/feed');
      expect(res.status).toBe(401);
    });
  });

  // ==================== 2. RATINGS & RECALCULATION ====================
  describe('Ratings & avg_rating Recalculation', () => {
    it('5. POST /api/v1/social/recipes/:recipeId/ratings - Gửi/cập nhật đánh giá sao và tính lại averageRating', async () => {
      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValue({
        id: recipeId,
        title: 'Phở bò tái lăn',
        authorId: chefId,
        status: 'PUBLISHED',
      });

      const mockSavedRating = {
        id: reviewId,
        recipeId,
        userId: currentUserId,
        rating: 5,
        createdAt: new Date(),
        user: {
          id: currentUserId,
          nickname: 'chef_nhat',
          fullName: 'Minh Nhất',
          avatarUrl: null,
        },
      };

      (prismaMock.recipeRating.upsert as jest.Mock).mockResolvedValue(mockSavedRating);
      (prismaMock.recipeRating.aggregate as jest.Mock).mockResolvedValue({
        _avg: { rating: 4.8 },
        _count: { id: 5 },
      });
      (prismaMock.recipe.update as jest.Mock).mockResolvedValue({
        id: recipeId,
        averageRating: 4.8,
        ratingCount: 5,
      });

      const res = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/ratings`)
        .set('Authorization', token)
        .send({ rating: 5 });

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.rating.rating).toBe(5);
      expect(res.body.data.averageRating).toBe(4.8);
    });

    it('6. POST /api/v1/social/recipes/:recipeId/ratings - Từ chối điểm sao không hợp lệ (0 hoặc 6)', async () => {
      const res = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/ratings`)
        .set('Authorization', token)
        .send({ rating: 6 });

      expect(res.status).toBe(400);
      expect(res.body.errorCode).toBe(ErrorCodes.INVALID_RATING_SCORE);
    });

    it('7. GET /api/v1/social/recipes/:recipeId/ratings/me - Lấy đánh giá cá nhân', async () => {
      (prismaMock.recipeRating.findUnique as jest.Mock).mockResolvedValue({
        id: reviewId,
        recipeId,
        userId: currentUserId,
        rating: 4,
      });

      const res = await request(app)
        .get(`/api/v1/social/recipes/${recipeId}/ratings/me`)
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.rating).toBe(4);
    });

    it('8. DELETE /api/v1/social/recipes/:recipeId/ratings/me - Xóa đánh giá sao và tính lại avg', async () => {
      (prismaMock.recipeRating.findUnique as jest.Mock).mockResolvedValue({
        id: reviewId,
        recipeId,
        userId: currentUserId,
        rating: 4,
      });
      (prismaMock.recipeRating.delete as jest.Mock).mockResolvedValue({});
      (prismaMock.recipeRating.aggregate as jest.Mock).mockResolvedValue({
        _avg: { rating: 4.5 },
        _count: { id: 2 },
      });
      (prismaMock.recipe.update as jest.Mock).mockResolvedValue({
        id: recipeId,
        averageRating: 4.5,
        ratingCount: 2,
      });

      const res = await request(app)
        .delete(`/api/v1/social/recipes/${recipeId}/ratings/me`)
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.averageRating).toBe(4.5);
    });

    it('8b. POST /api/v1/social/recipes/:recipeId/ratings - Chặn đánh giá công thức chưa PUBLISHED (404) và chặn tự đánh giá (400)', async () => {
      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValueOnce({
        id: recipeId,
        title: 'Bản nháp',
        authorId: chefId,
        status: 'DRAFT',
      });

      const draftRes = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/ratings`)
        .set('Authorization', token)
        .send({ rating: 5 });

      expect(draftRes.status).toBe(404);
      expect(draftRes.body.errorCode).toBe(ErrorCodes.RECIPE_NOT_FOUND);

      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValueOnce({
        id: recipeId,
        title: 'Món của tôi',
        authorId: currentUserId,
        status: 'PUBLISHED',
      });

      const selfRes = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/ratings`)
        .set('Authorization', token)
        .send({ rating: 5 });

      expect(selfRes.status).toBe(400);
    });
  });

  // ==================== 3. FOLLOW & UNFOLLOW ====================
  describe('Follow / Unfollow Chef APIs (FSA-31)', () => {
    it('10. POST /api/v1/social/users/:userId/follow - Chặn tự follow chính mình (400)', async () => {
      const res = await request(app)
        .post(`/api/v1/social/users/${currentUserId}/follow`)
        .set('Authorization', token);

      expect(res.status).toBe(400);
      expect(res.body.errorCode).toBe(ErrorCodes.CANNOT_FOLLOW_SELF);
    });

    it('11. POST /api/v1/social/users/:userId/follow - Follow đầu bếp thành công', async () => {
      (prismaMock.user.findUnique as jest.Mock)
        .mockResolvedValueOnce({
          id: currentUserId,
          fullName: 'Minh Nhất',
          nickname: 'chef_nhat',
          role: 'USER',
        })
        .mockResolvedValueOnce({
          id: chefId,
          fullName: 'Nguyễn Anh Tuấn',
          nickname: 'chef_tuan',
        })
        .mockResolvedValueOnce({
          id: currentUserId,
          fullName: 'Minh Nhất',
          nickname: 'chef_nhat',
        });

      (prismaMock.follow.findUnique as jest.Mock).mockResolvedValue(null);
      (prismaMock.follow.create as jest.Mock).mockResolvedValue({
        followerId: currentUserId,
        followingId: chefId,
      });

      const res = await request(app)
        .post(`/api/v1/social/users/${chefId}/follow`)
        .set('Authorization', token);

      expect(res.status).toBe(201);
      expect(res.body.success).toBe(true);
      expect(res.body.data.isFollowing).toBe(true);
    });

    it('12. DELETE /api/v1/social/users/:userId/follow - Hủy follow đầu bếp thành công', async () => {
      (prismaMock.follow.findUnique as jest.Mock).mockResolvedValue({
        followerId: currentUserId,
        followingId: chefId,
      });
      (prismaMock.follow.delete as jest.Mock).mockResolvedValue({});

      const res = await request(app)
        .delete(`/api/v1/social/users/${chefId}/follow`)
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.isFollowing).toBe(false);
    });

    it('13. GET /api/v1/social/users/:userId/followers - Lấy danh sách followers', async () => {
      (prismaMock.follow.findMany as jest.Mock).mockResolvedValue([
        {
          follower: {
            id: 'fan-1',
            nickname: 'fan_cuong',
            fullName: 'Lê Hùng',
            avatarUrl: null,
            bio: null,
          },
          createdAt: new Date(),
        },
      ]);
      (prismaMock.follow.count as jest.Mock).mockResolvedValue(1);

      const res = await request(app).get(`/api/v1/social/users/${chefId}/followers`);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.items).toHaveLength(1);
      expect(res.body.data.items[0].nickname).toBe('fan_cuong');
    });
  });

  // ==================== 4. COMMENTS (MULTI-IMAGE & EDIT/DELETE) ====================
  describe('Recipe Comments APIs (Multi-image up to 3 & Edit/Delete)', () => {
    it('14. GET /api/v1/social/recipes/:recipeId/comments - Lấy danh sách bình luận kèm lọc hasImage', async () => {
      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValueOnce({
        id: recipeId,
        authorId: chefId,
        status: 'PUBLISHED',
      });
      (prismaMock.recipeComment.findMany as jest.Mock).mockResolvedValue([
        {
          id: cooksnapId,
          recipeId,
          imageUrls: [
            `https://res.cloudinary.com/${getTestCloudName()}/image/upload/v1/recipe-comments/${recipeId}/1.jpg`,
            `https://res.cloudinary.com/${getTestCloudName()}/image/upload/v1/recipe-comments/${recipeId}/2.jpg`,
          ],
          content: 'Thành phẩm thơm ngon!',
          createdAt: new Date(),
          user: {
            id: currentUserId,
            nickname: 'chef_nhat',
            fullName: 'Minh Nhất',
            avatarUrl: null,
          },
        },
      ]);
      (prismaMock.recipeComment.count as jest.Mock).mockResolvedValue(1);

      const res = await request(app).get(`/api/v1/social/recipes/${recipeId}/comments?hasImage=true`);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.items).toHaveLength(1);
      expect(res.body.data.items[0].imageUrls).toHaveLength(2);
      expect(prismaMock.recipeComment.findMany).toHaveBeenCalledWith(
        expect.objectContaining({
          where: { recipeId, imageUrls: { isEmpty: false } },
        }),
      );
    });

    it('14b. GET /api/v1/social/recipes/:recipeId/comments - Chặn người lạ xem bình luận của công thức DRAFT/HIDDEN (404), cho phép tác giả', async () => {
      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValueOnce({
        id: recipeId,
        authorId: chefId,
        status: 'DRAFT',
      });

      const guestRes = await request(app).get(`/api/v1/social/recipes/${recipeId}/comments`);
      expect(guestRes.status).toBe(404);
      expect(guestRes.body.errorCode).toBe(ErrorCodes.RECIPE_NOT_FOUND);

      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValueOnce({
        id: recipeId,
        authorId: currentUserId,
        status: 'DRAFT',
      });
      (prismaMock.recipeComment.findMany as jest.Mock).mockResolvedValueOnce([]);
      (prismaMock.recipeComment.count as jest.Mock).mockResolvedValueOnce(0);

      const authorRes = await request(app)
        .get(`/api/v1/social/recipes/${recipeId}/comments`)
        .set('Authorization', token);
      expect(authorRes.status).toBe(200);
    });

    it('15. POST /api/v1/social/recipes/:recipeId/comments - Đăng bình luận bằng mảng imageUrls (tối đa 3 ảnh)', async () => {
      const validUrls = [
        `https://res.cloudinary.com/${getTestCloudName()}/image/upload/v1/recipe-comments/${recipeId}/1.jpg`,
        `https://res.cloudinary.com/${getTestCloudName()}/image/upload/v1/recipe-comments/${recipeId}/2.jpg`,
      ];
      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValue({
        id: recipeId,
        title: 'Phở bò tái lăn',
        authorId: chefId,
        status: 'PUBLISHED',
      });

      (prismaMock.recipeComment.create as jest.Mock).mockResolvedValue({
        id: cooksnapId,
        recipeId,
        userId: currentUserId,
        imageUrls: validUrls,
        content: 'Làm theo công thức ngon tuyệt cú mèo!',
        user: {
          id: currentUserId,
          nickname: 'chef_nhat',
          fullName: 'Minh Nhất',
          avatarUrl: null,
        },
      });
      (prismaMock.recipeComment.count as jest.Mock).mockResolvedValue(1);

      const res = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/comments`)
        .set('Authorization', token)
        .send({
          imageUrls: validUrls,
          content: 'Làm theo công thức ngon tuyệt cú mèo!',
        });

      expect(res.status).toBe(201);
      expect(res.body.success).toBe(true);
      expect(res.body.data.imageUrls).toHaveLength(2);
    });

    it('15b. POST /api/v1/social/recipes/:recipeId/comments - Upload tối đa 3 file ảnh qua field "images"', async () => {
      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValue({
        id: recipeId,
        title: 'Phở bò tái lăn',
        authorId: chefId,
        status: 'PUBLISHED',
      });

      (prismaMock.recipeComment.create as jest.Mock).mockResolvedValue({
        id: cooksnapId,
        recipeId,
        userId: currentUserId,
        imageUrls: [
          'https://res.cloudinary.com/food-social/image/upload/v1/mock1.jpg',
          'https://res.cloudinary.com/food-social/image/upload/v1/mock2.jpg',
          'https://res.cloudinary.com/food-social/image/upload/v1/mock3.jpg',
        ],
        content: 'Thành phẩm 3 ảnh!',
        user: {
          id: currentUserId,
          nickname: 'chef_nhat',
          fullName: 'Minh Nhất',
          avatarUrl: null,
        },
      });
      (prismaMock.recipeComment.count as jest.Mock).mockResolvedValue(1);

      const fakeImageBuffer = Buffer.from('fake-cooksnap-image');
      const res = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/comments`)
        .set('Authorization', token)
        .field('content', 'Thành phẩm 3 ảnh!')
        .attach('images', fakeImageBuffer, { filename: 'img1.jpg', contentType: 'image/jpeg' })
        .attach('images', fakeImageBuffer, { filename: 'img2.jpg', contentType: 'image/jpeg' })
        .attach('images', fakeImageBuffer, { filename: 'img3.jpg', contentType: 'image/jpeg' });

      expect(res.status).toBe(201);
      expect(res.body.success).toBe(true);
      expect(uploadImageMock).toHaveBeenCalledTimes(3);
      expect(res.body.data.imageUrls).toHaveLength(3);
    });

    it('15c. POST /api/v1/social/recipes/:recipeId/comments - Từ chối nếu vượt quá 3 ảnh (400)', async () => {
      const res = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/comments`)
        .set('Authorization', token)
        .send({
          content: 'Quá nhiều ảnh',
          imageUrls: ['1.jpg', '2.jpg', '3.jpg', '4.jpg'],
        });

      expect(res.status).toBe(400);
      expect(res.body.errorCode).toBe(ErrorCodes.VALIDATION_ERROR);
    });

    it('15d. PATCH /api/v1/social/comments/:commentId - Chủ bình luận cập nhật nội dung thành công', async () => {
      (prismaMock.recipeComment.findUnique as jest.Mock).mockResolvedValue({
        id: cooksnapId,
        recipeId,
        userId: currentUserId,
        content: 'Nội dung cũ',
        imageUrls: ['https://example.com/1.jpg'],
      });
      (prismaMock.recipeComment.update as jest.Mock).mockResolvedValue({
        id: cooksnapId,
        recipeId,
        userId: currentUserId,
        content: 'Nội dung đã chỉnh sửa',
        imageUrls: ['https://example.com/1.jpg'],
        user: {
          id: currentUserId,
          nickname: 'chef_nhat',
          fullName: 'Minh Nhất',
          avatarUrl: null,
        },
      });

      const res = await request(app)
        .patch(`/api/v1/social/comments/${cooksnapId}`)
        .set('Authorization', token)
        .send({ content: 'Nội dung đã chỉnh sửa' });

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.content).toBe('Nội dung đã chỉnh sửa');
    });

    it('15e. PATCH /api/v1/social/comments/:commentId - Chặn người khác sửa bình luận (403)', async () => {
      (prismaMock.recipeComment.findUnique as jest.Mock).mockResolvedValue({
        id: cooksnapId,
        recipeId,
        userId: 'other-user-id',
        content: 'Nội dung người khác',
        imageUrls: [],
      });

      const res = await request(app)
        .patch(`/api/v1/social/comments/${cooksnapId}`)
        .set('Authorization', token)
        .send({ content: 'Sửa ké' });

      expect(res.status).toBe(403);
      expect(res.body.errorCode).toBe(ErrorCodes.FORBIDDEN_RESOURCE);
    });

    it('15f. DELETE /api/v1/social/comments/:commentId - Xóa bình luận thành công', async () => {
      const ownedUrl = `https://res.cloudinary.com/${getTestCloudName()}/image/upload/v1/recipe-comments/${recipeId}/mock.jpg`;
      (prismaMock.recipeComment.findUnique as jest.Mock).mockResolvedValue({
        id: cooksnapId,
        recipeId,
        userId: currentUserId,
        imageUrls: [ownedUrl],
        recipe: { id: recipeId, authorId: chefId },
      });
      (prismaMock.recipeComment.delete as jest.Mock).mockResolvedValue({});
      (prismaMock.recipeComment.count as jest.Mock).mockResolvedValue(0);

      const res = await request(app)
        .delete(`/api/v1/social/comments/${cooksnapId}`)
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      await new Promise((r) => setImmediate(r));
      expect(deleteImageByUrlMock).toHaveBeenCalledWith(ownedUrl);
    });

    it('15g. C1: Chặn URL ảnh không thuộc hệ thống ở POST/PATCH comment và không xóa ảnh đang được công thức/user tham chiếu', async () => {
      const foreignRes = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/comments`)
        .set('Authorization', token)
        .send({
          content: 'Ảnh ngoài',
          imageUrls: ['https://evil.example.com/steal.jpg'],
        });
      expect(foreignRes.status).toBe(400);
      expect(foreignRes.body.errorCode).toBe(ErrorCodes.INVALID_INPUT);

      const foreignPatchRes = await request(app)
        .patch(`/api/v1/social/comments/${cooksnapId}`)
        .set('Authorization', token)
        .send({
          imageUrls: ['https://res.cloudinary.com/other-cloud/image/upload/v1/other-folder/pic.jpg'],
        });
      expect(foreignPatchRes.status).toBe(400);
      expect(foreignPatchRes.body.errorCode).toBe(ErrorCodes.INVALID_INPUT);

      // Ảnh thuộc hệ thống nhưng đang là thumbnail của một recipe -> không được gọi deleteImageByUrl
      const sharedUrl = `https://res.cloudinary.com/${getTestCloudName()}/image/upload/v1/food-social/recipes/shared.jpg`;
      (prismaMock.recipeComment.findUnique as jest.Mock).mockResolvedValueOnce({
        id: cooksnapId,
        recipeId,
        userId: currentUserId,
        imageUrls: [sharedUrl],
        recipe: { id: recipeId, authorId: chefId },
      });
      (prismaMock.recipeComment.delete as jest.Mock).mockResolvedValueOnce({});
      (prismaMock.recipe.findFirst as jest.Mock).mockResolvedValueOnce({ id: 'other-recipe' });

      const delRes = await request(app)
        .delete(`/api/v1/social/comments/${cooksnapId}`)
        .set('Authorization', token);

      expect(delRes.status).toBe(200);
      // Wait a tick for void async deletion check
      await new Promise((r) => setImmediate(r));
      expect(deleteImageByUrlMock).not.toHaveBeenCalledWith(sharedUrl);
    });

    it('15h. B1: Chặn bình luận trên công thức chưa PUBLISHED (404)', async () => {
      (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValueOnce({
        id: recipeId,
        title: 'Công thức bị ẩn',
        authorId: chefId,
        status: 'HIDDEN',
      });

      const res = await request(app)
        .post(`/api/v1/social/recipes/${recipeId}/comments`)
        .set('Authorization', token)
        .send({ content: 'Bình luận thử' });

      expect(res.status).toBe(404);
      expect(res.body.errorCode).toBe(ErrorCodes.RECIPE_NOT_FOUND);
    });
  });

  // ==================== 5. USER DEVICES & NOTIFICATIONS ====================
  describe('User Devices & Notifications (FSA-31)', () => {
    it('16. POST /api/v1/notifications/device-token - Đăng ký FCM token vào user_devices', async () => {
      (prismaMock.userDevice.upsert as jest.Mock).mockResolvedValue({
        id: 'device-1',
        userId: currentUserId,
        token: 'fcm-device-token-1234567890',
        platform: 'android',
      });

      const res = await request(app)
        .post('/api/v1/notifications/device-token')
        .set('Authorization', token)
        .send({
          token: 'fcm-device-token-1234567890',
          platform: 'android',
        });

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.platform).toBe('android');
    });

    it('17. DELETE /api/v1/notifications/device-token - Hủy đăng ký device token khi logout', async () => {
      (prismaMock.userDevice.deleteMany as jest.Mock).mockResolvedValue({ count: 1 });

      const res = await request(app)
        .delete('/api/v1/notifications/device-token')
        .set('Authorization', token)
        .send({ token: 'fcm-device-token-1234567890' });

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
    });

    it('18. GET /api/v1/notifications - Lấy danh sách thông báo và số lượng chưa đọc', async () => {
      (prismaMock.notification.findMany as jest.Mock).mockResolvedValue([
        {
          id: 'notif-1',
          recipientId: currentUserId,
          type: 'NEW_FOLLOWER',
          title: 'Người theo dõi mới',
          body: 'Nguyễn Anh Tuấn vừa theo dõi bạn',
          isRead: false,
          createdAt: new Date(),
          actor: {
            id: chefId,
            nickname: 'chef_tuan',
            fullName: 'Nguyễn Anh Tuấn',
            avatarUrl: null,
          },
        },
      ]);
      (prismaMock.notification.count as jest.Mock)
        .mockResolvedValueOnce(1) // total
        .mockResolvedValueOnce(1); // unreadCount

      const res = await request(app)
        .get('/api/v1/notifications')
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.unreadCount).toBe(1);
      expect(res.body.data.items).toHaveLength(1);
    });

    it('19. PATCH /api/v1/notifications/:id/read - Đánh dấu thông báo đã đọc', async () => {
      (prismaMock.notification.findFirst as jest.Mock).mockResolvedValue({
        id: 'notif-1',
        recipientId: currentUserId,
      });
      (prismaMock.notification.update as jest.Mock).mockResolvedValue({
        id: 'notif-1',
        isRead: true,
      });

      const res = await request(app)
        .patch('/api/v1/notifications/notif-1/read')
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.isRead).toBe(true);
    });

    it('20. PATCH /api/v1/notifications/read-all - Đánh dấu tất cả thông báo đã đọc', async () => {
      (prismaMock.notification.updateMany as jest.Mock).mockResolvedValue({
        count: 5,
      });

      const res = await request(app)
        .patch('/api/v1/notifications/read-all')
        .set('Authorization', token);

      expect(res.status).toBe(200);
      expect(res.body.success).toBe(true);
      expect(res.body.data.updatedCount).toBe(5);
    });
  });
});
