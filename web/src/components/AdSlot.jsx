import React from 'react';

/**
 * Reserved fixed-height ad container to prevent layout shifts (CLS).
 * No ad scripts or publisher IDs are invented here — paste your own HilltopAds
 * code where marked inside index.html or inside this component when ready.
 */
export default function AdSlot({ id = 'ad-slot', label = 'مساحة إعلانية — AdSlot', height = 96 }) {
  return (
    <aside
      id={id}
      className="ad-slot"
      style={{ minHeight: `${height}px` }}
      aria-label="مساحة إعلانية"
      data-ad-slot={id}
    >
      {/* Paste your HilltopAds banner code inside this container when ready */}
      <span className="ad-slot-label">{label}</span>
      <span className="ad-slot-hint">مساحة ثابتة لمنع اهتزاز الصفحة عند إضافة كود الإعلان</span>
    </aside>
  );
}
