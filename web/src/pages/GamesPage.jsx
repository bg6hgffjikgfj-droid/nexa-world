import React from 'react';
import Footer from '../components/Footer';
import { NetworkError, PageLoader } from '../components/NetworkState';
import { getGameBestLabel } from '../utils/dataHelpers';
import { TEMPLATE_BY_ID } from '../utils/gameTemplates';
import { triggerSectionDirectLink } from '../utils/directLink';
import { publicAsset } from '../utils/assetUrl';

const FILTERS = ['الكل', 'ألعاب الذكاء والتركيز', 'ألعاب الكلمات والألغاز'];

export default function GamesPage({
  state,
  allGames = [],
  gameItemsByGame = {},
  filter,
  onFilterChange,
  loading = false,
  error = '',
  onRetry,
  navigate,
}) {
  const source = Array.isArray(allGames) ? allGames : [];
  const items = filter === 'الكل' ? source : source.filter((g) => g.category === filter);

  return (
    <div className="stack">
      <div className="section-header">
        <div>
          <h1 style={{ margin: 0, fontSize: '1.45rem' }}>الألعاب الذهنية والتعليمية</h1>
          <p>{source.length} لعبة عربية كاملة بمستويات سهل ومتوسط وصعب مع حفظ أعلى نتيجة محلياً ومكافآت XP</p>
        </div>
      </div>

      <NetworkError message={error} onRetry={onRetry} />

      <div className="chips">
        {FILTERS.map((f) => (
          <button key={f} type="button" className={`chip ${filter === f ? 'active' : ''}`} onClick={() => onFilterChange(f)}>
            {f}
          </button>
        ))}
      </div>

      {loading && source.length === 0 ? (
        <PageLoader label="جارٍ تحميل الألعاب..." />
      ) : items.length === 0 ? (
        <div className="card" style={{ textAlign: 'center' }}>
          <h3>{error ? 'تعذر تحميل الألعاب' : 'لا توجد ألعاب متاحة حالياً'}</h3>
          <p style={{ color: 'var(--text-muted)' }}>
            {error ? 'اضغط على إعادة المحاولة أعلاه لتحميل الألعاب من الخادم.' : 'جرّب تصنيفاً مختلفاً أو أعد المحاولة لاحقاً.'}
          </p>
        </div>
      ) : (
        <div className="grid-auto">
        {items.map((game) => {
          const bestLabel = getGameBestLabel(game.type, state);
          const extraCount = (gameItemsByGame[game.id] || gameItemsByGame[game.type] || []).length;
          const tpl = game.isCustom ? TEMPLATE_BY_ID[game.template] : null;
          return (
            <button
              key={game.id}
              type="button"
              className="card card-interactive"
              onClick={() => { triggerSectionDirectLink('games'); navigate(`/game/${game.type}`); }}
              style={{ borderTop: `3px solid ${game.accentColor || '#06B6D4'}` }}
            >
              {game.imageUrl && (
                <img
                  src={publicAsset(game.imageUrl)}
                  alt={game.title}
                  width="320"
                  height="140"
                  loading="lazy"
                  decoding="async"
                  style={{ width: '100%', height: 140, objectFit: 'cover', borderRadius: 12, marginBottom: 10 }}
                  onError={(e) => { e.currentTarget.style.display = 'none'; }}
                />
              )}
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, marginBottom: 6, flexWrap: 'wrap' }}>
                <span className="pill">{tpl ? tpl.shortLabel : game.category}</span>
                {bestLabel && <span className="pill pill-gold">{bestLabel}</span>}
              </div>
              <div style={{ fontWeight: 800, fontSize: '1.05rem' }}>{game.title}</div>
              <p style={{ margin: '4px 0 8px', fontSize: '0.85rem', color: 'var(--text-muted)' }}>{game.description}</p>
              <span className="pill pill-muted">
                {game.skillTag} • سهل / متوسط / صعب{game.isCustom && extraCount > 0 ? ` • ${extraCount} عنصر` : ''}
              </span>
            </button>
          );
        })}
        </div>
      )}

      <Footer navigate={navigate} />
    </div>
  );
}
