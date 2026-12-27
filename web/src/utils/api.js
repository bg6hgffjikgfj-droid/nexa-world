import {
  signInWithEmailAndPassword,
  signOut,
} from 'firebase/auth';
import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  onSnapshot,
  query,
  setDoc,
  updateDoc,
  where,
  writeBatch,
} from 'firebase/firestore';
import {
  ADMIN_EMAIL,
  auth,
  db,
  isAdminUser,
  makeSlugId,
  mapFirebaseError,
  requireAdminAuth,
  sanitizeImageUrl,
} from '../firebase';
import { ARTICLE_CATEGORIES } from './articleCategories';

const ARTICLES_COLLECTION = 'articles';
const GAMES_COLLECTION = 'games';
const GAME_ITEMS_COLLECTION = 'game_items';

const BUILTIN_TEMPLATE_MAP = {
  COLOR_FOCUS: 'mcq',
  MENTAL_MATH: 'mcq',
  ODD_ONE_OUT: 'mcq',
  SEQUENCE_MEMORY: 'memory_match',
  WORD_SCRAMBLE: 'word_scramble',
  MEMORY_MATCH: 'memory_match',
  RIDDLES: 'riddle',
  QUICK_WIT: 'mcq',
};

const VALID_DIFFICULTIES = new Set(['EASY', 'MEDIUM', 'HARD']);

function cleanText(val, maxLen = 500) {
  return String(val ?? '').trim().slice(0, maxLen);
}

function estimateReadMinutes(bodyText) {
  const words = String(bodyText || '').trim().split(/\s+/).filter(Boolean).length;
  return Math.max(1, Math.ceil(words / 180));
}

function parseArticleBody(rawBody) {
  const blocks = String(rawBody || '')
    .split(/\n{2,}/)
    .map((b) => b.trim())
    .filter(Boolean);

  const paragraphs = [];
  const sections = [];
  let currentHeading = null;
  let currentLines = [];

  for (const block of blocks) {
    if (block.startsWith('## ')) {
      if (currentHeading !== null) {
        sections.push({ heading: currentHeading, body: currentLines.join('\n\n') });
      }
      currentHeading = block.slice(3).trim();
      currentLines = [];
    } else if (currentHeading !== null) {
      currentLines.push(block);
    } else {
      paragraphs.push(block);
    }
  }
  if (currentHeading !== null) {
    sections.push({ heading: currentHeading, body: currentLines.join('\n\n') });
  }
  return { paragraphs, sections };
}

function buildArticleBodyFromParts(article) {
  const parts = [];
  if (Array.isArray(article.paragraphs)) {
    for (const p of article.paragraphs) {
      const text = String(p || '').trim();
      if (text) parts.push(text);
    }
  }
  if (Array.isArray(article.sections)) {
    for (const sec of article.sections) {
      const heading = String(sec?.heading || '').trim();
      const body = String(sec?.body || '').trim();
      if (heading && body) {
        parts.push(`## ${heading}\n\n${body}`);
      } else if (body) {
        parts.push(body);
      }
    }
  }
  const takeaway = String(article.keyTakeaway || '').trim();
  if (takeaway) {
    parts.push(`## الخلاصة\n\n${takeaway}`);
  }
  return parts.join('\n\n');
}

function normalizeArticleDoc(id, data = {}) {
  const rawBody = String(data.body || '');
  const parsed = rawBody ? parseArticleBody(rawBody) : { paragraphs: [], sections: [] };
  const hasStoredParagraphs = Array.isArray(data.paragraphs) && data.paragraphs.length > 0;
  const hasStoredSections = Array.isArray(data.sections) && data.sections.length > 0;

  return {
    id,
    title: String(data.title || ''),
    category: String(data.category || data.categoryTitle || 'عام'),
    categoryId: String(data.categoryId || ''),
    summary: String(data.summary || ''),
    body: rawBody,
    readMinutes: Number(data.readMinutes) > 0 ? Number(data.readMinutes) : estimateReadMinutes(rawBody),
    publishDate: String(data.publishDate || ''),
    status: data.status === 'published' ? 'published' : 'draft',
    imageUrl: sanitizeImageUrl(data.imageUrl || ''),
    imageKey: String(data.imageKey || ''),
    paragraphs: hasStoredParagraphs ? data.paragraphs : parsed.paragraphs,
    sections: hasStoredSections ? data.sections : parsed.sections,
    keyTakeaway: String(data.keyTakeaway || ''),
    relatedQuizIds: Array.isArray(data.relatedQuizIds) ? data.relatedQuizIds : [],
    isRemote: true,
    createdAt: String(data.createdAt || ''),
    updatedAt: String(data.updatedAt || ''),
  };
}

