import React from 'react';
import { IconBack } from '../components/Icons';
import { BADGES, badgeProgressValue, computeLevelInfo, effectiveStreak, todayIsoDate } from '../utils/progress';

export default function AchievementsPage({ state, goBack }) {
  const today = todayIsoDate();
  const levelInfo = computeLevelInfo(state.totalXp);
  const streak = effectiveStreak(state.currentStreak, state.lastActivityDate, today);
  const dailyBonusDone = state.lastActivityDate === today;

  return (
    <div className="stack">
      <div className="sub-bar">
        <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        <h1>إنجازاتي وإحصائياتي</h1>
      </div>

      <section className="navy-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
          <div>
            <div style={{ color: '#FBBF24', fontWeight: 800 }}>المستوى {levelInfo.level}</div>
            <div style={{ fontSize: '2rem', fontWeight: 800 }}>{levelInfo.totalXp} XP</div>
          </div>
          <div style={{ textAlign: 'left' }}>
            <span className="pill pill-gold">سلسلة: {streak} يوم</span>
            <div style={{ fontSize: '0.78rem', color: 'rgba(241,245,249,0.78)', marginTop: 6 }}>
              {dailyBonusDone ? 'تم استلام مكافأة اليوم (+20 XP)' : 'أكمل نشاطاً اليوم لربح +20 XP'}
            </div>
          </div>
        </div>
        <div style={{ marginTop: 14 }}>
          <div className="progress-track">
            <div className="progress-fill" style={{ width: `${levelInfo.progressPercent}%` }} />
          </div>
          <div style={{ fontSize: '0.82rem', color: 'rgba(241,245,249,0.82)', marginTop: 6 }}>
            {levelInfo.xpIntoCurrentLevel} / {levelInfo.xpRequiredForNextLevel} XP — متبقٍ {levelInfo.xpRemainingToNextLevel} XP للمستوى {levelInfo.level + 1}
          </div>
        </div>
      </section>

      <section className="grid-stats">
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--cyan)' }}>{state.completedQuizzesCount}</div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>الاختبارات المكتملة</div>
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--cyan)' }}>{state.completedGamesCount}</div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>الألعاب المكتملة</div>
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--gold-accent)' }}>{state.bestStreak}</div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>أفضل سلسلة أيام</div>
        </div>
        <div className="card" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '1.5rem', fontWeight: 800, color: 'var(--success)' }}>{state.unlockedBadgeIds.length}/{BADGES.length}</div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>الإنجازات والشارات</div>
        </div>
      </section>

      <section>
        <div className="section-header"><h2>الشارات التسع</h2></div>
        <div className="grid-auto grid-auto-3">
          {BADGES.map((badge) => {
            const unlocked = state.unlockedBadgeIds.includes(badge.id);
            const cur = Math.min(badge.target, badgeProgressValue(badge.id, state));
            const pct = Math.round((cur / badge.target) * 100);
            return (
              <div key={badge.id} className="card" style={{ borderColor: unlocked ? 'var(--gold-accent)' : 'var(--border)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 6 }}>
                  <strong>{badge.title}</strong>
                  <span className={`pill ${unlocked ? 'pill-gold' : 'pill-muted'}`}>{unlocked ? 'مفتوحة' : 'مقفلة'}</span>
                </div>
                <p style={{ margin: '0 0 10px', fontSize: '0.82rem', color: 'var(--text-muted)' }}>{badge.description}</p>
                <div className="progress-track light">
                  <div className="progress-fill" style={{ width: `${pct}%` }} />
                </div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 4 }}>{cur} / {badge.target}</div>
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
}
