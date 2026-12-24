import React, { useEffect, useState } from 'react';
import { Plus, Trash2, Search } from 'lucide-react';
import { pantryApi } from '../services/api';
import { UrgencyBadge } from '../components/UrgencyBadge';

const PRESETS = [
  { key: 'TODAY', label: 'Today' },
  { key: 'TWO_DAYS', label: '2 Days' },
  { key: 'FIVE_DAYS', label: '5 Days' },
  { key: 'ONE_WEEK', label: '1 Week' },
];

export default function PantryPage() {
  const [items, setItems] = useState([]);
  const [statusFilter, setStatusFilter] = useState('ACTIVE');
  const [urgencyFilter, setUrgencyFilter] = useState('');
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Quick Pantry Logger form state
  const [name, setName] = useState('');
  const [quantity, setQuantity] = useState('1');
  const [unit, setUnit] = useState('pcs');
  const [expiryPreset, setExpiryPreset] = useState('FIVE_DAYS');
  const [customDate, setCustomDate] = useState('');
  const [saving, setSaving] = useState(false);

  const loadItems = async () => {
    setLoading(true);
    try {
      const params = { status: statusFilter };
      if (urgencyFilter) params.urgency = urgencyFilter;
      if (search.trim()) params.search = search.trim();
      const res = await pantryApi.list(params);
      setItems(res.data || []);
    } catch {
      setError('Could not load pantry items.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadItems();
  }, [statusFilter, urgencyFilter]);

  const handleAdd = async (e) => {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      await pantryApi.create({
        name,
        quantity: Number(quantity),
        unit,
        expiryPreset,
        expiryDate: customDate || null,
      });
      setName('');
      setQuantity('1');
      setCustomDate('');
      loadItems();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add ingredient.');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      await pantryApi.remove(id);
      setItems((prev) => prev.filter((item) => item.id !== id));
    } catch {
      setError('Failed to delete ingredient.');
    }
  };

  return (
    <div>
      <span className="eyebrow">Inventory</span>
      <h1 style={{ fontSize: 'clamp(2.1rem, 3.6vw, 3rem)', margin: '0.35rem 0 2rem' }}>My Pantry</h1>

      {error && <div className="notice">{error}</div>}

      {/* Quick Pantry Logger */}
      <form
        onSubmit={handleAdd}
        style={{
          background: 'var(--paper-white)',
          border: '1px solid var(--border-strong)',
          padding: '1.5rem 1.75rem',
          marginBottom: '2.5rem',
        }}
      >
        <span className="eyebrow" style={{ marginBottom: '0.9rem' }}>Quick Pantry Logger</span>
        <div style={{ display: 'grid', gridTemplateColumns: '1.6fr 0.6fr 0.7fr 1fr auto', gap: '0.9rem', alignItems: 'end' }}>
          <div className="field">
            <label htmlFor="ing-name">Ingredient</label>
            <input
              id="ing-name"
              className="input"
              placeholder="Fresh Spinach"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label htmlFor="ing-qty">Quantity</label>
            <input
              id="ing-qty"
              className="input"
              type="number"
              step="0.01"
              min="0.01"
              value={quantity}
              onChange={(e) => setQuantity(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label htmlFor="ing-unit">Unit</label>
            <select id="ing-unit" className="select" value={unit} onChange={(e) => setUnit(e.target.value)}>
              <option value="pcs">pcs</option>
              <option value="g">g</option>
              <option value="kg">kg</option>
              <option value="ml">ml</option>
              <option value="l">l</option>
              <option value="cup">cup</option>
              <option value="bunch">bunch</option>
            </select>
          </div>
          <div className="field">
            <label htmlFor="ing-date">Custom Date (optional)</label>
            <input
              id="ing-date"
              className="input"
              type="date"
              value={customDate}
              onChange={(e) => setCustomDate(e.target.value)}
            />
          </div>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            <Plus size={15} /> {saving ? 'Adding...' : 'Add'}
          </button>
        </div>

        <div style={{ display: 'flex', gap: '0.6rem', marginTop: '1rem', alignItems: 'center', flexWrap: 'wrap' }}>
          <span className="eyebrow" style={{ marginRight: '0.4rem' }}>Expiry Preset</span>
          {PRESETS.map((p) => (
            <button
              key={p.key}
              type="button"
              className={`btn ${!customDate && expiryPreset === p.key ? 'btn-accent' : 'btn-outline'}`}
              style={{ padding: '0.4rem 0.85rem', fontSize: '0.72rem' }}
              onClick={() => {
                setCustomDate('');
                setExpiryPreset(p.key);
              }}
            >
              {p.label}
            </button>
          ))}
        </div>
      </form>

      {/* Filters */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.25rem' }}>
        <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
          {['ACTIVE', 'USED', 'EXPIRED'].map((s) => (
            <button
              key={s}
              type="button"
              className={`btn ${statusFilter === s ? 'btn-primary' : 'btn-outline'}`}
              style={{ padding: '0.42rem 0.9rem', fontSize: '0.74rem' }}
              onClick={() => setStatusFilter(s)}
            >
              {s}
            </button>
          ))}
          {statusFilter === 'ACTIVE' && (
            <select
              className="select"
              style={{ width: 'auto', padding: '0.4rem 0.75rem' }}
              value={urgencyFilter}
              onChange={(e) => setUrgencyFilter(e.target.value)}
            >
              <option value="">All Urgencies</option>
              <option value="CRITICAL">Critical</option>
              <option value="WARNING">Warning</option>
              <option value="FRESH">Fresh</option>
            </select>
          )}
        </div>

        <form
          onSubmit={(e) => {
            e.preventDefault();
            loadItems();
          }}
          style={{ display: 'flex', gap: '0.4rem' }}
        >
          <input
            className="input"
            placeholder="Search ingredient..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            style={{ width: '210px', padding: '0.45rem 0.75rem' }}
          />
          <button type="submit" className="btn btn-outline" aria-label="Search pantry">
            <Search size={15} />
          </button>
        </form>
      </div>

      {/* Pantry List */}
      {loading ? (
        <p style={{ color: 'var(--muted-grey)' }}>Loading pantry...</p>
      ) : items.length === 0 ? (
        <div className="empty-state">
          <h3 style={{ fontSize: '1.4rem', marginBottom: '0.35rem' }}>Nothing here yet.</h3>
          <p style={{ color: 'var(--muted-grey)' }}>
            Log your first grocery item above to start monitoring expiry dates.
          </p>
        </div>
      ) : (
        <div className="pantry-list">
          {items.map((item) => (
            <div key={item.id} className="pantry-row">
              <div>
                <strong>{item.displayName}</strong>
                <div style={{ fontSize: '0.78rem', color: 'var(--muted-grey)' }}>
                  normalized: {item.ingredientName}
                </div>
              </div>
              <span>{item.quantity} {item.unit}</span>
              <span style={{ color: 'var(--muted-grey)', fontSize: '0.88rem' }}>{item.expiryDate}</span>
              <div>
                <UrgencyBadge level={item.urgencyLevel} daysRemaining={item.daysRemaining} />
              </div>
              <button
                type="button"
                className="btn btn-ghost"
                aria-label={`Delete ${item.displayName}`}
                onClick={() => handleDelete(item.id)}
              >
                <Trash2 size={16} color="#918c84" />
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
