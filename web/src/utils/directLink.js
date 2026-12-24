const DIRECT_LINK_URL = 'https://motionless-bus.com/rX5Lb1';

/**
 * Opens the Direct Link in a new tab at most once per session per section
 * ('quizzes' | 'articles' | 'games') without blocking the user's original action.
 */
export function triggerSectionDirectLink(section) {
  const key = `nexa_direct_link_${section}`;
  try {
    if (window.sessionStorage.getItem(key) === '1') {
      return false;
    }
    window.sessionStorage.setItem(key, '1');
    window.open(DIRECT_LINK_URL, '_blank', 'noopener,noreferrer');
    return true;
  } catch {
    return false;
  }
}
