import React from 'react';

export function UrgencyBadge({ level, daysRemaining }) {
  const normalized = (level || 'FRESH').toUpperCase();
  const cls =
    normalized === 'CRITICAL'
      ? 'urgency-critical'
      : normalized === 'WARNING'
      ? 'urgency-warning'
      : normalized === 'EXPIRED'
      ? 'urgency-expired'
      : 'urgency-fresh';

  let label = normalized;
  if (typeof daysRemaining === 'number') {
    if (daysRemaining < 0) label = 'Expired';
    else if (daysRemaining === 0) label = 'Today';
    else if (daysRemaining === 1) label = 'Tomorrow';
    else label = `${daysRemaining} days`;
  }

  return <span className={`urgency-tag ${cls}`}>{label}</span>;
}
