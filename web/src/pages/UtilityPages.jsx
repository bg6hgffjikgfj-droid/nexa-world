import React, { useMemo, useState } from 'react';
import { IconBack, IconBookmark } from '../components/Icons';
import { allQuizzes, sectionsAndFacts } from '../utils/dataHelpers';

export function FactsLibraryPage({ state, onToggleBookmark, goBack }) {
  const [onlySaved, setOnlySaved] = useState(false);
  const facts = useMemo(() => {
    return onlySaved
      ? sectionsAndFacts.facts.filter((f) => state.bookmarkedFactIds.includes(f.id))
      : sectionsAndFacts.facts;
  }, [onlySaved, state.bookmarkedFactIds]);

  return (
    <div className="stack">
      <div className="sub-bar">
        <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        <h1>مكتبة الحقائق التعليمية</h1>
      </div>
      <div className="chips">
        <button type="button" className={`chip ${!onlySaved ? 'active' : ''}`} onClick={() => setOnlySaved(false)}>
          الكل ({sectionsAndFacts.facts.length})
        </button>
        <button type="button" className={`chip ${onlySaved ? 'active' : ''}`} onClick={() => setOnlySaved(true)}>
          المحفوظة ({state.bookmarkedFactIds.length})
        </button>
      </div>
      {facts.length === 0 ? (
        <div className="card" style={{ textAlign: 'center' }}>
          <p style={{ color: 'var(--text-muted)' }}>لا توجد حقائق محفوظة بعد. اضغط على أيقونة الحفظ بجانب أي معلومة.</p>
        </div>
      ) : (
        <div className="grid-auto">
          {facts.map((fact) => {
            const saved = state.bookmarkedFactIds.includes(fact.id);
            return (
              <div key={fact.id} className="card">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                  <span className="pill">{fact.category}</span>
                  <button
                    type="button"
                    className="icon-btn"
                    onClick={() => onToggleBookmark(fact.id)}
                    aria-label={saved ? 'إزالة من المحفوظات' : 'حفظ الحقيقة'}
                    style={{ color: saved ? 'var(--gold-accent)' : 'var(--text-muted)' }}
                  >
                    <IconBookmark filled={saved} />
                  </button>
                </div>
                <h3 style={{ margin: '6px 0 4px' }}>{fact.title}</h3>
                <p style={{ margin: 0, fontSize: '0.9rem', color: 'var(--text-muted)' }}>{fact.body}</p>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}

export function SearchPage({
  allArticles = [],
  allGames = [],
  articlesLoading = false,
  gamesLoading = false,
  navigate,
  onSectionClick,
  goBack,
}) {
  const [query, setQuery] = useState('');
  const q = query.trim().toLowerCase();

  const matchingSections = q
    ? sectionsAndFacts.sections.filter((s) => s.title.toLowerCase().includes(q) || s.subtitle.toLowerCase().includes(q))
    : [];
  const matchingQuizzes = q
    ? allQuizzes.filter((z) => z.title.toLowerCase().includes(q) || z.description.toLowerCase().includes(q))
    : [];
  const matchingGames = q
    ? allGames.filter((g) => g.title.toLowerCase().includes(q) || g.description.toLowerCase().includes(q))
    : [];
  const matchingArticles = q
    ? allArticles.filter(
        (a) => a.title.toLowerCase().includes(q) || a.summary.toLowerCase().includes(q) || a.category.toLowerCase().includes(q)
      )
    : [];
  const matchingFacts = q
    ? sectionsAndFacts.facts.filter((f) => f.title.toLowerCase().includes(q) || f.body.toLowerCase().includes(q))
    : [];

  const total =
    matchingSections.length + matchingQuizzes.length + matchingGames.length + matchingArticles.length + matchingFacts.length;

  return (
    <div className="stack">
      <div className="sub-bar">
        <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        <h1>البحث في Nexa World</h1>
      </div>
      <input
        type="search"
        className="input"
        placeholder="ابحث عن: علوم، ذكاء، تاريخ، ذاكرة، إنجليزية..."
        value={query}
        onChange={(e) => setQuery(e.target.value)}
        autoFocus
      />
      {!q && (
        <div className="card" style={{ color: 'var(--text-muted)' }}>
          {articlesLoading || gamesLoading
            ? 'جارٍ تحديث قائمة المقالات والألعاب للبحث...'
            : `اكتب كلمة للبحث في جميع الأقسام، الاختبارات، الألعاب (${allGames.length})، المقالات (${allArticles.length} مقالاً)، والحقائق التعليمية.`}
        </div>
      )}
      {q && total === 0 && (
        <div className="card" style={{ textAlign: 'center' }}>
          <h3>لا توجد نتائج مطابقة</h3>
          <p style={{ color: 'var(--text-muted)' }}>جرّب كلمة مختلفة مثل: العلوم، التاريخ، الذاكرة، اللغة العربية.</p>
        </div>
      )}
      {matchingSections.length > 0 && (
        <section>
          <h3>الأقسام ({matchingSections.length})</h3>
          <div className="grid-auto">
            {matchingSections.map((s) => (
              <button key={s.id} type="button" className="card card-interactive" onClick={() => onSectionClick(s)}>
                <strong>{s.title}</strong>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>{s.subtitle}</div>
              </button>
            ))}
          </div>
        </section>
      )}
      {matchingArticles.length > 0 && (
        <section>
          <h3>المقالات ({matchingArticles.length})</h3>
          <div className="grid-auto">
            {matchingArticles.map((a) => (
              <button key={a.id} type="button" className="card card-interactive" onClick={() => navigate(`/article/${a.id}`)}>
                <span className="pill">{a.category}</span>
                <div style={{ fontWeight: 800, marginTop: 4 }}>{a.title}</div>
              </button>
            ))}
          </div>
        </section>
      )}
      {matchingQuizzes.length > 0 && (
        <section>
          <h3>الاختبارات ({matchingQuizzes.length})</h3>
          <div className="grid-auto">
            {matchingQuizzes.map((z) => (
              <button key={z.id} type="button" className="card card-interactive" onClick={() => navigate(`/quiz/${z.id}`)}>
                <strong>{z.title}</strong>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>{z.questions.length} أسئلة</div>
              </button>
            ))}
          </div>
        </section>
      )}
      {matchingGames.length > 0 && (
        <section>
          <h3>الألعاب ({matchingGames.length})</h3>
          <div className="grid-auto">
            {matchingGames.map((g) => (
              <button key={g.id} type="button" className="card card-interactive" onClick={() => navigate(`/game/${g.type}`)}>
                <strong>{g.title}</strong>
                <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>{g.skillTag}</div>
              </button>
            ))}
          </div>
        </section>
      )}
      {matchingFacts.length > 0 && (
        <section>
          <h3>الحقائق ({matchingFacts.length})</h3>
          <div className="grid-auto">
            {matchingFacts.map((f) => (
              <div key={f.id} className="card">
                <span className="pill">{f.category}</span>
                <div style={{ fontWeight: 800, marginTop: 4 }}>{f.title}</div>
                <p style={{ margin: '4px 0 0', fontSize: '0.85rem', color: 'var(--text-muted)' }}>{f.body}</p>
              </div>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}

export function SettingsPage({ state, onToggleDark, onFontSize, onAutoExplain, onReset, goBack }) {
  const [confirm, setConfirm] = useState(false);

  return (
    <div className="stack">
      <div className="sub-bar">
        <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        <h1>التفضيلات المحلية</h1>
      </div>

      <div className="card stack-sm">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <strong>الوضع الليلي</strong>
            <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>مريح للقراءة ليلاً ويُحفظ محلياً</div>
          </div>
          <button type="button" className={`chip ${state.isDarkMode ? 'active' : ''}`} onClick={onToggleDark}>
            {state.isDarkMode ? 'مفعّل' : 'مغلق'}
          </button>
        </div>

        <div>
          <strong>حجم الخط</strong>
          <div className="chips" style={{ marginTop: 8 }}>
            {[
              { id: 'NORMAL', label: 'عادي' },
              { id: 'LARGE', label: 'كبير' },
              { id: 'XLARGE', label: 'كبير جداً' },
            ].map((opt) => (
              <button
                key={opt.id}
                type="button"
                className={`chip ${state.fontSize === opt.id ? 'active' : ''}`}
                onClick={() => onFontSize(opt.id)}
              >
                {opt.label}
              </button>
            ))}
          </div>
        </div>

        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: 8 }}>
          <div>
            <strong>إظهار الشرح تلقائياً بعد الإجابة</strong>
            <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>يظهر داخل جميع الاختبارات</div>
          </div>
          <button type="button" className={`chip ${state.autoExplanation ? 'active' : ''}`} onClick={onAutoExplain}>
            {state.autoExplanation ? 'مفعّل' : 'مغلق'}
          </button>
        </div>
      </div>

      <div className="card">
        <strong>إعادة ضبط البيانات المحلية</strong>
        <p style={{ color: 'var(--text-muted)', fontSize: '0.86rem' }}>
          يمسح النقاط والمستوى والشارات وأفضل النتائج والحقائق المحفوظة من متصفحك فقط.
        </p>
        <button type="button" className="btn btn-danger" onClick={() => setConfirm(true)}>
          مسح التقدم المحلي
        </button>
      </div>

      {confirm && (
        <div className="modal-backdrop" onClick={() => setConfirm(false)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <h2 style={{ marginTop: 0 }}>تأكيد إعادة الضبط</h2>
            <p style={{ color: 'var(--text-muted)' }}>سيتم حذف جميع بياناتك المحفوظة في localStorage نهائياً.</p>
            <div className="btn-row">
              <button type="button" className="btn btn-danger" style={{ flex: 1 }} onClick={() => { onReset(); setConfirm(false); }}>
                تأكيد المسح
              </button>
              <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={() => setConfirm(false)}>
                إلغاء
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

const INFO_CONTENT = {
  about: {
    title: 'من نحن',
    sections: [
      ['عن Nexa World', 'منصة عربية تعليمية تفاعلية تعمل بسرعة على الهواتف والكمبيوتر وداخل Telegram Mini App، تجمع الاختبارات والألعاب والمقالات والحقائق في تجربة RTL بسيطة.'],
      ['المحتوى المتاح فعلياً', '7 تصنيفات مقالات مكتملة (43 مقالاً)، 6 اختبارات سريعة، تحدي يومي، 6 تصنيفات مستقلة مفعّلة (20 سؤالاً لكل تصنيف)، 8 ألعاب ذهنية، ونظام XP ومستويات و9 شارات.'],
      ['الخصوصية والعمل المحلي', 'لا يعتمد الموقع على تسجيل دخول أو خادم خارجي لحفظ تقدمك؛ تُحفظ جميع الإنجازات والنتائج في متصفحك (localStorage) فقط.'],
    ],
  },
  privacy: {
    title: 'سياسة الخصوصية',
    sections: [
      ['لا بيانات شخصية', 'لا يطلب Nexa World اسماً أو بريداً إلكترونياً أو كلمة مرور أو تسجيلاً للدخول.'],
      ['التخزين المحلي', 'تُحفظ الإعدادات والنقاط وأفضل النتائج والحقائق المحفوظة داخل localStorage على جهازك فقط.'],
      ['الإعلانات المستقبلية', 'مساحات AdSlot مهيأة كحاويات فارغة بأبعاد ثابتة دون أي كود إعلاني مضاف مسبقاً. عند تركيب شبكة HilltopAds أو غيرها من قِبل مالك الموقع يجب تحديث هذه السياسة وفق إعداداتها.'],
    ],
  },
  terms: {
    title: 'شروط الاستخدام',
    sections: [
      ['الاستخدام التعليمي', 'جميع الاختبارات والألعاب والمقالات متاحة للاستخدام التعليمي والثقافي الشخصي.'],
      ['دقة المعلومات', 'نحرص على وضوح الشروحات التعليمية ولا يُعد المحتوى بديلاً عن الاستشارات الطبية أو القانونية أو المهنية.'],
      ['التحديثات', 'قد تُضاف تصنيفات أو مزايا جديدة مستقبلاً مع الحفاظ على وضوح الاستخدام.'],
    ],
  },
  cookies: {
    title: 'سياسة ملفات الارتباط والتخزين المحلي',
    sections: [
      ['التخزين المستخدم فعلياً', 'يستخدم الموقع تخزين المتصفح المحلي (localStorage) لحفظ الوضع الليلي، حجم الخط، أفضل النتائج، نقاط XP، السلسلة اليومية، والشارات فقط.'],
      ['عدم وجود متتبعات مفعلة الآن', 'لا توجد أكواد تتبع إعلانية نشطة في النسخة الحالية. وفي حال تركيب أكواد HilltopAds من قِبل ناشر الموقع قد تستخدم الشبكة ملفات ارتباط وفق سياستها الخاصة.'],
      ['التحكم والحذف', 'يمكنك حذف بيانات التخزين المحلي في أي وقت من صفحة «التفضيلات المحلية» أو عبر إعدادات متصفحك.'],
    ],
  },
  contact: {
    title: 'اتصل بنا',
    sections: [
      ['شفافية بدون نماذج وهمية', 'لأن هذا الإصدار ثابت (Static) ولا يرتبط بخادم استقبال رسائل، لم نُضف نموذج إرسال وهمياً أو بريداً إلكترونياً مخترعاً.'],
      ['كيف يتم التواصل عند النشر؟', 'يمكن لناشر الموقع إضافة رابط قناة الدعم الرسمية أو بوت تلغرام الخاص به في هذه الصفحة أو عبر متغير البيئة قبل الإطلاق العام.'],
    ],
  },
};

export function InfoPage({ type, goBack }) {
  const data = INFO_CONTENT[type] || INFO_CONTENT.about;
  return (
    <div className="stack">
      <div className="sub-bar">
        <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        <h1>{data.title}</h1>
      </div>
      <div className="navy-card">
        <h2 style={{ margin: '0 0 4px' }}>{data.title}</h2>
        <p style={{ margin: 0, color: 'rgba(241,245,249,0.82)' }}>عالم المعرفة والتحديات التعليمية</p>
      </div>
      {data.sections.map(([heading, body]) => (
        <section key={heading} className="card">
          <h2 style={{ margin: '0 0 6px', fontSize: '1.08rem' }}>{heading}</h2>
          <p style={{ margin: 0, color: 'var(--text-muted)' }}>{body}</p>
        </section>
      ))}
    </div>
  );
}
