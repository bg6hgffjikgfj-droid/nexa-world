export const QUIZ_BASE_XP = 10;
export const GAME_BASE_XP = 10;
export const DAILY_FIRST_ACTIVITY_BONUS_XP = 20;

export const BADGES = [
  { id: 'first_quiz', title: 'أول اختبار', description: 'أكمل اختباراً واحداً بنجاح', target: 1 },
  { id: 'ten_quizzes', title: '10 اختبارات', description: 'أكمل 10 اختبارات كاملة', target: 10 },
  { id: 'first_game', title: 'أول لعبة', description: 'أنهِ جولة كاملة في أي لعبة', target: 1 },
  { id: 'ten_games', title: '10 ألعاب', description: 'أنهِ 10 جولات ألعاب مكتملة', target: 10 },
  { id: 'perfect_score', title: 'نتيجة كاملة', description: 'حقق 100% في أي اختبار', target: 1 },
  { id: 'xp_500', title: '500 XP', description: 'اجمع 500 نقطة خبرة', target: 500 },
  { id: 'xp_1000', title: '1000 XP', description: 'اجمع 1000 نقطة خبرة', target: 1000 },
  { id: 'streak_3', title: '3 أيام متتالية', description: 'حافظ على نشاطك 3 أيام متواصلة', target: 3 },
  { id: 'streak_7', title: '7 أيام متتالية', description: 'حافظ على نشاطك 7 أيام متواصلة', target: 7 },
];

export function todayIsoDate() {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${y}-${m}-${day}`;
}

export function parseIsoToEpochDay(dateStr) {
  if (!dateStr || typeof dateStr !== 'string') return null;
  const parts = dateStr.trim().split('-');
  if (parts.length !== 3) return null;
  const [y, m, d] = parts.map(Number);
  if (!Number.isInteger(y) || !Number.isInteger(m) || !Number.isInteger(d)) return null;
  const dt = new Date(Date.UTC(y, m - 1, d));
  if (dt.getUTCFullYear() !== y || dt.getUTCMonth() + 1 !== m || dt.getUTCDate() !== d) return null;
  return Math.floor(dt.getTime() / 86400000);
}

export function computeLevelInfo(totalXp) {
  const safeXp = Math.max(0, totalXp || 0);
  let level = 1;
  let remaining = safeXp;
  let required = 100;
  while (remaining >= required) {
    remaining -= required;
    level += 1;
    required = level * 100;
  }
  return {
    level,
    totalXp: safeXp,
    xpIntoCurrentLevel: remaining,
    xpRequiredForNextLevel: required,
    xpRemainingToNextLevel: required - remaining,
    progressPercent: Math.min(100, Math.round((remaining / required) * 100)),
  };
}

export function effectiveStreak(storedStreak, lastActivityDate, todayDate = todayIsoDate()) {
  if (!storedStreak || !lastActivityDate) return 0;
  const lastDay = parseIsoToEpochDay(lastActivityDate);
  const todayDay = parseIsoToEpochDay(todayDate);
  if (lastDay === null || todayDay === null) return 0;
  const diff = todayDay - lastDay;
  return diff >= 0 && diff <= 1 ? storedStreak : 0;
}

export function updateStreakOnActivity(currentStreak, bestStreak, lastActivityDate, todayDate = todayIsoDate()) {
  const todayDay = parseIsoToEpochDay(todayDate);
  const lastDay = parseIsoToEpochDay(lastActivityDate);

  if (todayDay === null) {
    const safe = Math.max(1, currentStreak || 0);
    return {
      newCurrentStreak: safe,
      newBestStreak: Math.max(bestStreak || 0, safe),
      newLastActivityDate: lastActivityDate || todayDate,
      dailyBonusAwarded: 0,
    };
  }
  if (lastDay === null) {
    return {
      newCurrentStreak: 1,
      newBestStreak: Math.max(bestStreak || 0, 1),
      newLastActivityDate: todayDate,
      dailyBonusAwarded: DAILY_FIRST_ACTIVITY_BONUS_XP,
    };
  }
  const diff = todayDay - lastDay;
  if (diff === 0) {
    const safe = Math.max(1, currentStreak || 0);
    return {
      newCurrentStreak: safe,
      newBestStreak: Math.max(bestStreak || 0, safe),
      newLastActivityDate: lastActivityDate,
      dailyBonusAwarded: 0,
    };
  }
  if (diff === 1) {
    const updated = Math.max(0, currentStreak || 0) + 1;
    return {
      newCurrentStreak: updated,
      newBestStreak: Math.max(bestStreak || 0, updated),
      newLastActivityDate: todayDate,
      dailyBonusAwarded: DAILY_FIRST_ACTIVITY_BONUS_XP,
    };
  }
  if (diff > 1) {
    return {
      newCurrentStreak: 1,
      newBestStreak: Math.max(bestStreak || 0, 1),
      newLastActivityDate: todayDate,
      dailyBonusAwarded: DAILY_FIRST_ACTIVITY_BONUS_XP,
    };
  }
  return {
    newCurrentStreak: currentStreak || 0,
    newBestStreak: bestStreak || 0,
    newLastActivityDate: lastActivityDate,
    dailyBonusAwarded: 0,
  };
}

export function evaluateUnlockedBadges({
  existingUnlocked = [],
  completedQuizzes = 0,
  completedGames = 0,
  perfectQuizCount = 0,
  totalXp = 0,
  bestStreak = 0,
}) {
  const set = new Set(existingUnlocked);
  if (completedQuizzes >= 1) set.add('first_quiz');
  if (completedQuizzes >= 10) set.add('ten_quizzes');
  if (completedGames >= 1) set.add('first_game');
  if (completedGames >= 10) set.add('ten_games');
  if (perfectQuizCount >= 1) set.add('perfect_score');
  if (totalXp >= 500) set.add('xp_500');
  if (totalXp >= 1000) set.add('xp_1000');
  if (bestStreak >= 3) set.add('streak_3');
  if (bestStreak >= 7) set.add('streak_7');
  return Array.from(set);
}

export function badgeProgressValue(badgeId, state) {
  switch (badgeId) {
    case 'first_quiz':
    case 'ten_quizzes':
      return state.completedQuizzesCount;
    case 'first_game':
    case 'ten_games':
      return state.completedGamesCount;
    case 'perfect_score':
      return state.perfectQuizCount;
    case 'xp_500':
    case 'xp_1000':
      return state.totalXp;
    case 'streak_3':
    case 'streak_7':
      return state.bestStreak;
    default:
      return 0;
  }
}
