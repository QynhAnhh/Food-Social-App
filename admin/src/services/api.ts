const API_BASE = '/api/v1';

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
    recipeId: string;
    user: { id: string; fullName: string; nickname: string | null };
  } | null;
}

/**
 * Lấy danh sách nguyên liệu người dùng tự thêm cần duyệt
 */
export async function fetchUnverifiedIngredients(token?: string): Promise<Ingredient[]> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/unverified`, {
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    });
    if (!res.ok) throw new Error('Không thể tải danh sách nguyên liệu chờ duyệt');
    const json = await res.json();
    return json.data || [];
  } catch (err) {
    console.warn('Lỗi gọi API unverified ingredients, sử dụng dữ liệu mẫu:', err);
    return [
      { id: 53, name: 'Lá giang tươi', category: 'Greens', standardUnit: 'bó', imageUrl: null, isAllergenCommon: false, isVerified: false, createdBy: 'chef_tuan' },
      { id: 54, name: 'Hạt mắc khén Tây Bắc', category: 'Seasoning', standardUnit: 'gram', imageUrl: null, isAllergenCommon: false, isVerified: false, createdBy: 'lanhuong_healthy' },
      { id: 55, name: 'Cá tầm Sa Pa', category: 'Fish', standardUnit: 'gram', imageUrl: null, isAllergenCommon: false, isVerified: false, createdBy: 'bepmebong' },
    ];
  }
}

/**
 * Duyệt nguyên liệu
 */
export async function verifyIngredient(id: number, token?: string): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/${id}/verify`, {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify({}),
    });
    return res.ok;
  } catch (err) {
    console.error('Lỗi khi duyệt nguyên liệu:', err);
    return false;
  }
}

/**
 * Lấy danh sách toàn bộ nguyên liệu chuẩn
 */
export async function fetchStandardIngredients(sort?: string): Promise<Ingredient[]> {
  try {
    const url = sort ? `${API_BASE}/ingredients?limit=200&sort=${sort}` : `${API_BASE}/ingredients?limit=200`;
    const res = await fetch(url);
    if (!res.ok) throw new Error('Không thể tải từ điển nguyên liệu');
    const json = await res.json();
    return json.data || [];
  } catch (err) {
    console.warn('Lỗi gọi API ingredients, dùng danh sách fallback:', err);
    return [];
  }
}

/**
 * Lấy danh mục món ăn
 */
export async function fetchCategories(): Promise<Category[]> {
  try {
    const res = await fetch(`${API_BASE}/categories`);
    if (!res.ok) throw new Error('Không thể tải danh mục');
    const json = await res.json();
    return json.data || [];
  } catch (err) {
    console.warn('Lỗi gọi API categories:', err);
    return [];
  }
}

/**
 * Lấy danh sách công thức
 */
