import { PUBLIC_CACHE_HEADERS, errorJson, json, parsePagination } from '../_utils.js';
import { isNoSuchColumnError, isNoSuchTableError, mapDbGameItemRow, mapDbGameRow } from '../_gameUtils.js';

export async function onRequestGet({ request, env }) {
  if (!env.DB) {
    return json({ games: [], itemsByGame: {}, configured: false }, 200, PUBLIC_CACHE_HEADERS);
  }
  const { limit, offset } = parsePagination(request.url, 20, 20);
  const url = new URL(request.url);
  const gameIdFilter = String(url.searchParams.get('game_id') || '').trim();
  const rawItemsLimitParam = url.searchParams.get('items_limit');
  const rawItemsOffsetParam = url.searchParams.get('items_offset');
  const rawItemsLimit = rawItemsLimitParam !== null && rawItemsLimitParam !== '' ? Number(rawItemsLimitParam) : NaN;
  const rawItemsOffset = rawItemsOffsetParam !== null && rawItemsOffsetParam !== '' ? Number(rawItemsOffsetParam) : NaN;
  const defaultItemsLimit = gameIdFilter ? 100 : limit;
  const itemsLimit = Number.isFinite(rawItemsLimit) && rawItemsLimit > 0
    ? Math.min(200, Math.floor(rawItemsLimit))
    : defaultItemsLimit;
  const itemsOffset = Number.isFinite(rawItemsOffset) && rawItemsOffset >= 0
    ? Math.floor(rawItemsOffset)
    : (gameIdFilter ? 0 : offset);

  try {
    let gamesRes;
    try {
      gamesRes = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, image_url, template, status, round_size, created_at, updated_at
         FROM games
         WHERE status = 'published'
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
         WHERE status = 'published'
         ORDER BY created_at DESC, id ASC
         LIMIT ? OFFSET ?`
      )
        .bind(limit, offset)
        .all();
    }

    const itemsRes = gameIdFilter
      ? await env.DB.prepare(
          `SELECT id, game_id, item_type, difficulty, payload, status, created_at, updated_at
           FROM game_items
           WHERE status = 'published' AND game_id = ?
           ORDER BY created_at DESC, id ASC
           LIMIT ? OFFSET ?`
        )
          .bind(gameIdFilter, itemsLimit, itemsOffset)
          .all()
      : await env.DB.prepare(
          `SELECT id, game_id, item_type, difficulty, payload, status, created_at, updated_at
           FROM game_items
           WHERE status = 'published'
           ORDER BY created_at DESC, id ASC
           LIMIT ? OFFSET ?`
        )
          .bind(itemsLimit, itemsOffset)
          .all();

    const games = (gamesRes.results || []).map(mapDbGameRow);
    const itemsByGame = {};
    for (const row of itemsRes.results || []) {
      const mapped = mapDbGameItemRow(row);
      if (!itemsByGame[mapped.gameId]) itemsByGame[mapped.gameId] = [];
      itemsByGame[mapped.gameId].push(mapped);
    }

    return json({ games, itemsByGame, configured: true }, 200, PUBLIC_CACHE_HEADERS);
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return json({ games: [], itemsByGame: {}, configured: false, migrationNeeded: true }, 200, PUBLIC_CACHE_HEADERS);
    }
    return errorJson('تعذر جلب بيانات الألعاب من قاعدة البيانات.', 500);
  }
}
