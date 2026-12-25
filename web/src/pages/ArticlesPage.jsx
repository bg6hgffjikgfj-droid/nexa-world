import React, { useMemo, useState } from 'react';
import Footer from '../components/Footer';
import { NetworkError, PageLoader } from '../components/NetworkState';
import { ARTICLE_CATEGORIES, getArticleCoverImage } from '../utils/dataHelpers';
import { triggerSectionDirectLink } from '../utils/directLink';

const CLIENT_PAGE_SIZE = 12;

export default function ArticlesPage({
  allArticles = [],
  loading = false,
  remoteError = '',
  remoteHasMore = false,
  loadingMore = false,
  onRetryRemote,
  onLoadMoreRemote,
  navigate,
}) {
  const [query, setQuery] = useState('');
  const [selectedCat, setSelectedCat] = useState('all');
  const [visibleCount, setVisibleCount] = useState(CLIENT_PAGE_SIZE);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return allArticles.filter((a) => {
      const catOk =
        selectedCat === 'all' ||
        a.categoryId === selectedCat ||
        ARTICLE_CATEGORIES.find((c) => c.id === selectedCat)?.title === a.category;
      if (!catOk) return false;
      if (!q) return true;
      return (
        a.title.toLowerCase().includes(q) ||
        a.summary.toLowerCase().includes(q) ||
        a.category.toLowerCase().includes(q)
      );
    });
  }, [allArticles, query, selectedCat]);

  const displayed = filtered.slice(0, visibleCount);
  const canShowMoreLocal = visibleCount < filtered.length;
  const showLoadMore = canShowMoreLocal || remoteHasMore;

  const handleLoadMore = () => {
    if (canShowMoreLocal) {
      setVisibleCount((prev) => prev + CLIENT_PAGE_SIZE);
    } else if (remoteHasMore && typeof onLoadMoreRemote === 'function') {
      onLoadMoreRemote();
      setVisibleCount((prev) => prev + CLIENT_PAGE_SIZE);
    }
  };

  return (
    <div className="stack">
      <div className="section-header">
        <div>
          <h1 style={{ margin: 0, fontSize: '1.45rem' }}>مكتبة المقالات المعرفية</h1>
          <p>7 تصنيفات مكتملة تضم {allArticles.length} مقالاً عربياً أصلياً</p>
        </div>
        <button type="button" className="btn btn-outline" onClick={() => navigate('/facts')}>
          مكتبة الحقائق
        </button>
      </div>

      <NetworkError message={remoteError} onRetry={onRetryRemote} />

      <input
        type="search"
        className="input"
        placeholder="ابحث داخل المقالات بالعنوان أو الموضوع..."
        value={query}
        onChange={(e) => {
          setQuery(e.target.value);
          setVisibleCount(CLIENT_PAGE_SIZE);
        }}
        aria-label="بحث في المقالات"
      />

      <div className="chips">
        <button
          type="button"
          className={`chip ${selectedCat === 'all' ? 'active' : ''}`}
          onClick={() => {
            setSelectedCat('all');
            setVisibleCount(CLIENT_PAGE_SIZE);
          }}
        >
          الكل ({allArticles.length})
        </button>
        {ARTICLE_CATEGORIES.map((cat) => (
          <button
            key={cat.id}
            type="button"
            className={`chip ${selectedCat === cat.id ? 'active' : ''}`}
            onClick={() => {
              setSelectedCat(cat.id);
              setVisibleCount(CLIENT_PAGE_SIZE);
            }}
          >
            {cat.title}
          </button>
        ))}
      </div>

      {loading && allArticles.length === 0 ? (
        <PageLoader label="جارٍ تحميل المقالات..." />
      ) : displayed.length === 0 ? (
        <div className="card" style={{ textAlign: 'center' }}>
          <h3>{remoteError ? 'تعذر تحميل المقالات' : 'لا توجد مقالات مطابقة'}</h3>
          <p style={{ color: 'var(--text-muted)' }}>
            {remoteError ? 'اضغط على إعادة المحاولة أعلاه لتحميل المقالات من الخادم.' : 'جرّب كلمة بحث أخرى أو اختر تصنيفاً مختلفاً.'}
          </p>
        </div>
      ) : (
        <>
          <div className="grid-auto grid-auto-3">
            {displayed.map((article) => {
              const cover = getArticleCoverImage(article.imageKey, article.imageUrl);
              return (
                <button
                  key={article.id}
                  type="button"
                  className="card card-interactive"
                  onClick={() => { triggerSectionDirectLink('articles'); navigate(`/article/${article.id}`); }}
                  style={{ padding: 0, overflow: 'hidden', display: 'flex', flexDirection: 'column' }}
                >
                  {cover ? (
                    <img
                      src={cover}
                      alt={article.title}
                      width="320"
                      height="145"
                      loading="lazy"
                      decoding="async"
                      style={{ width: '100%', height: 145, objectFit: 'cover' }}
                    />
                  ) : (
                    <div style={{ height: 84, background: 'linear-gradient(135deg, #0B1B3B, #0284C7)' }} />
                  )}
                  <div style={{ padding: 14 }}>
                    <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginBottom: 6 }}>
                      <span className="pill">{article.category}</span>
                      <span className="pill pill-muted">{article.readMinutes} د</span>
                    </div>
                    <div style={{ fontWeight: 800, fontSize: '0.98rem', marginBottom: 4 }}>{article.title}</div>
                    <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>{article.summary}</div>
                  </div>
                </button>
              );
            })}
          </div>

          {showLoadMore && (
            <div style={{ textAlign: 'center' }}>
              <button type="button" className="btn btn-outline" onClick={handleLoadMore} disabled={loadingMore}>
                {loadingMore ? 'جارٍ تحميل المزيد...' : 'عرض المزيد'}
              </button>
            </div>
          )}
        </>
      )}

      <Footer navigate={navigate} />
    </div>
  );
}
