export const GAME_TEMPLATES = [
  {
    id: 'mcq',
    label: 'اختبار اختيار من متعدد',
    shortLabel: 'اختيار من متعدد',
    description: 'سؤال مع 2 إلى 4 خيارات وإجابة صحيحة وشرح اختياري.',
    defaultCategory: 'ألعاب الذكاء والتركيز',
    defaultSkill: 'معرفة سريعة',
    defaultColor: '#2563EB',
  },
  {
    id: 'true_false',
    label: 'صح أم خطأ',
    shortLabel: 'صح أم خطأ',
    description: 'جمل ومعلومات سريعة يجيب عنها اللاعب بـ صح أو خطأ مع توضيح.',
    defaultCategory: 'ألعاب الذكاء والتركيز',
    defaultSkill: 'دقة معلومات',
    defaultColor: '#059669',
  },
  {
    id: 'riddle',
    label: 'لغز وإجابة',
    shortLabel: 'لغز وإجابة',
    description: 'ألغاز ذكية يكتب اللاعب حلها مع تلميح اختياري وكشف الإجابة.',
    defaultCategory: 'ألعاب الكلمات والألغاز',
    defaultSkill: 'تفكير منطقي',
    defaultColor: '#D97706',
  },
  {
    id: 'word_scramble',
    label: 'ترتيب حروف كلمة',
    shortLabel: 'ترتيب حروف',
    description: 'حروف مبعثرة يرتبها اللاعب لتكوين الكلمة الصحيحة مع تلميح.',
    defaultCategory: 'ألعاب الكلمات والألغاز',
    defaultSkill: 'ثروة لغوية',
    defaultColor: '#F59E0B',
  },
  {
    id: 'memory_match',
    label: 'مطابقة بطاقات ذاكرة',
    shortLabel: 'مطابقة ذاكرة',
    description: 'أزواج بطاقات برموز أو إيموجي أو كلمات قصيرة لتدريب الذاكرة البصرية.',
    defaultCategory: 'ألعاب الذكاء والتركيز',
    defaultSkill: 'ذاكرة بصرية',
    defaultColor: '#0284C7',
  },
  {
    id: 'word_hints',
    label: 'تخمين كلمة من تلميحات',
    shortLabel: 'تخمين من تلميحات',
    description: 'تلميحات متدرجة تساعد اللاعب على اكتشاف الكلمة بأقل عدد من المحاولات.',
    defaultCategory: 'ألعاب الكلمات والألغاز',
    defaultSkill: 'استنتاج وربط',
    defaultColor: '#7C3AED',
  },
];

export const TEMPLATE_BY_ID = Object.fromEntries(GAME_TEMPLATES.map((t) => [t.id, t]));

export const GAME_CATEGORIES = [
  'ألعاب الذكاء والتركيز',
  'ألعاب الكلمات والألغاز',
];

export const GAME_COLORS = [
  '#06B6D4',
  '#2563EB',
  '#0284C7',
  '#4F46E5',
  '#7C3AED',
  '#059669',
  '#F59E0B',
  '#D97706',
  '#EA580C',
  '#DC2626',
];

export const DIFFICULTY_OPTIONS = [
  { id: 'EASY', label: 'سهل' },
  { id: 'MEDIUM', label: 'متوسط' },
  { id: 'HARD', label: 'صعب' },
];

export const BUILTIN_MANAGEABLE_GAMES = [
  {
    id: 'ODD_ONE_OUT',
    title: 'اكتشف المختلف',
    itemType: 'odd_one_out',
    itemLabel: 'جولة (4 عناصر)',
    bundledKey: 'oddOneOut',
    accentColor: '#0EA5E9',
  },
  {
    id: 'WORD_SCRAMBLE',
    title: 'ترتيب الحروف',
    itemType: 'word_scramble',
    itemLabel: 'كلمة',
    bundledKey: 'wordScrambles',
    accentColor: '#F59E0B',
  },
  {
    id: 'RIDDLES',
    title: 'تحدي الألغاز الذكية',
    itemType: 'riddle',
    itemLabel: 'لغز',
    bundledKey: 'riddles',
    accentColor: '#D97706',
  },
  {
    id: 'QUICK_WIT',
    title: 'سرعة البديهة',
    itemType: 'mcq',
    itemLabel: 'سؤال',
    bundledKey: 'quickWit',
    accentColor: '#EA580C',
  },
  {
    id: 'MEMORY_MATCH',
    title: 'مطابقة الذاكرة',
    itemType: 'memory_match',
    itemLabel: 'بطاقة/زوج',
    bundledKey: null,
    bundledCount: 8,
    accentColor: '#0284C7',
  },
];

export const PROCEDURAL_GAMES = [
  { id: 'COLOR_FOCUS', title: 'سرعة الانتباه والألوان', note: 'توليد تلقائي لا ينتهي (4 ألوان بتبديل عشوائي)' },
  { id: 'MENTAL_MATH', title: 'تحدي الحساب السريع', note: 'توليد تلقائي لا ينتهي (مسائل حسابية عشوائية)' },
  { id: 'SEQUENCE_MEMORY', title: 'ذاكرة التسلسل', note: 'توليد تلقائي لا ينتهي (تسلسل مربعات عشوائي)' },
];

export const DEFAULT_MEMORY_CARDS = [
  { id: 'mem_def_1', symbol: '🌟', label: 'نجمة', difficulty: 'EASY' },
  { id: 'mem_def_2', symbol: '📚', label: 'كتب', difficulty: 'EASY' },
  { id: 'mem_def_3', symbol: '🧠', label: 'دماغ', difficulty: 'EASY' },
  { id: 'mem_def_4', symbol: '🚀', label: 'صاروخ', difficulty: 'EASY' },
  { id: 'mem_def_5', symbol: '🔬', label: 'مجهر', difficulty: 'MEDIUM' },
  { id: 'mem_def_6', symbol: '🧭', label: 'بوصلة', difficulty: 'MEDIUM' },
  { id: 'mem_def_7', symbol: '💡', label: 'فكرة', difficulty: 'HARD' },
  { id: 'mem_def_8', symbol: '🎯', label: 'هدف', difficulty: 'HARD' },
];
