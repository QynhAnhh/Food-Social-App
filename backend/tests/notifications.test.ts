import {
  prismaMock,
  firebaseDatabaseMock,
  firebaseMessagingMock,
} from './setup';
import { notifyUser } from '../src/modules/notifications/notifications.service';
import {
  followUserService,
  upsertRecipeRatingService,
  createRecipeCommentService,
} from '../src/modules/social/social.service';

describe('Notifications Service & referenceId propagation', () => {
  it('1. notifyUser() gán trực tiếp referenceId vào cột referenceId và gửi kèm trong FCM data + RealtimeDB', async () => {
    (prismaMock.notification.create as jest.Mock).mockResolvedValue({
      id: 'notif-1',
      recipientId: 'user-2',
      actorId: 'user-1',
      type: 'NEW_COMMENT',
      referenceId: 'recipe-123',
      title: 'Bình luận mới',
      body: 'Nội dung',
      createdAt: new Date('2026-12-04T05:00:00.000Z'),
    });
    (prismaMock.userDevice.findMany as jest.Mock).mockResolvedValue([
      { token: 'fcm-token-abc' },
    ]);

    await notifyUser({
      recipientId: 'user-2',
      actorId: 'user-1',
      type: 'NEW_COMMENT',
      referenceId: 'recipe-123',
      title: 'Bình luận mới',
      body: 'Nội dung',
      data: { recipeId: 'recipe-123', commentId: 'comment-999' },
    });

    expect(prismaMock.notification.create).toHaveBeenCalledWith({
      data: expect.objectContaining({
        recipientId: 'user-2',
        actorId: 'user-1',
        type: 'NEW_COMMENT',
        referenceId: 'recipe-123',
      }),
    });

    expect(firebaseDatabaseMock.ref).toHaveBeenCalledWith(
      'users/user-2/latestNotification',
    );

    expect(firebaseMessagingMock.sendEachForMulticast).toHaveBeenCalledWith(
      expect.objectContaining({
        tokens: ['fcm-token-abc'],
        data: expect.objectContaining({
          notificationId: 'notif-1',
          type: 'NEW_COMMENT',
          referenceId: 'recipe-123',
          recipeId: 'recipe-123',
          commentId: 'comment-999',
        }),
      }),
    );
  });

  it('2. notifyUser() fallback referenceId từ data nếu caller không truyền trực tiếp', async () => {
    (prismaMock.notification.create as jest.Mock).mockResolvedValue({
      id: 'notif-2',
      type: 'NEW_RATING',
      referenceId: 'recipe-456',
      title: 'Đánh giá mới',
      body: '5 sao',
    });

    await notifyUser({
      recipientId: 'user-2',
      actorId: 'user-1',
      type: 'NEW_RATING',
      title: 'Đánh giá mới',
      body: '5 sao',
      data: { recipeId: 'recipe-456' },
    });

    expect(prismaMock.notification.create).toHaveBeenCalledWith({
      data: expect.objectContaining({
        referenceId: 'recipe-456',
      }),
    });
  });

  it('3. followUserService() truyền trực tiếp referenceId = followerId khi gọi notifyUser', async () => {
    (prismaMock.user.findUnique as jest.Mock)
      .mockResolvedValueOnce({ id: 'chef-2', fullName: 'Chef 2', nickname: 'chef2' })
      .mockResolvedValueOnce({ fullName: 'Follower 1', nickname: 'follower1' });
    (prismaMock.follow.findUnique as jest.Mock).mockResolvedValue(null);
    (prismaMock.follow.create as jest.Mock).mockResolvedValue({
      followerId: 'user-1',
      followingId: 'chef-2',
    });

    await followUserService('user-1', 'chef-2', prismaMock as any);

    expect(prismaMock.notification.create).toHaveBeenCalledWith({
      data: expect.objectContaining({
        recipientId: 'chef-2',
        actorId: 'user-1',
        type: 'NEW_FOLLOWER',
        referenceId: 'user-1',
      }),
    });
  });

  it('4. upsertRecipeRatingService() truyền trực tiếp referenceId = recipeId khi gọi notifyUser', async () => {
    (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValue({
      id: 'recipe-1',
      title: 'Phở bò',
      authorId: 'chef-2',
      status: 'PUBLISHED',
    });
    (prismaMock.recipeRating.upsert as jest.Mock).mockResolvedValue({
      id: 'rating-1',
      user: { id: 'user-1', nickname: 'u1', fullName: 'User 1', avatarUrl: null },
    });
    (prismaMock.recipeRating.aggregate as jest.Mock).mockResolvedValue({
      _avg: { rating: 5 },
      _count: { id: 1 },
    });
    (prismaMock.recipe.update as jest.Mock).mockResolvedValue({});

    await upsertRecipeRatingService('user-1', 'recipe-1', 5, prismaMock as any);

    expect(prismaMock.notification.create).toHaveBeenCalledWith({
      data: expect.objectContaining({
        recipientId: 'chef-2',
        actorId: 'user-1',
        type: 'NEW_RATING',
        referenceId: 'recipe-1',
      }),
    });
  });

  it('5. createRecipeCommentService() truyền trực tiếp referenceId = recipeId khi gọi notifyUser', async () => {
    (prismaMock.recipe.findUnique as jest.Mock).mockResolvedValue({
      id: 'recipe-1',
      title: 'Phở bò',
      authorId: 'chef-2',
      status: 'PUBLISHED',
    });
    (prismaMock.recipeComment.create as jest.Mock).mockResolvedValue({
      id: 'comment-1',
      recipeId: 'recipe-1',
      userId: 'user-1',
      content: 'Ngon quá',
      imageUrls: [],
      user: { id: 'user-1', nickname: 'u1', fullName: 'User 1', avatarUrl: null },
    });
    (prismaMock.recipeComment.count as jest.Mock).mockResolvedValue(1);

    await createRecipeCommentService(
      'user-1',
      'recipe-1',
      { content: 'Ngon quá' },
      prismaMock as any,
    );

    expect(prismaMock.notification.create).toHaveBeenCalledWith({
      data: expect.objectContaining({
        recipientId: 'chef-2',
        actorId: 'user-1',
        type: 'NEW_COMMENT',
        referenceId: 'recipe-1',
      }),
    });
  });
});
