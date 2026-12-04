const VITE_ENV = (import.meta as unknown as { env?: Record<string, string | boolean | undefined> }).env ?? {};
const API_BASE = String(
  VITE_ENV.VITE_API_BASE_URL ||
    (VITE_ENV.PROD ? 'https://food-social-backend.onrender.com/api/v1' : '/api/v1'),
).replace(/\/$/, '');
const ADMIN_AUTH_STORAGE_KEY = 'food_social_admin_auth';

function getStoredAdminToken(): string | undefined {
  try {
    const saved = localStorage.getItem(ADMIN_AUTH_STORAGE_KEY);
    if (!saved) return undefined;
    const parsed = JSON.parse(saved) as { token?: string; expiresAt?: number };
    if (!parsed?.token || (typeof parsed.expiresAt === 'number' && Date.now() >= parsed.expiresAt)) {
      return undefined;
    }
    return parsed.token;
  } catch {
    return undefined;
  }
}

function getAuthHeaders(token?: string, includeJson = true): Record<string, string> {
  const effectiveToken = token || getStoredAdminToken();
  return {
    ...(includeJson ? { 'Content-Type': 'application/json' } : {}),
    ...(effectiveToken ? { Authorization: `Bearer ${effectiveToken}` } : {}),
  };
}

export interface AdminLoginResponse {
  token: string;
  expiresAt: number;
  user: {
    id: string;
    email: string;
    nickname: string | null;
    fullName: string;
    role: 'ADMIN';
  };
}

export async function adminLoginApi(
  email: string,
  password: string,
): Promise<{ ok: true; data: AdminLoginResponse } | { ok: false; message: string }> {
  // 1. Ưu tiên đăng nhập Firebase Auth thật (Email/Password) nếu có VITE_FIREBASE_API_KEY
  const firebaseWebApiKey = (import.meta as any).env?.VITE_FIREBASE_API_KEY as string | undefined;
  if (firebaseWebApiKey) {
    try {
      const fbRes = await fetch(
        `https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${encodeURIComponent(firebaseWebApiKey)}`,
        {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ email, password, returnSecureToken: true }),
        },
      );
      const fbJson = await fbRes.json().catch(() => null);
      if (fbRes.ok && fbJson?.idToken) {
        const syncRes = await fetch(`${API_BASE}/auth/google`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ idToken: fbJson.idToken }),
        });
        const syncJson = await syncRes.json().catch(() => null);
        const user = syncJson?.data?.user;
        if (syncRes.ok && user?.role === 'ADMIN') {
          const expiresInMs = Number(fbJson.expiresIn || 3600) * 1000;
          return {
            ok: true,
            data: {
              token: fbJson.idToken,
              expiresAt: Date.now() + expiresInMs,
              user: {
                id: user.id,
                email: user.email,
                nickname: user.nickname ?? null,
                fullName: user.fullName || 'Quản Trị Viên',
                role: 'ADMIN',
              },
            },
          };
        }
        if (syncRes.ok && user && user.role !== 'ADMIN') {
          return {
            ok: false,
            message: 'Tài khoản Firebase này không có quyền Quản trị viên (ADMIN).',
          };
        }
      }
    } catch (err) {
      console.warn('Firebase Auth admin login không khả dụng, thử Backend admin-login:', err);
    }
  }

  // 2. Đăng nhập qua Backend API (/api/v1/auth/admin-login) gắn với tài khoản ADMIN trong DB
  try {
    const res = await fetch(`${API_BASE}/auth/admin-login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    });
    const json = await res.json().catch(() => null);
    if (!res.ok || !json?.success || !json?.data?.token) {
      return {
        ok: false,
        message: json?.message || 'Tài khoản hoặc mật khẩu không chính xác.',
      };
    }
    return { ok: true, data: json.data as AdminLoginResponse };
  } catch (err) {
    console.error('Lỗi gọi API admin-login:', err);
    return {
      ok: false,
      message: 'Không thể kết nối đến máy chủ Backend. Vui lòng kiểm tra server.',
    };
  }
}

export interface Ingredient {
  id: number;
  name: string;
  category: string | null;
  standardUnit: string;
  imageUrl: string | null;
  isAllergenCommon: boolean;
  isVerified?: boolean;
  createdBy?: string | null;
  createdAt?: string;
  updatedAt?: string;
}

export interface Category {
  id: number;
  name: string;
  slug: string;
  iconUrl: string | null;
  isHidden?: boolean;
}

export interface DietaryRegime {
  id: number;
  name: string;
  slug: string;
  description: string | null;
  isHidden?: boolean;
}

export interface RecipeItem {
  id: string;
  title: string;
  description: string | null;
  thumbnailUrl: string | null;
  status?: string;
  author: {
    id: string;
    nickname: string | null;
    fullName: string;
    avatarUrl: string | null;
  };
  category: {
    id: number;
    name: string;
  } | null;
  averageRating: number;
  ratingCount: number;
  cookingTime: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface ReportItem {
  id: string;
  reporterId: string;
  type: 'RECIPE' | 'COMMENT';
  reason: string;
  details: string | null;
  status: 'PENDING' | 'RESOLVED' | 'DISMISSED';
  adminNote: string | null;
  createdAt: string;
  reporter: {
    id: string;
    fullName: string;
    nickname: string | null;
    email: string;
  };
  recipe?: {
    id: string;
    title: string;
    thumbnailUrl: string;
    status: string;
    author: { id: string; fullName: string; nickname: string | null };
  } | null;
  comment?: {
    id: string;
    content: string | null;
    imageUrl: string | null;
    imageUrls?: string[];
    recipeId: string;
    user: { id: string; fullName: string; nickname: string | null };
  } | null;
}

export async function fetchUnverifiedIngredients(token?: string): Promise<Ingredient[]> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/unverified`, {
      headers: getAuthHeaders(token),
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}: Không thể tải danh sách nguyên liệu chờ duyệt`);
    const json = await res.json();
    if (Array.isArray(json.data?.items)) return json.data.items;
    return Array.isArray(json.data) ? json.data : [];
  } catch (err) {
    console.error('Lỗi gọi API unverified ingredients:', err);
    return [];
  }
}

export async function verifyIngredient(id: number, token?: string): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/${id}/verify`, {
      method: 'PATCH',
      headers: getAuthHeaders(token),
      body: JSON.stringify({}),
    });
    return res.ok;
  } catch (err) {
    console.error('Lỗi khi duyệt nguyên liệu:', err);
    return false;
  }
}

