/**
 * Safe Telegram Mini App helper.
 * Calls ready() and expand() inside Telegram; gracefully does nothing in normal browsers.
 */
export function initTelegramMiniApp() {
  try {
    const tg = window?.Telegram?.WebApp;
    if (!tg) return false;
    if (typeof tg.ready === 'function') tg.ready();
    if (typeof tg.expand === 'function') tg.expand();
    return Boolean(tg.initData || tg.platform && tg.platform !== 'unknown');
  } catch {
    return false;
  }
}

export function isTelegramMiniApp() {
  try {
    const tg = window?.Telegram?.WebApp;
    return Boolean(tg && (tg.initData || (tg.platform && tg.platform !== 'unknown')));
  } catch {
    return false;
  }
}
