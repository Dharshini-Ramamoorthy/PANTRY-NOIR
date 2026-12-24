import React, { useEffect, useState } from 'react';
import { NavLink, Link, Outlet, useNavigate } from 'react-router-dom';
import { Award, LogOut } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { impactApi } from '../services/api';

export default function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(false);
  const [rescuedCount, setRescuedCount] = useState(0);

  useEffect(() => {
    impactApi
      .summary()
      .then((res) => setRescuedCount(res.data?.totalRescuedItems ?? 0))
      .catch(() => {});
  }, []);

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const initial = user?.name ? user.name.charAt(0).toUpperCase() : 'P';

  return (
    <div>
      <header className="topbar">
        <div className="topbar-inner">
          <Link to="/overview" className="brand-mark">
            PANTRY <span>NOIR</span>
          </Link>

          <nav className="nav-links" aria-label="Main navigation">
            <NavLink to="/overview" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              Overview
            </NavLink>
            <NavLink to="/pantry" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              My Pantry
            </NavLink>
            <NavLink to="/recipes" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              Discover Recipes
            </NavLink>
            <NavLink to="/history" className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}>
              History
            </NavLink>
          </nav>

          <div className="topbar-right">
            <Link to="/impact" className="impact-pill" title="View Zero-Waste Impact">
              <Award size={14} strokeWidth={1.8} />
              <span>{rescuedCount} rescued</span>
            </Link>

            <div className="dropdown-wrap">
              <button
                type="button"
                className="avatar-btn"
                aria-label="Account menu"
                onClick={() => setMenuOpen((o) => !o)}
              >
                {initial}
              </button>

              {menuOpen && (
                <div className="dropdown-menu">
                  <div className="dropdown-header">
                    <div style={{ fontWeight: 600, fontSize: '0.9rem' }}>{user?.name}</div>
                    <div style={{ fontSize: '0.78rem', color: 'var(--muted-grey)' }}>{user?.email}</div>
                  </div>
                  <button
                    type="button"
                    className="dropdown-item"
                    onClick={() => {
                      setMenuOpen(false);
                      navigate('/impact');
                    }}
                  >
                    <Award size={15} />
                    Impact Tracker
                  </button>
                  <button type="button" className="dropdown-item" onClick={handleLogout}>
                    <LogOut size={15} />
                    Sign out
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </header>

      <main className="container page-section">
        <Outlet />
      </main>
    </div>
  );
}
