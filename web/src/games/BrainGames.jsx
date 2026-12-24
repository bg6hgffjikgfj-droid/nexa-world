import React, { useEffect, useMemo, useState } from 'react';
import { DEFAULT_MEMORY_CARDS } from '../utils/gameTemplates';
import { computeNextSeenIds, pickNonRepeatingItems, shuffleArray as shuffle } from '../utils/nonRepeating';

const DIFF_LABELS = { EASY: 'سهل', MEDIUM: 'متوسط', HARD: 'صعب' };

export function MemoryMatchGame({ difficulty, extraItems = [], seenIds = [], onItemsSeen, onFinish }) {
  const pool = useMemo(() => {
    const merged = [...DEFAULT_MEMORY_CARDS, ...(Array.isArray(extraItems) ? extraItems : [])];
    const seen = new Set();
    return merged.filter((c) => {
      if (!c || !c.id || !c.symbol || seen.has(c.id)) return false;
      seen.add(c.id);
      return true;
    });
  }, [extraItems]);

  const pairs = Math.min(pool.length, difficulty === 'EASY' ? 4 : difficulty === 'MEDIUM' ? 6 : 8);
  const round = useMemo(
    () => pickNonRepeatingItems(pool, seenIds, pairs),
    [pool, pairs] // eslint-disable-line react-hooks/exhaustive-deps
  );
  const chosenCards = round.selected;

  const deck = useMemo(() => {
    const doubled = [...chosenCards, ...chosenCards].map((item, idx) => ({
      id: idx,
      pairKey: item.id,
      symbol: item.symbol,
      label: item.label || item.symbol,
    }));
    return shuffle(doubled);
  }, [chosenCards]);

  const [flipped, setFlipped] = useState([]);
  const [matched, setMatched] = useState([]);
  const [moves, setMoves] = useState(0);
  const [locked, setLocked] = useState(false);

  const tap = (idx) => {
    if (locked || flipped.includes(idx) || matched.includes(idx)) return;
    const next = [...flipped, idx];
    setFlipped(next);
    if (next.length === 2) {
      const nextMoves = moves + 1;
      setMoves(nextMoves);
      const [a, b] = next;
      if (deck[a].pairKey === deck[b].pairKey) {
        const nextMatched = [...matched, a, b];
        setMatched(nextMatched);
        setFlipped([]);
        if (nextMatched.length === deck.length) {
          const nextSeen = computeNextSeenIds(seenIds, chosenCards.map((c) => c.id), pool.map((c) => c.id));
          onItemsSeen?.(nextSeen);
          const score = Math.max(20, chosenCards.length * 25 - moves * 2);
          onFinish({
            score,
            extra: { memoryMoves: nextMoves },
            summary: `أنهيت مطابقة ${chosenCards.length} أزواج خلال ${nextMoves} نقلة.`,
          });
        }
      } else {
        setLocked(true);
        setTimeout(() => {
          setFlipped([]);
          setLocked(false);
        }, 650);
      }
    }
  };

  return (
    <div className="stack-sm">
      <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 8 }}>
        <span className="pill">المستوى: {DIFF_LABELS[difficulty]}</span>
        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          <span className="pill pill-muted">
            {round.cycleReset ? 'دورة جديدة' : `بطاقات جديدة: ${round.unseenBefore}/${round.totalPool}`}
          </span>
          <span className="pill pill-gold">النقلات: {moves} • المتطابقة: {matched.length / 2}/{chosenCards.length}</span>
        </div>
      </div>
      <div className="memory-grid" style={{ gridTemplateColumns: 'repeat(4, minmax(0, 1fr))' }}>
        {deck.map((card, idx) => {
          const isOpen = flipped.includes(idx) || matched.includes(idx);
          const isDone = matched.includes(idx);
          const isText = Array.from(String(card.symbol || '')).length > 3;
          return (
            <button
              key={card.id}
              type="button"
              className={`memory-tile ${isOpen ? 'open' : ''} ${isDone ? 'matched' : ''}`}
              style={isText ? { fontSize: '0.88rem', padding: 6 } : undefined}
              onClick={() => tap(idx)}
              aria-label={isOpen ? card.label : 'بطاقة مخفية'}
            >
              {isOpen ? card.symbol : '؟'}
            </button>
          );
        })}
      </div>
    </div>
  );
}

