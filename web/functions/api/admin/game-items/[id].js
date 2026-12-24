import { json, errorJson, requireAdmin } from '../../_utils.js';
import {
  VALID_DIFFICULTIES,
  isNoSuchTableError,
  mapDbGameItemRow,
  validateGameItemPayload,
} from '../../_gameUtils.js';

export async function onRequestPut({ params, request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  const id = String(params?.id || '').trim();
  if (!id) return errorJson('معرّف العنصر مفقود.', 400);

  let body;
  try {
    body = await request.json();
  } catch {
    return errorJson('صيغة البيانات غير صالحة.', 400);
  }

  try {
    const existing = await env.DB.prepare(
      `SELECT id, game_id, item_type, difficulty, payload, status FROM game_items WHERE id = ?`
    )
      .bind(id)
      .first();

    if (!existing) return errorJson('العنصر غير موجود.', 404);

    const diffRaw = String(body?.difficulty ?? existing.difficulty).toUpperCase();
    const difficulty = VALID_DIFFICULTIES.has(diffRaw) ? diffRaw : existing.difficulty;
    const status = (body?.status ?? existing.status) === 'draft' ? 'draft' : 'published';

    const check = validateGameItemPayload(existing.item_type, body?.payload);
    if (check.error) return errorJson(check.error, 400);

    await env.DB.prepare(
      `UPDATE game_items
       SET difficulty = ?, payload = ?, status = ?, updated_at = datetime('now')
       WHERE id = ?`
    )
      .bind(difficulty, JSON.stringify(check.value), status, id)
      .run();

    const updated = await env.DB.prepare(
      `SELECT id, game_id, item_type, difficulty, payload, status, created_at, updated_at
       FROM game_items WHERE id = ?`
    )
      .bind(id)
      .first();

    return json({ item: mapDbGameItemRow(updated) });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جداول الألعاب غير منشأة في D1 بعد — شغّل web/schema.sql.', 503);
    }
    return errorJson('تعذر تحديث عنصر اللعبة.', 500);
  }
}

export async function onRequestDelete({ params, request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  const id = String(params?.id || '').trim();
  if (!id) return errorJson('معرّف العنصر مفقود.', 400);

  try {
    const existing = await env.DB.prepare('SELECT id FROM game_items WHERE id = ?').bind(id).first();
    if (!existing) return errorJson('العنصر غير موجود.', 404);

    await env.DB.prepare('DELETE FROM game_items WHERE id = ?').bind(id).run();
    return json({ deleted: true, id });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جداول الألعاب غير منشأة في D1 بعد — شغّل web/schema.sql.', 503);
    }
    return errorJson('تعذر حذف عنصر اللعبة.', 500);
  }
}
