import { fetchWithTimeout } from './fetchWithTimeout';

async function readJsonSafe(res) {
  try {
    return await res.json();
  } catch {
    return null;
  }
}

function makeError(data, fallback) {
  return new Error(data?.error || fallback);
}

function authHeaders(token, extra = {}) {
  return {
    Authorization: `Bearer ${token}`,
    ...extra,
  };
}

/**
 * Public paginated fetch of published D1 articles (metadata only, no body).
 * Supports { limit, offset, throwOnError } so callers can display retry UI on network failure.
 */
export async function fetchPublishedArticles({ limit = 12, offset = 0, throwOnError = false } = {}) {
  const qs = new URLSearchParams({ limit: String(limit), offset: String(offset) });
  try {
    const res = await fetchWithTimeout(`/api/articles?${qs.toString()}`, {
      headers: { Accept: 'application/json' },
    });
    if (!res.ok) {
      if (throwOnError) {
        const data = await readJsonSafe(res);
        throw makeError(data, 'تعذر تحميل المقالات من الخادم.');
      }
      return [];
    }
    const ct = res.headers.get('content-type') || '';
    if (!ct.includes('application/json')) return [];
    const data = await res.json();
    return Array.isArray(data?.articles) ? data.articles : [];
  } catch (err) {
    if (throwOnError) throw err;
    return [];
  }
}

/**
 * Fetches a single article (including full body) on demand.
 */
export async function fetchArticleById(id, token = '') {
  const headers = { Accept: 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  const res = await fetchWithTimeout(`/api/articles/${encodeURIComponent(id)}`, { headers });
  const data = await readJsonSafe(res);
  if (res.status === 401) {
    const err = makeError(data, 'انتهت الجلسة، يرجى تسجيل الدخول مجدداً.');
    err.status = 401;
    throw err;
  }
  if (!res.ok || !data?.article) {
    throw makeError(data, 'تعذر تحميل تفاصيل المقال.');
  }
  return data.article;
}

export async function loginAdmin(password) {
  const res = await fetchWithTimeout('/api/admin/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ password }),
  });
  const data = await readJsonSafe(res);
  if (!res.ok || !data?.token) {
    throw makeError(data, 'فشل تسجيل الدخول. تأكد من كلمة السر وإعداد Cloudflare Functions.');
  }
  return data.token;
}

export async function fetchAdminArticles(token, { limit = 20, offset = 0 } = {}) {
  const qs = new URLSearchParams({ limit: String(limit), offset: String(offset) });
  const res = await fetchWithTimeout(`/api/admin/articles?${qs.toString()}`, {
    headers: authHeaders(token, { Accept: 'application/json' }),
  });
  const data = await readJsonSafe(res);
  if (res.status === 401) {
    const err = makeError(data, 'انتهت الجلسة، يرجى تسجيل الدخول مجدداً.');
    err.status = 401;
    throw err;
  }
  if (!res.ok) throw makeError(data, 'تعذر جلب المقالات من قاعدة البيانات.');
  return Array.isArray(data?.articles) ? data.articles : [];
}

export async function createArticle(token, payload) {
  const res = await fetchWithTimeout('/api/articles', {
    method: 'POST',
    headers: authHeaders(token, { 'Content-Type': 'application/json' }),
    body: JSON.stringify(payload),
  });
  const data = await readJsonSafe(res);
  if (res.status === 401) {
    const err = makeError(data, 'انتهت الجلسة، يرجى تسجيل الدخول مجدداً.');
    err.status = 401;
    throw err;
  }
  if (!res.ok || !data?.article) throw makeError(data, 'تعذر حفظ المقال الجديد.');
  return data.article;
}

export async function updateArticle(token, id, payload) {
  const res = await fetchWithTimeout(`/api/articles/${encodeURIComponent(id)}`, {
    method: 'PUT',
    headers: authHeaders(token, { 'Content-Type': 'application/json' }),
    body: JSON.stringify(payload),
  });
  const data = await readJsonSafe(res);
  if (res.status === 401) {
    const err = makeError(data, 'انتهت الجلسة، يرجى تسجيل الدخول مجدداً.');
    err.status = 401;
    throw err;
  }
  if (!res.ok || !data?.article) throw makeError(data, 'تعذر تحديث المقال.');
  return data.article;
}

export async function deleteArticle(token, id) {
  const res = await fetchWithTimeout(`/api/articles/${encodeURIComponent(id)}`, {
    method: 'DELETE',
    headers: authHeaders(token),
  });
  const data = await readJsonSafe(res);
  if (res.status === 401) {
    const err = makeError(data, 'انتهت الجلسة، يرجى تسجيل الدخول مجدداً.');
    err.status = 401;
    throw err;
  }
  if (!res.ok) throw makeError(data, 'تعذر حذف المقال.');
  return data;
}

export async function seedEmbeddedData(token) {
  const res = await fetchWithTimeout(
    '/api/admin/seed-embedded',
    {
      method: 'POST',
      headers: authHeaders(token, { Accept: 'application/json' }),
    },
    60000
  );
  const data = await readJsonSafe(res);
  if (res.status === 401) {
    const err = makeError(data, 'انتهت الجلسة، يرجى تسجيل الدخول مجدداً.');
    err.status = 401;
    throw err;
  }
  if (!res.ok || !data?.seeded) {
    throw makeError(data, 'تعذر ترحيل البيانات المدمجة إلى قاعدة البيانات.');
  }
  return data;
}
