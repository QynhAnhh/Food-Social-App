import request from 'supertest';
import { app } from '../src/app';
import { firebaseRemoteConfigMock, prismaMock } from './setup';

const AUTH_HEADER = { Authorization: 'Bearer valid-token' };

describe('Remote Config APIs', () => {
  it('1. GET /api/v1/remote-config - Lấy danh sách cấu hình remote config thành công', async () => {
    firebaseRemoteConfigMock.getTemplate.mockResolvedValueOnce({
      parameters: {
        min_app_version: { defaultValue: { value: '1.2.0' } },
        maintenance_mode: { defaultValue: { value: 'false' } },
      },
      version: { versionNumber: 5 },
    });

    const res = await request(app).get('/api/v1/remote-config');

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data.config.min_app_version).toBe('1.2.0');
    expect(res.body.data.config.maintenance_mode).toBe('false');
    expect(res.body.data.versionNumber).toBe(5);
  });

  it('2. PUT /api/v1/remote-config - Từ chối khi người dùng không phải ADMIN', async () => {
    // req.user mặc định trong setup.ts có role: 'USER'
    const res = await request(app)
      .put('/api/v1/remote-config')
      .set(AUTH_HEADER)
      .send({ key: 'min_app_version', value: '1.3.0' });

    expect(res.status).toBe(403);
    expect(res.body.success).toBe(false);
  });

  it('3. PUT /api/v1/remote-config - Cập nhật và publish param thành công khi là ADMIN', async () => {
    prismaMock.user.findUnique.mockResolvedValueOnce({
      id: 'admin-id',
      firebaseUid: 'firebase-uid-123',
      email: 'admin@example.com',
      nickname: 'admin',
      fullName: 'Admin User',
      role: 'ADMIN',
    });

    firebaseRemoteConfigMock.getTemplate.mockResolvedValueOnce({
      parameters: {},
      version: { versionNumber: 5 },
    });
    firebaseRemoteConfigMock.publishTemplate.mockResolvedValueOnce({
      parameters: { min_app_version: { defaultValue: { value: '1.3.0' } } },
      version: { versionNumber: 6 },
    });

    const res = await request(app)
      .put('/api/v1/remote-config')
      .set(AUTH_HEADER)
      .send({ key: 'min_app_version', value: '1.3.0', description: 'Bản tối thiểu' });

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data.key).toBe('min_app_version');
    expect(res.body.data.value).toBe('1.3.0');
    expect(res.body.data.versionNumber).toBe(6);
  });
});
