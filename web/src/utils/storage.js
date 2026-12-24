import {
  BADGES,
  GAME_BASE_XP,
  QUIZ_BASE_XP,
  computeLevelInfo,
  evaluateUnlockedBadges,
  todayIsoDate,
  updateStreakOnActivity,
} from './progress';

const STORAGE_KEY = 'nexa_world_state_v1';

export const DEFAULT_STATE = {
  isDarkMode: false,
  fontSize: 'NORMAL',
  autoExplanation: true,
  bookmarkedFactIds: [],
  bestDailyScore: 0,
  lastDailyDate: '',
  lastDailyScore: 0,
  completedQuizzesCount: 0,
  completedGamesCount: 0,
  perfectQuizCount: 0,
  totalXp: 0,
  currentStreak: 0,
  bestStreak: 0,
  lastActivityDate: '',
  unlockedBadgeIds: [],
  quizBestScores: {},
  gameBestScores: {},
  bestStroopScore: 0,
  bestMathScore: 0,
  bestMemoryMoves: 0,
  seenGameItems: {},
};

export function loadState() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return { ...DEFAULT_STATE };
    const parsed = JSON.parse(raw);
    return {
      ...DEFAULT_STATE,
      ...parsed,
      bookmarkedFactIds: Array.isArray(parsed.bookmarkedFactIds) ? parsed.bookmarkedFactIds : [],
      unlockedBadgeIds: Array.isArray(parsed.unlockedBadgeIds) ? parsed.unlockedBadgeIds : [],
      quizBestScores: parsed.quizBestScores && typeof parsed.quizBestScores === 'object' ? parsed.quizBestScores : {},
      gameBestScores: parsed.gameBestScores && typeof parsed.gameBestScores === 'object' ? parsed.gameBestScores : {},
      seenGameItems: parsed.seenGameItems && typeof parsed.seenGameItems === 'object' ? parsed.seenGameItems : {},
    };
  } catch {
    return { ...DEFAULT_STATE };
  }
}

export function saveState(state) {
  try {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota or private-mode errors gracefully
  }
}

export function resetState() {
  try {
    window.localStorage.removeItem(STORAGE_KEY);
  } catch {
    // Ignore
  }
  return { ...DEFAULT_STATE };
}

export function applyQuizCompletion(prev, { quizId, isDaily, score, totalQuestions }) {
  const today = todayIsoDate();
  const safeScore = Math.max(0, score);
  const completedQuizzesCount = prev.completedQuizzesCount + 1;
  const isPerfect = totalQuestions > 0 && safeScore >= totalQuestions;
  const perfectQuizCount = prev.perfectQuizCount + (isPerfect ? 1 : 0);

  const quizBestScores = { ...prev.quizBestScores };
  if (safeScore > (quizBestScores[quizId] || 0)) quizBestScores[quizId] = safeScore;

  const streak = updateStreakOnActivity(prev.currentStreak, prev.bestStreak, prev.lastActivityDate, today);
  const bonusXp = safeScore;
  const totalEarnedXp = QUIZ_BASE_XP + bonusXp + streak.dailyBonusAwarded;
  const previousLevel = computeLevelInfo(prev.totalXp).level;
  const totalXp = prev.totalXp + totalEarnedXp;
  const newLevel = computeLevelInfo(totalXp).level;

  const unlockedBadgeIds = evaluateUnlockedBadges({
    existingUnlocked: prev.unlockedBadgeIds,
    completedQuizzes: completedQuizzesCount,
    completedGames: prev.completedGamesCount,
    perfectQuizCount,
    totalXp,
    bestStreak: streak.newBestStreak,
  });

  const newlyUnlocked = BADGES.filter(
    (b) => unlockedBadgeIds.includes(b.id) && !prev.unlockedBadgeIds.includes(b.id)
  );

  const nextState = {
    ...prev,
    completedQuizzesCount,
    perfectQuizCount,
    quizBestScores,
    lastDailyDate: isDaily ? today : prev.lastDailyDate,
    lastDailyScore: isDaily ? safeScore : prev.lastDailyScore,
    bestDailyScore: isDaily ? Math.max(prev.bestDailyScore, safeScore) : prev.bestDailyScore,
    totalXp,
    currentStreak: streak.newCurrentStreak,
    bestStreak: streak.newBestStreak,
    lastActivityDate: streak.newLastActivityDate,
    unlockedBadgeIds,
  };

  return {
    nextState,
    receipt: {
      sourceLabel: isDaily ? 'تحدي اليوم' : 'إكمال اختبار',
      baseXp: QUIZ_BASE_XP,
      bonusXp,
      dailyBonusXp: streak.dailyBonusAwarded,
      totalEarnedXp,
      previousLevel,
      newLevel,
      newStreak: streak.newCurrentStreak,
      newlyUnlockedBadges: newlyUnlocked,
    },
  };
}