export async function fetchStandardIngredients(sort?: string): Promise<Ingredient[]> {
  try {
    const params = new URLSearchParams({ limit: '200', isVerified: 'true' });
    if (sort) params.set('sort', sort);
    const res = await fetch(`${API_BASE}/ingredients?${params.toString()}`, {
      headers: getAuthHeaders(),
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}: Không thể tải từ điển nguyên liệu`);
    const json = await res.json();
    if (Array.isArray(json.data?.items)) return json.data.items;
    return Array.isArray(json.data) ? json.data : [];
  } catch (err) {
    console.error('Lỗi gọi API ingredients:', err);
    return [];
  }
}

export async function fetchCategories(): Promise<Category[]> {
  try {
    const res = await fetch(`${API_BASE}/categories`, {
      headers: getAuthHeaders(),
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}: Không thể tải danh mục`);
    const json = await res.json();
    if (Array.isArray(json.data?.items)) return json.data.items;
    return Array.isArray(json.data) ? json.data : [];
  } catch (err) {
    console.error('Lỗi gọi API categories:', err);
    return [];
  }
}

export async function fetchRecipes(sort?: string, token?: string): Promise<RecipeItem[]> {
  try {
    const params = new URLSearchParams({ limit: '50', status: 'ALL', useDefaultFilter: 'false' });
    if (sort) params.set('sortBy', sort);
    const res = await fetch(`${API_BASE}/recipes?${params.toString()}`, {
      headers: getAuthHeaders(token),
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}: Không thể tải công thức`);
    const json = await res.json();
    return Array.isArray(json.data?.items) ? json.data.items : [];
  } catch (err) {
    console.error('Lỗi gọi API recipes:', err);
    return [];
  }
}

export async function fetchAdminReports(token?: string, status?: string): Promise<ReportItem[]> {
  try {
    const params = new URLSearchParams({ limit: '100' });
    if (status) params.set('status', status);
    const res = await fetch(`${API_BASE}/reports/admin?${params.toString()}`, {
      headers: getAuthHeaders(token),
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}: Không thể tải danh sách báo cáo`);
    const json = await res.json();
    if (Array.isArray(json.data?.items)) return json.data.items;
    return Array.isArray(json.data) ? json.data : [];
  } catch (err) {
    console.error('Lỗi gọi API reports/admin:', err);
    return [];
  }
}

