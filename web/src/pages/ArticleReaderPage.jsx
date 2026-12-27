import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { IconBack, IconShare } from '../components/Icons';
import { NetworkError, PageLoader } from '../components/NetworkState';
import { fetchArticleById } from '../utils/api';
import { getArticleById, getArticleCoverImage, getQuizById, getRelatedArticles } from '../utils/dataHelpers';
import { withBasePath } from '../utils/assetUrl';

function needsFullBodyFetch(art) {
  if (!art) return false;
  if (!art.isRemote) return false;
  const hasContent =
    (typeof art.body === 'string' && art.body.trim().length > 0) ||
    (Array.isArray(art.paragraphs) && art.paragraphs.length > 0) ||
    (Array.isArray(art.sections) && art.sections.length > 0);
  return !hasContent;
}

function getArticleFullUrl(articleId) {
  return `${window.location.origin}${withBasePath(`/article/${encodeURIComponent(articleId)}`)}`;
}

async function copyTextFallback(text) {
  if (navigator.clipboard && typeof navigator.clipboard.writeText === 'function') {
    await navigator.clipboard.writeText(text);
    return true;
  }
  const textarea = document.createElement('textarea');
  textarea.value = text;
  textarea.setAttribute('readonly', '');
  textarea.style.position = 'fixed';
  textarea.style.opacity = '0';
  document.body.appendChild(textarea);
  textarea.select();
  try {
    return document.execCommand('copy');
  } finally {
    document.body.removeChild(textarea);
  }
}

export default function ArticleReaderPage({ articleId, allArticles = [], navigate, goBack }) {
  const localMatch = useMemo(() => getArticleById(articleId, allArticles), [articleId, allArticles]);
  const [remoteArticle, setRemoteArticle] = useState(null);
  const [loading, setLoading] = useState(() => !localMatch || needsFullBodyFetch(localMatch));
  const [error, setError] = useState('');
  const [shareMsg, setShareMsg] = useState('');
  const fetchedForIdRef = useRef('');

  const loadFullArticle = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const full = await fetchArticleById(articleId);
      setRemoteArticle(full);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [articleId]);

  useEffect(() => {
    if (fetchedForIdRef.current === articleId) return;
    fetchedForIdRef.current = articleId;
    setRemoteArticle(null);
    loadFullArticle();
  }, [articleId, loadFullArticle]);

  const article = remoteArticle || localMatch;

  useEffect(() => {
    if (!article?.title) return undefined;
    const prevTitle = document.title;
    document.title = `${article.title} | Nexa World`;
    return () => {
      document.title = prevTitle;
    };
  }, [article?.title]);

  useEffect(() => {
    if (!shareMsg) return undefined;
    const timer = setTimeout(() => setShareMsg(''), 3000);
    return () => clearTimeout(timer);
  }, [shareMsg]);

  if (loading && (!article || needsFullBodyFetch(article))) {
    return (
      <article className="stack">
        <div className="sub-bar">
          <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        </div>
        <PageLoader label="جارٍ تحميل محتوى المقال..." />
      </article>
    );
  }

  if (!article && error) {
    return (
      <div className="stack">
        <div className="sub-bar">
          <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        </div>
        <NetworkError message={error} onRetry={loadFullArticle} />
        <button type="button" className="btn btn-outline" onClick={() => navigate('/articles')}>العودة للمقالات</button>
      </div>
    );
  }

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
    const fullUrl = getArticleFullUrl(article.id);
    const shareText = `${article.title}\n${fullUrl}`;
    try {
      if (navigator.share) {
        await navigator.share({ title: article.title, text: article.title, url: fullUrl });
        return;
      }
    } catch (err) {
      if (err?.name === 'AbortError') return;
    }
    try {
      const copied = await copyTextFallback(shareText);
      setShareMsg(copied ? 'تم نسخ عنوان ورابط المقال!' : 'تعذر نسخ الرابط، انسخه من شريط العنوان.');
    } catch {
      setShareMsg('تعذر نسخ الرابط، انسخه من شريط العنوان.');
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

      {error && needsFullBodyFetch(article) && (
        <NetworkError message={error} onRetry={loadFullArticle} />
      )}

      {cover ? (
        <img
          src={cover}
          alt={article.title}
          className="article-cover"
          width="800"
          height="320"
          loading="lazy"
          decoding="async"
        />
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
