export const FETCH_TIMEOUT_MS = 15000;

export function makeNetworkError(err) {
  if (err?.name === 'AbortError') {
    const timeoutErr = new Error('انتهت مهلة الاتصال بالخادم (15 ثانية). تحقق من الإنترنت وحاول مجدداً.');
    timeoutErr.isNetwork = true;
    timeoutErr.isTimeout = true;
    return timeoutErr;
  }
  const netErr = new Error('تعذر الاتصال بالإنترنت. تحقق من الشبكة وحاول مجدداً.');
  netErr.isNetwork = true;
  return netErr;
}

export async function fetchWithTimeout(url, options = {}, timeoutMs = FETCH_TIMEOUT_MS) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    return await fetch(url, { ...options, signal: controller.signal });
  } catch (err) {
    throw makeNetworkError(err);
  } finally {
    clearTimeout(timer);
  }
}
