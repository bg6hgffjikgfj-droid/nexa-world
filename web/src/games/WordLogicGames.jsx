import React, { useEffect, useMemo, useState } from 'react';
import {
  computeNextSeenIds,
  normalizeArabic,
  pickNonRepeatingItems,
  scrambleWordLetters,
} from '../utils/nonRepeating';

function EmptyItemsCard() {
  return (
    <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
      لا توجد عناصر متاحة لهذه اللعبة حالياً. تحقق من الاتصال أو أضف عناصر من لوحة التحكم.
    </div>
  );
}

function mergeById(bundled, extra = []) {
  const seen = new Set();
  const out = [];
  for (const item of [...(Array.isArray(extra) ? extra : []), ...(Array.isArray(bundled) ? bundled : [])]) {
    if (item && item.id && !seen.has(item.id)) {
      seen.add(item.id);
      out.push(item);
    }
  }
  return out;
}

function pickDifficultyPool(merged, difficulty, minForLevel = 4) {
  const byDiff = merged.filter((x) => x.difficulty === difficulty);
  return byDiff.length >= minForLevel ? byDiff : merged;
}

function NonRepeatPill({ round }) {
  return (
    <span className="pill pill-muted">
      {round.cycleReset ? 'دورة جديدة' : `متبقٍ جديد: ${round.unseenBefore}/${round.totalPool}`}
    </span>
  );
}

export function WordScrambleGame({ difficulty, extraItems = [], seenIds = [], onItemsSeen, onFinish }) {
  const merged = useMemo(() => mergeById([], extraItems), [extraItems]);
  const pool = useMemo(() => pickDifficultyPool(merged, difficulty, 5), [merged, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(pool, seenIds, 6), [pool]); // eslint-disable-line react-hooks/exhaustive-deps
  const items = round.selected;

  const [idx, setIdx] = useState(0);
  const [picked, setPicked] = useState([]);
  const [showHint, setShowHint] = useState(false);
  const [score, setScore] = useState(0);
  const [feedback, setFeedback] = useState('');

  const current = items[idx];
  const letters = useMemo(() => (current ? scrambleWordLetters(current.word) : []), [current]);
  if (!current) return <EmptyItemsCard />;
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
          if (idx + 1 < items.length) {
            setIdx((i) => i + 1);
            setPicked([]);
            setShowHint(false);
            setFeedback('');
          } else {
            const nextSeen = computeNextSeenIds(seenIds, items.map((w) => w.id), pool.map((w) => w.id));
            onItemsSeen?.(nextSeen);
            onFinish({ score: nextScore, summary: `رتّبت الكلمات بنجاح بمجموع ${nextScore} نقطة.` });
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
      <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 6 }}>
        <span className="pill">كلمة {idx + 1} / {items.length}{current.topic ? ` • ${current.topic}` : ''}</span>
        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          <NonRepeatPill round={round} />
          <span className="pill pill-gold">النقاط: {score}</span>
        </div>
      </div>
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
        {showHint && <p style={{ marginTop: 14, color: 'var(--text-muted)', fontSize: '0.88rem' }}>تلميح: {current.clue}</p>}
        {feedback && <div className="pill pill-gold" style={{ marginTop: 12 }}>{feedback}</div>}
      </div>
      <div className="btn-row">
        <button type="button" className="btn btn-outline" onClick={() => setPicked([])} style={{ flex: 1 }}>مسح</button>
        <button type="button" className="btn btn-cyan" onClick={() => setShowHint(true)} style={{ flex: 1 }}>إظهار تلميح</button>
      </div>
    </div>
  );
}

export function RiddlesGame({ difficulty, extraItems = [], seenIds = [], onItemsSeen, onFinish }) {
  const merged = useMemo(() => mergeById([], extraItems), [extraItems]);
  const pool = useMemo(() => pickDifficultyPool(merged, difficulty, 4), [merged, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(pool, seenIds, 6), [pool]); // eslint-disable-line react-hooks/exhaustive-deps
  const items = round.selected;

  const [idx, setIdx] = useState(0);
  const [answer, setAnswer] = useState('');
  const [hintShown, setHintShown] = useState(false);
  const [revealed, setRevealed] = useState(false);
  const [score, setScore] = useState(0);
  const [status, setStatus] = useState('');

  const current = items[idx];
  if (!current) return <EmptyItemsCard />;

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
    if (idx + 1 < items.length) {
      setIdx((i) => i + 1);
      setAnswer('');
      setHintShown(false);
      setRevealed(false);
      setStatus('');
    } else {
      const nextSeen = computeNextSeenIds(seenIds, items.map((r) => r.id), pool.map((r) => r.id));
      onItemsSeen?.(nextSeen);
      onFinish({ score, summary: `أنهيت ${items.length} ألغاز بمجموع ${score} نقطة.` });
    }
  };

  return (
    <div className="stack-sm">
      <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 6 }}>
        <span className="pill">لغز {idx + 1} / {items.length}</span>
        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          <NonRepeatPill round={round} />
          <span className="pill pill-gold">النقاط: {score}</span>
        </div>
      </div>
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
              {idx + 1 < items.length ? 'اللغز التالي' : 'عرض النتيجة'}
            </button>
          )}
        </div>
      </div>
    </div>
  );
}

