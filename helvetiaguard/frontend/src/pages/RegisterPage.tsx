import React, { useState, FormEvent } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { authApi } from '../api/auth';
import { setToken } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function RegisterPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<'ANALYST' | 'ADMIN'>('ANALYST');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const { data } = await authApi.register(email, password, role);
      setToken(data.token);
      login(data.token, data.email, data.role);
      navigate('/dashboard');
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { detail?: string } } }).response?.data?.detail;
      setError(msg ?? 'Registration failed. Email may already be in use.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div style={styles.container}>
      <div style={styles.card}>
        <h1 style={styles.title}>HelvetiaGuard</h1>
        <p style={styles.subtitle}>Create your analyst account</p>
        <form onSubmit={handleSubmit} style={styles.form}>
          <label style={styles.label}>Email</label>
          <input style={styles.input} type="email" value={email} onChange={e => setEmail(e.target.value)} required />
          <label style={styles.label}>Password (min 8 characters)</label>
          <input style={styles.input} type="password" value={password} onChange={e => setPassword(e.target.value)} required minLength={8} />
          <label style={styles.label}>Role</label>
          <select style={styles.input} value={role} onChange={e => setRole(e.target.value as 'ANALYST' | 'ADMIN')}>
            <option value="ANALYST">Analyst</option>
            <option value="ADMIN">Admin</option>
          </select>
          {error && <p style={styles.error}>{error}</p>}
          <button style={styles.button} type="submit" disabled={loading}>
            {loading ? 'Creating account…' : 'Register'}
          </button>
        </form>
        <p style={styles.link}>Already have an account? <Link to="/login">Sign in</Link></p>
      </div>
    </div>
  );
}

const styles: Record<string, React.CSSProperties> = {
  container: { minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: '#f0f2f5' },
  card: { background: '#fff', padding: '2.5rem', borderRadius: 8, boxShadow: '0 2px 16px rgba(0,0,0,0.1)', width: 360 },
  title: { margin: 0, fontSize: '1.6rem', fontWeight: 700, color: '#1a1a2e' },
  subtitle: { color: '#666', marginBottom: '1.5rem', fontSize: '0.9rem' },
  form: { display: 'flex', flexDirection: 'column', gap: '0.75rem' },
  label: { fontWeight: 600, fontSize: '0.85rem', color: '#333' },
  input: { padding: '0.6rem 0.8rem', border: '1px solid #ddd', borderRadius: 4, fontSize: '0.95rem' },
  button: { marginTop: '0.5rem', padding: '0.75rem', background: '#1a1a2e', color: '#fff', border: 'none', borderRadius: 4, fontWeight: 700, cursor: 'pointer', fontSize: '1rem' },
  error: { color: '#c0392b', fontSize: '0.85rem', margin: 0 },
  link: { marginTop: '1rem', textAlign: 'center', fontSize: '0.85rem', color: '#666' },
};
