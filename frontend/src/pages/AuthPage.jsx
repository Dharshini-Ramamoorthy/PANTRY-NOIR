import React, { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Eye, EyeOff } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const AUTH_IMAGE =
  'https://images.unsplash.com/photo-1490818387583-1baba5e638af?auto=format&fit=crop&w=1200&q=85';

export default function AuthPage() {
  const [searchParams] = useSearchParams();
  const [mode, setMode] = useState(searchParams.get('mode') === 'register' ? 'register' : 'login');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const { login, register } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      if (mode === 'register') {
        await register(name, email, password);
      } else {
        await login(email, password);
      }
      navigate('/overview');
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        (err.response?.data?.validationErrors
          ? Object.values(err.response.data.validationErrors).join(' · ')
          : 'Authentication failed. Please check your details.');
      setError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-shell">
      <div className="auth-visual">
        <img src={AUTH_IMAGE} alt="Artisanal kitchen ingredients arranged on linen" />
        <div className="auth-visual-caption">
          <span className="eyebrow" style={{ color: 'rgba(255,253,248,0.8)' }}>
            Pantry Noir
          </span>
          <h2>Good food deserves a second chance.</h2>
        </div>
      </div>

      <div className="auth-panel">
        <Link to="/" className="brand-mark" style={{ marginBottom: '2.5rem' }}>
          PANTRY <span>NOIR</span>
        </Link>

        <span className="eyebrow">{mode === 'register' ? 'Create Account' : 'Welcome Back'}</span>
        <h1 style={{ fontSize: '2.4rem', margin: '0.5rem 0 1.75rem' }}>
          {mode === 'register' ? 'Begin your zero-waste pantry.' : 'Sign in to your kitchen.'}
        </h1>

        {error && <div className="notice">{error}</div>}

        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1.15rem', maxWidth: '400px' }}>
          {mode === 'register' && (
            <div className="field">
              <label htmlFor="name">Full Name</label>
              <input
                id="name"
                className="input"
                type="text"
                placeholder="Claire Laurent"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
              />
            </div>
          )}

          <div className="field">
            <label htmlFor="email">Email Address</label>
            <input
              id="email"
              className="input"
              type="email"
              placeholder="claire@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="field">
            <label htmlFor="password">Password</label>
            <div style={{ position: 'relative' }}>
              <input
                id="password"
                className="input"
                type={showPassword ? 'text' : 'password'}
                placeholder="At least 8 characters"
                minLength={8}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                style={{ paddingRight: '2.6rem' }}
              />
              <button
                type="button"
                aria-label="Toggle password visibility"
                onClick={() => setShowPassword((s) => !s)}
                style={{
                  position: 'absolute',
                  right: '0.7rem',
                  top: '50%',
                  transform: 'translateY(-50%)',
                  background: 'transparent',
                  border: 0,
                  color: 'var(--muted-grey)',
                }}
              >
                {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
              </button>
            </div>
          </div>

          <button type="submit" className="btn btn-primary" disabled={submitting} style={{ marginTop: '0.5rem' }}>
            {submitting
              ? 'Please wait...'
              : mode === 'register'
              ? 'Create Account'
              : 'Sign In'}
          </button>
        </form>

        <p style={{ marginTop: '1.75rem', fontSize: '0.9rem', color: 'var(--muted-grey)' }}>
          {mode === 'register' ? 'Already have an account? ' : 'New to Pantry Noir? '}
          <button
            type="button"
            style={{
              background: 'transparent',
              border: 0,
              color: 'var(--deep-aubergine)',
              fontWeight: 600,
              textDecoration: 'underline',
            }}
            onClick={() => {
              setError('');
              setMode(mode === 'register' ? 'login' : 'register');
            }}
          >
            {mode === 'register' ? 'Sign in' : 'Create one'}
          </button>
        </p>
      </div>
    </div>
  );
}
