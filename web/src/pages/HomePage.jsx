import React from 'react';
import AdSlot from '../components/AdSlot';
import Footer from '../components/Footer';
import { NetworkError, PageLoader } from '../components/NetworkState';
import {
  allQuizzes,
  getArticleCoverImage,
  getGameBestLabel,
  quizzesData,
  sectionsAndFacts,
} from '../utils/dataHelpers';
import { computeLevelInfo, effectiveStreak, todayIsoDate } from '../utils/progress';

const DIRECT_LINK_AD_URL = 'https://motionless-bus.com/rX5Lb1';

function DirectLinkAdButton() {
  return (
    <div style={{ display: 'inline-flex', flexDirection: 'column', alignItems: 'center', gap: 2 }}>
      <span style={{ fontSize: '0.62rem', lineHeight: 1, color: 'var(--text-muted)', fontWeight: 600 }}>
        إعلان
      </span>
      <a
        href={DIRECT_LINK_AD_URL}
        target="_blank"
        rel="noopener noreferrer sponsored"
        className="link-btn"
        style={{
          color: 'var(--gold-accent)',
          textDecoration: 'none',
          border: '1px solid var(--gold-accent)',
          borderRadius: 10,
          padding: '6px 12px',
          minHeight: 34,
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
          whiteSpace: 'nowrap',
        }}
      >
        استكشف المزيد
      </a>
    </div>
  );
}