export async function fetchRecipes(sort?: string, token?: string): Promise<RecipeItem[]> {
  try {
    const url = sort
      ? `${API_BASE}/recipes?limit=100&status=ALL&sortBy=${sort}`
      : `${API_BASE}/recipes?limit=100&status=ALL`;
    const res = await fetch(url, {
      headers: {
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    });
    if (!res.ok) throw new Error('Không thể tải công thức');
    const json = await res.json();
    return json.data?.items || [];
  } catch (err) {
    console.warn('Lỗi gọi API recipes:', err);
    return [];
  }
}

export const MOCK_REPORTS: ReportItem[] = [
  {
    id: 'rep_001',
    reporterId: 'usr_01',
    type: 'RECIPE',
    reason: 'Nội dung sai lệch, nguy cơ ngộ độc thực phẩm',
    details: 'Công thức hướng dẫn ăn nấm rừng lạ sống không qua sơ chế và nấu chín, có thể gây ngộ độc nặng cho người làm theo.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 2).toISOString(),
    reporter: {
      id: 'usr_01',
      fullName: 'Bác sĩ Dinh Dưỡng Hoàng',
      nickname: 'bs_hoang',
      email: 'hoang.nutrition@gmail.com',
    },
    recipe: {
      id: 'rec_fake_01',
      title: 'Gỏi nấm rừng tươi sốt chanh ớt ăn sống',
      thumbnailUrl: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400',
      status: 'PUBLISHED',
      author: { id: 'usr_bad_01', fullName: 'Bếp Rừng Tây Bắc', nickname: 'bep_rung' },
    },
    comment: null,
  },
  {
    id: 'rep_002',
    reporterId: 'usr_02',
    type: 'COMMENT',
    reason: 'Spam cờ bạc lừa đảo & link độc hại',
    details: 'Tài khoản này liên tục rải link cờ bạc tài xỉu, hứa hẹn kiếm tiền nhanh dưới các bài chia sẻ công thức.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 5).toISOString(),
    reporter: {
      id: 'usr_02',
      fullName: 'Lê Mai Anh',
      nickname: 'maianh',
      email: 'maianh.le@gmail.com',
    },
    recipe: null,
    comment: {
      id: 'cmt_001',
      content: 'Kiếm 500k - 2 triệu/ngày tại nhà uy tín 100%, không cọc, ib tele @kiemtiennhanh_vip!',
      imageUrl: null,
      recipeId: 'rec_01',
      user: { id: 'usr_spammer_01', fullName: 'Dịch Vụ Tài Chính 4.0', nickname: 'kiemtien_40' },
    },
  },
  {
    id: 'rep_003',
    reporterId: 'usr_03',
    type: 'RECIPE',
    reason: 'Hình ảnh đại diện phản cảm, bạo lực',
    details: 'Ảnh đại diện món ăn chụp cận cảnh giết mổ động vật gây phản cảm, không phù hợp với chuẩn mực ứng dụng ẩm thực gia đình.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 12).toISOString(),
    reporter: {
      id: 'usr_03',
      fullName: 'Trần Bích Ngọc',
      nickname: 'bichngoc',
      email: 'bichngoc.tran@gmail.com',
    },
    recipe: {
      id: 'rec_fake_02',
      title: 'Tiết canh gia truyền tiết sống nguyên chất',
      thumbnailUrl: 'https://images.unsplash.com/photo-1547592180-85f173990554?w=400',
      status: 'PUBLISHED',
      author: { id: 'usr_bad_02', fullName: 'Ẩm Thực Quái Chiêu', nickname: 'doc_la' },
    },
    comment: null,
  },
  {
    id: 'rep_004',
    reporterId: 'usr_04',
    type: 'COMMENT',
    reason: 'Xúc phạm và công kích cá nhân',
    details: 'Bình luận dùng từ ngữ thô tục chửi bới người đăng công thức do món ăn không hợp khẩu vị.',
    status: 'RESOLVED',
    adminNote: 'Đã xóa bình luận vi phạm và gửi cảnh cáo tới tài khoản vi phạm.',
    createdAt: new Date(Date.now() - 3600000 * 24).toISOString(),
    reporter: {
      id: 'usr_04',
      fullName: 'Nguyễn Văn Minh',
      nickname: 'minh_chef',
      email: 'minh.chef@gmail.com',
    },
    recipe: null,
    comment: {
      id: 'cmt_002',
      content: 'Món nấu dở như cho ăn mà cũng bày đặt đăng lên mạng dạy đời người khác, đồ vô dụng!',
      imageUrl: null,
      recipeId: 'rec_02',
      user: { id: 'usr_troll', fullName: 'Tài Khoản Ẩn Danh', nickname: 'user_anonymous' },
    },
  },
  {
    id: 'rep_005',
    reporterId: 'usr_05',
    type: 'RECIPE',
    reason: 'Trùng lặp công thức và đạo nhái',
    details: 'Món phở bò này giống nguyên liệu với món mẹ tôi hay nấu ở nhà.',
    status: 'DISMISSED',
    adminNote: 'Báo cáo không có căn cứ vi phạm bản quyền ẩm thực dân gian.',
    createdAt: new Date(Date.now() - 3600000 * 48).toISOString(),
    reporter: {
      id: 'usr_05',
      fullName: 'Phạm Hồng Quân',
      nickname: 'hongquan',
      email: 'quan.phm@gmail.com',
    },
    recipe: {
      id: 'rec_fake_03',
      title: 'Phở bò tái lăn Hà Nội thơm nức mũi',
      thumbnailUrl: 'https://images.unsplash.com/photo-1582878826629-29b7ad1cdc43?w=400',
      status: 'PUBLISHED',
      author: { id: 'usr_pho', fullName: 'Phở Gia Truyền Cụ Tặng', nickname: 'pho_cutang' },
    },
    comment: null,
  },
  {
    id: 'rep_006',
    reporterId: 'usr_06',
    type: 'COMMENT',
    reason: 'Quảng cáo bán hàng và cho vay tiền',
    details: 'Để lại bình luận kèm số Zalo quảng cáo dịch vụ tài chính trái phép.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 6).toISOString(),
    reporter: { id: 'usr_06', fullName: 'Đỗ Thảo Vy', nickname: 'thaovy', email: 'thaovy@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_003',
      content: 'Cần vốn kinh doanh mở quán ăn liên hệ Zalo 0988xxxxxx duyệt nhanh trong ngày!',
      imageUrl: null,
      recipeId: 'rec_01',
      user: { id: 'usr_spammer_02', fullName: 'Tài Chính Nhanh', nickname: 'tc_nhanh' },
    },
  },
  {
    id: 'rep_007',
    reporterId: 'usr_07',
    type: 'RECIPE',
    reason: 'Hình ảnh không liên quan đến ẩm thực',
    details: 'Đăng tải ảnh xe cộ thay vì ảnh món ăn hướng dẫn.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 7).toISOString(),
    reporter: { id: 'usr_07', fullName: 'Vũ Quốc Anh', nickname: 'quocanh', email: 'quocanh@gmail.com' },
    recipe: {
      id: 'rec_fake_04',
      title: 'Mẹo luộc trứng lòng đào siêu ngon',
      thumbnailUrl: 'https://images.unsplash.com/photo-1511919884226-fd3cad34687c?w=400',
      status: 'PUBLISHED',
      author: { id: 'usr_spam_03', fullName: 'Xe Đẹp Giá Rẻ', nickname: 'xedep' },
    },
    comment: null,
  },
  {
    id: 'rep_008',
    reporterId: 'usr_08',
    type: 'COMMENT',
    reason: 'Ngôn từ kích động thù địch',
    details: 'Bình luận mang tính chất phân biệt vùng miền trong bài nấu bún chả.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 8).toISOString(),
    reporter: { id: 'usr_08', fullName: 'Ngô Kiến Huy', nickname: 'kienhuy', email: 'kienhuy@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_004',
      content: 'Ẩm thực vùng này dở tệ mà cũng học đòi đem đi khoe khắp nơi!',
      imageUrl: null,
      recipeId: 'rec_02',
      user: { id: 'usr_troll_02', fullName: 'Ẩm Thực Tự Do', nickname: 'user_freedom' },
    },
  },
  {
    id: 'rep_009',
    reporterId: 'usr_09',
    type: 'RECIPE',
    reason: 'Hướng dẫn sử dụng nguyên liệu nguy hại',
    details: 'Có bước dùng hóa chất phẩm màu công nghiệp không được phép trong thực phẩm.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 9).toISOString(),
    reporter: { id: 'usr_09', fullName: 'Lê Thu Trang', nickname: 'thutrang', email: 'thutrang@gmail.com' },
    recipe: {
      id: 'rec_fake_05',
      title: 'Cách làm thịt nướng đỏ au giòn rụm với phẩm màu công nghiệp',
      thumbnailUrl: 'https://images.unsplash.com/photo-1544025162-d76694265947?w=400',
      status: 'PUBLISHED',
      author: { id: 'usr_danger', fullName: 'Đầu Bếp Vỉa Hè', nickname: 'bepviahe' },
    },
    comment: null,
  },
  {
    id: 'rep_010',
    reporterId: 'usr_10',
    type: 'COMMENT',
    reason: 'Nội dung quấy rối tình dục',
    details: 'Bình luận khiếm nhã đối với tác giả công thức trong video nấu ăn.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 10).toISOString(),
    reporter: { id: 'usr_10', fullName: 'Mai Phương Thuý', nickname: 'phuongthuy', email: 'phuongthuy@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_005',
      content: 'Đầu bếp xinh thế này cho anh xin info làm quen với nhé em...',
      imageUrl: null,
      recipeId: 'rec_03',
      user: { id: 'usr_harass', fullName: 'Người Qua Đường', nickname: 'nguoiquaduong' },
    },
  },
  {
    id: 'rep_011',
    reporterId: 'usr_11',
    type: 'RECIPE',
    reason: 'Hình ảnh đồ họa kinh dị',
    details: 'Hình ảnh minh họa có chứa máu me không phù hợp.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 11).toISOString(),
    reporter: { id: 'usr_11', fullName: 'Đặng Tuấn Anh', nickname: 'tuananh', email: 'tuananh@gmail.com' },
    recipe: {
      id: 'rec_fake_06',
      title: 'Món lòng sống tươi nguyên bản phong cách kinh dị',
      thumbnailUrl: 'https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400',
      status: 'PUBLISHED',
      author: { id: 'usr_creepy', fullName: 'Món Ăn Kỳ Lạ', nickname: 'kyla' },
    },
    comment: null,
  },
  {
    id: 'rep_012',
    reporterId: 'usr_12',
    type: 'COMMENT',
    reason: 'Spam đường link lừa đảo',
    details: 'Link mời tham gia nhận quà miễn phí lừa đảo chiếm đoạt tài khoản.',
    status: 'PENDING',
    adminNote: null,
    createdAt: new Date(Date.now() - 3600000 * 13).toISOString(),
    reporter: { id: 'usr_12', fullName: 'Trần Hải Đăng', nickname: 'haidang', email: 'haidang@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_006',
      content: 'Nhận ngay nồi chiên không dầu miễn phí tại link lừa đảo bit.ly/nhanqua2026',
      imageUrl: null,
      recipeId: 'rec_04',
      user: { id: 'usr_phishing', fullName: 'Quà Tặng Tri Ân', nickname: 'quatang2026' },
    },
  },
  {
    id: 'rep_013',
    reporterId: 'usr_13',
    type: 'COMMENT',
    reason: 'Ngôn từ đe dọa vũ lực',
    details: 'Đe dọa hành hung tác giả nếu không xóa bài.',
    status: 'RESOLVED',
    adminNote: 'Đã xóa bình luận và khóa tạm thời tài khoản đe dọa.',
    createdAt: new Date(Date.now() - 3600000 * 30).toISOString(),
    reporter: { id: 'usr_13', fullName: 'Hoàng Đức Thịnh', nickname: 'ducthinh', email: 'ducthinh@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_007',
      content: 'Mày không gỡ bài này xuống tao đến tận quán tìm mày đấy!',
      imageUrl: null,
      recipeId: 'rec_01',
      user: { id: 'usr_violent', fullName: 'Kẻ Gây Hấn', nickname: 'hooligan' },
    },
  },
  {
    id: 'rep_014',
    reporterId: 'usr_14',
    type: 'RECIPE',
    reason: 'Bản quyền công thức nhà hàng độc quyền',
    details: 'Tác giả copy toàn bộ công thức bí mật từ website của bên thứ ba.',
    status: 'RESOLVED',
    adminNote: 'Đã ẩn công thức vi phạm sau khi đối chiếu bằng chứng.',
    createdAt: new Date(Date.now() - 3600000 * 36).toISOString(),
    reporter: { id: 'usr_14', fullName: 'Nhà Hàng Biển Đông', nickname: 'biendong_seafood', email: 'contact@biendong.com' },
    recipe: {
      id: 'rec_fake_07',
      title: 'Súp vi cá bào ngư nước dùng hoàng kim độc quyền',
      thumbnailUrl: 'https://images.unsplash.com/photo-1547592180-85f173990554?w=400',
      status: 'HIDDEN',
      author: { id: 'usr_copier', fullName: 'Bếp Nhà Tôi', nickname: 'bepnhatoi' },
    },
    comment: null,
  },
  {
    id: 'rep_015',
    reporterId: 'usr_15',
    type: 'COMMENT',
    reason: 'Nghi ngờ vu khống',
    details: 'Báo cáo bình luận khen ngợi thông thường là spam.',
    status: 'DISMISSED',
    adminNote: 'Nội dung bình luận hoàn toàn hợp lệ, không có dấu hiệu vi phạm.',
    createdAt: new Date(Date.now() - 3600000 * 50).toISOString(),
    reporter: { id: 'usr_15', fullName: 'Vũ Đình Trọng', nickname: 'dinhtrong', email: 'dinhtrong@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_008',
      content: 'Công thức nấu rất chuẩn vị, cả nhà mình đều thích!',
      imageUrl: null,
      recipeId: 'rec_02',
      user: { id: 'usr_normal', fullName: 'Bà Mẹ Đảm Đang', nickname: 'me_damdang' },
    },
  },
  {
    id: 'rep_016',
    reporterId: 'usr_16',
    type: 'COMMENT',
    reason: 'Spam link bán hàng',
    details: 'Spam link tiếp thị liên kết đồ gia dụng.',
    status: 'RESOLVED',
    adminNote: 'Đã xóa bình luận vi phạm.',
    createdAt: new Date(Date.now() - 3600000 * 52).toISOString(),
    reporter: { id: 'usr_16', fullName: 'Trịnh Thăng Long', nickname: 'thanglong', email: 'thanglong@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_009',
      content: 'Chảo chống dính giảm giá 70% mua ngay tại shopee.vn/affiliate...',
      imageUrl: null,
      recipeId: 'rec_03',
      user: { id: 'usr_aff', fullName: 'Săn Sale Giá Tốt', nickname: 'sansale' },
    },
  },
  {
    id: 'rep_017',
    reporterId: 'usr_17',
    type: 'RECIPE',
    reason: 'Đạo nhái công thức nổi tiếng',
    details: 'Người dùng báo cáo món bánh mỳ bơ tỏi này là copy.',
    status: 'DISMISSED',
    adminNote: 'Công thức phổ thông, không vi phạm bản quyền sáng tạo.',
    createdAt: new Date(Date.now() - 3600000 * 60).toISOString(),
    reporter: { id: 'usr_17', fullName: 'Lý Nhã Kỳ', nickname: 'nhaky', email: 'nhaky@gmail.com' },
    recipe: {
      id: 'rec_fake_08',
      title: 'Bánh mì bơ tỏi phô mai Hàn Quốc siêu ngậy',
      thumbnailUrl: 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400',
      status: 'PUBLISHED',
      author: { id: 'usr_baker', fullName: 'Tiệm Bánh Ngọt Ngào', nickname: 'tiembanh' },
    },
    comment: null,
  },
  {
    id: 'rep_018',
    reporterId: 'usr_18',
    type: 'COMMENT',
    reason: 'Quảng cáo bán thực phẩm chức năng',
    details: 'Spam thuốc giảm cân không rõ nguồn gốc trong bài chia sẻ salad.',
    status: 'RESOLVED',
    adminNote: 'Đã xóa bình luận quảng cáo thuốc không rõ nguồn gốc.',
    createdAt: new Date(Date.now() - 3600000 * 65).toISOString(),
    reporter: { id: 'usr_18', fullName: 'Đoàn Văn Hậu', nickname: 'vanhau', email: 'vanhau@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_010',
      content: 'Ăn salad chi cho mệt, uống trà giảm cân thảo dược 1 tuần giảm 5kg!',
      imageUrl: null,
      recipeId: 'rec_05',
      user: { id: 'usr_diet_scam', fullName: 'Eo Thon Dáng Đẹp', nickname: 'eothon' },
    },
  },
  {
    id: 'rep_019',
    reporterId: 'usr_19',
    type: 'COMMENT',
    reason: 'Ngôn từ xúc phạm người khác',
    details: 'Chửi bới thô tục người đặt câu hỏi về công thức.',
    status: 'RESOLVED',
    adminNote: 'Đã xóa bình luận vi phạm và gửi nhắc nhở.',
    createdAt: new Date(Date.now() - 3600000 * 70).toISOString(),
    reporter: { id: 'usr_19', fullName: 'Quách Ngọc Tuyên', nickname: 'ngoctuyen', email: 'ngoctuyen@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_011',
      content: 'Không biết nấu thì cút về học lại đi, hỏi ngu như...',
      imageUrl: null,
      recipeId: 'rec_01',
      user: { id: 'usr_toxic', fullName: 'Ẩm Thực Cay Đắng', nickname: 'toxic_chef' },
    },
  },
  {
    id: 'rep_020',
    reporterId: 'usr_20',
    type: 'RECIPE',
    reason: 'Ảnh đại diện có dấu hiệu quảng cáo cờ bạc',
    details: 'Ảnh nền gắn logo nhà cái cá cược bóng đá.',
    status: 'RESOLVED',
    adminNote: 'Đã ẩn bài viết và cảnh báo tác giả.',
    createdAt: new Date(Date.now() - 3600000 * 75).toISOString(),
    reporter: { id: 'usr_20', fullName: 'Bùi Anh Tuấn', nickname: 'anhtuan', email: 'anhtuan@gmail.com' },
    recipe: {
      id: 'rec_fake_09',
      title: 'Mồi nhậu mực xào sa tế chuẩn vị quán bia',
      thumbnailUrl: 'https://images.unsplash.com/photo-1544025162-d76694265947?w=400',
      status: 'HIDDEN',
      author: { id: 'usr_bet', fullName: 'Bia Hơi Phố Cổ', nickname: 'biahoi' },
    },
    comment: null,
  },
  {
    id: 'rep_021',
    reporterId: 'usr_21',
    type: 'COMMENT',
    reason: 'Chê bai vô căn cứ',
    details: 'Người dùng cảm thấy bình luận chê món mặn là vi phạm.',
    status: 'DISMISSED',
    adminNote: 'Đóng góp ý kiến khẩu vị cá nhân, không cấu thành hành vi vi phạm.',
    createdAt: new Date(Date.now() - 3600000 * 80).toISOString(),
    reporter: { id: 'usr_21', fullName: 'Phan Thị Mơ', nickname: 'thimo', email: 'thimo@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_012',
      content: 'Mình thấy lượng muối công thức này hơi nhiều, ai ăn nhạt nên giảm bớt nhé.',
      imageUrl: null,
      recipeId: 'rec_04',
      user: { id: 'usr_reviewer', fullName: 'Mẹ Bỉm Nấu Nướng', nickname: 'mebim' },
    },
  },
  {
    id: 'rep_022',
    reporterId: 'usr_22',
    type: 'COMMENT',
    reason: 'Spam kéo mem nhóm Zalo cá độ',
    details: 'Mời vào nhóm Zalo nhận kèo banh bóng.',
    status: 'RESOLVED',
    adminNote: 'Đã xóa bình luận vi phạm.',
    createdAt: new Date(Date.now() - 3600000 * 85).toISOString(),
    reporter: { id: 'usr_22', fullName: 'Trần Đình Trọng', nickname: 'trongtran', email: 'trongtran@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_013',
      content: 'Ae vào nhóm Zalo giao lưu bóng bánh kiếm tiền ăn nhậu nhé!',
      imageUrl: null,
      recipeId: 'rec_05',
      user: { id: 'usr_bet_02', fullName: 'Kèo Nhà Cái Uy Tín', nickname: 'keonhacai' },
    },
  },
  {
    id: 'rep_023',
    reporterId: 'usr_23',
    type: 'COMMENT',
    reason: 'Spam bán mỹ phẩm',
    details: 'Bình luận bán son môi trong bài làm bánh kem.',
    status: 'RESOLVED',
    adminNote: 'Đã xóa bình luận spam bán hàng.',
    createdAt: new Date(Date.now() - 3600000 * 90).toISOString(),
    reporter: { id: 'usr_23', fullName: 'Nguyễn Kiều Loan', nickname: 'kieuloan', email: 'kieuloan@gmail.com' },
    recipe: null,
    comment: {
      id: 'cmt_014',
      content: 'Son kem lì chính hãng Hàn Quốc đang sale đậm click trang cá nhân xem nhé.',
      imageUrl: null,
      recipeId: 'rec_02',
      user: { id: 'usr_cosmetics', fullName: 'Shop Mỹ Phẩm Xinh', nickname: 'myphamxinh' },
    },
  },
];

/**
 * Lấy danh sách báo cáo vi phạm
 */
export async function fetchAdminReports(token?: string, status?: string): Promise<ReportItem[]> {
  try {
    const url = status ? `${API_BASE}/reports/admin?status=${status}` : `${API_BASE}/reports/admin`;
    const res = await fetch(url, {
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    });
    if (!res.ok) throw new Error('Không thể tải danh sách báo cáo');
    const json = await res.json();
    if (json.data && json.data.length > 0) return json.data;
    return MOCK_REPORTS;
  } catch (err) {
    console.warn('Dùng danh sách báo cáo mẫu (mock data):', err);
    return MOCK_REPORTS;
  }
}

/**
 * Xử lý báo cáo vi phạm (Duyệt hoặc bác bỏ)
 */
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
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify(data),
    });
    return res.ok;
  } catch (err) {
    console.error('Lỗi khi xử lý báo cáo:', err);
    return false;
  }
}

