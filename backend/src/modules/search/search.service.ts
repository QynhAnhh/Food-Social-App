import { PrismaClient } from '@prisma/client';
import { prisma as defaultPrisma } from '../../config/prisma';
import { normalizeCategory } from '../master-data/master-data.service';

export interface GlobalSearchOptions {
  q: string;
  type?: string;
  page?: number;
  limit?: number;
  category?: string;
  group?: string;
  currentUserId?: string;
}

export interface PaginationResult<T> {
  items: T[];
  total: number;
  page: number;
  totalPages: number;
}

export interface GlobalSearchResult {
  keyword: string;
  recipes: PaginationResult<any>;
  users: PaginationResult<any>;
  ingredients: PaginationResult<any>;
}

/**
 * Tìm kiếm toàn cục (Global Search) cho công thức, người dùng và nguyên liệu
 */
export async function globalSearchService(
  options: GlobalSearchOptions,
  prismaClient: PrismaClient = defaultPrisma as any,
): Promise<GlobalSearchResult> {
  const db: any = prismaClient;
  const q = options.q.trim();
  const type = String(options.type || 'all').toLowerCase();
  const page = Math.max(Number(options.page) || 1, 1);
  const limit = Math.min(Math.max(Number(options.limit) || 10, 1), 50);
  const skip = (page - 1) * limit;
  const rawCategory = String(options.category || options.group || '').trim();

  if (!q && !options.category && !options.group) {
    return {
      keyword: '',
      recipes: { items: [], total: 0, page, totalPages: 0 },
      users: { items: [], total: 0, page, totalPages: 0 },
      ingredients: { items: [], total: 0, page, totalPages: 0 },
    };
  }

  let recipesResult: PaginationResult<any> = { items: [], total: 0, page, totalPages: 0 };
  let usersResult: PaginationResult<any> = { items: [], total: 0, page, totalPages: 0 };
  let ingredientsResult: PaginationResult<any> = { items: [], total: 0, page, totalPages: 0 };

  // 1. Tìm kiếm công thức (recipes)
  if (type === 'all' || type === 'recipes') {
    const where: any = {
      status: 'PUBLISHED',
      OR: [
        { title: { contains: q, mode: 'insensitive' } },
        { description: { contains: q, mode: 'insensitive' } },
        {
          ingredients: {
            some: {
              ingredient: {
                name: { contains: q, mode: 'insensitive' },
              },
            },
          },
        },
      ],
    };

    const [totalRecipes, recipes] = await Promise.all([
      db.recipe.count({ where }),
      db.recipe.findMany({
        where,
        skip,
        take: limit,
        orderBy: { averageRating: 'desc' },
        include: {
          author: {
            select: {
              id: true,
              nickname: true,
              fullName: true,
              avatarUrl: true,
            },
          },
          category: {
            select: {
              id: true,
              name: true,
              slug: true,
            },
          },
          dietaryTags: {
            include: {
              dietaryRegime: true,
            },
          },
        },
      }),
    ]);

    let favoriteRecipeIdSet = new Set<string>();
    if (options.currentUserId && recipes.length > 0) {
      const favorites = await db.favoriteRecipe.findMany({
        where: {
          userId: options.currentUserId,
          recipeId: { in: recipes.map((r: any) => r.id) },
        },
        select: { recipeId: true },
      });
      favoriteRecipeIdSet = new Set(favorites.map((f: any) => f.recipeId));
    }

    recipesResult = {
      items: recipes.map((r: any) => ({
        id: r.id,
        title: r.title,
        description: r.description,
        thumbnailUrl: r.thumbnailUrl,
        servings: r.servings,
        cookingTime: r.cookingTime,
        averageRating: Number(r.averageRating),
        ratingCount: r.ratingCount,
        category: r.category,
        dietaryRegimes: (r.dietaryTags || []).map((dt: any) => ({
          id: dt.dietaryRegime.id,
          name: dt.dietaryRegime.name,
          slug: dt.dietaryRegime.slug,
        })),
        author: r.author,
        isLikedByCurrentUser: favoriteRecipeIdSet.has(r.id),
      })),
      total: totalRecipes,
      page,
      totalPages: Math.ceil(totalRecipes / limit),
    };
  }

  // 2. Tìm kiếm người dùng / đầu bếp (users)
  if (type === 'all' || type === 'users') {
    const where: any = {
      status: 'PUBLISHED',
      OR: [
        { nickname: { contains: q, mode: 'insensitive' } },
        { fullName: { contains: q, mode: 'insensitive' } },
      ],
    };

    const [totalUsers, users] = await Promise.all([
      db.user.count({ where }),
      db.user.findMany({
        where,
        skip,
        take: limit,
        select: {
          id: true,
          nickname: true,
          fullName: true,
          avatarUrl: true,
          bio: true,
          _count: {
            select: {
              recipes: true,
              followers: true,
            },
          },
        },
      }),
    ]);

    let followingUserIdSet = new Set<string>();
    if (options.currentUserId && users.length > 0) {
      const follows = await db.follow.findMany({
        where: {
          followerId: options.currentUserId,
          followingId: { in: users.map((u: any) => u.id) },
        },
        select: { followingId: true },
      });
      followingUserIdSet = new Set(follows.map((f: any) => f.followingId));
    }

    usersResult = {
      items: users.map((u: any) => ({
        id: u.id,
        nickname: u.nickname,
        fullName: u.fullName,
        avatarUrl: u.avatarUrl,
        bio: u.bio,
        recipesCount: u._count.recipes,
        followersCount: u._count.followers,
        isFollowing: followingUserIdSet.has(u.id),
      })),
      total: totalUsers,
      page,
      totalPages: Math.ceil(totalUsers / limit),
    };
  }

  // 3. Tìm kiếm nguyên liệu (ingredients)
  if (type === 'all' || type === 'ingredients') {
    const where: any = {};
    if (q) {
      where.name = { contains: q, mode: 'insensitive' };
    }
    if (rawCategory && rawCategory.toLowerCase() !== 'all' && rawCategory.toLowerCase() !== 'tất cả') {
      const matched = normalizeCategory(rawCategory);
      where.category = { equals: matched, mode: 'insensitive' };
    }

    const [totalIngredients, ingredients] = await Promise.all([
      db.ingredient.count({ where }),
      db.ingredient.findMany({
        where,
        skip,
        take: limit,
        orderBy: { name: 'asc' },
      }),
    ]);

    const safeIngredients = Array.isArray(ingredients) ? ingredients : [];
    const safeTotal = typeof totalIngredients === 'number' ? totalIngredients : safeIngredients.length;

    ingredientsResult = {
      items: safeIngredients.map((ing: any) => ({
        id: ing.id,
        name: ing.name,
        category: ing.category,
        standardUnit: ing.standardUnit,
        imageUrl: ing.imageUrl,
        isAllergenCommon: ing.isAllergenCommon,
      })),
      total: safeTotal,
      page,
      totalPages: Math.ceil(safeTotal / limit),
    };
  }

  return {
    keyword: q,
    recipes: recipesResult,
    users: usersResult,
    ingredients: ingredientsResult,
  };
}
