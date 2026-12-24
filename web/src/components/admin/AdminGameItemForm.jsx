import React, { useState } from 'react';
import { DIFFICULTY_OPTIONS } from '../../utils/gameTemplates';

function buildInitialPayload(itemType, existing) {
  const p = existing?.payload || existing || {};
  if (itemType === 'mcq') {
    const opts = Array.isArray(p.options) && p.options.length > 0 ? p.options : ['', '', '', ''];
    while (opts.length < 4) opts.push('');
    return {
      question: p.question || '',
      options: opts.slice(0, 4),
      correctIndex: Number.isInteger(Number(p.correctIndex)) ? Number(p.correctIndex) : 0,
      explanation: p.explanation || '',
    };
  }
  if (itemType === 'true_false') {
    return {
      question: p.question || '',
      answer: typeof p.answer === 'boolean' ? p.answer : true,
      explanation: p.explanation || '',
    };
  }
  if (itemType === 'riddle') {
    return {
      question: p.question || '',
      answer: p.answer || '',
      hint: p.hint || '',
      explanation: p.explanation || '',
    };
  }
  if (itemType === 'word_scramble') {
    return {
      word: p.word || '',
      clue: p.clue || '',
      topic: p.topic || '',
    };
  }
  if (itemType === 'memory_match') {
    return {
      symbol: p.symbol || '',
      label: p.label || '',
    };
  }
  if (itemType === 'odd_one_out') {
    const items = Array.isArray(p.items) && p.items.length > 0 ? [...p.items] : ['', '', '', ''];
    while (items.length < 4) items.push('');
    return {
      prompt: p.prompt || 'اختر العنصر المختلف عن المجموعة:',
      items: items.slice(0, 4),
      oddIndex: Number.isInteger(Number(p.oddIndex)) ? Number(p.oddIndex) : 3,
      explanation: p.explanation || '',
    };
  }
  if (itemType === 'word_hints') {
    const hints = Array.isArray(p.hints) && p.hints.length > 0 ? [...p.hints] : ['', ''];
    return {
      word: p.word || '',
      hints,
      explanation: p.explanation || '',
    };
  }
  return {};
}

