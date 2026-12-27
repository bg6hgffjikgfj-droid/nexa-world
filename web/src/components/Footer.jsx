import React, { useEffect, useState } from 'react';
import { publicAsset } from '../utils/assetUrl';

const INFO_LINKS = [
  { path: '/privacy', label: 'سياسة الخصوصية' },
  { path: '/terms', label: 'شروط الاستخدام' },
  { path: '/cookies', label: 'سياسة ملفات الارتباط' },
  { path: '/contact', label: 'اتصل بنا' },
  { path: '/about', label: 'من نحن' },
];

export default function Footer({ navigate }) {
  const [online, setOnline] = useState(typeof navigator !== 'undefined' ? navigator.onLine : true);

  useEffect(() => {
    const onOnline = () => setOnline(true);
    const onOffline = () => setOnline(false);
    window.addEventListener('online', onOnline);
    window.addEventListener('offline', onOffline);
    return () => {
      window.removeEventListener('online', onOnline);
      window.removeEventListener('offline', onOffline);
    };
  }, []);

  return (
    <footer className="site-footer">
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 10 }}>
        <img src={publicAsset('/icons/icon-192.png')} alt="شعار Nexa World" width="32" height="32" loading="lazy" decoding="async" style={{ borderRadius: 8 }} />
        <strong style={{ fontSize: '1.1rem' }}>Nexa World</strong>
      </div>
      <p style={{ margin: '8px auto 12px', maxWidth: 520, color: 'rgba(241,245,249,0.82)', fontSize: '0.88rem' }}>
        تعمل جميع التفضيلات والنقاط والإنجازات والمحفوظات محلياً في متصفحك (localStorage) دون تسجيل دخول أو بيانات شخصية.
      </p>
      <div className="status-pill" style={{ color: online ? '#6EE7B7' : '#FDE68A' }}>
        <span>{online ? '●' : '○'}</span>
        <span>{online ? 'متصل بالإنترنت' : 'وضع عدم الاتصال — المحتوى المخزن محلياً يعمل'}</span>
      </div>
      <nav className="footer-links" aria-label="روابط السياسات والتعريف">
        {INFO_LINKS.map((link) => (
          <button key={link.path} type="button" className="footer-link" onClick={() => navigate(link.path)}>
            {link.label}
          </button>
        ))}
      </nav>
      <small style={{ color: 'rgba(241,245,249,0.65)' }}>
        © 2026 Nexa World — منصة تعليمية عربية متوافقة مع الهواتف والكمبيوتر وتلغرام
      </small>
    </footer>
  );
}
