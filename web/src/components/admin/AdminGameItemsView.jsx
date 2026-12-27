import React, { useState } from 'react';
import AdminGameItemForm from './AdminGameItemForm';
import { createGameItem, deleteGameItem, updateGameItem } from '../../utils/gamesApi';

const DIFF_LABELS = { EASY: 'سهل', MEDIUM: 'متوسط', HARD: 'صعب' };

function summarizeItem(item) {
  if (item.itemType === 'mcq') return { title: item.question, sub: `${(item.options || []).length} خيارات • الإجابة: ${(item.options || [])[item.correctIndex] || ''}` };
  if (item.itemType === 'true_false') return { title: item.question, sub: `الإجابة: ${item.answer ? 'صح' : 'خطأ'}` };
  if (item.itemType === 'riddle') return { title: item.question, sub: `الحل: ${item.answer}` };
  if (item.itemType === 'word_scramble') return { title: item.word, sub: item.clue };
  if (item.itemType === 'memory_match') return { title: item.symbol, sub: item.label || 'بطاقة ذاكرة' };
  if (item.itemType === 'odd_one_out') return { title: item.prompt, sub: `المختلف: ${(item.items || [])[item.oddIndex] || ''}` };
  if (item.itemType === 'word_hints') return { title: item.word, sub: `${(item.hints || []).length} تلميحات` };
  return { title: item.id, sub: '' };
}

export default function AdminGameItemsView({
  token,
  gameTarget, // { id, title, itemType, bundledCount, isCustom }
  items = [],
  onChanged,
  onUnauthorized,
  onToast,
  onBack,
}) {
  const [mode, setMode] = useState('list'); // 'list' | 'form'
  const [editing, setEditing] = useState(null);
  const [saving, setSaving] = useState(false);
  const [diffFilter, setDiffFilter] = useState('ALL');
  const [deleteTarget, setDeleteTarget] = useState(null);

  const filtered = diffFilter === 'ALL' ? items : items.filter((i) => i.difficulty === diffFilter);

  const handleSave = async ({ difficulty, status, payload }) => {
    setSaving(true);
    try {
      if (editing) {
        await updateGameItem(token, editing.id, { difficulty, status, payload });
        onToast('success', 'تم تحديث العنصر بنجاح.');
      } else {
        await createGameItem(token, { gameId: gameTarget.id, difficulty, status, payload });
        onToast('success', 'تمت إضافة العنصر الجديد إلى اللعبة.');
      }
      setEditing(null);
      setMode('list');
      await onChanged();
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
      await deleteGameItem(token, deleteTarget.id);
      setDeleteTarget(null);
      onToast('success', 'تم حذف العنصر.');
      await onChanged();
    } catch (err) {
      setDeleteTarget(null);
      if (!onUnauthorized(err)) onToast('error', err.message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="stack-sm">
      <div className="card" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 8 }}>
        <div>
          <div style={{ fontWeight: 800, fontSize: '1.05rem' }}>{gameTarget.title}</div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            {gameTarget.isCustom
              ? `لعبة مخصصة • ${items.length} عنصر في Firestore`
              : `مدمج: ${gameTarget.bundledCount || 0} • مضاف في Firestore: ${items.length}`}
          </div>
        </div>
        <button type="button" className="chip" onClick={mode === 'form' ? () => { setMode('list'); setEditing(null); } : onBack}>
          {mode === 'form' ? 'العودة للقائمة' : 'كل الألعاب'}
        </button>
      </div>

      {mode === 'form' ? (
        <AdminGameItemForm
          itemType={gameTarget.itemType}
          initialItem={editing}
          saving={saving}
          onSave={handleSave}
          onCancel={() => {
            setEditing(null);
            setMode('list');
          }}
        />
      ) : (
        <>
          <button type="button" className="btn btn-gold btn-block" onClick={() => { setEditing(null); setMode('form'); }}>
            + إضافة عنصر جديد
          </button>

          <div className="chips">
            {['ALL', 'EASY', 'MEDIUM', 'HARD'].map((lvl) => (
              <button key={lvl} type="button" className={`chip ${diffFilter === lvl ? 'active' : ''}`} onClick={() => setDiffFilter(lvl)}>
                {lvl === 'ALL' ? `الكل (${items.length})` : DIFF_LABELS[lvl]}
              </button>
            ))}
          </div>

          {!gameTarget.isCustom && (
            <p style={{ margin: 0, fontSize: '0.78rem', color: 'var(--text-muted)' }}>
              المحتوى المدمج ({gameTarget.bundledCount}) يبقى محفوظاً وتظهر العناصر المضافة هنا معه تلقائياً دون تكرار حتى تنتهي المجموعة كاملة.
            </p>
          )}

          {filtered.length === 0 ? (
            <div className="card" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>
              لا توجد عناصر مضافة في Firestore لهذا الفلتر بعد.
            </div>
          ) : (
            <div className="stack-sm">
              {filtered.map((item) => {
                const { title, sub } = summarizeItem(item);
                return (
                  <div key={item.id} className="card stack-sm" style={{ padding: 12 }}>
                    <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap' }}>
                      <span className={`pill ${item.status === 'published' ? 'pill-success' : 'pill-gold'}`}>
                        {item.status === 'published' ? 'منشور' : 'مسودة'}
                      </span>
                      <span className="pill">{DIFF_LABELS[item.difficulty] || item.difficulty}</span>
                    </div>
                    <div style={{ fontWeight: 800, fontSize: '0.96rem' }}>{title}</div>
                    {sub && <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{sub}</div>}
                    <div className="btn-row">
                      <button type="button" className="chip" onClick={() => { setEditing(item); setMode('form'); }}>تعديل</button>
                      <button type="button" className="chip admin-delete-chip" onClick={() => setDeleteTarget(item)}>حذف</button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </>
      )}

      {deleteTarget && (
        <div className="modal-backdrop" onClick={() => !saving && setDeleteTarget(null)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <h2 style={{ marginTop: 0 }}>حذف العنصر؟</h2>
            <p style={{ color: 'var(--text-muted)' }}>سيتم حذف هذا العنصر نهائياً من قاعدة البيانات.</p>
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
