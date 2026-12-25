import { PUBLIC_CACHE_HEADERS, errorJson, json, parsePagination } from '../_utils.js';
import { isNoSuchTableError, mapDbAppRow } from '../_appUtils.js';

export async function onRequestGet({ request, env }) {
  if (!env.DB) {
    return json({ apps: [], configured: false }, 200, PUBLIC_CACHE_HEADERS);
  }
  const { limit, offset } = parsePagination(request.url, 12, 20);
  try {
    const { results } = await env.DB.prepare(
      `SELECT id, name, description, category, image_url, download_url, status, created_at, updated_at
       FROM apps
       WHERE status = 'published'
       ORDER BY created_at DESC
       LIMIT ? OFFSET ?`
    )
      .bind(limit, offset)
      .all();

    return json({ apps: (results || []).map(mapDbAppRow), configured: true }, 200, PUBLIC_CACHE_HEADERS);
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return json({ apps: [], configured: false, migrationNeeded: true }, 200, PUBLIC_CACHE_HEADERS);
    }
    return errorJson('تعذر جلب قائمة التطبيقات من قاعدة البيانات.', 500);
  }
}
