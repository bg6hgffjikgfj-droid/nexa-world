import { fetchWithTimeout } from './fetchWithTimeout';

async function readJsonSafe(res) {
  try {
    return await res.json();
  } catch {
    return null;
  }
}

function makeAuthErr(data, status, fallback) {
  const err = new Error(data?.error || fallback);
  if (status === 401) err.status = 401;
  return err;
}

function authHeaders(token, extra = {}) {
  return {
    Authorization: `Bearer ${token}`,
    ...extra,
  };
}

/**
 * Public paginated fetch of published custom games & extra content items.
 * Supports { limit, offset, throwOnError } for retry UX on weak networks.
 */
export async function fetchPublicGamesData({ limit = 20, offset = 0, throwOnError = false } = {}) {
  const qs = new URLSearchParams({ limit: String(limit), offset: String(offset) });
  try {
    const res = await fetchWithTimeout(`/api/games?${qs.toString()}`, {
      headers: { Accept: 'application/json' },
    });
    if (!res.ok) {
      if (throwOnError) {
        const data = await readJsonSafe(res);
        throw makeAuthErr(data, res.status, 'تعذر تحميل بيانات الألعاب من الخادم.');
      }
      return { games: [], itemsByGame: {} };
    }
    const ct = res.headers.get('content-type') || '';
    if (!ct.includes('application/json')) return { games: [], itemsByGame: {} };
    const data = await res.json();
    return {
      games: Array.isArray(data?.games) ? data.games : [],
      itemsByGame: data?.itemsByGame && typeof data.itemsByGame === 'object' ? data.itemsByGame : {},
    };
  } catch (err) {
    if (throwOnError) throw err;
    return { games: [], itemsByGame: {} };
  }
}

/**
 * Fetches all published game_items for a single game (built-in type or custom ID).
 */
export async function fetchPublicGameItems(gameId, { itemsLimit = 100, throwOnError = false } = {}) {
  const collected = [];
  const seen = new Set();
  let offset = 0;

  try {
    while (true) {
      const qs = new URLSearchParams({
        game_id: String(gameId),
        items_limit: String(itemsLimit),
        items_offset: String(offset),
        limit: '1',
        offset: '0',
      });
      const res = await fetchWithTimeout(`/api/games?${qs.toString()}`, {
        headers: { Accept: 'application/json' },
      });
      if (!res.ok) {
        if (throwOnError) {
          const data = await readJsonSafe(res);
          throw makeAuthErr(data, res.status, 'تعذر تحميل عناصر اللعبة من الخادم.');
        }
        return collected;
      }
      const ct = res.headers.get('content-type') || '';
      if (!ct.includes('application/json')) return collected;
      const data = await res.json();
      const batch = Array.isArray(data?.itemsByGame?.[gameId]) ? data.itemsByGame[gameId] : [];
      for (const item of batch) {
        if (item && item.id && !seen.has(item.id)) {
          seen.add(item.id);
          collected.push(item);
        }
      }
      if (batch.length < itemsLimit) break;
      offset += batch.length;
    }
    return collected;
  } catch (err) {
    if (throwOnError) throw err;
    return collected;
  }
}

export async function fetchAdminGamesData(token, { limit = 20, offset = 0 } = {}) {
  const qs = new URLSearchParams({ limit: String(limit), offset: String(offset) });
  const res = await fetchWithTimeout(`/api/admin/games?${qs.toString()}`, {
    headers: authHeaders(token, { Accept: 'application/json' }),
  });
  const data = await readJsonSafe(res);
  if (!res.ok) {
    throw makeAuthErr(data, res.status, 'تعذر جلب الألعاب ومحتواها من قاعدة البيانات.');
  }
  return {
    games: Array.isArray(data?.games) ? data.games : [],
    itemsByGame: data?.itemsByGame && typeof data.itemsByGame === 'object' ? data.itemsByGame : {},
  };
}

export async function createCustomGame(token, payload) {
  const res = await fetchWithTimeout('/api/admin/games', {
    method: 'POST',
    headers: authHeaders(token, { 'Content-Type': 'application/json' }),
    body: JSON.stringify(payload),
  });
  const data = await readJsonSafe(res);
  if (!res.ok || !data?.game) {
    throw makeAuthErr(data, res.status, 'تعذر إنشاء اللعبة الجديدة.');
  }
  return data.game;
}

export async function updateCustomGame(token, id, payload) {
  const res = await fetchWithTimeout(`/api/admin/games/${encodeURIComponent(id)}`, {
    method: 'PUT',
    headers: authHeaders(token, { 'Content-Type': 'application/json' }),
    body: JSON.stringify(payload),
  });
  const data = await readJsonSafe(res);
  if (!res.ok || !data?.game) {
    throw makeAuthErr(data, res.status, 'تعذر تحديث بيانات اللعبة.');
  }
  return data.game;
}

export async function deleteCustomGame(token, id) {
  const res = await fetchWithTimeout(`/api/admin/games/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    headers: authHeaders(token),
  });
  const data = await readJsonSafe(res);
  if (!res.ok) {
    throw makeAuthErr(data, res.status, 'تعذر حذف اللعبة.');
  }
  return data;
}

export async function createGameItem(token, payload) {
  const res = await fetchWithTimeout('/api/admin/game-items', {
    method: 'POST',
    headers: authHeaders(token, { 'Content-Type': 'application/json' }),
    body: JSON.stringify(payload),
  });
  const data = await readJsonSafe(res);
  if (!res.ok || !data?.item) {
    throw makeAuthErr(data, res.status, 'تعذر إضافة العنصر إلى اللعبة.');
  }
  return data.item;
}

export async function updateGameItem(token, id, payload) {
  const res = await fetchWithTimeout(`/api/admin/game-items/${encodeURIComponent(id)}`, {
    method: 'PUT',
    headers: authHeaders(token, { 'Content-Type': 'application/json' }),
    body: JSON.stringify(payload),
  });
  const data = await readJsonSafe(res);
  if (!res.ok || !data?.item) {
    throw makeAuthErr(data, res.status, 'تعذر تعديل العنصر.');
  }
  return data.item;
}

export async function deleteGameItem(token, id) {
  const res = await fetchWithTimeout(`/api/admin/game-items/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    headers: authHeaders(token),
  });
  const data = await readJsonSafe(res);
  if (!res.ok) {
    throw makeAuthErr(data, res.status, 'تعذر حذف العنصر.');
  }
  return data;
}
