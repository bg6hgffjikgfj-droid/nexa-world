import React, { useMemo, useState } from 'react';
import Footer from '../components/Footer';
import { IconApps, IconDownload } from '../components/Icons';
import { NetworkError, PageLoader } from '../components/NetworkState';
import { publicAsset } from '../utils/assetUrl';

function getSafeHref(url) {
  const raw = String(url || '').trim();
  if (!raw) return '';
  try {
    const parsed = new URL(raw);
    if (parsed.protocol === 'https:' || parsed.protocol === 'http:') return parsed.toString();
  } catch {
    return '';
  }
  return '';
}

function getSafeImageSrc(url) {
  const raw = String(url || '').trim();
  if (!raw) return '';
  if (raw.startsWith('/images/')) return publicAsset(raw);
  return getSafeHref(raw);
}

function AppCardImage({ src, alt }) {
  const [failed, setFailed] = useState(false);
  if (!src || failed) {
    return (
      <div
        aria-hidden="true"
        style={{
          width: '100%',
          height: 150,
          borderRadius: 12,
          marginBottom: 10,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          background: 'var(--banner-surface)',
          color: 'var(--cyan)',
          border: '1px solid var(--border)',
        }}
      >
        <IconApps />
      </div>
    );
  }
  return (
    <img
      src={src}
      alt={alt}
      width="320"
      height="150"
      loading="lazy"
      decoding="async"
      onError={() => setFailed(true)}
      style={{
        width: '100%',
        height: 150,
        objectFit: 'cover',
        borderRadius: 12,
        marginBottom: 10,
        display: 'block',
        border: '1px solid var(--border)',
      }}
    />
  );
}

export default function AppsPage({
  apps = [],
  loading = false,
  error = '',
  hasMore = false,
  loadingMore = false,
  onRetry,
  onLoadMore,
  navigate,
}) {
  const [filter, setFilter] = useState('الكل');

  const categories = useMemo(() => {
    const seen = new Set();
    for (const app of apps) {
      if (app?.category) seen.add(app.category);
    }
    return ['الكل', ...Array.from(seen)];
  }, [apps]);

  const activeFilter = categories.includes(filter) ? filter : 'الكل';
  const visibleApps = activeFilter === 'الكل' ? apps : apps.filter((a) => a.category === activeFilter);

  return (
    <div className="stack">
      <div className="section-header">
        <div>
          <h1 style={{ margin: 0, fontSize: '1.45rem' }}>التطبيقات</h1>
          <p>
            {apps.length > 0
              ? `${apps.length} تطبيق مختار ومصنّف مع وصف مختصر ورابط تحميل مباشر`
              : 'مكتبة التطبيقات المختارة بروابط تحميل مباشرة وآمنة'}
          </p>
        </div>
      </div>

      <NetworkError message={error} onRetry={onRetry} />

      {categories.length > 1 && (
        <div className="chips">
          {categories.map((cat) => (
            <button
              key={cat}
              type="button"
              className={`chip ${activeFilter === cat ? 'active' : ''}`}
              onClick={() => setFilter(cat)}
            >
              {cat}
            </button>
          ))}
        </div>
      )}

      {loading && apps.length === 0 ? (
        <PageLoader label="جارٍ تحميل التطبيقات..." />
      ) : visibleApps.length === 0 && !error ? (
        <div className="card" style={{ textAlign: 'center', padding: 24 }}>
          <p style={{ margin: 0, color: 'var(--text-muted)' }}>
            لا توجد تطبيقات منشورة ضمن هذا القسم حالياً.
          </p>
        </div>
      ) : visibleApps.length > 0 ? (
        <>
          <div className="grid-auto">
            {visibleApps.map((app) => {
              const safeImg = getSafeImageSrc(app.imageUrl);
              const safeDownload = getSafeHref(app.downloadUrl);
              return (
                <article
                  key={app.id}
                  className="card stack-sm"
                  style={{ borderTop: '3px solid var(--cyan)', display: 'flex', flexDirection: 'column' }}
                >
                  <AppCardImage src={safeImg} alt={app.name} />
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                    <span className="pill">{app.category || 'عام'}</span>
                  </div>
                  <div style={{ fontWeight: 800, fontSize: '1.08rem' }}>{app.name}</div>
                  <p style={{ margin: 0, fontSize: '0.86rem', color: 'var(--text-muted)', flex: 1 }}>
                    {app.description}
                  </p>
                  {safeDownload && (
                    <a
                      href={safeDownload}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="btn btn-gold btn-block"
                      style={{ marginTop: 8, textDecoration: 'none' }}
                    >
                      <IconDownload /> تحميل التطبيق
                    </a>
                  )}
                </article>
              );
            })}
          </div>

          {hasMore && (
            <div style={{ textAlign: 'center' }}>
              <button type="button" className="btn btn-outline" onClick={onLoadMore} disabled={loadingMore}>
                {loadingMore ? 'جارٍ تحميل المزيد...' : 'عرض المزيد'}
              </button>
            </div>
          )}
        </>
      ) : null}

      <Footer navigate={navigate} />
    </div>
  );
}