function sortArticlesDesc(list) {
  return [...list].sort((a, b) => {
    const dCmp = String(b.publishDate || '').localeCompare(String(a.publishDate || ''));
    if (dCmp !== 0) return dCmp;
    const cCmp = String(b.createdAt || '').localeCompare(String(a.createdAt || ''));
    if (cCmp !== 0) return cCmp;
    return String(a.id || '').localeCompare(String(b.id || ''));
  });
}

function validateArticlePayload(payload) {
  const title = cleanText(payload?.title, 180);
  if (title.length < 3) {
    throw new Error('العنوان يجب أن يكون 3 أحرف على الأقل.');
  }
  const categoryId = cleanText(payload?.categoryId, 80);
  const category = ARTICLE_CATEGORIES.find((c) => c.id === categoryId);
  if (!category) {
    throw new Error('التصنيف المختار غير صالح.');
  }
  const summary = cleanText(payload?.summary, 500);
  if (summary.length < 10) {
    throw new Error('الملخص القصير يجب أن يكون 10 أحرف على الأقل.');
  }
  const body = String(payload?.body || '').trim();
  if (body.length < 20) {
    throw new Error('نص المقال يجب أن يكون 20 حرفاً على الأقل.');
  }
  const status = payload?.status === 'published' ? 'published' : 'draft';
  const rawImageUrl = cleanText(payload?.imageUrl, 500);
  const imageUrl = sanitizeImageUrl(rawImageUrl);
  if (rawImageUrl && !imageUrl) {
    throw new Error('رابط صورة المقال غير صالح. استخدم رابطاً يبدأ بـ https:// أو http:// أو /images/.');
  }
  const imageKey = cleanText(payload?.imageKey, 40);
  const parsed = parseArticleBody(body);

  return {
    title,
    categoryId: category.id,
    category: category.title,
    summary,
    body,
    paragraphs: parsed.paragraphs,
    sections: parsed.sections,
    status,
    imageUrl,
    imageKey,
    readMinutes: estimateReadMinutes(body),
  };
}

/**
 * Real-time public subscription to published articles in Cloud Firestore.
 * Uses a single-field where clause + client sorting to avoid requiring composite indexes.
 */
export function subscribePublishedArticles(onData, onError) {
  const q = query(collection(db, ARTICLES_COLLECTION), where('status', '==', 'published'));
  return onSnapshot(
    q,
    (snapshot) => {
      const list = snapshot.docs.map((d) => normalizeArticleDoc(d.id, d.data()));
      onData(sortArticlesDesc(list));
    },
    (err) => {
      if (typeof onError === 'function') {
        onError(new Error(mapFirebaseError(err, 'تعذر تحميل المقالات من قاعدة البيانات.')));
      }
    }
  );
}

export async function fetchPublishedArticles({ throwOnError = false } = {}) {
  try {
    const q = query(collection(db, ARTICLES_COLLECTION), where('status', '==', 'published'));
    const snapshot = await getDocs(q);
    return sortArticlesDesc(snapshot.docs.map((d) => normalizeArticleDoc(d.id, d.data())));
  } catch (err) {
    if (throwOnError) {
      throw new Error(mapFirebaseError(err, 'تعذر تحميل المقالات من قاعدة البيانات.'));
    }
    return [];
  }
}

export async function fetchArticleById(id) {
  const cleanId = String(id || '').trim();
  if (!cleanId) {
    throw new Error('معرّف المقال غير صالح.');
  }
  try {
    const snap = await getDoc(doc(db, ARTICLES_COLLECTION, cleanId));
    if (!snap.exists()) {
      const err = new Error('المقال غير موجود.');
      err.status = 404;
      throw err;
    }
    const article = normalizeArticleDoc(snap.id, snap.data());
    if (article.status !== 'published' && !isAdminUser(auth.currentUser)) {
      const err = new Error('المقال غير متاح حالياً.');
      err.status = 404;
      throw err;
    }
    return article;
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر تحميل تفاصيل المقال.'));
  }
}

