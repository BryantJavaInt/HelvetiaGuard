import React, { useEffect, useState, FormEvent } from 'react';
import { transactionApi } from '../api/resources';
import type { Transaction } from '../types';

export default function TransactionsPage() {
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({
    accountId: '', type: 'OUTGOING', amount: '', currency: 'CHF',
    destinationCountry: '', counterpartyName: '', channel: 'TRANSFER', description: '',
  });
  const [formError, setFormError] = useState('');

  async function load() {
    try {
      const { data } = await transactionApi.list();
      setTransactions(data);
    } catch {
      setError('Failed to load transactions');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setFormError('');
    try {
      await transactionApi.create({
        accountId: Number(form.accountId),
        type: form.type,
        amount: Number(form.amount),
        currency: form.currency,
        destinationCountry: form.destinationCountry || undefined,
        counterpartyName: form.counterpartyName || undefined,
        channel: form.channel,
        description: form.description || undefined,
      });
      setShowForm(false);
      load();
    } catch {
      setFormError('Could not submit transaction.');
    }
  }

  const TYPE_COLOR: Record<string, string> = { INCOMING: '#27ae60', OUTGOING: '#c0392b' };

  return (
    <div>
      <div style={styles.header}>
        <h2 style={styles.title}>Transactions</h2>
        <button style={styles.btn} onClick={() => setShowForm(v => !v)}>
          {showForm ? 'Cancel' : '+ New Transaction'}
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleSubmit} style={styles.form}>
          <input style={styles.input} placeholder="Account ID" type="number" value={form.accountId} onChange={e => setForm({ ...form, accountId: e.target.value })} required />
          <select style={styles.input} value={form.type} onChange={e => setForm({ ...form, type: e.target.value })}>
            <option>OUTGOING</option><option>INCOMING</option>
          </select>
          <input style={styles.input} placeholder="Amount" type="number" step="0.01" value={form.amount} onChange={e => setForm({ ...form, amount: e.target.value })} required />
          <select style={styles.input} value={form.currency} onChange={e => setForm({ ...form, currency: e.target.value })}>
            <option>CHF</option><option>EUR</option><option>USD</option><option>GBP</option>
          </select>
          <input style={styles.input} placeholder="Destination country (optional, ISO 2)" value={form.destinationCountry} onChange={e => setForm({ ...form, destinationCountry: e.target.value })} maxLength={3} />
          <input style={styles.input} placeholder="Counterparty name (optional)" value={form.counterpartyName} onChange={e => setForm({ ...form, counterpartyName: e.target.value })} />
          <select style={styles.input} value={form.channel} onChange={e => setForm({ ...form, channel: e.target.value })}>
            <option>TRANSFER</option><option>CARD</option><option>CASH</option><option>ONLINE</option>
          </select>
          <input style={styles.input} placeholder="Description (optional)" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} />
          {formError && <p style={styles.err}>{formError}</p>}
          <button style={styles.btn} type="submit">Submit</button>
        </form>
      )}

      {loading ? <p>Loading…</p> : error ? <p style={{ color: '#c0392b' }}>{error}</p> : (
        <table style={styles.table}>
          <thead>
            <tr>{['ID', 'IBAN', 'Type', 'Amount', 'Currency', 'Channel', 'Dest. Country', 'Date'].map(h => <th key={h} style={styles.th}>{h}</th>)}</tr>
          </thead>
          <tbody>
            {transactions.map(t => (
              <tr key={t.id}>
                <td style={styles.td}>{t.id}</td>
                <td style={styles.td}><code style={{ fontSize: '0.8rem' }}>{t.accountIban}</code></td>
                <td style={{ ...styles.td, color: TYPE_COLOR[t.type], fontWeight: 600 }}>{t.type}</td>
                <td style={styles.td}>{Number(t.amount).toLocaleString()}</td>
                <td style={styles.td}>{t.currency}</td>
                <td style={styles.td}>{t.channel}</td>
                <td style={styles.td}>{t.destinationCountry ?? '—'}</td>
                <td style={styles.td}>{new Date(t.occurredAt).toLocaleDateString()}</td>
              </tr>
            ))}
            {transactions.length === 0 && <tr><td colSpan={8} style={{ ...styles.td, color: '#999' }}>No transactions yet</td></tr>}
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
