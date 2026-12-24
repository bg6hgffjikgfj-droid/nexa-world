import {
  ARTICLE_CATEGORIES,
  errorJson,
  estimateReadMinutes,
  json,
  mapDbRowToArticle,
  requireAdmin,
  sanitizeImageUrl,
} from '../_utils.js';

export async function onRequestGet({ env }) {
  if (!env.DB) {
    // Graceful empty list before D1 is bound so public site continues showing the 43 bundled articles
    return json({ articles: [], configured: false });
  }

  try {
    const { results } = await env.DB.prepare(
      `SELECT id, title, category_id, category_title, summary, body, image_url, image_key,
              read_minutes, status, publish_date, created_at, updated_at
       FROM articles
       WHERE status = 'published'
       ORDER BY publish_date DESC, created_at DESC`
    ).all();

    return json({ articles: (results || []).map(mapDbRowToArticle), configured: true });
  } catch {
    return errorJson('تعذر جلب المقالات المنشورة من قاعدة البيانات.', 500);
  }
}

export async function onRequestPost({ request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;

  if (!env.DB) {
    return errorJson('قاعدة بيانات D1 (الربط DB) غير مرتبطة بالمشروع بعد.', 503);
  }

  let body;
  try {
    body = await request.json();
  } catch {
    return errorJson('صيغة البيانات غير صالحة.', 400);
  }

  const title = String(body?.title || '').trim();
  const categoryId = String(body?.categoryId || '').trim();
  const summary = String(body?.summary || '').trim();
  const articleBody = String(body?.body || '').trim();
  const status = body?.status === 'published' ? 'published' : 'draft';
  const imageUrl = sanitizeImageUrl(body?.imageUrl);
  const imageKey = String(body?.imageKey || '').trim();

  if (title.length < 3 || title.length > 200) {
    return errorJson('يجب أن يكون عنوان المقال بين 3 و200 حرف.', 400);
  }
  const category = ARTICLE_CATEGORIES.find((c) => c.id === categoryId);
  if (!category) {
    return errorJson('التصنيف المختار غير صالح.', 400);
  }
  if (summary.length < 10 || summary.length > 500) {
    return errorJson('يجب أن يكون الملخص القصير بين 10 و500 حرف.', 400);
  }
  if (articleBody.length < 20 || articleBody.length > 50000) {
    return errorJson('يجب أن يحتوي نص المقال على 20 حرفاً على الأقل.', 400);
  }
  if (imageKey && !/^articles\/[a-f0-9-]+\.(jpg|png|webp)$/.test(imageKey)) {
    return errorJson('معرّف الصورة غير صالح.', 400);
  }

  const id = `d1_${crypto.randomUUID()}`;
  const publishDate = new Date().toISOString().slice(0, 10);
  const readMinutes = estimateReadMinutes(articleBody);

  try {
    await env.DB.prepare(
      `INSERT INTO articles (id, title, category_id, category_title, summary, body, image_url, image_key, read_minutes, status, publish_date)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`
    )
      .bind(id, title, category.id, category.title, summary, articleBody, imageUrl, imageKey, readMinutes, status, publishDate)
      .run();

    const row = await env.DB.prepare(`SELECT * FROM articles WHERE id = ?`).bind(id).first();
    return json({ article: mapDbRowToArticle(row) }, 201);
  } catch {
    return errorJson('حدث خطأ أثناء حفظ المقال في قاعدة البيانات.', 500);
  }
}
