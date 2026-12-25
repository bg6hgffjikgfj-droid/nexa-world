import { json, errorJson, requireAdmin } from '../../_utils.js';
import { isNoSuchTableError, mapDbAppRow, validateAppInput } from '../../_appUtils.js';

export async function onRequestPut({ params, request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  const id = String(params?.id || '').trim();
  if (!id) return errorJson('معرّف التطبيق مفقود.', 400);

  let body;
  try {
    body = await request.json();
  } catch {
    return errorJson('صيغة البيانات غير صالحة.', 400);
  }

  try {
    const existing = await env.DB.prepare(
      `SELECT id, name, description, category, image_url, download_url, status
       FROM apps WHERE id = ?`
    )
      .bind(id)
      .first();

    if (!existing) return errorJson('التطبيق غير موجود.', 404);

    const check = validateAppInput(body, existing);
    if (check.error) return errorJson(check.error, 400);
    const a = check.value;

    await env.DB.prepare(
      `UPDATE apps
       SET name = ?, description = ?, category = ?, image_url = ?, download_url = ?, status = ?, updated_at = datetime('now')
       WHERE id = ?`
    )
      .bind(a.name, a.description, a.category, a.imageUrl, a.downloadUrl, a.status, id)
      .run();

    const updated = await env.DB.prepare(
      `SELECT id, name, description, category, image_url, download_url, status, created_at, updated_at
       FROM apps WHERE id = ?`
    )
      .bind(id)
      .first();

    return json({ app: mapDbAppRow(updated) });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جدول apps غير منشأ في D1 بعد — نفّذ أمر CREATE TABLE IF NOT EXISTS apps في D1 Console.', 503);
    }
    return errorJson('تعذر تحديث بيانات التطبيق.', 500);
  }
}

export async function onRequestDelete({ params, request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  const id = String(params?.id || '').trim();
  if (!id) return errorJson('معرّف التطبيق مفقود.', 400);

  try {
    const existing = await env.DB.prepare('SELECT id FROM apps WHERE id = ?').bind(id).first();
    if (!existing) return errorJson('التطبيق غير موجود.', 404);

    await env.DB.prepare('DELETE FROM apps WHERE id = ?').bind(id).run();
    return json({ deleted: true, id });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جدول apps غير منشأ في D1 بعد — نفّذ أمر CREATE TABLE IF NOT EXISTS apps في D1 Console.', 503);
    }
    return errorJson('تعذر حذف التطبيق.', 500);
  }
}
