import { PUBLIC_CACHE_HEADERS, errorJson, json, parsePagination } from '../_utils.js';
import { isNoSuchColumnError, isNoSuchTableError, mapDbGameItemRow, mapDbGameRow } from '../_gameUtils.js';

export async function onRequestGet({ request, env }) {
  if (!env.DB) {
    return json({ games: [], itemsByGame: {}, configured: false }, 200, PUBLIC_CACHE_HEADERS);
  }
  const { limit, offset } = parsePagination(request.url, 20, 20);
  try {
    let gamesRes;
    try {
      gamesRes = await env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, image_url, template, status, round_size, created_at, updated_at
         FROM games
         WHERE status = 'published'
         ORDER BY created_at DESC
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
         ORDER BY created_at DESC
         LIMIT ? OFFSET ?`
      )
        .bind(limit, offset)
        .all();
    }

    const itemsRes = await env.DB.prepare(
      `SELECT id, game_id, item_type, difficulty, payload, status, created_at, updated_at
       FROM game_items
       WHERE status = 'published'
       ORDER BY created_at DESC
       LIMIT ? OFFSET ?`
    )
      .bind(limit, offset)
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
