import React, { useMemo, useState } from 'react';
import { X, ExternalLink, Check, ChefHat } from 'lucide-react';
import { cookingApi } from '../services/api';
import { UrgencyBadge } from './UrgencyBadge';

export default function RecipeDetailModal({ recipe, onClose, onCooked }) {
  const [checkedIds, setCheckedIds] = useState(() =>
    new Set((recipe?.matchedIngredients || []).map((i) => i.pantryItemId))
  );
  const [deductions, setDeductions] = useState(() => {
    const initial = {};
    (recipe?.matchedIngredients || []).forEach((i) => {
      initial[i.pantryItemId] = i.availableQuantity || '1';
    });
    return initial;
  });
  const [confirmStep, setConfirmStep] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const selectedItems = useMemo(
    () => (recipe?.matchedIngredients || []).filter((i) => checkedIds.has(i.pantryItemId)),
    [recipe, checkedIds]
  );

  if (!recipe) return null;

  const toggleItem = (id) => {
    setCheckedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const handleConfirmCook = async () => {
    setError('');
    setSubmitting(true);
    try {
      const idempotencyKey = `${recipe.mealId}-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
      const payload = {
        idempotencyKey,
        mealName: recipe.mealName,
        thumbnail: recipe.thumbnail,
        cuisine: recipe.cuisine,
        category: recipe.category,
        deductions: selectedItems.map((item) => ({
          pantryItemId: item.pantryItemId,
          quantityToDeduct: Number(deductions[item.pantryItemId] || item.availableQuantity || 1),
        })),
      };
      const res = await cookingApi.confirm(recipe.mealId, payload);
      onCooked?.(res.data);
      onClose();
    } catch (err) {
      setError(err.response?.data?.message || 'Could not complete cooking confirmation.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
        <button type="button" className="modal-close" onClick={onClose} aria-label="Close recipe">
          <X size={18} />
        </button>

        {recipe.thumbnail && (
          <img
            src={recipe.thumbnail}
            alt={recipe.mealName}
            style={{ width: '100%', maxHeight: '340px', objectFit: 'cover', display: 'block' }}
          />
        )}

        <div style={{ padding: '2rem 2.25rem 2.5rem' }}>
          <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'center', flexWrap: 'wrap', marginBottom: '0.5rem' }}>
            <span className="eyebrow">{recipe.cuisine || 'Global'} · {recipe.category || 'Recipe'}</span>
            <span className="urgency-tag urgency-critical">Rescue Score {recipe.recipeScore}</span>
          </div>

          <h2 style={{ fontSize: '2.2rem', marginBottom: '1rem' }}>{recipe.mealName}</h2>

          {error && <div className="notice">{error}</div>}

          {!confirmStep ? (
            <>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '2rem', marginTop: '1.5rem' }}>
                <div>
                  <h3 style={{ fontSize: '1.15rem', marginBottom: '0.75rem' }}>
                    In your pantry ({recipe.matchedCount})
                  </h3>
                  {recipe.matchedIngredients?.length === 0 ? (
                    <p style={{ color: 'var(--muted-grey)', fontSize: '0.9rem' }}>
                      No active pantry items matched this recipe.
                    </p>
                  ) : (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                      {recipe.matchedIngredients.map((ing) => (
                        <label
                          key={ing.pantryItemId}
                          style={{
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'center',
                            gap: '0.75rem',
                            paddingBottom: '0.6rem',
                            borderBottom: '1px solid var(--border-subtle)',
                            cursor: 'pointer',
                          }}
                        >
                          <span style={{ display: 'flex', alignItems: 'center', gap: '0.55rem' }}>
                            <input
                              type="checkbox"
                              checked={checkedIds.has(ing.pantryItemId)}
                              onChange={() => toggleItem(ing.pantryItemId)}
                            />
                            <span>
                              <strong>{ing.name}</strong>{' '}
                              <span style={{ color: 'var(--muted-grey)', fontSize: '0.84rem' }}>
                                ({ing.measure || 'to taste'})
                              </span>
                            </span>
                          </span>
                          <UrgencyBadge level={ing.urgencyLevel} daysRemaining={ing.daysRemaining} />
                        </label>
                      ))}
                    </div>
                  )}
                </div>

                <div>
                  <h3 style={{ fontSize: '1.15rem', marginBottom: '0.75rem' }}>
                    Missing ({recipe.missingIngredients?.length || 0})
                  </h3>
                  <ul style={{ listStyle: 'none', display: 'flex', flexDirection: 'column', gap: '0.45rem' }}>
                    {(recipe.missingIngredients || []).map((m, idx) => (
                      <li key={idx} style={{ fontSize: '0.92rem', color: 'var(--charcoal)' }}>
                        {m.name} {m.measure && <span style={{ color: 'var(--muted-grey)' }}>— {m.measure}</span>}
                      </li>
                    ))}
                  </ul>
                </div>
              </div>

              <hr className="hairline" />

              <h3 style={{ fontSize: '1.25rem', marginBottom: '0.75rem' }}>Preparation</h3>
              <p style={{ whiteSpace: 'pre-line', fontSize: '0.95rem', lineHeight: 1.75, color: 'var(--charcoal)' }}>
                {recipe.instructions || 'Instructions unavailable from source.'}
              </p>

              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '2rem', flexWrap: 'wrap', gap: '1rem' }}>
                {recipe.sourceUrl ? (
                  <a href={recipe.sourceUrl} target="_blank" rel="noreferrer" className="btn btn-outline">
                    <ExternalLink size={15} /> Original Recipe
                  </a>
                ) : <span />}

                <button
                  type="button"
                  className="btn btn-accent"
                  disabled={selectedItems.length === 0}
                  onClick={() => setConfirmStep(true)}
                >
                  <ChefHat size={16} /> I Cooked This
                </button>
              </div>
            </>
          ) : (
            <div style={{ marginTop: '1.5rem' }}>
              <h3 style={{ fontSize: '1.4rem', marginBottom: '0.4rem' }}>Confirm pantry deductions</h3>
              <p style={{ color: 'var(--muted-grey)', marginBottom: '1.25rem', fontSize: '0.92rem' }}>
                Adjust the exact quantities used. Items reaching zero are marked USED; partial amounts remain ACTIVE.
              </p>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem', marginBottom: '1.75rem' }}>
                {selectedItems.map((item) => {
                  const avail = Number(item.availableQuantity || 0);
                  const deduct = Number(deductions[item.pantryItemId] || 0);
                  const remaining = Math.max(0, avail - deduct);
                  return (
                    <div
                      key={item.pantryItemId}
                      style={{
                        display: 'grid',
                        gridTemplateColumns: '1.4fr 1fr 1fr',
                        alignItems: 'center',
                        gap: '1rem',
                        paddingBottom: '0.8rem',
                        borderBottom: '1px solid var(--border-subtle)',
                      }}
                    >
                      <div>
                        <strong>{item.name}</strong>
                        <div style={{ fontSize: '0.8rem', color: 'var(--muted-grey)' }}>
                          Available: {avail} {item.availableUnit}
                        </div>
                      </div>
                      <input
                        className="input"
                        type="number"
                        step="0.01"
                        min="0.01"
                        max={avail}
                        value={deductions[item.pantryItemId]}
                        onChange={(e) =>
                          setDeductions((prev) => ({ ...prev, [item.pantryItemId]: e.target.value }))
                        }
                      />
                      <div style={{ fontSize: '0.85rem', textAlign: 'right' }}>
                        Remaining: <strong>{remaining.toFixed(2).replace(/\.00$/, '')} {item.availableUnit}</strong>
                      </div>
                    </div>
                  );
                })}
              </div>

              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <button type="button" className="btn btn-outline" onClick={() => setConfirmStep(false)}>
                  Back
                </button>
                <button
                  type="button"
                  className="btn btn-primary"
                  disabled={submitting}
                  onClick={handleConfirmCook}
                >
                  <Check size={16} /> {submitting ? 'Updating Pantry...' : `Confirm & Rescue ${selectedItems.length} Item(s)`}
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