const COLORS = [
  { name: 'أزرق', hex: '#2563EB' },
  { name: 'أحمر', hex: '#DC2626' },
  { name: 'أخضر', hex: '#059669' },
  { name: 'ذهبي', hex: '#D97706' },
];

export function ColorFocusGame({ difficulty, onFinish }) {
  const duration = difficulty === 'EASY' ? 40 : difficulty === 'MEDIUM' ? 30 : 22;
  const [timeLeft, setTimeLeft] = useState(duration);
  const [score, setScore] = useState(0);
  const [streak, setStreak] = useState(0);
  const [round, setRound] = useState(() => makeStroopRound());

  function makeStroopRound() {
    const word = COLORS[Math.floor(Math.random() * COLORS.length)];
    const ink = COLORS[Math.floor(Math.random() * COLORS.length)];
    return { word, ink };
  }

  useEffect(() => {
    if (timeLeft <= 0) {
      onFinish({ score, summary: `أحرزت ${score} نقطة خلال ${duration} ثانية.` });
      return;
    }
    const id = setTimeout(() => setTimeLeft((t) => t - 1), 1000);
    return () => clearTimeout(id);
  }, [timeLeft, score, duration, onFinish]);

  const choose = (colorName) => {
    if (colorName === round.ink.name) {
      setScore((s) => s + 10 + streak * 2);
      setStreak((st) => st + 1);
    } else {
      setStreak(0);
    }
    setRound(makeStroopRound());
  };

  return (
    <div className="stack-sm">
      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
        <span className="pill">الوقت: {timeLeft} ث</span>
        <span className="pill pill-gold">النقاط: {score}</span>
      </div>
      <div className="card" style={{ textAlign: 'center', padding: '28px 16px' }}>
        <div style={{ fontSize: '0.86rem', color: 'var(--text-muted)', marginBottom: 8 }}>
          اختر <strong>لون الخط المكتوب</strong> وليس معنى الكلمة:
        </div>
        <div style={{ fontSize: '2.4rem', fontWeight: 800, color: round.ink.hex }}>{round.word.name}</div>
      </div>
      <div className="grid-2" style={{ gridTemplateColumns: 'repeat(2, minmax(0, 1fr))' }}>
        {COLORS.map((c) => (
          <button
            key={c.name}
            type="button"
            className="btn"
            style={{ background: c.hex, color: '#fff', minHeight: 54 }}
            onClick={() => choose(c.name)}
          >
            {c.name}
          </button>
        ))}
      </div>
    </div>
  );
}

