import React, { useCallback, useEffect, useState } from 'react';
import {
  IconArticle,
  IconDownload,
  IconGame,
  IconHome,
  IconMenu,
  IconMoon,
  IconQuiz,
  IconSearch,
  IconSun,
  IconTrophy,
} from './components/Icons';
import HomePage from './pages/HomePage';
import QuizzesPage from './pages/QuizzesPage';
import QuizRunnerPage from './pages/QuizRunnerPage';
import GamesPage from './pages/GamesPage';
import GamePlayerPage from './pages/GamePlayerPage';
import ChallengesPage from './pages/ChallengesPage';
import ArticlesPage from './pages/ArticlesPage';
import ArticleReaderPage from './pages/ArticleReaderPage';
import AchievementsPage from './pages/AchievementsPage';
import AdminPage from './pages/AdminPage';
import { FactsLibraryPage, InfoPage, SearchPage, SettingsPage } from './pages/UtilityPages';
import { fetchPublishedArticles } from './utils/api';
import { fetchPublicGamesData } from './utils/gamesApi';
import { gamesData, mergeArticles } from './utils/dataHelpers';
import { applyGameCompletion, applyQuizCompletion, applySeenGameItems, loadState, resetState, saveState } from './utils/storage';

const MAIN_TABS = [
  { path: '/', label: 'الرئيسية', Icon: IconHome },
  { path: '/quizzes', label: 'الاختبارات', Icon: IconQuiz },
  { path: '/games', label: 'الألعاب', Icon: IconGame },
  { path: '/challenges', label: 'التحديات', Icon: IconTrophy },
  { path: '/articles', label: 'المقالات', Icon: IconArticle },
];

const INFO_ROUTES = ['/about', '/privacy', '/terms', '/cookies', '/contact'];

const FONT_SCALES = {
  NORMAL: 1,
  LARGE: 1.12,
  XLARGE: 1.24,
};

function getCurrentPath() {
  return window.location.pathname || '/';
}

