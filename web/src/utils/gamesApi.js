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
 * Public fetch of published custom games & extra content items for built-in/custom games.
 * Gracefully returns empty structure when offline or before D1 is bound/migrated.
 */
export async function fetchPublicGamesData() {
  try {
    const res = await fetch('/api/games', { headers: { Accept: 'application/json' } });
    if (!res.ok) return { games: [], itemsByGame: {} };
    const ct = res.headers.get('content-type') || '';
    if (!ct.includes('application/json')) return { games: [], itemsByGame: {} };
    const data = await res.json();
    return {
      games: Array.isArray(data?.games) ? data.games : [],
      itemsByGame: data?.itemsByGame && typeof data.itemsByGame === 'object' ? data.itemsByGame : {},
    };
  } catch {
    return { games: [], itemsByGame: {} };
  }
}

export async function fetchAdminGamesData(token) {
  const res = await fetch('/api/admin/games', {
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
  const res = await fetch('/api/admin/games', {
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
  const res = await fetch(`/api/admin/games/${encodeURIComponent(id)}`, {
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
  const res = await fetch(`/api/admin/games/${encodeURIComponent(id)}`, {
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
  const res = await fetch('/api/admin/game-items', {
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
  const res = await fetch(`/api/admin/game-items/${encodeURIComponent(id)}`, {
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
  const res = await fetch(`/api/admin/game-items/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    headers: authHeaders(token),
  });
  const data = await readJsonSafe(res);
  if (!res.ok) {
    throw makeAuthErr(data, res.status, 'تعذر حذف العنصر.');
  }
  return data;
}
