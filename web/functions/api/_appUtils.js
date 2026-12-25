import { sanitizeImageUrl } from './_utils.js';

export const APP_CATEGORIES = [
  'تطبيقات تعليمية',
  'أدوات وإنتاجية',
  'ألعاب وتسلية',
  'ذكاء اصطناعي',
  'عام',
];

function cleanText(val, maxLen = 500) {
  return String(val ?? '').trim().slice(0, maxLen);
}

export function isNoSuchTableError(err) {
  const msg = String(err?.message || err || '');
  return /no such table/i.test(msg);
}

export function sanitizeDownloadUrl(url) {
  const raw = String(url || '').trim();
  if (!raw) return '';
  try {
    const parsed = new URL(raw);
    if (parsed.protocol === 'https:' || parsed.protocol === 'http:') {
      return parsed.toString();
    }
  } catch {
    return '';
  }
  return '';
}

export function validateAppInput(body, existing = null) {
  const name = cleanText(body?.name ?? existing?.name, 120);
  if (name.length < 2) {
    return { error: 'اسم التطبيق يجب أن يكون حرفين على الأقل.' };
  }

  const description = cleanText(body?.description ?? existing?.description, 600);
  if (description.length < 6) {
    return { error: 'وصف التطبيق يجب أن يكون 6 أحرف على الأقل.' };
  }

  const category = cleanText(body?.category ?? existing?.category ?? 'عام', 80) || 'عام';

  const rawImageUrl = body?.imageUrl !== undefined
    ? cleanText(body.imageUrl, 1000)
    : body?.image_url !== undefined
      ? cleanText(body.image_url, 1000)
      : cleanText(existing?.image_url, 1000);
  const imageUrl = sanitizeImageUrl(rawImageUrl);
  if (rawImageUrl && !imageUrl) {
    return { error: 'رابط صورة التطبيق غير صالح. استخدم رابطاً يبدأ بـ https:// أو http:// أو /images/.' };
  }

  const rawDownloadUrl = body?.downloadUrl !== undefined
    ? cleanText(body.downloadUrl, 1000)
    : body?.download_url !== undefined
      ? cleanText(body.download_url, 1000)
      : cleanText(existing?.download_url, 1000);
  const downloadUrl = sanitizeDownloadUrl(rawDownloadUrl);
  if (!downloadUrl) {
    return { error: 'رابط التحميل مطلوب ويجب أن يبدأ بـ https:// أو http://.' };
  }

  const status = (body?.status ?? existing?.status) === 'draft' ? 'draft' : 'published';

  return {
    value: { name, description, category, imageUrl, downloadUrl, status },
  };
}

export function mapDbAppRow(row) {
  if (!row) return null;
  return {
    id: row.id,
    name: row.name,
    description: row.description,
    category: row.category || 'عام',
    imageUrl: row.image_url || '',
    downloadUrl: row.download_url || '',
    status: row.status || 'published',
    createdAt: row.created_at,
    updatedAt: row.updated_at,
  };
}
