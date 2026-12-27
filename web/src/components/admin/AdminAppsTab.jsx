import React, { useCallback, useEffect, useState } from 'react';
import { createApp, deleteApp, fetchAdminApps, updateApp } from '../../utils/appsApi';
import { publicAsset } from '../../utils/assetUrl';

const SUGGESTED_CATEGORIES = [
  'تطبيقات تعليمية',
  'أدوات وإنتاجية',
  'ألعاب وتسلية',
  'ذكاء اصطناعي',
  'عام',
];

const EMPTY_APP_FORM = {
  id: null,
  name: '',
  description: '',
  category: SUGGESTED_CATEGORIES[0],
  imageUrl: '',
  downloadUrl: '',
  status: 'published',
};

export default function AdminAppsTab({ token, onAppsChanged, onUnauthorized, onToast, navigate }) {
  const [apps, setApps] = useState([]);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [statusFilter, setStatusFilter] = useState('all');

  const [view, setView] = useState('list'); // 'list' | 'form'
  const [form, setForm] = useState(EMPTY_APP_FORM);
  const [imagePreviewError, setImagePreviewError] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const loadAll = useCallback(async () => {
    setLoading(true);
    try {
      const list = await fetchAdminApps(token);
      setApps(list);
    } catch (err) {
      if (!onUnauthorized(err)) onToast('error', err.message);
    } finally {
      setLoading(false);
    }
  }, [token, onUnauthorized, onToast]);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const syncAfterChange = async () => {
    await loadAll();
    if (typeof onAppsChanged === 'function') await onAppsChanged();
  };

  const openNewForm = () => {
    setImagePreviewError(false);
    setForm(EMPTY_APP_FORM);
    setView('form');
  };

  const openEditForm = (app) => {
    setImagePreviewError(false);
    setForm({
      id: app.id,
      name: app.name || '',
      description: app.description || '',
      category: app.category || SUGGESTED_CATEGORIES[0],
      imageUrl: app.imageUrl || '',
      downloadUrl: app.downloadUrl || '',
      status: app.status === 'draft' ? 'draft' : 'published',
    });
    setView('form');
  };

  const handleSave = async (e) => {
    e.preventDefault();
    if (form.name.trim().length < 2) {
      onToast('error', 'اسم التطبيق يجب أن يكون حرفين على الأقل.');
      return;
    }
    if (form.description.trim().length < 6) {
      onToast('error', 'وصف التطبيق يجب أن يكون 6 أحرف على الأقل.');
      return;
    }
    if (!form.downloadUrl.trim()) {
      onToast('error', 'يرجى إدخال رابط التحميل.');
      return;
    }

    setSaving(true);
    try {
      const payload = {
        name: form.name.trim(),
        description: form.description.trim(),
        category: form.category.trim() || 'عام',
        imageUrl: form.imageUrl.trim(),
        downloadUrl: form.downloadUrl.trim(),
        status: form.status,
      };
      if (form.id) {
        await updateApp(token, form.id, payload);
        onToast('success', 'تم تحديث بيانات التطبيق بنجاح.');
      } else {
        await createApp(token, payload);
        onToast('success', payload.status === 'published' ? 'تم إضافة التطبيق ونشره بنجاح.' : 'تم حفظ التطبيق كمسودة.');
      }
      await syncAfterChange();
      setView('list');
    } catch (err) {
      if (!onUnauthorized(err)) onToast('error', err.message);
    } finally {
      setSaving(false);
    }
  };

  const confirmDelete = async () => {
    if (!deleteTarget) return;
    setSaving(true);
    try {
      await deleteApp(token, deleteTarget.id);
      setDeleteTarget(null);
      onToast('success', 'تم حذف التطبيق نهائياً.');
      await syncAfterChange();
    } catch (err) {
      setDeleteTarget(null);
      if (!onUnauthorized(err)) onToast('error', err.message);
    } finally {
      setSaving(false);
    }
  };

  if (view === 'form') {
    const trimmedImg = form.imageUrl.trim();
    return (
      <form className="card stack-sm" onSubmit={handleSave}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h2 style={{ margin: 0, fontSize: '1.1rem' }}>
            {form.id ? 'تعديل التطبيق' : 'إضافة تطبيق جديد'}
          </h2>
          <button type="button" className="chip" onClick={() => setView('list')} disabled={saving}>
            رجوع
          </button>
        </div>

        <div>
          <label htmlFor="app-name" className="form-label">اسم التطبيق</label>
          <input
            id="app-name"
            type="text"
            className="input"
            placeholder="مثال: Nexa Learn"
            value={form.name}
            onChange={(e) => setForm((p) => ({ ...p, name: e.target.value }))}
            required
          />
        </div>

        <div>
          <label htmlFor="app-category" className="form-label">التصنيف</label>
          <input
            id="app-category"
            type="text"
            className="input"
            list="app-category-options"
            placeholder="مثال: تطبيقات تعليمية"
            value={form.category}
            onChange={(e) => setForm((p) => ({ ...p, category: e.target.value }))}
          />
          <datalist id="app-category-options">
            {SUGGESTED_CATEGORIES.map((c) => (
              <option key={c} value={c} />
            ))}
          </datalist>
        </div>

        <div>
          <label htmlFor="app-desc" className="form-label">وصف التطبيق</label>
          <textarea
            id="app-desc"
            className="input admin-textarea-sm"
            placeholder="وصف مختصر يظهر في بطاقة التطبيق..."
            value={form.description}
            onChange={(e) => setForm((p) => ({ ...p, description: e.target.value }))}
            required
          />
        </div>

        <div>
          <label htmlFor="app-image-url" className="form-label">رابط الصورة (image_url - اختياري)</label>
          <div className="btn-row" style={{ marginTop: 6, alignItems: 'center' }}>
            <input
              id="app-image-url"
              type="text"
              inputMode="url"
              className="input"
              dir="ltr"
              style={{ flex: 1 }}
              placeholder="https://example.com/app-icon.png"
              value={form.imageUrl}
              onChange={(e) => {
                setImagePreviewError(false);
                setForm((p) => ({ ...p, imageUrl: e.target.value }));
              }}
              disabled={saving}
            />
            {trimmedImg && (
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => {
                  setImagePreviewError(false);
                  setForm((p) => ({ ...p, imageUrl: '' }));
                }}
                disabled={saving}
              >
                إزالة
              </button>
            )}
          </div>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 4 }}>
            أدخل رابطاً مباشراً للصورة يبدأ بـ https:// أو http:// أو /images/.
          </div>
          {trimmedImg && !imagePreviewError && (
            <img
              src={publicAsset(trimmedImg)}
              alt="معاينة صورة التطبيق"
              width="360"
              height="200"
              loading="lazy"
              decoding="async"
              className="admin-preview-img"
              onError={() => setImagePreviewError(true)}
            />
          )}
          {trimmedImg && imagePreviewError && (
            <div className="admin-alert error" style={{ marginTop: 8 }}>
              تعذر تحميل المعاينة من هذا الرابط — تأكد أنه رابط صورة مباشر وصحيح.
            </div>
          )}
        </div>

        <div>
          <label htmlFor="app-download-url" className="form-label">رابط التحميل</label>
          <input
            id="app-download-url"
            type="text"
            inputMode="url"
            className="input"
            dir="ltr"
            placeholder="https://example.com/download"
            value={form.downloadUrl}
            onChange={(e) => setForm((p) => ({ ...p, downloadUrl: e.target.value }))}
            required
          />
          <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 4 }}>
            يجب أن يبدأ الرابط بـ https:// أو http://.
          </div>
        </div>

        <div>
          <span className="form-label">حالة التطبيق</span>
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
            {saving ? 'جارٍ الحفظ...' : form.id ? 'حفظ التعديلات' : form.status === 'published' ? 'نشر التطبيق' : 'حفظ كمسودة'}
          </button>
          <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={() => setView('list')} disabled={saving}>
            إلغاء
          </button>
        </div>
      </form>
    );
  }

  const publishedCount = apps.filter((a) => a.status === 'published').length;
  const draftCount = apps.filter((a) => a.status !== 'published').length;
  const visibleApps =
    statusFilter === 'all'
      ? apps
      : apps.filter((a) => (statusFilter === 'published' ? a.status === 'published' : a.status !== 'published'));

  return (
    <div className="stack">
      <div className="btn-row">
        <button type="button" className="btn btn-gold" style={{ flex: 2 }} onClick={openNewForm}>
          + إضافة تطبيق جديد
        </button>
        <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={loadAll} disabled={loading}>
          {loading ? 'تحديث...' : 'تحديث'}
        </button>
      </div>

      <div className="grid-stats" style={{ gridTemplateColumns: 'repeat(3, minmax(0, 1fr))' }}>
        <div className="card" style={{ textAlign: 'center', padding: 12 }}>
          <div style={{ fontSize: '1.35rem', fontWeight: 800, color: 'var(--cyan)' }}>{apps.length}</div>
          <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)' }}>إجمالي</div>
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
          الكل ({apps.length})
        </button>
        <button type="button" className={`chip ${statusFilter === 'published' ? 'active' : ''}`} onClick={() => setStatusFilter('published')}>
          منشور ({publishedCount})
        </button>
        <button type="button" className={`chip ${statusFilter === 'draft' ? 'active' : ''}`} onClick={() => setStatusFilter('draft')}>
          مسودة ({draftCount})
        </button>
      </div>

      {loading ? (
        <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>جارٍ تحميل التطبيقات...</div>
      ) : visibleApps.length === 0 ? (
        <div className="card" style={{ textAlign: 'center' }}>
          <p style={{ margin: '0 0 12px', color: 'var(--text-muted)' }}>لا توجد تطبيقات مضافة ضمن هذا الفلتر بعد.</p>
          <button type="button" className="btn btn-cyan" onClick={openNewForm}>أضف أول تطبيق الآن</button>
        </div>
      ) : (
        <div className="stack-sm">
          {visibleApps.map((app) => (
            <div key={app.id} className="card admin-article-row">
              {app.imageUrl ? (
                <img
                  src={publicAsset(app.imageUrl)}
                  alt={app.name}
                  width="78"
                  height="78"
                  loading="lazy"
                  decoding="async"
                  className="admin-thumb"
                  onError={(e) => { e.currentTarget.style.display = 'none'; }}
                />
              ) : (
                <div className="admin-thumb admin-thumb-placeholder">صورة</div>
              )}
              <div style={{ flex: 1, minWidth: 0 }}>
                <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginBottom: 4 }}>
                  <span className={`pill ${app.status === 'published' ? 'pill-success' : 'pill-gold'}`}>
                    {app.status === 'published' ? 'منشور' : 'مسودة'}
                  </span>
                  <span className="pill">{app.category || 'عام'}</span>
                </div>
                <div style={{ fontWeight: 800, fontSize: '0.96rem', marginBottom: 2 }}>{app.name}</div>
                <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginBottom: 4 }}>{app.description}</div>
                <div style={{ fontSize: '0.72rem', color: 'var(--cyan)', wordBreak: 'break-all' }} dir="ltr">
                  {app.downloadUrl}
                </div>
                <div className="btn-row" style={{ marginTop: 10 }}>
                  <button type="button" className="chip" onClick={() => openEditForm(app)}>تعديل</button>
                  {app.status === 'published' && (
                    <button type="button" className="chip" onClick={() => navigate('/apps')}>معاينة</button>
                  )}
                  <button type="button" className="chip admin-delete-chip" onClick={() => setDeleteTarget(app)}>حذف</button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {deleteTarget && (
        <div className="modal-backdrop" onClick={() => !saving && setDeleteTarget(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <h2 style={{ marginTop: 0 }}>تأكيد حذف التطبيق</h2>
            <p style={{ color: 'var(--text-muted)' }}>
              هل أنت متأكد من حذف «{deleteTarget.name}»؟ سيتم حذفه نهائياً من قاعدة البيانات.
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
