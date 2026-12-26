import { onRequestPost as adminLoginPost } from '../web/functions/api/admin/login.js';
import { onRequestGet as adminArticlesGet } from '../web/functions/api/admin/articles.js';
import { onRequestPost as adminSeedEmbeddedPost } from '../web/functions/api/admin/seed-embedded.js';
import {
  onRequestGet as articlesGet,
  onRequestPost as articlesPost,
} from '../web/functions/api/articles/index.js';
import {
  onRequestGet as articleByIdGet,
  onRequestPut as articleByIdPut,
  onRequestDelete as articleByIdDelete,
} from '../web/functions/api/articles/[id].js';
import { onRequestGet as gamesGet } from '../web/functions/api/games/index.js';
import {
  onRequestGet as adminGamesGet,
  onRequestPost as adminGamesPost,
} from '../web/functions/api/admin/games/index.js';
import {
  onRequestPut as adminGameByIdPut,
  onRequestDelete as adminGameByIdDelete,
} from '../web/functions/api/admin/games/[id].js';
import { onRequestPost as adminGameItemsPost } from '../web/functions/api/admin/game-items/index.js';
import {
  onRequestPut as adminGameItemByIdPut,
  onRequestDelete as adminGameItemByIdDelete,
} from '../web/functions/api/admin/game-items/[id].js';
import { onRequestGet as appsGet } from '../web/functions/api/apps/index.js';
import {
  onRequestGet as adminAppsGet,
  onRequestPost as adminAppsPost,
} from '../web/functions/api/admin/apps/index.js';
import {
  onRequestPut as adminAppByIdPut,
  onRequestDelete as adminAppByIdDelete,
} from '../web/functions/api/admin/apps/[id].js';
import { errorJson } from '../web/functions/api/_utils.js';
import { handleArticleSsr, handleRobotsTxt, handleSitemapXml } from './seo.js';

function decodeSegment(value) {
  try {
    return decodeURIComponent(value);
  } catch {
    return value;
  }
}

