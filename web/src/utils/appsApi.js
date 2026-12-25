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
 * Public paginated fetch of published apps from D1.
 * Supports { limit, offset, throwOnError } for retry UX on weak networks.
 */
export async function fetchPublicApps({ limit = 12, offset = 0, throwOnError = false } = {}) {
  const qs = new URLSearchParams({ limit: String(limit), offset: String(offset) });
  try {
    const res = await fetchWithTimeout(`/api/apps?${qs.toString()}`, {
      headers: { Accept: 'application/json' },
    });
    if (!res.ok) {
      if (throwOnError) {
        const data = await readJsonSafe(res);
        throw makeAuthErr(data, res.status, 'تعذر تحميل التطبيقات من الخادم.');
      }
      return [];
    }
    const ct = res.headers.get('content-type') || '';
    if (!ct.includes('application/json')) return [];
    const data = await res.json();
    return Array.isArray(data?.apps) ? data.apps : [];
  } catch (err) {
    if (throwOnError) throw err;
    return [];
  }
}

export async function fetchAdminApps(token, { limit = 20, offset = 0 } = {}) {
  const qs = new URLSearchParams({ limit: String(limit), offset: String(offset) });
  const res = await fetchWithTimeout(`/api/admin/apps?${qs.toString()}`, {
    headers: authHeaders(token, { Accept: 'application/json' }),
  });
  const data = await readJsonSafe(res);
  if (!res.ok) {
    throw makeAuthErr(data, res.status, 'تعذر جلب التطبيقات من قاعدة البيانات.');
  }
  return Array.isArray(data?.apps) ? data.apps : [];
}

export async function createApp(token, payload) {
  const res = await fetchWithTimeout('/api/admin/apps', {
    method: 'POST',
    headers: authHeaders(token, { 'Content-Type': 'application/json' }),
    body: JSON.stringify(payload),
  });
  const data = await readJsonSafe(res);
  if (!res.ok || !data?.app) {
    throw makeAuthErr(data, res.status, 'تعذر إضافة التطبيق الجديد.');
  }
  return data.app;
}

export async function updateApp(token, id, payload) {
  const res = await fetchWithTimeout(`/api/admin/apps/${encodeURIComponent(id)}`, {
    method: 'PUT',
    headers: authHeaders(token, { 'Content-Type': 'application/json' }),
    body: JSON.stringify(payload),
  });
  const data = await readJsonSafe(res);
  if (!res.ok || !data?.app) {
    throw makeAuthErr(data, res.status, 'تعذر تحديث بيانات التطبيق.');
  }
  return data.app;
}

export async function deleteApp(token, id) {
  const res = await fetchWithTimeout(`/api/admin/apps/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    headers: authHeaders(token),
  });
  const data = await readJsonSafe(res);
  if (!res.ok) {
    throw makeAuthErr(data, res.status, 'تعذر حذف التطبيق.');
  }
  return data;
}
