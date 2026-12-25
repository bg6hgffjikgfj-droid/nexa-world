import { sanitizeImageUrl } from './_utils.js';

export const GAME_TEMPLATES = [
  { id: 'mcq', label: 'اختبار اختيار من متعدد' },
  { id: 'true_false', label: 'صح أم خطأ' },
  { id: 'riddle', label: 'لغز وإجابة' },
  { id: 'word_scramble', label: 'ترتيب حروف كلمة' },
  { id: 'memory_match', label: 'مطابقة بطاقات ذاكرة' },
  { id: 'word_hints', label: 'تخمين كلمة من تلميحات' },
];

export const VALID_TEMPLATE_IDS = new Set(GAME_TEMPLATES.map((t) => t.id));
export const VALID_ITEM_TYPES = new Set([...VALID_TEMPLATE_IDS, 'odd_one_out']);
export const VALID_DIFFICULTIES = new Set(['EASY', 'MEDIUM', 'HARD']);

export const GAME_CATEGORIES = [
  'ألعاب الذكاء والتركيز',
  'ألعاب الكلمات والألغاز',
];

export const BUILTIN_MANAGEABLE_GAMES = {
  ODD_ONE_OUT: { itemType: 'odd_one_out', title: 'اكتشف المختلف' },
  WORD_SCRAMBLE: { itemType: 'word_scramble', title: 'ترتيب الحروف' },
  RIDDLES: { itemType: 'riddle', title: 'تحدي الألغاز الذكية' },
  QUICK_WIT: { itemType: 'mcq', title: 'سرعة البديهة' },
  MEMORY_MATCH: { itemType: 'memory_match', title: 'مطابقة الذاكرة' },
};

export const BUILTIN_GAME_TYPE_BY_ID = {
  game_color_focus: 'COLOR_FOCUS',
  game_mental_math: 'MENTAL_MATH',
  game_odd_one_out: 'ODD_ONE_OUT',
  game_sequence_memory: 'SEQUENCE_MEMORY',
  game_word_scramble: 'WORD_SCRAMBLE',
  game_memory: 'MEMORY_MATCH',
  game_riddles: 'RIDDLES',
  game_quick_wit: 'QUICK_WIT',
};

const HEX_COLOR_RE = /^#[0-9a-fA-F]{6}$/;

function cleanText(val, maxLen = 500) {
  return String(val ?? '').trim().slice(0, maxLen);
}

export function isNoSuchTableError(err) {
  const msg = String(err?.message || err || '');
  return /no such table/i.test(msg);
}

export function isNoSuchColumnError(err) {
  const msg = String(err?.message || err || '');
  return /no such column|has no column/i.test(msg);
}

export function validateGameInput(body, existing = null) {
  const title = cleanText(body?.title ?? existing?.title, 120);
  if (title.length < 2) {
    return { error: 'اسم اللعبة يجب أن يكون حرفين على الأقل.' };
  }

  const description = cleanText(body?.description ?? existing?.description, 320);
  if (description.length < 6) {
    return { error: 'وصف اللعبة يجب أن يكون 6 أحرف على الأقل.' };
  }

  const categoryRaw = cleanText(body?.category ?? existing?.category, 80);
  const category = GAME_CATEGORIES.includes(categoryRaw) ? categoryRaw : GAME_CATEGORIES[0];

  const skillTag = cleanText(body?.skillTag ?? existing?.skill_tag ?? 'تحدي ذكي', 40) || 'تحدي ذكي';

  const colorRaw = cleanText(body?.accentColor ?? existing?.accent_color ?? '#06B6D4', 10);
  const accentColor = HEX_COLOR_RE.test(colorRaw) ? colorRaw.toUpperCase() : '#06B6D4';

  const template = existing ? existing.template : cleanText(body?.template, 32);
  if (!VALID_TEMPLATE_IDS.has(template)) {
    return { error: 'قالب اللعبة غير صالح.' };
  }

  const status = (body?.status ?? existing?.status) === 'published' ? 'published' : 'draft';
  const rawRound = Number(body?.roundSize ?? existing?.round_size ?? 6);
  const roundSize = Number.isFinite(rawRound) ? Math.min(20, Math.max(2, Math.round(rawRound))) : 6;

  const rawImageUrl = body?.imageUrl !== undefined
    ? cleanText(body.imageUrl, 500)
    : cleanText(existing?.image_url, 500);
  const imageUrl = sanitizeImageUrl(rawImageUrl);
  if (rawImageUrl && !imageUrl) {
    return { error: 'رابط صورة اللعبة غير صالح. استخدم رابطاً يبدأ بـ https:// أو http:// أو /images/.' };
  }

  return {
    value: { title, description, category, skillTag, accentColor, imageUrl, template, status, roundSize },
  };
}

