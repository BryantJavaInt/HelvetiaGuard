import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { alertApi } from '../api/resources';
import type { Alert } from '../types';

const RISK_COLOR: Record<string, string> = { LOW: '#27ae60', MEDIUM: '#f39c12', HIGH: '#e67e22', CRITICAL: '#c0392b' };
const STATUS_COLOR: Record<string, string> = { OPEN: '#e67e22', IN_REVIEW: '#2980b9', ESCALATED: '#8e44ad', CLOSED: '#27ae60', FALSE_POSITIVE: '#95a5a6' };

export default function AlertsPage() {
  const [alerts, setAlerts] = useState<Alert[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    alertApi.list()
      .then(r => setAlerts(r.data))
      .catch(() => setError('Failed to load alerts'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <h2 style={styles.title}>Alerts</h2>
      {loading ? <p>Loading…</p> : error ? <p style={{ color: '#c0392b' }}>{error}</p> : (
        <table style={styles.table}>
          <thead>
            <tr>{['ID', 'Tx ID', 'Amount', 'Risk Level', 'Score', 'Status', 'Created', 'Actions'].map(h => <th key={h} style={styles.th}>{h}</th>)}</tr>
          </thead>
          <tbody>
            {alerts.map(a => (
              <tr key={a.id}>
                <td style={styles.td}>#{a.id}</td>
                <td style={styles.td}>#{a.transactionId}</td>
                <td style={styles.td}>{Number(a.transactionAmount).toLocaleString()}</td>
                <td style={{ ...styles.td, color: RISK_COLOR[a.riskLevel], fontWeight: 600 }}>{a.riskLevel}</td>
                <td style={styles.td}>{a.riskScore}</td>
                <td style={{ ...styles.td, color: STATUS_COLOR[a.status], fontWeight: 600 }}>{a.status}</td>
                <td style={styles.td}>{new Date(a.createdAt).toLocaleDateString()}</td>
                <td style={styles.td}>
                  <Link to={`/alerts/${a.id}`} style={styles.link}>View</Link>
                </td>
              </tr>
            ))}
            {alerts.length === 0 && <tr><td colSpan={8} style={{ ...styles.td, color: '#999' }}>No alerts</td></tr>}
          </tbody>
        </table>
      )}
    </div>
  );
}

const styles: Record<string, React.CSSProperties> = {
  title: { margin: '0 0 1.5rem', fontSize: '1.5rem', fontWeight: 700, color: '#1a1a2e' },
  table: { background: '#fff', width: '100%', borderCollapse: 'collapse', borderRadius: 8, boxShadow: '0 1px 4px rgba(0,0,0,0.08)', fontSize: '0.875rem' },
  th: { textAlign: 'left', padding: '0.75rem 1rem', borderBottom: '2px solid #eee', fontWeight: 600, color: '#555' },
  td: { padding: '0.75rem 1rem', borderBottom: '1px solid #f0f0f0' },
  link: { color: '#1a1a2e', fontWeight: 600, textDecoration: 'underline' },
};
