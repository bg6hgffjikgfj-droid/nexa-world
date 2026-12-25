import React from 'react';

const base = { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2, strokeLinecap: 'round', strokeLinejoin: 'round' };

export const IconHome = () => <svg {...base}><path d="M3 10.5 12 3l9 7.5" /><path d="M5 9.5V20h14V9.5" /></svg>;
export const IconQuiz = () => <svg {...base}><circle cx="12" cy="12" r="9" /><path d="M9.5 9.5a2.5 2.5 0 0 1 4.5 1.5c0 1.5-2 2-2 3.5" /><circle cx="12" cy="17.5" r=".6" fill="currentColor" /></svg>;
export const IconGame = () => <svg {...base}><rect x="2" y="7" width="20" height="10" rx="5" /><path d="M7 10v4M5 12h4" /><circle cx="16.5" cy="11" r="1" fill="currentColor" /><circle cx="19" cy="13" r="1" fill="currentColor" /></svg>;
export const IconTrophy = () => <svg {...base}><path d="M8 21h8M12 17v4" /><path d="M7 4h10v5a5 5 0 0 1-10 0V4Z" /><path d="M7 6H4v2a3 3 0 0 0 3 3M17 6h3v2a3 3 0 0 1-3 3" /></svg>;
export const IconArticle = () => <svg {...base}><path d="M4 5h16v14H4z" /><path d="M8 9h8M8 13h8M8 17h5" /></svg>;
export const IconMenu = () => <svg {...base}><path d="M4 6h16M4 12h16M4 18h16" /></svg>;
export const IconSearch = () => <svg {...base}><circle cx="11" cy="11" r="7" /><path d="m20 20-3.5-3.5" /></svg>;
export const IconSun = () => <svg {...base}><circle cx="12" cy="12" r="4" /><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M6.3 17.7l-1.4 1.4M19.1 4.9l-1.4 1.4" /></svg>;
export const IconMoon = () => <svg {...base}><path d="M21 12.8A9 9 0 1 1 11.2 3 7 7 0 0 0 21 12.8Z" /></svg>;
export const IconBack = () => <svg {...base}><path d="m9 18 6-6-6-6" /></svg>;
export const IconShare = () => <svg {...base}><circle cx="18" cy="5" r="3" /><circle cx="6" cy="12" r="3" /><circle cx="18" cy="19" r="3" /><path d="m8.6 13.5 6.8 4M15.4 6.5l-6.8 4" /></svg>;
export const IconDownload = () => <svg {...base} width={16} height={16}><path d="M12 3v12m0 0-4-4m4 4 4-4M4 19h16" /></svg>;
export const IconBookmark = ({ filled }) => (
  <svg {...base} fill={filled ? 'currentColor' : 'none'}>
    <path d="M6 4h12v17l-6-4-6 4V4Z" />
  </svg>
);
export const IconSpark = () => <svg {...base}><path d="m12 3 1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9L12 3Z" /></svg>;
export const IconApps = () => (
  <svg {...base}>
    <rect x="3" y="3" width="7" height="7" rx="1.8" />
    <rect x="14" y="3" width="7" height="7" rx="1.8" />
    <rect x="3" y="14" width="7" height="7" rx="1.8" />
    <rect x="14" y="14" width="7" height="7" rx="1.8" />
  </svg>
);