export default function App() {
  const [state, setState] = useState(() => loadState());
  const [path, setPath] = useState(getCurrentPath);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [gamesFilter, setGamesFilter] = useState('الكل');
  const [installPrompt, setInstallPrompt] = useState(null);
  const [remoteArticles, setRemoteArticles] = useState([]);
  const [remoteGames, setRemoteGames] = useState([]);
  const [remoteGameItems, setRemoteGameItems] = useState({});

  const refreshRemoteArticles = useCallback(async () => {
    const list = await fetchPublishedArticles();
    setRemoteArticles(list);
  }, []);

  const refreshRemoteGames = useCallback(async () => {
    const data = await fetchPublicGamesData();
    setRemoteGames(data.games);
    setRemoteGameItems(data.itemsByGame);
  }, []);

  useEffect(() => {
    refreshRemoteArticles();
    refreshRemoteGames();
  }, [refreshRemoteArticles, refreshRemoteGames]);

  const allArticles = mergeArticles(remoteArticles);
  const allGames = [...gamesData.gameItems, ...remoteGames];

  useEffect(() => {
    saveState(state);
    document.documentElement.setAttribute('data-theme', state.isDarkMode ? 'dark' : 'light');
    document.documentElement.style.setProperty('--font-scale', String(FONT_SCALES[state.fontSize] || 1));
  }, [state]);

  useEffect(() => {
    const onPop = () => setPath(getCurrentPath());
    window.addEventListener('popstate', onPop);
    return () => window.removeEventListener('popstate', onPop);
  }, []);

  useEffect(() => {
    const onBeforeInstall = (e) => {
      e.preventDefault();
      setInstallPrompt(e);
    };
    const onInstalled = () => setInstallPrompt(null);
    window.addEventListener('beforeinstallprompt', onBeforeInstall);
    window.addEventListener('appinstalled', onInstalled);
    return () => {
      window.removeEventListener('beforeinstallprompt', onBeforeInstall);
      window.removeEventListener('appinstalled', onInstalled);
    };
  }, []);

  const navigate = useCallback((nextPath) => {
    const clean = nextPath || '/';
    if (window.location.pathname !== clean) {
      window.history.pushState({}, '', clean);
    }
    setPath(clean);
    setDrawerOpen(false);
    window.scrollTo({ top: 0, behavior: 'auto' });
  }, []);

  const goBack = useCallback(() => {
    if (window.history.length > 1) {
      window.history.back();
    } else {
      navigate('/');
    }
  }, [navigate]);

  const handleInstall = async () => {
    if (!installPrompt) return;
    installPrompt.prompt();
    try {
      await installPrompt.userChoice;
    } finally {
      setInstallPrompt(null);
    }
  };

  const handleSectionClick = useCallback(
    (section) => {
      if (section.actionType === 'OPEN_QUIZ' && section.targetQuizId) {
        navigate(`/quiz/${section.targetQuizId}`);
      } else if (section.actionType === 'OPEN_GAMES_BRAIN') {
        setGamesFilter('ألعاب الذكاء والتركيز');
        navigate('/games');
      } else if (section.actionType === 'OPEN_GAMES_WORDS') {
        setGamesFilter('ألعاب الكلمات والألغاز');
        navigate('/games');
      } else if (section.actionType === 'OPEN_DAILY') {
        navigate('/quiz/daily');
      } else if (section.actionType === 'OPEN_FACTS') {
        navigate('/facts');
      }
    },
    [navigate]
  );

  const handleQuizCompleted = useCallback((payload) => {
    let receipt = null;
    setState((prev) => {
      const out = applyQuizCompletion(prev, payload);
      receipt = out.receipt;
      return out.nextState;
    });
    return receipt;
  }, []);

  const handleGameCompleted = useCallback((payload) => {
    let receipt = null;
    setState((prev) => {
      const out = applyGameCompletion(prev, payload);
      receipt = out.receipt;
      return out.nextState;
    });
    return receipt;
  }, []);

  const handleMarkGameItemsSeen = useCallback((gameKey, nextSeenIds) => {
    setState((prev) => applySeenGameItems(prev, gameKey, nextSeenIds));
  }, []);

  const toggleFactBookmark = useCallback((factId) => {
    setState((prev) => {
      const exists = prev.bookmarkedFactIds.includes(factId);
      return {
        ...prev,
        bookmarkedFactIds: exists
          ? prev.bookmarkedFactIds.filter((id) => id !== factId)
          : [...prev.bookmarkedFactIds, factId],
      };
    });
  }, []);

  const isMainRoute = MAIN_TABS.some((t) => t.path === path);

  const renderPage = () => {
    if (path === '/admin') {
      return (
        <AdminPage
          onArticlesChanged={refreshRemoteArticles}
          onGamesChanged={refreshRemoteGames}
          navigate={navigate}
          goBack={goBack}
        />
      );
    }
    if (path === '/') {
      return <HomePage state={state} allArticles={allArticles} navigate={navigate} onSectionClick={handleSectionClick} />;
    }
    if (path === '/quizzes') {
      return <QuizzesPage state={state} navigate={navigate} />;
    }
    if (path.startsWith('/quiz/')) {
      const id = decodeURIComponent(path.replace('/quiz/', ''));
      return <QuizRunnerPage key={id} quizId={id} state={state} onQuizCompleted={handleQuizCompleted} navigate={navigate} goBack={goBack} />;
    }
    if (path === '/games') {
      return (
        <GamesPage
          state={state}
          allGames={allGames}
          gameItemsByGame={remoteGameItems}
          filter={gamesFilter}
          onFilterChange={setGamesFilter}
          navigate={navigate}
        />
      );
    }
    if (path.startsWith('/game/')) {
      const type = decodeURIComponent(path.replace('/game/', ''));
      return (
        <GamePlayerPage
          key={type}
          gameType={type}
          allGames={allGames}
          gameItemsByGame={remoteGameItems}
          state={state}
          onGameCompleted={handleGameCompleted}
          onMarkGameItemsSeen={handleMarkGameItemsSeen}
          navigate={navigate}
          goBack={goBack}
        />
      );
    }
    if (path === '/challenges') {
      return <ChallengesPage state={state} navigate={navigate} />;
    }
    if (path === '/articles') {
      return <ArticlesPage allArticles={allArticles} navigate={navigate} />;
    }
    if (path.startsWith('/article/')) {
      const id = decodeURIComponent(path.replace('/article/', ''));
      return <ArticleReaderPage key={id} articleId={id} allArticles={allArticles} navigate={navigate} goBack={goBack} />;
    }
    if (path === '/achievements') {
      return <AchievementsPage state={state} goBack={goBack} />;
    }
    if (path === '/facts') {
      return <FactsLibraryPage state={state} onToggleBookmark={toggleFactBookmark} goBack={goBack} />;
    }
    if (path === '/search') {
      return <SearchPage allArticles={allArticles} navigate={navigate} onSectionClick={handleSectionClick} goBack={goBack} />;
    }
    if (path === '/settings') {
      return (
        <SettingsPage
          state={state}
          onToggleDark={() => setState((p) => ({ ...p, isDarkMode: !p.isDarkMode }))}
          onFontSize={(fontSize) => setState((p) => ({ ...p, fontSize }))}
          onAutoExplain={() => setState((p) => ({ ...p, autoExplanation: !p.autoExplanation }))}
          onReset={() => setState(resetState())}
          goBack={goBack}
        />
      );
    }
    if (INFO_ROUTES.includes(path)) {
      return <InfoPage type={path.slice(1)} goBack={goBack} />;
    }
    return <HomePage state={state} allArticles={allArticles} navigate={navigate} onSectionClick={handleSectionClick} />;
  };

  return (
    <div className="app-shell">
      <header className="top-header">
        <div className="header-inner">
          <button type="button" className="icon-btn" onClick={() => setDrawerOpen(true)} aria-label="فتح القائمة">
            <IconMenu />
          </button>

          <button type="button" className="brand-btn" onClick={() => navigate('/')}>
            <img src="/icons/icon-192.png" alt="شعار Nexa World" className="brand-logo" />
            <div>
              <div className="brand-title">Nexa World</div>
              <div className="brand-slogan">عالم المعرفة والتحديات التعليمية</div>
            </div>
          </button>

          <nav className="desktop-nav" aria-label="التنقل الرئيسي">
            {MAIN_TABS.map(({ path: tabPath, label }) => (
              <button
                key={tabPath}
                type="button"
                className={`nav-link ${path === tabPath ? 'active' : ''}`}
                onClick={() => navigate(tabPath)}
              >
                {label}
              </button>
            ))}
            <button type="button" className={`nav-link ${path === '/achievements' ? 'active' : ''}`} onClick={() => navigate('/achievements')}>
              إنجازاتي
            </button>
          </nav>

          <div className="header-actions">
            {installPrompt && (
              <button type="button" className="install-pill" onClick={handleInstall}>
                <IconDownload /> تثبيت التطبيق
              </button>
            )}
            <button type="button" className="icon-btn" onClick={() => navigate('/achievements')} aria-label="إنجازاتي" style={{ color: 'var(--gold-accent)' }}>
              <IconTrophy />
            </button>
            <button type="button" className="icon-btn" onClick={() => navigate('/search')} aria-label="بحث">
              <IconSearch />
            </button>
            <button
              type="button"
              className="icon-btn"
              onClick={() => setState((p) => ({ ...p, isDarkMode: !p.isDarkMode }))}
              aria-label={state.isDarkMode ? 'تفعيل الوضع النهاري' : 'تفعيل الوضع الليلي'}
            >
              {state.isDarkMode ? <IconSun /> : <IconMoon />}
            </button>
          </div>
        </div>
      </header>

      <main className="main-content">{renderPage()}</main>

      {isMainRoute && (
        <nav className="bottom-nav" aria-label="شريط التنقل السفلي">
          {MAIN_TABS.map(({ path: tabPath, label, Icon }) => (
            <button
              key={tabPath}
              type="button"
              className={`bottom-nav-item ${path === tabPath ? 'active' : ''}`}
              onClick={() => navigate(tabPath)}
            >
              <Icon />
              <span>{label}</span>
            </button>
          ))}
        </nav>
      )}

      {drawerOpen && (
        <div className="drawer-backdrop" onClick={() => setDrawerOpen(false)}>
          <aside className="drawer-panel" onClick={(e) => e.stopPropagation()} aria-label="القائمة الجانبية">
            <div style={{ display: 'flex', alignItems: 'center', gap: 10, padding: '6px 8px 14px', borderBottom: '1px solid var(--border)' }}>
              <img src="/icons/icon-192.png" alt="شعار Nexa World" width="38" height="38" style={{ borderRadius: 10 }} />
              <div>
                <div style={{ fontWeight: 800 }}>Nexa World</div>
                <div style={{ fontSize: '0.74rem', color: 'var(--cyan)' }}>عالم المعرفة والتحديات</div>
              </div>
            </div>

            {MAIN_TABS.map(({ path: tabPath, label, Icon }) => (
              <button
                key={tabPath}
                type="button"
                className={`drawer-item ${path === tabPath ? 'active' : ''}`}
                onClick={() => navigate(tabPath)}
              >
                <Icon /> {label}
              </button>
            ))}
            <button type="button" className="drawer-item" onClick={() => navigate('/achievements')}>
              <IconTrophy /> إنجازاتي والإحصائيات
            </button>
            <button type="button" className="drawer-item" onClick={() => navigate('/facts')}>
              <IconArticle /> مكتبة الحقائق التعليمية
            </button>
            <button type="button" className="drawer-item" onClick={() => navigate('/search')}>
              <IconSearch /> البحث الشامل
            </button>
            <button type="button" className="drawer-item" onClick={() => navigate('/settings')}>
              التفضيلات المحلية
            </button>
            {installPrompt && (
              <button type="button" className="drawer-item" onClick={handleInstall} style={{ color: 'var(--gold-accent)' }}>
                <IconDownload /> تثبيت التطبيق
              </button>
            )}

            <hr style={{ width: '100%', border: 0, borderTop: '1px solid var(--border)', margin: '8px 0' }} />

            <button type="button" className="drawer-item" onClick={() => navigate('/about')}>من نحن</button>
            <button type="button" className="drawer-item" onClick={() => navigate('/privacy')}>سياسة الخصوصية</button>
            <button type="button" className="drawer-item" onClick={() => navigate('/terms')}>شروط الاستخدام</button>
            <button type="button" className="drawer-item" onClick={() => navigate('/cookies')}>سياسة ملفات الارتباط</button>
            <button type="button" className="drawer-item" onClick={() => navigate('/contact')}>اتصل بنا</button>
            <hr style={{ width: '100%', border: 0, borderTop: '1px solid var(--border)', margin: '8px 0' }} />
            <button type="button" className="drawer-item" onClick={() => navigate('/admin')} style={{ color: 'var(--cyan)' }}>
              لوحة التحكم (المقالات والألعاب)
            </button>
          </aside>
        </div>
      )}
    </div>
  );
}
