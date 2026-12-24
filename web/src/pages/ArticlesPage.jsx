import React, { useMemo, useState } from 'react';
import Footer from '../components/Footer';
import { articlesData, getArticleCoverImage } from '../utils/dataHelpers';
import { triggerSectionDirectLink } from '../utils/directLink';

export default function ArticlesPage({ allArticles = articlesData.articles, navigate }) {
  const [query, setQuery] = useState('');
  const [selectedCat, setSelectedCat] = useState('all');

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return allArticles.filter((a) => {
      const catOk =
        selectedCat === 'all' ||
        a.categoryId === selectedCat ||
        articlesData.categories.find((c) => c.id === selectedCat)?.title === a.category;
      if (!catOk) return false;
      if (!q) return true;
      return (
        a.title.toLowerCase().includes(q) ||
        a.summary.toLowerCase().includes(q) ||
        a.category.toLowerCase().includes(q)
      );
    });
  }, [allArticles, query, selectedCat]);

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

      <input
        type="search"
        className="input"
        placeholder="ابحث داخل المقالات بالعنوان أو الموضوع..."
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        aria-label="بحث في المقالات"
      />

      <div className="chips">
        <button type="button" className={`chip ${selectedCat === 'all' ? 'active' : ''}`} onClick={() => setSelectedCat('all')}>
          الكل ({allArticles.length})
        </button>
        {articlesData.categories.map((cat) => (
          <button
            key={cat.id}
            type="button"
            className={`chip ${selectedCat === cat.id ? 'active' : ''}`}
            onClick={() => setSelectedCat(cat.id)}
          >
            {cat.title}
          </button>
        ))}
      </div>

      {filtered.length === 0 ? (
        <div className="card" style={{ textAlign: 'center' }}>
          <h3>لا توجد مقالات مطابقة</h3>
          <p style={{ color: 'var(--text-muted)' }}>جرّب كلمة بحث أخرى أو اختر تصنيفاً مختلفاً.</p>
        </div>
      ) : (
        <div className="grid-auto grid-auto-3">
          {filtered.map((article) => {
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
                  <img src={cover} alt={article.title} loading="lazy" style={{ width: '100%', height: 145, objectFit: 'cover' }} />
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
      )}

      <Footer navigate={navigate} />
    </div>
  );
}
