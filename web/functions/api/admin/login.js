import { constantTimeEqual, errorJson, json, signAdminToken } from '../_utils.js';

export async function onRequestPost({ request, env }) {
  if (!env.ADMIN_PASSWORD || !String(env.ADMIN_PASSWORD).trim()) {
    return errorJson('لم يتم ضبط متغير البيئة ADMIN_PASSWORD في إعدادات Cloudflare Pages بعد.', 503);
  }

  let body;
  try {
    body = await request.json();
  } catch {
    return errorJson('صيغة الطلب غير صالحة.', 400);
  }

  const submitted = typeof body?.password === 'string' ? body.password : '';
  if (!submitted) {
    return errorJson('يرجى إدخال كلمة المرور.', 400);
  }

  if (!constantTimeEqual(submitted, String(env.ADMIN_PASSWORD))) {
    return errorJson('كلمة المرور غير صحيحة.', 401);
  }

  const token = await signAdminToken(env);
  return json({ token, expiresIn: 86400 });
}
