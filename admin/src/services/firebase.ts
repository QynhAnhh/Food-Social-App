import { FirebaseApp, getApps, initializeApp } from 'firebase/app';
import {
  Auth,
  GoogleAuthProvider,
  User,
  browserLocalPersistence,
  getAuth,
  onAuthStateChanged,
  setPersistence,
  signInWithPopup,
  signOut,
} from 'firebase/auth';

/**
 * Cấu hình Firebase Web App cho Admin Dashboard.
 * Lấy từ Firebase Console → Project settings → Your apps → Web app (project food-social-app-e4c50).
 */
const env = import.meta.env;
const projectId = env.VITE_FIREBASE_PROJECT_ID || 'food-social-app-e4c50';

const firebaseConfig = {
  apiKey: env.VITE_FIREBASE_API_KEY,
  authDomain: env.VITE_FIREBASE_AUTH_DOMAIN || `${projectId}.firebaseapp.com`,
  projectId,
  appId: env.VITE_FIREBASE_APP_ID,
};

export const isFirebaseConfigured = Boolean(firebaseConfig.apiKey && firebaseConfig.appId);

let authInstance: Auth | null = null;

function getAdminAuth(): Auth {
  if (!isFirebaseConfigured) {
    throw new Error(
      'Chưa cấu hình Firebase cho Admin Dashboard (thiếu VITE_FIREBASE_API_KEY / VITE_FIREBASE_APP_ID).',
    );
  }
  if (!authInstance) {
    const app: FirebaseApp = getApps()[0] ?? initializeApp(firebaseConfig);
    authInstance = getAuth(app);
  }
  return authInstance;
}

/** Mở popup đăng nhập Google và trả về Firebase User. */
export async function signInWithGoogle(): Promise<User> {
  const auth = getAdminAuth();
  await setPersistence(auth, browserLocalPersistence);
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: 'select_account' });
  const credential = await signInWithPopup(auth, provider);
  return credential.user;
}

/** Lấy Firebase ID Token hợp lệ (SDK tự làm mới khi sắp hết hạn 1 giờ). */
export async function getFirebaseIdToken(): Promise<string | undefined> {
  if (!isFirebaseConfigured) return undefined;
  const user = getAdminAuth().currentUser;
  return user ? user.getIdToken() : undefined;
}

export async function signOutAdmin(): Promise<void> {
  if (!isFirebaseConfigured) return;
  await signOut(getAdminAuth());
}

/** Theo dõi trạng thái đăng nhập Firebase (khôi phục phiên khi tải lại trang). */
export function subscribeAuthState(callback: (user: User | null) => void): () => void {
  if (!isFirebaseConfigured) {
    callback(null);
    return () => undefined;
  }
  return onAuthStateChanged(getAdminAuth(), callback);
}
