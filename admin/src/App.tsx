import { useState, useEffect, useRef, useMemo } from 'react';
import { 
  ChefHat, 
  CheckCircle2, 
  AlertCircle, 
  Layers, 
  Users, 
  Check, 
  Trash2, 
  ArrowUpRight, 
  RefreshCw, 
  ShieldCheck,
  ChevronLeft,
  ChevronRight,
  ChevronsLeft,
  ChevronsRight,
  SlidersHorizontal,
  X,
  ShieldAlert,
  EyeOff,
  Eye,
  Plus,
  Edit2,
  Search,
  Utensils,
  Tag,
  HeartPulse,
  UploadCloud,
  Clock,
  ArrowLeft,
  ArrowRight,
  LogOut
} from 'lucide-react';
import { 
  adminGoogleLoginApi,
  fetchAdminSessionApi,
  signOutAdmin,
  fetchUnverifiedIngredients, 
  verifyIngredient, 
  fetchStandardIngredients, 
  fetchCategories, 
  fetchRecipes,
  fetchDietaryRegimes,
  fetchAdminReports,
  resolveAdminReport,
  createCategoryApi,
  updateCategoryApi,
  createDietaryRegimeApi,
  updateDietaryRegimeApi,
  createIngredientApi,
  updateIngredientApi,
  deleteIngredientApi,
  updateRecipeStatusApi,
  createRecipeApi,
  uploadImageApi,
  CreateRecipeInput,
  Ingredient,
  Category,
  DietaryRegime,
  RecipeItem,
  ReportItem,
} from './services/api';
import { isFirebaseConfigured, subscribeAuthState } from './services/firebase';

// Bảng chuyển đổi tên nhóm nguyên liệu sang tiếng Việt chuẩn
const CATEGORY_NAMES_VI: Record<string, string> = {
  Greens: 'Rau xanh',
  Roots: 'Củ',
  Fruits: 'Quả',
  Meat: 'Thịt',
  Fish: 'Cá',
  Seafood: 'Hải sản',
  Eggs: 'Trứng',
  Dairy: 'Sữa & Phô mai',
  Mushrooms: 'Nấm',
  Beans: 'Đậu & Hạt',
  Grains: 'Ngũ cốc & Bột',
  Seasoning: 'Gia vị',
  Other: 'Khác',
};

function removeVietnameseTones(str: string): string {
  return str
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd')
    .replace(/Đ/g, 'D')
    .toLowerCase()
    .trim();
}

interface SearchableIngredientSelectProps {
  value: number;
  ingredients: Ingredient[];
  onChange: (id: number) => void;
  index: number;
}

function SearchableIngredientSelect({
  value,
  ingredients,
  onChange,
  index,
}: SearchableIngredientSelectProps) {
  const selected = ingredients.find((i) => i.id === value);
  const [isOpen, setIsOpen] = useState(false);
  const [searchTerm, setSearchTerm] = useState(selected?.name || '');
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (selected) {
      setSearchTerm(selected.name);
    }
  }, [value, selected]);

  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) {
        setIsOpen(false);
        if (selected) {
          setSearchTerm(selected.name);
        }
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, [selected]);

  const filtered = useMemo(() => {
    if (!searchTerm.trim()) return ingredients;
    const cleanSearch = removeVietnameseTones(searchTerm);
    return ingredients.filter((ing) => {
      const cleanName = removeVietnameseTones(ing.name);
      return cleanName.includes(cleanSearch) || ing.name.toLowerCase().includes(searchTerm.toLowerCase());
    });
  }, [ingredients, searchTerm]);

  return (
    <div ref={containerRef} className="relative w-full md:w-60">
      <label className="text-[10px] font-bold text-[#64748B] block mb-1">
        Nguyên liệu #{index + 1}
      </label>
      <div className="relative">
        <input
          type="text"
          value={searchTerm}
          onFocus={() => setIsOpen(true)}
          onChange={(e) => {
            setSearchTerm(e.target.value);
            setIsOpen(true);
          }}
          placeholder="Nhập tên nguyên liệu..."
          className="w-full px-3 py-1.5 pr-7 bg-white border border-[#CBD5E1] rounded-lg text-xs outline-none focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A] font-medium"
        />
        {searchTerm && (
          <button
            type="button"
            onClick={() => {
              setSearchTerm('');
              setIsOpen(true);
            }}
            className="absolute right-2 top-2 text-[#94A3B8] hover:text-[#0A192F]"
          >
            <X className="w-3.5 h-3.5" />
          </button>
        )}
      </div>

      {/* Danh sách dropdown lọc trực tiếp khi gõ phím */}
      {isOpen && (
        <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-[#CBD5E1] rounded-xl shadow-2xl max-h-56 overflow-y-auto z-50 divide-y divide-[#F1F5F9] animate-in fade-in">
          {filtered.length > 0 ? (
            filtered.map((ing) => (
              <button
                key={ing.id}
                type="button"
                onClick={() => {
                  onChange(ing.id);
                  setSearchTerm(ing.name);
                  setIsOpen(false);
                }}
                className={`w-full text-left px-3 py-2 text-xs flex items-center justify-between hover:bg-[#EFF6FF] transition-colors ${
                  ing.id === value ? 'bg-[#EFF6FF] font-bold text-[#1E3A8A]' : 'text-[#0A192F]'
                }`}
              >
                <span>{ing.name}</span>
                <span className="text-[11px] text-[#64748B] font-mono">({ing.standardUnit})</span>
              </button>
            ))
          ) : (
            <div className="p-3 text-center text-[#94A3B8] text-xs">
              Không tìm thấy nguyên liệu nào khớp với "{searchTerm}"
            </div>
          )}
        </div>
      )}
    </div>
  );
}

const INGREDIENT_GROUPS = [
  'Greens', 'Roots', 'Fruits', 'Meat', 'Fish', 'Seafood', 
  'Eggs', 'Dairy', 'Mushrooms', 'Beans', 'Grains', 'Seasoning', 'Other'
];

// Danh sách đơn vị đo lường chuẩn cố định trong ẩm thực
const STANDARD_UNITS = [
  'gram',
  'kilogram',
  'ml',
  'lít',
  'muỗng canh',
  'muỗng cà phê',
  'quả',
  'trái',
  'củ',
  'tép',
  'nhánh',
  'cây',
  'bó',
  'lát',
  'miếng',
  'chén',
  'bát',
  'hộp',
  'lon',
  'gói',
  'con',
  'khác',
];

const RECIPE_PREV_STATUS_STORAGE_KEY = 'food_social_recipe_prev_status';

const getStoredPrevRecipeStatuses = (): Record<string, 'PUBLISHED' | 'DRAFT'> => {
  try {
    const saved = localStorage.getItem(RECIPE_PREV_STATUS_STORAGE_KEY);
    return saved ? JSON.parse(saved) : {};
  } catch {
    return {};
  }
};

const saveStoredPrevRecipeStatuses = (map: Record<string, 'PUBLISHED' | 'DRAFT'>) => {
  try {
    localStorage.setItem(RECIPE_PREV_STATUS_STORAGE_KEY, JSON.stringify(map));
  } catch (e) {
    console.warn('Cannot save previous recipe statuses to localStorage', e);
  }
};

const ADMIN_AUTH_STORAGE_KEY = 'food_social_admin_auth';
const SESSION_DURATION_MS = 24 * 60 * 60 * 1000; // 24 giờ

interface AdminUser {
  id: string;
  email: string;
  fullName: string;
  role: 'ADMIN';
  loginAt: number;
  expiresAt: number;
}

const getStoredAdminAuth = (): AdminUser | null => {
  try {
    const saved = localStorage.getItem(ADMIN_AUTH_STORAGE_KEY);
    if (!saved) return null;
    const parsed = JSON.parse(saved) as Partial<AdminUser>;
    if (
      !parsed ||
      !parsed.email ||
      typeof parsed.expiresAt !== 'number' ||
      Date.now() >= parsed.expiresAt
    ) {
      localStorage.removeItem(ADMIN_AUTH_STORAGE_KEY);
      return null;
    }
    return parsed as AdminUser;
  } catch {
    localStorage.removeItem(ADMIN_AUTH_STORAGE_KEY);
    return null;
  }
};

