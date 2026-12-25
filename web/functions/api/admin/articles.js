import { errorJson, json, mapDbRowToArticle, parsePagination, requireAdmin } from '../_utils.js';

export async function onRequestGet({ request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;

  if (!env.DB) {
    return errorJson('قاعدة بيانات D1 (الربط DB) غير مرتبطة بالمشروع بعد.', 503);
  }

  const { limit, offset } = parsePagination(request.url, 20, 20);

  try {
    const { results } = await env.DB.prepare(
      `SELECT id, title, category_id, category_title, summary, image_url, image_key,
              read_minutes, status, publish_date, created_at, updated_at
       FROM articles
       ORDER BY created_at DESC, id ASC
       LIMIT ? OFFSET ?`
    )
      .bind(limit, offset)
      .all();

    return json({ articles: (results || []).map(mapDbRowToArticle) });
  } catch {
    return errorJson('تعذر قراءة المقالات من قاعدة البيانات. تأكد من تشغيل schema.sql.', 500);
  }
}
