import {
  ARTICLE_CATEGORIES,
  errorJson,
  estimateReadMinutes,
  json,
  mapDbRowToArticle,
  requireAdmin,
  sanitizeImageUrl,
  verifyAdminToken,
} from '../_utils.js';

export async function onRequestGet({ params, request, env }) {
  if (!env.DB) return errorJson('قاعدة بيانات D1 غير مرتبطة.', 503);

  const id = String(params.id || '').trim();
  if (!id) return errorJson('معرّف المقال مفقود.', 400);

  const row = await env.DB.prepare(`SELECT * FROM articles WHERE id = ?`).bind(id).first();
  if (!row) return errorJson('المقال غير موجود.', 404);

  if (row.status !== 'published') {
    const auth = request.headers.get('Authorization') || '';
    const token = auth.startsWith('Bearer ') ? auth.slice(7).trim() : '';
    const isAdmin = await verifyAdminToken(token, env);
    if (!isAdmin) return errorJson('المقال غير متاح للزوار.', 404);
  }

  return json({ article: mapDbRowToArticle(row) });
}

export async function onRequestPut({ params, request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) return errorJson('قاعدة بيانات D1 غير مرتبطة.', 503);

  const id = String(params.id || '').trim();
  const existing = await env.DB.prepare(`SELECT * FROM articles WHERE id = ?`).bind(id).first();
  if (!existing) return errorJson('المقال غير موجود.', 404);

  let body;
  try {
    body = await request.json();
  } catch {
    return errorJson('صيغة البيانات غير صالحة.', 400);
  }

  const title = String(body?.title ?? existing.title).trim();
  const categoryId = String(body?.categoryId ?? existing.category_id).trim();
  const summary = String(body?.summary ?? existing.summary).trim();
  const articleBody = String(body?.body ?? existing.body).trim();
  const status = body?.status === 'published' ? 'published' : body?.status === 'draft' ? 'draft' : existing.status;
  const imageUrl = body?.imageUrl !== undefined ? sanitizeImageUrl(body.imageUrl) : existing.image_url;
  const imageKey = body?.imageKey !== undefined ? String(body.imageKey || '').trim() : existing.image_key;

  if (title.length < 3 || title.length > 200) return errorJson('يجب أن يكون عنوان المقال بين 3 و200 حرف.', 400);
  const category = ARTICLE_CATEGORIES.find((c) => c.id === categoryId);
  if (!category) return errorJson('التصنيف المختار غير صالح.', 400);
  if (summary.length < 10 || summary.length > 500) return errorJson('يجب أن يكون الملخص القصير بين 10 و500 حرف.', 400);
  if (articleBody.length < 20 || articleBody.length > 50000) return errorJson('نص المقال قصير جداً.', 400);
  if (imageKey && !/^articles\/[a-f0-9-]+\.(jpg|png|webp)$/.test(imageKey)) {
    return errorJson('معرّف الصورة غير صالح.', 400);
  }

  const readMinutes = estimateReadMinutes(articleBody);
  const oldKey = existing.image_key;

  try {
    await env.DB.prepare(
      `UPDATE articles
       SET title = ?, category_id = ?, category_title = ?, summary = ?, body = ?,
           image_url = ?, image_key = ?, read_minutes = ?, status = ?, updated_at = datetime('now')
       WHERE id = ?`
    )
      .bind(title, category.id, category.title, summary, articleBody, imageUrl, imageKey, readMinutes, status, id)
      .run();

    // Clean up replaced R2 image safely if it changed
    if (env.IMAGES_BUCKET && oldKey && oldKey !== imageKey && /^articles\/[a-f0-9-]+\.(jpg|png|webp)$/.test(oldKey)) {
      try {
        await env.IMAGES_BUCKET.delete(oldKey);
      } catch {
        // Ignore non-fatal R2 cleanup errors
      }
    }

    const updated = await env.DB.prepare(`SELECT * FROM articles WHERE id = ?`).bind(id).first();
    return json({ article: mapDbRowToArticle(updated) });
  } catch {
    return errorJson('حدث خطأ أثناء تعديل المقال.', 500);
  }
}

export async function onRequestDelete({ params, request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) return errorJson('قاعدة بيانات D1 غير مرتبطة.', 503);

  const id = String(params.id || '').trim();
  const existing = await env.DB.prepare(`SELECT id, image_key FROM articles WHERE id = ?`).bind(id).first();
  if (!existing) return errorJson('المقال غير موجود.', 404);

  try {
    await env.DB.prepare(`DELETE FROM articles WHERE id = ?`).bind(id).run();
    if (env.IMAGES_BUCKET && existing.image_key && /^articles\/[a-f0-9-]+\.(jpg|png|webp)$/.test(existing.image_key)) {
      try {
        await env.IMAGES_BUCKET.delete(existing.image_key);
      } catch {
        // Ignore non-fatal R2 cleanup errors
      }
    }
    return json({ deleted: true, id });
  } catch {
    return errorJson('تعذر حذف المقال.', 500);
  }
}