export async function loginAdmin(email, password) {
  const cleanEmail = String(email || '').trim().toLowerCase();
  if (!cleanEmail) {
    throw new Error('يرجى إدخال البريد الإلكتروني.');
  }
  if (!password) {
    throw new Error('يرجى إدخال كلمة السر.');
  }
  if (cleanEmail !== ADMIN_EMAIL.toLowerCase()) {
    throw new Error('هذا البريد الإلكتروني غير مصرح له بالدخول إلى لوحة الإدارة.');
  }
  try {
    const cred = await signInWithEmailAndPassword(auth, cleanEmail, password);
    if (!isAdminUser(cred.user)) {
      await signOut(auth);
      throw new Error('هذا الحساب غير مصرح له بإدارة المحتوى.');
    }
    return cred.user;
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'فشل تسجيل الدخول. تحقق من البريد الإلكتروني وكلمة السر.'));
  }
}

export async function logoutAdmin() {
  try {
    await signOut(auth);
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر تسجيل الخروج. حاول مجدداً.'));
  }
}

export async function fetchAdminArticles() {
  requireAdminAuth();
  try {
    const snapshot = await getDocs(collection(db, ARTICLES_COLLECTION));
    return sortArticlesDesc(snapshot.docs.map((d) => normalizeArticleDoc(d.id, d.data())));
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر جلب المقالات من قاعدة البيانات.'));
  }
}

export async function createArticle(_token, payload) {
  requireAdminAuth();
  const valid = validateArticlePayload(payload);
  const nowIso = new Date().toISOString();
  const publishDate = nowIso.slice(0, 10);
  const id = makeSlugId('art');
  const record = {
    ...valid,
    keyTakeaway: '',
    relatedQuizIds: [],
    publishDate,
    createdAt: nowIso,
    updatedAt: nowIso,
  };
  try {
    await setDoc(doc(db, ARTICLES_COLLECTION, id), record);
    return normalizeArticleDoc(id, record);
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر حفظ المقال الجديد في قاعدة البيانات.'));
  }
}

export async function updateArticle(_token, id, payload) {
  requireAdminAuth();
  const cleanId = String(id || '').trim();
  if (!cleanId) throw new Error('معرّف المقال غير صالح.');
  const valid = validateArticlePayload(payload);
  const nowIso = new Date().toISOString();
  const updates = {
    ...valid,
    updatedAt: nowIso,
  };
  try {
    await updateDoc(doc(db, ARTICLES_COLLECTION, cleanId), updates);
    const updatedSnap = await getDoc(doc(db, ARTICLES_COLLECTION, cleanId));
    return normalizeArticleDoc(cleanId, updatedSnap.exists() ? updatedSnap.data() : updates);
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر تحديث المقال في قاعدة البيانات.'));
  }
}

export async function deleteArticle(_token, id) {
  requireAdminAuth();
  const cleanId = String(id || '').trim();
  if (!cleanId) throw new Error('معرّف المقال غير صالح.');
  try {
    await deleteDoc(doc(db, ARTICLES_COLLECTION, cleanId));
    return { deleted: true, id: cleanId };
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر حذف المقال من قاعدة البيانات.'));
  }
}

function normalizeDifficulty(value) {
  const upper = String(value || 'EASY').trim().toUpperCase();
  return VALID_DIFFICULTIES.has(upper) ? upper : 'EASY';
}

async function commitBatchedWrites(ops) {
  const CHUNK_SIZE = 400; // safely below Firestore 500-write batch limit
  for (let i = 0; i < ops.length; i += CHUNK_SIZE) {
    const batch = writeBatch(db);
    for (const op of ops.slice(i, i + CHUNK_SIZE)) {
      batch.set(op.ref, op.data);
    }
    await batch.commit();
  }
}

/**
 * Admin-only one-click idempotent migration of bundled articles.json & games.json
 * into Cloud Firestore using original IDs so repeated runs never create duplicates.
 * Dynamically imported so regular visitors never download these JSON files.
 */