export function applyGameCompletion(prev, { gameKey, score, extra = {} }) {
  const today = todayIsoDate();
  const safeScore = Math.max(0, score);
  const completedGamesCount = prev.completedGamesCount + 1;
  const gameBestScores = { ...prev.gameBestScores };
  if (safeScore > (gameBestScores[gameKey] || 0)) gameBestScores[gameKey] = safeScore;

  const streak = updateStreakOnActivity(prev.currentStreak, prev.bestStreak, prev.lastActivityDate, today);
  const bonusXp = Math.floor(safeScore / 10);
  const totalEarnedXp = GAME_BASE_XP + bonusXp + streak.dailyBonusAwarded;
  const previousLevel = computeLevelInfo(prev.totalXp).level;
  const totalXp = prev.totalXp + totalEarnedXp;
  const newLevel = computeLevelInfo(totalXp).level;

  const unlockedBadgeIds = evaluateUnlockedBadges({
    existingUnlocked: prev.unlockedBadgeIds,
    completedQuizzes: prev.completedQuizzesCount,
    completedGames: completedGamesCount,
    perfectQuizCount: prev.perfectQuizCount,
    totalXp,
    bestStreak: streak.newBestStreak,
  });

  const newlyUnlocked = BADGES.filter(
    (b) => unlockedBadgeIds.includes(b.id) && !prev.unlockedBadgeIds.includes(b.id)
  );

  const bestMemoryMoves =
    extra.memoryMoves && extra.memoryMoves > 0
      ? prev.bestMemoryMoves === 0
        ? extra.memoryMoves
        : Math.min(prev.bestMemoryMoves, extra.memoryMoves)
      : prev.bestMemoryMoves;

  const nextState = {
    ...prev,
    completedGamesCount,
    gameBestScores,
    bestStroopScore: gameKey === 'COLOR_FOCUS' ? Math.max(prev.bestStroopScore, safeScore) : prev.bestStroopScore,
    bestMathScore: gameKey === 'MENTAL_MATH' ? Math.max(prev.bestMathScore, safeScore) : prev.bestMathScore,
    bestMemoryMoves,
    totalXp,
    currentStreak: streak.newCurrentStreak,
    bestStreak: streak.newBestStreak,
    lastActivityDate: streak.newLastActivityDate,
    unlockedBadgeIds,
  };

  return {
    nextState,
    receipt: {
      sourceLabel: 'إكمال لعبة',
      baseXp: GAME_BASE_XP,
      bonusXp,
      dailyBonusXp: streak.dailyBonusAwarded,
      totalEarnedXp,
      previousLevel,
      newLevel,
      newStreak: streak.newCurrentStreak,
      newlyUnlockedBadges: newlyUnlocked,
    },
  };
}

export function applySeenGameItems(prev, gameKey, nextSeenIds) {
  if (!gameKey) return prev;
  const currentMap = prev.seenGameItems && typeof prev.seenGameItems === 'object' ? prev.seenGameItems : {};
  return {
    ...prev,
    seenGameItems: {
      ...currentMap,
      [gameKey]: Array.isArray(nextSeenIds) ? nextSeenIds : [],
    },
  };
}

