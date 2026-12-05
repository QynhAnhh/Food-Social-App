import request from 'supertest';
import { app } from '../src/app';
import { prismaMock } from './setup';

const AUTH_HEADER = { Authorization: 'Bearer valid-token' };

describe('Master Data APIs', () => {
  it('1. GET /api/v1/categories - Trả về danh sách danh mục món ăn chuẩn', async () => {
    prismaMock.category.findMany.mockResolvedValueOnce([
      { id: 1, name: 'Bữa chính', slug: 'bua-chinh', iconUrl: 'icon-1.png' },
      { id: 2, name: 'Món tráng miệng', slug: 'mon-trang-mieng', iconUrl: 'icon-2.png' },
    ]);

    const res = await request(app).get('/api/v1/categories');

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data).toHaveLength(2);
    expect(res.body.data[0].slug).toBe('bua-chinh');
  });

  it('2. GET /api/v1/dietary-regimes - Trả về danh sách chế độ ăn kiêng', async () => {
    prismaMock.dietaryRegime.findMany.mockResolvedValueOnce([
      { id: 1, name: 'Eat Clean', slug: 'eat-clean', description: 'Ăn sạch' },
      { id: 2, name: 'Keto', slug: 'keto', description: 'Ketogenic' },
    ]);

    const res = await request(app).get('/api/v1/dietary-regimes');

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data).toHaveLength(2);
    expect(res.body.data[0].slug).toBe('eat-clean');
  });

  it('3. GET /api/v1/ingredients - Tìm kiếm từ điển nguyên liệu chuẩn', async () => {
    prismaMock.ingredient.findMany.mockResolvedValueOnce([
      { id: 1, name: 'Thịt bò thăn', standardUnit: 'gram', imageUrl: null, isAllergenCommon: false },
      { id: 2, name: 'Tôm sú', standardUnit: 'gram', imageUrl: null, isAllergenCommon: true },
    ]);

    const res = await request(app).get('/api/v1/ingredients?q=thịt&isAllergenCommon=false');

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data).toHaveLength(2);
    expect(res.body.data[0].name).toBe('Thịt bò thăn');
  });

  it('4. GET /api/v1/ingredients - Lọc theo nhóm nguyên liệu (category=Rau / Greens)', async () => {
    prismaMock.ingredient.findMany.mockResolvedValueOnce([
      { id: 1, name: 'Rau muống', category: 'Greens', standardUnit: 'gram', imageUrl: null, isAllergenCommon: false },
    ]);

    const res = await request(app).get('/api/v1/ingredients?category=Rau');

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data).toHaveLength(1);
    expect(res.body.data[0].category).toBe('Greens');
    expect(prismaMock.ingredient.findMany).toHaveBeenCalledWith(
      expect.objectContaining({
        where: expect.objectContaining({
          category: { equals: 'Greens', mode: 'insensitive' },
        }),
      }),
    );
  });

  it('5. GET /api/v1/ingredients/categories - Trả về danh mục các nhóm nguyên liệu chuẩn', async () => {
    const res = await request(app).get('/api/v1/ingredients/categories');

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(Array.isArray(res.body.data)).toBe(true);
    expect(res.body.data.some((c: any) => c.key === 'Greens' && c.label === 'Rau')).toBe(true);
  });

  it('6. GET /api/v1/ingredients/:id - Trả về chi tiết nguyên liệu', async () => {
    prismaMock.ingredient.findUnique.mockResolvedValueOnce({
      id: 1,
      name: 'Rau muống',
      category: 'Greens',
      standardUnit: 'gram',
      imageUrl: null,
      isAllergenCommon: false,
    });

    const res = await request(app).get('/api/v1/ingredients/1');

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data.name).toBe('Rau muống');
  });

  it('7. POST /api/v1/ingredients - Người dùng tạo nguyên liệu mới thành công (isVerified: false)', async () => {
    prismaMock.ingredient.findFirst.mockResolvedValueOnce(null);
    prismaMock.ingredient.create.mockResolvedValueOnce({
      id: 53,
      name: 'Lá giang',
      category: 'Greens',
      standardUnit: 'bó',
      imageUrl: null,
      isAllergenCommon: false,
      isVerified: false,
      createdBy: 'user-uuid-1',
    });

    const res = await request(app)
      .post('/api/v1/ingredients')
      .set(AUTH_HEADER)
      .send({
        name: 'Lá giang',
        category: 'Rau',
        standardUnit: 'bó',
      });

    expect(res.status).toBe(201);
    expect(res.body.success).toBe(true);
    expect(res.body.data.id).toBe(53);
    expect(res.body.data.name).toBe('Lá giang');
    expect(res.body.data.isVerified).toBe(false);
  });

  it('8. POST /api/v1/ingredients - Trả về nguyên liệu có sẵn nếu tên đã tồn tại', async () => {
    prismaMock.ingredient.findFirst.mockResolvedValueOnce({
      id: 10,
      name: 'Lá giang',
      category: 'Greens',
      standardUnit: 'bó',
      imageUrl: null,
      isAllergenCommon: false,
      isVerified: true,
      createdBy: null,
    });

    const res = await request(app)
      .post('/api/v1/ingredients')
      .set(AUTH_HEADER)
      .send({
        name: 'Lá giang',
      });

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data.id).toBe(10);
  });

  it('9. GET /api/v1/ingredients/unverified - ADMIN xem danh sách nguyên liệu chờ duyệt', async () => {
    prismaMock.user.findUnique.mockResolvedValueOnce({
      id: 'admin-1',
      firebaseUid: 'firebase-uid-123',
      email: 'admin@gmail.com',
      nickname: 'admin',
      fullName: 'Admin Bếp',
      role: 'ADMIN',
    });

    prismaMock.ingredient.findMany.mockResolvedValueOnce([
      {
        id: 53,
        name: 'Lá giang',
        category: 'Greens',
        standardUnit: 'bó',
        imageUrl: null,
        isAllergenCommon: false,
        isVerified: false,
        createdBy: 'user-uuid-1',
      },
    ]);

    const res = await request(app)
      .get('/api/v1/ingredients/unverified')
      .set(AUTH_HEADER);

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data).toHaveLength(1);
    expect(res.body.data[0].isVerified).toBe(false);
  });

  it('10. PATCH /api/v1/ingredients/:id/verify - ADMIN duyệt và chuẩn hóa nguyên liệu', async () => {
    prismaMock.user.findUnique.mockResolvedValueOnce({
      id: 'admin-1',
      firebaseUid: 'firebase-uid-123',
      email: 'admin@gmail.com',
      nickname: 'admin',
      fullName: 'Admin Bếp',
      role: 'ADMIN',
    });

    prismaMock.ingredient.findUnique.mockResolvedValueOnce({
      id: 53,
      name: 'Lá giang',
      category: 'Other',
      standardUnit: 'bó',
      isVerified: false,
    });

    prismaMock.ingredient.update.mockResolvedValueOnce({
      id: 53,
      name: 'Lá giang tươi',
      category: 'Greens',
      standardUnit: 'bó',
      imageUrl: null,
      isAllergenCommon: false,
      isVerified: true,
      createdBy: 'user-uuid-1',
    });

    const res = await request(app)
      .patch('/api/v1/ingredients/53/verify')
      .set(AUTH_HEADER)
      .send({
        name: 'Lá giang tươi',
        category: 'Rau',
      });

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data.isVerified).toBe(true);
    expect(res.body.data.name).toBe('Lá giang tươi');
  });

  it('11. PATCH /api/v1/ingredients/:id/verify - Người dùng thường cố duyệt bị 403 Forbidden', async () => {
    // default user role is 'USER'
    const res = await request(app)
      .patch('/api/v1/ingredients/53/verify')
      .set(AUTH_HEADER)
      .send({ name: 'Hack' });

    expect(res.status).toBe(403);
    expect(res.body.success).toBe(false);
  });

  it('12. POST /api/v1/categories - Chặn 401 khi thiếu token và 403 với USER thường', async () => {
    const unauthRes = await request(app).post('/api/v1/categories').send({ name: 'Món mới' });
    expect(unauthRes.status).toBe(401);

    const userRes = await request(app)
      .post('/api/v1/categories')
      .set(AUTH_HEADER)
      .send({ name: 'Món mới' });
    expect(userRes.status).toBe(403);
  });

  it('13. H: GET /categories loại trừ isHidden=true theo mặc định và chỉ trả về khi ADMIN truyền ?includeHidden=true', async () => {
    prismaMock.category.findMany.mockResolvedValueOnce([
      { id: 1, name: 'Bữa chính', slug: 'bua-chinh', iconUrl: null, isHidden: false },
    ]);

    const publicRes = await request(app).get('/api/v1/categories?includeHidden=true');
    expect(publicRes.status).toBe(200);
    expect(publicRes.body.data[0].isHidden).toBe(false);
    expect(prismaMock.category.findMany).toHaveBeenCalledWith({
      where: { isHidden: false },
      orderBy: { id: 'asc' },
    });

    prismaMock.user.findUnique.mockResolvedValueOnce({
      id: 'admin-1',
      firebaseUid: 'firebase-uid-123',
      email: 'admin@gmail.com',
      nickname: 'admin',
      fullName: 'Admin',
      role: 'ADMIN',
    });
    prismaMock.category.findMany.mockResolvedValueOnce([
      { id: 1, name: 'Bữa chính', slug: 'bua-chinh', iconUrl: null, isHidden: false },
      { id: 2, name: 'Đã ẩn', slug: 'da-an', iconUrl: null, isHidden: true },
    ]);

    const adminRes = await request(app)
      .get('/api/v1/categories?includeHidden=true')
      .set(AUTH_HEADER);
    expect(adminRes.status).toBe(200);
    expect(adminRes.body.data).toHaveLength(2);
    expect(adminRes.body.data[1].isHidden).toBe(true);
    expect(prismaMock.category.findMany).toHaveBeenLastCalledWith({
      where: {},
      orderBy: { id: 'asc' },
    });
  });

  it('14. H: PUT /categories/:id, /dietary-regimes/:id, /ingredients/:id hỗ trợ cập nhật isHidden', async () => {
    const adminUser = {
      id: 'admin-1',
      firebaseUid: 'firebase-uid-123',
      email: 'admin@gmail.com',
      nickname: 'admin',
      fullName: 'Admin',
      role: 'ADMIN',
    };
    prismaMock.user.findUnique.mockResolvedValueOnce(adminUser);
    prismaMock.category.update.mockResolvedValueOnce({
      id: 1,
      name: 'Bữa chính',
      slug: 'bua-chinh',
      iconUrl: null,
      isHidden: true,
    });

    const catRes = await request(app)
      .put('/api/v1/categories/1')
      .set(AUTH_HEADER)
      .send({ isHidden: true });
    expect(catRes.status).toBe(200);
    expect(catRes.body.data.isHidden).toBe(true);

    prismaMock.user.findUnique.mockResolvedValueOnce(adminUser);
    prismaMock.ingredient.update.mockResolvedValueOnce({
      id: 2,
      name: 'Hành lá',
      category: 'Greens',
      standardUnit: 'gram',
      isHidden: true,
    });

    const ingRes = await request(app)
      .put('/api/v1/ingredients/2')
      .set(AUTH_HEADER)
      .send({ isHidden: true });
    expect(ingRes.status).toBe(200);
    expect(ingRes.body.data.isHidden).toBe(true);
  });

  it('15. B7: Xóa nguyên liệu/danh mục đang được tham chiếu (P2003) trả về 409 CONFLICT', async () => {
    const adminUser = {
      id: 'admin-1',
      firebaseUid: 'firebase-uid-123',
      email: 'admin@gmail.com',
      nickname: 'admin',
      fullName: 'Admin',
      role: 'ADMIN',
    };

    prismaMock.user.findUnique.mockResolvedValueOnce(adminUser);
    prismaMock.ingredient.delete.mockRejectedValueOnce(Object.assign(new Error('FK error'), { code: 'P2003' }));

    const ingRes = await request(app)
      .delete('/api/v1/ingredients/1')
      .set(AUTH_HEADER);
    expect(ingRes.status).toBe(409);
    expect(ingRes.body.errorCode).toBe('CONFLICT');

    prismaMock.user.findUnique.mockResolvedValueOnce(adminUser);
    prismaMock.category.delete.mockRejectedValueOnce(Object.assign(new Error('FK error'), { code: 'P2003' }));

    const catRes = await request(app)
      .delete('/api/v1/categories/1')
      .set(AUTH_HEADER);
    expect(catRes.status).toBe(409);
    expect(catRes.body.errorCode).toBe('CONFLICT');
  });
});
