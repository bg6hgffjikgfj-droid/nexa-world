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

/**
 * Public fetch of published D1 articles.
 * Silently returns [] when offline, running locally without Pages Functions, or before D1 is bound.
 */
export async function fetchPublishedArticles() {
  try {
    const res = await fetch('/api/articles', { headers: { Accept: 'application/json' } });
    if (!res.ok) return [];
    const ct = res.headers.get('content-type') || '';
    if (!ct.includes('application/json')) return [];
    const data = await res.json();
    return Array.isArray(data?.articles) ? data.articles : [];
  } catch {
    return [];
  }
}

export async function loginAdmin(password) {
  const res = await fetch('/api/admin/login', {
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

function authHeaders(token, extra = {}) {
  return {
    Authorization: `Bearer ${token}`,
    ...extra,
  };
}

export async function fetchAdminArticles(token) {
  const res = await fetch('/api/admin/articles', {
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

export async function uploadArticleImage(token, file) {
  const formData = new FormData();
  formData.append('image', file);
  const res = await fetch('/api/upload', {
    method: 'POST',
    headers: authHeaders(token),
    body: formData,
  });
  const data = await readJsonSafe(res);
  if (res.status === 401) {
    const err = makeError(data, 'انتهت الجلسة، يرجى تسجيل الدخول مجدداً.');
    err.status = 401;
    throw err;
  }
  if (!res.ok || !data?.url) throw makeError(data, 'فشل رفع الصورة إلى Cloudflare R2.');
  return data;
}

export async function createArticle(token, payload) {
  const res = await fetch('/api/articles', {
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
  const res = await fetch(`/api/articles/${encodeURIComponent(id)}`, {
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
  const res = await fetch(`/api/articles/${encodeURIComponent(id)}`, {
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
