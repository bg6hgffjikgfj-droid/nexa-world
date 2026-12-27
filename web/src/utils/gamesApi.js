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
  db,
  makeSlugId,
  mapFirebaseError,
  requireAdminAuth,
  sanitizeImageUrl,
} from '../firebase';
import { GAME_CATEGORIES, GAME_TEMPLATES } from './gameTemplates';

const GAMES_COLLECTION = 'games';
const GAME_ITEMS_COLLECTION = 'game_items';

const VALID_TEMPLATE_IDS = new Set(GAME_TEMPLATES.map((t) => t.id));
const VALID_ITEM_TYPES = new Set([...VALID_TEMPLATE_IDS, 'odd_one_out']);
const VALID_DIFFICULTIES = new Set(['EASY', 'MEDIUM', 'HARD']);
const HEX_COLOR_RE = /^#[0-9a-fA-F]{6}$/;

const BUILTIN_GAME_TYPE_BY_ID = {
  game_color_focus: 'COLOR_FOCUS',
  game_mental_math: 'MENTAL_MATH',
  game_odd_one_out: 'ODD_ONE_OUT',
  game_sequence_memory: 'SEQUENCE_MEMORY',
  game_word_scramble: 'WORD_SCRAMBLE',
  game_memory: 'MEMORY_MATCH',
  game_riddles: 'RIDDLES',
  game_quick_wit: 'QUICK_WIT',
};

const BUILTIN_ITEM_TYPE_BY_GAME_ID = {
  ODD_ONE_OUT: 'odd_one_out',
  WORD_SCRAMBLE: 'word_scramble',
  RIDDLES: 'riddle',
  QUICK_WIT: 'mcq',
  MEMORY_MATCH: 'memory_match',
};

function cleanText(val, maxLen = 500) {
  return String(val ?? '').trim().slice(0, maxLen);
}

function normalizeGameDoc(id, data = {}) {
  const builtinType = BUILTIN_GAME_TYPE_BY_ID[id] || null;
  return {
    id,
    type: builtinType || String(data.type || id),
    title: String(data.title || ''),
    category: String(data.category || GAME_CATEGORIES[0]),
    description: String(data.description || ''),
    skillTag: String(data.skillTag || 'تحدي ذكي'),
    accentColor: HEX_COLOR_RE.test(String(data.accentColor || '')) ? String(data.accentColor).toUpperCase() : '#06B6D4',
    imageUrl: sanitizeImageUrl(data.imageUrl || ''),
    template: String(data.template || 'mcq'),
    status: data.status === 'published' ? 'published' : 'draft',
    roundSize: Number(data.roundSize) > 0 ? Number(data.roundSize) : 6,
    isCustom: typeof data.isCustom === 'boolean' ? data.isCustom : !builtinType,
    createdAt: String(data.createdAt || ''),
    updatedAt: String(data.updatedAt || ''),
  };
}

