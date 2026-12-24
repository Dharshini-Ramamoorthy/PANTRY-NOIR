import React, { useEffect, useState } from 'react';
import { Search } from 'lucide-react';
import { recipeApi } from '../services/api';
import RecipeDetailModal from '../components/RecipeDetailModal';

const FILTERS = ['All', 'Vegetarian', 'Seafood', 'Chicken', 'Dessert'];

export default function RecipesPage() {
  const [recipes, setRecipes] = useState([]);
  const [activeFilter, setActiveFilter] = useState('All');
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedRecipe, setSelectedRecipe] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  const loadRecommendations = async (category) => {
    setLoading(true);
    setError('');
    try {
      const res = await recipeApi.recommendations(category, 18);
      setRecipes(res.data || []);
    } catch {
      setError('Could not load recipes. Please ensure recipe-service and TheMealDB are reachable.');
      setRecipes([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadRecommendations(activeFilter);
  }, [activeFilter]);

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!searchQuery.trim()) {
      loadRecommendations(activeFilter);
      return;
    }
    setLoading(true);
    setError('');
    try {
      const res = await recipeApi.search(searchQuery.trim());
      setRecipes(res.data || []);
    } catch {
      setError('Recipe search failed.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <span className="eyebrow">Curated From Your Pantry</span>
      <h1 style={{ fontSize: 'clamp(2.1rem, 3.6vw, 3rem)', margin: '0.35rem 0 1.5rem' }}>
        Discover Recipes
      </h1>

      {notice && <div className="notice notice-success">{notice}</div>}
      {error && <div className="notice">{error}</div>}

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '2rem' }}>
        <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
          {FILTERS.map((cat) => (
            <button
              key={cat}
              type="button"
              className={`btn ${activeFilter === cat ? 'btn-primary' : 'btn-outline'}`}
              style={{ padding: '0.45rem 0.95rem', fontSize: '0.74rem' }}
              onClick={() => {
                setSearchQuery('');
                setActiveFilter(cat);
              }}
            >
              {cat}
            </button>
          ))}
        </div>

        <form onSubmit={handleSearch} style={{ display: 'flex', gap: '0.45rem' }}>
          <input
            className="input"
            placeholder="Search recipe name..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            style={{ width: '220px', padding: '0.48rem 0.8rem' }}
          />
          <button type="submit" className="btn btn-outline" aria-label="Search recipes">
            <Search size={15} />
          </button>
        </form>
      </div>

      {loading ? (
        <div className="recipe-grid">
          {[0, 1, 2, 3].map((n) => (
            <div key={n} className="recipe-card" style={{ height: '300px', opacity: 0.45 }} />
          ))}
        </div>
      ) : recipes.length === 0 ? (
        <div className="empty-state">
          <h3 style={{ fontSize: '1.5rem', marginBottom: '0.4rem' }}>No matching recipes found.</h3>
          <p style={{ color: 'var(--muted-grey)' }}>
            Try another category or add more active ingredients in My Pantry.
          </p>
        </div>
      ) : (
        <div className="recipe-grid">
          {recipes.map((recipe, idx) => (
            <article
              key={recipe.mealId}
              className={`recipe-card ${idx === 0 ? 'featured' : ''}`}
              onClick={() => setSelectedRecipe(recipe)}
            >
              {recipe.thumbnail && (
                <img src={recipe.thumbnail} alt={recipe.mealName} className="recipe-card-img" />
              )}
              <div className="recipe-card-body">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem' }}>
                  <span className="eyebrow">{recipe.cuisine || 'Global'} · {recipe.category}</span>
                  <span className="urgency-tag urgency-critical">Score {recipe.recipeScore}</span>
                </div>
                <h3 style={{ fontSize: idx === 0 ? '1.9rem' : '1.35rem' }}>{recipe.mealName}</h3>
                <p style={{ fontSize: '0.9rem', color: 'var(--charcoal)' }}>
                  Rescues <strong>{recipe.matchedCount}</strong> pantry ingredient{recipe.matchedCount === 1 ? '' : 's'}.
                </p>
                {recipe.mostUrgentIngredient && (
                  <p style={{ fontSize: '0.82rem', color: 'var(--muted-tomato)', fontWeight: 600 }}>
                    Priority rescue: {recipe.mostUrgentIngredient}
                  </p>
                )}
              </div>
            </article>
          ))}
        </div>
      )}

      {selectedRecipe && (
        <RecipeDetailModal
          recipe={selectedRecipe}
          onClose={() => setSelectedRecipe(null)}
          onCooked={(history) => {
            setNotice(`Cooked "${history.mealName}" — rescued ${history.itemsRescued} item(s).`);
            loadRecommendations(activeFilter);
          }}
        />
      )}
    </div>
  );
}