export default function HomePage({
  state,
  allArticles = [],
  allGames = [],
  articlesLoading = false,
  articlesError = '',
  onRetryArticles,
  gamesLoading = false,
  gamesError = '',
  onRetryGames,
  navigate,
  onSectionClick,
}) {
  const levelInfo = computeLevelInfo(state.totalXp);
  const streak = effectiveStreak(state.currentStreak, state.lastActivityDate);
  const dailyDone = state.lastDailyDate === todayIsoDate();
  const popularQuizzes = quizzesData.quickQuizzes.filter((q) => q.isPopular);
  const latestArticles = allArticles.slice(0, 3);
  const totalQuestions = allQuizzes.reduce((sum, q) => sum + q.questions.length, 0);

  return (
    <div className="stack">
      {/* 1. Hero Banner */}
      <section className="hero-card">
        <div className="hero-overlay">
          <span className="hero-kicker">عالم المعرفة والتحديات التعليمية</span>
          <h1>اكتشف معلومات جديدة، اختبر ذكاءك، واستمتع بالتعلم</h1>
          <p>
            اختبارات تفاعلية مع شروحات فورية، 8 ألعاب ذهنية، 43 مقالاً معرفياً، وتحدٍ يومي متجدد — كلها تُحفظ محلياً في جهازك بدون تسجيل دخول.
          </p>
          <div className="btn-row">
            <button type="button" className="btn btn-gold" onClick={() => navigate('/quiz/daily')}>
              ابدأ التحدي اليومي
            </button>
            <button type="button" className="btn btn-outline-light" onClick={() => navigate('/quizzes')}>
              استكشف الاختبارات
            </button>
          </div>
        </div>
      </section>

      {/* 2. Live Progress Summary */}
      <section className="navy-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
          <div>
            <div style={{ color: '#FBBF24', fontWeight: 800, fontSize: '0.88rem' }}>المستوى {levelInfo.level}</div>
            <div style={{ fontSize: '1.35rem', fontWeight: 800 }}>{levelInfo.totalXp} XP</div>
          </div>
          <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
            <span className="pill pill-gold">سلسلة: {streak} يوم</span>
            <span className="pill">{state.unlockedBadgeIds.length}/9 شارات</span>
            <button type="button" className="btn btn-outline-light" style={{ minHeight: 38, padding: '6px 14px' }} onClick={() => navigate('/achievements')}>
              إنجازاتي
            </button>
          </div>
        </div>
        <div style={{ marginTop: 12 }}>
          <div className="progress-track">
            <div className="progress-fill" style={{ width: `${levelInfo.progressPercent}%` }} />
          </div>
          <div style={{ marginTop: 6, fontSize: '0.78rem', color: 'rgba(241,245,249,0.78)' }}>
            {levelInfo.xpIntoCurrentLevel} / {levelInfo.xpRequiredForNextLevel} XP — متبقٍ {levelInfo.xpRemainingToNextLevel} XP للمستوى التالي
          </div>
        </div>
      </section>

      {/* 3. All 10 Section Cards */}
      <section>
        <div className="section-header">
          <div>
            <h2>استكشف الأقسام التعليمية</h2>
            <p>10 أقسام معرفية وتفاعلية جاهزة للتعلم الفوري</p>
          </div>
        </div>
        <div className="grid-2">
          {sectionsAndFacts.sections.map((section) => (
            <button
              key={section.id}
              type="button"
              className="card card-interactive"
              onClick={() => onSectionClick(section)}
              style={{ borderTop: `3px solid ${section.accentColor}` }}
            >
              <div style={{ fontWeight: 800, fontSize: '0.95rem', marginBottom: 4 }}>{section.title}</div>
              <div style={{ color: 'var(--text-muted)', fontSize: '0.78rem' }}>{section.subtitle}</div>
            </button>
          ))}
        </div>
      </section>

      {/* 4. Popular Quizzes */}
      <section>
        <div className="section-header">
          <div>
            <h2>الاختبارات الأكثر شعبية</h2>
            <p>اختبر معرفتك مع شرح فوري لكل إجابة</p>
          </div>
          <div style={{ display: 'flex', alignItems: 'flex-end', gap: 10, flexWrap: 'wrap' }}>
            <button type="button" className="link-btn" onClick={() => navigate('/quizzes')}>عرض الكل ←</button>
            <DirectLinkAdButton />
          </div>
        </div>
        <div className="grid-auto">
          {popularQuizzes.map((quiz) => {
            const best = state.quizBestScores[quiz.id];
            return (
              <button
                key={quiz.id}
                type="button"
                className="card card-interactive"
                onClick={() => navigate(`/quiz/${quiz.id}`)}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, marginBottom: 6 }}>
                  <span className="pill" style={{ background: `${quiz.accentColor}22`, color: quiz.accentColor }}>{quiz.difficulty}</span>
                  {best > 0 && <span className="pill pill-success">الأعلى: {best}/{quiz.questions.length}</span>}
                </div>
                <div style={{ fontWeight: 800, fontSize: '1.02rem' }}>{quiz.title}</div>
                <p style={{ margin: '4px 0 0', fontSize: '0.84rem', color: 'var(--text-muted)' }}>{quiz.description}</p>
              </button>
            );
          })}
        </div>
      </section>

      {/* 5. Daily Challenge */}
      <section className="card" style={{ background: 'linear-gradient(135deg, #0B1B3B, #163163)', color: '#fff', borderColor: '#F59E0B' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 14, flexWrap: 'wrap' }}>
          <div style={{ flex: '1 1 260px' }}>
            <span className="pill pill-gold" style={{ marginBottom: 8 }}>
              {dailyDone ? 'مكتمل اليوم' : 'متجدد يومياً'}
            </span>
            <h2 style={{ margin: '0 0 4px', fontSize: '1.25rem' }}>تحدي اليوم</h2>
            <p style={{ margin: 0, fontSize: '0.88rem', color: 'rgba(241,245,249,0.85)' }}>
              {dailyDone
                ? `آخر نتيجة اليوم: ${state.lastDailyScore}/5 — أفضل نتيجة: ${state.bestDailyScore}/5`
                : '5 أسئلة متجددة تلقائياً كل يوم مع مكافأة +20 XP عند أول نشاط في اليوم.'}
            </p>
          </div>
          <button type="button" className="btn btn-gold" onClick={() => navigate('/quiz/daily')}>
            {dailyDone ? 'إعادة تحدي اليوم' : 'العب الآن'}
          </button>
        </div>
      </section>

      {/* 6. Featured Games */}
      <section>
        <div className="section-header">
          <div>
            <h2>الألعاب الذهنية الثماني</h2>
            <p>ألعاب ذكاء وذاكرة وكلمات وألغاز تفاعلية بالكامل</p>
          </div>
          <div style={{ display: 'flex', alignItems: 'flex-end', gap: 10, flexWrap: 'wrap' }}>
            <button type="button" className="link-btn" onClick={() => navigate('/games')}>جميع الألعاب ←</button>
            <DirectLinkAdButton />
          </div>
        </div>
        <NetworkError message={gamesError} onRetry={onRetryGames} />
        {gamesLoading && allGames.length === 0 ? (
          <PageLoader label="جارٍ تحميل الألعاب..." />
        ) : allGames.length === 0 && !gamesError ? (
          <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
            لا توجد ألعاب متاحة حالياً.
          </div>
        ) : (
          <div className="grid-auto">
            {allGames.map((game) => {
              const bestLabel = getGameBestLabel(game.type, state);
              return (
                <button
                  key={game.id}
                  type="button"
                  className="card card-interactive"
                  onClick={() => navigate(`/game/${game.type}`)}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8, marginBottom: 6 }}>
                    <span className="pill">{game.skillTag}</span>
                    {bestLabel && <span className="pill pill-gold">{bestLabel}</span>}
                  </div>
                  <div style={{ fontWeight: 800, fontSize: '1rem' }}>{game.title}</div>
                  <p style={{ margin: '4px 0 0', fontSize: '0.84rem', color: 'var(--text-muted)' }}>{game.description}</p>
                </button>
              );
            })}
          </div>
        )}
      </section>

      {/* 7. Latest Articles */}
      <section>
        <div className="section-header">
          <div>
            <h2>أحدث المقالات</h2>
            <p>7 تصنيفات عربية مكتملة بمجموع {allArticles.length} مقالاً</p>
          </div>
          <div style={{ display: 'flex', alignItems: 'flex-end', gap: 10, flexWrap: 'wrap' }}>
            <button type="button" className="link-btn" onClick={() => navigate('/articles')}>المقالات ←</button>
            <DirectLinkAdButton />
          </div>
        </div>
        <NetworkError message={articlesError} onRetry={onRetryArticles} />
        {articlesLoading && allArticles.length === 0 ? (
          <PageLoader label="جارٍ تحميل المقالات..." />
        ) : latestArticles.length === 0 && !articlesError ? (
          <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
            لا توجد مقالات متاحة حالياً.
          </div>
        ) : (
          <div className="grid-auto grid-auto-3">
            {latestArticles.map((article) => {
              const cover = getArticleCoverImage(article.imageKey, article.imageUrl);
              return (
                <button
                  key={article.id}
                  type="button"
                  className="card card-interactive"
                  onClick={() => navigate(`/article/${article.id}`)}
                  style={{ padding: 0, overflow: 'hidden' }}
                >
                  {cover ? (
                    <img src={cover} alt={article.title} width="320" height="140" loading="lazy" decoding="async" style={{ width: '100%', height: 140, objectFit: 'cover' }} />
                  ) : (
                    <div style={{ height: 90, background: 'linear-gradient(135deg, #0B1B3B, #0284C7)' }} />
                  )}
                  <div style={{ padding: 14 }}>
                    <span className="pill" style={{ marginBottom: 6 }}>{article.category}</span>
                    <div style={{ fontWeight: 800, fontSize: '0.96rem', marginBottom: 4 }}>{article.title}</div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{article.readMinutes} دقائق قراءة</div>
                  </div>
                </button>
              );
            })}
          </div>
        )}
      </section>

      {/* 8. Why Nexa World & Real Content Stats */}
      <section className="card">
        <div className="section-header">
          <div>
            <h2>أرقام المحتوى الفعلي</h2>
            <p>إحصائيات حقيقية مستخرجة مباشرةً من محتوى المنصة بدون أي أرقام وهمية</p>
          </div>
        </div>
        <div className="grid-stats">
          <div className="card" style={{ textAlign: 'center', boxShadow: 'none', background: 'var(--surface-variant)' }}>
            <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--cyan)' }}>{totalQuestions}</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>سؤالاً تفاعلياً</div>
          </div>
          <div className="card" style={{ textAlign: 'center', boxShadow: 'none', background: 'var(--surface-variant)' }}>
            <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--cyan)' }}>{allGames.length}</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>ألعاب ذهنية</div>
          </div>
          <div className="card" style={{ textAlign: 'center', boxShadow: 'none', background: 'var(--surface-variant)' }}>
            <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--cyan)' }}>{allArticles.length}</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>مقالاً معرفياً</div>
          </div>
          <div className="card" style={{ textAlign: 'center', boxShadow: 'none', background: 'var(--surface-variant)' }}>
            <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--cyan)' }}>{sectionsAndFacts.facts.length}</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>حقيقة تعليمية</div>
          </div>
        </div>
      </section>

      {/* Fixed-height AdSlot at bottom of Home (no fake ad code) */}
      <AdSlot id="ad-slot-home-bottom" label="مساحة إعلانية — أسفل الرئيسية" height={100} />

      <Footer navigate={navigate} />
    </div>
  );
}