export function validateGameItemPayload(itemType, rawPayload) {
  if (!VALID_ITEM_TYPES.has(itemType)) {
    return { error: 'نوع العنصر غير مدعوم.' };
  }
  const p = rawPayload && typeof rawPayload === 'object' ? rawPayload : {};

  if (itemType === 'mcq') {
    const question = cleanText(p.question, 400);
    const options = Array.isArray(p.options)
      ? p.options.map((o) => cleanText(o, 160)).filter(Boolean).slice(0, 4)
      : [];
    const correctIndex = Number(p.correctIndex);
    const explanation = cleanText(p.explanation, 400);
    if (question.length < 3) return { error: 'اكتب نص السؤال (3 أحرف على الأقل).' };
    if (options.length < 2) return { error: 'أضف خيارين على الأقل للسؤال.' };
    if (!Number.isInteger(correctIndex) || correctIndex < 0 || correctIndex >= options.length) {
      return { error: 'اختر الإجابة الصحيحة من ضمن الخيارات المضافة.' };
    }
    return { value: { question, options, correctIndex, explanation } };
  }

  if (itemType === 'true_false') {
    const question = cleanText(p.question, 400);
    const answer = Boolean(p.answer);
    const explanation = cleanText(p.explanation, 400);
    if (question.length < 4) return { error: 'اكتب العبارة أو السؤال (4 أحرف على الأقل).' };
    return { value: { question, answer, explanation } };
  }

  if (itemType === 'riddle') {
    const question = cleanText(p.question, 500);
    const answer = cleanText(p.answer, 120);
    const hint = cleanText(p.hint, 260);
    const explanation = cleanText(p.explanation, 400);
    if (question.length < 5) return { error: 'اكتب نص اللغز (5 أحرف على الأقل).' };
    if (answer.length < 1) return { error: 'اكتب إجابة اللغز.' };
    return { value: { question, answer, hint, explanation } };
  }

  if (itemType === 'word_scramble') {
    const word = cleanText(p.word, 40).replace(/\s+/g, '');
    const clue = cleanText(p.clue, 260);
    const topic = cleanText(p.topic, 60) || 'عام';
    if (Array.from(word).length < 2) return { error: 'الكلمة يجب أن تتكون من حرفين على الأقل.' };
    if (clue.length < 3) return { error: 'اكتب تلميحاً مناسباً للكلمة.' };
    return { value: { word, clue, topic } };
  }

  if (itemType === 'memory_match') {
    const symbol = cleanText(p.symbol, 24);
    const label = cleanText(p.label, 40);
    if (!symbol) return { error: 'أدخل رمزاً أو إيموجي أو كلمة قصيرة للبطاقة.' };
    return { value: { symbol, label: label || symbol } };
  }

  if (itemType === 'odd_one_out') {
    const prompt = cleanText(p.prompt, 260) || 'اختر العنصر المختلف عن المجموعة:';
    const items = Array.isArray(p.items)
      ? p.items.map((x) => cleanText(x, 100)).filter(Boolean).slice(0, 4)
      : [];
    const oddIndex = Number(p.oddIndex);
    const explanation = cleanText(p.explanation, 400);
    if (items.length !== 4) return { error: 'أدخل 4 عناصر بالضبط لسؤال اكتشف المختلف.' };
    if (!Number.isInteger(oddIndex) || oddIndex < 0 || oddIndex > 3) {
      return { error: 'حدد رقم العنصر المختلف (من 1 إلى 4).' };
    }
    return { value: { prompt, items, oddIndex, explanation } };
  }

  if (itemType === 'word_hints') {
    const word = cleanText(p.word, 60);
    const hints = Array.isArray(p.hints)
      ? p.hints.map((h) => cleanText(h, 240)).filter(Boolean).slice(0, 5)
      : [];
    const explanation = cleanText(p.explanation, 400);
    if (word.length < 2) return { error: 'اكتب الكلمة المطلوبة (حرفين على الأقل).' };
    if (hints.length < 1) return { error: 'أضف تلميحاً واحداً على الأقل.' };
    return { value: { word, hints, explanation } };
  }

  return { error: 'نوع العنصر غير صالح.' };
}

export function mapDbGameRow(row) {
  if (!row) return null;
  const builtinType = BUILTIN_GAME_TYPE_BY_ID[row.id] || null;
  return {
    id: row.id,
    type: builtinType || row.id,
    title: row.title,
    category: row.category,
    description: row.description,
    skillTag: row.skill_tag || 'تحدي ذكي',
    accentColor: row.accent_color || '#06B6D4',
    imageUrl: row.image_url || '',
    template: row.template,
    status: row.status,
    roundSize: Number(row.round_size) || 6,
    isCustom: !builtinType,
    createdAt: row.created_at,
    updatedAt: row.updated_at,
  };
}

export function mapDbGameItemRow(row) {
  if (!row) return null;
  let parsed = {};
  try {
    parsed = JSON.parse(row.payload || '{}');
  } catch {
    parsed = {};
  }
  return {
    id: row.id,
    gameId: row.game_id,
    itemType: row.item_type,
    difficulty: row.difficulty || 'EASY',
    status: row.status || 'published',
    ...parsed,
    payload: parsed,
    isRemote: true,
    createdAt: row.created_at,
    updatedAt: row.updated_at,
  };
}
