import { mapDbRowToArticle, sanitizeImageUrl } from '../web/functions/api/_utils.js';

const STATIC_SITEMAP_PATHS = [
  '/',
  '/articles',
  '/apps',
  '/games',
  '/quizzes',
  '/challenges',
  '/facts',
];

export function escapeHtml(value) {
  return String(value ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

export function escapeXml(value) {
  return String(value ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');
}

function toAbsoluteUrl(rawUrl, origin) {
  const clean = sanitizeImageUrl(rawUrl);
  if (!clean) return '';
  if (clean.startsWith('/')) return `${origin}${clean}`;
  return clean;
}

function resolveArticleOgImage(article, origin) {
  if (article.imageUrl) {
    const abs = toAbsoluteUrl(article.imageUrl, origin);
    if (abs) return abs;
  }
  if (article.imageKey === 'science') return `${origin}/images/articles-science.jpg`;
  if (article.imageKey === 'tech_ai') return `${origin}/images/articles-ai-tech.jpg`;
  return `${origin}/images/hero-banner.jpg`;
}

function formatLastMod(row) {
  const candidates = [row?.updated_at, row?.publish_date];
  for (const val of candidates) {
    const s = String(val || '').trim();
    const m = s.match(/^(\d{4}-\d{2}-\d{2})/);
    if (m) return m[1];
  }
  return '';
}

function renderArticleBodyHtml(article) {
  const chunks = [];
  for (const p of article.paragraphs || []) {
    const text = String(p || '').trim();
    if (text) chunks.push(`<p>${escapeHtml(text)}</p>`);
  }
  for (const sec of article.sections || []) {
    const heading = String(sec?.heading || '').trim();
    const body = String(sec?.body || '').trim();
    if (heading) chunks.push(`<h2>${escapeHtml(heading)}</h2>`);
    if (body) {
      for (const para of body.split(/\n{2,}/)) {
        const t = para.trim();
        if (t) chunks.push(`<p>${escapeHtml(t)}</p>`);
      }
    }
  }
  if (chunks.length === 0 && article.body) {
    for (const para of String(article.body).split(/\n{2,}/)) {
      const t = para.trim();
      if (t) chunks.push(`<p>${escapeHtml(t)}</p>`);
    }
  }
  return chunks.join('\n      ');
}

export async function handleArticleSsr(request, env, articleId) {
  const url = new URL(request.url);
  if (!env.DB || !articleId) return null;

  let row;
  try {
    row = await env.DB.prepare(
      `SELECT id, title, category_id, category_title, summary, body, image_url, image_key,
              read_minutes, status, publish_date, created_at, updated_at
       FROM articles
       WHERE id = ? AND status = 'published'`
    )
      .bind(articleId)
      .first();
  } catch {
    return null;
  }

  if (!row) return null;

  const origin = url.origin;
  const article = mapDbRowToArticle(row);
  const encodedId = encodeURIComponent(article.id);
  const canonicalUrl = `${origin}/article/${encodedId}`;
  const appUrl = `${canonicalUrl}?app=1`;
  const ogImage = resolveArticleOgImage(article, origin);
  const description = String(article.summary || article.title || '').trim().slice(0, 300);
  const bodyHtml = renderArticleBodyHtml(article);
  const coverHtml = article.imageUrl || article.imageKey === 'science' || article.imageKey === 'tech_ai'
    ? `<img src="${escapeHtml(ogImage)}" alt="${escapeHtml(article.title)}" class="cover" width="800" height="320" loading="lazy" decoding="async">`
    : '';

  const html = `<!doctype html>
<html lang="ar" dir="rtl">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>${escapeHtml(article.title)} | Nexa World</title>
    <meta name="description" content="${escapeHtml(description)}" />
    <link rel="canonical" href="${escapeHtml(canonicalUrl)}" />
    <meta name="theme-color" content="#0B1B3B" />
    <link rel="icon" type="image/png" href="/favicon.png" />

    <meta property="og:type" content="article" />
    <meta property="og:locale" content="ar_AR" />
    <meta property="og:site_name" content="Nexa World" />
    <meta property="og:title" content="${escapeHtml(article.title)}" />
    <meta property="og:description" content="${escapeHtml(description)}" />
    <meta property="og:url" content="${escapeHtml(canonicalUrl)}" />
    <meta property="og:image" content="${escapeHtml(ogImage)}" />

    <meta name="twitter:card" content="summary_large_image" />
    <meta name="twitter:title" content="${escapeHtml(article.title)}" />
    <meta name="twitter:description" content="${escapeHtml(description)}" />
    <meta name="twitter:image" content="${escapeHtml(ogImage)}" />

    <style>
      body { margin: 0; font-family: system-ui, -apple-system, "Segoe UI", Tahoma, Arial, sans-serif; background: #F3F7FC; color: #0B1B3B; line-height: 1.85; }
      .wrap { max-width: 780px; margin: 0 auto; padding: 16px; }
      .topbar { display: flex; justify-content: space-between; align-items: center; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
      .brand { font-weight: 800; color: #0B1B3B; text-decoration: none; font-size: 1.05rem; }
      .card { background: #fff; border: 1px solid #D9E4F2; border-radius: 16px; padding: 20px; }
      .cover { width: 100%; max-height: 320px; object-fit: cover; border-radius: 14px; margin-bottom: 16px; display: block; }
      .meta { display: flex; flex-wrap: wrap; gap: 8px; margin: 10px 0 18px; font-size: 0.82rem; color: #475C7D; }
      .pill { background: #E6F4FA; color: #0284C7; padding: 4px 10px; border-radius: 999px; font-weight: 700; }
      h1 { margin: 0 0 8px; font-size: clamp(1.35rem, 4vw, 1.9rem); line-height: 1.4; }
      h2 { margin: 22px 0 8px; font-size: 1.2rem; color: #0B1B3B; }
      p { margin: 0 0 14px; color: #1E293B; }
      .summary { color: #475C7D; font-size: 0.96rem; }
      .actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 22px; }
      .btn { display: inline-flex; align-items: center; justify-content: center; min-height: 44px; padding: 10px 18px; border-radius: 12px; font-weight: 800; text-decoration: none; font-size: 0.94rem; }
      .btn-primary { background: #F59E0B; color: #0B1B3B; }
      .btn-secondary { background: #fff; color: #0B1B3B; border: 1px solid #CBD5E1; }
    </style>
  </head>
  <body>
    <main class="wrap">
      <nav class="topbar" aria-label="التنقل">
        <a class="brand" href="/">Nexa World</a>
        <a class="btn btn-primary" href="${escapeHtml(appUrl)}">فتح المقال في التطبيق</a>
      </nav>
      <article class="card">
        ${coverHtml}
        <span class="pill">${escapeHtml(article.category || 'مقال')}</span>
        <h1>${escapeHtml(article.title)}</h1>
        ${description ? `<p class="summary">${escapeHtml(description)}</p>` : ''}
        <div class="meta">
          <span>تاريخ النشر: ${escapeHtml(article.publishDate || '')}</span>
          <span>• ${escapeHtml(article.readMinutes)} دقائق قراءة</span>
        </div>
        ${bodyHtml}
        <div class="actions">
          <a class="btn btn-primary" href="${escapeHtml(appUrl)}">فتح المقال في التطبيق</a>
          <a class="btn btn-secondary" href="/articles">جميع المقالات</a>
          <a class="btn btn-secondary" href="/">الصفحة الرئيسية</a>
        </div>
      </article>
    </main>
  </body>
</html>`;

  return new Response(html, {
    status: 200,
    headers: {
      'Content-Type': 'text/html; charset=utf-8',
      'Cache-Control': 'public, max-age=300, stale-while-revalidate=600',
      'X-Content-Type-Options': 'nosniff',
    },
  });
}

export async function handleSitemapXml(request, env) {
  const origin = new URL(request.url).origin;
  const urls = [];

  for (const path of STATIC_SITEMAP_PATHS) {
    urls.push({
      loc: `${origin}${path}`,
      lastmod: '',
      priority: path === '/' ? '1.0' : '0.8',
    });
  }

  if (env.DB) {
    try {
      const { results } = await env.DB.prepare(
        `SELECT id, publish_date, updated_at
         FROM articles
         WHERE status = 'published'
         ORDER BY publish_date DESC, id ASC
         LIMIT 50000`
      ).all();

      for (const row of results || []) {
        if (!row?.id) continue;
        urls.push({
          loc: `${origin}/article/${encodeURIComponent(String(row.id))}`,
          lastmod: formatLastMod(row),
          priority: '0.9',
        });
      }
    } catch {
      // Fall back to static routes if D1 is temporarily unavailable
    }
  }

  const body = urls
    .map((entry) => {
      const lastmodTag = entry.lastmod ? `<lastmod>${escapeXml(entry.lastmod)}</lastmod>` : '';
      return `  <url><loc>${escapeXml(entry.loc)}</loc>${lastmodTag}<priority>${entry.priority}</priority></url>`;
    })
    .join('\n');

  const xml = `<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
${body}
</urlset>`;

  return new Response(xml, {
    status: 200,
    headers: {
      'Content-Type': 'application/xml; charset=utf-8',
      'Cache-Control': 'public, max-age=3600, stale-while-revalidate=86400',
      'X-Content-Type-Options': 'nosniff',
    },
  });
}

export function handleRobotsTxt(request) {
  const origin = new URL(request.url).origin;
  const text = `User-agent: *
Allow: /
Disallow: /admin
Disallow: /api/

Sitemap: ${origin}/sitemap.xml
`;

  return new Response(text, {
    status: 200,
    headers: {
      'Content-Type': 'text/plain; charset=utf-8',
      'Cache-Control': 'public, max-age=86400',
      'X-Content-Type-Options': 'nosniff',
    },
  });
}