export function OddOneOutGame({ difficulty, extraItems = [], seenIds = [], onItemsSeen, onFinish }) {
  const merged = useMemo(() => mergeById([], extraItems), [extraItems]);
  const pool = useMemo(() => pickDifficultyPool(merged, difficulty, 4), [merged, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(pool, seenIds, 6), [pool]); // eslint-disable-line react-hooks/exhaustive-deps
  const items = round.selected;

  const [idx, setIdx] = useState(0);
  const [selected, setSelected] = useState(null);
  const [score, setScore] = useState(0);

  const current = items[idx];
  if (!current) return <EmptyItemsCard />;

  const pick = (i) => {
    if (selected !== null) return;
    setSelected(i);
    if (i === Number(current.oddIndex)) setScore((s) => s + 15);
  };

  const next = () => {
    if (idx + 1 < items.length) {
      setIdx((i) => i + 1);
      setSelected(null);
    } else {
      const nextSeen = computeNextSeenIds(seenIds, items.map((p) => p.id), pool.map((p) => p.id));
      onItemsSeen?.(nextSeen);
      onFinish({ score, summary: `أنهيت ${items.length} جولات من اكتشف المختلف بمجموع ${score} نقطة.` });
    }
  };

  return (
    <div className="stack-sm">
      <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 6 }}>
        <span className="pill">جولة {idx + 1} / {items.length}</span>
        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          <NonRepeatPill round={round} />
          <span className="pill pill-gold">النقاط: {score}</span>
        </div>
      </div>
      <div className="card stack-sm">
        <h2 style={{ margin: 0, fontSize: '1.1rem' }}>{current.prompt}</h2>
        <div className="grid-2" style={{ gridTemplateColumns: 'repeat(2, minmax(0, 1fr))' }}>
          {(current.items || []).map((label, i) => {
            let cls = 'option-btn';
            if (selected !== null) {
              if (i === Number(current.oddIndex)) cls += ' correct';
              else if (i === selected) cls += ' wrong';
            }
            return (
              <button key={i} type="button" className={cls} style={{ justifyContent: 'center' }} onClick={() => pick(i)} disabled={selected !== null}>
                {label}
              </button>
            );
          })}
        </div>
        {selected !== null && (
          <>
            {current.explanation && <p style={{ margin: 0, fontSize: '0.9rem', color: 'var(--text-muted)' }}>{current.explanation}</p>}
            <button type="button" className="btn btn-gold btn-block" onClick={next}>
              {idx + 1 < items.length ? 'التالي' : 'النتيجة النهائية'}
            </button>
          </>
        )}
      </div>
    </div>
  );
}

export function QuickWitGame({ difficulty, extraItems = [], seenIds = [], onItemsSeen, onFinish }) {
  const perQ = difficulty === 'EASY' ? 14 : difficulty === 'MEDIUM' ? 10 : 8;
  const merged = useMemo(() => mergeById([], extraItems), [extraItems]);
  const pool = useMemo(() => pickDifficultyPool(merged, difficulty, 4), [merged, difficulty]);
  const round = useMemo(() => pickNonRepeatingItems(pool, seenIds, 6), [pool]); // eslint-disable-line react-hooks/exhaustive-deps
  const items = round.selected;

  const [idx, setIdx] = useState(0);
  const [timeLeft, setTimeLeft] = useState(perQ);
  const [selected, setSelected] = useState(null);
  const [score, setScore] = useState(0);

  const current = items[idx];

  useEffect(() => {
    if (!current || selected !== null) return;
    if (timeLeft <= 0) {
      setSelected(-1);
      return;
    }
    const id = setTimeout(() => setTimeLeft((t) => t - 1), 1000);
    return () => clearTimeout(id);
  }, [timeLeft, selected, current]);

  if (!current) return <EmptyItemsCard />;

  const pick = (i) => {
    if (selected !== null) return;
    setSelected(i);
    if (i === Number(current.correctIndex)) {
      setScore((s) => s + 10 + timeLeft);
    }
  };

  const next = () => {
    if (idx + 1 < items.length) {
      setIdx((i) => i + 1);
      setTimeLeft(perQ);
      setSelected(null);
    } else {
      const nextSeen = computeNextSeenIds(seenIds, items.map((q) => q.id), pool.map((q) => q.id));
      onItemsSeen?.(nextSeen);
      onFinish({ score, summary: `أنهيت سرعة البديهة بمجموع ${score} نقطة (تشمل نقاط السرعة).` });
    }
  };

  return (
    <div className="stack-sm">
      <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 6 }}>
        <span className="pill">سؤال {idx + 1} / {items.length} • الوقت: {timeLeft} ث</span>
        <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
          <NonRepeatPill round={round} />
          <span className="pill pill-gold">النقاط: {score}</span>
        </div>
      </div>
      <div className="card stack-sm">
        <h2 style={{ margin: 0, fontSize: '1.12rem' }}>{current.question}</h2>
        {(current.options || []).map((opt, i) => {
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
              {idx + 1 < items.length ? 'السؤال التالي' : 'عرض النتيجة'}
            </button>
          </>
        )}
      </div>
    </div>
  );
}
