import quizzesData from '../data/quizzes.json';
import articlesData from '../data/articles.json';
import gamesData from '../data/games.json';
import sectionsAndFacts from '../data/sectionsAndFacts.json';
import { todayIsoDate } from './progress';

export const allQuizzes = [...quizzesData.quickQuizzes, ...quizzesData.standaloneQuizzes];

export function getQuizById(id) {
  if (id === 'daily') return getDailyChallengeSet();
  return allQuizzes.find((q) => q.id === id) || null;
}

export function getDailyChallengeSet() {
  const dateStr = todayIsoDate();
  let seed = 0;
  for (let i = 0; i < dateStr.length; i++) {
    seed = (seed * 31 + dateStr.charCodeAt(i)) >>> 0;
  }
  const pool = quizzesData.quickQuizzes.flatMap((q) => q.questions);
  const copy = [...pool];
  // Deterministic Fisher-Yates seeded by local date
  for (let i = copy.length - 1; i > 0; i--) {
    seed = (seed * 1664525 + 1013904223) >>> 0;
    const j = seed % (i + 1);
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return {
    id: 'daily',
    title: 'تحدي اليوم',
    category: `تحدي متجدد • ${dateStr}`,
    description: '5 أسئلة متنوعة تتجدد تلقائياً كل يوم مع حفظ أفضل نتيجة لك محلياً.',
    difficulty: 'متنوع',
    accentColor: '#EA580C',
    isPopular: true,
    questions: copy.slice(0, 5),
  };
}

export function mergeArticles(remoteArticles = []) {
  if (!Array.isArray(remoteArticles) || remoteArticles.length === 0) {
    return articlesData.articles;
  }
  const seen = new Set();
  const merged = [];
  for (const item of [...remoteArticles, ...articlesData.articles]) {
    if (item && item.id && !seen.has(item.id)) {
      seen.add(item.id);
      merged.push(item);
    }
  }
  return merged;
}

export function getArticleById(id, pool = articlesData.articles) {
  return pool.find((a) => a.id === id) || null;
}

export function getRelatedArticles(article, limit = 3, pool = articlesData.articles) {
  const same = pool.filter(
    (a) =>
      a.id !== article.id &&
      ((article.categoryId && a.categoryId === article.categoryId) || a.category === article.category)
  );
  const fallback =
    same.length < limit
      ? pool.filter((a) => a.id !== article.id && !same.some((s) => s.id === a.id))
      : [];
  return [...same, ...fallback].slice(0, limit);
}

export function getArticleCoverImage(imageKey, imageUrl = '') {
  if (imageUrl && typeof imageUrl === 'string' && imageUrl.trim()) return imageUrl.trim();
  if (imageKey === 'science') return '/images/articles-science.jpg';
  if (imageKey === 'tech_ai') return '/images/articles-ai-tech.jpg';
  return null;
}

export function getGameBestLabel(type, state) {
  if (type === 'MEMORY_MATCH') return state.bestMemoryMoves > 0 ? `أقل: ${state.bestMemoryMoves} نقلة` : null;
  if (type === 'COLOR_FOCUS') return state.bestStroopScore > 0 ? `الأعلى: ${state.bestStroopScore}` : null;
  if (type === 'MENTAL_MATH') return state.bestMathScore > 0 ? `الأعلى: ${state.bestMathScore}` : null;
  const best = state.gameBestScores[type] || 0;
  return best > 0 ? `الأعلى: ${best}` : null;
}

export { quizzesData, articlesData, gamesData, sectionsAndFacts };
