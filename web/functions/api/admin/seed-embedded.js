import articlesData from '../../../src/data/articles.json' with { type: 'json' };
import gamesData from '../../../src/data/games.json' with { type: 'json' };
import { errorJson, estimateReadMinutes, json, requireAdmin, sanitizeImageUrl } from '../_utils.js';
import { isNoSuchColumnError, isNoSuchTableError, VALID_DIFFICULTIES } from '../_gameUtils.js';

const BATCH_SIZE = 25;

// Maps each built-in game type to a valid games.template value allowed by web/schema.sql CHECK constraint.
const BUILTIN_TEMPLATE_MAP = {
  COLOR_FOCUS: 'mcq',
  MENTAL_MATH: 'mcq',
  ODD_ONE_OUT: 'mcq',
  SEQUENCE_MEMORY: 'memory_match',
  WORD_SCRAMBLE: 'word_scramble',
  MEMORY_MATCH: 'memory_match',
  RIDDLES: 'riddle',
  QUICK_WIT: 'mcq',
};

function buildArticleBody(article) {
  const parts = [];
  if (Array.isArray(article.paragraphs)) {
    for (const p of article.paragraphs) {
      const text = String(p || '').trim();
      if (text) parts.push(text);
    }
  }
  if (Array.isArray(article.sections)) {
    for (const sec of article.sections) {
      const heading = String(sec?.heading || '').trim();
      const body = String(sec?.body || '').trim();
      if (heading && body) {
        parts.push(`## ${heading}\n\n${body}`);
      } else if (body) {
        parts.push(body);
      }
    }
  }
  const takeaway = String(article.keyTakeaway || '').trim();
  if (takeaway) {
    parts.push(`## الخلاصة\n\n${takeaway}`);
  }
  return parts.join('\n\n');
}

function normalizeDifficulty(value) {
  const upper = String(value || 'EASY').trim().toUpperCase();
  return VALID_DIFFICULTIES.has(upper) ? upper : 'EASY';
}

async function runInBatches(db, statements) {
  for (let i = 0; i < statements.length; i += BATCH_SIZE) {
    const chunk = statements.slice(i, i + BATCH_SIZE);
    await db.batch(chunk);
  }
}

function buildGameItemRecords(data) {
  const records = [];

  for (const item of data.wordScrambles || []) {
    if (!item?.id) continue;
    records.push({
      id: String(item.id),
      gameId: 'WORD_SCRAMBLE',
      itemType: 'word_scramble',
      difficulty: normalizeDifficulty(item.difficulty),
      payload: {
        word: String(item.word || ''),
        clue: String(item.clue || ''),
        topic: String(item.topic || 'عام'),
      },
    });
  }

  for (const item of data.riddles || []) {
    if (!item?.id) continue;
    records.push({
      id: String(item.id),
      gameId: 'RIDDLES',
      itemType: 'riddle',
      difficulty: normalizeDifficulty(item.difficulty),
      payload: {
        question: String(item.question || ''),
        hint: String(item.hint || ''),
        answer: String(item.answer || ''),
        explanation: String(item.explanation || ''),
      },
    });
  }

  for (const item of data.quickWit || []) {
    if (!item?.id) continue;
    records.push({
      id: String(item.id),
      gameId: 'QUICK_WIT',
      itemType: 'mcq',
      difficulty: normalizeDifficulty(item.difficulty),
      payload: {
        question: String(item.question || ''),
        options: Array.isArray(item.options) ? item.options.map((o) => String(o)) : [],
        correctIndex: Number.isInteger(item.correctIndex) ? item.correctIndex : 0,
        explanation: String(item.explanation || ''),
      },
    });
  }

  for (const item of data.oddOneOut || []) {
    if (!item?.id) continue;
    records.push({
      id: String(item.id),
      gameId: 'ODD_ONE_OUT',
      itemType: 'odd_one_out',
      difficulty: normalizeDifficulty(item.difficulty),
      payload: {
        prompt: String(item.prompt || 'اختر العنصر المختلف عن المجموعة:'),
        items: Array.isArray(item.items) ? item.items.map((x) => String(x)) : [],
        oddIndex: Number.isInteger(item.oddIndex) ? item.oddIndex : 0,
        explanation: String(item.explanation || ''),
      },
    });
  }

  return records;
}

