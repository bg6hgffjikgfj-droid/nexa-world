import React, { useMemo, useState } from 'react';
import AdSlot from '../components/AdSlot';
import RewardBanner from '../components/RewardBanner';
import { IconBack, IconShare } from '../components/Icons';
import { getQuizById } from '../utils/dataHelpers';

export default function QuizRunnerPage({ quizId, state, onQuizCompleted, navigate, goBack }) {
  const quiz = useMemo(() => getQuizById(quizId), [quizId]);
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState(null);
  const [correctCount, setCorrectCount] = useState(0);
  const [finished, setFinished] = useState(false);
  const [receipt, setReceipt] = useState(null);
  const [shareMsg, setShareMsg] = useState('');

  if (!quiz) {
    return (
      <div className="card">
        <h1>الاختبار غير موجود</h1>
        <button type="button" className="btn btn-cyan" onClick={() => navigate('/quizzes')}>العودة للاختبارات</button>
      </div>
    );
  }

  const question = quiz.questions[index];
  const total = quiz.questions.length;
  const pct = total > 0 ? Math.round((correctCount / total) * 100) : 0;

  const chooseOption = (optIdx) => {
    if (selected !== null) return;
    setSelected(optIdx);
    if (optIdx === question.correctIndex) {
      setCorrectCount((c) => c + 1);
    }
  };

  const next = () => {
    if (index + 1 < total) {
      setIndex((i) => i + 1);
      setSelected(null);
    } else {
      setFinished(true);
      const r = onQuizCompleted({
        quizId: quiz.id,
        isDaily: quiz.id === 'daily',
        score: correctCount,
        totalQuestions: total,
      });
      setReceipt(r);
    }
  };

  const restart = () => {
    setIndex(0);
    setSelected(null);
    setCorrectCount(0);
    setFinished(false);
    setReceipt(null);
    setShareMsg('');
  };

  const shareResult = async () => {
    const text = `حصلت على ${correctCount} من ${total} (${pct}%) في «${quiz.title}» على Nexa World — عالم المعرفة والتحديات التعليمية!`;
    try {
      if (navigator.share) {
        await navigator.share({ title: quiz.title, text });
      } else if (navigator.clipboard) {
        await navigator.clipboard.writeText(text);
        setShareMsg('تم نسخ النتيجة للمشاركة!');
      }
    } catch {
      // Cancelled
    }
  };

  if (finished) {
    const best = quiz.id === 'daily' ? state.bestDailyScore : (state.quizBestScores[quiz.id] || 0);
    return (
      <div className="stack">
        <div className="sub-bar">
          <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
          <h1>نتيجة الاختبار</h1>
        </div>

        <div className="navy-card" style={{ textAlign: 'center' }}>
          <span className="pill pill-gold" style={{ marginBottom: 8 }}>{quiz.title}</span>
          <div style={{ fontSize: '2.6rem', fontWeight: 800, color: '#FBBF24' }}>
            {correctCount} / {total}
          </div>
          <div style={{ fontSize: '1.15rem', marginBottom: 10 }}>النسبة: {pct}%</div>
          <div style={{ fontSize: '0.88rem', color: 'rgba(241,245,249,0.82)' }}>
            أفضل نتيجة محفوظة محلياً: {Math.max(best, correctCount)}/{total}
          </div>
        </div>

        <RewardBanner receipt={receipt} />

        <div className="btn-row">
          <button type="button" className="btn btn-gold" onClick={restart} style={{ flex: 1 }}>إعادة الاختبار</button>
          <button type="button" className="btn btn-outline" onClick={shareResult} style={{ flex: 1 }}>
            <IconShare /> مشاركة النتيجة
          </button>
        </div>
        {shareMsg && <div className="pill pill-success" style={{ alignSelf: 'center' }}>{shareMsg}</div>}
        <button type="button" className="btn btn-cyan btn-block" onClick={() => navigate('/quizzes')}>العودة إلى قائمة الاختبارات</button>

        {/* Fixed-height AdSlot on Quiz Results page */}
        <AdSlot id="ad-slot-quiz-results" label="مساحة إعلانية — صفحة نتائج الاختبار" height={100} />
      </div>
    );
  }

  return (
    <div className="stack">
      <div className="sub-bar">
        <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        <div style={{ flex: 1 }}>
          <h1>{quiz.title}</h1>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>السؤال {index + 1} من {total} • الصحيحة: {correctCount}</div>
        </div>
      </div>

      <div className="progress-track light">
        <div className="progress-fill" style={{ width: `${Math.round(((index + 1) / total) * 100)}%` }} />
      </div>

      <div className="card stack-sm">
        <h2 style={{ margin: '0 0 8px', fontSize: '1.15rem', lineHeight: 1.55 }}>{question.question}</h2>

        {question.options.map((opt, optIdx) => {
          let cls = 'option-btn';
          if (selected !== null) {
            if (optIdx === question.correctIndex) cls += ' correct';
            else if (optIdx === selected) cls += ' wrong';
          }
          return (
            <button
              key={optIdx}
              type="button"
              className={cls}
              onClick={() => chooseOption(optIdx)}
              disabled={selected !== null}
            >
              <span className="option-index">{optIdx + 1}</span>
              <span>{opt}</span>
            </button>
          );
        })}

        {selected !== null && (state.autoExplanation || selected !== question.correctIndex) && (
          <div
            className="card"
            style={{
              marginTop: 8,
              boxShadow: 'none',
              background: selected === question.correctIndex ? 'var(--success-container)' : 'var(--danger-container)',
            }}
          >
            <strong>{selected === question.correctIndex ? 'إجابة صحيحة!' : 'إجابة غير صحيحة'}</strong>
            <p style={{ margin: '4px 0 0', fontSize: '0.9rem' }}>{question.explanation}</p>
          </div>
        )}

        {selected !== null && (
          <button type="button" className="btn btn-gold btn-block" style={{ marginTop: 8 }} onClick={next}>
            {index + 1 < total ? 'السؤال التالي' : 'عرض النتيجة النهائية'}
          </button>
        )}
      </div>
    </div>
  );
}