export async function resolveAdminReport(
  reportId: string,
  data: {
    status: 'RESOLVED' | 'DISMISSED';
    adminNote?: string;
    action?: 'HIDE_RECIPE' | 'DELETE_COMMENT' | 'NONE';
  },
  token?: string,
): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/reports/admin/${reportId}/resolve`, {
      method: 'PATCH',
      headers: getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    return res.ok;
  } catch (err) {
    console.error('Lỗi khi xử lý báo cáo:', err);
    return false;
  }
}

export async function fetchDietaryRegimes(): Promise<DietaryRegime[]> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes`, {
      headers: getAuthHeaders(),
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}: Không thể tải chế độ ăn`);
    const json = await res.json();
    if (Array.isArray(json.data?.items)) return json.data.items;
    return Array.isArray(json.data) ? json.data : [];
  } catch (err) {
    console.error('Lỗi gọi API dietary-regimes:', err);
    return [];
  }
}

export async function createCategoryApi(
  data: { name: string; slug?: string; iconUrl?: string },
  token?: string,
): Promise<Category | null> {
  try {
    const res = await fetch(`${API_BASE}/categories`, {
      method: 'POST',
      headers: getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function updateCategoryApi(
  id: number,
  data: { name?: string; slug?: string; iconUrl?: string },
  token?: string,
): Promise<Category | null> {
  try {
    const res = await fetch(`${API_BASE}/categories/${id}`, {
      method: 'PUT',
      headers: getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function deleteCategoryApi(id: number, token?: string): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/categories/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders(token),
    });
    return res.ok;
  } catch {
    return false;
  }
}

export async function createDietaryRegimeApi(
  data: { name: string; slug?: string; description?: string },
  token?: string,
): Promise<DietaryRegime | null> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes`, {
      method: 'POST',
      headers: getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function updateDietaryRegimeApi(
  id: number,
  data: { name?: string; slug?: string; description?: string },
  token?: string,
): Promise<DietaryRegime | null> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes/${id}`, {
      method: 'PUT',
      headers: getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function deleteDietaryRegimeApi(id: number, token?: string): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders(token),
    });
    return res.ok;
  } catch {
    return false;
  }
}

export async function createIngredientApi(
  data: { name: string; category?: string; standardUnit?: string; isAllergenCommon?: boolean },
  token?: string,
): Promise<Ingredient | null> {
  try {
    const res = await fetch(`${API_BASE}/ingredients`, {
      method: 'POST',
      headers: getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function updateIngredientApi(
  id: number,
  data: { name?: string; category?: string; standardUnit?: string; isAllergenCommon?: boolean; isVerified?: boolean },
  token?: string,
): Promise<Ingredient | null> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/${id}`, {
      method: 'PUT',
      headers: getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function deleteIngredientApi(id: number, token?: string): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders(token),
    });
    return res.ok;
  } catch {
    return false;
  }
}

export async function updateRecipeStatusApi(id: string, status: string, token?: string): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/recipes/${id}/status`, {
      method: 'PATCH',
      headers: getAuthHeaders(token),
      body: JSON.stringify({ status }),
    });
    return res.ok;
  } catch {
    return false;
  }
}

export async function deleteRecipeApi(id: string, token?: string): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/recipes/${id}`, {
      method: 'DELETE',
      headers: getAuthHeaders(token),
    });
    return res.ok;
  } catch {
    return false;
  }
}

export interface CreateRecipeStepInput {
  stepNumber: number;
  instruction: string;
  imageUrl?: string | null;
  timerSeconds?: number | null;
}

export interface CreateRecipeIngredientInput {
  ingredientId: number;
  quantity: number;
  note?: string | null;
}

export interface CreateRecipeInput {
  title: string;
  description?: string;
  categoryId: number;
  thumbnailUrl: string;
  cookingTime: number;
  servings?: number;
  status?: 'PUBLISHED' | 'HIDDEN' | 'DRAFT';
  dietaryTagIds?: number[];
  steps: CreateRecipeStepInput[];
  ingredients: CreateRecipeIngredientInput[];
}

export async function uploadImageApi(file: File, token?: string): Promise<string | null> {
  try {
    const formData = new FormData();
    formData.append('file', file);

    const res = await fetch(`${API_BASE}/upload/image`, {
      method: 'POST',
      headers: getAuthHeaders(token, false),
      body: formData,
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data?.url || null;
  } catch (err) {
    console.error('Lỗi khi tải ảnh:', err);
    return null;
  }
}

export async function createRecipeApi(data: CreateRecipeInput, token?: string): Promise<RecipeItem | null> {
  try {
    const res = await fetch(`${API_BASE}/recipes`, {
      method: 'POST',
      headers: getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}