export function MentalMathGame({ difficulty, onFinish }) {
  const duration = difficulty === 'EASY' ? 45 : difficulty === 'MEDIUM' ? 35 : 30;
  const maxN = difficulty === 'EASY' ? 12 : difficulty === 'MEDIUM' ? 24 : 40;
  const [timeLeft, setTimeLeft] = useState(duration);
  const [score, setScore] = useState(0);
  const [correct, setCorrect] = useState(0);
  const [problem, setProblem] = useState(() => makeProblem(maxN, difficulty));

  function makeProblem(limit, diff) {
    const ops = diff === 'EASY' ? ['+', '-'] : ['+', '-', '×'];
    const op = ops[Math.floor(Math.random() * ops.length)];
    let a = Math.floor(Math.random() * limit) + 2;
    let b = Math.floor(Math.random() * (op === '×' ? 12 : limit)) + 1;
    if (op === '-' && b > a) [a, b] = [b, a];
    const ans = op === '+' ? a + b : op === '-' ? a - b : a * b;
    const set = new Set([ans]);
    while (set.size < 4) {
      const delta = (Math.floor(Math.random() * 9) + 1) * (Math.random() < 0.5 ? 1 : -1);
      if (ans + delta >= 0) set.add(ans + delta);
    }
    return { text: `${a} ${op} ${b} = ؟`, answer: ans, options: shuffle([...set]) };
  }

  useEffect(() => {
    if (timeLeft <= 0) {
      onFinish({ score, summary: `أجبت إجابات صحيحة عددها ${correct} بإجمالي ${score} نقطة.` });
      return;
    }
    const id = setTimeout(() => setTimeLeft((t) => t - 1), 1000);
    return () => clearTimeout(id);
  }, [timeLeft, score, correct, onFinish]);

  const answer = (val) => {
    if (val === problem.answer) {
      setScore((s) => s + 10);
      setCorrect((c) => c + 1);
    }
    setProblem(makeProblem(maxN, difficulty));
  };

  return (
    <div className="stack-sm">
      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
        <span className="pill">الوقت: {timeLeft} ث</span>
        <span className="pill pill-gold">النقاط: {score} • الصحيحة: {correct}</span>
      </div>
      <div className="card" style={{ textAlign: 'center', fontSize: '2rem', fontWeight: 800, padding: '26px 12px', direction: 'ltr' }}>
        {problem.text}
      </div>
      <div className="grid-2" style={{ gridTemplateColumns: 'repeat(2, minmax(0, 1fr))' }}>
        {problem.options.map((opt) => (
          <button key={opt} type="button" className="btn btn-outline" style={{ minHeight: 54, fontSize: '1.25rem' }} onClick={() => answer(opt)}>
            {opt}
          </button>
        ))}
      </div>
    </div>
  );
}

const PAD_COLORS = ['#0EA5E9', '#F59E0B', '#10B981', '#EF4444'];

export function SequenceMemoryGame({ difficulty, onFinish }) {
  const maxRounds = difficulty === 'EASY' ? 5 : difficulty === 'MEDIUM' ? 7 : 9;
  const speed = difficulty === 'EASY' ? 650 : difficulty === 'MEDIUM' ? 500 : 380;
  const [seq, setSeq] = useState([Math.floor(Math.random() * 4)]);
  const [lit, setLit] = useState(null);
  const [showing, setShowing] = useState(true);
  const [inputIdx, setInputIdx] = useState(0);

  useEffect(() => {
    setShowing(true);
    setInputIdx(0);
    let step = 0;
    const timers = [];
    seq.forEach((pad) => {
      timers.push(setTimeout(() => setLit(pad), step * speed + 200));
      timers.push(setTimeout(() => setLit(null), step * speed + speed));
      step += 1;
    });
    timers.push(setTimeout(() => setShowing(false), step * speed + 250));
    return () => timers.forEach(clearTimeout);
  }, [seq, speed]);

  const press = (pad) => {
    if (showing) return;
    setLit(pad);
    setTimeout(() => setLit(null), 180);
    if (pad !== seq[inputIdx]) {
      const score = Math.max(0, (seq.length - 1) * 15);
      onFinish({ score, summary: `وصلت إلى تسلسل بطول ${seq.length - 1} خطوات.` });
      return;
    }
    if (inputIdx + 1 === seq.length) {
      if (seq.length >= maxRounds) {
        onFinish({ score: seq.length * 20, summary: `أكملت جميع الجولات (${maxRounds}) بنجاح!` });
      } else {
        setTimeout(() => setSeq((prev) => [...prev, Math.floor(Math.random() * 4)]), 400);
      }
    } else {
      setInputIdx((i) => i + 1);
    }
  };

  return (
    <div className="stack-sm">
      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
        <span className="pill">الجولة: {seq.length} / {maxRounds}</span>
        <span className="pill pill-gold">{showing ? 'راقب التسلسل...' : 'دورك الآن!'}</span>
      </div>
      <div className="seq-grid">
        {PAD_COLORS.map((hex, idx) => (
          <button
            key={hex}
            type="button"
            className={`seq-pad ${lit === idx ? 'lit' : ''}`}
            style={{ background: hex }}
            onClick={() => press(idx)}
            disabled={showing}
            aria-label={`مربع لون ${idx + 1}`}
          />
        ))}
      </div>
    </div>
  );
}
