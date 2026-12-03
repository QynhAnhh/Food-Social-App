import { prismaMock } from './setup';
import { updateRecipeStatusService } from '../src/modules/recipes/recipes.service';
import { ErrorCodes, ForbiddenError } from '../src/common/errors';

describe('updateRecipeStatusService - Phân quyền trạng thái công thức', () => {
  const authorId = 'user-author-1';
  const otherUserId = 'user-other-2';
  const adminId = 'admin-1';

  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('1. Chặn chủ công thức tự công khai lại món đã bị ADMIN ẩn (HIDDEN -> PUBLISHED)', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-1',
      authorId,
      status: 'HIDDEN',
    });

    await expect(
      updateRecipeStatusService('rec-1', 'PUBLISHED', authorId, 'USER', prismaMock as any),
    ).rejects.toMatchObject({
      statusCode: 403,
      errorCode: ErrorCodes.FORBIDDEN_RESOURCE,
    });

    expect(prismaMock.recipe.update).not.toHaveBeenCalled();
  });

  it('2. Chặn chủ công thức tự đặt trạng thái HIDDEN (chỉ dùng DRAFT cho nháp)', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-1',
      authorId,
      status: 'PUBLISHED',
    });

    await expect(
      updateRecipeStatusService('rec-1', 'HIDDEN', authorId, 'USER', prismaMock as any),
    ).rejects.toThrow(ForbiddenError);

    expect(prismaMock.recipe.update).not.toHaveBeenCalled();
  });

  it('3. Cho phép chủ công thức chuyển qua lại giữa DRAFT và PUBLISHED', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-1',
      authorId,
      status: 'DRAFT',
    });
    prismaMock.recipe.update.mockResolvedValueOnce({
      id: 'rec-1',
      authorId,
      status: 'PUBLISHED',
    });

    const updated = await updateRecipeStatusService(
      'rec-1',
      'PUBLISHED',
      authorId,
      'USER',
      prismaMock as any,
    );

    expect(prismaMock.recipe.update).toHaveBeenCalledWith({
      where: { id: 'rec-1' },
      data: { status: 'PUBLISHED' },
    });
    expect(updated.status).toBe('PUBLISHED');
  });

  it('4. Chặn người dùng khác (không phải tác giả hoặc ADMIN) đổi trạng thái', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-1',
      authorId,
      status: 'PUBLISHED',
    });

    await expect(
      updateRecipeStatusService('rec-1', 'DRAFT', otherUserId, 'USER', prismaMock as any),
    ).rejects.toMatchObject({
      statusCode: 403,
      errorCode: ErrorCodes.FORBIDDEN_RESOURCE,
    });

    expect(prismaMock.recipe.update).not.toHaveBeenCalled();
  });

  it('5. Cho phép ADMIN mở công khai lại món đang bị HIDDEN', async () => {
    prismaMock.recipe.findUnique.mockResolvedValueOnce({
      id: 'rec-1',
      authorId,
      status: 'HIDDEN',
    });
    prismaMock.recipe.update.mockResolvedValueOnce({
      id: 'rec-1',
      authorId,
      status: 'PUBLISHED',
    });

    const updated = await updateRecipeStatusService(
      'rec-1',
      'PUBLISHED',
      adminId,
      'ADMIN',
      prismaMock as any,
    );

    expect(prismaMock.recipe.update).toHaveBeenCalledWith({
      where: { id: 'rec-1' },
      data: { status: 'PUBLISHED' },
    });
    expect(updated.status).toBe('PUBLISHED');
  });
});