export async function onRequestPost({ request, env }) {
  const denied = await requireAdmin(request, env);
  if (denied) return denied;

  if (!env.DB) {
    return errorJson('قاعدة بيانات Cloudflare D1 (الربط DB) غير مرتبطة بالمشروع بعد.', 503);
  }

  const embeddedArticles = Array.isArray(articlesData?.articles) ? articlesData.articles : [];
  const embeddedGames = Array.isArray(gamesData?.gameItems) ? gamesData.gameItems : [];
  const embeddedGameItems = buildGameItemRecords(gamesData || {});
  const todayIso = new Date().toISOString().slice(0, 10);

  try {
    // 1. Seed articles (INSERT OR REPLACE using original id)
    const articleStatements = embeddedArticles
      .filter((art) => art && art.id && art.title)
      .map((art) => {
        const body = buildArticleBody(art);
        const readMinutes = Number.isFinite(Number(art.readMinutes)) && Number(art.readMinutes) > 0
          ? Math.round(Number(art.readMinutes))
          : estimateReadMinutes(body);
        const imageUrl = sanitizeImageUrl(art.imageUrl || '');
        const imageKey = String(art.imageKey || '').trim();
        const publishDate = String(art.publishDate || todayIso).trim() || todayIso;

        return env.DB.prepare(
          `INSERT OR REPLACE INTO articles
             (id, title, category_id, category_title, summary, body, image_url, image_key, read_minutes, status, publish_date, updated_at)
           VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'published', ?, datetime('now'))`
        ).bind(
          String(art.id),
          String(art.title),
          String(art.categoryId || ''),
          String(art.category || 'عام'),
          String(art.summary || ''),
          body,
          imageUrl,
          imageKey,
          readMinutes,
          publishDate
        );
      });

    await runInBatches(env.DB, articleStatements);

    // 2. Seed games (INSERT OR REPLACE using original id, with fallback if image_url column is absent)
    const validGames = embeddedGames.filter((g) => g && g.id && g.title);
    const makeGameStatements = (includeImageUrl) =>
      validGames.map((g) => {
        const template = BUILTIN_TEMPLATE_MAP[g.type] || 'mcq';
        const imageUrl = sanitizeImageUrl(g.imageUrl || '');
        if (includeImageUrl) {
          return env.DB.prepare(
            `INSERT OR REPLACE INTO games
               (id, title, category, description, skill_tag, accent_color, image_url, template, status, round_size, updated_at)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'published', ?, datetime('now'))`
          ).bind(
            String(g.id),
            String(g.title),
            String(g.category || 'ألعاب الذكاء والتركيز'),
            String(g.description || ''),
            String(g.skillTag || 'تحدي ذكي'),
            String(g.accentColor || '#06B6D4'),
            imageUrl,
            template,
            6
          );
        }
        return env.DB.prepare(
          `INSERT OR REPLACE INTO games
             (id, title, category, description, skill_tag, accent_color, template, status, round_size, updated_at)
           VALUES (?, ?, ?, ?, ?, ?, ?, 'published', ?, datetime('now'))`
        ).bind(
          String(g.id),
          String(g.title),
          String(g.category || 'ألعاب الذكاء والتركيز'),
          String(g.description || ''),
          String(g.skillTag || 'تحدي ذكي'),
          String(g.accentColor || '#06B6D4'),
          template,
          6
        );
      });

    try {
      await runInBatches(env.DB, makeGameStatements(true));
    } catch (err) {
      if (!isNoSuchColumnError(err)) throw err;
      await runInBatches(env.DB, makeGameStatements(false));
    }

    // 3. Seed game_items (INSERT OR REPLACE using original id)
    const gameItemStatements = embeddedGameItems.map((item) =>
      env.DB.prepare(
        `INSERT OR REPLACE INTO game_items
           (id, game_id, item_type, difficulty, payload, status, updated_at)
         VALUES (?, ?, ?, ?, ?, 'published', datetime('now'))`
      ).bind(
        item.id,
        item.gameId,
        item.itemType,
        item.difficulty,
        JSON.stringify(item.payload)
      )
    );

    await runInBatches(env.DB, gameItemStatements);

    return json({
      seeded: true,
      articles: articleStatements.length,
      games: validGames.length,
      game_items: gameItemStatements.length,
    });
  } catch (err) {
    if (isNoSuchTableError(err)) {
      return errorJson('جداول قاعدة البيانات (articles / games / game_items) غير مكتملة في D1. شغّل web/schema.sql أولاً.', 503);
    }
    return errorJson('حدث خطأ أثناء ترحيل البيانات المدمجة إلى قاعدة البيانات D1.', 500);
  }
}
