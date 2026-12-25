import { errorJson, json, parsePagination, requireAdmin } from '../../_utils.js';
import { isNoSuchTableError, mapDbAppRow, validateAppInput } from '../../_appUtils.js';

export async function onRequestGet({ request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  const { limit, offset } = parsePagination(request.url, 20, 20);

  try {
    const { results } = await env.DB.prepare(
      `SELECT id, name, description, category, image_url, download_url, status, created_at, updated_at
       FROM apps
       ORDER BY created_at DESC
       LIMIT ? OFFSET ?`
    )
      .bind(limit, offset)
      .all();

    return json({ apps: (results || []).map(mapDbAppRow) });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جدول apps غير منشأ في D1 بعد — نفّذ أمر CREATE TABLE IF NOT EXISTS apps في D1 Console.', 503);
    }
    return errorJson('تعذر جلب التطبيقات من قاعدة البيانات.', 500);
  }
}

export async function onRequestPost({ request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  let body;
  try {
    body = await request.json();
  } catch {
    return errorJson('صيغة البيانات غير صالحة.', 400);
  }

  const check = validateAppInput(body);
  if (check.error) return errorJson(check.error, 400);
  const a = check.value;
  const id = `app_${crypto.randomUUID().replace(/-/g, '').slice(0, 12)}`;

  try {
    await env.DB.prepare(
      `INSERT INTO apps (id, name, description, category, image_url, download_url, status)
       VALUES (?, ?, ?, ?, ?, ?, ?)`
    )
      .bind(id, a.name, a.description, a.category, a.imageUrl, a.downloadUrl, a.status)
      .run();

    const row = await env.DB.prepare(
      `SELECT id, name, description, category, image_url, download_url, status, created_at, updated_at
       FROM apps WHERE id = ?`
    )
      .bind(id)
      .first();

    return json({ app: mapDbAppRow(row) }, 201);
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جدول apps غير منشأ في D1 بعد — نفّذ أمر CREATE TABLE IF NOT EXISTS apps في D1 Console.', 503);
    }
    return errorJson('تعذر حفظ التطبيق الجديد.', 500);
  }
}