export async function seedEmbeddedData() {
  requireAdminAuth();
  try {
    const [{ default: articlesData }, { default: gamesData }] = await Promise.all([
      import('../data/articles.json'),
      import('../data/games.json'),
    ]);

    const nowIso = new Date().toISOString();
    const todayIso = nowIso.slice(0, 10);
    const ops = [];

    const embeddedArticles = Array.isArray(articlesData?.articles) ? articlesData.articles : [];
    let articlesCount = 0;
    for (const art of embeddedArticles) {
      if (!art || !art.id || !art.title) continue;
      const body = buildArticleBodyFromParts(art);
      const readMinutes = Number.isFinite(Number(art.readMinutes)) && Number(art.readMinutes) > 0
        ? Math.round(Number(art.readMinutes))
        : estimateReadMinutes(body);

      ops.push({
        ref: doc(db, ARTICLES_COLLECTION, String(art.id)),
        data: {
          title: String(art.title),
          categoryId: String(art.categoryId || ''),
          category: String(art.category || 'عام'),
          summary: String(art.summary || ''),
          body,
          paragraphs: Array.isArray(art.paragraphs) ? art.paragraphs.map(String) : [],
          sections: Array.isArray(art.sections)
            ? art.sections.map((s) => ({ heading: String(s?.heading || ''), body: String(s?.body || '') }))
            : [],
          keyTakeaway: String(art.keyTakeaway || ''),
          relatedQuizIds: Array.isArray(art.relatedQuizIds) ? art.relatedQuizIds.map(String) : [],
          imageUrl: sanitizeImageUrl(art.imageUrl || ''),
          imageKey: String(art.imageKey || ''),
          readMinutes,
          status: 'published',
          publishDate: String(art.publishDate || todayIso),
          createdAt: String(art.publishDate ? `${art.publishDate}T00:00:00.000Z` : nowIso),
          updatedAt: nowIso,
        },
      });
      articlesCount += 1;
    }

    const embeddedGames = Array.isArray(gamesData?.gameItems) ? gamesData.gameItems : [];
    let gamesCount = 0;
    for (const g of embeddedGames) {
      if (!g || !g.id || !g.title) continue;
      ops.push({
        ref: doc(db, GAMES_COLLECTION, String(g.id)),
        data: {
          type: String(g.type || g.id),
          title: String(g.title),
          category: String(g.category || 'ألعاب الذكاء والتركيز'),
          description: String(g.description || ''),
          skillTag: String(g.skillTag || 'تحدي ذكي'),
          accentColor: String(g.accentColor || '#06B6D4'),
          imageUrl: sanitizeImageUrl(g.imageUrl || ''),
          template: BUILTIN_TEMPLATE_MAP[g.type] || 'mcq',
          status: 'published',
          roundSize: 6,
          isCustom: false,
          createdAt: nowIso,
          updatedAt: nowIso,
        },
      });
      gamesCount += 1;
    }

    let gameItemsCount = 0;
    const pushItem = (id, gameId, itemType, difficulty, payload) => {
      ops.push({
        ref: doc(db, GAME_ITEMS_COLLECTION, String(id)),
        data: {
          gameId,
          itemType,
          difficulty: normalizeDifficulty(difficulty),
          status: 'published',
          payload,
          ...payload,
          createdAt: nowIso,
          updatedAt: nowIso,
        },
      });
      gameItemsCount += 1;
    };

    for (const item of gamesData?.wordScrambles || []) {
      if (!item?.id) continue;
      pushItem(item.id, 'WORD_SCRAMBLE', 'word_scramble', item.difficulty, {
        word: String(item.word || ''),
        clue: String(item.clue || ''),
        topic: String(item.topic || 'عام'),
      });
    }

    for (const item of gamesData?.riddles || []) {
      if (!item?.id) continue;
      pushItem(item.id, 'RIDDLES', 'riddle', item.difficulty, {
        question: String(item.question || ''),
        hint: String(item.hint || ''),
        answer: String(item.answer || ''),
        explanation: String(item.explanation || ''),
      });
    }

    for (const item of gamesData?.quickWit || []) {
      if (!item?.id) continue;
      pushItem(item.id, 'QUICK_WIT', 'mcq', item.difficulty, {
        question: String(item.question || ''),
        options: Array.isArray(item.options) ? item.options.map(String) : [],
        correctIndex: Number.isInteger(item.correctIndex) ? item.correctIndex : 0,
        explanation: String(item.explanation || ''),
      });
    }

    for (const item of gamesData?.oddOneOut || []) {
      if (!item?.id) continue;
      pushItem(item.id, 'ODD_ONE_OUT', 'odd_one_out', item.difficulty, {
        prompt: String(item.prompt || 'اختر العنصر المختلف عن المجموعة:'),
        items: Array.isArray(item.items) ? item.items.map(String) : [],
        oddIndex: Number.isInteger(item.oddIndex) ? item.oddIndex : 0,
        explanation: String(item.explanation || ''),
      });
    }

    await commitBatchedWrites(ops);

    return {
      seeded: true,
      articles: articlesCount,
      games: gamesCount,
      game_items: gameItemsCount,
    };
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر ترحيل البيانات إلى Cloud Firestore.'));
  }
}