export default function App() {
  // Trạng thái xác thực Admin & Route Guard (đăng nhập Google, mỗi phiên có hiệu lực tối đa 24 giờ)
  const [currentUser, setCurrentUser] = useState<AdminUser | null>(null);
  const [isCheckingSession, setIsCheckingSession] = useState(true);

  // Trạng thái đăng nhập Google
  const [loginError, setLoginError] = useState('');
  const [isSubmittingLogin, setIsSubmittingLogin] = useState(false);

  const [activeTab, setActiveTab] = useState<'unverified-ingredients' | 'master-data' | 'reports'>('master-data');
  const [masterSubTab, setMasterSubTab] = useState<'recipes' | 'ingredients' | 'categories' | 'dietary-regimes'>('recipes');
  const [isLoading, setIsLoading] = useState(false);

  // Thông báo Toast (thành công / lỗi từ backend)
  const [toast, setToast] = useState<{ type: 'success' | 'error'; message: string } | null>(null);
  const toastTimerRef = useRef<number | null>(null);
  const showToast = (type: 'success' | 'error', message: string) => {
    setToast({ type, message });
    if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => {
      setToast(null);
    }, 5000);
  };

  // Lưu trạng thái trước khi ẩn của từng công thức để khôi phục đúng (PUBLISHED / DRAFT)
  const [prevRecipeStatuses, setPrevRecipeStatuses] = useState<Record<string, 'PUBLISHED' | 'DRAFT'>>(
    () => getStoredPrevRecipeStatuses(),
  );

  // Dữ liệu chính
  const [unverifiedIngredients, setUnverifiedIngredients] = useState<Ingredient[]>([]);
  const [standardIngredients, setStandardIngredients] = useState<Ingredient[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);
  const [dietaryRegimes, setDietaryRegimes] = useState<DietaryRegime[]>([]);
  const [recipes, setRecipes] = useState<RecipeItem[]>([]);
  const [reports, setReports] = useState<ReportItem[]>([]);

  // Bộ lọc & Phân trang cho Công thức (Recipes)
  const [recipeSearch, setRecipeSearch] = useState('');
  const [recipeCategoryFilter, setRecipeCategoryFilter] = useState<string>('ALL');
  const [recipeStatusFilter, setRecipeStatusFilter] = useState<string>('ALL');
  const [recipeRatingFilter, setRecipeRatingFilter] = useState<string>('ALL');
  const [recipeTimeFilter, setRecipeTimeFilter] = useState<string>('ALL');
  const [recipeSortOrder, setRecipeSortOrder] = useState<'newest' | 'oldest'>('newest');
  const [isRecipeFilterOpen, setIsRecipeFilterOpen] = useState(false);
  const [recipeCurrentPage, setRecipeCurrentPage] = useState(1);

  // Bộ lọc & Phân trang cho Nguyên liệu (Ingredients)
  const [ingredientSearch, setIngredientSearch] = useState('');
  const [ingredientCategoryFilter, setIngredientCategoryFilter] = useState<string>('ALL');
  const [ingredientStatusFilter, setIngredientStatusFilter] = useState<'ALL' | 'ACTIVE' | 'HIDDEN'>('ALL');
  const [ingredientAllergenFilter, setIngredientAllergenFilter] = useState<string>('ALL');
  const [ingredientSortOrder, setIngredientSortOrder] = useState<'newest' | 'oldest'>('newest');
  const [isIngredientFilterOpen, setIsIngredientFilterOpen] = useState(false);
  const [standardIngredientCurrentPage, setStandardIngredientCurrentPage] = useState(1);

  // Bộ lọc cho Danh mục & Chế độ ăn
  const [categorySearch, setCategorySearch] = useState('');
  const [dietarySearch, setDietarySearch] = useState('');

  // Bộ lọc & Phân trang cho Báo cáo (Chỉ còn 2 tab: Chờ xử lý & Đã giải quyết)
  const [reportFilter, setReportFilter] = useState<'PENDING' | 'RESOLVED'>('PENDING');
  const [reportCurrentPage, setReportCurrentPage] = useState(1);

  // Phân trang duyệt nguyên liệu (15 nguyên liệu / trang)
  const [currentPage, setCurrentPage] = useState(1);
  const pageSize = 15;

  // Modal duyệt nguyên liệu chưa xác minh
  const [modalAction, setModalAction] = useState<{
    type: 'approve' | 'reject';
    item: Ingredient;
  } | null>(null);

  // Modal Thêm / Sửa Nguyên liệu
  const [ingredientModal, setIngredientModal] = useState<{
    isOpen: boolean;
    isEdit: boolean;
    data: {
      id?: number;
      name: string;
      category: string;
      standardUnit: string;
      isAllergenCommon: boolean;
    };
  }>({
    isOpen: false,
    isEdit: false,
    data: { name: '', category: 'Greens', standardUnit: 'gram', isAllergenCommon: false },
  });

  // Modal Thêm / Sửa Danh mục
  const [isUploadingCategoryIcon, setIsUploadingCategoryIcon] = useState(false);
  const [categoryModal, setCategoryModal] = useState<{
    isOpen: boolean;
    isEdit: boolean;
    data: {
      id?: number;
      name: string;
      slug: string;
      iconUrl: string;
    };
  }>({
    isOpen: false,
    isEdit: false,
    data: { name: '', slug: '', iconUrl: '' },
  });

  // Modal Thêm / Sửa Chế độ ăn
  const [dietaryModal, setDietaryModal] = useState<{
    isOpen: boolean;
    isEdit: boolean;
    data: {
      id?: number;
      name: string;
      slug: string;
      description: string;
    };
  }>({
    isOpen: false,
    isEdit: false,
    data: { name: '', slug: '', description: '' },
  });

  // Modal Thêm Công thức đa bước (Wizard 3 bước)
  const [recipeModalStep, setRecipeModalStep] = useState<1 | 2 | 3>(1);
  const [isUploadingThumbnail, setIsUploadingThumbnail] = useState(false);
  const [uploadingStepIndex, setUploadingStepIndex] = useState<number | null>(null);

  const [recipeModal, setRecipeModal] = useState<{
    isOpen: boolean;
    data: {
      title: string;
      description: string;
      categoryId: number;
      cookingTime: number;
      servings: number;
      thumbnailUrl: string;
      status: 'PUBLISHED' | 'HIDDEN' | 'DRAFT';
      dietaryTagIds: number[];
      ingredients: {
        ingredientId: number;
        quantity: number;
        note: string;
      }[];
      steps: {
        stepNumber: number;
        instruction: string;
        timerMinutes: number;
        imageUrl: string;
      }[];
    };
  }>({
    isOpen: false,
    data: {
      title: '',
      description: '',
      categoryId: 1,
      cookingTime: 30,
      servings: 2,
      thumbnailUrl: '',
      status: 'PUBLISHED',
      dietaryTagIds: [],
      ingredients: [{ ingredientId: 1, quantity: 200, note: '' }],
      steps: [
        { stepNumber: 1, instruction: 'Sơ chế và làm sạch các nguyên liệu cần thiết.', timerMinutes: 5, imageUrl: '' },
        { stepNumber: 2, instruction: 'Tiến hành chế biến và nêm nếm gia vị vừa miệng.', timerMinutes: 15, imageUrl: '' },
      ],
    },
  });

  // Tải dữ liệu ban đầu
  const loadData = async () => {
    setIsLoading(true);
    try {
      const [unverified, standard, cats, diets, recs, reps] = await Promise.all([
        fetchUnverifiedIngredients(),
        fetchStandardIngredients(),
        fetchCategories(),
        fetchDietaryRegimes(),
        fetchRecipes(),
        fetchAdminReports(),
      ]);
      setUnverifiedIngredients(unverified);
      setStandardIngredients(standard);
      setCategories(cats);
      setDietaryRegimes(diets);
      setRecipes(recs);
      setReports(reps);
    } finally {
      setIsLoading(false);
    }
  };

  // Xoá phiên Admin (localStorage + Firebase) và quay về trang đăng nhập
  const clearAdminSession = (message?: string) => {
    localStorage.removeItem(ADMIN_AUTH_STORAGE_KEY);
    setCurrentUser(null);
    if (message) setLoginError(message);
    if (window.location.pathname !== '/login') {
      window.history.replaceState(null, '', '/login');
    }
    void signOutAdmin().catch(() => undefined);
  };

  // Đang trong luồng đăng nhập popup: bỏ qua sự kiện onAuthStateChanged để tránh đăng xuất nhầm
  const loginInProgressRef = useRef(false);

  // Khôi phục phiên khi tải lại trang: Firebase giữ đăng nhập Google,
  // backend xác minh lại role ADMIN qua GET /auth/me, phiên tối đa 24 giờ kể từ lúc đăng nhập.
  useEffect(() => {
    const unsubscribe = subscribeAuthState(async (firebaseUser) => {
      if (loginInProgressRef.current) return;

      if (!firebaseUser) {
        localStorage.removeItem(ADMIN_AUTH_STORAGE_KEY);
        setCurrentUser(null);
        setIsCheckingSession(false);
        return;
      }

      const stored = getStoredAdminAuth();
      if (!stored || stored.email.toLowerCase() !== (firebaseUser.email || '').toLowerCase()) {
        clearAdminSession(stored ? undefined : 'Phiên đăng nhập 24 giờ đã hết hạn. Vui lòng đăng nhập lại.');
        setIsCheckingSession(false);
        return;
      }

      const result = await fetchAdminSessionApi();
      if (result.ok) {
        setCurrentUser({ ...stored, id: result.data.id, fullName: result.data.fullName });
      } else {
        clearAdminSession(result.message);
      }
      setIsCheckingSession(false);
    });
    return unsubscribe;
  }, []);

  // Kiểm tra phiên đăng nhập 24h và bảo vệ đường dẫn Dashboard (chặn vào thẳng nếu chưa đăng nhập)
  useEffect(() => {
    const verifySession = () => {
      if (loginInProgressRef.current) return;
      const session = getStoredAdminAuth();
      if (!session) {
        setCurrentUser((prev) => {
          if (prev) void signOutAdmin().catch(() => undefined);
          return null;
        });
        if (window.location.pathname !== '/login') {
          window.history.replaceState(null, '', '/login');
        }
      }
    };

    window.addEventListener('popstate', verifySession);
    window.addEventListener('focus', verifySession);
    document.addEventListener('visibilitychange', verifySession);
    return () => {
      window.removeEventListener('popstate', verifySession);
      window.removeEventListener('focus', verifySession);
      document.removeEventListener('visibilitychange', verifySession);
    };
  }, []);

  useEffect(() => {
    if (!currentUser) {
      if (window.location.pathname !== '/login') {
        window.history.replaceState(null, '', '/login');
      }
      return;
    }

    const remainingMs = currentUser.expiresAt - Date.now();
    if (remainingMs <= 0) {
      clearAdminSession('Phiên đăng nhập 24 giờ đã hết hạn. Vui lòng đăng nhập lại.');
      return;
    }

    if (window.location.pathname === '/login' || window.location.pathname === '/') {
      window.history.replaceState(null, '', '/dashboard');
    }
    loadData();

    const expiryTimer = window.setTimeout(() => {
      clearAdminSession('Phiên đăng nhập 24 giờ đã hết hạn. Vui lòng đăng nhập lại.');
    }, remainingMs);

    return () => window.clearTimeout(expiryTimer);
  }, [currentUser]);

  // Xử lý Đăng nhập Admin bằng tài khoản Google (Firebase Auth)
  const handleGoogleLogin = async () => {
    setLoginError('');
    setIsSubmittingLogin(true);
    loginInProgressRef.current = true;
    try {
      const result = await adminGoogleLoginApi();
      if (result.ok) {
        const now = Date.now();
        const user: AdminUser = {
          id: result.data.id,
          email: result.data.email,
          fullName: result.data.fullName,
          role: 'ADMIN',
          loginAt: now,
          expiresAt: now + SESSION_DURATION_MS,
        };
        localStorage.setItem(ADMIN_AUTH_STORAGE_KEY, JSON.stringify(user));
        setCurrentUser(user);
        window.history.replaceState(null, '', '/dashboard');
      } else {
        setLoginError(result.message);
      }
    } finally {
      loginInProgressRef.current = false;
      setIsSubmittingLogin(false);
    }
  };

  // Xử lý Đăng xuất Admin
  const handleLogout = () => {
    if (!window.confirm('Bạn có chắc chắn muốn đăng xuất khỏi trang Quản trị?')) return;
    clearAdminSession();
  };

  // ================= XỬ LÝ DUYỆT NGUYÊN LIỆU MỚI =================
  const handleConfirmAction = async () => {
    if (!modalAction) return;
    if (modalAction.type === 'approve') {
      const res = await verifyIngredient(modalAction.item.id);
      if (res.ok) {
        setUnverifiedIngredients((prev) => prev.filter((item) => item.id !== modalAction.item.id));
        setStandardIngredients((prev) => [{ ...modalAction.item, isVerified: true, isHidden: false }, ...prev]);
        showToast('success', res.message || `Đã duyệt nguyên liệu "${modalAction.item.name}".`);
      } else {
        showToast('error', res.message);
      }
    } else {
      const res = await deleteIngredientApi(modalAction.item.id);
      if (res.ok) {
        setUnverifiedIngredients((prev) => prev.filter((item) => item.id !== modalAction.item.id));
        showToast('success', res.message || `Đã từ chối và xóa nguyên liệu "${modalAction.item.name}".`);
      } else {
        showToast('error', res.message);
      }
    }
    setModalAction(null);
  };

  // ================= XỬ LÝ CÔNG THỨC =================
  const handleToggleRecipeStatus = async (recipe: RecipeItem) => {
    const isCurrentlyHidden = recipe.status === 'HIDDEN';
    let newStatus: 'HIDDEN' | 'PUBLISHED' | 'DRAFT';

    if (isCurrentlyHidden) {
      const remembered = prevRecipeStatuses[recipe.id];
      newStatus = remembered === 'PUBLISHED' && Boolean(recipe.thumbnailUrl) ? 'PUBLISHED' : 'DRAFT';
    } else {
      newStatus = 'HIDDEN';
    }

    const res = await updateRecipeStatusApi(recipe.id, newStatus);
    if (res.ok) {
      if (!isCurrentlyHidden) {
        const previousStatus: 'PUBLISHED' | 'DRAFT' =
          recipe.status === 'PUBLISHED' ? 'PUBLISHED' : 'DRAFT';
        setPrevRecipeStatuses((prev) => {
          const next = { ...prev, [recipe.id]: previousStatus };
          saveStoredPrevRecipeStatuses(next);
          return next;
        });
      } else {
        setPrevRecipeStatuses((prev) => {
          if (!(recipe.id in prev)) return prev;
          const next = { ...prev };
          delete next[recipe.id];
          saveStoredPrevRecipeStatuses(next);
          return next;
        });
      }

      setRecipes((prev) =>
        prev.map((r) => (r.id === recipe.id ? { ...r, status: newStatus } : r))
      );
      showToast(
        'success',
        newStatus === 'HIDDEN'
          ? `Đã ẩn công thức "${recipe.title}".`
          : newStatus === 'PUBLISHED'
            ? `Đã khôi phục công thức "${recipe.title}" về trạng thái Xuất bản.`
            : `Đã khôi phục công thức "${recipe.title}" về trạng thái Bản nháp.`,
      );
    } else {
      showToast('error', res.message);
    }
  };

  const openCreateRecipeModal = () => {
    setRecipeModalStep(1);
    setRecipeModal({
      isOpen: true,
      data: {
        title: '',
        description: '',
        categoryId: categories[0]?.id || 1,
        cookingTime: 30,
        servings: 2,
        thumbnailUrl: '',
        status: 'PUBLISHED',
        dietaryTagIds: [],
        ingredients: [
          { ingredientId: standardIngredients[0]?.id || 1, quantity: 200, note: '' },
        ],
        steps: [
          { stepNumber: 1, instruction: 'Sơ chế sạch sẽ các nguyên liệu cần thiết.', timerMinutes: 5, imageUrl: '' },
          { stepNumber: 2, instruction: 'Tiến hành chế biến món ăn và nêm nếm gia vị vừa miệng.', timerMinutes: 15, imageUrl: '' },
        ],
      },
    });
  };

  const handleUploadThumbnail = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setIsUploadingThumbnail(true);
    try {
      const res = await uploadImageApi(file);
      if (res.ok) {
        setRecipeModal((prev) => ({
          ...prev,
          data: { ...prev.data, thumbnailUrl: res.data },
        }));
      } else {
        showToast('error', res.message);
      }
    } finally {
      setIsUploadingThumbnail(false);
      e.target.value = '';
    }
  };

  const handleUploadStepImage = async (stepIndex: number, e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploadingStepIndex(stepIndex);
    try {
      const res = await uploadImageApi(file);
      if (res.ok) {
        setRecipeModal((prev) => {
          const updatedSteps = [...prev.data.steps];
          updatedSteps[stepIndex] = { ...updatedSteps[stepIndex], imageUrl: res.data };
          return {
            ...prev,
            data: { ...prev.data, steps: updatedSteps },
          };
        });
      } else {
        showToast('error', res.message);
      }
    } finally {
      setUploadingStepIndex(null);
      e.target.value = '';
    }
  };

  const handleAddRecipeIngredient = () => {
    setRecipeModal((prev) => ({
      ...prev,
      data: {
        ...prev.data,
        ingredients: [
          ...prev.data.ingredients,
          { ingredientId: standardIngredients[0]?.id || 1, quantity: 100, note: '' },
        ],
      },
    }));
  };

  const handleRemoveRecipeIngredient = (index: number) => {
    setRecipeModal((prev) => ({
      ...prev,
      data: {
        ...prev.data,
        ingredients: prev.data.ingredients.filter((_, idx) => idx !== index),
      },
    }));
  };

  const handleAddRecipeStep = () => {
    setRecipeModal((prev) => {
      const nextStepNum = prev.data.steps.length + 1;
      return {
        ...prev,
        data: {
          ...prev.data,
          steps: [
            ...prev.data.steps,
            { stepNumber: nextStepNum, instruction: '', timerMinutes: 0, imageUrl: '' },
          ],
        },
      };
    });
  };

  const handleRemoveRecipeStep = (index: number) => {
    setRecipeModal((prev) => {
      const filtered = prev.data.steps.filter((_, idx) => idx !== index);
      const renumbered = filtered.map((s, idx) => ({ ...s, stepNumber: idx + 1 }));
      return {
        ...prev,
        data: {
          ...prev.data,
          steps: renumbered,
        },
      };
    });
  };

  const handleSaveRecipe = async () => {
    if (!recipeModal.data.title.trim()) {
      showToast('error', 'Vui lòng nhập tên công thức món ăn.');
      setRecipeModalStep(1);
      return;
    }

    const trimmedThumbnail = recipeModal.data.thumbnailUrl.trim();
    if (!trimmedThumbnail && recipeModal.data.status === 'PUBLISHED') {
      showToast(
        'error',
        'Công thức xuất bản bắt buộc phải có ảnh đại diện. Vui lòng tải ảnh lên hoặc chuyển sang trạng thái Bản nháp (DRAFT).',
      );
      setRecipeModalStep(1);
      return;
    }

    if (recipeModal.data.ingredients.length === 0) {
      showToast('error', 'Vui lòng thêm ít nhất một nguyên liệu cho món ăn.');
      setRecipeModalStep(2);
      return;
    }

    const emptyStep = recipeModal.data.steps.find((s) => !s.instruction.trim());
    if (emptyStep) {
      showToast('error', `Bước số ${emptyStep.stepNumber} chưa có nội dung hướng dẫn.`);
      setRecipeModalStep(3);
      return;
    }

    const payload: CreateRecipeInput = {
      title: recipeModal.data.title.trim(),
      description: recipeModal.data.description.trim() || undefined,
      categoryId: Number(recipeModal.data.categoryId) || (categories[0]?.id ?? 1),
      cookingTime: Number(recipeModal.data.cookingTime) || 30,
      servings: Number(recipeModal.data.servings) || 2,
      thumbnailUrl: trimmedThumbnail || null,
      status: recipeModal.data.status,
      dietaryTagIds: recipeModal.data.dietaryTagIds,
      ingredients: recipeModal.data.ingredients.map((ing) => ({
        ingredientId: Number(ing.ingredientId),
        quantity: Number(ing.quantity) || 1,
        note: ing.note.trim() || null,
      })),
      steps: recipeModal.data.steps.map((st, idx) => ({
        stepNumber: idx + 1,
        instruction: st.instruction.trim(),
        timerSeconds: Number(st.timerMinutes) > 0 ? Number(st.timerMinutes) * 60 : null,
        imageUrl: st.imageUrl.trim() || null,
      })),
    };

    const res = await createRecipeApi(payload);
    if (res.ok) {
      const recs = await fetchRecipes(recipeSortOrder);
      setRecipes(recs);
      setRecipeModal((prev) => ({ ...prev, isOpen: false }));
      showToast('success', res.message || 'Đã tạo công thức món ăn thành công.');
    } else {
      showToast('error', res.message);
    }
  };

  // ================= XỬ LÝ NGUYÊN LIỆU =================
  const handleSaveIngredient = async () => {
    const { isEdit, data } = ingredientModal;
    if (!data.name.trim()) {
      showToast('error', 'Vui lòng nhập tên nguyên liệu.');
      return;
    }

    if (isEdit && data.id) {
      const res = await updateIngredientApi(data.id, {
        name: data.name,
        category: data.category,
        standardUnit: data.standardUnit,
        isAllergenCommon: data.isAllergenCommon,
      });
      if (res.ok) {
        setStandardIngredients((prev) =>
          prev.map((ing) => (ing.id === data.id ? { ...ing, ...res.data } : ing))
        );
        setIngredientModal((prev) => ({ ...prev, isOpen: false }));
        showToast('success', res.message || 'Đã cập nhật nguyên liệu.');
      } else {
        showToast('error', res.message);
      }
    } else {
      const res = await createIngredientApi({
        name: data.name,
        category: data.category,
        standardUnit: data.standardUnit,
        isAllergenCommon: data.isAllergenCommon,
      });
      if (res.ok) {
        setStandardIngredients((prev) => [res.data, ...prev]);
        setIngredientModal((prev) => ({ ...prev, isOpen: false }));
        showToast('success', res.message || 'Đã thêm nguyên liệu mới.');
      } else {
        showToast('error', res.message);
      }
    }
  };

  // Thay thế xóa nguyên liệu bằng nút Ẩn / Hiện (dùng trường isHidden trên backend; bị ẩn luôn xếp ở cuối)
  const handleToggleIngredientStatus = async (ing: Ingredient) => {
    const nextHidden = !Boolean(ing.isHidden);
    const actionText = nextHidden ? 'ẩn' : 'hiển thị lại';
    if (!window.confirm(`Bạn có chắc chắn muốn ${actionText} nguyên liệu "${ing.name}"?`)) return;
    const res = await updateIngredientApi(ing.id, { isHidden: nextHidden });
    if (res.ok) {
      const standard = await fetchStandardIngredients();
      setStandardIngredients(standard);
      showToast(
        'success',
        nextHidden
          ? `Đã ẩn nguyên liệu "${ing.name}".`
          : `Đã hiển thị lại nguyên liệu "${ing.name}".`,
      );
    } else {
      showToast('error', res.message);
    }
  };

  // ================= XỬ LÝ DANH MỤC =================
  const handleUploadCategoryIcon = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setIsUploadingCategoryIcon(true);
    try {
      const res = await uploadImageApi(file);
      if (res.ok) {
        setCategoryModal((prev) => ({
          ...prev,
          data: { ...prev.data, iconUrl: res.data },
        }));
      } else {
        showToast('error', res.message);
      }
    } finally {
      setIsUploadingCategoryIcon(false);
      e.target.value = '';
    }
  };

  const handleSaveCategory = async () => {
    const { isEdit, data } = categoryModal;
    if (!data.name.trim()) {
      showToast('error', 'Vui lòng nhập tên danh mục.');
      return;
    }

    if (isEdit && data.id) {
      const res = await updateCategoryApi(data.id, {
        name: data.name,
        slug: data.slug || undefined,
        iconUrl: data.iconUrl || undefined,
      });
      if (res.ok) {
        const cats = await fetchCategories();
        setCategories(cats);
        setCategoryModal((prev) => ({ ...prev, isOpen: false }));
        showToast('success', res.message || 'Đã cập nhật danh mục.');
      } else {
        showToast('error', res.message);
      }
    } else {
      const res = await createCategoryApi({
        name: data.name,
        slug: data.slug || undefined,
        iconUrl: data.iconUrl || undefined,
      });
      if (res.ok) {
        const cats = await fetchCategories();
        setCategories(cats);
        setCategoryModal((prev) => ({ ...prev, isOpen: false }));
        showToast('success', res.message || 'Đã thêm danh mục mới.');
      } else {
        showToast('error', res.message);
      }
    }
  };

  // Ẩn / Hiển thị lại danh mục qua API (isHidden)
  const handleToggleCategoryStatus = async (cat: Category) => {
    const nextHidden = !Boolean(cat.isHidden);
    const actionText = nextHidden ? 'ẩn' : 'hiển thị lại';
    if (!window.confirm(`Bạn có chắc chắn muốn ${actionText} danh mục "${cat.name}"?`)) {
      return;
    }

    const res = await updateCategoryApi(cat.id, { isHidden: nextHidden });
    if (res.ok) {
      const cats = await fetchCategories();
      setCategories(cats);
      showToast(
        'success',
        nextHidden ? `Đã ẩn danh mục "${cat.name}".` : `Đã hiển thị lại danh mục "${cat.name}".`,
      );
    } else {
      showToast('error', res.message);
    }
  };

  // ================= XỬ LÝ CHẾ ĐỘ ĂN =================
  const handleSaveDietary = async () => {
    const { isEdit, data } = dietaryModal;
    if (!data.name.trim()) {
      showToast('error', 'Vui lòng nhập tên chế độ ăn.');
      return;
    }

    if (isEdit && data.id) {
      const res = await updateDietaryRegimeApi(data.id, {
        name: data.name,
        slug: data.slug || undefined,
        description: data.description || undefined,
      });
      if (res.ok) {
        const diets = await fetchDietaryRegimes();
        setDietaryRegimes(diets);
        setDietaryModal((prev) => ({ ...prev, isOpen: false }));
        showToast('success', res.message || 'Đã cập nhật chế độ ăn.');
      } else {
        showToast('error', res.message);
      }
    } else {
      const res = await createDietaryRegimeApi({
        name: data.name,
        slug: data.slug || undefined,
        description: data.description || undefined,
      });
      if (res.ok) {
        const diets = await fetchDietaryRegimes();
        setDietaryRegimes(diets);
        setDietaryModal((prev) => ({ ...prev, isOpen: false }));
        showToast('success', res.message || 'Đã thêm chế độ ăn mới.');
      } else {
        showToast('error', res.message);
      }
    }
  };

  // Ẩn / Hiển thị lại chế độ ăn qua API (isHidden)
  const handleToggleDietaryStatus = async (diet: DietaryRegime) => {
    const nextHidden = !Boolean(diet.isHidden);
    const actionText = nextHidden ? 'ẩn' : 'hiển thị lại';
    if (!window.confirm(`Bạn có chắc chắn muốn ${actionText} chế độ ăn "${diet.name}"?`)) {
      return;
    }

    const res = await updateDietaryRegimeApi(diet.id, { isHidden: nextHidden });
    if (res.ok) {
      const diets = await fetchDietaryRegimes();
      setDietaryRegimes(diets);
      showToast(
        'success',
        nextHidden ? `Đã ẩn chế độ ăn "${diet.name}".` : `Đã hiển thị lại chế độ ăn "${diet.name}".`,
      );
    } else {
      showToast('error', res.message);
    }
  };

  // ================= XỬ LÝ BÁO CÁO VI PHẠM (KÈM HỘP THOẠI XÁC NHẬN) =================
  const handleResolveReport = async (
    reportId: string,
    status: 'RESOLVED' | 'DISMISSED',
    action: 'HIDE_RECIPE' | 'DELETE_COMMENT' | 'NONE' = 'NONE',
    note?: string
  ) => {
    // Hiện xác nhận lại trước khi thực hiện hành động
    let confirmPrompt = '';
    if (action === 'HIDE_RECIPE') {
      confirmPrompt = 'XÁC NHẬN XỬ LÝ VI PHẠM:\nBạn có chắc chắn muốn ẨN CÔNG THỨC này và chuyển báo cáo sang mục ĐÃ GIẢI QUYẾT?';
    } else if (action === 'DELETE_COMMENT') {
      confirmPrompt = 'XÁC NHẬN XỬ LÝ VI PHẠM:\nBạn có chắc chắn muốn XÓA BÌNH LUẬN này và chuyển báo cáo sang mục ĐÃ GIẢI QUYẾT?';
    } else {
      confirmPrompt = 'XÁC NHẬN BÁC BỎ:\nBạn có chắc chắn muốn BÁC BỎ báo cáo này (xác định nội dung không vi phạm)?';
    }

    if (!window.confirm(confirmPrompt)) {
      return;
    }

    const finalNote = note || (action !== 'NONE' ? 'Đã xử lý nội dung vi phạm' : 'Đã bác bỏ báo cáo (Nội dung hợp lệ)');
    const res = await resolveAdminReport(reportId, {
      status,
      action,
      adminNote: finalNote,
    });
    if (res.ok) {
      if (action === 'HIDE_RECIPE') {
        const target = reports.find((r) => r.id === reportId);
        const targetRecipe = target?.recipe?.id
          ? recipes.find((rec) => rec.id === target.recipe!.id)
          : undefined;
        if (targetRecipe && targetRecipe.status !== 'HIDDEN') {
          const prevStatus: 'PUBLISHED' | 'DRAFT' =
            targetRecipe.status === 'PUBLISHED' ? 'PUBLISHED' : 'DRAFT';
          setPrevRecipeStatuses((prev) => {
            const next = { ...prev, [targetRecipe.id]: prevStatus };
            saveStoredPrevRecipeStatuses(next);
            return next;
          });
        }
      }

      const [freshReports, freshRecipes] = await Promise.all([
        fetchAdminReports(),
        action === 'HIDE_RECIPE' ? fetchRecipes() : Promise.resolve(null),
      ]);
      setReports(freshReports);
      if (freshRecipes) {
        setRecipes(freshRecipes);
      }

      showToast(
        'success',
        res.message ||
          (action === 'DELETE_COMMENT'
            ? 'Đã xóa bình luận vi phạm và giải quyết báo cáo.'
            : action === 'HIDE_RECIPE'
              ? 'Đã ẩn công thức vi phạm và giải quyết báo cáo.'
              : 'Đã bác bỏ báo cáo thành công.'),
      );
    } else {
      showToast('error', res.message);
    }
  };

  // ================= FILTER & PHÂN TRANG DỮ LIỆU TỪ ĐIỂN =================
  const filteredRecipes = recipes
    .filter((r) => {
      const matchSearch =
        r.title.toLowerCase().includes(recipeSearch.toLowerCase()) ||
        r.author.fullName.toLowerCase().includes(recipeSearch.toLowerCase());
      const matchCategory =
        recipeCategoryFilter === 'ALL' || String(r.category?.id) === recipeCategoryFilter;
      const matchStatus =
        recipeStatusFilter === 'ALL' || (r.status || 'PUBLISHED') === recipeStatusFilter;

      // Lọc theo số sao (không mặc định 5.0 khi chưa có đánh giá)
      let matchRating = true;
      const rating = Number(r.averageRating) || 0;
      if (recipeRatingFilter === '5') matchRating = rating >= 4.9;
      else if (recipeRatingFilter === '4') matchRating = rating >= 4.0;
      else if (recipeRatingFilter === '3') matchRating = rating >= 3.0;
      else if (recipeRatingFilter === 'under_3') matchRating = rating > 0 && rating < 3.0;
      else if (recipeRatingFilter === 'unrated') matchRating = rating === 0;

      // Lọc theo thời gian nấu
      let matchTime = true;
      if (recipeTimeFilter === 'under_15') matchTime = r.cookingTime < 15;
      else if (recipeTimeFilter === '15_to_30') matchTime = r.cookingTime >= 15 && r.cookingTime <= 30;
      else if (recipeTimeFilter === '30_to_60') matchTime = r.cookingTime > 30 && r.cookingTime <= 60;
      else if (recipeTimeFilter === 'over_60') matchTime = r.cookingTime > 60;

      return matchSearch && matchCategory && matchStatus && matchRating && matchTime;
    })
    .sort((a, b) => {
      // 1. Công thức bị ẩn (HIDDEN) luôn nằm ở cuối danh sách
      const aHidden = a.status === 'HIDDEN';
      const bHidden = b.status === 'HIDDEN';
      if (aHidden !== bHidden) return aHidden ? 1 : -1;

      // 2. Cùng trạng thái: sắp xếp theo ngày cập nhật
      const timeA = new Date(a.updatedAt || a.createdAt || 0).getTime();
      const timeB = new Date(b.updatedAt || b.createdAt || 0).getTime();
      return recipeSortOrder === 'newest' ? timeB - timeA : timeA - timeB;
    });

  // Đếm số lượng bộ lọc công thức đang áp dụng
  const activeRecipeFilterCount = [
    recipeCategoryFilter !== 'ALL',
    recipeStatusFilter !== 'ALL',
    recipeRatingFilter !== 'ALL',
    recipeTimeFilter !== 'ALL',
    recipeSortOrder !== 'newest',
  ].filter(Boolean).length;

  const resetRecipeFilters = () => {
    setRecipeCategoryFilter('ALL');
    setRecipeStatusFilter('ALL');
    setRecipeRatingFilter('ALL');
    setRecipeTimeFilter('ALL');
    setRecipeSortOrder('newest');
    setRecipeCurrentPage(1);
  };

  // Phân trang Công thức: 15 món/trang
  const RECIPE_PAGE_SIZE = 15;
  const totalRecipePages = Math.max(1, Math.ceil(filteredRecipes.length / RECIPE_PAGE_SIZE));
  const validRecipePage = Math.min(Math.max(1, recipeCurrentPage), totalRecipePages);
  const paginatedRecipes = filteredRecipes.slice(
    (validRecipePage - 1) * RECIPE_PAGE_SIZE,
    validRecipePage * RECIPE_PAGE_SIZE
  );

  const filteredIngredients = standardIngredients
    .filter((ing) => {
      const matchSearch = ing.name.toLowerCase().includes(ingredientSearch.toLowerCase());
      const matchCat =
        ingredientCategoryFilter === 'ALL' || ing.category === ingredientCategoryFilter;
      const matchStatus =
        ingredientStatusFilter === 'ALL' ||
        (ingredientStatusFilter === 'ACTIVE' && !ing.isHidden) ||
        (ingredientStatusFilter === 'HIDDEN' && Boolean(ing.isHidden));
      const matchAllergen =
        ingredientAllergenFilter === 'ALL' ||
        (ingredientAllergenFilter === 'YES' && ing.isAllergenCommon) ||
        (ingredientAllergenFilter === 'NO' && !ing.isAllergenCommon);
      return matchSearch && matchCat && matchStatus && matchAllergen;
    })
    .sort((a, b) => {
      // 1. Nguyên liệu bị ẩn (isHidden === true) luôn nằm ở cuối danh sách
      const aHidden = Boolean(a.isHidden);
      const bHidden = Boolean(b.isHidden);
      if (aHidden !== bHidden) return aHidden ? 1 : -1;

      // 2. Cùng trạng thái: sắp xếp theo ngày cập nhật
      const timeA = new Date(a.updatedAt || a.createdAt || 0).getTime();
      const timeB = new Date(b.updatedAt || b.createdAt || 0).getTime();
      if (timeA === timeB) return ingredientSortOrder === 'newest' ? b.id - a.id : a.id - b.id;
      return ingredientSortOrder === 'newest' ? timeB - timeA : timeA - timeB;
    });

  // Đếm số lượng bộ lọc nguyên liệu đang áp dụng
  const activeIngredientFilterCount = [
    ingredientCategoryFilter !== 'ALL',
    ingredientStatusFilter !== 'ALL',
    ingredientAllergenFilter !== 'ALL',
    ingredientSortOrder !== 'newest',
  ].filter(Boolean).length;

  const resetIngredientFilters = () => {
    setIngredientCategoryFilter('ALL');
    setIngredientStatusFilter('ALL');
    setIngredientAllergenFilter('ALL');
    setIngredientSortOrder('newest');
    setStandardIngredientCurrentPage(1);
  };

  // Phân trang Nguyên liệu: 15 nguyên liệu/trang
  const INGREDIENT_PAGE_SIZE = 15;
  const totalStandardIngredientPages = Math.max(1, Math.ceil(filteredIngredients.length / INGREDIENT_PAGE_SIZE));
  const validStandardIngredientPage = Math.min(Math.max(1, standardIngredientCurrentPage), totalStandardIngredientPages);
  const paginatedStandardIngredients = filteredIngredients.slice(
    (validStandardIngredientPage - 1) * INGREDIENT_PAGE_SIZE,
    validStandardIngredientPage * INGREDIENT_PAGE_SIZE
  );

  const filteredCategories = categories
    .filter((c) =>
      c.name.toLowerCase().includes(categorySearch.toLowerCase()) ||
      c.slug.toLowerCase().includes(categorySearch.toLowerCase())
    )
    .sort((a, b) => {
      // Danh mục bị ẩn (isHidden === true) luôn nằm ở cuối danh sách
      const aHidden = Boolean(a.isHidden);
      const bHidden = Boolean(b.isHidden);
      if (aHidden !== bHidden) return aHidden ? 1 : -1;
      return a.id - b.id;
    });

  const filteredDietary = dietaryRegimes
    .filter((d) =>
      d.name.toLowerCase().includes(dietarySearch.toLowerCase()) ||
      (d.description && d.description.toLowerCase().includes(dietarySearch.toLowerCase()))
    )
    .sort((a, b) => {
      // 1. Chế độ ăn bị ẩn (isHidden === true) luôn nằm ở cuối danh sách
      const aHidden = Boolean(a.isHidden);
      const bHidden = Boolean(b.isHidden);
      if (aHidden !== bHidden) return aHidden ? 1 : -1;
      return a.id - b.id;
    });

  // Phân trang duyệt nguyên liệu (15 nguyên liệu / trang)
  const totalItems = unverifiedIngredients.length;
  const totalPages = Math.max(1, Math.ceil(totalItems / pageSize));
  const validCurrentPage = Math.min(currentPage, totalPages);
  const startIndex = (validCurrentPage - 1) * pageSize;
  const paginatedIngredients = unverifiedIngredients.slice(startIndex, startIndex + pageSize);

  // Phân trang Báo cáo vi phạm: 10 báo cáo / trang
  const REPORT_PAGE_SIZE = 10;
  const filteredReports = reports.filter((r) =>
    reportFilter === 'PENDING' ? r.status === 'PENDING' : r.status !== 'PENDING'
  );
  const totalReportPages = Math.max(1, Math.ceil(filteredReports.length / REPORT_PAGE_SIZE));
  const validReportPage = Math.min(Math.max(1, reportCurrentPage), totalReportPages);
  const paginatedReports = filteredReports.slice(
    (validReportPage - 1) * REPORT_PAGE_SIZE,
    validReportPage * REPORT_PAGE_SIZE
  );

  // Nếu chưa đăng nhập hoặc phiên đã hết hạn: luôn hiển thị trang Đăng nhập Admin và chặn Dashboard
  if (!currentUser) {
    return (
      <div className="min-h-screen bg-[#090D16] text-[#F8FAFC] flex flex-col justify-center items-center p-4 select-none relative overflow-hidden font-sans">
        <div className="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[550px] h-[550px] bg-gradient-to-tr from-[#1E3A8A]/30 to-[#3B82F6]/10 rounded-full blur-3xl pointer-events-none" />
        <div className="absolute bottom-10 right-10 w-80 h-80 bg-[#1E40AF]/10 rounded-full blur-2xl pointer-events-none" />

        <div className="max-w-md w-full bg-[#0F172A]/90 backdrop-blur-xl border border-[#1E293B] rounded-3xl p-8 shadow-2xl relative z-10 space-y-6">
          {/* Header */}
          <div className="text-center space-y-2">
            <div className="w-14 h-14 mx-auto rounded-2xl bg-gradient-to-tr from-[#1E3A8A] to-[#3B82F6] flex items-center justify-center text-white shadow-xl shadow-[#1E3A8A]/40 mb-3 ring-4 ring-[#1E293B]">
              <ChefHat className="w-8 h-8 text-white" />
            </div>
            <h1 className="text-xl font-bold tracking-tight text-white">FoodSocial Console</h1>
            <p className="text-xs text-[#94A3B8]">Cổng xác thực Quản trị viên hệ thống</p>
          </div>

          {/* Đăng nhập Google */}
          <div className="space-y-4 text-xs">
            {loginError && (
              <div className="p-3 rounded-xl bg-[#FEF2F2]/10 border border-[#EF4444]/40 text-[#FCA5A5] flex items-start gap-2.5 animate-in fade-in">
                <AlertCircle className="w-4 h-4 text-[#EF4444] shrink-0 mt-0.5" />
                <span className="leading-relaxed">{loginError}</span>
              </div>
            )}

            {!isFirebaseConfigured && (
              <div className="p-3 rounded-xl bg-[#FEF3C7]/10 border border-[#F59E0B]/40 text-[#FCD34D] flex items-start gap-2.5">
                <AlertCircle className="w-4 h-4 text-[#F59E0B] shrink-0 mt-0.5" />
                <span className="leading-relaxed">
                  Chưa cấu hình Firebase Web App. Thêm VITE_FIREBASE_API_KEY và VITE_FIREBASE_APP_ID vào admin/.env rồi khởi động lại.
                </span>
              </div>
            )}

            <button
              type="button"
              onClick={handleGoogleLogin}
              disabled={isSubmittingLogin || isCheckingSession || !isFirebaseConfigured}
              className="w-full py-3 bg-white hover:bg-[#F1F5F9] text-[#0F172A] font-bold text-xs rounded-xl transition-all shadow-lg shadow-black/20 flex items-center justify-center gap-2.5 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isSubmittingLogin || isCheckingSession ? (
                <>
                  <RefreshCw className="w-4 h-4 animate-spin" />
                  <span>{isCheckingSession ? 'Đang kiểm tra phiên đăng nhập...' : 'Đang xác thực với Google...'}</span>
                </>
              ) : (
                <>
                  <svg className="w-4 h-4" viewBox="0 0 48 48" aria-hidden="true">
                    <path fill="#FFC107" d="M43.6 20.5H42V20H24v8h11.3C33.7 32.7 29.2 36 24 36c-6.6 0-12-5.4-12-12s5.4-12 12-12c3.1 0 5.8 1.2 7.9 3.1l5.7-5.7C34 6.1 29.3 4 24 4 12.9 4 4 12.9 4 24s8.9 20 20 20 20-8.9 20-20c0-1.3-.1-2.4-.4-3.5z" />
                    <path fill="#FF3D00" d="M6.3 14.7l6.6 4.8C14.7 15.1 19 12 24 12c3.1 0 5.8 1.2 7.9 3.1l5.7-5.7C34 6.1 29.3 4 24 4 16.3 4 9.7 8.3 6.3 14.7z" />
                    <path fill="#4CAF50" d="M24 44c5.2 0 9.9-2 13.4-5.2l-6.2-5.2C29.2 35.1 26.7 36 24 36c-5.2 0-9.6-3.3-11.3-8l-6.5 5C9.5 39.6 16.2 44 24 44z" />
                    <path fill="#1976D2" d="M43.6 20.5H42V20H24v8h11.3c-.8 2.2-2.2 4.2-4.1 5.6l6.2 5.2C37 39.2 44 34 44 24c0-1.3-.1-2.4-.4-3.5z" />
                  </svg>
                  <span>Đăng nhập bằng Google</span>
                </>
              )}
            </button>

            <p className="flex items-start gap-2 text-[11px] leading-relaxed text-[#64748B]">
              <ShieldCheck className="w-4 h-4 text-[#3B82F6] shrink-0" />
              <span>Chỉ tài khoản Google có quyền Quản trị viên (ADMIN) mới truy cập được Dashboard. Phiên đăng nhập có hiệu lực tối đa 24 giờ.</span>
            </p>
          </div>

          {/* Footer note */}
          <div className="pt-2 border-t border-[#1E293B] text-center text-[10px] text-[#64748B]">
            Food Social Management System
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="flex h-screen overflow-hidden bg-[#F8FAFC] font-sans text-[#020617] antialiased">
      {/* ================= SIDEBAR (CỐ ĐỊNH KHÔNG CUỘN) ================= */}
      <aside className="w-64 flex-shrink-0 bg-[#090D16] border-r border-[#1E293B] text-white flex flex-col justify-between select-none h-full overflow-y-auto">
        <div>
          {/* Logo & Header */}
          <div className="h-16 flex items-center px-6 border-b border-[#1E293B] gap-3">
            <div className="w-8 h-8 rounded-lg bg-gradient-to-tr from-[#1E3A8A] to-[#3B82F6] flex items-center justify-center text-white shadow-md">
              <ChefHat className="w-5 h-5 text-white" />
            </div>
            <div>
              <div className="font-bold text-sm tracking-wide text-white">FoodSocial</div>
              <div className="text-[10px] text-[#94A3B8] font-mono tracking-wider">ADMIN CONSOLE</div>
            </div>
          </div>

          {/* Navigation Links */}
          <nav className="p-3 space-y-1">
            <div className="px-3 py-2 text-[11px] font-mono uppercase tracking-wider text-[#64748B]">
              Trung tâm dữ liệu
            </div>

            <button 
              onClick={() => setActiveTab('master-data')}
              className={`w-full flex items-center justify-between px-3.5 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                activeTab === 'master-data' 
                  ? 'bg-[#1E3A8A] text-white shadow-sm' 
                  : 'text-[#94A3B8] hover:bg-[#131A29] hover:text-white'
              }`}
            >
              <div className="flex items-center gap-3">
                <Layers className="w-4 h-4" />
                <span>Từ điển & Danh mục</span>
              </div>
            </button>

            <button 
              onClick={() => setActiveTab('unverified-ingredients')}
              className={`w-full flex items-center justify-between px-3.5 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                activeTab === 'unverified-ingredients' 
                  ? 'bg-[#1E3A8A] text-white shadow-sm' 
                  : 'text-[#94A3B8] hover:bg-[#131A29] hover:text-white'
              }`}
            >
              <div className="flex items-center gap-3">
                <AlertCircle className="w-4 h-4 text-[#F59E0B]" />
                <span>Duyệt nguyên liệu</span>
              </div>
              {unverifiedIngredients.length > 0 && (
                <span className="bg-[#D97706] text-white text-[11px] font-mono px-2 py-0.5 rounded-full font-bold">
                  {unverifiedIngredients.length}
                </span>
              )}
            </button>

            <div className="pt-5 px-3 py-2 text-[11px] font-mono uppercase tracking-wider text-[#64748B]">
              Bảo vệ cộng đồng
            </div>

            <button 
              onClick={() => setActiveTab('reports')}
              className={`w-full flex items-center justify-between px-3.5 py-2.5 rounded-lg text-sm font-medium transition-colors ${
                activeTab === 'reports' 
                  ? 'bg-[#B91C1C] text-white shadow-sm' 
                  : 'text-[#94A3B8] hover:bg-[#131A29] hover:text-white'
              }`}
            >
              <div className="flex items-center gap-3">
                <ShieldAlert className="w-4 h-4 text-[#EF4444]" />
                <span>Báo cáo vi phạm</span>
              </div>
              {reports.filter((r) => r.status === 'PENDING').length > 0 && (
                <span className="bg-[#EF4444] text-white text-[11px] font-mono px-2 py-0.5 rounded-full font-bold">
                  {reports.filter((r) => r.status === 'PENDING').length}
                </span>
              )}
            </button>

            <div className="pt-5 px-3 py-2 text-[11px] font-mono uppercase tracking-wider text-[#64748B]">
              Hạ tầng Firebase
            </div>
            <a 
              href="https://console.firebase.google.com/project/food-social-app-e4c50/overview" 
              target="_blank" 
              rel="noreferrer"
              className="w-full flex items-center justify-between px-3.5 py-2.5 rounded-lg text-sm font-medium text-[#94A3B8] hover:bg-[#131A29] hover:text-white transition-colors"
            >
              <div className="flex items-center gap-3">
                <Users className="w-4 h-4" />
                <span>Firebase Auth & Push</span>
              </div>
              <ArrowUpRight className="w-3.5 h-3.5 text-[#64748B]" />
            </a>
          </nav>
        </div>

        {/* Admin User Profile & Đăng xuất */}
        <div className="p-4 border-t border-[#1E293B] space-y-3">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-8 h-8 rounded-full bg-gradient-to-tr from-[#1E3A8A] to-[#3B82F6] text-white font-bold text-xs flex items-center justify-center shrink-0 shadow-sm">
                AD
              </div>
              <div className="min-w-0">
                <div className="text-xs font-semibold text-white leading-tight truncate">
                  {currentUser.fullName}
                </div>
                <div className="text-[10px] text-[#64748B] font-mono truncate">
                  {currentUser.email}
                </div>
              </div>
            </div>
            <span title="Phiên quản trị hiệu lực 24 giờ" className="inline-flex shrink-0">
              <ShieldCheck className="w-4 h-4 text-[#059669]" />
            </span>
          </div>

          <button
            onClick={handleLogout}
            className="w-full flex items-center justify-center gap-2 px-3 py-1.5 rounded-lg text-xs font-bold text-[#F87171] hover:text-white hover:bg-[#DC2626]/20 transition-all border border-[#DC2626]/30"
            title="Đăng xuất khỏi hệ thống quản trị"
          >
            <LogOut className="w-3.5 h-3.5" />
            <span>Đăng xuất hệ thống</span>
          </button>
        </div>
      </aside>

      {/* ================= MAIN CONTENT CANVAS (CHỈ CUỘN NỘI DUNG BÊN PHẢI) ================= */}
      <main className="flex-1 flex flex-col min-w-0 h-full overflow-y-auto">
        {/* Top Header */}
        <header className="h-16 bg-white border-b border-[#E2E8F0] flex items-center justify-between px-8 sticky top-0 z-10 shadow-sm shrink-0">
          <div className="flex items-center gap-3">
            <span className="text-xs font-mono uppercase tracking-wider text-[#64748B]">Console</span>
            <span className="text-xs text-[#CBD5E1]">/</span>
            <span className="text-xs font-semibold text-[#0A192F]">
              {activeTab === 'master-data' && 'Từ điển dữ liệu & Quản lý nội dung'}
              {activeTab === 'unverified-ingredients' && 'Kiểm duyệt nguyên liệu người dùng thêm'}
              {activeTab === 'reports' && 'Xử lý báo cáo vi phạm cộng đồng'}
            </span>
          </div>

          <div className="flex items-center gap-4">
            <button 
              onClick={loadData}
              disabled={isLoading}
              className="p-1.5 rounded-lg border border-[#E2E8F0] hover:bg-[#F8FAFC] text-[#64748B] hover:text-[#0A192F] transition-colors"
              title="Tải lại dữ liệu"
            >
              <RefreshCw className={`w-4 h-4 ${isLoading ? 'animate-spin text-[#1E3A8A]' : ''}`} />
            </button>
            <div className="h-4 w-px bg-[#E2E8F0]"></div>
            <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-medium bg-[#ECFDF5] text-[#065F46] border border-[#A7F3D0]">
              <span className="w-1.5 h-1.5 rounded-full bg-[#059669]"></span>
              Backend Live API
            </span>
          </div>
        </header>

        {/* Content Body */}
        <div className="p-8 space-y-6 max-w-7xl w-full mx-auto">
          {/* ================= TAB: TỪ ĐIỂN & DANH MỤC TOÀN DIỆN ================= */}
          {activeTab === 'master-data' && (
            <div className="space-y-6">
              {/* Sub-Tabs Navigation */}
              <div className="bg-white rounded-xl border border-[#E2E8F0] p-2 shadow-sm flex flex-wrap items-center gap-2">
                <button
                  onClick={() => setMasterSubTab('recipes')}
                  className={`flex items-center gap-2 px-4 py-2 rounded-lg text-xs font-bold transition-all ${
                    masterSubTab === 'recipes'
                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                      : 'text-[#64748B] hover:bg-[#F1F5F9] hover:text-[#0A192F]'
                  }`}
                >
                  <Utensils className="w-4 h-4" />
                  <span>Công thức nấu ăn ({recipes.length})</span>
                </button>

                <button
                  onClick={() => setMasterSubTab('ingredients')}
                  className={`flex items-center gap-2 px-4 py-2 rounded-lg text-xs font-bold transition-all ${
                    masterSubTab === 'ingredients'
                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                      : 'text-[#64748B] hover:bg-[#F1F5F9] hover:text-[#0A192F]'
                  }`}
                >
                  <Layers className="w-4 h-4" />
                  <span>Nguyên liệu ({standardIngredients.length})</span>
                </button>

                <button
                  onClick={() => setMasterSubTab('categories')}
                  className={`flex items-center gap-2 px-4 py-2 rounded-lg text-xs font-bold transition-all ${
                    masterSubTab === 'categories'
                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                      : 'text-[#64748B] hover:bg-[#F1F5F9] hover:text-[#0A192F]'
                  }`}
                >
                  <Tag className="w-4 h-4" />
                  <span>Danh mục món ăn ({categories.length})</span>
                </button>

                <button
                  onClick={() => setMasterSubTab('dietary-regimes')}
                  className={`flex items-center gap-2 px-4 py-2 rounded-lg text-xs font-bold transition-all ${
                    masterSubTab === 'dietary-regimes'
                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                      : 'text-[#64748B] hover:bg-[#F1F5F9] hover:text-[#0A192F]'
                  }`}
                >
                  <HeartPulse className="w-4 h-4" />
                  <span>Chế độ ăn kiêng ({dietaryRegimes.length})</span>
                </button>
              </div>

              {/* ---------- SUB-TAB 1: CÔNG THỨC NẤU ĂN ---------- */}
              {masterSubTab === 'recipes' && (
                <div className="space-y-4">
                  {/* Thanh công cụ tìm kiếm, Gom Bộ Lọc & Thêm mới */}
                  <div className="bg-white rounded-xl border border-[#E2E8F0] p-4 shadow-sm space-y-3">
                    <div className="flex flex-col md:flex-row gap-3 items-center justify-between">
                      {/* Ô tìm kiếm */}
                      <div className="relative w-full md:w-80">
                        <Search className="w-4 h-4 text-[#94A3B8] absolute left-3.5 top-1/2 -translate-y-1/2" />
                        <input
                          type="text"
                          placeholder="Tìm công thức, tên đầu bếp..."
                          value={recipeSearch}
                          onChange={(e) => {
                            setRecipeSearch(e.target.value);
                            setRecipeCurrentPage(1);
                          }}
                          className="w-full text-xs pl-9 pr-8 py-2 border border-[#E2E8F0] rounded-xl focus:outline-none focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A]"
                        />
                        {recipeSearch && (
                          <button
                            onClick={() => {
                              setRecipeSearch('');
                              setRecipeCurrentPage(1);
                            }}
                            className="absolute right-3 top-1/2 -translate-y-1/2 text-[#94A3B8] hover:text-[#0A192F]"
                          >
                            <X className="w-3.5 h-3.5" />
                          </button>
                        )}
                      </div>

                      {/* Gom nhóm Bộ Lọc và Thêm công thức */}
                      <div className="flex items-center gap-2.5 w-full md:w-auto justify-end">
                        {/* Nút Bộ Lọc duy nhất */}
                        <button
                          onClick={() => setIsRecipeFilterOpen((prev) => !prev)}
                          className={`flex items-center gap-2 px-3.5 py-2 border rounded-xl text-xs font-semibold transition-all ${
                            activeRecipeFilterCount > 0 || isRecipeFilterOpen
                              ? 'bg-[#EFF6FF] border-[#1E3A8A] text-[#1E3A8A] shadow-sm'
                              : 'bg-white border-[#E2E8F0] text-[#475569] hover:bg-[#F8FAFC]'
                          }`}
                        >
                          <SlidersHorizontal className="w-4 h-4" />
                          <span>Bộ lọc</span>
                          {activeRecipeFilterCount > 0 && (
                            <span className="w-5 h-5 rounded-full bg-[#1E3A8A] text-white text-[10px] font-bold flex items-center justify-center">
                              {activeRecipeFilterCount}
                            </span>
                          )}
                        </button>

                        {/* Nút Thêm công thức mới */}
                        <button
                          onClick={openCreateRecipeModal}
                          className="flex items-center gap-2 px-3.5 py-2 bg-[#1E3A8A] hover:bg-[#1E40AF] text-white text-xs font-bold rounded-xl transition-colors shadow-sm"
                        >
                          <Plus className="w-4 h-4" />
                          <span>Thêm công thức</span>
                        </button>
                      </div>
                    </div>

                    {/* Khung Bộ Lọc tổng hợp (Mở ra khi bấm Bộ lọc) */}
                    {isRecipeFilterOpen && (
                      <div className="pt-3 border-t border-[#F1F5F9] space-y-3 animate-in fade-in duration-200">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2 text-xs font-bold text-[#0A192F]">
                            <span>Tiêu chí bộ lọc công thức:</span>
                            {activeRecipeFilterCount > 0 && (
                              <span className="text-[11px] font-normal text-[#64748B]">
                                (Đang áp dụng {activeRecipeFilterCount} tiêu chí)
                              </span>
                            )}
                          </div>
                          {activeRecipeFilterCount > 0 && (
                            <button
                              onClick={resetRecipeFilters}
                              className="text-[11px] font-semibold text-[#DC2626] hover:underline"
                            >
                              Đặt lại bộ lọc
                            </button>
                          )}
                        </div>

                        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3 text-xs">
                          {/* 1. Danh mục */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Danh mục món ăn</label>
                            <select
                              value={recipeCategoryFilter}
                              onChange={(e) => {
                                setRecipeCategoryFilter(e.target.value);
                                setRecipeCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="ALL">Tất cả danh mục</option>
                              {categories.map((c) => (
                                <option key={c.id} value={String(c.id)}>
                                  {c.name}
                                </option>
                              ))}
                            </select>
                          </div>

                          {/* 2. Trạng thái */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Trạng thái hiển thị</label>
                            <select
                              value={recipeStatusFilter}
                              onChange={(e) => {
                                setRecipeStatusFilter(e.target.value);
                                setRecipeCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="ALL">Tất cả trạng thái</option>
                              <option value="PUBLISHED">Đang xuất bản (Hiện)</option>
                              <option value="HIDDEN">Bị ẩn (Hidden)</option>
                              <option value="DRAFT">Bản nháp (Draft)</option>
                            </select>
                          </div>

                          {/* 3. Đánh giá số sao (Thêm lựa chọn dưới 3 sao) */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Đánh giá (Số sao)</label>
                            <select
                              value={recipeRatingFilter}
                              onChange={(e) => {
                                setRecipeRatingFilter(e.target.value);
                                setRecipeCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="ALL">Tất cả mức sao</option>
                              <option value="5">★ 5.0 sao</option>
                              <option value="4">★ Từ 4.0 sao trở lên</option>
                              <option value="3">★ Từ 3.0 sao trở lên</option>
                              <option value="under_3">★ Dưới 3.0 sao</option>
                              <option value="unrated">Chưa có đánh giá</option>
                            </select>
                          </div>

                          {/* 4. Thời gian nấu */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Thời gian nấu</label>
                            <select
                              value={recipeTimeFilter}
                              onChange={(e) => {
                                setRecipeTimeFilter(e.target.value);
                                setRecipeCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="ALL">Tất cả thời gian</option>
                              <option value="under_15">Dưới 15 phút (Nhanh)</option>
                              <option value="15_to_30">15 - 30 phút (Vừa)</option>
                              <option value="30_to_60">30 - 60 phút</option>
                              <option value="over_60">Trên 60 phút (Kỳ công)</option>
                            </select>
                          </div>

                          {/* 5. Cập nhật */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Ngày cập nhật</label>
                            <select
                              value={recipeSortOrder}
                              onChange={(e) => {
                                setRecipeSortOrder(e.target.value as 'newest' | 'oldest');
                                setRecipeCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="newest">Cập nhật: Mới nhất</option>
                              <option value="oldest">Cập nhật: Cũ nhất</option>
                            </select>
                          </div>
                        </div>
                      </div>
                    )}
                  </div>

                  {/* Danh sách công thức trình bày theo hàng chuẩn */}
                  <div className="bg-white rounded-xl border border-[#E2E8F0] shadow-sm overflow-hidden flex flex-col">
                    <div className="overflow-x-auto">
                      <table className="w-full text-left text-xs">
                        <thead className="bg-[#F8FAFC] border-b border-[#E2E8F0] text-[#64748B] font-mono uppercase tracking-wider text-[11px]">
                          <tr>
                            <th className="py-3 px-4 font-bold text-left">Món ăn</th>
                            <th className="py-3 px-4 w-36 whitespace-nowrap">Tác giả</th>
                            <th className="py-3 px-4 w-32 whitespace-nowrap">Danh mục</th>
                            <th className="py-3 px-4 w-28 whitespace-nowrap">Thời gian</th>
                            <th className="py-3 px-4 w-28 whitespace-nowrap">Đánh giá</th>
                            <th className="py-3 px-4 w-32 whitespace-nowrap text-center">Trạng thái</th>
                            <th className="py-3 px-4 w-20 whitespace-nowrap text-right">Thao tác</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-[#E2E8F0]">
                          {paginatedRecipes.map((r) => (
                            <tr key={r.id} className="hover:bg-[#F8FAFC] transition-colors">
                              {/* Cột Món ăn: ảnh đại diện và tên món thẳng hàng */}
                              <td className="py-3.5 px-4">
                                <div className="flex items-center gap-3">
                                  {r.thumbnailUrl ? (
                                    <img
                                      src={r.thumbnailUrl}
                                      alt={r.title}
                                      className="w-12 h-12 min-w-[48px] rounded-lg object-cover border border-[#E2E8F0] shrink-0"
                                    />
                                  ) : (
                                    <div className="w-12 h-12 min-w-[48px] rounded-lg bg-[#E2E8F0] flex items-center justify-center text-[#94A3B8] shrink-0">
                                      <Utensils className="w-5 h-5" />
                                    </div>
                                  )}
                                  <div className="min-w-0 flex-1">
                                    <div className="font-bold text-sm text-[#0A192F] line-clamp-1">{r.title}</div>
                                    <div className="text-[11px] text-[#64748B] line-clamp-1">
                                      {r.description || 'Chưa có mô tả'}
                                    </div>
                                  </div>
                                </div>
                              </td>

                              <td className="py-3.5 px-4 w-36 whitespace-nowrap font-medium text-[#0A192F]">
                                <span className="line-clamp-1">{r.author.fullName}</span>
                              </td>

                              <td className="py-3.5 px-4 w-32 whitespace-nowrap text-[#64748B]">
                                <span className="line-clamp-1">{r.category?.name || 'Khác'}</span>
                              </td>

                              <td className="py-3.5 px-4 w-28 whitespace-nowrap font-mono text-[#64748B]">
                                {r.cookingTime} phút
                              </td>

                              <td className="py-3.5 px-4 w-28 whitespace-nowrap">
                                {r.averageRating > 0 ? (
                                  <div className="flex items-center gap-1 font-bold text-[#D97706]">
                                    <span>★ {r.averageRating.toFixed(1)}</span>
                                    <span className="text-[#94A3B8] font-normal text-[11px]">
                                      ({r.stats?.ratingsCount ?? 0})
                                    </span>
                                  </div>
                                ) : (
                                  <span className="text-[#94A3B8] font-normal text-xs" title="Chưa có đánh giá">
                                    —
                                  </span>
                                )}
                              </td>

                              {/* Cột Trạng thái */}
                              <td className="py-3.5 px-4 w-32 whitespace-nowrap text-center">
                                <span
                                  className={`whitespace-nowrap inline-flex items-center justify-center px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider ${
                                    r.status === 'HIDDEN'
                                      ? 'bg-[#FEF2F2] text-[#DC2626] border border-[#FECACA]'
                                      : r.status === 'DRAFT'
                                        ? 'bg-[#FFFBEB] text-[#D97706] border border-[#FDE68A]'
                                        : 'bg-[#ECFDF5] text-[#059669] border border-[#A7F3D0]'
                                  }`}
                                >
                                  {r.status === 'HIDDEN'
                                    ? 'Bị ẩn'
                                    : r.status === 'DRAFT'
                                      ? 'Bản nháp'
                                      : 'Xuất bản'}
                                </span>
                              </td>

                              {/* Cột Thao tác: Bỏ nút xóa, chỉ giữ nút Ẩn/Hiện */}
                              <td className="py-3.5 px-4 w-20 whitespace-nowrap text-right">
                                <div className="flex items-center justify-end">
                                  <button
                                    onClick={() => handleToggleRecipeStatus(r)}
                                    className={`p-1.5 rounded-lg border transition-colors ${
                                      r.status === 'HIDDEN'
                                        ? 'border-[#A7F3D0] text-[#059669] hover:bg-[#ECFDF5]'
                                        : 'border-[#FECACA] text-[#DC2626] hover:bg-[#FEF2F2]'
                                    }`}
                                    title={r.status === 'HIDDEN' ? 'Hiện lại món này' : 'Ẩn món này'}
                                  >
                                    {r.status === 'HIDDEN' ? (
                                      <Eye className="w-4 h-4" />
                                    ) : (
                                      <EyeOff className="w-4 h-4" />
                                    )}
                                  </button>
                                </div>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>

                    {filteredRecipes.length === 0 && (
                      <div className="p-12 text-center text-[#64748B] text-xs">
                        Không tìm thấy công thức nào khớp với bộ lọc.
                      </div>
                    )}

                    {/* Thanh chuyển trang nằm cố định ở cuối giữa danh sách (chỉ hiện khi có từ 2 trang trở lên) */}
                    {totalRecipePages > 1 && (
                      <div className="py-3.5 px-4 border-t border-[#E2E8F0] bg-[#FAFBFD] flex flex-col sm:flex-row items-center justify-center gap-3 select-none">
                        <div className="flex items-center gap-1.5">
                          {/* Nút quay về đầu danh sách << */}
                          <button
                            onClick={() => setRecipeCurrentPage(1)}
                            disabled={validRecipePage === 1}
                            className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                            title="Về trang đầu tiên"
                          >
                            <ChevronsLeft className="w-4 h-4" />
                          </button>

                          {/* Nút quay về trang trước < */}
                          <button
                            onClick={() => setRecipeCurrentPage((p) => Math.max(1, p - 1))}
                            disabled={validRecipePage === 1}
                            className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                            title="Trang trước"
                          >
                            <ChevronLeft className="w-4 h-4" />
                          </button>

                          {/* Các nút số trang */}
                          <div className="flex items-center gap-1 mx-1">
                            {Array.from({ length: totalRecipePages }, (_, i) => i + 1)
                              .filter((p) => {
                                if (totalRecipePages <= 7) return true;
                                if (p === 1 || p === totalRecipePages) return true;
                                return Math.abs(p - validRecipePage) <= 1;
                              })
                              .map((p, idx, arr) => {
                                const prev = arr[idx - 1];
                                return (
                                  <div key={p} className="flex items-center">
                                    {prev && p - prev > 1 && (
                                      <span className="px-1 text-[#94A3B8] font-bold">...</span>
                                    )}
                                    <button
                                      onClick={() => setRecipeCurrentPage(p)}
                                      className={`min-w-[30px] h-7 px-2 text-xs font-bold rounded-lg transition-colors ${
                                        validRecipePage === p
                                          ? 'bg-[#1E3A8A] text-white shadow-sm'
                                          : 'bg-white border border-[#E2E8F0] text-[#64748B] hover:bg-[#F8FAFC]'
                                      }`}
                                    >
                                      {p}
                                    </button>
                                  </div>
                                );
                              })}
                          </div>

                          {/* Nút tiến tới trang tiếp theo > */}
                          <button
                            onClick={() => setRecipeCurrentPage((p) => Math.min(totalRecipePages, p + 1))}
                            disabled={validRecipePage === totalRecipePages}
                            className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                            title="Trang tiếp theo"
                          >
                            <ChevronRight className="w-4 h-4" />
                          </button>

                          {/* Nút tới cuối danh sách >> */}
                          <button
                            onClick={() => setRecipeCurrentPage(totalRecipePages)}
                            disabled={validRecipePage === totalRecipePages}
                            className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                            title="Tới trang cuối cùng"
                          >
                            <ChevronsRight className="w-4 h-4" />
                          </button>
                        </div>

                        <span className="text-[11px] text-[#64748B] font-medium sm:ml-4">
                          Trang {validRecipePage} / {totalRecipePages} ({filteredRecipes.length} công thức)
                        </span>
                      </div>
                    )}
                  </div>
                </div>
              )}

              {/* ---------- SUB-TAB 2: NGUYÊN LIỆU ---------- */}
              {masterSubTab === 'ingredients' && (
                <div className="space-y-4">
                  {/* Thanh công cụ tìm kiếm, Gom Bộ Lọc & Thêm mới nguyên liệu */}
                  <div className="bg-white rounded-xl border border-[#E2E8F0] p-4 shadow-sm space-y-3">
                    <div className="flex flex-col md:flex-row gap-3 items-center justify-between">
                      {/* Ô tìm kiếm */}
                      <div className="relative w-full md:w-80">
                        <Search className="w-4 h-4 text-[#94A3B8] absolute left-3.5 top-1/2 -translate-y-1/2" />
                        <input
                          type="text"
                          placeholder="Tìm tên nguyên liệu..."
                          value={ingredientSearch}
                          onChange={(e) => {
                            setIngredientSearch(e.target.value);
                            setStandardIngredientCurrentPage(1);
                          }}
                          className="w-full text-xs pl-9 pr-8 py-2 border border-[#E2E8F0] rounded-xl focus:outline-none focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A]"
                        />
                        {ingredientSearch && (
                          <button
                            onClick={() => {
                              setIngredientSearch('');
                              setStandardIngredientCurrentPage(1);
                            }}
                            className="absolute right-3 top-1/2 -translate-y-1/2 text-[#94A3B8] hover:text-[#0A192F]"
                          >
                            <X className="w-3.5 h-3.5" />
                          </button>
                        )}
                      </div>

                      {/* Gom nhóm Bộ Lọc và Thêm nguyên liệu */}
                      <div className="flex items-center gap-2.5 w-full md:w-auto justify-end">
                        {/* Nút Bộ Lọc duy nhất cho nguyên liệu */}
                        <button
                          onClick={() => setIsIngredientFilterOpen((prev) => !prev)}
                          className={`flex items-center gap-2 px-3.5 py-2 border rounded-xl text-xs font-semibold transition-all ${
                            activeIngredientFilterCount > 0 || isIngredientFilterOpen
                              ? 'bg-[#EFF6FF] border-[#1E3A8A] text-[#1E3A8A] shadow-sm'
                              : 'bg-white border-[#E2E8F0] text-[#475569] hover:bg-[#F8FAFC]'
                          }`}
                        >
                          <SlidersHorizontal className="w-4 h-4" />
                          <span>Bộ lọc</span>
                          {activeIngredientFilterCount > 0 && (
                            <span className="w-5 h-5 rounded-full bg-[#1E3A8A] text-white text-[10px] font-bold flex items-center justify-center">
                              {activeIngredientFilterCount}
                            </span>
                          )}
                        </button>

                        {/* Nút Thêm nguyên liệu mới */}
                        <button
                          onClick={() =>
                            setIngredientModal({
                              isOpen: true,
                              isEdit: false,
                              data: { name: '', category: 'Greens', standardUnit: 'gram', isAllergenCommon: false },
                            })
                          }
                          className="flex items-center gap-2 px-3.5 py-2 bg-[#1E3A8A] hover:bg-[#1E40AF] text-white text-xs font-bold rounded-xl transition-colors shadow-sm"
                        >
                          <Plus className="w-4 h-4" />
                          <span>Thêm nguyên liệu</span>
                        </button>
                      </div>
                    </div>

                    {/* Khung Bộ Lọc tổng hợp nguyên liệu (Mở ra khi bấm Bộ lọc) */}
                    {isIngredientFilterOpen && (
                      <div className="pt-3 border-t border-[#F1F5F9] space-y-3 animate-in fade-in duration-200">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2 text-xs font-bold text-[#0A192F]">
                            <span>Tiêu chí bộ lọc nguyên liệu:</span>
                            {activeIngredientFilterCount > 0 && (
                              <span className="text-[11px] font-normal text-[#64748B]">
                                (Đang áp dụng {activeIngredientFilterCount} tiêu chí)
                              </span>
                            )}
                          </div>
                          {activeIngredientFilterCount > 0 && (
                            <button
                              onClick={resetIngredientFilters}
                              className="text-[11px] font-semibold text-[#DC2626] hover:underline"
                            >
                              Đặt lại bộ lọc
                            </button>
                          )}
                        </div>

                        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3 text-xs">
                          {/* 1. Nhóm nguyên liệu */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Nhóm nguyên liệu</label>
                            <select
                              value={ingredientCategoryFilter}
                              onChange={(e) => {
                                setIngredientCategoryFilter(e.target.value);
                                setStandardIngredientCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="ALL">Tất cả nhóm</option>
                              {INGREDIENT_GROUPS.map((g) => (
                                <option key={g} value={g}>
                                  {CATEGORY_NAMES_VI[g] || g}
                                </option>
                              ))}
                            </select>
                          </div>

                          {/* 2. Trạng thái hiển thị (Mới) */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Trạng thái hiển thị</label>
                            <select
                              value={ingredientStatusFilter}
                              onChange={(e) => {
                                setIngredientStatusFilter(e.target.value as 'ALL' | 'ACTIVE' | 'HIDDEN');
                                setStandardIngredientCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="ALL">Tất cả trạng thái</option>
                              <option value="ACTIVE">Đang hoạt động (Hiện)</option>
                              <option value="HIDDEN">Bị ẩn (Hidden)</option>
                            </select>
                          </div>

                          {/* 3. Dị ứng */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Cảnh báo dị ứng</label>
                            <select
                              value={ingredientAllergenFilter}
                              onChange={(e) => {
                                setIngredientAllergenFilter(e.target.value);
                                setStandardIngredientCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="ALL">Dị ứng: Tất cả</option>
                              <option value="YES">Chỉ nguyên liệu dễ dị ứng</option>
                              <option value="NO">Nguyên liệu thường (An toàn)</option>
                            </select>
                          </div>

                          {/* 4. Ngày cập nhật */}
                          <div>
                            <label className="text-[11px] font-bold text-[#64748B] block mb-1">Ngày cập nhật</label>
                            <select
                              value={ingredientSortOrder}
                              onChange={(e) => {
                                setIngredientSortOrder(e.target.value as 'newest' | 'oldest');
                                setStandardIngredientCurrentPage(1);
                              }}
                              className="w-full px-2.5 py-2 border border-[#CBD5E1] rounded-lg bg-white text-xs focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                            >
                              <option value="newest">Cập nhật: Mới nhất</option>
                              <option value="oldest">Cập nhật: Cũ nhất</option>
                            </select>
                          </div>
                        </div>
                      </div>
                    )}
                  </div>

                  {/* Danh sách nguyên liệu trình bày theo HÀNG (table) */}
                  <div className="bg-white rounded-xl border border-[#E2E8F0] shadow-sm overflow-hidden flex flex-col">
                    <div className="overflow-x-auto">
                      <table className="w-full text-left text-xs">
                        <thead className="bg-[#F8FAFC] border-b border-[#E2E8F0] text-[#64748B] font-mono uppercase tracking-wider text-[11px]">
                          <tr>
                            <th className="py-3 px-4 font-bold text-left">Nguyên liệu</th>
                            <th className="py-3 px-4 w-32 whitespace-nowrap">Phân nhóm</th>
                            <th className="py-3 px-4 w-28 whitespace-nowrap">Đơn vị chuẩn</th>
                            <th className="py-3 px-4 w-28 whitespace-nowrap">Dị ứng</th>
                            <th className="py-3 px-4 w-32 whitespace-nowrap text-center">Trạng thái</th>
                            <th className="py-3 px-4 w-24 whitespace-nowrap text-right">Thao tác</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-[#E2E8F0]">
                          {paginatedStandardIngredients.map((ing) => (
                            <tr key={ing.id} className="hover:bg-[#F8FAFC] transition-colors">
                              <td className="py-3.5 px-4">
                                <div className="flex items-center gap-3">
                                  {ing.imageUrl ? (
                                    <img
                                      src={ing.imageUrl}
                                      alt={ing.name}
                                      className="w-10 h-10 min-w-[40px] rounded-lg object-cover border shrink-0"
                                    />
                                  ) : (
                                    <div className="w-10 h-10 min-w-[40px] rounded-lg bg-[#EFF6FF] border border-[#BFDBFE] text-[#1E3A8A] flex items-center justify-center font-bold text-xs uppercase select-none shrink-0">
                                      {ing.name.trim().slice(0, 2)}
                                    </div>
                                  )}
                                  <div className="min-w-0 flex-1">
                                    <div className="font-bold text-sm text-[#0A192F] line-clamp-1">{ing.name}</div>
                                    <div className="text-[11px] text-[#64748B]">
                                      {ing.createdBy ? `Đề xuất bởi: ${ing.createdBy}` : 'Từ điển chuẩn hệ thống'}
                                    </div>
                                  </div>
                                </div>
                              </td>

                              <td className="py-3.5 px-4 w-32 whitespace-nowrap">
                                <span className="font-medium text-[#0A192F]">
                                  {CATEGORY_NAMES_VI[ing.category || 'Other'] || ing.category || 'Khác'}
                                </span>
                              </td>

                              <td className="py-3.5 px-4 w-28 whitespace-nowrap">
                                <span className="font-mono bg-[#F1F5F9] px-2.5 py-1 rounded text-xs text-[#0A192F]">
                                  {ing.standardUnit}
                                </span>
                              </td>

                              <td className="py-3.5 px-4 w-28 whitespace-nowrap">
                                {ing.isAllergenCommon ? (
                                  <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#FEF2F2] text-[#DC2626] border border-[#FECACA]">
                                    Dễ gây dị ứng
                                  </span>
                                ) : (
                                  <span className="px-2 py-0.5 rounded-full text-[10px] font-medium bg-[#F1F5F9] text-[#64748B]">
                                    An toàn
                                  </span>
                                )}
                              </td>

                              {/* Cột trạng thái: Bị ẩn hoặc Hoạt động */}
                              <td className="py-3.5 px-4 w-32 whitespace-nowrap text-center">
                                <span
                                  className={`whitespace-nowrap inline-flex items-center justify-center gap-1 px-2.5 py-1 rounded-full text-[10px] font-bold uppercase tracking-wider ${
                                    ing.isHidden
                                      ? 'bg-[#FEF2F2] text-[#DC2626] border border-[#FECACA]'
                                      : 'bg-[#ECFDF5] text-[#059669] border border-[#A7F3D0]'
                                  }`}
                                >
                                  {ing.isHidden ? (
                                    <>
                                      <EyeOff className="w-3 h-3" />
                                      Bị ẩn
                                    </>
                                  ) : (
                                    <>
                                      <CheckCircle2 className="w-3 h-3" />
                                      Hoạt động
                                    </>
                                  )}
                                </span>
                              </td>

                              {/* Thao tác: Chỉnh sửa và nút Ẩn/Hiện (thay thế nút xóa) */}
                              <td className="py-3.5 px-4 w-24 whitespace-nowrap text-right">
                                <div className="flex items-center justify-end gap-1.5">
                                  <button
                                    onClick={() =>
                                      setIngredientModal({
                                        isOpen: true,
                                        isEdit: true,
                                        data: {
                                          id: ing.id,
                                          name: ing.name,
                                          category: ing.category || 'Greens',
                                          standardUnit: ing.standardUnit,
                                          isAllergenCommon: Boolean(ing.isAllergenCommon),
                                        },
                                      })
                                    }
                                    className="p-1.5 text-[#64748B] hover:text-[#1E3A8A] rounded-lg border border-[#E2E8F0] hover:bg-[#F8FAFC] transition-colors"
                                    title="Chỉnh sửa nguyên liệu"
                                  >
                                    <Edit2 className="w-3.5 h-3.5" />
                                  </button>

                                  <button
                                    onClick={() => handleToggleIngredientStatus(ing)}
                                    className={`p-1.5 rounded-lg border transition-colors ${
                                      ing.isHidden
                                        ? 'border-[#A7F3D0] text-[#059669] hover:bg-[#ECFDF5]'
                                        : 'border-[#FECACA] text-[#DC2626] hover:bg-[#FEF2F2]'
                                    }`}
                                    title={ing.isHidden ? 'Hiển thị lại nguyên liệu này' : 'Ẩn nguyên liệu này'}
                                  >
                                    {ing.isHidden ? (
                                      <Eye className="w-3.5 h-3.5" />
                                    ) : (
                                      <EyeOff className="w-3.5 h-3.5" />
                                    )}
                                  </button>
                                </div>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>

                    {filteredIngredients.length === 0 && (
                      <div className="p-12 text-center text-[#64748B] text-xs">
                        Không tìm thấy nguyên liệu nào khớp với bộ lọc.
                      </div>
                    )}

                    {/* Thanh chuyển trang nằm cố định ở cuối giữa danh sách (chỉ hiện khi có từ 2 trang trở lên) */}
                    {totalStandardIngredientPages > 1 && (
                      <div className="py-3.5 px-4 border-t border-[#E2E8F0] bg-[#FAFBFD] flex flex-col sm:flex-row items-center justify-center gap-3 select-none">
                        <div className="flex items-center gap-1.5">
                          {/* Nút quay về đầu danh sách << */}
                          <button
                            onClick={() => setStandardIngredientCurrentPage(1)}
                            disabled={validStandardIngredientPage === 1}
                            className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                            title="Về trang đầu tiên"
                          >
                            <ChevronsLeft className="w-4 h-4" />
                          </button>

                          {/* Nút quay về trang trước < */}
                          <button
                            onClick={() => setStandardIngredientCurrentPage((p) => Math.max(1, p - 1))}
                            disabled={validStandardIngredientPage === 1}
                            className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                            title="Trang trước"
                          >
                            <ChevronLeft className="w-4 h-4" />
                          </button>

                          {/* Các nút số trang */}
                          <div className="flex items-center gap-1 mx-1">
                            {Array.from({ length: totalStandardIngredientPages }, (_, i) => i + 1)
                              .filter((p) => {
                                if (totalStandardIngredientPages <= 7) return true;
                                if (p === 1 || p === totalStandardIngredientPages) return true;
                                return Math.abs(p - validStandardIngredientPage) <= 1;
                              })
                              .map((p, idx, arr) => {
                                const prev = arr[idx - 1];
                                return (
                                  <div key={p} className="flex items-center">
                                    {prev && p - prev > 1 && (
                                      <span className="px-1 text-[#94A3B8] font-bold">...</span>
                                    )}
                                    <button
                                      onClick={() => setStandardIngredientCurrentPage(p)}
                                      className={`min-w-[30px] h-7 px-2 text-xs font-bold rounded-lg transition-colors ${
                                        validStandardIngredientPage === p
                                          ? 'bg-[#1E3A8A] text-white shadow-sm'
                                          : 'bg-white border border-[#E2E8F0] text-[#64748B] hover:bg-[#F8FAFC]'
                                      }`}
                                    >
                                      {p}
                                    </button>
                                  </div>
                                );
                              })}
                          </div>

                          {/* Nút tiến tới trang tiếp theo > */}
                          <button
                            onClick={() => setStandardIngredientCurrentPage((p) => Math.min(totalStandardIngredientPages, p + 1))}
                            disabled={validStandardIngredientPage === totalStandardIngredientPages}
                            className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                            title="Trang tiếp theo"
                          >
                            <ChevronRight className="w-4 h-4" />
                          </button>

                          {/* Nút tới cuối danh sách >> */}
                          <button
                            onClick={() => setStandardIngredientCurrentPage(totalStandardIngredientPages)}
                            disabled={validStandardIngredientPage === totalStandardIngredientPages}
                            className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                            title="Tới trang cuối cùng"
                          >
                            <ChevronsRight className="w-4 h-4" />
                          </button>
                        </div>

                        <span className="text-[11px] text-[#64748B] font-medium sm:ml-4">
                          Trang {validStandardIngredientPage} / {totalStandardIngredientPages} ({filteredIngredients.length} nguyên liệu)
                        </span>
                      </div>
                    )}
                  </div>
                </div>
              )}

              {/* ---------- SUB-TAB 3: DANH MỤC MÓN ĂN ---------- */}
              {masterSubTab === 'categories' && (
                <div className="space-y-4">
                  <div className="bg-white rounded-xl border border-[#E2E8F0] p-4 shadow-sm flex items-center justify-between gap-4">
                    <div className="relative w-80">
                      <Search className="w-4 h-4 text-[#94A3B8] absolute left-3 top-2.5" />
                      <input
                        type="text"
                        placeholder="Tìm danh mục món ăn..."
                        value={categorySearch}
                        onChange={(e) => setCategorySearch(e.target.value)}
                        className="w-full text-xs pl-9 pr-3 py-2 border border-[#E2E8F0] rounded-lg focus:outline-none focus:ring-1 focus:ring-[#1E3A8A]"
                      />
                    </div>

                    <button
                      onClick={() =>
                        setCategoryModal({
                          isOpen: true,
                          isEdit: false,
                          data: { name: '', slug: '', iconUrl: '' },
                        })
                      }
                      className="flex items-center gap-2 px-3.5 py-2 bg-[#1E3A8A] hover:bg-[#1E40AF] text-white text-xs font-bold rounded-lg transition-colors shadow-sm"
                    >
                      <Plus className="w-4 h-4" />
                      <span>Thêm danh mục</span>
                    </button>
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                    {filteredCategories.map((c) => (
                      <div
                        key={c.id}
                        className={`rounded-xl border p-4 shadow-sm flex items-center justify-between transition-all ${
                          c.isHidden
                            ? 'bg-[#F8FAFC] border-[#E2E8F0] opacity-80'
                            : 'bg-white border-[#E2E8F0]'
                        }`}
                      >
                        <div className="flex items-center gap-3">
                          {c.iconUrl ? (
                            <img src={c.iconUrl} alt={c.name} className="w-10 h-10 rounded-full object-cover border" />
                          ) : (
                            <div className="w-10 h-10 rounded-full bg-[#1E3A8A] text-white flex items-center justify-center font-bold">
                              {c.name.charAt(0)}
                            </div>
                          )}
                          <div>
                            <div className="font-bold text-sm text-[#0A192F] flex items-center gap-2">
                              <span>{c.name}</span>
                              {c.isHidden && (
                                <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#FEF2F2] text-[#DC2626] border border-[#FECACA]">
                                  Đã ẩn
                                </span>
                              )}
                            </div>
                            <div className="text-xs font-mono text-[#64748B]">/{c.slug}</div>
                          </div>
                        </div>

                        <div className="flex items-center gap-1">
                          <button
                            onClick={() =>
                              setCategoryModal({
                                isOpen: true,
                                isEdit: true,
                                data: { id: c.id, name: c.name, slug: c.slug, iconUrl: c.iconUrl || '' },
                              })
                            }
                            className="p-1.5 text-[#64748B] hover:text-[#1E3A8A] rounded hover:bg-[#F8FAFC]"
                            title="Chỉnh sửa danh mục"
                          >
                            <Edit2 className="w-4 h-4" />
                          </button>
                          <button
                            onClick={() => handleToggleCategoryStatus(c)}
                            className={`p-1.5 rounded transition-colors ${
                              c.isHidden
                                ? 'text-[#059669] hover:bg-[#ECFDF5]'
                                : 'text-[#64748B] hover:text-[#DC2626] hover:bg-[#FEF2F2]'
                            }`}
                            title={c.isHidden ? 'Hiển thị lại danh mục' : 'Ẩn danh mục'}
                          >
                            {c.isHidden ? (
                              <Eye className="w-4 h-4" />
                            ) : (
                              <EyeOff className="w-4 h-4" />
                            )}
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* ---------- SUB-TAB 4: CHẾ ĐỘ ĂN KIÊNG ---------- */}
              {masterSubTab === 'dietary-regimes' && (
                <div className="space-y-4">
                  <div className="bg-white rounded-xl border border-[#E2E8F0] p-4 shadow-sm flex items-center justify-between gap-4">
                    <div className="relative w-80">
                      <Search className="w-4 h-4 text-[#94A3B8] absolute left-3 top-2.5" />
                      <input
                        type="text"
                        placeholder="Tìm chế độ ăn..."
                        value={dietarySearch}
                        onChange={(e) => setDietarySearch(e.target.value)}
                        className="w-full text-xs pl-9 pr-3 py-2 border border-[#E2E8F0] rounded-lg focus:outline-none focus:ring-1 focus:ring-[#1E3A8A]"
                      />
                    </div>

                    <button
                      onClick={() =>
                        setDietaryModal({
                          isOpen: true,
                          isEdit: false,
                          data: { name: '', slug: '', description: '' },
                        })
                      }
                      className="flex items-center gap-2 px-3.5 py-2 bg-[#1E3A8A] hover:bg-[#1E40AF] text-white text-xs font-bold rounded-lg transition-colors shadow-sm"
                    >
                      <Plus className="w-4 h-4" />
                      <span>Thêm chế độ ăn</span>
                    </button>
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                    {filteredDietary.map((d) => (
                      <div
                        key={d.id}
                        className={`rounded-xl border p-5 shadow-sm flex flex-col justify-between transition-all ${
                          d.isHidden
                            ? 'bg-[#F8FAFC] border-[#E2E8F0] opacity-80'
                            : 'bg-white border-[#E2E8F0]'
                        }`}
                      >
                        <div>
                          <div className="flex items-center justify-between gap-2">
                            <span className="font-bold text-sm text-[#0A192F] flex items-center gap-2">
                              {d.name}
                              {d.isHidden && (
                                <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#FEF2F2] text-[#DC2626] border border-[#FECACA]">
                                  Đã ẩn
                                </span>
                              )}
                            </span>
                            <span className="text-[11px] font-mono text-[#64748B] bg-[#F1F5F9] px-2 py-0.5 rounded shrink-0">
                              /{d.slug}
                            </span>
                          </div>
                          <p className="text-xs text-[#64748B] mt-2 line-clamp-3">
                            {d.description || 'Chưa có mô tả chi tiết cho chế độ ăn này.'}
                          </p>
                        </div>

                        <div className="flex items-center justify-end gap-2 pt-3 mt-4 border-t border-[#F1F5F9]">
                          <button
                            onClick={() =>
                              setDietaryModal({
                                isOpen: true,
                                isEdit: true,
                                data: { id: d.id, name: d.name, slug: d.slug, description: d.description || '' },
                              })
                            }
                            className="p-1.5 text-[#64748B] hover:text-[#1E3A8A] rounded hover:bg-[#F8FAFC] transition-colors"
                            title="Chỉnh sửa chế độ ăn"
                          >
                            <Edit2 className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={() => handleToggleDietaryStatus(d)}
                            className={`p-1.5 rounded transition-colors ${
                              d.isHidden
                                ? 'text-[#059669] hover:bg-[#ECFDF5]'
                                : 'text-[#64748B] hover:text-[#DC2626] hover:bg-[#FEF2F2]'
                            }`}
                            title={d.isHidden ? 'Hiển thị lại chế độ ăn' : 'Ẩn chế độ ăn'}
                          >
                            {d.isHidden ? (
                              <Eye className="w-3.5 h-3.5" />
                            ) : (
                              <EyeOff className="w-3.5 h-3.5" />
                            )}
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}

          {/* ================= TAB: DUYỆT NGUYÊN LIỆU NGƯỜI DÙNG THÊM ================= */}
          {activeTab === 'unverified-ingredients' && (
            <div className="space-y-6">
              <section className="bg-white rounded-xl border border-[#E2E8F0] p-6 shadow-sm">
                <h2 className="text-base font-bold text-[#0A192F]">
                  Nguyên liệu do người dùng đóng góp ({unverifiedIngredients.length})
                </h2>
                <p className="text-xs text-[#64748B] mt-1">
                  Kiểm tra tính hợp lệ và thêm vào từ điển chuẩn để tất cả người dùng khác cùng sử dụng.
                </p>
              </section>

              <div className="bg-white rounded-xl border border-[#E2E8F0] shadow-sm overflow-hidden">
                <table className="w-full text-left text-xs">
                  <thead className="bg-[#F8FAFC] border-b border-[#E2E8F0] text-[#64748B] font-mono uppercase tracking-wider text-[11px]">
                    <tr>
                      <th className="py-3 px-4">Tên nguyên liệu</th>
                      <th className="py-3 px-4">Phân nhóm</th>
                      <th className="py-3 px-4">Đơn vị chuẩn</th>
                      <th className="py-3 px-4">Cảnh báo dị ứng</th>
                      <th className="py-3 px-4 text-right">Thao tác duyệt</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E2E8F0]">
                    {paginatedIngredients.map((item) => (
                      <tr key={item.id} className="hover:bg-[#F8FAFC]">
                        <td className="py-3.5 px-4 font-bold text-[#0A192F]">{item.name}</td>
                        <td className="py-3.5 px-4 text-[#64748B]">
                          {CATEGORY_NAMES_VI[item.category || 'Other'] || item.category}
                        </td>
                        <td className="py-3.5 px-4 font-mono text-[#64748B]">{item.standardUnit}</td>
                        <td className="py-3.5 px-4">
                          {item.isAllergenCommon ? (
                            <span className="px-2 py-0.5 rounded bg-[#FEF2F2] text-[#DC2626] font-bold text-[10px] border border-[#FECACA]">
                              Dễ gây dị ứng
                            </span>
                          ) : (
                            <span className="text-[#94A3B8]">An toàn</span>
                          )}
                        </td>
                        <td className="py-3.5 px-4 text-right">
                          <div className="flex items-center justify-end gap-2">
                            <button
                              onClick={() => setModalAction({ type: 'approve', item })}
                              className="px-3 py-1.5 bg-[#059669] hover:bg-[#047857] text-white rounded-lg font-bold text-xs flex items-center gap-1 shadow-sm"
                            >
                              <Check className="w-3.5 h-3.5" />
                              <span>Duyệt chuẩn</span>
                            </button>
                            <button
                              onClick={() => setModalAction({ type: 'reject', item })}
                              className="px-3 py-1.5 bg-[#F1F5F9] hover:bg-[#E2E8F0] text-[#64748B] rounded-lg font-bold text-xs flex items-center gap-1"
                            >
                              <X className="w-3.5 h-3.5" />
                              <span>Bỏ qua</span>
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>

                {unverifiedIngredients.length === 0 && (
                  <div className="p-12 text-center text-xs text-[#64748B]">
                    Hiện không có nguyên liệu nào đang chờ duyệt.
                  </div>
                )}

                {/* Phân trang duyệt nguyên liệu (15 nguyên liệu / trang, chỉ hiện khi có từ 2 trang trở lên) */}
                {totalPages > 1 && (
                  <div className="py-3.5 px-4 border-t border-[#E2E8F0] bg-[#FAFBFD] flex flex-col sm:flex-row items-center justify-center gap-3 select-none">
                    <div className="flex items-center gap-1.5">
                      {/* Nút quay về đầu danh sách << */}
                      <button
                        onClick={() => setCurrentPage(1)}
                        disabled={validCurrentPage === 1}
                        className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        title="Về trang đầu tiên"
                      >
                        <ChevronsLeft className="w-4 h-4" />
                      </button>

                      {/* Nút quay về trang trước < */}
                      <button
                        onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
                        disabled={validCurrentPage === 1}
                        className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        title="Trang trước"
                      >
                        <ChevronLeft className="w-4 h-4" />
                      </button>

                      {/* Các nút số trang */}
                      <div className="flex items-center gap-1 mx-1">
                        {Array.from({ length: totalPages }, (_, i) => i + 1)
                          .filter((p) => {
                            if (totalPages <= 7) return true;
                            if (p === 1 || p === totalPages) return true;
                            return Math.abs(p - validCurrentPage) <= 1;
                          })
                          .map((p, idx, arr) => {
                            const prev = arr[idx - 1];
                            return (
                              <div key={p} className="flex items-center">
                                {prev && p - prev > 1 && (
                                  <span className="px-1 text-[#94A3B8] font-bold">...</span>
                                )}
                                <button
                                  onClick={() => setCurrentPage(p)}
                                  className={`min-w-[30px] h-7 px-2 text-xs font-bold rounded-lg transition-colors ${
                                    validCurrentPage === p
                                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                                      : 'bg-white border border-[#E2E8F0] text-[#64748B] hover:bg-[#F8FAFC]'
                                  }`}
                                >
                                  {p}
                                </button>
                              </div>
                            );
                          })}
                      </div>

                      {/* Nút tiến tới trang tiếp theo > */}
                      <button
                        onClick={() => setCurrentPage((p) => Math.min(totalPages, p + 1))}
                        disabled={validCurrentPage === totalPages}
                        className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        title="Trang tiếp theo"
                      >
                        <ChevronRight className="w-4 h-4" />
                      </button>

                      {/* Nút tới cuối danh sách >> */}
                      <button
                        onClick={() => setCurrentPage(totalPages)}
                        disabled={validCurrentPage === totalPages}
                        className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        title="Tới trang cuối cùng"
                      >
                        <ChevronsRight className="w-4 h-4" />
                      </button>
                    </div>

                    <span className="text-[11px] text-[#64748B] font-medium sm:ml-4">
                      Trang {validCurrentPage} / {totalPages} ({totalItems} nguyên liệu)
                    </span>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* ================= TAB: BÁO CÁO VI PHẠM (2 TAB: CHỜ XỬ LÝ & ĐÃ GIẢI QUYẾT) ================= */}
          {activeTab === 'reports' && (
            <div className="space-y-6">
              {/* Header & Filter */}
              <section className="bg-white rounded-xl border border-[#E2E8F0] p-6 shadow-sm">
                <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                  <div>
                    <h2 className="text-base font-bold text-[#0A192F] flex items-center gap-2">
                      <ShieldAlert className="w-5 h-5 text-[#DC2626]" />
                      Báo cáo nội dung vi phạm ({reports.length})
                    </h2>
                    <p className="text-xs text-[#64748B] mt-1">
                      Xử lý các bài đăng công thức hoặc bình luận không phù hợp do người dùng báo cáo.
                    </p>
                  </div>

                  {/* Filter tabs: Chỉ còn 2 tab Chờ xử lý & Đã giải quyết */}
                  <div className="flex items-center gap-1 bg-[#F1F5F9] p-1 rounded-xl text-xs font-medium">
                    <button
                      onClick={() => {
                        setReportFilter('PENDING');
                        setReportCurrentPage(1);
                      }}
                      className={`px-4 py-2 rounded-lg transition-all ${
                        reportFilter === 'PENDING'
                          ? 'bg-white text-[#0A192F] shadow-sm font-bold'
                          : 'text-[#64748B] hover:text-[#0A192F]'
                      }`}
                    >
                      Chờ xử lý ({reports.filter((r) => r.status === 'PENDING').length})
                    </button>
                    <button
                      onClick={() => {
                        setReportFilter('RESOLVED');
                        setReportCurrentPage(1);
                      }}
                      className={`px-4 py-2 rounded-lg transition-all ${
                        reportFilter === 'RESOLVED'
                          ? 'bg-white text-[#0A192F] shadow-sm font-bold'
                          : 'text-[#64748B] hover:text-[#0A192F]'
                      }`}
                    >
                      Đã giải quyết ({reports.filter((r) => r.status !== 'PENDING').length})
                    </button>
                  </div>
                </div>
              </section>

              {/* Danh sách báo cáo (10 báo cáo / trang) */}
              <div className="space-y-4">
                {paginatedReports.map((rep) => (
                    <div
                      key={rep.id}
                      className="bg-white rounded-xl border border-[#E2E8F0] p-6 shadow-sm flex flex-col md:flex-row gap-6 justify-between items-start"
                    >
                      <div className="space-y-4 flex-1">
                        <div className="flex items-center gap-2">
                          <span
                            className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold uppercase tracking-wider ${
                              rep.type === 'RECIPE'
                                ? 'bg-[#EFF6FF] text-[#1E40AF] border border-[#BFDBFE]'
                                : 'bg-[#FDF4FF] text-[#86198F] border border-[#F5D0FE]'
                            }`}
                          >
                            {rep.type === 'RECIPE' ? 'Công thức' : 'Bình luận'}
                          </span>

                          <span
                            className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold ${
                              rep.status === 'PENDING'
                                ? 'bg-[#FEF2F2] text-[#DC2626] border border-[#FECACA]'
                                : rep.status === 'RESOLVED'
                                ? 'bg-[#ECFDF5] text-[#059669] border border-[#A7F3D0]'
                                : 'bg-[#F8FAFC] text-[#64748B] border border-[#E2E8F0]'
                            }`}
                          >
                            {rep.status === 'PENDING' && 'Chờ xử lý'}
                            {rep.status === 'RESOLVED' && 'Đã giải quyết'}
                            {rep.status === 'DISMISSED' && 'Đã bác bỏ'}
                          </span>

                          <span className="text-[11px] text-[#94A3B8] font-mono">
                            {new Date(rep.createdAt).toLocaleString('vi-VN')}
                          </span>
                        </div>

                        {/* Lý do và mô tả */}
                        <div className="bg-[#FEF2F2] border border-[#FEE2E2] rounded-lg p-3 text-xs space-y-1">
                          <div className="font-bold text-[#991B1B]">
                            Lý do:{' '}
                            <span className="font-medium text-[#B91C1C]">
                              {({
                                INAPPROPRIATE_CONTENT: 'Nội dung không phù hợp',
                                SPAM: 'Spam / Quảng cáo',
                                HARASSMENT: 'Quấy rối / Ngôn từ xúc phạm',
                                FALSE_INFORMATION: 'Thông tin sai lệch',
                                COPYRIGHT: 'Vi phạm bản quyền',
                                OTHER: 'Lý do khác',
                              } as Record<string, string>)[rep.reason] || rep.reason}
                            </span>
                          </div>
                          {rep.details && (
                            <div className="text-[#7F1D1D]">
                              Chi tiết: <span className="italic font-normal">"{rep.details}"</span>
                            </div>
                          )}
                          <div className="text-[11px] text-[#991B1B]/80 pt-1">
                            Người báo cáo: {rep.reporter.fullName} ({rep.reporter.email})
                          </div>
                        </div>

                        {/* Preview nội dung bị báo cáo */}
                        <div className="border border-[#E2E8F0] rounded-lg p-4 bg-[#F8FAFC] text-xs">
                          <div className="font-bold text-[#0A192F] mb-2 uppercase tracking-wide text-[11px]">
                            Nội dung bị báo cáo:
                          </div>

                          {rep.type === 'RECIPE' && rep.recipe && (
                            <div className="flex gap-3 items-center">
                              {rep.recipe.thumbnailUrl && (
                                <img
                                  src={rep.recipe.thumbnailUrl}
                                  alt={rep.recipe.title}
                                  className="w-14 h-14 rounded-lg object-cover border"
                                />
                              )}
                              <div>
                                <div className="font-bold text-sm text-[#0A192F]">{rep.recipe.title}</div>
                                <div className="text-[#64748B]">Tác giả: {rep.recipe.author.fullName}</div>
                                <div className="text-[11px] font-mono text-[#64748B]">
                                  Trạng thái hiện tại: {rep.recipe.status}
                                </div>
                              </div>
                            </div>
                          )}

                          {rep.type === 'COMMENT' && rep.comment && (
                            <div className="flex gap-3 items-start">
                              {Array.isArray(rep.comment.imageUrls) && rep.comment.imageUrls.length > 0 && (
                                <div className="flex items-center gap-1.5 shrink-0">
                                  {rep.comment.imageUrls.slice(0, 3).map((url, idx) => (
                                    <a
                                      key={`${rep.comment!.id}-img-${idx}`}
                                      href={url}
                                      target="_blank"
                                      rel="noopener noreferrer"
                                      title="Xem ảnh gốc"
                                    >
                                      <img
                                        src={url}
                                        alt={`Ảnh bình luận ${idx + 1}`}
                                        className="w-16 h-16 rounded-lg object-cover border border-[#E2E8F0] hover:opacity-90 transition-opacity"
                                      />
                                    </a>
                                  ))}
                                </div>
                              )}
                              <div className="space-y-1">
                                <div className="font-semibold text-[#0A192F]">
                                  Nội dung: <span className="font-normal italic">"{rep.comment.content || '(Chỉ gửi ảnh đính kèm)'}"</span>
                                </div>
                                <div className="text-[#64748B]">Người gửi: {rep.comment.user.fullName}</div>
                              </div>
                            </div>
                          )}
                        </div>
                      </div>

                      {/* Nút hành động hoặc Thẻ tóm tắt kết quả giải quyết */}
                      {rep.status === 'PENDING' ? (
                        <div className="flex flex-col gap-2 w-full md:w-48 shrink-0">
                          {rep.type === 'RECIPE' && (
                            <button
                              onClick={() => handleResolveReport(rep.id, 'RESOLVED', 'HIDE_RECIPE', 'Đã ẩn công thức vi phạm')}
                              className="w-full flex items-center justify-center gap-2 px-3 py-2.5 bg-[#DC2626] hover:bg-[#B91C1C] text-white text-xs font-bold rounded-xl transition-colors shadow-sm"
                            >
                              <EyeOff className="w-4 h-4" />
                              <span>Ẩn công thức</span>
                            </button>
                          )}

                          {rep.type === 'COMMENT' && (
                            <button
                              onClick={() => handleResolveReport(rep.id, 'RESOLVED', 'DELETE_COMMENT', 'Đã xóa bình luận vi phạm')}
                              className="w-full flex items-center justify-center gap-2 px-3 py-2.5 bg-[#DC2626] hover:bg-[#B91C1C] text-white text-xs font-bold rounded-xl transition-colors shadow-sm"
                            >
                              <Trash2 className="w-4 h-4" />
                              <span>Xóa bình luận</span>
                            </button>
                          )}

                          <button
                            onClick={() => handleResolveReport(rep.id, 'DISMISSED', 'NONE', 'Báo cáo không có căn cứ vi phạm')}
                            className="w-full flex items-center justify-center gap-2 px-3 py-2.5 bg-[#F1F5F9] hover:bg-[#E2E8F0] text-[#475569] text-xs font-semibold rounded-xl transition-colors"
                          >
                            <X className="w-4 h-4" />
                            <span>Bác bỏ / Bỏ qua</span>
                          </button>
                        </div>
                      ) : (
                        <div className="w-full md:w-52 shrink-0 p-3.5 bg-[#F8FAFC] border border-[#E2E8F0] rounded-xl text-xs space-y-2">
                          <div className="text-[10px] font-bold uppercase tracking-wider text-[#64748B]">
                            Kết quả xử lý:
                          </div>
                          <div className="flex items-start gap-2">
                            {rep.status === 'DISMISSED' ? (
                              <Check className="w-4 h-4 text-[#64748B] shrink-0 mt-0.5" />
                            ) : (
                              <CheckCircle2 className="w-4 h-4 text-[#16A34A] shrink-0 mt-0.5" />
                            )}
                            <div>
                              <div className="font-bold text-[#0A192F]">
                                {rep.status === 'DISMISSED'
                                  ? 'Đã bác bỏ'
                                  : rep.type === 'RECIPE'
                                  ? 'Đã ẩn công thức'
                                  : 'Đã xóa bình luận'}
                              </div>
                              <div className="text-[11px] text-[#64748B] mt-0.5">
                                {rep.adminNote || 'Đã hoàn tất xử lý'}
                              </div>
                            </div>
                          </div>
                        </div>
                      )}
                    </div>
                  ))}

                {filteredReports.length === 0 && (
                  <div className="bg-white rounded-xl border border-[#E2E8F0] p-12 text-center text-sm text-[#64748B]">
                    {reportFilter === 'PENDING'
                      ? 'Tuyệt vời! Hiện không còn báo cáo vi phạm nào đang chờ xử lý.'
                      : 'Chưa có báo cáo nào ở mục đã giải quyết.'}
                  </div>
                )}

                {/* Thanh chuyển trang Báo cáo vi phạm (10 báo cáo / trang, chỉ hiện khi có từ 2 trang trở lên) */}
                {totalReportPages > 1 && (
                  <div className="py-3.5 px-4 border border-[#E2E8F0] bg-white rounded-xl shadow-sm flex flex-col sm:flex-row items-center justify-center gap-3 select-none">
                    <div className="flex items-center gap-1.5">
                      {/* Nút quay về đầu danh sách << */}
                      <button
                        onClick={() => setReportCurrentPage(1)}
                        disabled={validReportPage === 1}
                        className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        title="Về trang đầu tiên"
                      >
                        <ChevronsLeft className="w-4 h-4" />
                      </button>

                      {/* Nút quay về trang trước < */}
                      <button
                        onClick={() => setReportCurrentPage((p) => Math.max(1, p - 1))}
                        disabled={validReportPage === 1}
                        className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        title="Trang trước"
                      >
                        <ChevronLeft className="w-4 h-4" />
                      </button>

                      {/* Các nút số trang */}
                      <div className="flex items-center gap-1 mx-1">
                        {Array.from({ length: totalReportPages }, (_, i) => i + 1)
                          .filter((p) => {
                            if (totalReportPages <= 7) return true;
                            if (p === 1 || p === totalReportPages) return true;
                            return Math.abs(p - validReportPage) <= 1;
                          })
                          .map((p, idx, arr) => {
                            const prev = arr[idx - 1];
                            return (
                              <div key={p} className="flex items-center">
                                {prev && p - prev > 1 && (
                                  <span className="px-1 text-[#94A3B8] font-bold">...</span>
                                )}
                                <button
                                  onClick={() => setReportCurrentPage(p)}
                                  className={`min-w-[30px] h-7 px-2 text-xs font-bold rounded-lg transition-colors ${
                                    validReportPage === p
                                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                                      : 'bg-white border border-[#E2E8F0] text-[#64748B] hover:bg-[#F8FAFC]'
                                  }`}
                                >
                                  {p}
                                </button>
                              </div>
                            );
                          })}
                      </div>

                      {/* Nút tiến tới trang tiếp theo > */}
                      <button
                        onClick={() => setReportCurrentPage((p) => Math.min(totalReportPages, p + 1))}
                        disabled={validReportPage === totalReportPages}
                        className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        title="Trang tiếp theo"
                      >
                        <ChevronRight className="w-4 h-4" />
                      </button>

                      {/* Nút tới cuối danh sách >> */}
                      <button
                        onClick={() => setReportCurrentPage(totalReportPages)}
                        disabled={validReportPage === totalReportPages}
                        className="p-1.5 rounded-lg border border-[#E2E8F0] bg-white text-[#64748B] hover:text-[#0A192F] hover:bg-[#F8FAFC] disabled:opacity-30 disabled:cursor-not-allowed transition-colors"
                        title="Tới trang cuối cùng"
                      >
                        <ChevronsRight className="w-4 h-4" />
                      </button>
                    </div>

                    <span className="text-[11px] text-[#64748B] font-medium sm:ml-4">
                      Trang {validReportPage} / {totalReportPages} ({filteredReports.length} báo cáo)
                    </span>
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </main>

      {/* ================= MODAL: THÊM CÔNG THỨC MỚI (WIZARD 3 BƯỚC) ================= */}
      {recipeModal.isOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in">
          <div className="bg-white rounded-2xl max-w-2xl w-full border border-[#E2E8F0] shadow-2xl flex flex-col max-h-[90vh] overflow-hidden">
            {/* Modal Header */}
            <div className="p-5 border-b border-[#E2E8F0] bg-[#F8FAFC]">
              <div className="flex items-center justify-between mb-4">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-xl bg-[#1E3A8A] text-white flex items-center justify-center shadow-sm">
                    <Utensils className="w-5 h-5" />
                  </div>
                  <div>
                    <h3 className="font-bold text-base text-[#0A192F]">Thêm công thức món ăn mới</h3>
                    <p className="text-xs text-[#64748B]">
                      {recipeModalStep === 1 && 'Bước 1: Thông tin cơ bản & Tải ảnh đại diện'}
                      {recipeModalStep === 2 && 'Bước 2: Nguyên liệu công thức & Ghi chú sơ chế'}
                      {recipeModalStep === 3 && 'Bước 3: Hướng dẫn chi tiết từng bước & Hẹn giờ'}
                    </p>
                  </div>
                </div>
                <button
                  onClick={() => setRecipeModal((prev) => ({ ...prev, isOpen: false }))}
                  className="p-1 rounded-lg text-[#94A3B8] hover:text-[#0A192F] hover:bg-[#E2E8F0] transition-colors"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>

              {/* Steps Progress Indicator */}
              <div className="grid grid-cols-3 gap-2">
                <button
                  onClick={() => setRecipeModalStep(1)}
                  className={`flex items-center justify-center gap-2 py-2 px-3 rounded-lg text-xs font-bold transition-all ${
                    recipeModalStep === 1
                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                      : 'bg-white text-[#64748B] border border-[#E2E8F0] hover:bg-[#F1F5F9]'
                  }`}
                >
                  <span className="w-4 h-4 rounded-full bg-white/20 flex items-center justify-center text-[10px]">1</span>
                  <span>Thông tin & Ảnh</span>
                </button>

                <button
                  onClick={() => {
                    if (!recipeModal.data.title.trim()) {
                      alert('Vui lòng nhập tên công thức trước.');
                      return;
                    }
                    setRecipeModalStep(2);
                  }}
                  className={`flex items-center justify-center gap-2 py-2 px-3 rounded-lg text-xs font-bold transition-all ${
                    recipeModalStep === 2
                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                      : 'bg-white text-[#64748B] border border-[#E2E8F0] hover:bg-[#F1F5F9]'
                  }`}
                >
                  <span className="w-4 h-4 rounded-full bg-white/20 flex items-center justify-center text-[10px]">2</span>
                  <span>Nguyên liệu ({recipeModal.data.ingredients.length})</span>
                </button>

                <button
                  onClick={() => {
                    if (!recipeModal.data.title.trim()) {
                      alert('Vui lòng nhập tên công thức trước.');
                      return;
                    }
                    setRecipeModalStep(3);
                  }}
                  className={`flex items-center justify-center gap-2 py-2 px-3 rounded-lg text-xs font-bold transition-all ${
                    recipeModalStep === 3
                      ? 'bg-[#1E3A8A] text-white shadow-sm'
                      : 'bg-white text-[#64748B] border border-[#E2E8F0] hover:bg-[#F1F5F9]'
                  }`}
                >
                  <span className="w-4 h-4 rounded-full bg-white/20 flex items-center justify-center text-[10px]">3</span>
                  <span>Các bước nấu ({recipeModal.data.steps.length})</span>
                </button>
              </div>
            </div>

            {/* Modal Body (Scrollable) */}
            <div className="p-6 overflow-y-auto space-y-4 text-xs flex-1">
              {/* ================= BƯỚC 1: THÔNG TIN CƠ BẢN & TẢI ẢNH ================= */}
              {recipeModalStep === 1 && (
                <div className="space-y-4 animate-in fade-in">
                  <div>
                    <label className="font-bold text-[#475569] block mb-1.5">
                      Tên món ăn / Tiêu đề công thức <span className="text-red-500">*</span>
                    </label>
                    <input
                      type="text"
                      value={recipeModal.data.title}
                      onChange={(e) =>
                        setRecipeModal((prev) => ({
                          ...prev,
                          data: { ...prev.data, title: e.target.value },
                        }))
                      }
                      placeholder="Ví dụ: Bò né sốt bơ tỏi, Salad ức gà áp chảo sốt mè..."
                      className="w-full px-3.5 py-2.5 text-xs border border-[#CBD5E1] rounded-xl focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A] outline-none font-medium"
                    />
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                      <label className="font-bold text-[#475569] block mb-1.5">
                        Danh mục món ăn <span className="text-red-500">*</span>
                      </label>
                      <select
                        value={recipeModal.data.categoryId}
                        onChange={(e) =>
                          setRecipeModal((prev) => ({
                            ...prev,
                            data: { ...prev.data, categoryId: Number(e.target.value) },
                          }))
                        }
                        className="w-full px-3.5 py-2.5 text-xs border border-[#CBD5E1] rounded-xl focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A] outline-none bg-white"
                      >
                        {categories.map((c) => (
                          <option key={c.id} value={c.id}>
                            {c.name}
                          </option>
                        ))}
                      </select>
                    </div>

                    <div>
                      <label className="font-bold text-[#475569] block mb-1.5">Trạng thái công thức</label>
                      <select
                        value={recipeModal.data.status}
                        onChange={(e) =>
                          setRecipeModal((prev) => ({
                            ...prev,
                            data: {
                              ...prev.data,
                              status: e.target.value as 'PUBLISHED' | 'HIDDEN' | 'DRAFT',
                            },
                          }))
                        }
                        className="w-full px-3.5 py-2.5 text-xs border border-[#CBD5E1] rounded-xl focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A] outline-none bg-white"
                      >
                        <option value="PUBLISHED">Xuất bản ngay (Hiển thị cộng đồng)</option>
                        <option value="HIDDEN">Bị ẩn (Chỉ lưu trữ hệ thống)</option>
                        <option value="DRAFT">Bản nháp (Chưa công khai)</option>
                      </select>
                    </div>
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                      <label className="font-bold text-[#475569] block mb-1.5">
                        Thời gian nấu (phút) <span className="text-red-500">*</span>
                      </label>
                      <input
                        type="number"
                        min="1"
                        value={recipeModal.data.cookingTime}
                        onChange={(e) =>
                          setRecipeModal((prev) => ({
                            ...prev,
                            data: { ...prev.data, cookingTime: Number(e.target.value) },
                          }))
                        }
                        className="w-full px-3.5 py-2.5 text-xs border border-[#CBD5E1] rounded-xl focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A] outline-none font-mono"
                      />
                    </div>

                    <div>
                      <label className="font-bold text-[#475569] block mb-1.5">
                        Khẩu phần (người) <span className="text-red-500">*</span>
                      </label>
                      <input
                        type="number"
                        min="1"
                        value={recipeModal.data.servings}
                        onChange={(e) =>
                          setRecipeModal((prev) => ({
                            ...prev,
                            data: { ...prev.data, servings: Number(e.target.value) },
                          }))
                        }
                        className="w-full px-3.5 py-2.5 text-xs border border-[#CBD5E1] rounded-xl focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A] outline-none font-mono"
                      />
                    </div>
                  </div>

                  {/* KHU VỰC TẢI ẢNH ĐẠI DIỆN LÊN (UPLOAD IMAGE) */}
                  <div>
                    <label className="font-bold text-[#475569] block mb-1.5">
                      Ảnh đại diện món ăn (Tải tệp từ máy tính){' '}
                      {recipeModal.data.status === 'PUBLISHED' ? (
                        <span className="text-red-500">*</span>
                      ) : (
                        <span className="text-[#94A3B8] font-normal">(tùy chọn với Bản nháp)</span>
                      )}
                    </label>

                    {recipeModal.data.thumbnailUrl ? (
                      <div className="relative rounded-2xl border border-[#E2E8F0] overflow-hidden group bg-black/5">
                        <img
                          src={recipeModal.data.thumbnailUrl}
                          alt="Thumbnail preview"
                          className="w-full h-48 object-cover"
                        />
                        <div className="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-3">
                          <label className="cursor-pointer px-3.5 py-2 bg-white text-[#0A192F] font-bold text-xs rounded-xl shadow-lg hover:bg-[#F8FAFC] transition-colors flex items-center gap-2">
                            <UploadCloud className="w-4 h-4 text-[#1E3A8A]" />
                            <span>Đổi ảnh khác</span>
                            <input
                              type="file"
                              accept="image/*"
                              onChange={handleUploadThumbnail}
                              className="hidden"
                            />
                          </label>
                          <button
                            type="button"
                            onClick={() =>
                              setRecipeModal((prev) => ({
                                ...prev,
                                data: { ...prev.data, thumbnailUrl: '' },
                              }))
                            }
                            className="p-2 bg-[#FEF2F2] text-[#DC2626] font-bold text-xs rounded-xl shadow-lg hover:bg-white transition-colors"
                            title="Xóa ảnh này"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      </div>
                    ) : (
                      <label className="border-2 border-dashed border-[#CBD5E1] hover:border-[#1E3A8A] rounded-2xl p-6 flex flex-col items-center justify-center gap-3 cursor-pointer transition-colors bg-[#F8FAFC] hover:bg-[#EFF6FF]/40 text-center">
                        {isUploadingThumbnail ? (
                          <div className="flex flex-col items-center gap-2 py-4">
                            <RefreshCw className="w-7 h-7 text-[#1E3A8A] animate-spin" />
                            <span className="font-bold text-[#1E3A8A]">Đang kiểm duyệt và tải ảnh lên...</span>
                          </div>
                        ) : (
                          <>
                            <div className="w-12 h-12 rounded-full bg-[#EFF6FF] text-[#1E3A8A] flex items-center justify-center">
                              <UploadCloud className="w-6 h-6" />
                            </div>
                            <div>
                              <div className="font-bold text-[#0A192F] text-xs">
                                Nhấn để tải ảnh món ăn từ máy tính
                              </div>
                              <div className="text-[11px] text-[#64748B] mt-0.5">
                                Hỗ trợ JPG, PNG, WEBP, GIF (Tự động kiểm duyệt an toàn nội dung)
                              </div>
                            </div>
                            <span className="px-3 py-1 rounded-full bg-white border border-[#CBD5E1] text-[11px] font-semibold text-[#475569] shadow-sm">
                              Chọn tệp ảnh
                            </span>
                          </>
                        )}
                        <input
                          type="file"
                          accept="image/*"
                          onChange={handleUploadThumbnail}
                          disabled={isUploadingThumbnail}
                          className="hidden"
                        />
                      </label>
                    )}
                  </div>

                  <div>
                    <label className="font-bold text-[#475569] block mb-1.5">Mô tả tóm tắt món ăn</label>
                    <textarea
                      rows={2}
                      value={recipeModal.data.description}
                      onChange={(e) =>
                        setRecipeModal((prev) => ({
                          ...prev,
                          data: { ...prev.data, description: e.target.value },
                        }))
                      }
                      placeholder="Hương vị đặc trưng, độ đậm đà hoặc lý do món ăn này được yêu thích..."
                      className="w-full px-3.5 py-2.5 text-xs border border-[#CBD5E1] rounded-xl focus:ring-2 focus:ring-[#1E3A8A]/20 focus:border-[#1E3A8A] outline-none"
                    />
                  </div>

                  {/* Chế độ ăn kiêng liên quan */}
                  {dietaryRegimes.length > 0 && (
                    <div>
                      <label className="font-bold text-[#475569] block mb-1.5">
                        Gắn thẻ chế độ ăn kiêng (Tuỳ chọn)
                      </label>
                      <div className="flex flex-wrap gap-2">
                        {dietaryRegimes.map((d) => {
                          const isSelected = recipeModal.data.dietaryTagIds.includes(d.id);
                          return (
                            <button
                              key={d.id}
                              type="button"
                              onClick={() => {
                                setRecipeModal((prev) => ({
                                  ...prev,
                                  data: {
                                    ...prev.data,
                                    dietaryTagIds: isSelected
                                      ? prev.data.dietaryTagIds.filter((id) => id !== d.id)
                                      : [...prev.data.dietaryTagIds, d.id],
                                  },
                                }));
                              }}
                              className={`px-3 py-1.5 rounded-full text-xs font-semibold transition-all border ${
                                isSelected
                                  ? 'bg-[#1E3A8A] text-white border-[#1E3A8A] shadow-sm'
                                  : 'bg-[#F8FAFC] text-[#64748B] border-[#E2E8F0] hover:bg-[#F1F5F9]'
                              }`}
                            >
                              {isSelected ? `✓ ${d.name}` : `+ ${d.name}`}
                            </button>
                          );
                        })}
                      </div>
                    </div>
                  )}
                </div>
              )}

              {/* ================= BƯỚC 2: NGUYÊN LIỆU & GHI CHÚ ================= */}
              {recipeModalStep === 2 && (
                <div className="space-y-4 animate-in fade-in">
                  <div className="flex items-center justify-between pb-2 border-b border-[#E2E8F0]">
                    <div>
                      <h4 className="font-bold text-sm text-[#0A192F]">Định lượng nguyên liệu cho món ăn</h4>
                      <p className="text-[11px] text-[#64748B]">Chọn từ từ điển chuẩn và nhập ghi chú sơ chế cho từng món</p>
                    </div>
                    <button
                      type="button"
                      onClick={handleAddRecipeIngredient}
                      className="flex items-center gap-1.5 px-3 py-1.5 bg-[#1E3A8A] hover:bg-[#1E40AF] text-white font-bold text-xs rounded-lg transition-colors shadow-sm"
                    >
                      <Plus className="w-3.5 h-3.5" />
                      <span>Thêm nguyên liệu</span>
                    </button>
                  </div>

                  <div className="space-y-3">
                    {recipeModal.data.ingredients.map((item, idx) => {
                      const selectedIng = standardIngredients.find((i) => i.id === Number(item.ingredientId));
                      const unit = selectedIng?.standardUnit || 'đơn vị';

                      return (
                        <div
                          key={idx}
                          className="bg-[#F8FAFC] border border-[#E2E8F0] p-3 rounded-xl flex flex-col md:flex-row gap-3 items-center justify-between"
                        >
                          {/* Ô chọn nguyên liệu gõ chữ tìm kiếm trực tiếp, không icon emoji */}
                          <SearchableIngredientSelect
                            value={Number(item.ingredientId)}
                            ingredients={standardIngredients}
                            index={idx}
                            onChange={(newId) => {
                              setRecipeModal((prev) => {
                                const updated = [...prev.data.ingredients];
                                updated[idx] = { ...updated[idx], ingredientId: newId };
                                return { ...prev, data: { ...prev.data, ingredients: updated } };
                              });
                            }}
                          />

                          {/* Khối lượng / Số lượng */}
                          <div className="w-full md:w-32">
                            <label className="text-[10px] font-bold text-[#64748B] block mb-1">
                              Định lượng ({unit})
                            </label>
                            <div className="flex items-center gap-1">
                              <input
                                type="number"
                                min="0.1"
                                step="any"
                                value={item.quantity}
                                onChange={(e) => {
                                  const val = Number(e.target.value);
                                  setRecipeModal((prev) => {
                                    const updated = [...prev.data.ingredients];
                                    updated[idx] = { ...updated[idx], quantity: val };
                                    return { ...prev, data: { ...prev.data, ingredients: updated } };
                                  });
                                }}
                                className="w-full px-2.5 py-1.5 bg-white border border-[#CBD5E1] rounded-lg text-xs outline-none focus:ring-1 focus:ring-[#1E3A8A] font-mono"
                              />
                            </div>
                          </div>

                          {/* Ghi chú nguyên liệu */}
                          <div className="w-full md:flex-1">
                            <label className="text-[10px] font-bold text-[#64748B] block mb-1">
                              Ghi chú sơ chế (Tùy chọn)
                            </label>
                            <input
                              type="text"
                              value={item.note}
                              onChange={(e) => {
                                const noteVal = e.target.value;
                                setRecipeModal((prev) => {
                                  const updated = [...prev.data.ingredients];
                                  updated[idx] = { ...updated[idx], note: noteVal };
                                  return { ...prev, data: { ...prev.data, ingredients: updated } };
                                });
                              }}
                              placeholder="Ví dụ: Rửa sạch thái hạt lựu, ướp tiêu 15 phút..."
                              className="w-full px-2.5 py-1.5 bg-white border border-[#CBD5E1] rounded-lg text-xs outline-none focus:ring-1 focus:ring-[#1E3A8A]"
                            />
                          </div>

                          {/* Nút xóa nguyên liệu */}
                          <div className="self-end md:self-center pt-2 md:pt-4">
                            <button
                              type="button"
                              onClick={() => handleRemoveRecipeIngredient(idx)}
                              disabled={recipeModal.data.ingredients.length <= 1}
                              className="p-1.5 rounded-lg text-[#94A3B8] hover:text-[#DC2626] hover:bg-[#FEF2F2] transition-colors disabled:opacity-30 disabled:cursor-not-allowed"
                              title="Xóa nguyên liệu này"
                            >
                              <Trash2 className="w-4 h-4" />
                            </button>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </div>
              )}

              {/* ================= BƯỚC 3: CÁC BƯỚC NẤU & HẸN GIỜ ================= */}
              {recipeModalStep === 3 && (
                <div className="space-y-4 animate-in fade-in">
                  <div className="flex items-center justify-between pb-2 border-b border-[#E2E8F0]">
                    <div>
                      <h4 className="font-bold text-sm text-[#0A192F]">Các bước thực hiện & Hẹn giờ</h4>
                      <p className="text-[11px] text-[#64748B]">Mô tả từng bước nấu, thời gian hẹn giờ và tải ảnh minh họa</p>
                    </div>
                    <button
                      type="button"
                      onClick={handleAddRecipeStep}
                      className="flex items-center gap-1.5 px-3 py-1.5 bg-[#1E3A8A] hover:bg-[#1E40AF] text-white font-bold text-xs rounded-lg transition-colors shadow-sm"
                    >
                      <Plus className="w-3.5 h-3.5" />
                      <span>Thêm bước tiếp theo</span>
                    </button>
                  </div>

                  <div className="space-y-4">
                    {recipeModal.data.steps.map((st, idx) => (
                      <div
                        key={idx}
                        className="bg-[#F8FAFC] border border-[#E2E8F0] p-4 rounded-2xl space-y-3 relative group"
                      >
                        <div className="flex items-center justify-between">
                          <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-[#1E3A8A] text-white font-bold text-[11px]">
                            Bước {st.stepNumber}
                          </span>

                          <button
                            type="button"
                            onClick={() => handleRemoveRecipeStep(idx)}
                            disabled={recipeModal.data.steps.length <= 1}
                            className="text-[#94A3B8] hover:text-[#DC2626] p-1 rounded hover:bg-[#FEF2F2] transition-colors disabled:opacity-30 disabled:cursor-not-allowed"
                            title="Xóa bước này"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>

                        {/* Hướng dẫn chi tiết */}
                        <div>
                          <label className="text-[11px] font-bold text-[#475569] block mb-1">
                            Hướng dẫn thực hiện bước này <span className="text-red-500">*</span>
                          </label>
                          <textarea
                            rows={2}
                            value={st.instruction}
                            onChange={(e) => {
                              const text = e.target.value;
                              setRecipeModal((prev) => {
                                const updated = [...prev.data.steps];
                                updated[idx] = { ...updated[idx], instruction: text };
                                return { ...prev, data: { ...prev.data, steps: updated } };
                              });
                            }}
                            placeholder="Mô tả chi tiết những gì cần làm trong bước này..."
                            className="w-full px-3 py-2 bg-white border border-[#CBD5E1] rounded-xl text-xs outline-none focus:ring-1 focus:ring-[#1E3A8A]"
                          />
                        </div>

                        {/* Hàng hẹn giờ & tải ảnh minh họa */}
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-3 pt-1">
                          {/* Hẹn giờ cho bước */}
                          <div>
                            <label className="text-[11px] font-bold text-[#475569] block mb-1">
                              Hẹn giờ bước này (phút)
                            </label>
                            <div className="relative">
                              <Clock className="w-4 h-4 text-[#94A3B8] absolute left-3 top-2.5" />
                              <input
                                type="number"
                                min="0"
                                value={st.timerMinutes}
                                onChange={(e) => {
                                  const mins = Number(e.target.value);
                                  setRecipeModal((prev) => {
                                    const updated = [...prev.data.steps];
                                    updated[idx] = { ...updated[idx], timerMinutes: mins };
                                    return { ...prev, data: { ...prev.data, steps: updated } };
                                  });
                                }}
                                placeholder="0 = không hẹn giờ"
                                className="w-full pl-9 pr-3 py-2 bg-white border border-[#CBD5E1] rounded-xl text-xs outline-none focus:ring-1 focus:ring-[#1E3A8A] font-mono"
                              />
                            </div>
                          </div>

                          {/* Tải ảnh cho bước */}
                          <div>
                            <label className="text-[11px] font-bold text-[#475569] block mb-1">
                              Ảnh minh họa bước (Tải lên)
                            </label>
                            {st.imageUrl ? (
                              <div className="flex items-center gap-2 p-1 bg-white border border-[#CBD5E1] rounded-xl">
                                <img
                                  src={st.imageUrl}
                                  alt={`Step ${st.stepNumber}`}
                                  className="w-9 h-9 rounded-lg object-cover"
                                />
                                <span className="text-[10px] text-[#059669] font-bold flex-1 truncate">
                                  Đã tải ảnh lên
                                </span>
                                <label className="cursor-pointer text-[10px] font-semibold text-[#1E3A8A] hover:underline px-2">
                                  Đổi
                                  <input
                                    type="file"
                                    accept="image/*"
                                    onChange={(e) => handleUploadStepImage(idx, e)}
                                    className="hidden"
                                  />
                                </label>
                                <button
                                  type="button"
                                  onClick={() => {
                                    setRecipeModal((prev) => {
                                      const updated = [...prev.data.steps];
                                      updated[idx] = { ...updated[idx], imageUrl: '' };
                                      return { ...prev, data: { ...prev.data, steps: updated } };
                                    });
                                  }}
                                  className="text-[#DC2626] p-1 hover:bg-[#FEF2F2] rounded"
                                >
                                  <X className="w-3.5 h-3.5" />
                                </button>
                              </div>
                            ) : (
                              <label className="flex items-center justify-center gap-2 px-3 py-2 bg-white border border-dashed border-[#CBD5E1] hover:border-[#1E3A8A] rounded-xl cursor-pointer transition-colors text-center">
                                {uploadingStepIndex === idx ? (
                                  <RefreshCw className="w-4 h-4 text-[#1E3A8A] animate-spin" />
                                ) : (
                                  <UploadCloud className="w-4 h-4 text-[#1E3A8A]" />
                                )}
                                <span className="text-[11px] font-medium text-[#475569]">
                                  {uploadingStepIndex === idx ? 'Đang tải...' : 'Tải ảnh bước này'}
                                </span>
                                <input
                                  type="file"
                                  accept="image/*"
                                  onChange={(e) => handleUploadStepImage(idx, e)}
                                  disabled={uploadingStepIndex === idx}
                                  className="hidden"
                                />
                              </label>
                            )}
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>

            {/* Modal Footer Controls */}
            <div className="p-4 bg-[#F8FAFC] border-t border-[#E2E8F0] flex items-center justify-between">
              {/* Bên trái: Nút Hủy hoặc Quay lại */}
              {recipeModalStep === 1 ? (
                <button
                  type="button"
                  onClick={() => setRecipeModal((prev) => ({ ...prev, isOpen: false }))}
                  className="px-4 py-2 text-xs font-semibold text-[#64748B] hover:bg-[#E2E8F0] rounded-xl transition-colors"
                >
                  Hủy bỏ
                </button>
              ) : (
                <button
                  type="button"
                  onClick={() => setRecipeModalStep((s) => (s === 3 ? 2 : 1))}
                  className="flex items-center gap-1.5 px-4 py-2 text-xs font-semibold text-[#475569] bg-white border border-[#CBD5E1] hover:bg-[#F1F5F9] rounded-xl transition-colors shadow-sm"
                >
                  <ArrowLeft className="w-3.5 h-3.5" />
                  <span>Quay lại</span>
                </button>
              )}

              {/* Bên phải: Nút Tiếp theo hoặc Hoàn tất */}
              {recipeModalStep < 3 ? (
                <button
                  type="button"
                  onClick={() => {
                    if (recipeModalStep === 1) {
                      if (!recipeModal.data.title.trim()) {
                        alert('Vui lòng nhập tên công thức món ăn.');
                        return;
                      }
                      setRecipeModalStep(2);
                    } else if (recipeModalStep === 2) {
                      if (recipeModal.data.ingredients.length === 0) {
                        alert('Vui lòng thêm ít nhất một nguyên liệu.');
                        return;
                      }
                      setRecipeModalStep(3);
                    }
                  }}
                  className="flex items-center gap-2 px-5 py-2.5 text-xs font-bold text-white bg-[#1E3A8A] hover:bg-[#1E40AF] rounded-xl transition-colors shadow-md"
                >
                  <span>
                    {recipeModalStep === 1 ? 'Tiếp tục: Chọn nguyên liệu' : 'Tiếp tục: Các bước nấu'}
                  </span>
                  <ArrowRight className="w-4 h-4" />
                </button>
              ) : (
                <button
                  type="button"
                  onClick={handleSaveRecipe}
                  className="flex items-center gap-2 px-6 py-2.5 text-xs font-bold text-white bg-[#059669] hover:bg-[#047857] rounded-xl transition-colors shadow-md"
                >
                  <Check className="w-4 h-4" />
                  <span>Hoàn tất & Lưu công thức</span>
                </button>
              )}
            </div>
          </div>
        </div>
      )}

      {/* ================= MODAL: THÊM / SỬA NGUYÊN LIỆU ================= */}
      {ingredientModal.isOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in">
          <div className="bg-white rounded-2xl max-w-md w-full border border-[#E2E8F0] shadow-2xl p-6 space-y-4">
            <div className="flex items-center justify-between border-b pb-3">
              <h3 className="font-bold text-sm text-[#0A192F]">
                {ingredientModal.isEdit ? 'Chỉnh sửa nguyên liệu' : 'Thêm nguyên liệu mới'}
              </h3>
              <button
                onClick={() => setIngredientModal((prev) => ({ ...prev, isOpen: false }))}
                className="text-[#94A3B8] hover:text-[#0A192F]"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-3 text-xs">
              <div>
                <label className="font-bold text-[#475569] block mb-1">
                  Tên nguyên liệu <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  value={ingredientModal.data.name}
                  onChange={(e) =>
                    setIngredientModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, name: e.target.value },
                    }))
                  }
                  placeholder="Ví dụ: Cà rốt Đà Lạt, Thịt bò phi lê..."
                  className="w-full px-3 py-2 border border-[#CBD5E1] rounded-lg focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                />
              </div>

              <div>
                <label className="font-bold text-[#475569] block mb-1">Nhóm nguyên liệu</label>
                <select
                  value={ingredientModal.data.category}
                  onChange={(e) =>
                    setIngredientModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, category: e.target.value },
                    }))
                  }
                  className="w-full px-3 py-2 border border-[#CBD5E1] rounded-lg focus:ring-1 focus:ring-[#1E3A8A] outline-none bg-white"
                >
                  {INGREDIENT_GROUPS.map((g) => (
                    <option key={g} value={g}>
                      {CATEGORY_NAMES_VI[g] || g}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="font-bold text-[#475569] block mb-1">
                  Đơn vị đo chuẩn <span className="text-red-500">*</span>
                </label>
                <select
                  value={ingredientModal.data.standardUnit}
                  onChange={(e) =>
                    setIngredientModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, standardUnit: e.target.value },
                    }))
                  }
                  className="w-full px-3 py-2 border border-[#CBD5E1] rounded-lg focus:ring-1 focus:ring-[#1E3A8A] outline-none bg-white font-medium"
                >
                  {STANDARD_UNITS.map((u) => (
                    <option key={u} value={u}>
                      {u}
                    </option>
                  ))}
                  {!STANDARD_UNITS.includes(ingredientModal.data.standardUnit) &&
                    ingredientModal.data.standardUnit && (
                      <option value={ingredientModal.data.standardUnit}>
                        {ingredientModal.data.standardUnit}
                      </option>
                    )}
                </select>
              </div>

              <div className="flex items-center gap-2 pt-1">
                <input
                  type="checkbox"
                  id="allergenCheckbox"
                  checked={ingredientModal.data.isAllergenCommon}
                  onChange={(e) =>
                    setIngredientModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, isAllergenCommon: e.target.checked },
                    }))
                  }
                  className="rounded border-[#CBD5E1] text-[#1E3A8A] focus:ring-[#1E3A8A]"
                />
                <label htmlFor="allergenCheckbox" className="text-[#475569] cursor-pointer">
                  Đây là nguyên liệu phổ biến dễ gây dị ứng (hải sản, đậu phộng, sữa...)
                </label>
              </div>
            </div>

            <div className="flex items-center justify-end gap-2 pt-3 border-t">
              <button
                onClick={() => setIngredientModal((prev) => ({ ...prev, isOpen: false }))}
                className="px-4 py-2 text-xs font-semibold text-[#64748B] hover:bg-[#F1F5F9] rounded-lg"
              >
                Hủy
              </button>
              <button
                onClick={handleSaveIngredient}
                className="px-4 py-2 text-xs font-bold text-white bg-[#1E3A8A] hover:bg-[#1E40AF] rounded-lg shadow-sm"
              >
                Lưu nguyên liệu
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ================= MODAL: THÊM / SỬA DANH MỤC ================= */}
      {categoryModal.isOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in">
          <div className="bg-white rounded-2xl max-w-md w-full border border-[#E2E8F0] shadow-2xl p-6 space-y-4">
            <div className="flex items-center justify-between border-b pb-3">
              <h3 className="font-bold text-sm text-[#0A192F]">
                {categoryModal.isEdit ? 'Chỉnh sửa danh mục' : 'Thêm danh mục mới'}
              </h3>
              <button
                onClick={() => setCategoryModal((prev) => ({ ...prev, isOpen: false }))}
                className="text-[#94A3B8] hover:text-[#0A192F]"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-3 text-xs">
              <div>
                <label className="font-bold text-[#475569] block mb-1">
                  Tên danh mục <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  value={categoryModal.data.name}
                  onChange={(e) =>
                    setCategoryModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, name: e.target.value },
                    }))
                  }
                  placeholder="Ví dụ: Món canh, Món xào, Đồ uống..."
                  className="w-full px-3 py-2 border border-[#CBD5E1] rounded-lg focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                />
              </div>

              <div>
                <label className="font-bold text-[#475569] block mb-1">Đường dẫn tĩnh (Slug)</label>
                <input
                  type="text"
                  value={categoryModal.data.slug}
                  onChange={(e) =>
                    setCategoryModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, slug: e.target.value },
                    }))
                  }
                  placeholder="Tự động tạo nếu để trống (ví dụ: mon-canh)"
                  className="w-full px-3 py-2 border border-[#CBD5E1] rounded-lg focus:ring-1 focus:ring-[#1E3A8A] outline-none font-mono"
                />
              </div>

              <div>
                <label className="font-bold text-[#475569] block mb-1">
                  Hình ảnh / Icon danh mục
                </label>
                {categoryModal.data.iconUrl ? (
                  <div className="flex items-center gap-3 p-2 bg-[#F8FAFC] border border-[#CBD5E1] rounded-xl">
                    <img
                      src={categoryModal.data.iconUrl}
                      alt="Icon danh mục"
                      className="w-12 h-12 rounded-lg object-cover border bg-white"
                    />
                    <div className="flex-1 min-w-0">
                      <span className="text-[11px] text-[#059669] font-bold block truncate">
                        Đã tải ảnh lên thành công
                      </span>
                      <span className="text-[10px] text-[#64748B] font-mono block truncate">
                        {categoryModal.data.iconUrl}
                      </span>
                    </div>
                    <label className="cursor-pointer text-xs font-bold text-[#1E3A8A] hover:underline px-2.5 py-1.5 bg-white border border-[#E2E8F0] rounded-lg shadow-xs transition-colors hover:bg-[#F1F5F9]">
                      Đổi ảnh
                      <input
                        type="file"
                        accept="image/*"
                        onChange={handleUploadCategoryIcon}
                        className="hidden"
                      />
                    </label>
                    <button
                      type="button"
                      onClick={() =>
                        setCategoryModal((prev) => ({
                          ...prev,
                          data: { ...prev.data, iconUrl: '' },
                        }))
                      }
                      className="text-[#DC2626] p-1.5 hover:bg-[#FEF2F2] rounded-lg transition-colors"
                      title="Gỡ ảnh"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                ) : (
                  <label className="flex flex-col items-center justify-center gap-2 p-5 bg-white border-2 border-dashed border-[#CBD5E1] hover:border-[#1E3A8A] hover:bg-[#F8FAFC] rounded-xl cursor-pointer transition-all text-center">
                    {isUploadingCategoryIcon ? (
                      <RefreshCw className="w-6 h-6 text-[#1E3A8A] animate-spin" />
                    ) : (
                      <UploadCloud className="w-6 h-6 text-[#1E3A8A]" />
                    )}
                    <div>
                      <span className="text-xs font-bold text-[#1E3A8A] block">
                        {isUploadingCategoryIcon ? 'Đang tải ảnh lên...' : 'Bấm để tải ảnh / Icon lên'}
                      </span>
                      <span className="text-[11px] text-[#64748B] block mt-0.5">
                        Hỗ trợ PNG, JPG, WebP hoặc SVG
                      </span>
                    </div>
                    <input
                      type="file"
                      accept="image/*"
                      onChange={handleUploadCategoryIcon}
                      disabled={isUploadingCategoryIcon}
                      className="hidden"
                    />
                  </label>
                )}
              </div>
            </div>

            <div className="flex items-center justify-end gap-2 pt-3 border-t">
              <button
                onClick={() => setCategoryModal((prev) => ({ ...prev, isOpen: false }))}
                className="px-4 py-2 text-xs font-semibold text-[#64748B] hover:bg-[#F1F5F9] rounded-lg"
              >
                Hủy
              </button>
              <button
                onClick={handleSaveCategory}
                className="px-4 py-2 text-xs font-bold text-white bg-[#1E3A8A] hover:bg-[#1E40AF] rounded-lg shadow-sm"
              >
                Lưu danh mục
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ================= MODAL: THÊM / SỬA CHẾ ĐỘ ĂN ================= */}
      {dietaryModal.isOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in">
          <div className="bg-white rounded-2xl max-w-md w-full border border-[#E2E8F0] shadow-2xl p-6 space-y-4">
            <div className="flex items-center justify-between border-b pb-3">
              <h3 className="font-bold text-sm text-[#0A192F]">
                {dietaryModal.isEdit ? 'Chỉnh sửa chế độ ăn' : 'Thêm chế độ ăn mới'}
              </h3>
              <button
                onClick={() => setDietaryModal((prev) => ({ ...prev, isOpen: false }))}
                className="text-[#94A3B8] hover:text-[#0A192F]"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="space-y-3 text-xs">
              <div>
                <label className="font-bold text-[#475569] block mb-1">
                  Tên chế độ ăn <span className="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  value={dietaryModal.data.name}
                  onChange={(e) =>
                    setDietaryModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, name: e.target.value },
                    }))
                  }
                  placeholder="Ví dụ: Eat Clean, Keto, Thuần chay, Không Gluten..."
                  className="w-full px-3 py-2 border border-[#CBD5E1] rounded-lg focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                />
              </div>

              <div>
                <label className="font-bold text-[#475569] block mb-1">Đường dẫn tĩnh (Slug)</label>
                <input
                  type="text"
                  value={dietaryModal.data.slug}
                  onChange={(e) =>
                    setDietaryModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, slug: e.target.value },
                    }))
                  }
                  placeholder="Tự động tạo nếu để trống (ví dụ: eat-clean)"
                  className="w-full px-3 py-2 border border-[#CBD5E1] rounded-lg focus:ring-1 focus:ring-[#1E3A8A] outline-none font-mono"
                />
              </div>

              <div>
                <label className="font-bold text-[#475569] block mb-1">Mô tả chế độ ăn</label>
                <textarea
                  rows={3}
                  value={dietaryModal.data.description}
                  onChange={(e) =>
                    setDietaryModal((prev) => ({
                      ...prev,
                      data: { ...prev.data, description: e.target.value },
                    }))
                  }
                  placeholder="Mô tả nguyên tắc dinh dưỡng hoặc lưu ý..."
                  className="w-full px-3 py-2 border border-[#CBD5E1] rounded-lg focus:ring-1 focus:ring-[#1E3A8A] outline-none"
                />
              </div>
            </div>

            <div className="flex items-center justify-end gap-2 pt-3 border-t">
              <button
                onClick={() => setDietaryModal((prev) => ({ ...prev, isOpen: false }))}
                className="px-4 py-2 text-xs font-semibold text-[#64748B] hover:bg-[#F1F5F9] rounded-lg"
              >
                Hủy
              </button>
              <button
                onClick={handleSaveDietary}
                className="px-4 py-2 text-xs font-bold text-white bg-[#1E3A8A] hover:bg-[#1E40AF] rounded-lg shadow-sm"
              >
                Lưu chế độ ăn
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ================= MODAL XÁC NHẬN DUYỆT NGUYÊN LIỆU MỚI ================= */}
      {modalAction && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in">
          <div className="bg-white rounded-2xl max-w-md w-full border border-[#E2E8F0] shadow-2xl overflow-hidden">
            <div className="p-6">
              <div className="flex items-center gap-3 mb-4">
                <div
                  className={`w-10 h-10 rounded-full flex items-center justify-center ${
                    modalAction.type === 'approve'
                      ? 'bg-[#ECFDF5] text-[#059669]'
                      : 'bg-[#FEF2F2] text-[#DC2626]'
                  }`}
                >
                  {modalAction.type === 'approve' ? (
                    <CheckCircle2 className="w-5 h-5" />
                  ) : (
                    <AlertCircle className="w-5 h-5" />
                  )}
                </div>
                <div>
                  <h3 className="font-bold text-sm text-[#0A192F]">
                    {modalAction.type === 'approve' ? 'Xác nhận duyệt nguyên liệu' : 'Bỏ qua nguyên liệu'}
                  </h3>
                  <p className="text-xs text-[#64748B]">Hành động này sẽ cập nhật từ điển chung.</p>
                </div>
              </div>

              <div className="p-4 rounded-xl bg-[#F8FAFC] border border-[#E2E8F0] space-y-2 text-xs">
                <div className="flex justify-between">
                  <span className="text-[#64748B]">Tên:</span>
                  <span className="font-bold text-[#0A192F]">{modalAction.item.name}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-[#64748B]">Phân nhóm:</span>
                  <span className="font-medium text-[#0A192F]">
                    {CATEGORY_NAMES_VI[modalAction.item.category || 'Other'] || modalAction.item.category}
                  </span>
                </div>
                <div className="flex justify-between">
                  <span className="text-[#64748B]">Đơn vị chuẩn:</span>
                  <span className="font-mono text-[#0A192F]">{modalAction.item.standardUnit}</span>
                </div>
              </div>
            </div>

            <div className="p-4 bg-[#F8FAFC] border-t border-[#E2E8F0] flex items-center justify-end gap-3">
              <button
                onClick={() => setModalAction(null)}
                className="px-4 py-2 rounded-lg text-xs font-semibold text-[#64748B] hover:bg-[#E2E8F0]"
              >
                Đóng
              </button>
              <button
                onClick={handleConfirmAction}
                className={`px-4 py-2 rounded-lg text-xs font-bold text-white shadow-sm ${
                  modalAction.type === 'approve'
                    ? 'bg-[#059669] hover:bg-[#047857]'
                    : 'bg-[#DC2626] hover:bg-[#B91C1C]'
                }`}
              >
                {modalAction.type === 'approve' ? 'Xác nhận duyệt' : 'Xác nhận bỏ qua'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* ================= THÔNG BÁO TOAST ================= */}
      {toast && (
        <div
          role="status"
          aria-live="polite"
          className={`fixed top-5 right-5 z-[60] max-w-md w-full sm:w-auto flex items-start gap-3 px-4 py-3 rounded-xl border shadow-lg text-xs font-medium animate-in fade-in ${
            toast.type === 'success'
              ? 'bg-[#ECFDF5] text-[#065F46] border-[#A7F3D0]'
              : 'bg-[#FEF2F2] text-[#991B1B] border-[#FECACA]'
          }`}
        >
          {toast.type === 'success' ? (
            <CheckCircle2 className="w-4 h-4 text-[#059669] shrink-0 mt-0.5" />
          ) : (
            <AlertCircle className="w-4 h-4 text-[#DC2626] shrink-0 mt-0.5" />
          )}
          <span className="flex-1 leading-relaxed">{toast.message}</span>
          <button
            type="button"
            onClick={() => setToast(null)}
            className="p-0.5 rounded hover:bg-black/5 shrink-0"
            aria-label="Đóng thông báo"
          >
            <X className="w-3.5 h-3.5" />
          </button>
        </div>
      )}
    </div>
  );
}
