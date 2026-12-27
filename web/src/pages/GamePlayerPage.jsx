import React, { useCallback, useEffect, useMemo, useState } from 'react';
import RewardBanner from '../components/RewardBanner';
import { IconBack } from '../components/Icons';
import { NetworkError, PageLoader } from '../components/NetworkState';
import { getGameBestLabel } from '../utils/dataHelpers';
import { triggerSectionDirectLink } from '../utils/directLink';
import { publicAsset } from '../utils/assetUrl';
import { ColorFocusGame, MemoryMatchGame, MentalMathGame, SequenceMemoryGame } from '../games/BrainGames';
import { OddOneOutGame, QuickWitGame, RiddlesGame, WordScrambleGame } from '../games/WordLogicGames';
import {
  TemplateMcqGame,
  TemplateMemoryGame,
  TemplateRiddleGame,
  TemplateTrueFalseGame,
  TemplateWordHintsGame,
  TemplateWordScrambleGame,
} from '../games/TemplateGames';

const DIFFICULTIES = [
  { id: 'EASY', label: 'سهل' },
  { id: 'MEDIUM', label: 'متوسط' },
  { id: 'HARD', label: 'صعب' },
];

const ITEM_BASED_BUILTIN_TYPES = new Set([
  'ODD_ONE_OUT',
  'WORD_SCRAMBLE',
  'RIDDLES',
  'QUICK_WIT',
  'MEMORY_MATCH',
]);