function normalizeGameItemDoc(id, data = {}) {
  const payload = data.payload && typeof data.payload === 'object' ? data.payload : {};
  return {
    id,
    gameId: String(data.gameId || ''),
    itemType: String(data.itemType || 'mcq'),
    difficulty: VALID_DIFFICULTIES.has(String(data.difficulty || '').toUpperCase())
      ? String(data.difficulty).toUpperCase()
      : 'EASY',
    status: data.status === 'draft' ? 'draft' : 'published',
    ...payload,
    ...(data.question !== undefined ? { question: data.question } : {}),
    ...(data.options !== undefined ? { options: data.options } : {}),
    ...(data.correctIndex !== undefined ? { correctIndex: data.correctIndex } : {}),
    ...(data.answer !== undefined ? { answer: data.answer } : {}),
    ...(data.hint !== undefined ? { hint: data.hint } : {}),
    ...(data.word !== undefined ? { word: data.word } : {}),
    ...(data.clue !== undefined ? { clue: data.clue } : {}),
    ...(data.topic !== undefined ? { topic: data.topic } : {}),
    ...(data.symbol !== undefined ? { symbol: data.symbol } : {}),
    ...(data.label !== undefined ? { label: data.label } : {}),
    ...(data.prompt !== undefined ? { prompt: data.prompt } : {}),
    ...(data.items !== undefined ? { items: data.items } : {}),
    ...(data.oddIndex !== undefined ? { oddIndex: data.oddIndex } : {}),
    ...(data.hints !== undefined ? { hints: data.hints } : {}),
    ...(data.explanation !== undefined ? { explanation: data.explanation } : {}),
    payload,
    isRemote: true,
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

function groupItemsByGame(items) {
  const map = {};
  for (const item of items) {
    if (!item?.gameId) continue;
    if (!map[item.gameId]) map[item.gameId] = [];
    map[item.gameId].push(item);
  }
  return map;
}

function validateGameInput(body, existing = null) {
  const title = cleanText(body?.title ?? existing?.title, 120);
  if (title.length < 2) {
    throw new Error('اسم اللعبة يجب أن يكون حرفين على الأقل.');
  }
  const description = cleanText(body?.description ?? existing?.description, 320);
  if (description.length < 6) {
    throw new Error('وصف اللعبة يجب أن يكون 6 أحرف على الأقل.');
  }
  const categoryRaw = cleanText(body?.category ?? existing?.category, 80);
  const category = GAME_CATEGORIES.includes(categoryRaw) ? categoryRaw : GAME_CATEGORIES[0];
  const skillTag = cleanText(body?.skillTag ?? existing?.skillTag ?? 'تحدي ذكي', 40) || 'تحدي ذكي';
  const colorRaw = cleanText(body?.accentColor ?? existing?.accentColor ?? '#06B6D4', 10);
  const accentColor = HEX_COLOR_RE.test(colorRaw) ? colorRaw.toUpperCase() : '#06B6D4';
  const template = existing ? existing.template : cleanText(body?.template, 32);
  if (!VALID_TEMPLATE_IDS.has(template)) {
    throw new Error('قالب اللعبة غير صالح.');
  }
  const status = (body?.status ?? existing?.status) === 'published' ? 'published' : 'draft';
  const rawRound = Number(body?.roundSize ?? existing?.roundSize ?? 6);
  const roundSize = Number.isFinite(rawRound) ? Math.min(20, Math.max(2, Math.round(rawRound))) : 6;
  const rawImageUrl = body?.imageUrl !== undefined
    ? cleanText(body.imageUrl, 500)
    : cleanText(existing?.imageUrl, 500);
  const imageUrl = sanitizeImageUrl(rawImageUrl);
  if (rawImageUrl && !imageUrl) {
    throw new Error('رابط صورة اللعبة غير صالح. استخدم رابطاً يبدأ بـ https:// أو http:// أو /images/.');
  }
  return { title, description, category, skillTag, accentColor, imageUrl, template, status, roundSize };
}

function validateGameItemPayload(itemType, rawPayload) {
  if (!VALID_ITEM_TYPES.has(itemType)) {
    throw new Error('نوع العنصر غير مدعوم.');
  }
  const p = rawPayload && typeof rawPayload === 'object' ? rawPayload : {};

  if (itemType === 'mcq') {
    const question = cleanText(p.question, 400);
    const options = Array.isArray(p.options)
      ? p.options.map((o) => cleanText(o, 160)).filter(Boolean).slice(0, 4)
      : [];
    const correctIndex = Number(p.correctIndex);
    const explanation = cleanText(p.explanation, 400);
    if (question.length < 3) throw new Error('اكتب نص السؤال (3 أحرف على الأقل).');
    if (options.length < 2) throw new Error('أضف خيارين على الأقل للسؤال.');
    if (!Number.isInteger(correctIndex) || correctIndex < 0 || correctIndex >= options.length) {
      throw new Error('اختر الإجابة الصحيحة من ضمن الخيارات المضافة.');
    }
    return { question, options, correctIndex, explanation };
  }

  if (itemType === 'true_false') {
    const question = cleanText(p.question, 400);
    const answer = Boolean(p.answer);
    const explanation = cleanText(p.explanation, 400);
    if (question.length < 4) throw new Error('اكتب العبارة أو السؤال (4 أحرف على الأقل).');
    return { question, answer, explanation };
  }

  if (itemType === 'riddle') {
    const question = cleanText(p.question, 500);
    const answer = cleanText(p.answer, 120);
    const hint = cleanText(p.hint, 260);
    const explanation = cleanText(p.explanation, 400);
    if (question.length < 5) throw new Error('اكتب نص اللغز (5 أحرف على الأقل).');
    if (answer.length < 1) throw new Error('اكتب إجابة اللغز.');
    return { question, answer, hint, explanation };
  }

  if (itemType === 'word_scramble') {
    const word = cleanText(p.word, 40).replace(/\s+/g, '');
    const clue = cleanText(p.clue, 260);
    const topic = cleanText(p.topic, 60) || 'عام';
    if (Array.from(word).length < 2) throw new Error('الكلمة يجب أن تتكون من حرفين على الأقل.');
    if (clue.length < 3) throw new Error('اكتب تلميحاً مناسباً للكلمة.');
    return { word, clue, topic };
  }

  if (itemType === 'memory_match') {
    const symbol = cleanText(p.symbol, 24);
    const label = cleanText(p.label, 40);
    if (!symbol) throw new Error('أدخل رمزاً أو إيموجي أو كلمة قصيرة للبطاقة.');
    return { symbol, label: label || symbol };
  }

  if (itemType === 'odd_one_out') {
    const prompt = cleanText(p.prompt, 260) || 'اختر العنصر المختلف عن المجموعة:';
    const items = Array.isArray(p.items)
      ? p.items.map((x) => cleanText(x, 100)).filter(Boolean).slice(0, 4)
      : [];
    const oddIndex = Number(p.oddIndex);
    const explanation = cleanText(p.explanation, 400);
    if (items.length !== 4) throw new Error('أدخل 4 عناصر بالضبط لسؤال اكتشف المختلف.');
    if (!Number.isInteger(oddIndex) || oddIndex < 0 || oddIndex > 3) {
      throw new Error('حدد رقم العنصر المختلف (من 1 إلى 4).');
    }
    return { prompt, items, oddIndex, explanation };
  }

  if (itemType === 'word_hints') {
    const word = cleanText(p.word, 60);
    const hints = Array.isArray(p.hints)
      ? p.hints.map((h) => cleanText(h, 240)).filter(Boolean).slice(0, 5)
      : [];
    const explanation = cleanText(p.explanation, 400);
    if (word.length < 2) throw new Error('اكتب الكلمة المطلوبة (حرفين على الأقل).');
    if (hints.length < 1) throw new Error('أضف تلميحاً واحداً على الأقل.');
    return { word, hints, explanation };
  }

  throw new Error('نوع العنصر غير صالح.');
}

/**
 * Real-time public subscription to published games in Cloud Firestore.
 */
export function subscribePublicGames(onData, onError) {
  const q = query(collection(db, GAMES_COLLECTION), where('status', '==', 'published'));
  return onSnapshot(
    q,
    (snapshot) => {
      const games = sortByCreatedDesc(snapshot.docs.map((d) => normalizeGameDoc(d.id, d.data())));
      onData(games);
    },
    (err) => {
      if (typeof onError === 'function') {
        onError(new Error(mapFirebaseError(err, 'تعذر تحميل الألعاب من قاعدة البيانات.')));
      }
    }
  );
}

export async function fetchPublicGamesData({ throwOnError = false } = {}) {
  try {
    const q = query(collection(db, GAMES_COLLECTION), where('status', '==', 'published'));
    const snapshot = await getDocs(q);
    const games = sortByCreatedDesc(snapshot.docs.map((d) => normalizeGameDoc(d.id, d.data())));
    return { games, itemsByGame: {} };
  } catch (err) {
    if (throwOnError) {
      throw new Error(mapFirebaseError(err, 'تعذر تحميل بيانات الألعاب من قاعدة البيانات.'));
    }
    return { games: [], itemsByGame: {} };
  }
}

export async function fetchPublicGameItems(gameId, { throwOnError = false } = {}) {
  const key = String(gameId || '').trim();
  if (!key) return [];
  try {
    const q = query(collection(db, GAME_ITEMS_COLLECTION), where('gameId', '==', key));
    const snapshot = await getDocs(q);
    const items = snapshot.docs
      .map((d) => normalizeGameItemDoc(d.id, d.data()))
      .filter((item) => item.status === 'published');
    return sortByCreatedDesc(items);
  } catch (err) {
    if (throwOnError) {
      throw new Error(mapFirebaseError(err, 'تعذر تحميل عناصر اللعبة من قاعدة البيانات.'));
    }
    return [];
  }
}

export async function fetchAdminGamesData() {
  requireAdminAuth();
  try {
    const [gamesSnap, itemsSnap] = await Promise.all([
      getDocs(collection(db, GAMES_COLLECTION)),
      getDocs(collection(db, GAME_ITEMS_COLLECTION)),
    ]);
    const games = sortByCreatedDesc(gamesSnap.docs.map((d) => normalizeGameDoc(d.id, d.data())));
    const items = sortByCreatedDesc(itemsSnap.docs.map((d) => normalizeGameItemDoc(d.id, d.data())));
    return { games, itemsByGame: groupItemsByGame(items) };
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر جلب الألعاب ومحتواها من قاعدة البيانات.'));
  }
}

export async function createCustomGame(_token, payload) {
  requireAdminAuth();
  const valid = validateGameInput(payload);
  const nowIso = new Date().toISOString();
  const id = makeSlugId('game');
  const record = {
    ...valid,
    type: id,
    isCustom: true,
    createdAt: nowIso,
    updatedAt: nowIso,
  };
  try {
    await setDoc(doc(db, GAMES_COLLECTION, id), record);
    return normalizeGameDoc(id, record);
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر إنشاء اللعبة الجديدة في قاعدة البيانات.'));
  }
}

export async function updateCustomGame(_token, id, payload) {
  requireAdminAuth();
  const cleanId = String(id || '').trim();
  if (!cleanId) throw new Error('معرّف اللعبة غير صالح.');
  try {
    const existingSnap = await getDoc(doc(db, GAMES_COLLECTION, cleanId));
    const existing = existingSnap.exists() ? normalizeGameDoc(cleanId, existingSnap.data()) : null;
    if (!existing) throw new Error('اللعبة غير موجودة.');
    const valid = validateGameInput(payload, existing);
    const updates = { ...valid, updatedAt: new Date().toISOString() };
    await updateDoc(doc(db, GAMES_COLLECTION, cleanId), updates);
    return normalizeGameDoc(cleanId, { ...existing, ...updates });
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر تحديث بيانات اللعبة.'));
  }
}

export async function deleteCustomGame(_token, id) {
  requireAdminAuth();
  const cleanId = String(id || '').trim();
  if (!cleanId) throw new Error('معرّف اللعبة غير صالح.');
  try {
    const itemsSnap = await getDocs(query(collection(db, GAME_ITEMS_COLLECTION), where('gameId', '==', cleanId)));
    const batch = writeBatch(db);
    for (const itemDoc of itemsSnap.docs) {
      batch.delete(itemDoc.ref);
    }
    batch.delete(doc(db, GAMES_COLLECTION, cleanId));
    await batch.commit();
    return { deleted: true, id: cleanId };
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر حذف اللعبة من قاعدة البيانات.'));
  }
}

export async function createGameItem(_token, payload) {
  requireAdminAuth();
  const gameId = cleanText(payload?.gameId, 120);
  if (!gameId) throw new Error('معرّف اللعبة غير صالح.');

  let itemType = BUILTIN_ITEM_TYPE_BY_GAME_ID[gameId] || null;
  if (!itemType) {
    const gameSnap = await getDoc(doc(db, GAMES_COLLECTION, gameId));
    if (!gameSnap.exists()) throw new Error('اللعبة غير موجودة في قاعدة البيانات.');
    itemType = String(gameSnap.data()?.template || '');
  }

  const validPayload = validateGameItemPayload(itemType, payload?.payload);
  const difficulty = VALID_DIFFICULTIES.has(String(payload?.difficulty || '').toUpperCase())
    ? String(payload.difficulty).toUpperCase()
    : 'EASY';
  const status = payload?.status === 'draft' ? 'draft' : 'published';
  const nowIso = new Date().toISOString();
  const id = makeSlugId('gi');
  const record = {
    gameId,
    itemType,
    difficulty,
    status,
    payload: validPayload,
    ...validPayload,
    createdAt: nowIso,
    updatedAt: nowIso,
  };

  try {
    await setDoc(doc(db, GAME_ITEMS_COLLECTION, id), record);
    return normalizeGameItemDoc(id, record);
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر إضافة العنصر إلى اللعبة.'));
  }
}

export async function updateGameItem(_token, id, payload) {
  requireAdminAuth();
  const cleanId = String(id || '').trim();
  if (!cleanId) throw new Error('معرّف العنصر غير صالح.');
  try {
    const existingSnap = await getDoc(doc(db, GAME_ITEMS_COLLECTION, cleanId));
    if (!existingSnap.exists()) throw new Error('العنصر غير موجود في قاعدة البيانات.');
    const existing = normalizeGameItemDoc(cleanId, existingSnap.data());
    const validPayload = validateGameItemPayload(existing.itemType, payload?.payload);
    const difficulty = VALID_DIFFICULTIES.has(String(payload?.difficulty || existing.difficulty).toUpperCase())
      ? String(payload?.difficulty || existing.difficulty).toUpperCase()
      : existing.difficulty;
    const status = payload?.status === 'draft' ? 'draft' : 'published';
    const updates = {
      difficulty,
      status,
      payload: validPayload,
      ...validPayload,
      updatedAt: new Date().toISOString(),
    };
    await updateDoc(doc(db, GAME_ITEMS_COLLECTION, cleanId), updates);
    return normalizeGameItemDoc(cleanId, { ...existing, ...updates });
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر تعديل العنصر.'));
  }
}

export async function deleteGameItem(_token, id) {
  requireAdminAuth();
  const cleanId = String(id || '').trim();
  if (!cleanId) throw new Error('معرّف العنصر غير صالح.');
  try {
    await deleteDoc(doc(db, GAME_ITEMS_COLLECTION, cleanId));
    return { deleted: true, id: cleanId };
  } catch (err) {
    throw new Error(mapFirebaseError(err, 'تعذر حذف العنصر.'));
  }
}
