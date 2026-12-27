export const BASE_URL = import.meta.env.BASE_URL || '/';
export const BASE_PATH = BASE_URL.replace(/\/+$/, '');

/**
 * Resolves a static asset path inside public/ against Vite's configured base (/nexa-world/).
 * Leaves absolute external URLs (http://, https://) unchanged.
 */
export function publicAsset(rawPath) {
  const value = String(rawPath || '').trim();
  if (!value) return '';
  if (/^https?:\/\//i.test(value)) return value;
  if (BASE_PATH && value.startsWith(`${BASE_PATH}/`)) return value;
  const cleaned = value.replace(/^\/+/, '');
  return `${BASE_URL}${cleaned}`;
}

/**
 * Strips the deployment base prefix (e.g. /nexa-world) from window.location.pathname
 * so internal routes stay clean (/, /admin, /articles, /article/:id).
 */
export function stripBasePath(pathname) {
  const raw = String(pathname || '/');
  if (!BASE_PATH) return raw || '/';
  if (raw === BASE_PATH || raw === `${BASE_PATH}/`) return '/';
  if (raw.startsWith(`${BASE_PATH}/`)) {
    return raw.slice(BASE_PATH.length) || '/';
  }
  return raw || '/';
}

/**
 * Prepends the deployment base prefix (e.g. /nexa-world) to an internal route path
 * for history.pushState and shareable absolute URLs.
 */
export function withBasePath(routePath) {
  const clean = String(routePath || '/');
  const normalized = clean.startsWith('/') ? clean : `/${clean}`;
  if (!BASE_PATH) return normalized;
  if (normalized === '/') return `${BASE_PATH}/`;
  return `${BASE_PATH}${normalized}`;
}
