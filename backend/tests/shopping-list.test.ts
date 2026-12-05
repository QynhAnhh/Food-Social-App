import { prismaMock } from './setup';
import {
  getShoppingListItems,
  addShoppingItemEntry,
  addMissingFromRecipeService,
  toggleShoppingItemService,
  updateShoppingItemEntry,
  clearCheckedShoppingItemsService,
  deleteShoppingItemEntry,
} from '../src/modules/shopping-list/shopping-list.service';
import { AppError } from '../src/common/errors';

describe('Shopping List Service (3-tier active API)', () => {
  const userId = 'user-uuid-1';
  const recipeId = 'rec-uuid-1';

  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('getShoppingListItems', () => {
    it('1. Trả về danh sách giỏ đi chợ kèm summary và truy vết nguồn món ăn (sources)', async () => {
      const mockItems = [
        {
          id: 'item-1',
          userId,
          ingredientId: 1,
          customName: null,
          quantity: 500,
          unit: 'gram',
          isChecked: false,
          note: null,
          ingredient: {
            id: 1,
            name: 'Thịt bò thăn',
            standardUnit: 'gram',
            imageUrl: null,
          },
          sourceRecipe: { id: 'rec-1', title: 'Bò Xào Húng Quế', thumbnailUrl: 'bo.jpg' },
          sources: [
            {
              recipeId: 'rec-1',
              addedQuantity: 300,
              recipe: { id: 'rec-1', title: 'Bò Xào Húng Quế', thumbnailUrl: 'bo.jpg' },
            },
            {
              recipeId: 'rec-2',
              addedQuantity: 200,
              recipe: { id: 'rec-2', title: 'Phở Bò', thumbnailUrl: 'pho.jpg' },
            },
          ],
          createdAt: new Date(),
          updatedAt: new Date(),
        },
        {
          id: 'item-2',
          userId,
          ingredientId: null,
          customName: 'Giấy ăn',
          quantity: 2,
          unit: 'gói',
          isChecked: true,
          note: null,
          ingredient: null,
          sourceRecipe: null,
          sources: [],
          createdAt: new Date(),
          updatedAt: new Date(),
        },
      ];

      prismaMock.shoppingListItem.findMany.mockResolvedValueOnce(mockItems);

      const result = await getShoppingListItems(userId, undefined, prismaMock as any);

      expect(result.summary).toEqual({
        total: 2,
        checkedCount: 1,
        uncheckedCount: 1,
      });
      expect(result.items[0].name).toBe('Thịt bò thăn');
      expect(result.items[0].quantity).toBe(500);
      expect(result.items[0].source.type).toBe('RECIPE');
      expect(result.items[0].sources).toHaveLength(2);
      expect(result.items[0].sources[0].recipeTitle).toBe('Bò Xào Húng Quế');
      expect(result.items[0].sources[1].addedQuantity).toBe(200);
      expect(result.items[1].source.type).toBe('MANUAL');
      expect(result.items[1].isChecked).toBe(true);
    });
  });

  describe('addShoppingItemEntry', () => {
    it('2. Báo lỗi 404 nếu ingredientId không tồn tại', async () => {
      prismaMock.ingredient.findUnique.mockResolvedValueOnce(null);

      await expect(
        addShoppingItemEntry(userId, { ingredientId: 999, quantity: 100 }, prismaMock as any),
      ).rejects.toThrow(AppError);
    });

    it('3. Tạo mới mục nguyên liệu chuẩn trong giỏ khi chưa có sẵn', async () => {
      prismaMock.ingredient.findUnique.mockResolvedValueOnce({
        id: 1,
        name: 'Thịt bò thăn',
        standardUnit: 'gram',
      });
      prismaMock.shoppingListItem.findUnique
        .mockResolvedValueOnce(null)
        .mockResolvedValueOnce({
          id: 'item-new-1',
          userId,
          ingredientId: 1,
          quantity: 250,
          unit: 'gram',
          isChecked: false,
          note: null,
          ingredient: { id: 1, name: 'Thịt bò thăn', standardUnit: 'gram', imageUrl: null },
          sourceRecipe: null,
          sources: [],
          createdAt: new Date(),
          updatedAt: new Date(),
        });
      prismaMock.shoppingListItem.create.mockResolvedValueOnce({ id: 'item-new-1' });

      const result = await addShoppingItemEntry(
        userId,
        { ingredientId: 1, quantity: 250 },
        prismaMock as any,
      );

      expect(result.aggregated).toBe(false);
      expect(result.item.name).toBe('Thịt bò thăn');
      expect(result.item.quantity).toBe(250);
    });

    it('4. Cộng dồn định lượng khi nguyên liệu chuẩn đã tồn tại trong giỏ', async () => {
      prismaMock.ingredient.findUnique.mockResolvedValueOnce({
        id: 1,
        name: 'Thịt bò thăn',
        standardUnit: 'gram',
      });
      prismaMock.shoppingListItem.findUnique
        .mockResolvedValueOnce({
          id: 'item-existing-1',
          userId,
          ingredientId: 1,
          quantity: 200,
          sourceRecipeId: null,
        })
        .mockResolvedValueOnce({
          id: 'item-existing-1',
          userId,
          ingredientId: 1,
          quantity: 450,
          unit: 'gram',
          isChecked: false,
          note: null,
          ingredient: { id: 1, name: 'Thịt bò thăn', standardUnit: 'gram', imageUrl: null },
          sourceRecipe: null,
          sources: [],
          createdAt: new Date(),
          updatedAt: new Date(),
        });
      prismaMock.shoppingListItem.update.mockResolvedValueOnce({ id: 'item-existing-1' });

      const result = await addShoppingItemEntry(
        userId,
        { ingredientId: 1, quantity: 250 },
        prismaMock as any,
      );

      expect(result.aggregated).toBe(true);
      expect(prismaMock.shoppingListItem.update).toHaveBeenCalledWith({
        where: { id: 'item-existing-1' },
        data: expect.objectContaining({
          quantity: 450,
          totalQuantity: 450,
          isChecked: false,
          isPurchased: false,
        }),
      });
      expect(result.item.quantity).toBe(450);
    });

    it('5. Tạo mới mục tùy chỉnh (customName) không gắn ingredientId', async () => {
      prismaMock.shoppingListItem.create.mockResolvedValueOnce({
        id: 'item-custom-1',
        userId,
        ingredientId: null,
        customName: 'Nước tương đặc biệt',
        quantity: 1,
        unit: 'chai',
        isChecked: false,
        note: 'Loại ít muối',
        ingredient: null,
        sourceRecipe: null,
        sources: [],
        createdAt: new Date(),
        updatedAt: new Date(),
      });

      const result = await addShoppingItemEntry(
        userId,
        { customName: 'Nước tương đặc biệt', quantity: 1, unit: 'chai', note: 'Loại ít muối' },
        prismaMock as any,
      );

      expect(result.aggregated).toBe(false);
      expect(result.item.name).toBe('Nước tương đặc biệt');
      expect(result.item.source.type).toBe('MANUAL');
    });
  });

  describe('addMissingFromRecipeService', () => {
    it('6. Báo lỗi 404 nếu công thức không tồn tại', async () => {
      prismaMock.recipe.findUnique.mockResolvedValueOnce(null);

      await expect(
        addMissingFromRecipeService(userId, 'missing-rec', {}, prismaMock as any),
      ).rejects.toThrow(AppError);
    });

    it('7. Trừ nguyên liệu có trong tủ lạnh và nhân hệ số khẩu phần servingsMultiplier', async () => {
      prismaMock.recipe.findUnique.mockResolvedValueOnce({
        id: recipeId,
        title: 'Bò Xào Húng Quế',
        ingredients: [
          {
            ingredientId: 1,
            quantity: 300,
            note: null,
            ingredient: { id: 1, name: 'Thịt bò thăn', standardUnit: 'gram' },
          },
          {
            ingredientId: 20,
            quantity: 50,
            note: null,
            ingredient: { id: 20, name: 'Húng quế', standardUnit: 'gram' },
          },
        ],
      });
      // Tủ lạnh đã có 100g thịt bò (cần 300*2 - 100 = 500g) và 120g húng quế (đủ, bỏ qua)
      prismaMock.userFridgeItem.findMany.mockResolvedValueOnce([
        { ingredientId: 1, quantity: 100 },
        { ingredientId: 20, quantity: 120 },
      ]);
      prismaMock.shoppingListItem.findUnique
        .mockResolvedValueOnce(null)
        .mockResolvedValueOnce({
          id: 'item-uuid-1',
          userId,
          ingredientId: 1,
          quantity: 500,
          unit: 'gram',
          isChecked: false,
          note: null,
          ingredient: { id: 1, name: 'Thịt bò thăn', standardUnit: 'gram', imageUrl: null },
          sourceRecipe: { id: recipeId, title: 'Bò Xào Húng Quế', thumbnailUrl: null },
          sources: [
            { recipeId, addedQuantity: 500, recipe: { id: recipeId, title: 'Bò Xào Húng Quế', thumbnailUrl: null } },
          ],
          createdAt: new Date(),
          updatedAt: new Date(),
        });
      prismaMock.shoppingListItem.create.mockResolvedValueOnce({ id: 'item-uuid-1' });
      prismaMock.shoppingListRecipeSource.findUnique.mockResolvedValueOnce(null);
      prismaMock.shoppingListRecipeSource.create.mockResolvedValueOnce({});

      const result = await addMissingFromRecipeService(
        userId,
        recipeId,
        { subtractFridge: true, servingsMultiplier: 2 },
        prismaMock as any,
      );

      expect(result.recipeTitle).toBe('Bò Xào Húng Quế');
      expect(result.addedItems).toHaveLength(1);
      expect(result.addedItems[0].quantity).toBe(500);
      expect(prismaMock.shoppingListRecipeSource.create).toHaveBeenCalledWith({
        data: { shoppingItemId: 'item-uuid-1', recipeId, addedQuantity: 500 },
      });
    });

    it('8. Cộng dồn khi nguyên liệu đã có từ món khác (tránh lỗi P2002)', async () => {
      prismaMock.recipe.findUnique.mockResolvedValueOnce({
        id: 'rec-2',
        title: 'Phở Bò',
        ingredients: [
          {
            ingredientId: 1,
            quantity: 200,
            note: null,
            ingredient: { id: 1, name: 'Thịt bò thăn', standardUnit: 'gram' },
          },
        ],
      });
      prismaMock.userFridgeItem.findMany.mockResolvedValueOnce([]);
      prismaMock.shoppingListItem.findUnique
        .mockResolvedValueOnce({
          id: 'item-uuid-1',
          userId,
          ingredientId: 1,
          quantity: 300,
          sourceRecipeId: 'rec-1',
          isChecked: true,
        })
        .mockResolvedValueOnce({
          id: 'item-uuid-1',
          userId,
          ingredientId: 1,
          quantity: 500,
          isChecked: false,
          note: null,
          ingredient: { id: 1, name: 'Thịt bò thăn', standardUnit: 'gram', imageUrl: null },
          sourceRecipe: { id: 'rec-1', title: 'Bò Xào', thumbnailUrl: null },
          sources: [
            { recipeId: 'rec-1', addedQuantity: 300, recipe: { id: 'rec-1', title: 'Bò Xào', thumbnailUrl: null } },
            { recipeId: 'rec-2', addedQuantity: 200, recipe: { id: 'rec-2', title: 'Phở Bò', thumbnailUrl: null } },
          ],
          createdAt: new Date(),
          updatedAt: new Date(),
        });
      prismaMock.shoppingListItem.update.mockResolvedValueOnce({ id: 'item-uuid-1' });
      prismaMock.shoppingListRecipeSource.findUnique.mockResolvedValueOnce(null);
      prismaMock.shoppingListRecipeSource.create.mockResolvedValueOnce({});

      const result = await addMissingFromRecipeService(userId, 'rec-2', { subtractFridge: true }, prismaMock as any);

      expect(prismaMock.shoppingListItem.create).not.toHaveBeenCalled();
      expect(prismaMock.shoppingListItem.update).toHaveBeenCalledWith({
        where: { id: 'item-uuid-1' },
        data: expect.objectContaining({
          quantity: 500,
          totalQuantity: 500,
          isChecked: false,
          isPurchased: false,
        }),
      });
      expect(result.addedItems).toHaveLength(1);
      expect(result.addedItems[0].quantity).toBe(500);
      expect(result.addedItems[0].sources).toHaveLength(2);
    });
  });

  describe('toggleShoppingItemService, updateShoppingItemEntry, clearCheckedShoppingItemsService, deleteShoppingItemEntry', () => {
    it('9. Đánh dấu đã mua / chưa mua (isChecked)', async () => {
      prismaMock.shoppingListItem.findFirst.mockResolvedValueOnce({
        id: 'item-1',
        userId,
        isChecked: false,
      });
      prismaMock.shoppingListItem.update.mockResolvedValueOnce({
        id: 'item-1',
        userId,
        ingredientId: null,
        customName: 'Hành lá',
        quantity: 2,
        unit: 'bó',
        isChecked: true,
        note: null,
        ingredient: null,
        sourceRecipe: null,
        sources: [],
        createdAt: new Date(),
        updatedAt: new Date(),
      });

      const result = await toggleShoppingItemService(userId, 'item-1', true, prismaMock as any);
      expect(result.isChecked).toBe(true);
    });

    it('10. Cập nhật định lượng và ghi chú của 1 mục giỏ đi chợ', async () => {
      prismaMock.shoppingListItem.findFirst.mockResolvedValueOnce({
        id: 'item-1',
        userId,
        quantity: 300,
      });
      prismaMock.shoppingListItem.update.mockResolvedValueOnce({
        id: 'item-1',
        userId,
        ingredientId: 1,
        quantity: 450,
        unit: 'gram',
        isChecked: false,
        note: 'Mua thịt tươi',
        ingredient: { id: 1, name: 'Thịt bò thăn', standardUnit: 'gram', imageUrl: null },
        sourceRecipe: null,
        sources: [],
        createdAt: new Date(),
        updatedAt: new Date(),
      });

      const result = await updateShoppingItemEntry(
        userId,
        'item-1',
        { quantity: 450, note: 'Mua thịt tươi' },
        prismaMock as any,
      );
      expect(result.quantity).toBe(450);
      expect(result.note).toBe('Mua thịt tươi');
    });

    it('11. Xóa các mục đã mua (isChecked = true)', async () => {
      prismaMock.shoppingListItem.deleteMany.mockResolvedValueOnce({ count: 3 });

      const result = await clearCheckedShoppingItemsService(userId, prismaMock as any);
      expect(prismaMock.shoppingListItem.deleteMany).toHaveBeenCalledWith({
        where: { userId, isChecked: true },
      });
      expect(result.deletedCount).toBe(3);
    });

    it('12. Xóa 1 mục khỏi giỏ đi chợ và báo lỗi 404 nếu không tìm thấy', async () => {
      prismaMock.shoppingListItem.findFirst.mockResolvedValueOnce({
        id: 'item-1',
        userId,
      });
      prismaMock.shoppingListItem.delete.mockResolvedValueOnce({});

      const result = await deleteShoppingItemEntry(userId, 'item-1', prismaMock as any);
      expect(result.message).toContain('Đã xóa mục khỏi giỏ đi chợ');

      prismaMock.shoppingListItem.findFirst.mockResolvedValueOnce(null);
      await expect(
        deleteShoppingItemEntry(userId, 'not-found', prismaMock as any),
      ).rejects.toThrow(AppError);
    });
  });
});
