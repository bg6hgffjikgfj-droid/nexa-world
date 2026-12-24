import { json, errorJson, requireAdmin } from '../../_utils.js';
import {
  BUILTIN_MANAGEABLE_GAMES,
  VALID_DIFFICULTIES,
  isNoSuchTableError,
  mapDbGameItemRow,
  validateGameItemPayload,
} from '../../_gameUtils.js';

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

  const gameId = String(body?.gameId || '').trim();
  if (!gameId) return errorJson('معرّف اللعبة مطلوب.', 400);

  const difficultyRaw = String(body?.difficulty || 'EASY').toUpperCase();
  const difficulty = VALID_DIFFICULTIES.has(difficultyRaw) ? difficultyRaw : 'EASY';
  const status = body?.status === 'draft' ? 'draft' : 'published';

  try {
    let expectedType = null;
    if (BUILTIN_MANAGEABLE_GAMES[gameId]) {
      expectedType = BUILTIN_MANAGEABLE_GAMES[gameId].itemType;
    } else {
      const gameRow = await env.DB.prepare('SELECT id, template FROM games WHERE id = ?').bind(gameId).first();
      if (!gameRow) return errorJson('اللعبة المحددة غير موجودة.', 404);
      expectedType = gameRow.template;
    }

    const check = validateGameItemPayload(expectedType, body?.payload);
    if (check.error) return errorJson(check.error, 400);

    const id = `gi_${crypto.randomUUID().replace(/-/g, '').slice(0, 14)}`;
    await env.DB.prepare(
      `INSERT INTO game_items (id, game_id, item_type, difficulty, payload, status)
       VALUES (?, ?, ?, ?, ?, ?)`
    )
      .bind(id, gameId, expectedType, difficulty, JSON.stringify(check.value), status)
      .run();

    const created = await env.DB.prepare(
      `SELECT id, game_id, item_type, difficulty, payload, status, created_at, updated_at
       FROM game_items WHERE id = ?`
    )
      .bind(id)
      .first();

    return json({ item: mapDbGameItemRow(created) }, 201);
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جداول الألعاب غير منشأة في D1 بعد — شغّل web/schema.sql.', 503);
    }
    return errorJson('تعذر حفظ عنصر اللعبة.', 500);
  }
}