/**
 * Lấy danh sách chế độ ăn
 */
export async function fetchDietaryRegimes(): Promise<DietaryRegime[]> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes`);
    if (!res.ok) throw new Error('Không thể tải chế độ ăn');
    const json = await res.json();
    return json.data || [];
  } catch (err) {
    console.warn('Lỗi gọi API dietary-regimes:', err);
    return [];
  }
}

/**
 * Thêm / Sửa / Xóa Danh mục
 */
export async function createCategoryApi(data: { name: string; slug?: string; iconUrl?: string }, token?: string): Promise<Category | null> {
  try {
    const res = await fetch(`${API_BASE}/categories`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function updateCategoryApi(id: number, data: { name?: string; slug?: string; iconUrl?: string }, token?: string): Promise<Category | null> {
  try {
    const res = await fetch(`${API_BASE}/categories/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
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
      headers: {
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    });
    return res.ok;
  } catch {
    return false;
  }
}

/**
 * Thêm / Sửa / Xóa Chế độ ăn
 */
export async function createDietaryRegimeApi(data: { name: string; slug?: string; description?: string }, token?: string): Promise<DietaryRegime | null> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function updateDietaryRegimeApi(id: number, data: { name?: string; slug?: string; description?: string }, token?: string): Promise<DietaryRegime | null> {
  try {
    const res = await fetch(`${API_BASE}/dietary-regimes/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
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
      headers: {
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    });
    return res.ok;
  } catch {
    return false;
  }
}

/**
 * Thêm / Sửa / Xóa Nguyên liệu
 */
export async function createIngredientApi(data: { name: string; category?: string; standardUnit?: string; isAllergenCommon?: boolean }, token?: string): Promise<Ingredient | null> {
  try {
    const res = await fetch(`${API_BASE}/ingredients`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}

export async function updateIngredientApi(id: number, data: { name?: string; category?: string; standardUnit?: string; isAllergenCommon?: boolean; isVerified?: boolean }, token?: string): Promise<Ingredient | null> {
  try {
    const res = await fetch(`${API_BASE}/ingredients/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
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
      headers: {
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    });
    return res.ok;
  } catch {
    return false;
  }
}

/**
 * Cập nhật trạng thái công thức & Xóa công thức
 */
export async function updateRecipeStatusApi(id: string, status: string, token?: string): Promise<boolean> {
  try {
    const res = await fetch(`${API_BASE}/recipes/${id}/status`, {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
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
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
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

/**
 * Tải ảnh lên máy chủ / Cloudinary
 */
export async function uploadImageApi(file: File, token?: string): Promise<string | null> {
  try {
    const formData = new FormData();
    formData.append('file', file);

    const res = await fetch(`${API_BASE}/upload/image`, {
      method: 'POST',
      headers: {
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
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
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify(data),
    });
    if (!res.ok) return null;
    const json = await res.json();
    return json.data;
  } catch {
    return null;
  }
}
