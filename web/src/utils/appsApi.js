import {
  collection,
  deleteDoc,
  doc,
  getDocs,
  onSnapshot,
  query,
  setDoc,
  updateDoc,
  where,
} from 'firebase/firestore';
import {
  db,
  makeSlugId,
  mapFirebaseError,
  requireAdminAuth,
  sanitizeExternalUrl,
  sanitizeImageUrl,
} from '../firebase';

const APPS_COLLECTION = 'apps';

function cleanText(val, maxLen = 500) {
  return String(val ?? '').trim().slice(0, maxLen);
}

function normalizeAppDoc(id, data = {}) {
  return {
    id,
    name: String(data.name || ''),
    description: String(data.description || ''),
    category: String(data.category || 'عام'),
    imageUrl: sanitizeImageUrl(data.imageUrl || ''),
    downloadUrl: sanitizeExternalUrl(data.downloadUrl || ''),
    status: data.status === 'draft' ? 'draft' : 'published',
    createdAt: String(data.createdAt || ''),
    updatedAt: String(data.updatedAt || ''),
  };
}

function sortByCreatedDesc(list) {
  return [...list].sort((a, b) => {
    const cCmp = String(b.createdAt || '').localeCompare(String(a.createdAt || ''));
    if (cCmp !== 0) return cCmp;
    return String(a.id || '').localeCompare(String(b.id || ''));
  });
}

function validateAppPayload(payload) {
  const name = cleanText(payload?.name, 120);
  if (name.length < 2) {
    throw new Error('اسم التطبيق يجب أن يكون حرفين على الأقل.');
  }
  const description = cleanText(payload?.description, 500);
  if (description.length < 6) {
    throw new Error('وصف التطبيق يجب أن يكون 6 أحرف على الأقل.');
  }
  const category = cleanText(payload?.category, 80) || 'عام';
  const rawImageUrl = cleanText(payload?.imageUrl, 500);
  const imageUrl = sanitizeImageUrl(rawImageUrl);
  if (rawImageUrl && !imageUrl) {
    throw new Error('رابط صورة التطبيق غير صالح. استخدم رابطاً يبدأ بـ https:// أو http:// أو /images/.');
  }
  const rawDownloadUrl = cleanText(payload?.downloadUrl, 500);
  const downloadUrl = sanitizeExternalUrl(rawDownloadUrl);
  if (!downloadUrl) {
    throw new Error('رابط التحميل غير صالح. يجب أن يبدأ بـ https:// أو http://.');
  }
  const status = payload?.status === 'draft' ? 'draft' : 'published';
  return { name, description, category, imageUrl, downloadUrl, status };
}

/**
 * Real-time public subscription to published apps in Cloud Firestore.
 */
export function subscribePublicApps(onData, onError) {
  const q = query(collection(db, APPS_COLLECTION), where('status', '==', 'published'));
  return onSnapshot(
    q,
    (snapshot) => {
      const list = sortByCreatedDesc(snapshot.docs.map((d) => normalizeAppDoc(d.id, d.data())));
      onData(list);
    },
    (err) => {
      if (typeof onError === 'function') {
        onError(new Error(mapFirebaseError(err, 'تعذر تحميل التطبيقات من قاعدة البيانات.')));
      }
    }
  );
}

export async function fetchPublicApps({ throwOnError = false } = {}) {
  try {
    const q = query(collection(db, APPS_COLLECTION), where('status', '==', 'published'));
    const snapshot = await getDocs(q);
    return sortByCreatedDesc(snapshot.docs.map((d) => normalizeAppDoc(d.id, d.data())));
  } catch (err) {
    if (throwOnError) {
      throw new Error(mapFirebaseError(err, 'تعذر تحميل التطبيقات من قاعدة البيانات.'));
    }
    return [];
  }
}

export async function fetchAdminApps() {
  requireAdminAuth();
  try {
    const snapshot = await getDocs(collection(db, APPS_COLLECTION));
    return sortByCreatedDesc(snapshot.docs.map((d) => normalizeAppDoc(d.id, d.data())));
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر جلب التطبيقات من قاعدة البيانات.'));
  }
}

export async function createApp(_token, payload) {
  requireAdminAuth();
  const valid = validateAppPayload(payload);
  const nowIso = new Date().toISOString();
  const id = makeSlugId('app');
  const record = { ...valid, createdAt: nowIso, updatedAt: nowIso };
  try {
    await setDoc(doc(db, APPS_COLLECTION, id), record);
    return normalizeAppDoc(id, record);
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر إضافة التطبيق الجديد في قاعدة البيانات.'));
  }
}

export async function updateApp(_token, id, payload) {
  requireAdminAuth();
  const cleanId = String(id || '').trim();
  if (!cleanId) throw new Error('معرّف التطبيق غير صالح.');
  const valid = validateAppPayload(payload);
  const nowIso = new Date().toISOString();
  const updates = { ...valid, updatedAt: nowIso };
  try {
    await updateDoc(doc(db, APPS_COLLECTION, cleanId), updates);
    return normalizeAppDoc(cleanId, { ...updates });
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر تحديث بيانات التطبيق.'));
  }
}

export async function deleteApp(_token, id) {
  requireAdminAuth();
  const cleanId = String(id || '').trim();
  if (!cleanId) throw new Error('معرّف التطبيق غير صالح.');
  try {
    await deleteDoc(doc(db, APPS_COLLECTION, cleanId));
    return { deleted: true, id: cleanId };
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر حذف التطبيق من قاعدة البيانات.'));
  }
}
