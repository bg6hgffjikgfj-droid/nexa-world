import { json, errorJson, requireAdmin } from '../../_utils.js';
import { isNoSuchColumnError, isNoSuchTableError, mapDbGameRow, validateGameInput } from '../../_gameUtils.js';

export async function onRequestPut({ params, request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  const id = String(params?.id || '').trim();
  if (!id) return errorJson('معرّف اللعبة مفقود.', 400);

  let body;
  try {
    body = await request.json();
  } catch {
    return errorJson('صيغة البيانات غير صالحة.', 400);
  }

  try {
    let hasImageUrlCol = true;
    let existing;
    try {
      existing = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, image_url, template, status, round_size
         FROM games WHERE id = ?`
      )
        .bind(id)
        .first();
    } catch (err) {
      if (!isNoSuchColumnError(err)) throw err;
      hasImageUrlCol = false;
      existing = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, template, status, round_size
         FROM games WHERE id = ?`
      )
        .bind(id)
        .first();
    }

    if (!existing) return errorJson('اللعبة غير موجودة.', 404);

    const check = validateGameInput(body, existing);
    if (check.error) return errorJson(check.error, 400);
    const g = check.value;

    let updated;
    if (hasImageUrlCol) {
      await env.DB.prepare(
        `UPDATE games
         SET title = ?, category = ?, description = ?, skill_tag = ?, accent_color = ?, image_url = ?, status = ?, round_size = ?, updated_at = datetime('now')
         WHERE id = ?`
      )
        .bind(g.title, g.category, g.description, g.skillTag, g.accentColor, g.imageUrl, g.status, g.roundSize, id)
        .run();

      updated = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, image_url, template, status, round_size, created_at, updated_at
         FROM games WHERE id = ?`
      )
        .bind(id)
        .first();
    } else {
      await env.DB.prepare(
        `UPDATE games
         SET title = ?, category = ?, description = ?, skill_tag = ?, accent_color = ?, status = ?, round_size = ?, updated_at = datetime('now')
         WHERE id = ?`
      )
        .bind(g.title, g.category, g.description, g.skillTag, g.accentColor, g.status, g.roundSize, id)
        .run();

      updated = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, template, status, round_size, created_at, updated_at
         FROM games WHERE id = ?`
      )
        .bind(id)
        .first();
    }

    return json({ game: mapDbGameRow(updated) });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جداول الألعاب غير منشأة في D1 بعد — شغّل web/schema.sql.', 503);
    }
    return errorJson('تعذر تحديث بيانات اللعبة.', 500);
  }
}

export async function onRequestDelete({ params, request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  const id = String(params?.id || '').trim();
  if (!id) return errorJson('معرّف اللعبة مفقود.', 400);

  try {
    const existing = await env.DB.prepare('SELECT id FROM games WHERE id = ?').bind(id).first();
    if (!existing) return errorJson('اللعبة غير موجودة.', 404);

    await env.DB.batch([
      env.DB.prepare('DELETE FROM game_items WHERE game_id = ?').bind(id),
      env.DB.prepare('DELETE FROM games WHERE id = ?').bind(id),
    ]);

    return json({ deleted: true, id });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جداول الألعاب غير منشأة في D1 بعد — شغّل web/schema.sql.', 503);
    }
    return errorJson('تعذر حذف اللعبة.', 500);
  }
}
