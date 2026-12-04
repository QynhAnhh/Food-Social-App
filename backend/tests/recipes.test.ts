import request from 'supertest';
import { app } from '../src/app';
import { prismaMock } from './setup';

const AUTH_HEADER = { Authorization: 'Bearer valid-token' };

describe('Recipes APIs', () => {
  it('1. GET /api/v1/recipes/:id - Trả về đầy đủ thông tin công thức, nguyên liệu, bước nấu và tác giả', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-101',
      title: 'Thịt bò xào bông cải xanh',
      description: 'Món xào nhanh gọn',
      thumbnailUrl: 'url',
      servings: 2,
      cookingTime: 20,
      averageRating: 4.8,
      createdAt: new Date(),
      updatedAt: new Date(),
      author: { id: 'usr-01', nickname: 'bep_cua_anh', fullName: 'Quốc Anh', avatarUrl: null, bio: null },
      category: { id: 1, name: 'Bữa chính', slug: 'bua-chinh', iconUrl: null },
      dietaryTags: [],
      ingredients: [{ id: 'ri-1', quantity: 300, note: null, ingredient: { id: 1, name: 'Thịt bò', standardUnit: 'gram', imageUrl: null } }],
      steps: [{ id: 'stp-1', stepNumber: 1, instruction: 'Ướp thịt bò', imageUrl: null, timerSeconds: 600 }],
      _count: { reviews: 5, cooksnaps: 2, favoritedBy: 10 },
    });
    prismaMock.favoriteRecipe.findUnique.mockResolvedValueOnce(null);

    const res = await request(app).get('/api/v1/recipes/rec-101').set(AUTH_HEADER);
    expect(res.status).toBe(200);
    expect(res.body.data.author.nickname).toBe('bep_cua_anh');
    expect(res.body.data.ingredients).toHaveLength(1);
    expect(res.body.data.steps).toHaveLength(1);
  });

  it('2. DELETE /api/v1/recipes/:id - Xóa công thức nếu là tác giả sở hữu', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-101',
      authorId: 'user-uuid-1',
    });

    const res = await request(app).delete('/api/v1/recipes/rec-101').set(AUTH_HEADER);

    expect(res.status).toBe(200);
    expect(res.body.success).toBe(true);
    expect(res.body.data.id).toBe('rec-101');
  });

  it('3. DELETE /api/v1/recipes/:id - Trả về 403 nếu không phải tác giả sở hữu', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-102',
      authorId: 'other-user-uuid',
    });

    const res = await request(app).delete('/api/v1/recipes/rec-102').set(AUTH_HEADER);

    expect(res.status).toBe(403);
    expect(res.body.success).toBe(false);
    expect(res.body.errorCode).toBe('NOT_RECIPE_OWNER');
  });

  it('4. GET /api/v1/recipes?authorId=... - Hỗ trợ lọc theo authorId và mặc định chỉ lấy PUBLISHED', async () => {
    (prismaMock.recipe.findMany as jest.Mock).mockResolvedValueOnce([]);
    (prismaMock.recipe.count as jest.Mock).mockResolvedValueOnce(0);

    const res = await request(app).get('/api/v1/recipes?authorId=chef-uuid-2&page=1&limit=10');

    expect(res.status).toBe(200);
    expect(prismaMock.recipe.findMany).toHaveBeenCalledWith(
      expect.objectContaining({
        where: expect.objectContaining({
          authorId: 'chef-uuid-2',
          status: 'PUBLISHED',
        }),
      }),
    );
  });

  it('5. GET /api/v1/recipes/:id - Trả về 404 nếu công thức là DRAFT của người khác', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-draft-1',
      authorId: 'other-user-uuid',
      status: 'DRAFT',
      title: 'Bản nháp bí mật',
      description: null,
      thumbnailUrl: null,
      servings: 2,
      cookingTime: 15,
      averageRating: 0,
      createdAt: new Date(),
      updatedAt: new Date(),
      author: { id: 'other-user-uuid', nickname: 'other', fullName: 'Other', avatarUrl: null, bio: null },
      category: { id: 1, name: 'Bữa chính', slug: 'bua-chinh', iconUrl: null },
      dietaryTags: [],
      ingredients: [],
      steps: [],
      _count: { ratings: 0, comments: 0, favoritedBy: 0 },
    });

    const res = await request(app).get('/api/v1/recipes/rec-draft-1').set(AUTH_HEADER);

    expect(res.status).toBe(404);
  });

  it('6. PUT /api/v1/recipes/:id - Trả về 401 nếu thiếu token xác thực', async () => {
    const res = await request(app)
      .put('/api/v1/recipes/rec-101')
      .send({ title: 'Sửa lén không token' });

    expect(res.status).toBe(401);
  });

  it('7. PATCH /api/v1/recipes/:id/status - Trả về 401 nếu thiếu token và 400 nếu truyền PENDING_REVIEW', async () => {
    const unauthRes = await request(app)
      .patch('/api/v1/recipes/rec-101/status')
      .send({ status: 'HIDDEN' });
    expect(unauthRes.status).toBe(401);

    const invalidRes = await request(app)
      .patch('/api/v1/recipes/rec-101/status')
      .set(AUTH_HEADER)
      .send({ status: 'PENDING_REVIEW' });
    expect(invalidRes.status).toBe(400);
  });

  it('8. GET /api/v1/recipes - Hỗ trợ excludedIngredientIds và tìm kiếm cả tên nguyên liệu', async () => {
    (prismaMock.recipe.findMany as jest.Mock).mockResolvedValueOnce([]);
    (prismaMock.recipe.count as jest.Mock).mockResolvedValueOnce(0);

    const res = await request(app).get('/api/v1/recipes?q=bò&excludedIngredientIds=7,10&sortBy=cookingTime');

    expect(res.status).toBe(200);
    expect(prismaMock.recipe.findMany).toHaveBeenCalledWith(
      expect.objectContaining({
        where: expect.objectContaining({
          status: 'PUBLISHED',
          ingredients: { none: { ingredientId: { in: [7, 10] } } },
          OR: expect.any(Array),
        }),
        orderBy: { cookingTime: 'asc' },
      }),
    );
  });

  it('9. DELETE /api/v1/recipes/:id - Trả về 401 nếu thiếu token xác thực', async () => {
    const res = await request(app).delete('/api/v1/recipes/rec-101');
    expect(res.status).toBe(401);
  });

  it('10. GET /api/v1/recipes?sortBy=newest - Sắp xếp theo createdAt giảm dần (B6)', async () => {
    (prismaMock.recipe.findMany as jest.Mock).mockResolvedValueOnce([]);
    (prismaMock.recipe.count as jest.Mock).mockResolvedValueOnce(0);

    const res = await request(app).get('/api/v1/recipes?sortBy=newest');

    expect(res.status).toBe(200);
    expect(prismaMock.recipe.findMany).toHaveBeenCalledWith(
      expect.objectContaining({
        orderBy: { createdAt: 'desc' },
      }),
    );
  });

  it('11. POST /api/v1/recipes - Không tự chèn steps/ingredients giả khi thiếu và validate bằng Zod (B2)', async () => {
    const missingStepsRes = await request(app)
      .post('/api/v1/recipes')
      .set(AUTH_HEADER)
      .send({
        title: 'Món thiếu bước',
        categoryId: 1,
        thumbnailUrl: 'https://example.com/thumb.jpg',
        cookingTime: 15,
        ingredients: [{ ingredientId: 1, quantity: 100 }],
      });
    expect(missingStepsRes.status).toBe(400);
    expect(missingStepsRes.body.errorCode).toBe('RECIPE_MISSING_STEPS');

    const missingIngredientsRes = await request(app)
      .post('/api/v1/recipes')
      .set(AUTH_HEADER)
      .send({
        title: 'Món thiếu nguyên liệu',
        categoryId: 1,
        thumbnailUrl: 'https://example.com/thumb.jpg',
        cookingTime: 15,
        steps: [{ stepNumber: 1, instruction: 'Bước 1' }],
      });
    expect(missingIngredientsRes.status).toBe(400);
    expect(missingIngredientsRes.body.errorCode).toBe('RECIPE_MISSING_INGREDIENTS');

    const invalidPayloadRes = await request(app)
      .post('/api/v1/recipes')
      .set(AUTH_HEADER)
      .send({
        title: 'Món sai định lượng',
        categoryId: 1,
        thumbnailUrl: 'https://example.com/thumb.jpg',
        cookingTime: 15,
        steps: [{ stepNumber: 1, instruction: '' }],
        ingredients: [{ ingredientId: 1, quantity: -5 }],
      });
    expect(invalidPayloadRes.status).toBe(400);
    expect(invalidPayloadRes.body.errorCode).toBe('VALIDATION_ERROR');
  });
});
