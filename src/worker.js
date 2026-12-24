import { onRequestPost as adminLoginPost } from '../web/functions/api/admin/login.js';
import { onRequestGet as adminArticlesGet } from '../web/functions/api/admin/articles.js';
import {
  onRequestGet as articlesGet,
  onRequestPost as articlesPost,
} from '../web/functions/api/articles/index.js';
import {
  onRequestGet as articleByIdGet,
  onRequestPut as articleByIdPut,
  onRequestDelete as articleByIdDelete,
} from '../web/functions/api/articles/[id].js';
import { onRequestPost as uploadPost } from '../web/functions/api/upload.js';
import { onRequestGet as mediaGet } from '../web/functions/api/media/[[path]].js';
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
import { errorJson } from '../web/functions/api/_utils.js';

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

  // POST /api/upload
  if (pathname === '/api/upload') {
    if (method === 'POST') return uploadPost(baseContext);
    return errorJson('طريقة الطلب غير مسموحة.', 405);
  }

  // GET /api/media/*
  if (pathname.startsWith('/api/media/')) {
    if (method !== 'GET') return errorJson('طريقة الطلب غير مسموحة.', 405);
    const rest = pathname.slice('/api/media/'.length);
    const parts = rest.split('/').filter(Boolean).map(decodeSegment);
    return mediaGet({ ...baseContext, params: { path: parts } });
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

  return errorJson('المسار غير موجود.', 404);
}

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);

    if (url.pathname === '/api' || url.pathname.startsWith('/api/')) {
      return handleApiRequest(request, env, ctx);
    }

    if (env.ASSETS && typeof env.ASSETS.fetch === 'function') {
      return env.ASSETS.fetch(request);
    }

    return new Response('Assets binding (ASSETS) is not configured.', { status: 500 });
  },
};
