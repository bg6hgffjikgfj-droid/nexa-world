import React, { useEffect, useMemo, useState } from 'react';
import {
  computeNextSeenIds,
  normalizeArabic,
  pickNonRepeatingItems,
  scrambleWordLetters,
  shuffleArray,
} from '../utils/nonRepeating';

function filterByDifficulty(pool, difficulty) {
  const byDiff = pool.filter((item) => item.difficulty === difficulty);
  return byDiff.length >= 2 ? byDiff : pool;
}

function EmptyPoolCard({ title }) {
  return (
    <div className="card stack-sm" style={{ textAlign: 'center' }}>
      <h2 style={{ margin: 0 }}>{title || 'لا يوجد محتوى كافٍ بعد'}</h2>
      <p style={{ margin: 0, color: 'var(--text-muted)' }}>
        أضف عناصر لهذه اللعبة من لوحة التحكم <strong>/admin</strong> لتصبح جاهزة للعب فوراً.
      </p>
    </div>
  );
}

function PoolStatusBar({ leftText, rightText, unseenBefore, totalPool, cycleReset }) {
  return (
    <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 6 }}>
      <span className="pill">{leftText}</span>
      <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
        {totalPool > 0 && (
          <span className="pill pill-muted">
            {cycleReset ? 'دورة جديدة' : `متبقٍ جديد: ${unseenBefore}/${totalPool}`}
          </span>
        )}
        <span className="pill pill-gold">{rightText}</span>
      </div>
    </div>
  );
}