async function handleApiRequest(request, env, ctx) {
  const url = new URL(request.url);
  const pathname = url.pathname.replace(/\/+$/, '') || '/';
  const method = request.method.toUpperCase();
  const baseContext = {
    request,
    env,
    params: {},
    waitUntil: (promise) => ctx?.waitUntil?.(promise),
  };

  // POST /api/admin/login — verifies env.ADMIN_PASSWORD
  if (pathname === '/api/admin/login') {
    if (method === 'POST') return adminLoginPost(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // GET /api/admin/articles
  if (pathname === '/api/admin/articles') {
    if (method === 'GET') return adminArticlesGet(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // POST /api/admin/seed-embedded — idempotent migration of bundled articles/games into D1
  if (pathname === '/api/admin/seed-embedded') {
    if (method === 'POST') return adminSeedEmbeddedPost(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // GET, POST /api/articles
  if (pathname === '/api/articles') {
    if (method === 'GET') return articlesGet(baseContext);
    if (method === 'POST') return articlesPost(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // GET, PUT, DELETE /api/articles/:id
  if (pathname.startsWith('/api/articles/')) {
    const id = decodeSegment(pathname.slice('/api/articles/'.length));
    if (!id || id.includes('/')) return errorJson('معرّف المقال غير صالح.', 400);
    const paramsContext = { ...baseContext, params: { id } };
    if (method === 'GET') return articleByIdGet(paramsContext);
    if (method === 'PUT') return articleByIdPut(paramsContext);
    if (method === 'DELETE') return articleByIdDelete(paramsContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // GET /api/games
  if (pathname === '/api/games') {
    if (method === 'GET') return gamesGet(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // GET, POST /api/admin/games
  if (pathname === '/api/admin/games') {
    if (method === 'GET') return adminGamesGet(baseContext);
    if (method === 'POST') return adminGamesPost(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // PUT, DELETE /api/admin/games/:id
  if (pathname.startsWith('/api/admin/games/')) {
    const id = decodeSegment(pathname.slice('/api/admin/games/'.length));
    if (!id || id.includes('/')) return errorJson('معرّف اللعبة غير صالح.', 400);
    const paramsContext = { ...baseContext, params: { id } };
    if (method === 'PUT') return adminGameByIdPut(paramsContext);
    if (method === 'DELETE') return adminGameByIdDelete(paramsContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // POST /api/admin/game-items
  if (pathname === '/api/admin/game-items') {
    if (method === 'POST') return adminGameItemsPost(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // PUT, DELETE /api/admin/game-items/:id
  if (pathname.startsWith('/api/admin/game-items/')) {
    const id = decodeSegment(pathname.slice('/api/admin/game-items/'.length));
    if (!id || id.includes('/')) return errorJson('معرّف العنصر غير صالح.', 400);
    const paramsContext = { ...baseContext, params: { id } };
    if (method === 'PUT') return adminGameItemByIdPut(paramsContext);
    if (method === 'DELETE') return adminGameItemByIdDelete(paramsContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // GET /api/apps
  if (pathname === '/api/apps') {
    if (method === 'GET') return appsGet(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // GET, POST /api/admin/apps
  if (pathname === '/api/admin/apps') {
    if (method === 'GET') return adminAppsGet(baseContext);
    if (method === 'POST') return adminAppsPost(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // PUT, DELETE /api/admin/apps/:id
  if (pathname.startsWith('/api/admin/apps/')) {
    const id = decodeSegment(pathname.slice('/api/admin/apps/'.length));
    if (!id || id.includes('/')) return errorJson('معرّف التطبيق غير صالح.', 400);
    const paramsContext = { ...baseContext, params: { id } };
    if (method === 'PUT') return adminAppByIdPut(paramsContext);
    if (method === 'DELETE') return adminAppByIdDelete(paramsContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  return errorJson('المسار غير موجود.', 404);
}

function getStaticCacheControl(pathname) {
  if (pathname.startsWith('/assets/')) {
    return 'public, max-age=31536000, immutable';
  }
  if (pathname === '/sw.js') {
    return 'no-cache';
  }
  if (
    pathname.startsWith('/images/') ||
    pathname.startsWith('/icons/') ||
    pathname === '/favicon.png'
  ) {
    return 'public, max-age=604800, stale-while-revalidate=86400';
  }
  return 'public, max-age=300, stale-while-revalidate=600';
}

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);

    const method = request.method.toUpperCase();

    if (url.pathname === '/api' || url.pathname.startsWith('/api/')) {
      return handleApiRequest(request, env, ctx);
    }

    if ((method === 'GET' || method === 'HEAD') && url.pathname === '/robots.txt') {
      return handleRobotsTxt(request);
    }

    if ((method === 'GET' || method === 'HEAD') && url.pathname === '/sitemap.xml') {
      return handleSitemapXml(request, env);
    }

    if (
      (method === 'GET' || method === 'HEAD') &&
      url.pathname.startsWith('/article/') &&
      url.searchParams.get('app') !== '1'
    ) {
      const rawSegment = url.pathname.slice('/article/'.length).replace(/\/+$/, '');
      if (rawSegment && !rawSegment.includes('/')) {
        const ssrResponse = await handleArticleSsr(request, env, decodeSegment(rawSegment));
        if (ssrResponse) return ssrResponse;
      }
    }

    if (env.ASSETS && typeof env.ASSETS.fetch === 'function') {
      const response = await env.ASSETS.fetch(request);
      if (!response.ok || request.method.toUpperCase() !== 'GET') {
        return response;
      }
      const headers = new Headers(response.headers);
      headers.set('Cache-Control', getStaticCacheControl(url.pathname));
      return new Response(response.body, {
        status: response.status,
        statusText: response.statusText,
        headers,
      });
    }

    return new Response('Assets binding (ASSETS) is not configured.', { status: 500 });
  },
};
