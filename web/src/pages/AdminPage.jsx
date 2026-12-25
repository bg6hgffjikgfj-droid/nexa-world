import React, { useCallback, useState } from 'react';
import { IconBack } from '../components/Icons';
import AdminGamesTab from '../components/admin/AdminGamesTab';
import AdminAppsTab from '../components/admin/AdminAppsTab';
import {
  createArticle,
  deleteArticle,
  fetchAdminArticles,
  fetchArticleById,
  loginAdmin,
  seedEmbeddedData,
  updateArticle,
} from '../utils/api';
import { ARTICLE_CATEGORIES } from '../utils/articleCategories';

const EMPTY_FORM = {
  id: null,
  title: '',
  categoryId: ARTICLE_CATEGORIES[0]?.id || 'cat_art_science',
  summary: '',
  body: '',
  status: 'published',
  imageUrl: '',
  imageKey: '',
};

export default function AdminPage({ onArticlesChanged, onGamesChanged, onAppsChanged, navigate, goBack }) {
  // Token lives strictly in React memory — never stored in localStorage or sessionStorage
  const [token, setToken] = useState('');
  const [password, setPassword] = useState('');
  const [authError, setAuthError] = useState('');
  const [authLoading, setAuthLoading] = useState(false);

  const [activeTab, setActiveTab] = useState('articles'); // 'articles' | 'games'
  const [articles, setArticles] = useState([]);
  const [loadingList, setLoadingList] = useState(false);
  const [statusFilter, setStatusFilter] = useState('all');
  const [bannerMsg, setBannerMsg] = useState({ type: '', text: '' });

  const [mode, setMode] = useState('list'); // 'list' | 'form'
  const [form, setForm] = useState(EMPTY_FORM);
  const [previewError, setPreviewError] = useState(false);
  const [saving, setSaving] = useState(false);
  const [seeding, setSeeding] = useState(false);
  const [seedResult, setSeedResult] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const showToast = useCallback((type, text) => {
    setBannerMsg({ type, text });
  }, []);

  const handleUnauthorized = useCallback((err) => {
    if (err?.status === 401) {
      setToken('');
      setMode('list');
      setAuthError(err.message || 'انتهت الجلسة، يرجى تسجيل الدخول مجدداً.');
      return true;
    }
    return false;
  }, []);

  const loadList = useCallback(
    async (activeToken) => {
      setLoadingList(true);
      try {
        const list = await fetchAdminArticles(activeToken);
        setArticles(list);
      } catch (err) {
        if (!handleUnauthorized(err)) {
          showToast('error', err.message);
        }
      } finally {
        setLoadingList(false);
      }
    },
    [handleUnauthorized]
  );

  const handleLogin = async (e) => {
    e.preventDefault();
    setAuthError('');
    if (!password.trim()) {
      setAuthError('يرجى إدخال كلمة سر المدير.');
      return;
    }
    setAuthLoading(true);
    try {
      const issued = await loginAdmin(password);
      setToken(issued);
      setPassword('');
      await loadList(issued);
    } catch (err) {
      setAuthError(err.message);
    } finally {
      setAuthLoading(false);
    }
  };

  const handleLogout = () => {
    setToken('');
    setArticles([]);
    setMode('list');
    setForm(EMPTY_FORM);
    setPreviewError(false);
    setSeedResult(null);
    setBannerMsg({ type: '', text: '' });
  };

  const openNewForm = () => {
    setForm(EMPTY_FORM);
    setPreviewError(false);
    setBannerMsg({ type: '', text: '' });
    setMode('form');
  };

  const openEditForm = async (article) => {
    setForm({
      id: article.id,
      title: article.title || '',
      categoryId: article.categoryId || ARTICLE_CATEGORIES[0]?.id || 'cat_art_science',
      summary: article.summary || '',
      body: article.body || '',
      status: article.status === 'published' ? 'published' : 'draft',
      imageUrl: article.imageUrl || '',
      imageKey: '',
    });
    setPreviewError(false);
    setBannerMsg({ type: '', text: '' });
    setMode('form');
    if (!article.body) {
      try {
        const full = await fetchArticleById(article.id, token);
        setForm((prev) => (prev.id === full.id ? { ...prev, body: full.body || '' } : prev));
      } catch (err) {
        if (!handleUnauthorized(err)) {
          showToast('error', err.message || 'تعذر تحميل نص المقال.');
        }
      }
    }
  };

  const handleRemoveImage = () => {
    setPreviewError(false);
    setForm((prev) => ({ ...prev, imageUrl: '', imageKey: '' }));
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setBannerMsg({ type: '', text: '' });
    if (form.title.trim().length < 3) {
      showToast('error', 'العنوان يجب أن يكون 3 أحرف على الأقل.');
      return;
    }
    if (form.summary.trim().length < 10) {
      showToast('error', 'الملخص القصير يجب أن يكون 10 أحرف على الأقل.');
      return;
    }
    if (form.body.trim().length < 20) {
      showToast('error', 'نص المقال يجب أن يكون 20 حرفاً على الأقل.');
      return;
    }

    setSaving(true);
    try {
      const trimmedImageUrl = form.imageUrl.trim();
      const payload = {
        title: form.title.trim(),
        categoryId: form.categoryId,
        summary: form.summary.trim(),
        body: form.body.trim(),
        status: form.status,
        imageUrl: trimmedImageUrl,
        imageKey: '',
      };

      if (form.id) {
        await updateArticle(token, form.id, payload);
        showToast('success', 'تم تحديث المقال وحفظ التغييرات بنجاح.');
      } else {
        await createArticle(token, payload);
        showToast('success', payload.status === 'published' ? 'تم نشر المقال الجديد بنجاح.' : 'تم حفظ المقال كمسودة بنجاح.');
      }

      setPreviewError(false);
      await loadList(token);
      if (typeof onArticlesChanged === 'function') await onArticlesChanged();
      setMode('list');
    } catch (err) {
      if (!handleUnauthorized(err)) {
        showToast('error', err.message);
      }
    } finally {
      setSaving(false);
    }
  };

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setSaving(true);
    try {
      await deleteArticle(token, deleteTarget.id);
      setDeleteTarget(null);
      showToast('success', 'تم حذف المقال نهائياً.');
      await loadList(token);
      if (typeof onArticlesChanged === 'function') await onArticlesChanged();
    } catch (err) {
      setDeleteTarget(null);
      if (!handleUnauthorized(err)) {
        showToast('error', err.message);
      }
    } finally {
      setSaving(false);
    }
  };

  const handleSeedEmbedded = async () => {
    setSeeding(true);
    setBannerMsg({ type: '', text: '' });
    try {
      const res = await seedEmbeddedData(token);
      setSeedResult(res);
      showToast(
        'success',
        `تم ترحيل البيانات بنجاح: ${res.articles} مقالاً، ${res.games} ألعاب، ${res.game_items} عنصر لعبة.`
      );
      await loadList(token);
      if (typeof onArticlesChanged === 'function') await onArticlesChanged();
      if (typeof onGamesChanged === 'function') await onGamesChanged();
    } catch (err) {
      if (!handleUnauthorized(err)) {
        showToast('error', err.message);
      }
    } finally {
      setSeeding(false);
    }
  };

  // --- LOGIN VIEW ---
  if (!token) {
    return (
      <div className="stack" style={{ maxWidth: 460, margin: '0 auto' }}>
        <div className="sub-bar">
          <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع">
            <IconBack />
          </button>
          <h1>لوحة التحكم</h1>
        </div>

        <form className="card stack-sm" onSubmit={handleLogin}>
          <div style={{ textAlign: 'center', marginBottom: 8 }}>
            <img src="/icons/icon-192.png" alt="شعار Nexa World" width="52" height="52" loading="lazy" decoding="async" style={{ margin: '0 auto 8px', borderRadius: 14 }} />
            <h2 style={{ margin: 0, fontSize: '1.2rem' }}>دخول المدير</h2>
            <p style={{ margin: '4px 0 0', fontSize: '0.84rem', color: 'var(--text-muted)' }}>
              يتم التحقق من كلمة السر بأمان على خادم Cloudflare Functions عبر المتغير ADMIN_PASSWORD.
            </p>
          </div>

          <label htmlFor="admin-password" style={{ fontWeight: 700, fontSize: '0.9rem' }}>كلمة سر المدير</label>
          <input
            id="admin-password"
            type="password"
            className="input"
            placeholder="أدخل كلمة السر"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            autoComplete="current-password"
            disabled={authLoading}
          />

          {authError && (
            <div className="admin-alert error" role="alert">
              {authError}
            </div>
          )}

          <button type="submit" className="btn btn-gold btn-block" disabled={authLoading}>
            {authLoading ? 'جارٍ التحقق...' : 'دخول إلى لوحة التحكم'}
          </button>
        </form>
      </div>
    );
  }

  const publishedCount = articles.filter((a) => a.status === 'published').length;
  const draftCount = articles.filter((a) => a.status !== 'published').length;
  const visibleArticles =
    statusFilter === 'all'
      ? articles
      : articles.filter((a) => (statusFilter === 'published' ? a.status === 'published' : a.status !== 'published'));

  const activePreview = form.imageUrl.trim();

  return (
    <div className="stack">
      <div className="sub-bar">
        <button
          type="button"
          className="icon-btn"
          onClick={() => (activeTab === 'articles' && mode === 'form' ? setMode('list') : goBack())}
          aria-label="رجوع"
        >
          <IconBack />
        </button>
        <h1 style={{ flex: 1 }}>
          {activeTab === 'apps'
            ? 'إدارة التطبيقات'
            : activeTab === 'games'
              ? 'إدارة الألعاب'
              : mode === 'form'
                ? form.id
                  ? 'تعديل مقال'
                  : 'إضافة مقال جديد'
                : 'إدارة المقالات'}
        </h1>
        <button type="button" className="chip" onClick={handleLogout}>
          خروج
        </button>
      </div>

      <div className="admin-tab-bar" role="tablist" aria-label="أقسام لوحة التحكم">
        <button
          type="button"
          role="tab"
          aria-selected={activeTab === 'apps'}
          className={`btn ${activeTab === 'apps' ? 'btn-cyan' : 'btn-outline'}`}
          style={{ flex: 1 }}
          onClick={() => {
            setActiveTab('apps');
            setBannerMsg({ type: '', text: '' });
          }}
        >
          التطبيقات
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={activeTab === 'articles'}
          className={`btn ${activeTab === 'articles' ? 'btn-cyan' : 'btn-outline'}`}
          style={{ flex: 1 }}
          onClick={() => {
            setActiveTab('articles');
            setBannerMsg({ type: '', text: '' });
          }}
        >
          المقالات ({articles.length})
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={activeTab === 'games'}
          className={`btn ${activeTab === 'games' ? 'btn-cyan' : 'btn-outline'}`}
          style={{ flex: 1 }}
          onClick={() => {
            setActiveTab('games');
            setBannerMsg({ type: '', text: '' });
          }}
        >
          الألعاب والمحتوى
        </button>
      </div>

      {bannerMsg.text && (
        <div className={`admin-alert ${bannerMsg.type === 'error' ? 'error' : 'success'}`} role="status">
          {bannerMsg.text}
        </div>
      )}

      {/* Temporary migration action to copy bundled articles & games into D1 safely */}
      <div className="card" style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 10, padding: 12 }}>
        <div style={{ flex: '1 1 200px', minWidth: 0 }}>
          <div style={{ fontWeight: 700, fontSize: '0.9rem' }}>ترحيل مؤقت إلى D1</div>
          <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>
            ينسخ المقالات والألعاب المدمجة إلى القاعدة باستخدام INSERT OR REPLACE دون حذف الملفات المدمجة.
          </div>
          {seedResult && (
            <div style={{ fontSize: '0.78rem', color: 'var(--success)', marginTop: 4, fontWeight: 700 }}>
              آخر نتيجة: {seedResult.articles} articles • {seedResult.games} games • {seedResult.game_items} game_items
            </div>
          )}
        </div>
        <button
          type="button"
          className="btn btn-outline"
          onClick={handleSeedEmbedded}
          disabled={seeding || saving}
        >
          {seeding ? 'جارٍ الترحيل...' : 'ترحيل المقالات والألعاب إلى القاعدة'}
        </button>
      </div>

      {activeTab === 'apps' && (
        <AdminAppsTab
          token={token}
          onAppsChanged={onAppsChanged}
          onUnauthorized={handleUnauthorized}
          onToast={showToast}
          navigate={navigate}
        />
      )}

      {activeTab === 'games' && (
        <AdminGamesTab
          token={token}
          onGamesChanged={onGamesChanged}
          onUnauthorized={handleUnauthorized}
          onToast={showToast}
          navigate={navigate}
        />
      )}

      {activeTab === 'articles' && mode === 'list' && (
        <>
          <div className="btn-row">
            <button type="button" className="btn btn-gold" style={{ flex: 2 }} onClick={openNewForm}>
              + إضافة مقال جديد
            </button>
            <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={() => loadList(token)} disabled={loadingList}>
              {loadingList ? 'تحديث...' : 'تحديث'}
            </button>
          </div>

          <div className="grid-stats" style={{ gridTemplateColumns: 'repeat(3, minmax(0, 1fr))' }}>
            <div className="card" style={{ textAlign: 'center', padding: 12 }}>
              <div style={{ fontSize: '1.35rem', fontWeight: 800, color: 'var(--cyan)' }}>{articles.length}</div>
              <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>إجمالي D1</div>
            </div>
            <div className="card" style={{ textAlign: 'center', padding: 12 }}>
              <div style={{ fontSize: '1.35rem', fontWeight: 800, color: 'var(--success)' }}>{publishedCount}</div>
              <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>منشور</div>
            </div>
            <div className="card" style={{ textAlign: 'center', padding: 12 }}>
              <div style={{ fontSize: '1.35rem', fontWeight: 800, color: 'var(--gold-accent)' }}>{draftCount}</div>
              <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>مسودة</div>
            </div>
          </div>

          <div className="chips">
            <button type="button" className={`chip ${statusFilter === 'all' ? 'active' : ''}`} onClick={() => setStatusFilter('all')}>
              الكل ({articles.length})
            </button>
            <button type="button" className={`chip ${statusFilter === 'published' ? 'active' : ''}`} onClick={() => setStatusFilter('published')}>
              منشور ({publishedCount})
            </button>
            <button type="button" className={`chip ${statusFilter === 'draft' ? 'active' : ''}`} onClick={() => setStatusFilter('draft')}>
              مسودة ({draftCount})
            </button>
          </div>

          <p style={{ margin: 0, fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            المقالات الـ 43 المدمجة تبقى ظاهرة تلقائياً للزوار كما هي، والمقالات المضافة هنا تُحفظ في Cloudflare D1 وتظهر معها فور النشر.
          </p>

          {loadingList ? (
            <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>جارٍ تحميل المقالات...</div>
          ) : visibleArticles.length === 0 ? (
            <div className="card" style={{ textAlign: 'center' }}>
              <p style={{ margin: '0 0 12px', color: 'var(--text-muted)' }}>لا توجد مقالات في قاعدة البيانات ضمن هذا الفلتر بعد.</p>
              <button type="button" className="btn btn-cyan" onClick={openNewForm}>أضف أول مقال الآن</button>
            </div>
          ) : (
            <div className="stack-sm">
              {visibleArticles.map((art) => (
                <div key={art.id} className="card admin-article-row">
                  {art.imageUrl ? (
                    <img src={art.imageUrl} alt={art.title} width="78" height="78" loading="lazy" decoding="async" className="admin-thumb" />
                  ) : (
                    <div className="admin-thumb admin-thumb-placeholder">صورة</div>
                  )}
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginBottom: 4 }}>
                      <span className={`pill ${art.status === 'published' ? 'pill-success' : 'pill-gold'}`}>
                        {art.status === 'published' ? 'منشور' : 'مسودة'}
                      </span>
                      <span className="pill">{art.category}</span>
                    </div>
                    <div style={{ fontWeight: 800, fontSize: '0.96rem', marginBottom: 2 }}>{art.title}</div>
                    <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>{art.publishDate}</div>
                    <div className="btn-row" style={{ marginTop: 10 }}>
                      <button type="button" className="chip" onClick={() => openEditForm(art)}>تعديل</button>
                      {art.status === 'published' && (
                        <button type="button" className="chip" onClick={() => navigate(`/article/${art.id}`)}>معاينة</button>
                      )}
                      <button type="button" className="chip admin-delete-chip" onClick={() => setDeleteTarget(art)}>حذف</button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </>
      )}

      {activeTab === 'articles' && mode === 'form' && (
        <form className="card stack-sm" onSubmit={handleSave}>
          <div>
            <label htmlFor="art-title" className="form-label">عنوان المقال</label>
            <input
              id="art-title"
              type="text"
              className="input"
              placeholder="مثال: كيف تحفظ المعلومات بذكاء وتثبّت تركيزك؟"
              value={form.title}
              onChange={(e) => setForm((p) => ({ ...p, title: e.target.value }))}
              required
            />
          </div>

          <div>
            <label htmlFor="art-category" className="form-label">التصنيف</label>
            <select
              id="art-category"
              className="input"
              value={form.categoryId}
              onChange={(e) => setForm((p) => ({ ...p, categoryId: e.target.value }))}
            >
              {ARTICLE_CATEGORIES.map((cat) => (
                <option key={cat.id} value={cat.id}>{cat.title}</option>
              ))}
            </select>
          </div>

          <div>
            <label htmlFor="art-image-url" className="form-label">رابط صورة المقال (اختياري)</label>
            <div className="btn-row" style={{ marginTop: 6, alignItems: 'center' }}>
              <input
                id="art-image-url"
                type="text"
                inputMode="url"
                className="input"
                dir="ltr"
                style={{ flex: 1 }}
                placeholder="https://example.com/image.jpg"
                value={form.imageUrl}
                onChange={(e) => {
                  setPreviewError(false);
                  setForm((p) => ({ ...p, imageUrl: e.target.value, imageKey: '' }));
                }}
                disabled={saving}
              />
              {activePreview && (
                <button type="button" className="btn btn-outline" onClick={handleRemoveImage} disabled={saving}>
                  إزالة
                </button>
              )}
            </div>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 4 }}>
              أدخل رابطاً مباشراً للصورة يبدأ بـ https:// أو http:// أو /images/.
            </div>

            {activePreview && !previewError && (
              <img
                src={activePreview}
                alt="معاينة صورة المقال"
                width="360"
                height="200"
                loading="lazy"
                decoding="async"
                className="admin-preview-img"
                onError={() => setPreviewError(true)}
              />
            )}
            {activePreview && previewError && (
              <div className="admin-alert error" style={{ marginTop: 8 }}>
                تعذر تحميل المعاينة من هذا الرابط — تأكد أنه رابط صورة مباشر وصحيح.
              </div>
            )}
          </div>

          <div>
            <label htmlFor="art-summary" className="form-label">ملخص قصير</label>
            <textarea
              id="art-summary"
              className="input admin-textarea-sm"
              placeholder="وصف مختصر يظهر في بطاقة المقال ومحركات البحث..."
              value={form.summary}
              onChange={(e) => setForm((p) => ({ ...p, summary: e.target.value }))}
              required
            />
          </div>

          <div>
            <label htmlFor="art-body" className="form-label">نص المقال كاملاً</label>
            <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)', marginBottom: 6 }}>
              افصل بين الفقرات بسطر فارغ، ويمكنك كتابة عنوان فرعي ببدء السطر بـ <strong>## </strong>
            </div>
            <textarea
              id="art-body"
              className="input admin-textarea-lg"
              placeholder="اكتب مقدمة المقال هنا..."
              value={form.body}
              onChange={(e) => setForm((p) => ({ ...p, body: e.target.value }))}
              required
            />
          </div>

          <div>
            <span className="form-label">حالة المقال</span>
            <div className="chips" style={{ marginTop: 6 }}>
              <button
                type="button"
                className={`chip ${form.status === 'published' ? 'active' : ''}`}
                onClick={() => setForm((p) => ({ ...p, status: 'published' }))}
              >
                منشور (يظهر للزوار)
              </button>
              <button
                type="button"
                className={`chip ${form.status === 'draft' ? 'active' : ''}`}
                onClick={() => setForm((p) => ({ ...p, status: 'draft' }))}
              >
                مسودة (لك فقط)
              </button>
            </div>
          </div>

          <div className="btn-row" style={{ marginTop: 8 }}>
            <button type="submit" className="btn btn-gold" style={{ flex: 2 }} disabled={saving}>
              {saving ? 'جارٍ الحفظ...' : form.id ? 'حفظ التعديلات' : form.status === 'published' ? 'نشر المقال' : 'حفظ كمسودة'}
            </button>
            <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={() => setMode('list')} disabled={saving}>
              إلغاء
            </button>
          </div>
        </form>
      )}

      {deleteTarget && (
        <div className="modal-backdrop" onClick={() => !saving && setDeleteTarget(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <h2 style={{ marginTop: 0 }}>تأكيد حذف المقال</h2>
            <p style={{ color: 'var(--text-muted)' }}>
              هل أنت متأكد من حذف «{deleteTarget.title}»؟ سيتم حذفه نهائياً من قاعدة البيانات.
            </p>
            <div className="btn-row">
              <button type="button" className="btn btn-danger" style={{ flex: 1 }} onClick={confirmDelete} disabled={saving}>
                {saving ? 'جارٍ الحذف...' : 'حذف نهائي'}
              </button>
              <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={() => setDeleteTarget(null)} disabled={saving}>
                إلغاء
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
