import React, { useMemo, useState } from 'react';
import { IconBack, IconShare } from '../components/Icons';
import { articlesData, getArticleById, getArticleCoverImage, getQuizById, getRelatedArticles } from '../utils/dataHelpers';

export default function ArticleReaderPage({ articleId, allArticles = articlesData.articles, navigate, goBack }) {
  const article = useMemo(() => getArticleById(articleId, allArticles), [articleId, allArticles]);
  const [shareMsg, setShareMsg] = useState('');

  if (!article) {
    return (
      <div className="card">
        <h1>المقال غير موجود</h1>
        <button type="button" className="btn btn-cyan" onClick={() => navigate('/articles')}>العودة للمقالات</button>
      </div>
    );
  }

  const cover = getArticleCoverImage(article.imageKey, article.imageUrl);
  const relatedArticles = getRelatedArticles(article, 3, allArticles);
  const relatedQuizzes = (article.relatedQuizIds || []).map((id) => getQuizById(id)).filter(Boolean);

  const shareArticle = async () => {
    const text = `${article.title}\n${article.summary}\n— عبر Nexa World`;
    try {
      if (navigator.share) {
        await navigator.share({ title: article.title, text });
      } else if (navigator.clipboard) {
        await navigator.clipboard.writeText(text);
        setShareMsg('تم نسخ رابط ومقتطف المقال!');
      }
    } catch {
      // Cancelled
    }
  };

  return (
    <article className="stack">
      <div className="sub-bar">
        <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        <div style={{ flex: 1 }}>
          <span className="pill">{article.category}</span>
        </div>
        <button type="button" className="icon-btn" onClick={shareArticle} aria-label="مشاركة المقال">
          <IconShare />
        </button>
      </div>

      {cover ? (
        <img src={cover} alt={article.title} className="article-cover" />
      ) : (
        <div className="navy-card" style={{ minHeight: 120, display: 'flex', alignItems: 'center' }}>
          <span className="pill pill-gold">{article.category}</span>
        </div>
      )}

      <div className="card article-body">
        <h1 style={{ margin: '0 0 8px', fontSize: 'clamp(1.4rem, 4vw, 1.9rem)', lineHeight: 1.35 }}>{article.title}</h1>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.94rem' }}>{article.summary}</p>
        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 16 }}>
          <span className="pill pill-muted">تاريخ النشر: {article.publishDate}</span>
          <span className="pill pill-muted">{article.readMinutes} دقائق قراءة</span>
        </div>

        {(article.paragraphs || []).map((p, idx) => (
          <p key={idx}>{p}</p>
        ))}

        {(article.sections || []).map((sec, idx) => (
          <section key={idx}>
            <h2>{sec.heading}</h2>
            <p>{sec.body}</p>
          </section>
        ))}

        {article.keyTakeaway && (
          <div className="reward-banner" style={{ marginTop: 18 }}>
            <strong>الخلاصة المفتاحية: </strong>
            {article.keyTakeaway}
          </div>
        )}

        <div className="btn-row" style={{ marginTop: 18 }}>
          <button type="button" className="btn btn-gold" onClick={shareArticle}>
            <IconShare /> مشاركة المقال
          </button>
          {shareMsg && <span className="pill pill-success">{shareMsg}</span>}
        </div>
      </div>

      {relatedQuizzes.length > 0 && (
        <section>
          <div className="section-header"><h2>اختبارات ذات صلة</h2></div>
          <div className="grid-auto">
            {relatedQuizzes.map((q) => (
              <button key={q.id} type="button" className="card card-interactive" onClick={() => navigate(`/quiz/${q.id}`)}>
                <span className="pill">{q.questions.length} أسئلة</span>
                <div style={{ fontWeight: 800, marginTop: 6 }}>{q.title}</div>
              </button>
            ))}
          </div>
        </section>
      )}

      {relatedArticles.length > 0 && (
        <section>
          <div className="section-header"><h2>مقالات مقترحة ذات صلة</h2></div>
          <div className="grid-auto grid-auto-3">
            {relatedArticles.map((ra) => (
              <button key={ra.id} type="button" className="card card-interactive" onClick={() => navigate(`/article/${ra.id}`)}>
                <span className="pill">{ra.category}</span>
                <div style={{ fontWeight: 800, marginTop: 6 }}>{ra.title}</div>
              </button>
            ))}
          </div>
        </section>
      )}
    </article>
  );
}
