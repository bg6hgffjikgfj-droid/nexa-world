const SAFE_KEY_REGEX = /^articles\/[a-f0-9-]+\.(jpg|png|webp)$/;

export async function onRequestGet({ params, env }) {
  if (!env.IMAGES_BUCKET) {
    return new Response('Storage not configured', { status: 503 });
  }

  const parts = Array.isArray(params.path) ? params.path : [params.path || ''];
  const key = parts.join('/');

  if (!SAFE_KEY_REGEX.test(key)) {
    return new Response('Not found', { status: 404 });
  }

  const object = await env.IMAGES_BUCKET.get(key);
  if (!object) {
    return new Response('Not found', { status: 404 });
  }

  const headers = new Headers();
  object.writeHttpMetadata(headers);
  if (!headers.get('Content-Type')) {
    headers.set(
      'Content-Type',
      key.endsWith('.png') ? 'image/png' : key.endsWith('.webp') ? 'image/webp' : 'image/jpeg'
    );
  }
  headers.set('Cache-Control', 'public, max-age=31536000, immutable');
  headers.set('X-Content-Type-Options', 'nosniff');
  headers.set('ETag', object.httpEtag);

  return new Response(object.body, { headers });
}
