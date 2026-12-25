import { errorJson, json, parsePagination, requireAdmin } from '../../_utils.js';
import {
  isNoSuchColumnError,
  isNoSuchTableError,
  mapDbGameItemRow,
  mapDbGameRow,
  validateGameInput,
} from '../../_gameUtils.js';

export async function onRequestGet({ request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;
  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (المتغير DB) غير مربوطة بعد.', 503);
  }

  const { limit, offset } = parsePagination(request.url, 20, 20);
  const url = new URL(request.url);
  const rawItemsLimitParam = url.searchParams.get('items_limit');
  const rawItemsOffsetParam = url.searchParams.get('items_offset');
  const rawItemsLimit = rawItemsLimitParam !== null && rawItemsLimitParam !== '' ? Number(rawItemsLimitParam) : NaN;
  const rawItemsOffset = rawItemsOffsetParam !== null && rawItemsOffsetParam !== '' ? Number(rawItemsOffsetParam) : NaN;
  const itemsLimit = Number.isFinite(rawItemsLimit) && rawItemsLimit > 0
    ? Math.min(200, Math.floor(rawItemsLimit))
    : 100;
  const itemsOffset = Number.isFinite(rawItemsOffset) && rawItemsOffset >= 0
    ? Math.floor(rawItemsOffset)
    : 0;

  try {
    let gamesRes;
    try {
      gamesRes = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, image_url, template, status, round_size, created_at, updated_at
         FROM games
         ORDER BY created_at DESC, id ASC
         LIMIT ? OFFSET ?`
      )
        .bind(limit, offset)
        .all();
    } catch (err) {
      if (!isNoSuchColumnError(err)) throw err;
      gamesRes = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, template, status, round_size, created_at, updated_at
         FROM games
         ORDER BY created_at DESC, id ASC
         LIMIT ? OFFSET ?`
      )
        .bind(limit, offset)
        .all();
    }

    const itemsRes = await env.DB.prepare(
      `SELECT id, game_id, item_type, difficulty, payload, status, created_at, updated_at
       FROM game_items
       ORDER BY created_at DESC, id ASC
       LIMIT ? OFFSET ?`
    )
      .bind(itemsLimit, itemsOffset)
      .all();

    const games = (gamesRes.results || []).map(mapDbGameRow);
    const items = (itemsRes.results || []).map(mapDbGameItemRow);
    const itemsByGame = {};
    for (const item of items) {
      if (!itemsByGame[item.gameId]) itemsByGame[item.gameId] = [];
      itemsByGame[item.gameId].push(item);
    }

    return json({ games, itemsByGame });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جداول الألعاب غير منشأة في D1 بعد — شغّل التحديث الجديد من web/schema.sql في D1 Console.', 503);
    }
    return errorJson('تعذر جلب الألعاب ومحتواها من قاعدة البيانات.', 500);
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

  const check = validateGameInput(body);
  if (check.error) return errorJson(check.error, 400);
  const g = check.value;
  const id = `custom_${crypto.randomUUID().replace(/-/g, '').slice(0, 12)}`;

  try {
    let row;
    try {
      await env.DB.prepare(
        `INSERT INTO games (id, title, category, description, skill_tag, accent_color, image_url, template, status, round_size)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`
      )
        .bind(id, g.title, g.category, g.description, g.skillTag, g.accentColor, g.imageUrl, g.template, g.status, g.roundSize)
        .run();

      row = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, image_url, template, status, round_size, created_at, updated_at
         FROM games WHERE id = ?`
      )
        .bind(id)
        .first();
    } catch (err) {
      if (!isNoSuchColumnError(err)) throw err;
      await env.DB.prepare(
        `INSERT INTO games (id, title, category, description, skill_tag, accent_color, template, status, round_size)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`
      )
        .bind(id, g.title, g.category, g.description, g.skillTag, g.accentColor, g.template, g.status, g.roundSize)
        .run();

      row = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, template, status, round_size, created_at, updated_at
         FROM games WHERE id = ?`
      )
        .bind(id)
        .first();
    }

    return json({ game: mapDbGameRow(row) }, 201);
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جداول الألعاب غير منشأة في D1 بعد — شغّل web/schema.sql في D1 Console.', 503);
    }
    return errorJson('تعذر إنشاء اللعبة الجديدة.', 500);
  }
}
