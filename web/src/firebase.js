import { initializeApp, getApps, getApp } from 'firebase/app';
import { getAuth } from 'firebase/auth';
import { getFirestore } from 'firebase/firestore';

export const ADMIN_EMAIL = 'bg6hgffjikgfj@gmail.com';

const firebaseConfig = {
  apiKey: 'AIzaSyBmSici6yORht__Jnbsu6U8T6QQKgXbFhQ',
  authDomain: 'nexa-world-f8919.firebaseapp.com',
  projectId: 'nexa-world-f8919',
  storageBucket: 'nexa-world-f8919.firebasestorage.app',
  messagingSenderId: '446559922852',
  appId: '1:446559922852:web:f3ec0766bb0b6bd11f5431',
};

export const app = getApps().length > 0 ? getApp() : initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const db = getFirestore(app);

export function isAdminUser(user) {
  if (!user || typeof user.email !== 'string') return false;
  return user.email.trim().toLowerCase() === ADMIN_EMAIL.toLowerCase();
}

export function requireAdminAuth() {
  const user = auth.currentUser;
  if (!user) {
    const err = new Error('يجب تسجيل دخول المدير أولاً لتنفيذ هذا الإجراء.');
    err.status = 401;
    throw err;
  }
  if (!isAdminUser(user)) {
    const err = new Error('هذا الحساب غير مصرح له بإدارة المحتوى.');
    err.status = 403;
    throw err;
  }
  return user;
}

export function mapFirebaseError(err, fallback = 'حدث خطأ غير متوقع، يرجى المحاولة مجدداً.') {
  const code = String(err?.code || '').trim();
  switch (code) {
    case 'auth/invalid-email':
      return 'صيغة البريد الإلكتروني غير صحيحة.';
    case 'auth/missing-password':
      return 'يرجى إدخال كلمة السر.';
    case 'auth/invalid-credential':
    case 'auth/wrong-password':
    case 'auth/user-not-found':
      return 'البريد الإلكتروني أو كلمة السر غير صحيحة.';
    case 'auth/user-disabled':
      return 'تم تعطيل هذا الحساب. تواصل مع مسؤول المشروع.';
    case 'auth/too-many-requests':
      return 'تم حظر المحاولات مؤقتاً لكثرة الطلبات. انتظر قليلاً ثم حاول مجدداً.';
    case 'auth/network-request-failed':
      return 'تعذر الاتصال بالإنترنت. تحقق من الشبكة وحاول مجدداً.';
    case 'auth/operation-not-allowed':
      return 'تسجيل الدخول بالبريد الإلكتروني وكلمة السر غير مفعّل في إعدادات Firebase Authentication.';
    case 'permission-denied':
    case 'firestore/permission-denied':
      return 'لا تملك صلاحية تنفيذ هذا الإجراء في قاعدة البيانات. تأكد من تسجيل الدخول بحساب المدير.';
    case 'unavailable':
    case 'firestore/unavailable':
      return 'تعذر الوصول إلى قاعدة البيانات Cloud Firestore حالياً. تحقق من اتصال الإنترنت.';
    case 'deadline-exceeded':
    case 'firestore/deadline-exceeded':
      return 'انتهت مهلة الاتصال بقاعدة البيانات. حاول مجدداً.';
    case 'not-found':
    case 'firestore/not-found':
      return 'العنصر المطلوب غير موجود في قاعدة البيانات.';
    case 'failed-precondition':
    case 'firestore/failed-precondition':
      return 'تعذر تنفيذ الاستعلام في Cloud Firestore. يرجى المحاولة لاحقاً.';
    default:
      if (err?.message && /[\u0600-\u06FF]/.test(err.message)) {
        return err.message;
      }
      return fallback;
  }
}

export function sanitizeImageUrl(url) {
  const raw = String(url || '').trim();
  if (!raw) return '';
  if (raw.startsWith('/images/')) return raw;
  try {
    const parsed = new URL(raw);
    if (parsed.protocol === 'https:' || parsed.protocol === 'http:') return parsed.toString();
  } catch {
    return '';
  }
  return '';
}

export function sanitizeExternalUrl(url) {
  const raw = String(url || '').trim();
  if (!raw) return '';
  try {
    const parsed = new URL(raw);
    if (parsed.protocol === 'https:' || parsed.protocol === 'http:') return parsed.toString();
  } catch {
    return '';
  }
  return '';
}

export function makeSlugId(prefix) {
  const rand = Math.random().toString(36).slice(2, 8);
  return `${prefix}_${Date.now().toString(36)}_${rand}`;
}
