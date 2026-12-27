import React, { Suspense, lazy, useCallback, useEffect, useRef, useState } from 'react';
import {
  IconApps,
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
import { PageLoader } from './components/NetworkState';
import { onAuthStateChanged, signOut } from 'firebase/auth';
import { auth, isAdminUser } from './firebase';
import HomePage from './pages/HomePage';
import { logoutAdmin, subscribePublishedArticles } from './utils/api';
import { fetchPublicGameItems, subscribePublicGames } from './utils/gamesApi';
import { subscribePublicApps } from './utils/appsApi';
import { applyGameCompletion, applyQuizCompletion, applySeenGameItems, loadState, resetState, saveState } from './utils/storage';
import { publicAsset, stripBasePath, withBasePath } from './utils/assetUrl';

// Route-level code splitting so Home never downloads games, quizzes, apps, or admin bundles
const AppsPage = lazy(() => import('./pages/AppsPage'));
const QuizzesPage = lazy(() => import('./pages/QuizzesPage'));
const QuizRunnerPage = lazy(() => import('./pages/QuizRunnerPage'));
const GamesPage = lazy(() => import('./pages/GamesPage'));
const GamePlayerPage = lazy(() => import('./pages/GamePlayerPage'));
const ChallengesPage = lazy(() => import('./pages/ChallengesPage'));
const ArticlesPage = lazy(() => import('./pages/ArticlesPage'));
const ArticleReaderPage = lazy(() => import('./pages/ArticleReaderPage'));
const AchievementsPage = lazy(() => import('./pages/AchievementsPage'));
const AdminPage = lazy(() => import('./pages/AdminPage'));
const FactsLibraryPage = lazy(() => import('./pages/UtilityPages').then((m) => ({ default: m.FactsLibraryPage })));
const InfoPage = lazy(() => import('./pages/UtilityPages').then((m) => ({ default: m.InfoPage })));
const SearchPage = lazy(() => import('./pages/UtilityPages').then((m) => ({ default: m.SearchPage })));
const SettingsPage = lazy(() => import('./pages/UtilityPages').then((m) => ({ default: m.SettingsPage })));

const MAIN_TABS = [
  { path: '/', label: 'الرئيسية', Icon: IconHome },
  { path: '/apps', label: 'التطبيقات', Icon: IconApps },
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
  return stripBasePath(window.location.pathname || '/');
}

export default function App() {
  const [state, setState] = useState(() => loadState());
  const [path, setPath] = useState(getCurrentPath);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [gamesFilter, setGamesFilter] = useState('الكل');
  const [installPrompt, setInstallPrompt] = useState(null);

  // Firebase Auth state (email/password admin only; visitors browse without sign-in)
  const [currentUser, setCurrentUser] = useState(null);
  const [authReady, setAuthReady] = useState(false);
  const isAdmin = isAdminUser(currentUser);

  // Real-time Firestore articles state
  const [remoteArticles, setRemoteArticles] = useState([]);
  const [articlesError, setArticlesError] = useState('');
  const [articlesLoading, setArticlesLoading] = useState(true);
  const [articlesRetryTick, setArticlesRetryTick] = useState(0);

  // Real-time Firestore games state
  const [remoteGames, setRemoteGames] = useState([]);
  const [remoteGameItems, setRemoteGameItems] = useState({});
  const [gameItemsLoadingByKey, setGameItemsLoadingByKey] = useState({});
  const [gameItemsErrorByKey, setGameItemsErrorByKey] = useState({});
  const [gamesError, setGamesError] = useState('');
  const [gamesLoading, setGamesLoading] = useState(true);
  const [gamesRetryTick, setGamesRetryTick] = useState(0);
  const gameItemsLoadedRef = useRef(new Set());

  // Real-time Firestore apps state
  const [remoteApps, setRemoteApps] = useState([]);
  const [appsError, setAppsError] = useState('');
  const [appsLoading, setAppsLoading] = useState(true);
  const [appsRetryTick, setAppsRetryTick] = useState(0);

  useEffect(() => {
    const unsub = onAuthStateChanged(auth, (user) => {
      if (user && !isAdminUser(user)) {
        // Reject any account other than the sole authorized admin email
        signOut(auth).catch(() => {});
        setCurrentUser(null);
      } else {
        setCurrentUser(user || null);
      }
      setAuthReady(true);
    });
    return () => unsub();
  }, []);

  const refreshRemoteArticles = useCallback(() => {
    setArticlesRetryTick((t) => t + 1);
  }, []);

  const refreshRemoteGames = useCallback(() => {
    gameItemsLoadedRef.current.clear();
    setGamesRetryTick((t) => t + 1);
  }, []);

  const refreshRemoteApps = useCallback(() => {
    setAppsRetryTick((t) => t + 1);
  }, []);

  const loadMoreRemoteArticles = useCallback(() => {}, []);
  const loadMoreRemoteApps = useCallback(() => {}, []);

  const ensureGameItemsLoaded = useCallback(async (gameKey, force = false) => {
    const key = String(gameKey || '').trim();
    if (!key) return;
    if (!force && gameItemsLoadedRef.current.has(key)) return;
    setGameItemsLoadingByKey((prev) => ({ ...prev, [key]: true }));
    setGameItemsErrorByKey((prev) => ({ ...prev, [key]: '' }));
    try {
      const items = await fetchPublicGameItems(key, { throwOnError: true });
      setRemoteGameItems((prev) => ({ ...prev, [key]: items }));
      gameItemsLoadedRef.current.add(key);
    } catch (err) {
      setGameItemsErrorByKey((prev) => ({ ...prev, [key]: err.message }));
    } finally {
      setGameItemsLoadingByKey((prev) => ({ ...prev, [key]: false }));
    }
  }, []);

  // Subscribe to published articles in Cloud Firestore
  useEffect(() => {
    setArticlesLoading(true);
    setArticlesError('');
    const unsub = subscribePublishedArticles(
      (list) => {
        setRemoteArticles(list);
        setArticlesLoading(false);
      },
      (err) => {
        setArticlesError(err.message);
        setArticlesLoading(false);
      }
    );
    return () => unsub();
  }, [articlesRetryTick]);

  // Subscribe to published games in Cloud Firestore
  useEffect(() => {
    setGamesLoading(true);
    setGamesError('');
    const unsub = subscribePublicGames(
      (games) => {
        setRemoteGames(games);
        setGamesLoading(false);
      },
      (err) => {
        setGamesError(err.message);
        setGamesLoading(false);
      }
    );
    return () => unsub();
  }, [gamesRetryTick]);

  // Subscribe to published apps in Cloud Firestore
  useEffect(() => {
    setAppsLoading(true);
    setAppsError('');
    const unsub = subscribePublicApps(
      (list) => {
        setRemoteApps(list);
        setAppsLoading(false);
      },
      (err) => {
        setAppsError(err.message);
        setAppsLoading(false);
      }
    );
    return () => unsub();
  }, [appsRetryTick]);

  const articlesHasMore = false;
  const articlesLoadingMore = false;
  const appsHasMore = false;
  const appsLoadingMore = false;

  const allArticles = remoteArticles;
  const allGames = remoteGames;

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
    const browserPath = withBasePath(clean);
    if (window.location.pathname !== browserPath) {
      window.history.pushState({}, '', browserPath);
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
          currentUser={currentUser}
          authReady={authReady}
          isAdmin={isAdmin}
          onArticlesChanged={refreshRemoteArticles}
          onGamesChanged={refreshRemoteGames}
          onAppsChanged={refreshRemoteApps}
          navigate={navigate}
          goBack={goBack}
        />
      );
    }
    if (path === '/') {
      return (
        <HomePage
          state={state}
          allArticles={allArticles}
          allGames={allGames}
          articlesLoading={articlesLoading}
          articlesError={articlesError}
          onRetryArticles={refreshRemoteArticles}
          gamesLoading={gamesLoading}
          gamesError={gamesError}
          onRetryGames={refreshRemoteGames}
          navigate={navigate}
          onSectionClick={handleSectionClick}
        />
      );
    }
    if (path === '/apps') {
      return (
        <AppsPage
          apps={remoteApps}
          loading={appsLoading}
          error={appsError}
          hasMore={appsHasMore}
          loadingMore={appsLoadingMore}
          onRetry={refreshRemoteApps}
          onLoadMore={loadMoreRemoteApps}
          navigate={navigate}
        />
      );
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
          loading={gamesLoading}
          error={gamesError}
          onRetry={refreshRemoteGames}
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
          gamesLoading={gamesLoading}
          gamesError={gamesError}
          onRetryGames={refreshRemoteGames}
          gameItemsLoadingByKey={gameItemsLoadingByKey}
          gameItemsErrorByKey={gameItemsErrorByKey}
          onEnsureGameItems={ensureGameItemsLoaded}
          state={state}
          onGameCompleted={handleGameCompleted}
          onMarkGameItemsSeen={handleMarkGameItemsSeen}
          navigate={navigate}
          goBack={goBack}
        />
      );
    }
    if (path === '/challenges') {
      return (
        <ChallengesPage
          state={state}
          allGames={allGames}
          gamesLoading={gamesLoading}
          gamesError={gamesError}
          onRetryGames={refreshRemoteGames}
          navigate={navigate}
        />
      );
    }
    if (path === '/articles') {
      return (
        <ArticlesPage
          allArticles={allArticles}
          loading={articlesLoading}
          remoteError={articlesError}
          remoteHasMore={articlesHasMore}
          loadingMore={articlesLoadingMore}
          onRetryRemote={refreshRemoteArticles}
          onLoadMoreRemote={loadMoreRemoteArticles}
          navigate={navigate}
        />
      );
    }
    if (path.startsWith('/article/')) {
      const rawId = path.slice('/article/'.length).replace(/\/+$/, '');
      let id = rawId;
      try {
        id = decodeURIComponent(rawId);
      } catch {
        // keep raw segment
      }
      if (id) {
        return <ArticleReaderPage key={id} articleId={id} allArticles={allArticles} navigate={navigate} goBack={goBack} />;
      }
    }
    if (path === '/achievements') {
      return <AchievementsPage state={state} goBack={goBack} />;
    }
    if (path === '/facts') {
      return <FactsLibraryPage state={state} onToggleBookmark={toggleFactBookmark} goBack={goBack} />;
    }
    if (path === '/search') {
      return (
        <SearchPage
          allArticles={allArticles}
          allGames={allGames}
          articlesLoading={articlesLoading}
          gamesLoading={gamesLoading}
          navigate={navigate}
          onSectionClick={handleSectionClick}
          goBack={goBack}
        />
      );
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
    return (
      <HomePage
        state={state}
        allArticles={allArticles}
        allGames={allGames}
        articlesLoading={articlesLoading}
        articlesError={articlesError}
        onRetryArticles={refreshRemoteArticles}
        gamesLoading={gamesLoading}
        gamesError={gamesError}
        onRetryGames={refreshRemoteGames}
        navigate={navigate}
        onSectionClick={handleSectionClick}
      />
    );
  };

  return (
    <div className="app-shell">
      <header className="top-header">
        <div className="header-inner">
          <button type="button" className="icon-btn" onClick={() => setDrawerOpen(true)} aria-label="فتح القائمة">
            <IconMenu />
          </button>

          <button type="button" className="brand-btn" onClick={() => navigate('/')}>
            <img src={publicAsset('/icons/icon-192.png')} alt="شعار Nexa World" className="brand-logo" width="34" height="34" decoding="async" />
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

      <main className="main-content">
        <Suspense fallback={<PageLoader label="جارٍ تحميل الصفحة..." />}>
          {renderPage()}
        </Suspense>
      </main>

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
              <img src={publicAsset('/icons/icon-192.png')} alt="شعار Nexa World" width="38" height="38" loading="lazy" decoding="async" style={{ borderRadius: 10 }} />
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
            {isAdmin ? (
              <>
                <button type="button" className="drawer-item" onClick={() => navigate('/admin')} style={{ color: 'var(--cyan)' }}>
                  لوحة التحكم (التطبيقات، المقالات، الألعاب)
                </button>
                <button
                  type="button"
                  className="drawer-item"
                  onClick={async () => {
                    setDrawerOpen(false);
                    await logoutAdmin().catch(() => {});
                  }}
                  style={{ color: 'var(--danger)' }}
                >
                  تسجيل خروج
                </button>
              </>
            ) : (
              <button type="button" className="drawer-item" onClick={() => navigate('/admin')} style={{ color: 'var(--text-muted)', fontSize: '0.86rem' }}>
                دخول الإدارة
              </button>
            )}
          </aside>
        </div>
      )}
    </div>
  );
}
