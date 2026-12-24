import React, { useEffect, useState } from 'react';
import { Award } from 'lucide-react';
import { impactApi } from '../services/api';

const MILESTONES = [
  { code: 'FIRST_RESCUE', title: 'First Rescue', requirement: 'Rescue 1 ingredient' },
  { code: 'WASTE_WARRIOR', title: 'Waste Warrior', requirement: 'Rescue 10 ingredients' },
  { code: 'PANTRY_PRO', title: 'Pantry Pro', requirement: 'Rescue 25 ingredients' },
  { code: 'ZERO_WASTE_CHAMPION', title: 'Zero-Waste Champion', requirement: '50 rescues at 80%+ rate' },
];

export default function ImpactPage() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    impactApi
      .summary()
      .then((res) => setSummary(res.data))
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const unlockedCodes = new Set((summary?.recentAchievements || []).map((a) => a.code));

  return (
    <div>
      <span className="eyebrow">Zero-Waste Ledger</span>
      <h1 style={{ fontSize: 'clamp(2.1rem, 3.6vw, 3rem)', margin: '0.35rem 0 1.5rem' }}>
        Impact Tracker
      </h1>

      {loading ? (
        <p style={{ color: 'var(--muted-grey)' }}>Loading impact metrics...</p>
      ) : (
        <>
          <section className="stats-strip">
            <div className="stat-cell">
              <span className="eyebrow">Total Rescued</span>
              <div className="stat-number">{summary?.totalRescuedItems ?? 0}</div>
              <span style={{ fontSize: '0.85rem', color: 'var(--muted-grey)' }}>ingredients saved</span>
            </div>
            <div className="stat-cell">
              <span className="eyebrow">Total Expired</span>
              <div className="stat-number">{summary?.totalExpiredItems ?? 0}</div>
              <span style={{ fontSize: '0.85rem', color: 'var(--muted-grey)' }}>recorded by scheduler</span>
            </div>
            <div className="stat-cell">
              <span className="eyebrow">Rescue Rate</span>
              <div className="stat-number">{(summary?.rescueRate ?? 0).toFixed(1)}%</div>
              <span style={{ fontSize: '0.85rem', color: 'var(--muted-grey)' }}>
                {summary?.totalCookingSessions ?? 0} cooking sessions
              </span>
            </div>
          </section>

          <h2 style={{ fontSize: '1.85rem', marginBottom: '1.25rem' }}>Achievements</h2>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '1.25rem' }}>
            {MILESTONES.map((m) => {
              const unlocked = unlockedCodes.has(m.code);
              return (
                <div
                  key={m.code}
                  style={{
                    padding: '1.5rem',
                    background: 'var(--paper-white)',
                    border: unlocked ? '1px solid var(--deep-aubergine)' : '1px dashed var(--border-strong)',
                    opacity: unlocked ? 1 : 0.65,
                    display: 'flex',
                    gap: '1rem',
                    alignItems: 'flex-start',
                  }}
                >
                  <Award size={22} color={unlocked ? '#c65d48' : '#918c84'} strokeWidth={1.6} />
                  <div>
                    <h3 style={{ fontSize: '1.3rem' }}>{m.title}</h3>
                    <p style={{ fontSize: '0.88rem', color: 'var(--muted-grey)', marginTop: '0.2rem' }}>
                      {unlocked ? 'Unlocked' : m.requirement}
                    </p>
                  </div>
                </div>
              );
            })}
          </div>
        </>
      )}
    </div>
  );
}
