import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { impactApi, pantryApi, recipeApi } from '../services/api';
import { UrgencyBadge } from '../components/UrgencyBadge';
import RecipeDetailModal from '../components/RecipeDetailModal';

export default function OverviewPage() {
  const { user } = useAuth();
  const [impact, setImpact] = useState(null);
  const [pantry, setPantry] = useState([]);
  const [urgent, setUrgent] = useState([]);
  const [recipes, setRecipes] = useState([]);
  const [selectedRecipe, setSelectedRecipe] = useState(null);
  const [loading, setLoading] = useState(true);
  const [notice, setNotice] = useState('');

  const loadData = async () => {
    setLoading(true);
    try {
      const [impRes, panRes, urgRes, recRes] = await Promise.allSettled([
        impactApi.summary(),
        pantryApi.list({ status: 'ACTIVE' }),
        pantryApi.urgent(3),
        recipeApi.recommendations('All', 4),
      ]);
      if (impRes.status === 'fulfilled') setImpact(impRes.value.data);
      if (panRes.status === 'fulfilled') setPantry(panRes.value.data || []);
      if (urgRes.status === 'fulfilled') setUrgent(urgRes.value.data || []);
      if (recRes.status === 'fulfilled') setRecipes(recRes.value.data || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const todayLabel = new Date().toLocaleDateString('en-US', {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
  });

  const critical = pantry.filter((i) => i.urgencyLevel === 'CRITICAL');
  const warning = pantry.filter((i) => i.urgencyLevel === 'WARNING');
  const fresh = pantry.filter((i) => i.urgencyLevel === 'FRESH');

  return (
    <div>
      {notice && <div className="notice notice-success">{notice}</div>}

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <span className="eyebrow">{todayLabel}</span>
          <h1 style={{ fontSize: 'clamp(2.2rem, 4vw, 3.2rem)', marginTop: '0.4rem' }}>
            Your kitchen, thoughtfully managed.
          </h1>
          <p style={{ color: 'var(--muted-grey)', marginTop: '0.35rem' }}>
            Welcome back, {user?.name || 'Chef'}.
          </p>
        </div>
        <Link to="/pantry" className="btn btn-outline">
          Add Ingredients <ArrowRight size={14} />
        </Link>
      </div>

      {/* Editorial Impact Strip */}
      <section className="stats-strip">
        <div className="stat-cell">
          <span className="eyebrow">Items Rescued</span>
          <div className="stat-number">{impact?.totalRescuedItems ?? 0}</div>
          <span style={{ fontSize: '0.85rem', color: 'var(--muted-grey)' }}>
            across {impact?.totalCookingSessions ?? 0} cooking sessions
          </span>
        </div>
        <div className="stat-cell">
          <span className="eyebrow">Items Expired</span>
          <div className="stat-number">{impact?.totalExpiredItems ?? 0}</div>
          <span style={{ fontSize: '0.85rem', color: 'var(--muted-grey)' }}>
            tracked without deletion
          </span>
        </div>
        <div className="stat-cell">
          <span className="eyebrow">Rescue Rate</span>
          <div className="stat-number">{(impact?.rescueRate ?? 0).toFixed(1)}%</div>
          <span style={{ fontSize: '0.85rem', color: 'var(--muted-grey)' }}>
            rescued vs. total settled
          </span>
        </div>
      </section>

      {/* Today's Priority */}
      <section style={{ marginBottom: '3.5rem', background: 'var(--paper-white)', border: '1px solid var(--border-strong)', padding: '2rem 2.25rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.25rem' }}>
          <div>
            <span className="eyebrow" style={{ color: 'var(--muted-tomato)' }}>Today&apos;s Priority</span>
            <h2 style={{ fontSize: '1.85rem', marginTop: '0.25rem' }}>Use these before they go.</h2>
          </div>
          <Link to="/recipes" className="btn btn-accent">
            Find recipes for these ingredients
          </Link>
        </div>

        {loading ? (
          <p style={{ color: 'var(--muted-grey)' }}>Loading pantry priorities...</p>
        ) : urgent.length === 0 ? (
          <p style={{ color: 'var(--muted-grey)' }}>
            Your pantry is empty. Add groceries to unlock expiry tracking and tailored recipes.
          </p>
        ) : (
          <div className="pantry-list">
            {urgent.map((item) => (
              <div key={item.id} className="pantry-row" style={{ gridTemplateColumns: '1.6fr 0.8fr 0.9fr auto' }}>
                <strong style={{ fontSize: '1.02rem' }}>{item.displayName}</strong>
                <span>{item.quantity} {item.unit}</span>
                <span style={{ color: 'var(--muted-grey)', fontSize: '0.88rem' }}>{item.expiryDate}</span>
                <UrgencyBadge level={item.urgencyLevel} daysRemaining={item.daysRemaining} />
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Urgency Groups */}
      <section style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '2rem', marginBottom: '3.5rem' }}>
        {[
          { label: 'Critical', items: critical, color: 'var(--muted-tomato)' },
          { label: 'Warning', items: warning, color: 'var(--warm-amber)' },
          { label: 'Fresh', items: fresh, color: 'var(--sage-green)' },
        ].map((group) => (
          <div key={group.label} style={{ borderTop: `2px solid ${group.color}`, paddingTop: '1rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'baseline', marginBottom: '0.75rem' }}>
              <h3 style={{ fontSize: '1.25rem' }}>{group.label}</h3>
              <span className="eyebrow">{group.items.length}</span>
            </div>
            {group.items.length === 0 ? (
              <p style={{ fontSize: '0.88rem', color: 'var(--muted-grey)' }}>None in this window.</p>
            ) : (
              group.items.slice(0, 5).map((item) => (
                <div key={item.id} style={{ display: 'flex', justifyContent: 'space-between', padding: '0.45rem 0', borderBottom: '1px solid var(--border-subtle)', fontSize: '0.92rem' }}>
                  <span>{item.displayName}</span>
                  <span style={{ color: 'var(--muted-grey)' }}>
                    {item.daysRemaining <= 0 ? 'Today' : `${item.daysRemaining}d`}
                  </span>
                </div>
              ))
            )}
          </div>
        ))}
      </section>

      {/* Recommended Recipes Preview */}
      <section>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'baseline', marginBottom: '1.5rem' }}>
          <h2 style={{ fontSize: '1.9rem' }}>Highest-ranked rescues</h2>
          <Link to="/recipes" className="nav-link">View all recipes</Link>
        </div>

        {recipes.length === 0 ? (
          <div className="empty-state">
            <p style={{ color: 'var(--muted-grey)' }}>
              Add ingredients to your pantry to see live recipe recommendations ranked by urgency score.
            </p>
          </div>
        ) : (
          <div className="recipe-grid">
            {recipes.slice(0, 3).map((recipe) => (
              <article key={recipe.mealId} className="recipe-card" onClick={() => setSelectedRecipe(recipe)}>
                {recipe.thumbnail && <img src={recipe.thumbnail} alt={recipe.mealName} className="recipe-card-img" />}
                <div className="recipe-card-body">
                  <span className="eyebrow">{recipe.cuisine} · Score {recipe.recipeScore}</span>
                  <h3 style={{ fontSize: '1.35rem' }}>{recipe.mealName}</h3>
                  <p style={{ fontSize: '0.88rem', color: 'var(--muted-grey)' }}>
                    Rescues {recipe.matchedCount} pantry ingredient{recipe.matchedCount === 1 ? '' : 's'}
                    {recipe.mostUrgentIngredient ? ` · Priority: ${recipe.mostUrgentIngredient}` : ''}
                  </p>
                </div>
              </article>
            ))}
          </div>
        )}
      </section>

      {selectedRecipe && (
        <RecipeDetailModal
          recipe={selectedRecipe}
          onClose={() => setSelectedRecipe(null)}
          onCooked={(history) => {
            setNotice(`Cooked "${history.mealName}" — rescued ${history.itemsRescued} item(s).`);
            loadData();
          }}
        />
      )}
    </div>
  );
}
