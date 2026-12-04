import { getFirebaseIdToken, signInWithGoogle, signOutAdmin } from './firebase';

const API_BASE = String(
  import.meta.env.VITE_API_BASE_URL ||
    (import.meta.env.PROD ? 'https://food-social-backend.onrender.com/api/v1' : '/api/v1'),
).replace(/\/$/, '');

/**
 * Header xác thực cho mọi request Admin: luôn dùng Firebase ID Token mới nhất của tài khoản Google
 * đang đăng nhập (SDK tự làm mới token mỗi giờ). Tham số `token` chỉ để tương thích chữ ký cũ.
 */
async function getAuthHeaders(token?: string, includeJson = true): Promise<Record<string, string>> {
  const effectiveToken = (await getFirebaseIdToken()) || token;
  return {
    ...(includeJson ? { 'Content-Type': 'application/json' } : {}),
    ...(effectiveToken ? { Authorization: `Bearer ${effectiveToken}` } : {}),
  };
}

export interface AdminProfile {
  id: string;
  email: string;
  nickname: string | null;
  fullName: string;
  avatarUrl: string | null;
  role: 'ADMIN';
}

type AdminAuthResult = { ok: true; data: AdminProfile } | { ok: false; message: string };

function toAdminProfile(user: any): AdminProfile {
  return {
    id: user.id,
    email: user.email,
    nickname: user.nickname ?? null,
    fullName: user.fullName || 'Quản Trị Viên',
    avatarUrl: user.avatarUrl ?? null,
    role: 'ADMIN',
  };
}

const NOT_ADMIN_MESSAGE =
  'Tài khoản Google này không có quyền Quản trị viên (ADMIN). Vui lòng liên hệ quản trị hệ thống để được cấp quyền.';

/**
 * Đăng nhập Admin Dashboard bằng tài khoản Google (Firebase Auth).
 * 1. Mở popup Google → lấy Firebase ID Token.
 * 2. Đồng bộ tài khoản qua POST /auth/google (backend tự cấp ADMIN nếu email nằm trong ADMIN_EMAILS).
 * 3. Chỉ cho vào Dashboard khi role = ADMIN; ngược lại đăng xuất khỏi Firebase.
 */
export async function adminGoogleLoginApi(): Promise<AdminAuthResult> {
  let idToken: string;
  try {
    const firebaseUser = await signInWithGoogle();
    idToken = await firebaseUser.getIdToken();
  } catch (err: any) {
    const code: string = err?.code || '';
    if (code === 'auth/popup-closed-by-user' || code === 'auth/cancelled-popup-request') {
      return { ok: false, message: 'Bạn đã đóng cửa sổ đăng nhập Google.' };
    }
    if (code === 'auth/popup-blocked') {
      return { ok: false, message: 'Trình duyệt đã chặn popup. Vui lòng cho phép popup và thử lại.' };
    }
    if (code === 'auth/unauthorized-domain') {
      return {
        ok: false,
        message: 'Tên miền này chưa được thêm vào Authorized domains trong Firebase Console.',
      };
    }
    console.error('Lỗi đăng nhập Google:', err);
    return { ok: false, message: err?.message || 'Không thể đăng nhập bằng Google.' };
  }

  try {
    const res = await fetch(`${API_BASE}/auth/google`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ idToken }),
    });
    const json = await res.json().catch(() => null);
    const user = json?.data?.user;

    if (!res.ok || !user) {
      await signOutAdmin();
      return { ok: false, message: json?.message || 'Không thể xác thực tài khoản với máy chủ.' };
    }
    if (user.role !== 'ADMIN') {
      await signOutAdmin();
      return { ok: false, message: NOT_ADMIN_MESSAGE };
    }
    return { ok: true, data: toAdminProfile(user) };
  } catch (err) {
    console.error('Lỗi gọi API auth/google:', err);
    await signOutAdmin();
    return {
      ok: false,
      message: 'Không thể kết nối đến máy chủ Backend. Vui lòng kiểm tra server.',
    };
  }
}

/**
 * Kiểm tra lại phiên Admin hiện tại (khi tải lại trang) qua GET /auth/me.
 */
export async function fetchAdminSessionApi(): Promise<AdminAuthResult> {
  try {
    const res = await fetch(`${API_BASE}/auth/me`, {
      headers: await getAuthHeaders(),
    });
    const json = await res.json().catch(() => null);
    const user = json?.data?.user;
    if (!res.ok || !user) {
      return { ok: false, message: json?.message || 'Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại.' };
    }
    if (user.role !== 'ADMIN') {
      return { ok: false, message: NOT_ADMIN_MESSAGE };
    }
    return { ok: true, data: toAdminProfile(user) };
  } catch (err) {
    console.error('Lỗi gọi API auth/me:', err);
    return {
      ok: false,
      message: 'Không thể kết nối đến máy chủ Backend. Vui lòng kiểm tra server.',
    };
  }
}

export { signOutAdmin };

export type ApiResult<T> =
  | { ok: true; data: T; message?: string }
  | { ok: false; message: string; status?: number; errorCode?: string };

