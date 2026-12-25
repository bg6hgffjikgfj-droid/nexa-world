import React, { useCallback, useEffect, useState } from 'react';
import AdminGameItemsView from './AdminGameItemsView';
import { gamesData } from '../../utils/dataHelpers';
import {
  createCustomGame,
  deleteCustomGame,
  fetchAdminGamesData,
  updateCustomGame,
} from '../../utils/gamesApi';
import {
  BUILTIN_MANAGEABLE_GAMES,
  GAME_CATEGORIES,
  GAME_COLORS,
  GAME_TEMPLATES,
  PROCEDURAL_GAMES,
  TEMPLATE_BY_ID,
} from '../../utils/gameTemplates';

const EMPTY_GAME_FORM = {
  id: null,
  template: 'mcq',
  title: '',
  category: GAME_CATEGORIES[0],
  description: '',
  skillTag: 'معرفة سريعة',
  accentColor: '#2563EB',
  imageUrl: '',
  roundSize: 6,
  status: 'published',
};

export default function AdminGamesTab({ token, onGamesChanged, onUnauthorized, onToast, navigate }) {
  const [customGames, setCustomGames] = useState([]);
  const [itemsByGame, setItemsByGame] = useState({});
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  const [view, setView] = useState('overview'); // 'overview' | 'gameForm' | 'items'
  const [gameForm, setGameForm] = useState(EMPTY_GAME_FORM);
  const [imagePreviewError, setImagePreviewError] = useState(false);
  const [activeTarget, setActiveTarget] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const loadAll = useCallback(async () => {
    setLoading(true);
    try {
      const data = await fetchAdminGamesData(token);
      setCustomGames(data.games);
      setItemsByGame(data.itemsByGame);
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
    if (typeof onGamesChanged === 'function') await onGamesChanged();
  };

  const openNewGame = () => {
    setImagePreviewError(false);
    setGameForm(EMPTY_GAME_FORM);
    setView('gameForm');
  };

  const openEditGame = (game) => {
    setImagePreviewError(false);
    setGameForm({
      id: game.id,
      template: game.template,
      title: game.title,
      category: game.category,
      description: game.description,
      skillTag: game.skillTag,
      accentColor: game.accentColor,
      imageUrl: game.imageUrl || '',
      roundSize: game.roundSize || 6,
      status: game.status === 'published' ? 'published' : 'draft',
    });
    setView('gameForm');
  };

  const handleSelectTemplate = (tpl) => {
    setGameForm((prev) => ({
      ...prev,
      template: tpl.id,
      category: tpl.defaultCategory,
      skillTag: tpl.defaultSkill,
      accentColor: tpl.defaultColor,
    }));
  };

  const handleSaveGame = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = { ...gameForm, imageUrl: String(gameForm.imageUrl || '').trim() };
      if (gameForm.id) {
        await updateCustomGame(token, gameForm.id, payload);
        onToast('success', 'تم تحديث إعدادات اللعبة.');
      } else {
        const created = await createCustomGame(token, payload);
        onToast('success', 'تم إنشاء اللعبة بنجاح — أضف لها الأسئلة أو الكلمات الآن!');
        setActiveTarget({
          id: created.id,
          title: created.title,
          itemType: created.template,
          bundledCount: 0,
          isCustom: true,
        });
        await syncAfterChange();
        setView('items');
        setSaving(false);
        return;
      }
      await syncAfterChange();
      setView('overview');
    } catch (err) {
      if (!onUnauthorized(err)) onToast('error', err.message);
    } finally {
      setSaving(false);
    }
  };

  const confirmDeleteGame = async () => {
    if (!deleteTarget) return;
    setSaving(true);
    try {
      await deleteCustomGame(token, deleteTarget.id);
      setDeleteTarget(null);
      onToast('success', 'تم حذف اللعبة مع جميع عناصرها.');
      await syncAfterChange();
    } catch (err) {
      setDeleteTarget(null);
      if (!onUnauthorized(err)) onToast('error', err.message);
    } finally {
      setSaving(false);
    }
  };

  if (view === 'items' && activeTarget) {
    return (
      <AdminGameItemsView
        token={token}
        gameTarget={activeTarget}
        items={itemsByGame[activeTarget.id] || []}
        onChanged={syncAfterChange}
        onUnauthorized={onUnauthorized}
        onToast={onToast}
        onBack={() => {
          setActiveTarget(null);
          setView('overview');
        }}
      />
    );
  }

  if (view === 'gameForm') {
    return (
      <form className="card stack-sm" onSubmit={handleSaveGame}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h2 style={{ margin: 0, fontSize: '1.1rem' }}>
            {gameForm.id ? 'تعديل إعدادات اللعبة' : 'إضافة لعبة جديدة بدون كود'}
          </h2>
          <button type="button" className="chip" onClick={() => setView('overview')}>رجوع</button>
        </div>

        {!gameForm.id && (
          <div>
            <span className="form-label">اختر قالب اللعبة الجاهز</span>
            <div className="admin-template-grid">
              {GAME_TEMPLATES.map((tpl) => (
                <button
                  key={tpl.id}
                  type="button"
                  className={`card card-interactive admin-template-card ${gameForm.template === tpl.id ? 'selected' : ''}`}
                  style={{ borderTop: `3px solid ${tpl.defaultColor}` }}
                  onClick={() => handleSelectTemplate(tpl)}
                >
                  <div style={{ fontWeight: 800, fontSize: '0.92rem' }}>{tpl.label}</div>
                  <div style={{ fontSize: '0.76rem', color: 'var(--text-muted)', marginTop: 4 }}>{tpl.description}</div>
                </button>
              ))}
            </div>
          </div>
        )}

        <div>
          <label htmlFor="cg-title" className="form-label">اسم اللعبة</label>
          <input
            id="cg-title"
            type="text"
            className="input"
            placeholder="مثال: صح أم خطأ في الجغرافيا"
            value={gameForm.title}
            onChange={(e) => setGameForm((p) => ({ ...p, title: e.target.value }))}
            required
          />
        </div>

        <div>
          <label htmlFor="cg-desc" className="form-label">وصف قصير للاعبين</label>
          <textarea
            id="cg-desc"
            className="input admin-textarea-sm"
            placeholder="اشرح فكرة اللعبة في جملة أو جملتين..."
            value={gameForm.description}
            onChange={(e) => setGameForm((p) => ({ ...p, description: e.target.value }))}
            required
          />
        </div>

        <div>
          <label htmlFor="cg-cat" className="form-label">القسم في صفحة الألعاب</label>
          <select
            id="cg-cat"
            className="input"
            value={gameForm.category}
            onChange={(e) => setGameForm((p) => ({ ...p, category: e.target.value }))}
          >
            {GAME_CATEGORIES.map((c) => (
              <option key={c} value={c}>{c}</option>
            ))}
          </select>
        </div>

        <div className="btn-row">
          <div style={{ flex: 2 }}>
            <label htmlFor="cg-skill" className="form-label">وسم المهارة</label>
            <input
              id="cg-skill"
              type="text"
              className="input"
              value={gameForm.skillTag}
              onChange={(e) => setGameForm((p) => ({ ...p, skillTag: e.target.value }))}
            />
          </div>
          <div style={{ flex: 1 }}>
            <label htmlFor="cg-round" className="form-label">عناصر الجولة</label>
            <input
              id="cg-round"
              type="number"
              min="2"
              max="20"
              className="input"
              value={gameForm.roundSize}
              onChange={(e) => setGameForm((p) => ({ ...p, roundSize: Number(e.target.value) || 6 }))}
            />
          </div>
        </div>

        <div>
          <label htmlFor="cg-image-url" className="form-label">رابط صورة اللعبة (اختياري)</label>
          <div className="btn-row" style={{ marginTop: 6, alignItems: 'center' }}>
            <input
              id="cg-image-url"
              type="text"
              inputMode="url"
              className="input"
              dir="ltr"
              style={{ flex: 1 }}
              placeholder="https://example.com/game-cover.jpg"
              value={gameForm.imageUrl}
              onChange={(e) => {
                setImagePreviewError(false);
                setGameForm((p) => ({ ...p, imageUrl: e.target.value }));
              }}
              disabled={saving}
            />
            {gameForm.imageUrl.trim() && (
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => {
                  setImagePreviewError(false);
                  setGameForm((p) => ({ ...p, imageUrl: '' }));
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
          {gameForm.imageUrl.trim() && !imagePreviewError && (
            <img
              src={gameForm.imageUrl.trim()}
              alt="معاينة صورة اللعبة"
              width="360"
              height="200"
              loading="lazy"
              decoding="async"
              className="admin-preview-img"
              onError={() => setImagePreviewError(true)}
            />
          )}
          {gameForm.imageUrl.trim() && imagePreviewError && (
            <div className="admin-alert error" style={{ marginTop: 8 }}>
              تعذر تحميل المعاينة من هذا الرابط — تأكد أنه رابط صورة مباشر وصحيح.
            </div>
          )}
        </div>

        <div>
          <span className="form-label">اللون المميز للبطاقة</span>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
            {GAME_COLORS.map((hex) => (
              <button
                key={hex}
                type="button"
                aria-label={`لون ${hex}`}
                onClick={() => setGameForm((p) => ({ ...p, accentColor: hex }))}
                style={{
                  width: 36,
                  height: 36,
                  borderRadius: '50%',
                  background: hex,
                  border: gameForm.accentColor === hex ? '3px solid var(--text)' : '2px solid transparent',
                }}
              />
            ))}
          </div>
        </div>

        <div>
          <span className="form-label">الحالة</span>
          <div className="chips">
            <button type="button" className={`chip ${gameForm.status === 'published' ? 'active' : ''}`} onClick={() => setGameForm((p) => ({ ...p, status: 'published' }))}>
              منشورة (تظهر للاعبين)
            </button>
            <button type="button" className={`chip ${gameForm.status === 'draft' ? 'active' : ''}`} onClick={() => setGameForm((p) => ({ ...p, status: 'draft' }))}>
              مسودة (لك فقط)
            </button>
          </div>
        </div>

        <div className="btn-row">
          <button type="submit" className="btn btn-gold" style={{ flex: 2 }} disabled={saving}>
            {saving ? 'جارٍ الحفظ...' : gameForm.id ? 'حفظ التعديلات' : 'إنشاء اللعبة والمتابعة للمحتوى'}
          </button>
          <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={() => setView('overview')} disabled={saving}>
            إلغاء
          </button>
        </div>
      </form>
    );
  }

  return (
    <div className="stack">
      <div className="btn-row">
        <button type="button" className="btn btn-gold" style={{ flex: 2 }} onClick={openNewGame}>
          + إضافة لعبة جديدة
        </button>
        <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={loadAll} disabled={loading}>
          {loading ? 'تحديث...' : 'تحديث'}
        </button>
      </div>

      {/* Section 1: Built-in manageable games */}
      <div className="stack-sm">
        <h2 style={{ margin: 0, fontSize: '1.08rem' }}>توسيع محتوى الألعاب الحالية</h2>
        {BUILTIN_MANAGEABLE_GAMES.map((g) => {
          const bundledCount = g.bundledKey ? (gamesData[g.bundledKey] || []).length : (g.bundledCount || 0);
          const remoteCount = (itemsByGame[g.id] || []).length;
          return (
            <div key={g.id} className="card" style={{ borderRight: `4px solid ${g.accentColor}`, padding: 12 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                <div>
                  <div style={{ fontWeight: 800 }}>{g.title}</div>
                  <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>
                    {g.itemLabel} • مدمج: {bundledCount} • مضاف D1: {remoteCount} • الإجمالي: {bundledCount + remoteCount}
                  </div>
                </div>
                <button
                  type="button"
                  className="btn btn-cyan"
                  onClick={() => {
                    setActiveTarget({
                      id: g.id,
                      title: g.title,
                      itemType: g.itemType,
                      bundledCount,
                      isCustom: false,
                    });
                    setView('items');
                  }}
                >
                  إدارة المحتوى
                </button>
              </div>
            </div>
          );
        })}
      </div>

      {/* Section 2: Custom template games */}
      <div className="stack-sm">
        <h2 style={{ margin: 0, fontSize: '1.08rem' }}>الألعاب الجديدة المضافة من اللوحة ({customGames.length})</h2>
        {customGames.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
            لم تُضف ألعاب جديدة بعد. اضغط «+ إضافة لعبة جديدة» واختر أحد القوالب الـ 6 الجاهزة.
          </div>
        ) : (
          customGames.map((g) => {
            const tpl = TEMPLATE_BY_ID[g.template];
            const itemCount = (itemsByGame[g.id] || []).length;
            return (
              <div key={g.id} className="card stack-sm" style={{ borderRight: `4px solid ${g.accentColor}`, padding: 12 }}>
                <div style={{ display: 'flex', gap: 10, alignItems: 'flex-start' }}>
                  {g.imageUrl && (
                    <img
                      src={g.imageUrl}
                      alt={g.title}
                      width="78"
                      height="78"
                      loading="lazy"
                      decoding="async"
                      className="admin-thumb"
                      onError={(e) => { e.currentTarget.style.display = 'none'; }}
                    />
                  )}
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginBottom: 4 }}>
                      <span className={`pill ${g.status === 'published' ? 'pill-success' : 'pill-gold'}`}>
                        {g.status === 'published' ? 'منشورة' : 'مسودة'}
                      </span>
                      <span className="pill">{tpl?.shortLabel || g.template}</span>
                      <span className="pill pill-muted">{itemCount} عنصر</span>
                    </div>
                    <div style={{ fontWeight: 800, fontSize: '1rem' }}>{g.title}</div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{g.description}</div>
                  </div>
                </div>
                <div className="btn-row">
                  <button
                    type="button"
                    className="chip active"
                    onClick={() => {
                      setActiveTarget({
                        id: g.id,
                        title: g.title,
                        itemType: g.template,
                        bundledCount: 0,
                        isCustom: true,
                      });
                      setView('items');
                    }}
                  >
                    المحتوى ({itemCount})
                  </button>
                  <button type="button" className="chip" onClick={() => openEditGame(g)}>الإعدادات</button>
                  {g.status === 'published' && (
                    <button type="button" className="chip" onClick={() => navigate(`/game/${g.id}`)}>تجربة</button>
                  )}
                  <button type="button" className="chip admin-delete-chip" onClick={() => setDeleteTarget(g)}>حذف</button>
                </div>
              </div>
            );
          })
        )}
      </div>

      {/* Section 3: Infinite procedural games note */}
      <div className="card stack-sm" style={{ background: 'var(--surface-variant)', boxShadow: 'none' }}>
        <div style={{ fontWeight: 800, fontSize: '0.94rem' }}>ألعاب ذات محتوى تلقائي لا ينتهي</div>
        {PROCEDURAL_GAMES.map((pg) => (
          <div key={pg.id} style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            • <strong>{pg.title}:</strong> {pg.note}
          </div>
        ))}
      </div>

      {deleteTarget && (
        <div className="modal-backdrop" onClick={() => !saving && setDeleteTarget(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <h2 style={{ marginTop: 0 }}>تأكيد حذف اللعبة</h2>
            <p style={{ color: 'var(--text-muted)' }}>
              هل أنت متأكد من حذف لعبة «{deleteTarget.title}»؟ سيتم حذف جميع الأسئلة/العناصر التابعة لها نهائياً.
            </p>
            <div className="btn-row">
              <button type="button" className="btn btn-danger" style={{ flex: 1 }} onClick={confirmDeleteGame} disabled={saving}>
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
