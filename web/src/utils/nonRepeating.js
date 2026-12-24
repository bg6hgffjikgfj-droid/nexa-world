export function shuffleArray(arr) {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

export function normalizeArabic(text) {
  return String(text || '')
    .trim()
    .replace(/[\u064B-\u065F\u0670]/g, '') // remove tashkeel
    .replace(/[أإآ]/g, 'ا')
    .replace(/ة/g, 'ه')
    .replace(/ى/g, 'ي')
    .replace(/^ال/, '')
    .replace(/\s+/g, '')
    .toLowerCase();
}

/**
 * Selects up to `count` items from `pool` without repeating items already in `seenIds`
 * until the entire pool is exhausted, then automatically resets the cycle for this pool.
 *
 * Returns:
 * - selected: array of chosen items for this round
 * - unseenBefore: how many items were still unseen before picking
 * - totalPool: pool size
 * - cycleReset: true if the cycle had to reset because all items were seen
 */
export function pickNonRepeatingItems(pool, seenIds = [], count = 6) {
  const list = Array.isArray(pool) ? pool.filter((item) => item && item.id) : [];
  if (list.length === 0) {
    return { selected: [], unseenBefore: 0, totalPool: 0, cycleReset: false };
  }

  const targetCount = Math.min(Math.max(1, count), list.length);
  const seenSet = new Set(Array.isArray(seenIds) ? seenIds : []);
  const unseen = list.filter((item) => !seenSet.has(item.id));

  if (unseen.length === 0) {
    // Full cycle completed: start a fresh cycle across all items
    const selected = shuffleArray(list).slice(0, targetCount);
    return {
      selected,
      unseenBefore: list.length,
      totalPool: list.length,
      cycleReset: true,
    };
  }

  if (unseen.length >= targetCount) {
    const selected = shuffleArray(unseen).slice(0, targetCount);
    return {
      selected,
      unseenBefore: unseen.length,
      totalPool: list.length,
      cycleReset: false,
    };
  }

  // Fewer unseen items left than a full round: serve ALL remaining unseen items first,
  // then top up with shuffled previously seen items not already in this round.
  const firstPart = shuffleArray(unseen);
  const firstIds = new Set(firstPart.map((item) => item.id));
  const restPool = shuffleArray(list.filter((item) => !firstIds.has(item.id)));
  const selected = [...firstPart, ...restPool].slice(0, targetCount);

  return {
    selected,
    unseenBefore: unseen.length,
    totalPool: list.length,
    cycleReset: true,
  };
}

/**
 * Computes the next seen IDs list after completing a round.
 * If all items in `poolIds` have now been seen, resets only those IDs so the next round begins fresh.
 */
export function computeNextSeenIds(existingSeen = [], usedIds = [], poolIds = []) {
  const seen = new Set(Array.isArray(existingSeen) ? existingSeen : []);
  for (const id of usedIds) {
    if (id) seen.add(id);
  }
  const poolSet = new Set(poolIds);
  const allPoolSeen = poolIds.length > 0 && poolIds.every((id) => seen.has(id));
  if (allPoolSeen) {
    // Keep seen IDs that belong to other difficulty levels/pools, reset this completed pool
    return Array.from(seen).filter((id) => !poolSet.has(id));
  }
  return Array.from(seen);
}

export function scrambleWordLetters(word) {
  const letters = Array.from(String(word || ''));
  if (letters.length <= 1) return letters;
  let out = shuffleArray(letters);
  let tries = 0;
  while (out.join('') === word && tries < 8) {
    out = shuffleArray(letters);
    tries += 1;
  }
  return out;
}
