import React, { useEffect, useState, FormEvent } from 'react';
import { customerApi } from '../api/resources';
import type { Customer } from '../types';

export default function CustomersPage() {
  const [customers, setCustomers] = useState<Customer[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ externalReference: '', fullName: '', country: '', riskProfile: 'LOW' as Customer['riskProfile'] });
  const [formError, setFormError] = useState('');

  async function load() {
    try {
      const { data } = await customerApi.list();
      setCustomers(data);
    } catch {
      setError('Failed to load customers');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setFormError('');
    try {
      await customerApi.create(form);
      setShowForm(false);
      setForm({ externalReference: '', fullName: '', country: '', riskProfile: 'LOW' });
      load();
    } catch {
      setFormError('Could not create customer. Reference may already exist.');
    }
  }

  const RISK_COLOR: Record<string, string> = { LOW: '#27ae60', MEDIUM: '#f39c12', HIGH: '#c0392b' };

  return (
    <div>
      <div style={styles.header}>
        <h2 style={styles.title}>Customers</h2>
        <button style={styles.btn} onClick={() => setShowForm(v => !v)}>
          {showForm ? 'Cancel' : '+ New Customer'}
        </button>
      </div>

      {showForm && (
        <form onSubmit={handleSubmit} style={styles.form}>
          <input style={styles.input} placeholder="External reference" value={form.externalReference} onChange={e => setForm({ ...form, externalReference: e.target.value })} required />
          <input style={styles.input} placeholder="Full name" value={form.fullName} onChange={e => setForm({ ...form, fullName: e.target.value })} required />
          <input style={styles.input} placeholder="Country (ISO 2/3)" value={form.country} onChange={e => setForm({ ...form, country: e.target.value })} required maxLength={3} />
          <select style={styles.input} value={form.riskProfile} onChange={e => setForm({ ...form, riskProfile: e.target.value as Customer['riskProfile'] })}>
            <option>LOW</option><option>MEDIUM</option><option>HIGH</option>
          </select>
          {formError && <p style={styles.err}>{formError}</p>}
          <button style={styles.btn} type="submit">Create</button>
        </form>
      )}

      {loading ? <p>Loading…</p> : error ? <p style={{ color: '#c0392b' }}>{error}</p> : (
        <table style={styles.table}>
          <thead>
            <tr>{['ID', 'Reference', 'Name', 'Country', 'Risk Profile', 'Created'].map(h => <th key={h} style={styles.th}>{h}</th>)}</tr>
          </thead>
          <tbody>
            {customers.map(c => (
              <tr key={c.id}>
                <td style={styles.td}>{c.id}</td>
                <td style={styles.td}>{c.externalReference}</td>
                <td style={styles.td}>{c.fullName}</td>
                <td style={styles.td}>{c.country}</td>
                <td style={{ ...styles.td, color: RISK_COLOR[c.riskProfile], fontWeight: 600 }}>{c.riskProfile}</td>
                <td style={styles.td}>{new Date(c.createdAt).toLocaleDateString()}</td>
              </tr>
            ))}
            {customers.length === 0 && <tr><td colSpan={6} style={{ ...styles.td, color: '#999' }}>No customers yet</td></tr>}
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
