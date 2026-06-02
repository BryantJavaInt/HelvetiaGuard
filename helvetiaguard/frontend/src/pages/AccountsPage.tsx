import React, { useEffect, useState, FormEvent } from 'react';
import { accountApi } from '../api/resources';
import type { Account } from '../types';

export default function AccountsPage() {
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ customerId: '', ibanLikeReference: '', currency: 'CHF', initialBalance: '' });
  const [formError, setFormError] = useState('');

  async function load() {
    try {
      const { data } = await accountApi.list();
      setAccounts(data);
    } catch {
      setError('Failed to load accounts');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setFormError('');
    try {
      await accountApi.create({
        customerId: Number(form.customerId),
        ibanLikeReference: form.ibanLikeReference,
        currency: form.currency,
        initialBalance: form.initialBalance ? Number(form.initialBalance) : undefined,
      });
      setShowForm(false);
      setForm({ customerId: '', ibanLikeReference: '', currency: 'CHF', initialBalance: '' });
      load();
    } catch {
      setFormError('Could not create account.');
    }
  }

  const STATUS_COLOR: Record<string, string> = { ACTIVE: '#27ae60', FROZEN: '#f39c12', CLOSED: '#c0392b' };

  return (
    <div>
      <div style={styles.header}>
        <h2 style={styles.title}>Accounts</h2>
        <button style={styles.btn} onClick={() => setShowForm(v => !v)}>
          {showForm ? 'Cancel' : '+ New Account'}
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleSubmit} style={styles.form}>
          <input style={styles.input} placeholder="Customer ID" type="number" value={form.customerId} onChange={e => setForm({ ...form, customerId: e.target.value })} required />
          <input style={styles.input} placeholder="IBAN-like reference" value={form.ibanLikeReference} onChange={e => setForm({ ...form, ibanLikeReference: e.target.value })} required maxLength={34} />
          <select style={styles.input} value={form.currency} onChange={e => setForm({ ...form, currency: e.target.value })}>
            <option>CHF</option><option>EUR</option><option>USD</option><option>GBP</option>
          </select>
          <input style={styles.input} placeholder="Initial balance (optional)" type="number" step="0.01" value={form.initialBalance} onChange={e => setForm({ ...form, initialBalance: e.target.value })} />
          {formError && <p style={styles.err}>{formError}</p>}
          <button style={styles.btn} type="submit">Create</button>
        </form>
      )}

      {loading ? <p>Loading…</p> : error ? <p style={{ color: '#c0392b' }}>{error}</p> : (
        <table style={styles.table}>
          <thead>
            <tr>{['ID', 'Customer', 'IBAN Reference', 'Currency', 'Balance', 'Status', 'Created'].map(h => <th key={h} style={styles.th}>{h}</th>)}</tr>
          </thead>
          <tbody>
            {accounts.map(a => (
              <tr key={a.id}>
                <td style={styles.td}>{a.id}</td>
                <td style={styles.td}>{a.customerName}</td>
                <td style={styles.td}><code>{a.ibanLikeReference}</code></td>
                <td style={styles.td}>{a.currency}</td>
                <td style={styles.td}>{Number(a.balance).toLocaleString()}</td>
                <td style={{ ...styles.td, color: STATUS_COLOR[a.status], fontWeight: 600 }}>{a.status}</td>
                <td style={styles.td}>{new Date(a.createdAt).toLocaleDateString()}</td>
              </tr>
            ))}
            {accounts.length === 0 && <tr><td colSpan={7} style={{ ...styles.td, color: '#999' }}>No accounts yet</td></tr>}
          </tbody>
        </table>
      )}
    </div>
  );
}

const styles: Record<string, React.CSSProperties> = {
  header: { display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem' },
  title: { margin: 0, fontSize: '1.5rem', fontWeight: 700, color: '#1a1a2e' },
  form: { background: '#fff', padding: '1.25rem', borderRadius: 8, boxShadow: '0 1px 4px rgba(0,0,0,0.08)', display: 'flex', flexDirection: 'column', gap: '0.75rem', marginBottom: '1.5rem', maxWidth: 400 },
  input: { padding: '0.6rem 0.8rem', border: '1px solid #ddd', borderRadius: 4, fontSize: '0.9rem' },
  btn: { padding: '0.6rem 1.2rem', background: '#1a1a2e', color: '#fff', border: 'none', borderRadius: 4, cursor: 'pointer', fontWeight: 600, fontSize: '0.9rem' },
  err: { color: '#c0392b', fontSize: '0.85rem', margin: 0 },
  table: { background: '#fff', width: '100%', borderCollapse: 'collapse', borderRadius: 8, boxShadow: '0 1px 4px rgba(0,0,0,0.08)', fontSize: '0.875rem' },
  th: { textAlign: 'left', padding: '0.75rem 1rem', borderBottom: '2px solid #eee', fontWeight: 600, color: '#555' },
  td: { padding: '0.75rem 1rem', borderBottom: '1px solid #f0f0f0' },
};
