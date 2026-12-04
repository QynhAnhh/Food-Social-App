import express from 'express';
import request from 'supertest';
import { app } from '../src/app';
import { isStorageConfiguredMock, uploadImageMock, getTestCloudName } from './setup';
import { isOwnedUploadUrl } from '../src/common/services/storage.service';
import { createRateLimiter } from '../src/common/middlewares/rate-limit';
import { BadRequestError, ErrorCodes } from '../src/common/errors';

const AUTH_HEADER = { Authorization: 'Bearer valid-token' };

describe('Pre-deploy Audit Hardening (C1, B3, B4, B5)', () => {
  describe('C1: isOwnedUploadUrl helper', () => {
    it('chấp nhận các URL Cloudinary hợp lệ thuộc thư mục của ứng dụng', () => {
      const cloud = getTestCloudName();
      expect(
        isOwnedUploadUrl(
          `https://res.cloudinary.com/${cloud}/image/upload/v123/food-social/recipes/abc.jpg`,
        ),
      ).toBe(true);
      expect(
        isOwnedUploadUrl(
          `https://res.cloudinary.com/${cloud}/image/upload/v123/recipe-comments/rec-1/u1.png`,
        ),
      ).toBe(true);
      expect(
        isOwnedUploadUrl(
          `https://res.cloudinary.com/${cloud}/image/upload/avatars/u1.webp`,
        ),
      ).toBe(true);
    });

    it('từ chối URL không phải HTTPS, khác domain, sai thư mục hoặc chứa path traversal', () => {
      const cloud = getTestCloudName();
      expect(
        isOwnedUploadUrl(
          `http://res.cloudinary.com/${cloud}/image/upload/v123/avatars/u1.jpg`,
        ),
      ).toBe(false);
      expect(
        isOwnedUploadUrl('https://evil.com/image/upload/v123/food-social/recipes/abc.jpg'),
      ).toBe(false);
      expect(
        isOwnedUploadUrl(
          `https://res.cloudinary.com/${cloud}/image/upload/v123/other-app/secret.jpg`,
        ),
      ).toBe(false);
      expect(
        isOwnedUploadUrl(
          `https://res.cloudinary.com/${cloud}/image/upload/v123/avatars/../secret.jpg`,
        ),
      ).toBe(false);
      expect(isOwnedUploadUrl('not-a-url')).toBe(false);
    });
  });

  describe('B3: Body-parser error handling', () => {
    it('trả về 400 VALIDATION_ERROR khi JSON bị lỗi cú pháp', async () => {
      const res = await request(app)
        .post('/api/v1/recipes')
        .set(AUTH_HEADER)
        .set('Content-Type', 'application/json')
        .send('{"title": "broken json"');

      expect(res.status).toBe(400);
      expect(res.body.success).toBe(false);
      expect(res.body.errorCode).toBe(ErrorCodes.VALIDATION_ERROR);
      expect(res.body.stack).toBeUndefined();
    });

    it('trả về 413 PAYLOAD_TOO_LARGE khi body vượt quá giới hạn 1mb', async () => {
      const hugeString = 'a'.repeat(1024 * 1024 + 5000);
      const res = await request(app)
        .post('/api/v1/recipes')
        .set(AUTH_HEADER)
        .set('Content-Type', 'application/json')
        .send(JSON.stringify({ title: hugeString }));

      expect(res.status).toBe(413);
      expect(res.body.success).toBe(false);
      expect(res.body.errorCode).toBe(ErrorCodes.PAYLOAD_TOO_LARGE);
      expect(res.body.stack).toBeUndefined();
    });
  });

  describe('B4: Upload endpoint returns 503 instead of base64 data URLs', () => {
    const fakeImage = Buffer.from('fake-jpeg-bytes');

    it('trả về 503 STORAGE_UNAVAILABLE khi Cloudinary chưa được cấu hình', async () => {
      isStorageConfiguredMock.mockReturnValueOnce(false);

      const res = await request(app)
        .post('/api/v1/upload/image')
        .set(AUTH_HEADER)
        .attach('file', fakeImage, { filename: 'test.jpg', contentType: 'image/jpeg' });

      expect(res.status).toBe(503);
      expect(res.body.success).toBe(false);
      expect(res.body.errorCode).toBe(ErrorCodes.STORAGE_UNAVAILABLE);
    });

    it('trả về 503 STORAGE_UNAVAILABLE khi Cloudinary upload thất bại', async () => {
      isStorageConfiguredMock.mockReturnValueOnce(true);
      uploadImageMock.mockRejectedValueOnce(new Error('Cloudinary timeout'));

      const res = await request(app)
        .post('/api/v1/upload/image')
        .set(AUTH_HEADER)
        .attach('file', fakeImage, { filename: 'test.jpg', contentType: 'image/jpeg' });

      expect(res.status).toBe(503);
      expect(res.body.success).toBe(false);
      expect(res.body.errorCode).toBe(ErrorCodes.STORAGE_UNAVAILABLE);
    });

    it('giữ nguyên lỗi 400 CONTENT_VIOLATION khi kiểm duyệt ảnh từ chối', async () => {
      isStorageConfiguredMock.mockReturnValueOnce(true);
      uploadImageMock.mockRejectedValueOnce(
        new BadRequestError('Hình ảnh vi phạm chính sách nội dung.', ErrorCodes.CONTENT_VIOLATION),
      );

      const res = await request(app)
        .post('/api/v1/upload/image')
        .set(AUTH_HEADER)
        .attach('file', fakeImage, { filename: 'nsfw.jpg', contentType: 'image/jpeg' });

      expect(res.status).toBe(400);
      expect(res.body.errorCode).toBe(ErrorCodes.CONTENT_VIOLATION);
    });
  });

  describe('B5: In-memory fixed-window rate limiter', () => {
    it('trả về 429 RATE_LIMITED kèm header Retry-After khi vượt quá giới hạn', async () => {
      const miniApp = express();
      miniApp.use(
        createRateLimiter({
          windowMs: 60_000,
          max: 2,
          skipInTest: false,
        }),
      );
      miniApp.get('/ping', (_req, res) => res.status(200).json({ ok: true }));

      const r1 = await request(miniApp).get('/ping');
      const r2 = await request(miniApp).get('/ping');
      const r3 = await request(miniApp).get('/ping');

      expect(r1.status).toBe(200);
      expect(r2.status).toBe(200);
      expect(r3.status).toBe(429);
      expect(r3.headers['retry-after']).toBeDefined();
      expect(r3.body).toMatchObject({
        success: false,
        errorCode: ErrorCodes.RATE_LIMITED,
      });
    });
  });
});
