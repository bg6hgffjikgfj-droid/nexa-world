import React from 'react';

export function PageLoader({ label = 'جارٍ التحميل...' }) {
  return (
    <div className="card stack-sm" role="status" aria-live="polite" style={{ padding: 20 }}>
      <div className="skeleton-line" style={{ width: '48%', height: 20 }} />
      <div className="skeleton-line" style={{ width: '82%' }} />
      <div className="skeleton-line" style={{ width: '66%' }} />
      <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)', marginTop: 4 }}>{label}</div>
    </div>
  );
}

export function NetworkError({ message, onRetry }) {
  if (!message) return null;
  return (
    <div className="card stack-sm network-error-box" role="alert">
      <div style={{ fontWeight: 700, fontSize: '0.92rem' }}>{message}</div>
      {typeof onRetry === 'function' && (
        <div>
          <button type="button" className="btn btn-cyan" onClick={onRetry}>
            إعادة المحاولة
          </button>
        </div>
      )}
    </div>
  );
}
