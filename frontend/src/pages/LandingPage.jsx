import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Leaf, Clock, Sparkles } from 'lucide-react';

const HERO_IMAGE =
  'https://images.unsplash.com/photo-1543353071-10c8ba85a904?auto=format&fit=crop&w=1200&q=85';

export default function LandingPage() {
  return (
    <div>
      <header className="topbar">
        <div className="topbar-inner">
          <Link to="/" className="brand-mark">
            PANTRY <span>NOIR</span>
          </Link>
          <div style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
            <Link to="/auth" className="nav-link">
              Sign in
            </Link>
            <Link to="/auth?mode=register" className="btn btn-primary">
              Get Started
            </Link>
          </div>
        </div>
      </header>

      <main className="container">
        <section className="landing-hero">
          <div>
            <span className="eyebrow">Good food deserves a second chance</span>
            <h1>Make every ingredient count.</h1>
            <p style={{ fontSize: '1.12rem', maxWidth: '46ch', color: 'var(--charcoal)', marginBottom: '2rem' }}>
              Your pantry has more potential than you think. Discover recipes, rescue ingredients
              before they expire, and waste less — with the calm clarity of a print culinary journal.
            </p>
            <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
              <Link to="/auth?mode=register" className="btn btn-primary">
                Get Started <ArrowRight size={15} />
              </Link>
              <a href="#experience" className="btn btn-outline">
                Explore the Experience
              </a>
            </div>
          </div>

          <img
            src={HERO_IMAGE}
            alt="Fresh heirloom vegetables and herbs prepared on a minimalist table"
            className="landing-hero-img"
          />
        </section>

        <section id="experience" className="benefits-grid">
          <div>
            <Clock size={20} strokeWidth={1.6} color="#c65d48" />
            <h3 style={{ fontSize: '1.45rem', margin: '0.85rem 0 0.5rem' }}>Quiet Urgency</h3>
            <p style={{ fontSize: '0.95rem', color: 'var(--charcoal)' }}>
              Log ingredients in seconds with expiry presets. Pantry Noir surfaces what needs your
              attention today without noisy alerts.
            </p>
          </div>
          <div>
            <Sparkles size={20} strokeWidth={1.6} color="#d6a34a" />
            <h3 style={{ fontSize: '1.45rem', margin: '0.85rem 0 0.5rem' }}>Rescue-First Recipes</h3>
            <p style={{ fontSize: '0.95rem', color: 'var(--charcoal)' }}>
              Every recipe is ranked by weighted urgency score so dishes using your most perishable
              ingredients naturally rise to the top.
            </p>
          </div>
          <div>
            <Leaf size={20} strokeWidth={1.6} color="#82917a" />
            <h3 style={{ fontSize: '1.45rem', margin: '0.85rem 0 0.5rem' }}>Measured Impact</h3>
            <p style={{ fontSize: '0.95rem', color: 'var(--charcoal)' }}>
              Deduct exact quantities when you cook and watch your rescue rate grow across an
              editorial history of every meal saved.
            </p>
          </div>
        </section>

        <section style={{ padding: '4.5rem 0 5.5rem', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', flexWrap: 'wrap', gap: '2rem' }}>
          <div style={{ maxWidth: '58ch' }}>
            <span className="eyebrow">The Philosophy</span>
            <h2 style={{ fontSize: 'clamp(2rem, 3.6vw, 2.9rem)', marginTop: '0.75rem' }}>
              A thoughtful kitchen doesn&apos;t start at the grocery store — it starts with what you already own.
            </h2>
          </div>
          <Link to="/auth?mode=register" className="btn btn-accent">
            Open Your Pantry <ArrowRight size={15} />
          </Link>
        </section>
      </main>
    </div>
  );
}
