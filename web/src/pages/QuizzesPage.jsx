import React, { useState } from 'react';
import Footer from '../components/Footer';
import { quizzesData } from '../utils/dataHelpers';
import { triggerSectionDirectLink } from '../utils/directLink';

const DIFFICULTIES = ['الكل', 'سهل', 'متوسط', 'متقدم'];

export default function QuizzesPage({ state, navigate }) {
  const [filter, setFilter] = useState('الكل');
  const [comingSoon, setComingSoon] = useState(null);

  const filtered =
    filter === 'الكل'
      ? quizzesData.quickQuizzes
      : quizzesData.quickQuizzes.filter((q) => q.difficulty === filter);

  return (
    <div className="stack">
      <div className="section-header">
        <div>
          <h1 style={{ margin: 0, fontSize: '1.45rem' }}>تصنيفات الاختبارات</h1>
          <p>6 تصنيفات مستقلة مفعّلة (20 سؤالاً أصلياً لكل تصنيف) بالإضافة إلى 6 اختبارات سريعة وتحدي اليوم</p>
        </div>
        <button type="button" className="btn btn-gold" onClick={() => { triggerSectionDirectLink('quizzes'); navigate('/quiz/daily'); }}>
          تحدي اليوم
        </button>
      </div>

      {/* 10 Standalone Categories */}
      <div className="grid-2">
        {quizzesData.standaloneCategories.map((cat) => {
          const best = cat.quizId ? state.quizBestScores[cat.quizId] : 0;
          return (
            <button
              key={cat.id}
              type="button"
              className="card card-interactive"
              onClick={() => {
                if (cat.isActive && cat.quizId) {
                  triggerSectionDirectLink('quizzes');
                  navigate(`/quiz/${cat.quizId}`);
                } else {
                  setComingSoon(cat);
                }
              }}
              style={{ borderTop: `3px solid ${cat.isActive ? cat.accentColor : 'var(--border)'}`, opacity: cat.isActive ? 1 : 0.78 }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 6, marginBottom: 6 }}>
                <span className={`pill ${cat.isActive ? '' : 'pill-muted'}`}>{cat.questionCountLabel}</span>
                {best > 0 && <span className="pill pill-success">{best}/20</span>}
              </div>
              <div style={{ fontWeight: 800, fontSize: '0.98rem' }}>{cat.title}</div>
              <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginTop: 4 }}>{cat.subtitle}</div>
            </button>
          );
        })}
      </div>

      {/* Quick Quizzes */}
      <section>
        <div className="section-header">
          <div>
            <h2>الاختبارات السريعة</h2>
            <p>صفّ الاختبارات حسب مستوى الصعوبة</p>
          </div>
        </div>
        <div className="chips" style={{ marginBottom: 12 }}>
          {DIFFICULTIES.map((d) => (
            <button key={d} type="button" className={`chip ${filter === d ? 'active' : ''}`} onClick={() => setFilter(d)}>
              {d}
            </button>
          ))}
        </div>
        <div className="grid-auto">
          {filtered.map((quiz) => {
            const best = state.quizBestScores[quiz.id];
            return (
              <button
                key={quiz.id}
                type="button"
                className="card card-interactive"
                onClick={() => { triggerSectionDirectLink('quizzes'); navigate(`/quiz/${quiz.id}`); }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, marginBottom: 6 }}>
                  <span className="pill">{quiz.difficulty} • {quiz.questions.length} أسئلة</span>
                  {best > 0 && <span className="pill pill-success">الأعلى: {best}/{quiz.questions.length}</span>}
                </div>
                <div style={{ fontWeight: 800, fontSize: '1.02rem' }}>{quiz.title}</div>
                <p style={{ margin: '4px 0 0', fontSize: '0.84rem', color: 'var(--text-muted)' }}>{quiz.description}</p>
              </button>
            );
          })}
        </div>
      </section>

      {comingSoon && (
        <div className="modal-backdrop" onClick={() => setComingSoon(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <h2 style={{ marginTop: 0 }}>قسم «{comingSoon.title}» — قريباً</h2>
            <p style={{ color: 'var(--text-muted)' }}>
              هذا التصنيف قيد الإعداد بأسئلة أصلية ومراجعة دقيقة، ولن نعرض أسئلة وهمية. يمكنك الآن خوض التصنيفات الستة المفعّلة (20 سؤالاً لكل منها).
            </p>
            <button type="button" className="btn btn-cyan btn-block" onClick={() => setComingSoon(null)}>
              حسناً
            </button>
          </div>
        </div>
      )}

      <Footer navigate={navigate} />
    </div>
  );
}
