import React from 'react';

export default function RewardBanner({ receipt }) {
  if (!receipt) return null;
  return (
    <div className="reward-banner" role="status">
      <div style={{ fontWeight: 800, fontSize: '1rem', marginBottom: 4 }}>
        +{receipt.totalEarnedXp} XP — {receipt.sourceLabel}
      </div>
      <div style={{ fontSize: '0.85rem' }}>
        أساسي: +{receipt.baseXp} • أداء: +{receipt.bonusXp}
        {receipt.dailyBonusXp > 0 ? ` • مكافأة اليوم: +${receipt.dailyBonusXp}` : ''}
      </div>
      {receipt.newLevel > receipt.previousLevel && (
        <div style={{ fontWeight: 800, marginTop: 6 }}>
          ارتقيت إلى المستوى {receipt.newLevel}!
        </div>
      )}
      {receipt.newlyUnlockedBadges?.length > 0 && (
        <div style={{ marginTop: 6, fontSize: '0.85rem', fontWeight: 700 }}>
          شارات جديدة: {receipt.newlyUnlockedBadges.map((b) => b.title).join('، ')}
        </div>
      )}
    </div>
  );
}