/* 1. Multiple Choice Quiz Template (mcq) */
export function TemplateMcqGame({ items = [], difficulty, roundSize = 6, seenIds = [], onItemsSeen, onFinish }) {
  const activePool = useMemo(() => filterByDifficulty(items, difficulty), [items, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(activePool, seenIds, roundSize), [activePool, roundSize]); // eslint-disable-line react-hooks/exhaustive-deps
  const questions = round.selected;

  const [idx, setIdx] = useState(0);
  const [selected, setSelected] = useState(null);
  const [score, setScore] = useState(0);
  const [correct, setCorrect] = useState(0);

  if (questions.length === 0) return <EmptyPoolCard title="لا توجد أسئلة منشورة بعد" />;
  const current = questions[idx];
  const options = Array.isArray(current.options) ? current.options : [];

  const pick = (i) => {
    if (selected !== null) return;
    setSelected(i);
    if (i === Number(current.correctIndex)) {
      setScore((s) => s + 15);
      setCorrect((c) => c + 1);
    }
  };

  const next = () => {
    if (idx + 1 < questions.length) {
      setIdx((i) => i + 1);
      setSelected(null);
    } else {
      const nextSeen = computeNextSeenIds(seenIds, questions.map((q) => q.id), activePool.map((q) => q.id));
      onItemsSeen?.(nextSeen);
      onFinish({ score, summary: `أجبت إجابات صحيحة عددها ${correct} من ${questions.length} بإجمالي ${score} نقطة.` });
    }
  };

  return (
    <div className="stack-sm">
      <PoolStatusBar
        leftText={`سؤال ${idx + 1} / ${questions.length}`}
        rightText={`النقاط: ${score}`}
        unseenBefore={round.unseenBefore}
        totalPool={round.totalPool}
        cycleReset={round.cycleReset}
      />
      <div className="card stack-sm">
        <h2 style={{ margin: 0, fontSize: '1.12rem', lineHeight: 1.55 }}>{current.question}</h2>
        {options.map((opt, i) => {
          let cls = 'option-btn';
          if (selected !== null) {
            if (i === Number(current.correctIndex)) cls += ' correct';
            else if (i === selected) cls += ' wrong';
          }
          return (
            <button key={i} type="button" className={cls} onClick={() => pick(i)} disabled={selected !== null}>
              <span className="option-index">{i + 1}</span>
              <span>{opt}</span>
            </button>
          );
        })}
        {selected !== null && (
          <>
            {current.explanation && <p style={{ margin: 0, fontSize: '0.88rem', color: 'var(--text-muted)' }}>{current.explanation}</p>}
            <button type="button" className="btn btn-gold btn-block" onClick={next}>
              {idx + 1 < questions.length ? 'السؤال التالي' : 'عرض النتيجة'}
            </button>
          </>
        )}
      </div>
    </div>
  );
}

/* 2. True or False Template (true_false) */
export function TemplateTrueFalseGame({ items = [], difficulty, roundSize = 6, seenIds = [], onItemsSeen, onFinish }) {
  const activePool = useMemo(() => filterByDifficulty(items, difficulty), [items, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(activePool, seenIds, roundSize), [activePool, roundSize]); // eslint-disable-line react-hooks/exhaustive-deps
  const questions = round.selected;

  const [idx, setIdx] = useState(0);
  const [selected, setSelected] = useState(null); // true | false | null
  const [score, setScore] = useState(0);
  const [correct, setCorrect] = useState(0);

  if (questions.length === 0) return <EmptyPoolCard title="لا توجد أسئلة صح أم خطأ بعد" />;
  const current = questions[idx];
  const expected = Boolean(current.answer);

  const pick = (val) => {
    if (selected !== null) return;
    setSelected(val);
    if (val === expected) {
      setScore((s) => s + 15);
      setCorrect((c) => c + 1);
    }
  };

  const next = () => {
    if (idx + 1 < questions.length) {
      setIdx((i) => i + 1);
      setSelected(null);
    } else {
      const nextSeen = computeNextSeenIds(seenIds, questions.map((q) => q.id), activePool.map((q) => q.id));
      onItemsSeen?.(nextSeen);
      onFinish({ score, summary: `أصبت في ${correct} من ${questions.length} عبارة بإجمالي ${score} نقطة.` });
    }
  };

  const btnClass = (val) => {
    let cls = 'option-btn';
    if (selected !== null) {
      if (val === expected) cls += ' correct';
      else if (val === selected) cls += ' wrong';
    }
    return cls;
  };

  return (
    <div className="stack-sm">
      <PoolStatusBar
        leftText={`عبارة ${idx + 1} / ${questions.length}`}
        rightText={`النقاط: ${score}`}
        unseenBefore={round.unseenBefore}
        totalPool={round.totalPool}
        cycleReset={round.cycleReset}
      />
      <div className="card stack-sm">
        <h2 style={{ margin: 0, fontSize: '1.15rem', lineHeight: 1.65, textAlign: 'center', padding: '8px 0' }}>
          {current.question}
        </h2>
        <div className="btn-row">
          <button type="button" className={btnClass(true)} style={{ flex: 1, justifyContent: 'center', minHeight: 54 }} onClick={() => pick(true)} disabled={selected !== null}>
            صح
          </button>
          <button type="button" className={btnClass(false)} style={{ flex: 1, justifyContent: 'center', minHeight: 54 }} onClick={() => pick(false)} disabled={selected !== null}>
            خطأ
          </button>
        </div>
        {selected !== null && (
          <>
            <div className="pill" style={{ alignSelf: 'flex-start' }}>
              الإجابة الصحيحة: {expected ? 'صح' : 'خطأ'}
            </div>
            {current.explanation && <p style={{ margin: 0, fontSize: '0.88rem', color: 'var(--text-muted)' }}>{current.explanation}</p>}
            <button type="button" className="btn btn-gold btn-block" onClick={next}>
              {idx + 1 < questions.length ? 'العبارة التالية' : 'عرض النتيجة'}
            </button>
          </>
        )}
      </div>
    </div>
  );
}

/* 3. Riddle Template (riddle) */
export function TemplateRiddleGame({ items = [], difficulty, roundSize = 6, seenIds = [], onItemsSeen, onFinish }) {
  const activePool = useMemo(() => filterByDifficulty(items, difficulty), [items, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(activePool, seenIds, roundSize), [activePool, roundSize]); // eslint-disable-line react-hooks/exhaustive-deps
  const questions = round.selected;

  const [idx, setIdx] = useState(0);
  const [answer, setAnswer] = useState('');
  const [hintShown, setHintShown] = useState(false);
  const [revealed, setRevealed] = useState(false);
  const [score, setScore] = useState(0);
  const [status, setStatus] = useState('');

  if (questions.length === 0) return <EmptyPoolCard title="لا توجد ألغاز منشورة بعد" />;
  const current = questions[idx];

  const check = () => {
    if (revealed) return;
    if (normalizeArabic(answer) && normalizeArabic(answer) === normalizeArabic(current.answer)) {
      const pts = hintShown ? 10 : 15;
      setScore((s) => s + pts);
      setStatus(`إجابة صحيحة! +${pts}`);
      setRevealed(true);
    } else {
      setStatus('ليست مطابقة تماماً — جرّب التلميح أو كشف الإجابة.');
    }
  };

  const next = () => {
    if (idx + 1 < questions.length) {
      setIdx((i) => i + 1);
      setAnswer('');
      setHintShown(false);
      setRevealed(false);
      setStatus('');
    } else {
      const nextSeen = computeNextSeenIds(seenIds, questions.map((q) => q.id), activePool.map((q) => q.id));
      onItemsSeen?.(nextSeen);
      onFinish({ score, summary: `أنهيت ${questions.length} ألغاز بمجموع ${score} نقطة.` });
    }
  };

  return (
    <div className="stack-sm">
      <PoolStatusBar
        leftText={`لغز ${idx + 1} / ${questions.length}`}
        rightText={`النقاط: ${score}`}
        unseenBefore={round.unseenBefore}
        totalPool={round.totalPool}
        cycleReset={round.cycleReset}
      />
      <div className="card stack-sm">
        <h2 style={{ margin: 0, fontSize: '1.15rem', lineHeight: 1.6 }}>{current.question}</h2>
        {hintShown && current.hint && <div className="pill pill-muted">تلميح: {current.hint}</div>}
        <input
          type="text"
          className="input"
          placeholder="اكتب إجابتك هنا..."
          value={answer}
          onChange={(e) => setAnswer(e.target.value)}
          disabled={revealed}
        />
        {status && <div style={{ fontWeight: 700, color: 'var(--cyan)' }}>{status}</div>}
        {revealed && (
          <div className="card" style={{ boxShadow: 'none', background: 'var(--surface-variant)' }}>
            <strong>الإجابة: {current.answer}</strong>
            {current.explanation && <p style={{ margin: '4px 0 0', fontSize: '0.88rem' }}>{current.explanation}</p>}
          </div>
        )}
        <div className="btn-row">
          {!revealed ? (
            <>
              <button type="button" className="btn btn-gold" onClick={check} style={{ flex: 1 }}>تحقق</button>
              {current.hint && <button type="button" className="btn btn-outline" onClick={() => setHintShown(true)}>تلميح</button>}
              <button type="button" className="btn btn-outline" onClick={() => { setRevealed(true); setStatus(''); }}>كشف</button>
            </>
          ) : (
            <button type="button" className="btn btn-cyan btn-block" onClick={next}>
              {idx + 1 < questions.length ? 'اللغز التالي' : 'عرض النتيجة'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
}

/* 4. Word Scramble Template (word_scramble) */
export function TemplateWordScrambleGame({ items = [], difficulty, roundSize = 6, seenIds = [], onItemsSeen, onFinish }) {
  const activePool = useMemo(() => filterByDifficulty(items, difficulty), [items, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(activePool, seenIds, roundSize), [activePool, roundSize]); // eslint-disable-line react-hooks/exhaustive-deps
  const words = round.selected;

  const [idx, setIdx] = useState(0);
  const [picked, setPicked] = useState([]);
  const [showHint, setShowHint] = useState(false);
  const [score, setScore] = useState(0);
  const [feedback, setFeedback] = useState('');

  const current = words[idx];
  const letters = useMemo(() => (current ? scrambleWordLetters(current.word) : []), [current]);

  if (!current) return <EmptyPoolCard title="لا توجد كلمات منشورة بعد" />;
  const guess = picked.map((i) => letters[i]).join('');

  const pick = (letterIdx) => {
    if (picked.includes(letterIdx)) return;
    const next = [...picked, letterIdx];
    setPicked(next);
    if (next.length === letters.length) {
      const attempt = next.map((i) => letters[i]).join('');
      if (attempt === current.word) {
        const pts = showHint ? 10 : 15;
        const nextScore = score + pts;
        setScore(nextScore);
        setFeedback(`إجابة صحيحة! +${pts}`);
        setTimeout(() => {
          if (idx + 1 < words.length) {
            setIdx((i) => i + 1);
            setPicked([]);
            setShowHint(false);
            setFeedback('');
          } else {
            const nextSeen = computeNextSeenIds(seenIds, words.map((w) => w.id), activePool.map((w) => w.id));
            onItemsSeen?.(nextSeen);
            onFinish({ score: nextScore, summary: `رتّبت ${words.length} كلمات بنجاح بمجموع ${nextScore} نقطة.` });
          }
        }, 650);
      } else {
        setFeedback('الترتيب غير صحيح، حاول مرة أخرى.');
        setTimeout(() => {
          setPicked([]);
          setFeedback('');
        }, 650);
      }
    }
  };

  return (
    <div className="stack-sm">
      <PoolStatusBar
        leftText={`كلمة ${idx + 1} / ${words.length}${current.topic ? ` • ${current.topic}` : ''}`}
        rightText={`النقاط: ${score}`}
        unseenBefore={round.unseenBefore}
        totalPool={round.totalPool}
        cycleReset={round.cycleReset}
      />
      <div className="card" style={{ textAlign: 'center' }}>
        <div style={{ fontSize: '0.86rem', color: 'var(--text-muted)', marginBottom: 10 }}>رتّب الحروف لتكوين الكلمة الصحيحة:</div>
        <div style={{ minHeight: 46, fontSize: '1.5rem', fontWeight: 800, color: 'var(--cyan)', marginBottom: 14 }}>
          {guess || '—'}
        </div>
        <div className="letter-row">
          {letters.map((ch, i) => (
            <button
              key={i}
              type="button"
              className={`letter-tile ${picked.includes(i) ? 'picked' : ''}`}
              onClick={() => pick(i)}
              disabled={picked.includes(i)}
            >
              {ch}
            </button>
          ))}
        </div>
        {showHint && current.clue && <p style={{ marginTop: 14, color: 'var(--text-muted)', fontSize: '0.88rem' }}>تلميح: {current.clue}</p>}
        {feedback && <div className="pill pill-gold" style={{ marginTop: 12 }}>{feedback}</div>}
      </div>
      <div className="btn-row">
        <button type="button" className="btn btn-outline" onClick={() => setPicked([])} style={{ flex: 1 }}>مسح</button>
        <button type="button" className="btn btn-cyan" onClick={() => setShowHint(true)} style={{ flex: 1 }}>إظهار تلميح</button>
      </div>
    </div>
  );
}

/* 5. Memory Match Template (memory_match) */
export function TemplateMemoryGame({ items = [], difficulty, seenIds = [], onItemsSeen, onFinish }) {
  const desiredPairs = difficulty === 'EASY' ? 4 : difficulty === 'MEDIUM' ? 6 : 8;
  const round = useMemo(
    () => pickNonRepeatingItems(items, seenIds, desiredPairs),
    [items, desiredPairs] // eslint-disable-line react-hooks/exhaustive-deps
  );
  const chosenCards = round.selected;
  const pairs = chosenCards.length;

  const deck = useMemo(() => {
    const doubled = [...chosenCards, ...chosenCards].map((item, idx) => ({
      id: `${item.id}_${idx}`,
      pairKey: item.id,
      symbol: item.symbol,
      label: item.label || item.symbol,
    }));
    return shuffleArray(doubled);
  }, [chosenCards]);

  const [flipped, setFlipped] = useState([]);
  const [matched, setMatched] = useState([]);
  const [moves, setMoves] = useState(0);
  const [locked, setLocked] = useState(false);

  if (pairs < 2) return <EmptyPoolCard title="أضف بطاقتين على الأقل للعبة الذاكرة" />;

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
          const nextSeen = computeNextSeenIds(seenIds, chosenCards.map((c) => c.id), items.map((c) => c.id));
          onItemsSeen?.(nextSeen);
          const score = Math.max(20, pairs * 25 - moves * 2);
          onFinish({
            score,
            extra: { memoryMoves: nextMoves },
            summary: `أنهيت مطابقة ${pairs} أزواج خلال ${nextMoves} نقلة.`,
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
      <PoolStatusBar
        leftText={`النقلات: ${moves} • المتطابقة: ${matched.length / 2}/${pairs}`}
        rightText={`الأزواج: ${pairs}`}
        unseenBefore={round.unseenBefore}
        totalPool={round.totalPool}
        cycleReset={round.cycleReset}
      />
      <div className="memory-grid" style={{ gridTemplateColumns: `repeat(${pairs <= 3 ? pairs : 4}, minmax(0, 1fr))` }}>
        {deck.map((card, idx) => {
          const isOpen = flipped.includes(idx) || matched.includes(idx);
          const isDone = matched.includes(idx);
          const isTextCard = Array.from(String(card.symbol || '')).length > 3;
          return (
            <button
              key={card.id}
              type="button"
              className={`memory-tile ${isOpen ? 'open' : ''} ${isDone ? 'matched' : ''}`}
              style={isTextCard ? { fontSize: '0.88rem', padding: 6 } : undefined}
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

/* 6. Guess Word From Hints Template (word_hints) */
export function TemplateWordHintsGame({ items = [], difficulty, roundSize = 6, seenIds = [], onItemsSeen, onFinish }) {
  const activePool = useMemo(() => filterByDifficulty(items, difficulty), [items, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(activePool, seenIds, roundSize), [activePool, roundSize]); // eslint-disable-line react-hooks/exhaustive-deps
  const words = round.selected;

  const [idx, setIdx] = useState(0);
  const [hintsShown, setHintsShown] = useState(1);
  const [guess, setGuess] = useState('');
  const [revealed, setRevealed] = useState(false);
  const [score, setScore] = useState(0);
  const [status, setStatus] = useState('');

  if (words.length === 0) return <EmptyPoolCard title="لا توجد كلمات بتلميحات بعد" />;
  const current = words[idx];
  const hints = Array.isArray(current.hints) && current.hints.length > 0 ? current.hints : [];

  const check = () => {
    if (revealed) return;
    if (normalizeArabic(guess) && normalizeArabic(guess) === normalizeArabic(current.word)) {
      const pts = Math.max(5, 25 - (hintsShown - 1) * 5);
      setScore((s) => s + pts);
      setStatus(`أحسنت! خمّنت الكلمة باستخدام ${hintsShown} تلميح (+${pts} نقطة).`);
      setRevealed(true);
    } else {
      setStatus('ليست الكلمة المطلوبة — جرّب طلب تلميح إضافي أو المحاولة مجدداً.');
    }
  };

  const showNextHint = () => {
    if (hintsShown < hints.length) {
      setHintsShown((h) => h + 1);
      setStatus('');
    }
  };

  const next = () => {
    if (idx + 1 < words.length) {
      setIdx((i) => i + 1);
      setHintsShown(1);
      setGuess('');
      setRevealed(false);
      setStatus('');
    } else {
      const nextSeen = computeNextSeenIds(seenIds, words.map((w) => w.id), activePool.map((w) => w.id));
      onItemsSeen?.(nextSeen);
      onFinish({ score, summary: `أنهيت ${words.length} تحديات تخمين بمجموع ${score} نقطة.` });
    }
  };

  return (
    <div className="stack-sm">
      <PoolStatusBar
        leftText={`تحدي ${idx + 1} / ${words.length}`}
        rightText={`النقاط: ${score}`}
        unseenBefore={round.unseenBefore}
        totalPool={round.totalPool}
        cycleReset={round.cycleReset}
      />
      <div className="card stack-sm">
        <div style={{ fontWeight: 800, fontSize: '1.05rem' }}>خمّن الكلمة من التلميحات ({hintsShown}/{hints.length}):</div>
        <div className="stack-sm">
          {hints.slice(0, hintsShown).map((hint, i) => (
            <div key={i} className="card" style={{ boxShadow: 'none', background: 'var(--surface-variant)', padding: '10px 12px' }}>
              <strong>تلميح {i + 1}:</strong> {hint}
            </div>
          ))}
        </div>
        <input
          type="text"
          className="input"
          placeholder="اكتب الكلمة هنا..."
          value={guess}
          onChange={(e) => setGuess(e.target.value)}
          disabled={revealed}
        />
        {status && <div style={{ fontWeight: 700, color: 'var(--cyan)' }}>{status}</div>}
        {revealed && (
          <div className="card" style={{ boxShadow: 'none', background: 'var(--success-container)' }}>
            <strong>الكلمة الصحيحة: {current.word}</strong>
            {current.explanation && <p style={{ margin: '4px 0 0', fontSize: '0.88rem' }}>{current.explanation}</p>}
          </div>
        )}
        <div className="btn-row">
          {!revealed ? (
            <>
              <button type="button" className="btn btn-gold" style={{ flex: 1 }} onClick={check}>تحقق</button>
              {hintsShown < hints.length && (
                <button type="button" className="btn btn-cyan" onClick={showNextHint}>تلميح إضافي</button>
              )}
              <button type="button" className="btn btn-outline" onClick={() => { setRevealed(true); setStatus(''); }}>كشف</button>
            </>
          ) : (
            <button type="button" className="btn btn-cyan btn-block" onClick={next}>
              {idx + 1 < words.length ? 'الكلمة التالية' : 'عرض النتيجة'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
