import React, { useEffect, useState } from 'react';
import { PieChart, Pie, Cell, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { dashboardApi } from '../api/resources';
import type { DashboardSummary } from '../types';

const RISK_COLORS: Record<string, string> = {
  LOW: '#27ae60',
  MEDIUM: '#f39c12',
  HIGH: '#e67e22',
  CRITICAL: '#c0392b',
};

export default function DashboardPage() {
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    dashboardApi.summary()
      .then(r => setSummary(r.data))
      .catch(() => setError('Failed to load dashboard data'));
  }, []);

  if (error) return <p style={{ color: '#c0392b' }}>{error}</p>;
  if (!summary) return <p>Loading…</p>;

  const pieData = Object.entries(summary.riskDistribution).map(([name, value]) => ({ name, value }));

  return (
    <div>
      <h2 style={styles.pageTitle}>Dashboard</h2>

      <div style={styles.cards}>
        <StatCard label="Total Transactions" value={summary.totalTransactions} color="#1a1a2e" />
        <StatCard label="Open Alerts" value={summary.openAlerts} color="#e67e22" />
        <StatCard label="High-Risk Alerts" value={summary.highRiskAlerts} color="#d35400" />
        <StatCard label="Critical Alerts" value={summary.criticalAlerts} color="#c0392b" />
      </div>

      <div style={styles.row}>
        <div style={styles.chartBox}>
          <h3 style={styles.sectionTitle}>Risk Distribution</h3>
          {pieData.length > 0 ? (
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={pieData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={90} label>
                  {pieData.map(entry => (
                    <Cell key={entry.name} fill={RISK_COLORS[entry.name] ?? '#8884d8'} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <p style={{ color: '#999' }}>No assessments yet.</p>
          )}
        </div>

        <div style={styles.tableBox}>
          <h3 style={styles.sectionTitle}>Recent Alerts</h3>
          <table style={styles.table}>
            <thead>
              <tr>
                <th style={styles.th}>ID</th>
                <th style={styles.th}>Risk</th>
                <th style={styles.th}>Score</th>
                <th style={styles.th}>Status</th>
              </tr>
            </thead>
            <tbody>
              {summary.recentAlerts.map(a => (
                <tr key={a.id}>
                  <td style={styles.td}>#{a.id}</td>
                  <td style={{ ...styles.td, color: RISK_COLORS[a.riskLevel] }}>{a.riskLevel}</td>
                  <td style={styles.td}>{a.riskScore}</td>
                  <td style={styles.td}>{a.status}</td>
                </tr>
              ))}
              {summary.recentAlerts.length === 0 && (
                <tr><td colSpan={4} style={{ ...styles.td, color: '#999' }}>No alerts</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      <div style={styles.tableBox}>
        <h3 style={styles.sectionTitle}>Recent Transactions (last 7 days)</h3>
        <table style={styles.table}>
          <thead>
            <tr>
              <th style={styles.th}>ID</th>
              <th style={styles.th}>IBAN</th>
              <th style={styles.th}>Type</th>
              <th style={styles.th}>Amount</th>
              <th style={styles.th}>Channel</th>
            </tr>
          </thead>
          <tbody>
            {summary.recentTransactions.map(t => (
              <tr key={t.id}>
                <td style={styles.td}>#{t.id}</td>
                <td style={styles.td}>{t.accountIban}</td>
                <td style={styles.td}>{t.type}</td>
                <td style={styles.td}>{t.amount.toLocaleString()} {t.currency}</td>
                <td style={styles.td}>{t.channel}</td>
              </tr>
            ))}
            {summary.recentTransactions.length === 0 && (
              <tr><td colSpan={5} style={{ ...styles.td, color: '#999' }}>No transactions</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

function StatCard({ label, value, color }: { label: string; value: number; color: string }) {
  return (
    <div style={{ ...styles.card, borderTop: `4px solid ${color}` }}>
      <div style={styles.cardValue}>{value}</div>
      <div style={styles.cardLabel}>{label}</div>
    </div>
  );
}

const styles: Record<string, React.CSSProperties> = {
  pageTitle: { marginTop: 0, fontSize: '1.5rem', fontWeight: 700, color: '#1a1a2e', marginBottom: '1.5rem' },
  cards: { display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '1rem', marginBottom: '2rem' },
  card: { background: '#fff', padding: '1.25rem', borderRadius: 8, boxShadow: '0 1px 4px rgba(0,0,0,0.08)' },
  cardValue: { fontSize: '2rem', fontWeight: 800, color: '#1a1a2e' },
  cardLabel: { fontSize: '0.8rem', color: '#888', marginTop: 4 },
  row: { display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', marginBottom: '1.5rem' },
  chartBox: { background: '#fff', padding: '1.25rem', borderRadius: 8, boxShadow: '0 1px 4px rgba(0,0,0,0.08)' },
  tableBox: { background: '#fff', padding: '1.25rem', borderRadius: 8, boxShadow: '0 1px 4px rgba(0,0,0,0.08)', marginBottom: '1rem' },
  sectionTitle: { margin: '0 0 1rem', fontSize: '1rem', fontWeight: 700, color: '#1a1a2e' },
  table: { width: '100%', borderCollapse: 'collapse', fontSize: '0.875rem' },
  th: { textAlign: 'left', padding: '0.6rem', borderBottom: '2px solid #eee', fontWeight: 600, color: '#555' },
  td: { padding: '0.6rem', borderBottom: '1px solid #f0f0f0' },
};
