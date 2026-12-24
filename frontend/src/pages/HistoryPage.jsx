import React, { useEffect, useState } from 'react';
import { cookingApi } from '../services/api';

export default function HistoryPage() {
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    cookingApi
      .history()
      .then((res) => setEntries(res.data || []))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <span className="eyebrow">Cooking Journal</span>
      <h1 style={{ fontSize: 'clamp(2.1rem, 3.6vw, 3rem)', margin: '0.35rem 0 2rem' }}>History</h1>

      {loading ? (
        <p style={{ color: 'var(--muted-grey)' }}>Loading your cooking journal...</p>
      ) : entries.length === 0 ? (
        <div className="empty-state">
          <h3 style={{ fontSize: '1.45rem', marginBottom: '0.4rem' }}>Your journal is waiting.</h3>
          <p style={{ color: 'var(--muted-grey)' }}>
            Confirm a recipe with &ldquo;I Cooked This&rdquo; to log ingredients rescued and deductions made.
          </p>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.75rem' }}>
          {entries.map((entry) => (
            <article
              key={entry.id}
              style={{
                display: 'grid',
                gridTemplateColumns: '180px 1fr',
                gap: '1.75rem',
                background: 'var(--paper-white)',
                border: '1px solid var(--border-subtle)',
                padding: '1.25rem',
              }}
            >
              {entry.thumbnail ? (
                <img
                  src={entry.thumbnail}
                  alt={entry.mealName}
                  style={{ width: '100%', height: '140px', objectFit: 'cover' }}
                />
              ) : (
                <div style={{ background: 'var(--surface-tint)', height: '140px' }} />
              )}
              <div>
                <span className="eyebrow">
                  {new Date(entry.cookedAt).toLocaleDateString('en-US', {
                    month: 'short',
                    day: 'numeric',
                    year: 'numeric',
                  })} · {entry.cuisine || 'Home Kitchen'}
                </span>
                <h2 style={{ fontSize: '1.6rem', margin: '0.3rem 0 0.5rem' }}>{entry.mealName}</h2>
                <p style={{ fontSize: '0.9rem', color: 'var(--sage-green)', fontWeight: 600, marginBottom: '0.65rem' }}>
                  Rescued {entry.itemsRescued} ingredient{entry.itemsRescued === 1 ? '' : 's'}
                </p>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
                  {(entry.rescuedIngredients || []).map((ri, i) => (
                    <span
                      key={i}
                      style={{
                        fontSize: '0.8rem',
                        padding: '0.22rem 0.6rem',
                        border: '1px solid var(--border-subtle)',
                        background: 'var(--warm-ivory)',
                      }}
                    >
                      {ri.displayName}: −{ri.deductedQuantity} {ri.unit} ({ri.markedUsed ? 'USED' : `${ri.remainingQuantity} left`})
                    </span>
                  ))}
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