export type ApiVoidResult =
  | { ok: true; message?: string }
  | { ok: false; message: string; status?: number; errorCode?: string };

async function parseErrorResponse(
  res: Response,
  fallback: string,
): Promise<{ ok: false; message: string; status: number; errorCode?: string }> {
  try {
    const json = await res.json();
    return {
      ok: false,
      message: json?.message || fallback,
      status: res.status,
      errorCode: json?.errorCode,
    };
  } catch {
    return { ok: false, message: fallback, status: res.status };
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
  isHidden?: boolean;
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
  ratingCount?: number;
  stats?: {
    ratingsCount: number;
    commentsCount: number;
    favoritesCount: number;
  };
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
    imageUrls: string[];
    recipeId: string;
    user: { id: string; fullName: string; nickname: string | null };
  } | null;
}

export async function fetchUnverifiedIngredients(token?: string): Promise<Ingredient[]> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/unverified`, {
      headers: await getAuthHeaders(token),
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

export async function verifyIngredient(id: number, token?: string): Promise<ApiVoidResult> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/${id}/verify`, {
      method: 'PATCH',
      headers: await getAuthHeaders(token),
      body: JSON.stringify({}),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể duyệt nguyên liệu.');
    const json = await res.json().catch(() => null);
    return { ok: true, message: json?.message };
  } catch (err) {
    console.error('Lỗi khi duyệt nguyên liệu:', err);
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function fetchStandardIngredients(sort?: string): Promise<Ingredient[]> {
  try {
    const params = new URLSearchParams({ limit: '200', isVerified: 'true', includeHidden: 'true' });
    if (sort) params.set('sort', sort);
    const res = await fetch(`${API_BASE}/ingredients?${params.toString()}`, {
      headers: await getAuthHeaders(),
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
    const res = await fetch(`${API_BASE}/categories?includeHidden=true`, {
      headers: await getAuthHeaders(),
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

const MAX_PAGINATION_PAGES = 40;

export async function fetchRecipes(sort?: string, token?: string): Promise<RecipeItem[]> {
  try {
    const allItems: RecipeItem[] = [];
    for (let page = 1; page <= MAX_PAGINATION_PAGES; page++) {
      const params = new URLSearchParams({
        limit: '50',
        page: String(page),
        status: 'ALL',
        useDefaultFilter: 'false',
      });
      if (sort) params.set('sortBy', sort);
      const res = await fetch(`${API_BASE}/recipes?${params.toString()}`, {
        headers: await getAuthHeaders(token),
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}: Không thể tải công thức`);
      const json = await res.json();
      const items: RecipeItem[] = Array.isArray(json.data?.items) ? json.data.items : [];
      allItems.push(...items);

      const pagination = json.data?.pagination;
      const totalPages = Number(pagination?.totalPages ?? 1);
      if (!pagination || page >= totalPages || items.length === 0) {
        break;
      }
    }
    return allItems;
  } catch (err) {
    console.error('Lỗi gọi API recipes:', err);
    return [];
  }
}

export async function fetchAdminReports(token?: string, status?: string): Promise<ReportItem[]> {
  try {
    const allItems: ReportItem[] = [];
    for (let page = 1; page <= MAX_PAGINATION_PAGES; page++) {
      const params = new URLSearchParams({ limit: '100', page: String(page) });
      if (status) params.set('status', status);
      const res = await fetch(`${API_BASE}/reports/admin?${params.toString()}`, {
        headers: await getAuthHeaders(token),
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}: Không thể tải danh sách báo cáo`);
      const json = await res.json();
      const items: ReportItem[] = Array.isArray(json.data?.items)
        ? json.data.items
        : Array.isArray(json.data)
          ? json.data
          : [];
      allItems.push(...items);

      const pagination = json.data?.pagination;
      const totalPages = Number(pagination?.totalPages ?? 1);
      if (!pagination || page >= totalPages || items.length === 0) {
        break;
      }
    }
    return allItems;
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
): Promise<ApiVoidResult> {
  try {
    const res = await fetch(`${API_BASE}/reports/admin/${reportId}/resolve`, {
      method: 'PATCH',
      headers: await getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể xử lý báo cáo trên máy chủ.');
    const json = await res.json().catch(() => null);
    return { ok: true, message: json?.message };
  } catch (err) {
    console.error('Lỗi khi xử lý báo cáo:', err);
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function fetchDietaryRegimes(): Promise<DietaryRegime[]> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes?includeHidden=true`, {
      headers: await getAuthHeaders(),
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
): Promise<ApiResult<Category>> {
  try {
    const res = await fetch(`${API_BASE}/categories`, {
      method: 'POST',
      headers: await getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể tạo danh mục.');
    const json = await res.json();
    return { ok: true, data: json.data, message: json.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function updateCategoryApi(
  id: number,
  data: { name?: string; slug?: string; iconUrl?: string; isHidden?: boolean },
  token?: string,
): Promise<ApiResult<Category>> {
  try {
    const res = await fetch(`${API_BASE}/categories/${id}`, {
      method: 'PUT',
      headers: await getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể cập nhật danh mục.');
    const json = await res.json();
    return { ok: true, data: json.data, message: json.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function deleteCategoryApi(id: number, token?: string): Promise<ApiVoidResult> {
  try {
    const res = await fetch(`${API_BASE}/categories/${id}`, {
      method: 'DELETE',
      headers: await getAuthHeaders(token),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể xóa danh mục.');
    const json = await res.json().catch(() => null);
    return { ok: true, message: json?.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function createDietaryRegimeApi(
  data: { name: string; slug?: string; description?: string },
  token?: string,
): Promise<ApiResult<DietaryRegime>> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes`, {
      method: 'POST',
      headers: await getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể tạo chế độ ăn.');
    const json = await res.json();
    return { ok: true, data: json.data, message: json.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function updateDietaryRegimeApi(
  id: number,
  data: { name?: string; slug?: string; description?: string; isHidden?: boolean },
  token?: string,
): Promise<ApiResult<DietaryRegime>> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes/${id}`, {
      method: 'PUT',
      headers: await getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể cập nhật chế độ ăn.');
    const json = await res.json();
    return { ok: true, data: json.data, message: json.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function deleteDietaryRegimeApi(id: number, token?: string): Promise<ApiVoidResult> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes/${id}`, {
      method: 'DELETE',
      headers: await getAuthHeaders(token),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể xóa chế độ ăn.');
    const json = await res.json().catch(() => null);
    return { ok: true, message: json?.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function createIngredientApi(
  data: { name: string; category?: string; standardUnit?: string; isAllergenCommon?: boolean },
  token?: string,
): Promise<ApiResult<Ingredient>> {
  try {
    const res = await fetch(`${API_BASE}/ingredients`, {
      method: 'POST',
      headers: await getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể tạo nguyên liệu.');
    const json = await res.json();
    return { ok: true, data: json.data, message: json.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function updateIngredientApi(
  id: number,
  data: {
    name?: string;
    category?: string;
    standardUnit?: string;
    isAllergenCommon?: boolean;
    isVerified?: boolean;
    isHidden?: boolean;
  },
  token?: string,
): Promise<ApiResult<Ingredient>> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/${id}`, {
      method: 'PUT',
      headers: await getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể cập nhật nguyên liệu.');
    const json = await res.json();
    return { ok: true, data: json.data, message: json.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function deleteIngredientApi(id: number, token?: string): Promise<ApiVoidResult> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/${id}`, {
      method: 'DELETE',
      headers: await getAuthHeaders(token),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể xóa nguyên liệu.');
    const json = await res.json().catch(() => null);
    return { ok: true, message: json?.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function updateRecipeStatusApi(
  id: string,
  status: string,
  token?: string,
): Promise<ApiVoidResult> {
  try {
    const res = await fetch(`${API_BASE}/recipes/${id}/status`, {
      method: 'PATCH',
      headers: await getAuthHeaders(token),
      body: JSON.stringify({ status }),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể cập nhật trạng thái công thức.');
    const json = await res.json().catch(() => null);
    return { ok: true, message: json?.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}

export async function deleteRecipeApi(id: string, token?: string): Promise<ApiVoidResult> {
  try {
    const res = await fetch(`${API_BASE}/recipes/${id}`, {
      method: 'DELETE',
      headers: await getAuthHeaders(token),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể xóa công thức.');
    const json = await res.json().catch(() => null);
    return { ok: true, message: json?.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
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
  thumbnailUrl: string | null;
  cookingTime: number;
  servings?: number;
  status?: 'PUBLISHED' | 'HIDDEN' | 'DRAFT';
  dietaryTagIds?: number[];
  steps: CreateRecipeStepInput[];
  ingredients: CreateRecipeIngredientInput[];
}

export async function uploadImageApi(file: File, token?: string): Promise<ApiResult<string>> {
  try {
    const formData = new FormData();
    formData.append('file', file);

    const res = await fetch(`${API_BASE}/upload/image`, {
      method: 'POST',
      headers: await getAuthHeaders(token, false),
      body: formData,
    });
    if (!res.ok) return parseErrorResponse(res, 'Tải ảnh lên thất bại.');
    const json = await res.json();
    const url = json.data?.url;
    if (!url) {
      return { ok: false, message: json?.message || 'Máy chủ không trả về đường dẫn ảnh.' };
    }
    return { ok: true, data: url, message: json?.message };
  } catch (err) {
    console.error('Lỗi khi tải ảnh:', err);
    return { ok: false, message: 'Không thể kết nối đến dịch vụ tải ảnh.' };
  }
}

export async function createRecipeApi(
  data: CreateRecipeInput,
  token?: string,
): Promise<ApiResult<RecipeItem>> {
  try {
    const res = await fetch(`${API_BASE}/recipes`, {
      method: 'POST',
      headers: await getAuthHeaders(token),
      body: JSON.stringify(data),
    });
    if (!res.ok) return parseErrorResponse(res, 'Không thể tạo công thức món ăn.');
    const json = await res.json();
    return { ok: true, data: json.data, message: json.message };
  } catch {
    return { ok: false, message: 'Không thể kết nối đến máy chủ.' };
  }
}
