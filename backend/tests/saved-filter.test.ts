import { prismaMock } from './setup';
import {
  createSavedFilter,
  updateSavedFilter,
  getUserSavedFilters,
  deleteSavedFilter,
} from '../src/modules/search/saved-filter.service';
import { AppError, ConflictError, ErrorCodes } from '../src/common/errors';

describe('Task 1 & 2: Quản lý Bộ lọc cá nhân (Saved Filters - Bảng số 4 trong tài liệu)', () => {
  const userId = 'user-uuid-1';

  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('createSavedFilter', () => {
    it('1. Báo lỗi nếu tên bộ lọc rỗng', async () => {
      await expect(
        createSavedFilter(userId, { filterName: '' }, prismaMock as any),
      ).rejects.toThrow(AppError);
    });

    it('2. Lưu thành công bộ lọc với mảng dietaryIds, excludedIngredientIds và cờ isDefault', async () => {
      prismaMock.category.findUnique.mockResolvedValueOnce({ id: 1, name: 'Bữa chính' });
      prismaMock.dietaryRegime.findMany.mockResolvedValueOnce([{ id: 1 }, { id: 2 }]);
      prismaMock.savedFilter.updateMany.mockResolvedValueOnce({ count: 1 });

      prismaMock.savedFilter.create.mockResolvedValueOnce({
        id: 'filter-1',
        userId,
        filterName: 'Bữa tối Eat Clean',
        categoryId: 1,
        dietaryIds: [1, 2],
        excludedIngredientIds: [7, 10],
        maxCookingTime: 30,
        isDefault: true,
        category: { id: 1, name: 'Bữa chính', slug: 'bua-chinh' },
        createdAt: new Date(),
      });

      const result = await createSavedFilter(
        userId,
        {
          filterName: 'Bữa tối Eat Clean',
          categoryId: 1,
          dietaryIds: [1, 2],
          excludedIngredientIds: [7, 10],
          maxCookingTime: 30,
          isDefault: true,
        },
        prismaMock as any,
      );

      expect(prismaMock.savedFilter.updateMany).toHaveBeenCalledWith({
        where: { userId, isDefault: true },
        data: { isDefault: false },
      });

      expect(prismaMock.savedFilter.create).toHaveBeenCalledWith({
        data: {
          userId,
          filterName: 'Bữa tối Eat Clean',
          categoryId: 1,
          dietaryIds: [1, 2],
          excludedIngredientIds: [7, 10],
          maxCookingTime: 30,
          isDefault: true,
        },
        include: {
          category: { select: { id: true, name: true, slug: true } },
        },
      });

      expect(result.id).toBe('filter-1');
      expect(result.filterName).toBe('Bữa tối Eat Clean');
      expect(result.isDefault).toBe(true);
      expect(result.dietaryIds).toEqual([1, 2]);
      expect(result.excludedIngredientIds).toEqual([7, 10]);
    });

    it('2b. Chặn lưu mới với lỗi 409 SAVED_FILTER_NAME_EXISTS nếu trùng tên (không phân biệt hoa/thường)', async () => {
      prismaMock.savedFilter.findMany.mockResolvedValueOnce([
        {
          id: 'filter-1',
          userId,
          name: 'Bữa tối Eat Clean',
          filterName: 'Bữa tối Eat Clean',
          categoryId: 1,
          dietaryIds: [1],
          excludedIngredientIds: [],
          maxCookingTime: 30,
          minRating: null,
          excludeAllergies: false,
          sortBy: 'newest',
          isDefault: true,
        },
      ]);

      await expect(
        createSavedFilter(
          userId,
          {
            name: '  bữa tối eat clean ',
            maxCookingTime: 15,
            isDefault: true,
          },
          prismaMock as any,
        ),
      ).rejects.toMatchObject({
        statusCode: 409,
        errorCode: ErrorCodes.SAVED_FILTER_NAME_EXISTS,
      });

      expect(prismaMock.savedFilter.updateMany).not.toHaveBeenCalled();
      expect(prismaMock.savedFilter.create).not.toHaveBeenCalled();
    });

    it('2c. Chặn lưu mới với lỗi 409 SAVED_FILTER_CONFIG_EXISTS nếu trùng cấu hình (kể cả đảo thứ tự mảng hoặc sortBy mặc định)', async () => {
      prismaMock.category.findUnique.mockResolvedValueOnce({ id: 1, name: 'Bữa chính' });
      prismaMock.dietaryRegime.findMany.mockResolvedValueOnce([{ id: 1 }, { id: 2 }]);
      prismaMock.savedFilter.findMany.mockResolvedValueOnce([
        {
          id: 'filter-1',
          userId,
          name: 'Bộ lọc cũ',
          filterName: 'Bộ lọc cũ',
          categoryId: 1,
          dietaryIds: [1, 2],
          dietaryRegimeIds: [1, 2],
          excludedIngredientIds: [7, 10],
          maxCookingTime: 30,
          minRating: 4,
          excludeAllergies: true,
          sortBy: null,
          isDefault: false,
        },
      ]);

      await expect(
        createSavedFilter(
          userId,
          {
            name: 'Tên hoàn toàn khác',
            categoryId: 1,
            dietaryRegimeIds: [2, 1],
            excludedIngredientIds: [10, 7, 10],
            maxCookingTime: 30,
            minRating: 4,
            excludeAllergies: true,
            sortBy: 'newest',
          },
          prismaMock as any,
        ),
      ).rejects.toMatchObject({
        statusCode: 409,
        errorCode: ErrorCodes.SAVED_FILTER_CONFIG_EXISTS,
      });

      expect(prismaMock.savedFilter.create).not.toHaveBeenCalled();
    });
  });

  describe('updateSavedFilter', () => {
    it('6. Chặn cập nhật nếu tên mới trùng với bộ lọc khác của user', async () => {
      prismaMock.savedFilter.findFirst.mockResolvedValueOnce({
        id: 'filter-2',
        userId,
        name: 'Bộ lọc 2',
        filterName: 'Bộ lọc 2',
        categoryId: 2,
        dietaryIds: [],
        excludedIngredientIds: [],
        maxCookingTime: 20,
        minRating: null,
        excludeAllergies: false,
        sortBy: 'newest',
      });
      prismaMock.savedFilter.findMany.mockResolvedValueOnce([
        {
          id: 'filter-1',
          userId,
          name: 'Ăn nhanh',
          filterName: 'Ăn nhanh',
          categoryId: 1,
          dietaryIds: [],
          excludedIngredientIds: [],
          maxCookingTime: 15,
          minRating: null,
          excludeAllergies: false,
          sortBy: 'newest',
        },
      ]);

      await expect(
        updateSavedFilter(
          userId,
          'filter-2',
          { name: ' ăn nhanh ' },
          prismaMock as any,
        ),
      ).rejects.toThrow(ConflictError);

      expect(prismaMock.savedFilter.update).not.toHaveBeenCalled();
    });

    it('7. Chặn cập nhật nếu cấu hình mới trùng với bộ lọc khác của user', async () => {
      prismaMock.savedFilter.findFirst.mockResolvedValueOnce({
        id: 'filter-2',
        userId,
        name: 'Bộ lọc 2',
        filterName: 'Bộ lọc 2',
        categoryId: 1,
        dietaryIds: [],
        excludedIngredientIds: [],
        maxCookingTime: 30,
        minRating: null,
        excludeAllergies: false,
        sortBy: 'newest',
      });
      prismaMock.savedFilter.findMany.mockResolvedValueOnce([
        {
          id: 'filter-1',
          userId,
          name: 'Ăn nhanh',
          filterName: 'Ăn nhanh',
          categoryId: 1,
          dietaryIds: [],
          excludedIngredientIds: [],
          maxCookingTime: 15,
          minRating: null,
          excludeAllergies: false,
          sortBy: 'newest',
        },
      ]);

      await expect(
        updateSavedFilter(
          userId,
          'filter-2',
          { maxCookingTime: 15 },
          prismaMock as any,
        ),
      ).rejects.toMatchObject({
        statusCode: 409,
        errorCode: ErrorCodes.SAVED_FILTER_CONFIG_EXISTS,
      });

      expect(prismaMock.savedFilter.update).not.toHaveBeenCalled();
    });

    it('8. Cho phép cập nhật bộ lọc khi không trùng tên và cấu hình với bộ lọc khác', async () => {
      prismaMock.savedFilter.findFirst.mockResolvedValueOnce({
        id: 'filter-2',
        userId,
        name: 'Bộ lọc 2',
        filterName: 'Bộ lọc 2',
        categoryId: 1,
        dietaryIds: [],
        excludedIngredientIds: [],
        maxCookingTime: 30,
        minRating: null,
        excludeAllergies: false,
        sortBy: 'newest',
      });
      prismaMock.savedFilter.findMany.mockResolvedValueOnce([
        {
          id: 'filter-1',
          userId,
          name: 'Ăn nhanh',
          filterName: 'Ăn nhanh',
          categoryId: 1,
          dietaryIds: [],
          excludedIngredientIds: [],
          maxCookingTime: 15,
          minRating: null,
          excludeAllergies: false,
          sortBy: 'newest',
        },
      ]);
      prismaMock.savedFilter.update.mockResolvedValueOnce({
        id: 'filter-2',
        userId,
        name: 'Bộ lọc 2 mới',
        filterName: 'Bộ lọc 2 mới',
        categoryId: 1,
        dietaryIds: [],
        excludedIngredientIds: [],
        maxCookingTime: 45,
        minRating: null,
        excludeAllergies: false,
        sortBy: 'newest',
        isDefault: false,
      });

      const updated = await updateSavedFilter(
        userId,
        'filter-2',
        { name: 'Bộ lọc 2 mới', maxCookingTime: 45 },
        prismaMock as any,
      );

      expect(prismaMock.savedFilter.update).toHaveBeenCalled();
      expect(updated.name).toBe('Bộ lọc 2 mới');
    });
  });

  describe('getUserSavedFilters', () => {
    it('3. Lấy danh sách bộ lọc đã lưu của người dùng', async () => {
      prismaMock.savedFilter.findMany.mockResolvedValueOnce([
        {
          id: 'filter-1',
          userId,
          filterName: 'Bữa tối Eat Clean',
          categoryId: 1,
          dietaryIds: [1],
          excludedIngredientIds: [],
          maxCookingTime: 20,
          isDefault: true,
          category: { id: 1, name: 'Bữa chính', slug: 'bua-chinh' },
          createdAt: new Date(),
        },
      ]);

      const result = await getUserSavedFilters(userId, prismaMock as any);

      expect(prismaMock.savedFilter.findMany).toHaveBeenCalledWith({
        where: { userId },
        orderBy: [
          { isDefault: 'desc' },
          { createdAt: 'desc' },
        ],
        include: {
          category: { select: { id: true, name: true, slug: true } },
        },
      });
      expect(result.length).toBe(1);
      expect(result[0].filterName).toBe('Bữa tối Eat Clean');
    });
  });

  describe('deleteSavedFilter', () => {
    it('4. Báo lỗi 404 SAVED_FILTER_NOT_FOUND nếu bộ lọc không tồn tại hoặc không thuộc người dùng', async () => {
      prismaMock.savedFilter.findFirst.mockResolvedValueOnce(null);

      await expect(
        deleteSavedFilter(userId, 'non-existent-filter', prismaMock as any),
      ).rejects.toThrow(AppError);
    });

    it('5. Xóa bộ lọc thành công', async () => {
      prismaMock.savedFilter.findFirst.mockResolvedValueOnce({
        id: 'filter-1',
        userId,
      });
      prismaMock.savedFilter.delete.mockResolvedValueOnce({});

      const result = await deleteSavedFilter(userId, 'filter-1', prismaMock as any);

      expect(prismaMock.savedFilter.delete).toHaveBeenCalledWith({
        where: { id: 'filter-1' },
      });
      expect(result.message).toContain('Đã xóa bộ lọc thành công');
    });
  });
});