export default function AdminGameItemForm({ itemType, initialItem, saving, onSave, onCancel }) {
  const [difficulty, setDifficulty] = useState(initialItem?.difficulty || 'EASY');
  const [status, setStatus] = useState(initialItem?.status === 'draft' ? 'draft' : 'published');
  const [payload, setPayload] = useState(() => buildInitialPayload(itemType, initialItem));

  const submit = (e) => {
    e.preventDefault();
    let cleanPayload = payload;
    if (itemType === 'mcq') {
      const trimmed = payload.options.map((o) => o.trim());
      const nonEmpty = [];
      let mappedCorrect = 0;
      trimmed.forEach((opt, i) => {
        if (opt) {
          if (i === payload.correctIndex) mappedCorrect = nonEmpty.length;
          nonEmpty.push(opt);
        }
      });
      cleanPayload = {
        question: payload.question.trim(),
        options: nonEmpty,
        correctIndex: mappedCorrect,
        explanation: payload.explanation.trim(),
      };
    } else if (itemType === 'odd_one_out') {
      cleanPayload = {
        prompt: payload.prompt.trim(),
        items: payload.items.map((x) => x.trim()),
        oddIndex: Number(payload.oddIndex),
        explanation: payload.explanation.trim(),
      };
    } else if (itemType === 'word_hints') {
      cleanPayload = {
        word: payload.word.trim(),
        hints: payload.hints.map((h) => h.trim()).filter(Boolean),
        explanation: payload.explanation.trim(),
      };
    }
    onSave({ difficulty, status, payload: cleanPayload });
  };

  return (
    <form className="card stack-sm" onSubmit={submit}>
      {itemType === 'mcq' && (
        <>
          <div>
            <label htmlFor="gi-q" className="form-label">نص السؤال</label>
            <textarea
              id="gi-q"
              className="input admin-textarea-sm"
              placeholder="اكتب السؤال هنا..."
              value={payload.question}
              onChange={(e) => setPayload((p) => ({ ...p, question: e.target.value }))}
              required
            />
          </div>
          <div className="stack-sm">
            <span className="form-label">الخيارات (اضغط الدائرة لتحديد الإجابة الصحيحة)</span>
            {payload.options.map((opt, i) => (
              <div key={i} className="admin-option-row">
                <button
                  type="button"
                  className={`chip ${payload.correctIndex === i ? 'active' : ''}`}
                  onClick={() => setPayload((p) => ({ ...p, correctIndex: i }))}
                  aria-label={`تحديد الخيار ${i + 1} كإجابة صحيحة`}
                >
                  {payload.correctIndex === i ? '✓ صح' : i + 1}
                </button>
                <input
                  type="text"
                  className="input"
                  style={{ flex: 1 }}
                  placeholder={`خيار ${i + 1}${i >= 2 ? ' (اختياري)' : ''}`}
                  value={opt}
                  onChange={(e) =>
                    setPayload((p) => {
                      const next = [...p.options];
                      next[i] = e.target.value;
                      return { ...p, options: next };
                    })
                  }
                  required={i < 2}
                />
              </div>
            ))}
          </div>
          <div>
            <label htmlFor="gi-exp" className="form-label">شرح مختصر (اختياري)</label>
            <input
              id="gi-exp"
              type="text"
              className="input"
              placeholder="يظهر بعد إجابة اللاعب..."
              value={payload.explanation}
              onChange={(e) => setPayload((p) => ({ ...p, explanation: e.target.value }))}
            />
          </div>
        </>
      )}

      {itemType === 'true_false' && (
        <>
          <div>
            <label htmlFor="tf-q" className="form-label">العبارة أو المعلومة</label>
            <textarea
              id="tf-q"
              className="input admin-textarea-sm"
              placeholder="مثال: تدور الأرض حول الشمس مرة كل 365 يوماً تقريباً."
              value={payload.question}
              onChange={(e) => setPayload((p) => ({ ...p, question: e.target.value }))}
              required
            />
          </div>
          <div>
            <span className="form-label">الإجابة الصحيحة</span>
            <div className="chips">
              <button type="button" className={`chip ${payload.answer === true ? 'active' : ''}`} onClick={() => setPayload((p) => ({ ...p, answer: true }))}>
                صح
              </button>
              <button type="button" className={`chip ${payload.answer === false ? 'active' : ''}`} onClick={() => setPayload((p) => ({ ...p, answer: false }))}>
                خطأ
              </button>
            </div>
          </div>
          <div>
            <label htmlFor="tf-exp" className="form-label">توضيح الإجابة (اختياري)</label>
            <input
              id="tf-exp"
              type="text"
              className="input"
              value={payload.explanation}
              onChange={(e) => setPayload((p) => ({ ...p, explanation: e.target.value }))}
            />
          </div>
        </>
      )}

      {itemType === 'riddle' && (
        <>
          <div>
            <label htmlFor="rid-q" className="form-label">نص اللغز</label>
            <textarea
              id="rid-q"
              className="input admin-textarea-sm"
              placeholder="اكتب اللغز هنا..."
              value={payload.question}
              onChange={(e) => setPayload((p) => ({ ...p, question: e.target.value }))}
              required
            />
          </div>
          <div>
            <label htmlFor="rid-a" className="form-label">الإجابة</label>
            <input
              id="rid-a"
              type="text"
              className="input"
              placeholder="مثال: القلم"
              value={payload.answer}
              onChange={(e) => setPayload((p) => ({ ...p, answer: e.target.value }))}
              required
            />
          </div>
          <div>
            <label htmlFor="rid-h" className="form-label">تلميح (اختياري)</label>
            <input
              id="rid-h"
              type="text"
              className="input"
              placeholder="تلميح يساعد اللاعب..."
              value={payload.hint}
              onChange={(e) => setPayload((p) => ({ ...p, hint: e.target.value }))}
            />
          </div>
          <div>
            <label htmlFor="rid-e" className="form-label">شرح الحل (اختياري)</label>
            <input
              id="rid-e"
              type="text"
              className="input"
              value={payload.explanation}
              onChange={(e) => setPayload((p) => ({ ...p, explanation: e.target.value }))}
            />
          </div>
        </>
      )}

      {itemType === 'word_scramble' && (
        <>
          <div>
            <label htmlFor="ws-word" className="form-label">الكلمة (بدون مسافات)</label>
            <input
              id="ws-word"
              type="text"
              className="input"
              placeholder="مثال: خوارزمية"
              value={payload.word}
              onChange={(e) => setPayload((p) => ({ ...p, word: e.target.value }))}
              required
            />
          </div>
          <div>
            <label htmlFor="ws-clue" className="form-label">التلميح</label>
            <input
              id="ws-clue"
              type="text"
              className="input"
              placeholder="وصف مختصر يوضح معنى الكلمة..."
              value={payload.clue}
              onChange={(e) => setPayload((p) => ({ ...p, clue: e.target.value }))}
              required
            />
          </div>
          <div>
            <label htmlFor="ws-topic" className="form-label">الموضوع (اختياري)</label>
            <input
              id="ws-topic"
              type="text"
              className="input"
              placeholder="مثال: علوم، تاريخ، جغرافيا"
              value={payload.topic}
              onChange={(e) => setPayload((p) => ({ ...p, topic: e.target.value }))}
            />
          </div>
        </>
      )}

      {itemType === 'memory_match' && (
        <>
          <div>
            <label htmlFor="mm-sym" className="form-label">الرمز أو الإيموجي أو الكلمة القصيرة</label>
            <input
              id="mm-sym"
              type="text"
              className="input"
              placeholder="مثال: 🌍 أو قلم"
              value={payload.symbol}
              onChange={(e) => setPayload((p) => ({ ...p, symbol: e.target.value }))}
              required
            />
          </div>
          <div>
            <label htmlFor="mm-lbl" className="form-label">اسم وصفي للبطاقة (لإمكانية الوصول)</label>
            <input
              id="mm-lbl"
              type="text"
              className="input"
              placeholder="مثال: الكرة الأرضية"
              value={payload.label}
              onChange={(e) => setPayload((p) => ({ ...p, label: e.target.value }))}
            />
          </div>
        </>
      )}

      {itemType === 'odd_one_out' && (
        <>
          <div>
            <label htmlFor="ooo-p" className="form-label">صيغة السؤال</label>
            <input
              id="ooo-p"
              type="text"
              className="input"
              value={payload.prompt}
              onChange={(e) => setPayload((p) => ({ ...p, prompt: e.target.value }))}
              required
            />
          </div>
          <div className="stack-sm">
            <span className="form-label">العناصر الأربعة (حدد العنصر المختلف)</span>
            {payload.items.map((item, i) => (
              <div key={i} className="admin-option-row">
                <button
                  type="button"
                  className={`chip ${payload.oddIndex === i ? 'active' : ''}`}
                  onClick={() => setPayload((p) => ({ ...p, oddIndex: i }))}
                >
                  {payload.oddIndex === i ? 'مختلف' : i + 1}
                </button>
                <input
                  type="text"
                  className="input"
                  style={{ flex: 1 }}
                  placeholder={`عنصر ${i + 1}`}
                  value={item}
                  onChange={(e) =>
                    setPayload((p) => {
                      const next = [...p.items];
                      next[i] = e.target.value;
                      return { ...p, items: next };
                    })
                  }
                  required
                />
              </div>
            ))}
          </div>
          <div>
            <label htmlFor="ooo-exp" className="form-label">التفسير المنطقي (اختياري)</label>
            <input
              id="ooo-exp"
              type="text"
              className="input"
              value={payload.explanation}
              onChange={(e) => setPayload((p) => ({ ...p, explanation: e.target.value }))}
            />
          </div>
        </>
      )}

      {itemType === 'word_hints' && (
        <>
          <div>
            <label htmlFor="wh-word" className="form-label">الكلمة المطلوب تخمينها</label>
            <input
              id="wh-word"
              type="text"
              className="input"
              placeholder="مثال: البوصلة"
              value={payload.word}
              onChange={(e) => setPayload((p) => ({ ...p, word: e.target.value }))}
              required
            />
          </div>
          <div className="stack-sm">
            <span className="form-label">التلميحات المتدرجة (من الأصعب للأسهل)</span>
            {payload.hints.map((h, i) => (
              <div key={i} className="admin-option-row">
                <input
                  type="text"
                  className="input"
                  style={{ flex: 1 }}
                  placeholder={`تلميح ${i + 1}`}
                  value={h}
                  onChange={(e) =>
                    setPayload((p) => {
                      const next = [...p.hints];
                      next[i] = e.target.value;
                      return { ...p, hints: next };
                    })
                  }
                  required={i === 0}
                />
                {payload.hints.length > 1 && (
                  <button
                    type="button"
                    className="chip admin-delete-chip"
                    onClick={() =>
                      setPayload((p) => ({ ...p, hints: p.hints.filter((_, idx) => idx !== i) }))
                    }
                  >
                    حذف
                  </button>
                )}
              </div>
            ))}
            {payload.hints.length < 5 && (
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setPayload((p) => ({ ...p, hints: [...p.hints, ''] }))}
              >
                + إضافة تلميح
              </button>
            )}
          </div>
          <div>
            <label htmlFor="wh-exp" className="form-label">معلومة إضافية بعد الحل (اختياري)</label>
            <input
              id="wh-exp"
              type="text"
              className="input"
              value={payload.explanation}
              onChange={(e) => setPayload((p) => ({ ...p, explanation: e.target.value }))}
            />
          </div>
        </>
      )}

      <div>
        <span className="form-label">مستوى الصعوبة</span>
        <div className="chips">
          {DIFFICULTY_OPTIONS.map((d) => (
            <button key={d.id} type="button" className={`chip ${difficulty === d.id ? 'active' : ''}`} onClick={() => setDifficulty(d.id)}>
              {d.label}
            </button>
          ))}
        </div>
      </div>

      <div>
        <span className="form-label">الحالة</span>
        <div className="chips">
          <button type="button" className={`chip ${status === 'published' ? 'active' : ''}`} onClick={() => setStatus('published')}>
            منشور
          </button>
          <button type="button" className={`chip ${status === 'draft' ? 'active' : ''}`} onClick={() => setStatus('draft')}>
            مسودة
          </button>
        </div>
      </div>

      <div className="btn-row" style={{ marginTop: 6 }}>
        <button type="submit" className="btn btn-gold" style={{ flex: 2 }} disabled={saving}>
          {saving ? 'جارٍ الحفظ...' : initialItem ? 'حفظ التعديلات' : 'إضافة العنصر'}
        </button>
        <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={onCancel} disabled={saving}>
          إلغاء
        </button>
      </div>
    </form>
  );
}
