const TOKEN_TTL_SECONDS = 60 * 60 * 24; // 24 hours

export const ARTICLE_CATEGORIES = [
  { id: 'science', title: 'معلومات عامة وحقائق علمية' },
  { id: 'tech_ai', title: 'التكنولوجيا والذكاء الاصطناعي' },
  { id: 'history', title: 'التاريخ والحضارات' },
  { id: 'geography', title: 'الجغرافيا والدول' },
  { id: 'islamic', title: 'الثقافة الإسلامية' },
  { id: 'english', title: 'تعلم اللغة الإنجليزية' },
  { id: 'learning_skills', title: 'نصائح التعلم وتنمية المهارات' },
];

export const MAX_IMAGE_BYTES = 2 * 1024 * 1024; // 2 MB after client-side compression

export function json(data, status = 200, extraHeaders = {}) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      'Content-Type': 'application/json; charset=utf-8',
      'Cache-Control': 'no-store',
      'X-Content-Type-Options': 'nosniff',
      ...extraHeaders,
    },
  });
}

export function errorJson(message, status = 400) {
  return json({ error: message }, status);
}

export function constantTimeEqual(a, b) {
  const enc = new TextEncoder();
  const ab = enc.encode(String(a ?? ''));
  const bb = enc.encode(String(b ?? ''));
  if (ab.length !== bb.length) {
    let dummy = 0;
    for (let i = 0; i < ab.length; i++) dummy |= ab[i] ^ ab[i];
    return dummy !== 0 ? false : false;
  }
  let diff = 0;
  for (let i = 0; i < ab.length; i++) diff |= ab[i] ^ bb[i];
  return diff === 0;
}

function base64UrlEncode(bytes) {
  let binary = '';
  for (let i = 0; i < bytes.length; i++) binary += String.fromCharCode(bytes[i]);
  return btoa(binary).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

function base64UrlDecode(str) {
  const padded = str.replace(/-/g, '+').replace(/_/g, '/') + '==='.slice((str.length + 3) % 4);
  const binary = atob(padded);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
  return bytes;
}

async function importHmacKey(secret) {
  const raw = new TextEncoder().encode(`nexa-world-admin-v1:${secret}`);
  return crypto.subtle.importKey('raw', raw, { name: 'HMAC', hash: 'SHA-256' }, false, ['sign', 'verify']);
}

export async function signAdminToken(env) {
  const secret = env.ADMIN_SESSION_SECRET || env.ADMIN_PASSWORD;
  const now = Math.floor(Date.now() / 1000);
  const payload = JSON.stringify({ role: 'admin', iat: now, exp: now + TOKEN_TTL_SECONDS });
  const payloadB64 = base64UrlEncode(new TextEncoder().encode(payload));
  const key = await importHmacKey(secret);
  const sig = await crypto.subtle.sign('HMAC', key, new TextEncoder().encode(payloadB64));
  return `${payloadB64}.${base64UrlEncode(new Uint8Array(sig))}`;
}

export async function verifyAdminToken(token, env) {
  if (!token || !env.ADMIN_PASSWORD) return false;
  const parts = token.split('.');
  if (parts.length !== 2) return false;
  const [payloadB64, sigB64] = parts;
  try {
    const secret = env.ADMIN_SESSION_SECRET || env.ADMIN_PASSWORD;
    const key = await importHmacKey(secret);
    const sigBytes = base64UrlDecode(sigB64);
    const valid = await crypto.subtle.verify('HMAC', key, sigBytes, new TextEncoder().encode(payloadB64));
    if (!valid) return false;
    const payload = JSON.parse(new TextDecoder().decode(base64UrlDecode(payloadB64)));
    const now = Math.floor(Date.now() / 1000);
    return payload?.role === 'admin' && typeof payload.exp === 'number' && payload.exp > now;
  } catch {
    return false;
  }
}

export async function requireAdmin(request, env) {
  if (!env.ADMIN_PASSWORD || !String(env.ADMIN_PASSWORD).trim()) {
    return errorJson('متغير البيئة ADMIN_PASSWORD غير مضبوط في إعدادات Cloudflare Pages.', 503);
  }
  const auth = request.headers.get('Authorization') || '';
  const token = auth.startsWith('Bearer ') ? auth.slice(7).trim() : '';
  const ok = await verifyAdminToken(token, env);
  if (!ok) {
    return errorJson('غير مصرح — يرجى تسجيل الدخول كمدير.', 401);
  }
  return null;
}

export function estimateReadMinutes(bodyText) {
  const words = String(bodyText || '').trim().split(/\s+/).filter(Boolean).length;
  return Math.max(1, Math.ceil(words / 180));
}

export function sanitizeImageUrl(url) {
  const raw = String(url || '').trim();
  if (!raw) return '';
  if (raw.startsWith('/api/media/') || raw.startsWith('/images/')) return raw;
  try {
    const parsed = new URL(raw);
    if (parsed.protocol === 'https:' || parsed.protocol === 'http:') return parsed.toString();
  } catch {
    return '';
  }
  return '';
}

export function detectImageTypeFromBytes(bytes) {
  if (!bytes || bytes.length < 12) return null;
  // JPEG: FF D8 FF
  if (bytes[0] === 0xff && bytes[1] === 0xd8 && bytes[2] === 0xff) {
    return { mime: 'image/jpeg', ext: 'jpg' };
  }
  // PNG: 89 50 4E 47 0D 0A 1A 0A
  if (
    bytes[0] === 0x89 && bytes[1] === 0x50 && bytes[2] === 0x4e && bytes[3] === 0x47 &&
    bytes[4] === 0x0d && bytes[5] === 0x0a && bytes[6] === 0x1a && bytes[7] === 0x0a
  ) {
    return { mime: 'image/png', ext: 'png' };
  }
  // WebP: RIFF....WEBP
  if (
    bytes[0] === 0x52 && bytes[1] === 0x49 && bytes[2] === 0x46 && bytes[3] === 0x46 &&
    bytes[8] === 0x57 && bytes[9] === 0x45 && bytes[10] === 0x42 && bytes[11] === 0x50
  ) {
    return { mime: 'image/webp', ext: 'webp' };
  }
  return null;
}

export function mapDbRowToArticle(row) {
  if (!row) return null;
  const rawBody = String(row.body || '');
  const blocks = rawBody
    .split(/\n{2,}/)
    .map((b) => b.trim())
    .filter(Boolean);

  const paragraphs = [];
  const sections = [];
  let currentHeading = null;
  let currentLines = [];

  for (const block of blocks) {
    if (block.startsWith('## ')) {
      if (currentHeading !== null) {
        sections.push({ heading: currentHeading, body: currentLines.join('\n\n') });
      }
      currentHeading = block.slice(3).trim();
      currentLines = [];
    } else if (currentHeading !== null) {
      currentLines.push(block);
    } else {
      paragraphs.push(block);
    }
  }
  if (currentHeading !== null) {
    sections.push({ heading: currentHeading, body: currentLines.join('\n\n') });
  }

  return {
    id: row.id,
    title: row.title,
    category: row.category_title,
    categoryId: row.category_id,
    summary: row.summary,
    body: rawBody,
    readMinutes: row.read_minutes || estimateReadMinutes(rawBody),
    publishDate: row.publish_date,
    status: row.status,
    imageUrl: row.image_url || '',
    imageKey: row.image_key || '',
    paragraphs,
    sections,
    keyTakeaway: '',
    relatedQuizIds: [],
    isRemote: true,
    createdAt: row.created_at,
    updatedAt: row.updated_at,
  };
}
