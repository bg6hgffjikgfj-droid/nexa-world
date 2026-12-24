import { MAX_IMAGE_BYTES, detectImageTypeFromBytes, errorJson, json, requireAdmin } from './_utils.js';

export async function onRequestPost({ request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;

  if (!env.IMAGES_BUCKET) {
    return errorJson('حاوية Cloudflare R2 (الربط IMAGES_BUCKET) غير مرتبطة بالمشروع بعد.', 503);
  }

  let formData;
  try {
    formData = await request.formData();
  } catch {
    return errorJson('تعذر قراءة ملف الصورة المرفوع.', 400);
  }

  const file = formData.get('image');
  if (!file || typeof file === 'string' || typeof file.arrayBuffer !== 'function') {
    return errorJson('يرجى اختيار صورة صالحة للرفع.', 400);
  }

  if (file.size <= 0 || file.size > MAX_IMAGE_BYTES) {
    return errorJson('حجم الصورة يجب ألا يتجاوز 2 ميجابايت بعد الضغط.', 413);
  }

  const arrayBuffer = await file.arrayBuffer();
  const bytes = new Uint8Array(arrayBuffer);
  const detected = detectImageTypeFromBytes(bytes);

  if (!detected) {
    return errorJson('نوع الملف غير مدعوم — يُسمح فقط بصور JPEG أو PNG أو WebP.', 415);
  }

  const key = `articles/${crypto.randomUUID()}.${detected.ext}`;

  try {
    await env.IMAGES_BUCKET.put(key, arrayBuffer, {
      httpMetadata: {
        contentType: detected.mime,
        cacheControl: 'public, max-age=31536000, immutable',
      },
    });

    const publicBase = String(env.R2_PUBLIC_URL || '').trim().replace(/\/+$/, '');
    const url = publicBase ? `${publicBase}/${key}` : `/api/media/${key}`;

    return json({ key, url, contentType: detected.mime, size: bytes.length }, 201);
  } catch {
    return errorJson('فشل رفع الصورة إلى Cloudflare R2.', 500);
  }
}
