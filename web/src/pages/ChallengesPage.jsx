import React from 'react';
import Footer from '../components/Footer';
import { NetworkError, PageLoader } from '../components/NetworkState';
import { quizzesData } from '../utils/dataHelpers';
import { computeLevelInfo, effectiveStreak, todayIsoDate } from '../utils/progress';

export default function ChallengesPage({
  state,
  allGames = [],
  gamesLoading = false,
  gamesError = '',
  onRetryGames,
  navigate,
}) {
  const levelInfo = computeLevelInfo(state.totalXp);
  const streak = effectiveStreak(state.currentStreak, state.lastActivityDate);
  const dailyDone = state.lastDailyDate === todayIsoDate();

  return (
    <div className="stack">
      <div className="navy-card">
        <span className="pill pill-gold" style={{ marginBottom: 8 }}>
          {dailyDone ? 'مكتمل اليوم' : 'متاح الآن — +20 XP مكافأة يومية'}
        </span>
        <h1 style={{ margin: '0 0 6px', fontSize: '1.5rem' }}>تحدي اليوم</h1>
        <p style={{ margin: '0 0 16px', color: 'rgba(241,245,249,0.85)' }}>
          5 أسئلة متجددة تلقائياً كل يوم. سلسلتك الحالية: {streak} يوم • مستواك: {levelInfo.level} ({levelInfo.totalXp} XP).
        </p>
        <div className="btn-row">
          <button type="button" className="btn btn-gold" onClick={() => navigate('/quiz/daily')}>
            {dailyDone ? 'إعادة تحدي اليوم' : 'ابدأ التحدي الآن'}
          </button>
          <button type="button" className="btn btn-outline-light" onClick={() => navigate('/achievements')}>
            عرض إنجازاتي
          </button>
        </div>
      </div>

      <section>
        <div className="section-header"><h2>تحديات الاختبارات</h2></div>
        <div className="grid-auto">
          {quizzesData.quickQuizzes.slice(0, 3).map((q) => (
            <button key={q.id} type="button" className="card card-interactive" onClick={() => navigate(`/quiz/${q.id}`)}>
              <span className="pill">{q.difficulty}</span>
              <div style={{ fontWeight: 800, marginTop: 6 }}>{q.title}</div>
              <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>{q.description}</div>
            </button>
          ))}
        </div>
      </section>

      <section>
        <div className="section-header"><h2>تحديات الألعاب السريعة</h2></div>
        <NetworkError message={gamesError} onRetry={onRetryGames} />
        {gamesLoading && allGames.length === 0 ? (
          <PageLoader label="جارٍ تحميل الألعاب..." />
        ) : allGames.length === 0 && !gamesError ? (
          <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
            لا توجد ألعاب متاحة حالياً.
          </div>
        ) : (
          <div className="grid-auto">
            {allGames.slice(0, 4).map((g) => (
              <button key={g.id} type="button" className="card card-interactive" onClick={() => navigate(`/game/${g.type}`)}>
                <span className="pill pill-gold">{g.skillTag}</span>
                <div style={{ fontWeight: 800, marginTop: 6 }}>{g.title}</div>
              </button>
            ))}
          </div>
        )}
      </section>

      <Footer navigate={navigate} />
    </div>
  );
}
