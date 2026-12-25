-- Nexa World — Cloudflare D1 Database Schema
-- Run via Cloudflare Dashboard (D1 Console) or Wrangler:
--   npx wrangler d1 execute nexa-world-db --remote --file=./schema.sql

CREATE TABLE IF NOT EXISTS articles (
  id TEXT PRIMARY KEY,
  title TEXT NOT NULL,
  category_id TEXT NOT NULL,
  category_title TEXT NOT NULL,
  summary TEXT NOT NULL,
  body TEXT NOT NULL,
  image_url TEXT DEFAULT '',
  image_key TEXT DEFAULT '',
  read_minutes INTEGER NOT NULL DEFAULT 3,
  status TEXT NOT NULL DEFAULT 'draft' CHECK (status IN ('published', 'draft')),
  publish_date TEXT NOT NULL,
  created_at TEXT NOT NULL DEFAULT (datetime('now')),
  updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_articles_status_date
  ON articles (status, publish_date DESC, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_articles_category
  ON articles (category_id, status);

-- Custom games created from /admin using ready-made templates (zero code)
CREATE TABLE IF NOT EXISTS games (
  id TEXT PRIMARY KEY,
  title TEXT NOT NULL,
  category TEXT NOT NULL DEFAULT 'ألعاب الذكاء والتركيز',
  description TEXT NOT NULL,
  skill_tag TEXT NOT NULL DEFAULT 'تحدي ذكي',
  accent_color TEXT NOT NULL DEFAULT '#06B6D4',
  image_url TEXT DEFAULT '',
  template TEXT NOT NULL CHECK (template IN ('mcq', 'true_false', 'riddle', 'word_scramble', 'memory_match', 'word_hints')),
  status TEXT NOT NULL DEFAULT 'draft' CHECK (status IN ('published', 'draft')),
  round_size INTEGER NOT NULL DEFAULT 6,
  created_at TEXT NOT NULL DEFAULT (datetime('now')),
  updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_games_status
  ON games (status, created_at DESC);

-- Expandable content items for both built-in games and custom games
CREATE TABLE IF NOT EXISTS game_items (
  id TEXT PRIMARY KEY,
  game_id TEXT NOT NULL,
  item_type TEXT NOT NULL CHECK (item_type IN ('mcq', 'true_false', 'riddle', 'word_scramble', 'memory_match', 'odd_one_out', 'word_hints')),
  difficulty TEXT NOT NULL DEFAULT 'EASY' CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD')),
  payload TEXT NOT NULL,
  status TEXT NOT NULL DEFAULT 'published' CHECK (status IN ('published', 'draft')),
  created_at TEXT NOT NULL DEFAULT (datetime('now')),
  updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_game_items_game_status
  ON game_items (game_id, status, difficulty);

-- Apps directory managed from /admin (URL-based image & download link, no R2)
CREATE TABLE IF NOT EXISTS apps (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  description TEXT NOT NULL,
  category TEXT NOT NULL DEFAULT 'عام',
  image_url TEXT DEFAULT '',
  download_url TEXT NOT NULL,
  status TEXT NOT NULL DEFAULT 'published' CHECK (status IN ('published', 'draft')),
  created_at TEXT NOT NULL DEFAULT (datetime('now')),
  updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_apps_status
  ON apps (status, created_at DESC);
