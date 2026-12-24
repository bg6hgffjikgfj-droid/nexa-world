import { json, errorJson } from '../_utils.js';
import { isNoSuchTableError, mapDbGameItemRow, mapDbGameRow } from '../_gameUtils.js';

export async function onRequestGet({ env }) {
  if (!env.DB) {
    return json({ games: [], itemsByGame: {}, configured: false });
  }
  try {
    const [gamesRes, itemsRes] = await Promise.all([
      env.DB.prepare(
        `SELECT id, title, category, description, skill_tag, accent_color, template, status, round_size, created_at, updated_at
         FROM games
         WHERE status = 'published'
         ORDER BY created_at DESC`
      ).all(),
      env.DB.prepare(
        `SELECT id, game_id, item_type, difficulty, payload, status, created_at, updated_at
         FROM game_items
         WHERE status = 'published'
         ORDER BY created_at DESC`
      ).all(),
    ]);

    const games = (gamesRes.results || []).map(mapDbGameRow);
    const itemsByGame = {};
    for (const row of itemsRes.results || []) {
      const mapped = mapDbGameItemRow(row);
      if (!itemsByGame[mapped.gameId]) itemsByGame[mapped.gameId] = [];
      itemsByGame[mapped.gameId].push(mapped);
    }

    return json({ games, itemsByGame, configured: true });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return json({ games: [], itemsByGame: {}, configured: false, migrationNeeded: true });
    }
    return errorJson('تعذر جلب بيانات الألعاب من قاعدة البيانات.', 500);
  }
}
