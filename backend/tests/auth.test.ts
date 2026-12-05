import request from 'supertest';
import { app } from '../src/app';
import { prismaMock, firebaseAuthMock } from './setup';

describe('POST /api/v1/auth/google', () => {
  it('1. Trả về 400 nếu thiếu idToken trong body', async () => {
    const res = await request(app).post('/api/v1/auth/google').send({});
    expect(res.status).toBe(400);
    expect(res.body.success).toBe(false);
    expect(res.body.errorCode).toBe('VALIDATION_ERROR');
  });

  it('2. Trả về 401 nếu Firebase ID Token không hợp lệ hoặc hết hạn', async () => {
    firebaseAuthMock.verifyIdToken.mockRejectedValueOnce(new Error('Invalid token'));
    const res = await request(app).post('/api/v1/auth/google').send({ idToken: 'invalid-token' });
    expect(res.status).toBe(401);
    expect(res.body.errorCode).toBe('AUTH_INVALID_GOOGLE_TOKEN');
  });

  it('3. Tạo mới user và trả về requireNicknameSetup = true khi đăng nhập lần đầu', async () => {
    prismaMock.user.findUnique.mockResolvedValueOnce(null);
    prismaMock.user.upsert.mockResolvedValueOnce({
      id: 'user-uuid-new',
      firebaseUid: 'firebase-uid-123',
      email: 'nhat.android@gmail.com',
      nickname: null,
      fullName: 'Minh Nhất',
      avatarUrl: 'https://lh3.googleusercontent.com/a/default-user',
      bio: null,
      role: 'USER',
      allergies: [],
    });

    const res = await request(app).post('/api/v1/auth/google').send({ idToken: 'valid-firebase-token' });
    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data.isNewUser).toBe(true);
    expect(res.body.data.requireNicknameSetup).toBe(true);
  });

  describe('Tự cấp quyền ADMIN qua ADMIN_EMAILS', () => {
    const originalAdminEmails = process.env.ADMIN_EMAILS;
    const adminUserRow = {
      id: 'user-uuid-admin',
      firebaseUid: 'firebase-uid-123',
      email: 'nhat.android@gmail.com',
      nickname: 'chef_nhat',
      fullName: 'Minh Nhất',
      avatarUrl: null,
      bio: null,
      role: 'ADMIN',
      allergies: [],
    };

    afterEach(() => {
      process.env.ADMIN_EMAILS = originalAdminEmails;
    });

    it('4. Cấp role ADMIN khi email đã xác minh và nằm trong ADMIN_EMAILS', async () => {
      process.env.ADMIN_EMAILS = 'other@gmail.com, Nhat.Android@gmail.com';
      firebaseAuthMock.verifyIdToken.mockResolvedValueOnce({
        uid: 'firebase-uid-123',
        email: 'nhat.android@gmail.com',
        email_verified: true,
        name: 'Minh Nhất',
      });
      prismaMock.user.upsert.mockResolvedValueOnce(adminUserRow);

      const res = await request(app).post('/api/v1/auth/google').send({ idToken: 'valid-firebase-token' });

      expect(res.status).toBe(200);
      const upsertArgs = prismaMock.user.upsert.mock.calls[0][0];
      expect(upsertArgs.update.role).toBe('ADMIN');
      expect(upsertArgs.create.role).toBe('ADMIN');
      expect(res.body.data.user.role).toBe('ADMIN');
    });

    it('5. KHÔNG cấp ADMIN khi email chưa được Google xác minh', async () => {
      process.env.ADMIN_EMAILS = 'nhat.android@gmail.com';
      firebaseAuthMock.verifyIdToken.mockResolvedValueOnce({
        uid: 'firebase-uid-123',
        email: 'nhat.android@gmail.com',
        email_verified: false,
      });
      prismaMock.user.upsert.mockResolvedValueOnce({ ...adminUserRow, role: 'USER' });

      await request(app).post('/api/v1/auth/google').send({ idToken: 'valid-firebase-token' });

      const upsertArgs = prismaMock.user.upsert.mock.calls[0][0];
      expect(upsertArgs.update.role).toBeUndefined();
      expect(upsertArgs.create.role).toBeUndefined();
    });

    it('6. KHÔNG cấp ADMIN chỉ vì email chứa chữ "admin"', async () => {
      process.env.ADMIN_EMAILS = 'boss@foodsocial.com';
      firebaseAuthMock.verifyIdToken.mockResolvedValueOnce({
        uid: 'firebase-uid-999',
        email: 'admin.fake@gmail.com',
        email_verified: true,
      });
      prismaMock.user.upsert.mockResolvedValueOnce({ ...adminUserRow, email: 'admin.fake@gmail.com', role: 'USER' });

      await request(app).post('/api/v1/auth/google').send({ idToken: 'valid-firebase-token' });

      const upsertArgs = prismaMock.user.upsert.mock.calls[0][0];
      expect(upsertArgs.update.role).toBeUndefined();
      expect(upsertArgs.create.role).toBeUndefined();
    });
  });
});

describe('GET /api/v1/auth/me', () => {
  it('1. Trả về 401 khi không gửi Bearer token', async () => {
    const res = await request(app).get('/api/v1/auth/me');
    expect(res.status).toBe(401);
  });

  it('2. Trả về hồ sơ kèm role của người dùng đang đăng nhập', async () => {
    // lần 1: middleware authenticate, lần 2: getCurrentUserService
    prismaMock.user.findUnique
      .mockResolvedValueOnce({
        id: 'user-uuid-admin',
        firebaseUid: 'firebase-uid-123',
        email: 'nhat.android@gmail.com',
        nickname: 'chef_nhat',
        role: 'ADMIN',
      })
      .mockResolvedValueOnce({
        id: 'user-uuid-admin',
        email: 'nhat.android@gmail.com',
        nickname: 'chef_nhat',
        fullName: 'Minh Nhất',
        avatarUrl: null,
        bio: null,
        role: 'ADMIN',
        allergies: [],
      });

    const res = await request(app).get('/api/v1/auth/me').set('Authorization', 'Bearer valid-firebase-token');

    expect(res.status).toBe(200);
    expect(res.body.data.user.role).toBe('ADMIN');
    expect(res.body.data.user.email).toBe('nhat.android@gmail.com');
  });

  it('3. Từ chối token dạng "admin.*" cũ (không còn được hỗ trợ)', async () => {
    firebaseAuthMock.verifyIdToken.mockRejectedValueOnce(new Error('Decoding Firebase ID token failed'));
    const res = await request(app).get('/api/v1/auth/me').set('Authorization', 'Bearer admin.legacy.token');
    expect(res.status).toBe(401);
  });
});