export default function GamePlayerPage({
  gameType,
  allGames = [],
  gameItemsByGame = {},
  gamesLoading = false,
  gamesError = '',
  onRetryGames,
  gameItemsLoadingByKey = {},
  gameItemsErrorByKey = {},
  onEnsureGameItems,
  state,
  onGameCompleted,
  onMarkGameItemsSeen,
  navigate,
  goBack,
}) {
  const source = Array.isArray(allGames) ? allGames : [];
  const game = useMemo(() => source.find((g) => g.type === gameType || g.id === gameType), [source, gameType]);
  const itemKey = game ? (game.isCustom ? game.id : game.type) : gameType;
  const needsItems = Boolean(game && (game.isCustom || ITEM_BASED_BUILTIN_TYPES.has(game.type)));
  const extraItems = useMemo(
    () => gameItemsByGame[itemKey] || gameItemsByGame[gameType] || (game ? gameItemsByGame[game.id] : null) || [],
    [gameItemsByGame, itemKey, gameType, game]
  );
  const itemsLoading = Boolean(needsItems && gameItemsLoadingByKey[itemKey]);
  const itemsError = needsItems ? (gameItemsErrorByKey[itemKey] || '') : '';
  const seenIds = (state.seenGameItems && state.seenGameItems[gameType]) || [];

  useEffect(() => {
    if (needsItems && typeof onEnsureGameItems === 'function') {
      onEnsureGameItems(itemKey);
    }
  }, [needsItems, itemKey, onEnsureGameItems]);

  const [difficulty, setDifficulty] = useState('EASY');
  const [phase, setPhase] = useState('intro');
  const [result, setResult] = useState(null);
  const [receipt, setReceipt] = useState(null);
  const [roundKey, setRoundKey] = useState(0);

  const handleFinish = useCallback(
    (payload) => {
      setResult(payload);
      const r = onGameCompleted({ gameKey: gameType, score: payload.score, extra: payload.extra || {} });
      setReceipt(r);
      setPhase('result');
    },
    [gameType, onGameCompleted]
  );

  const handleItemsSeen = useCallback(
    (nextSeenIds) => {
      onMarkGameItemsSeen?.(gameType, nextSeenIds);
    },
    [gameType, onMarkGameItemsSeen]
  );

  if (!game && gamesLoading) {
    return (
      <div className="stack">
        <div className="sub-bar">
          <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        </div>
        <PageLoader label="جارٍ تحميل اللعبة..." />
      </div>
    );
  }

  if (!game && gamesError) {
    return (
      <div className="stack">
        <div className="sub-bar">
          <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        </div>
        <NetworkError message={gamesError} onRetry={onRetryGames} />
        <button type="button" className="btn btn-outline" onClick={() => navigate('/games')}>العودة للألعاب</button>
      </div>
    );
  }

  if (!game) {
    return (
      <div className="card">
        <h1>اللعبة غير موجودة</h1>
        <button type="button" className="btn btn-cyan" onClick={() => navigate('/games')}>العودة للألعاب</button>
      </div>
    );
  }

  const bestLabel = getGameBestLabel(game.type, state);

  const start = () => {
    triggerSectionDirectLink('games');
    setResult(null);
    setReceipt(null);
    setRoundKey((k) => k + 1);
    setPhase('playing');
  };

  return (
    <div className="stack">
      <div className="sub-bar">
        <button type="button" className="icon-btn" onClick={goBack} aria-label="رجوع"><IconBack /></button>
        <div>
          <h1>{game.title}</h1>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{game.category}</div>
        </div>
      </div>

      {phase === 'intro' && (
        <div className="card stack-sm">
          {game.imageUrl && (
            <img
              src={publicAsset(game.imageUrl)}
              alt={game.title}
              width="640"
              height="220"
              loading="lazy"
              decoding="async"
              style={{ width: '100%', maxHeight: 220, objectFit: 'cover', borderRadius: 12 }}
              onError={(e) => { e.currentTarget.style.display = 'none'; }}
            />
          )}
          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            <span className="pill">{game.skillTag}</span>
            {bestLabel && <span className="pill pill-gold">{bestLabel}</span>}
          </div>
          <p style={{ margin: 0 }}>{game.description}</p>
          <div>
            <div style={{ fontWeight: 700, marginBottom: 8 }}>اختر مستوى الصعوبة:</div>
            <div className="chips">
              {DIFFICULTIES.map((d) => (
                <button
                  key={d.id}
                  type="button"
                  className={`chip ${difficulty === d.id ? 'active' : ''}`}
                  onClick={() => setDifficulty(d.id)}
                >
                  {d.label}
                </button>
              ))}
            </div>
          </div>
          <NetworkError
            message={itemsError}
            onRetry={() => onEnsureGameItems?.(itemKey, true)}
          />
          {itemsLoading && extraItems.length === 0 ? (
            <PageLoader label="جارٍ تحميل أسئلة وعناصر اللعبة..." />
          ) : (
            <button type="button" className="btn btn-gold btn-block" onClick={start}>ابدأ اللعب</button>
          )}
        </div>
      )}

      {phase === 'playing' && (
        <div key={roundKey}>
          {/* Built-in games */}
          {gameType === 'MEMORY_MATCH' && (
            <MemoryMatchGame difficulty={difficulty} extraItems={extraItems} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {gameType === 'COLOR_FOCUS' && <ColorFocusGame difficulty={difficulty} onFinish={handleFinish} />}
          {gameType === 'MENTAL_MATH' && <MentalMathGame difficulty={difficulty} onFinish={handleFinish} />}
          {gameType === 'SEQUENCE_MEMORY' && <SequenceMemoryGame difficulty={difficulty} onFinish={handleFinish} />}
          {gameType === 'WORD_SCRAMBLE' && (
            <WordScrambleGame difficulty={difficulty} extraItems={extraItems} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {gameType === 'RIDDLES' && (
            <RiddlesGame difficulty={difficulty} extraItems={extraItems} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {gameType === 'ODD_ONE_OUT' && (
            <OddOneOutGame difficulty={difficulty} extraItems={extraItems} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {gameType === 'QUICK_WIT' && (
            <QuickWitGame difficulty={difficulty} extraItems={extraItems} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}

          {/* Custom zero-code template games */}
          {game.isCustom && game.template === 'mcq' && (
            <TemplateMcqGame items={extraItems} difficulty={difficulty} roundSize={game.roundSize || 6} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {game.isCustom && game.template === 'true_false' && (
            <TemplateTrueFalseGame items={extraItems} difficulty={difficulty} roundSize={game.roundSize || 6} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {game.isCustom && game.template === 'riddle' && (
            <TemplateRiddleGame items={extraItems} difficulty={difficulty} roundSize={game.roundSize || 6} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {game.isCustom && game.template === 'word_scramble' && (
            <TemplateWordScrambleGame items={extraItems} difficulty={difficulty} roundSize={game.roundSize || 6} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {game.isCustom && game.template === 'memory_match' && (
            <TemplateMemoryGame items={extraItems} difficulty={difficulty} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
          {game.isCustom && game.template === 'word_hints' && (
            <TemplateWordHintsGame items={extraItems} difficulty={difficulty} roundSize={game.roundSize || 6} seenIds={seenIds} onItemsSeen={handleItemsSeen} onFinish={handleFinish} />
          )}
        </div>
      )}

      {phase === 'result' && result && (
        <div className="stack">
          <div className="navy-card" style={{ textAlign: 'center' }}>
            <span className="pill pill-gold">نتيجة الجولة</span>
            <div style={{ fontSize: '2.5rem', fontWeight: 800, color: '#FBBF24', margin: '8px 0' }}>{result.score} نقطة</div>
            <p style={{ margin: 0, color: 'rgba(241,245,249,0.85)' }}>{result.summary}</p>
          </div>
          <RewardBanner receipt={receipt} />
          <div className="btn-row">
            <button type="button" className="btn btn-gold" style={{ flex: 1 }} onClick={start}>إعادة اللعب</button>
            <button type="button" className="btn btn-outline" style={{ flex: 1 }} onClick={() => navigate('/games')}>قائمة الألعاب</button>
          </div>
        </div>
      )}
    </div>
  );
}
