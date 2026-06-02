import React from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { setToken } from '../api/client';
import type { ReactNode } from 'react';

const navItems = [
  { path: '/dashboard', label: 'Dashboard' },
  { path: '/customers', label: 'Customers' },
  { path: '/accounts', label: 'Accounts' },
  { path: '/transactions', label: 'Transactions' },
  { path: '/alerts', label: 'Alerts' },
];

export default function Layout({ children }: { children: ReactNode }) {
  const { email, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  function handleLogout() {
    setToken(null);
    logout();
    navigate('/login');
  }

  return (
    <div style={styles.shell}>
      <nav style={styles.sidebar}>
        <div style={styles.brand}>
          <span style={styles.brandName}>HelvetiaGuard</span>
          <span style={styles.brandTag}>Risk Platform</span>
        </div>
        <ul style={styles.navList}>
          {navItems.map(item => (
            <li key={item.path}>
              <Link
                to={item.path}
                style={{
                  ...styles.navLink,
                  ...(location.pathname.startsWith(item.path) ? styles.navLinkActive : {}),
                }}
              >
                {item.label}
              </Link>
            </li>
          ))}
        </ul>
        <div style={styles.footer}>
          <span style={styles.emailLabel}>{email}</span>
          <button style={styles.logoutBtn} onClick={handleLogout}>Sign out</button>
        </div>
      </nav>
      <main style={styles.main}>{children}</main>
    </div>
  );
}

const styles: Record<string, React.CSSProperties> = {
  shell: { display: 'flex', minHeight: '100vh', fontFamily: "'Inter', 'Segoe UI', sans-serif" },
  sidebar: { width: 220, background: '#1a1a2e', color: '#fff', display: 'flex', flexDirection: 'column', padding: '1.5rem 0' },
  brand: { padding: '0 1.5rem 1.5rem', borderBottom: '1px solid rgba(255,255,255,0.1)' },
  brandName: { display: 'block', fontWeight: 800, fontSize: '1.1rem', letterSpacing: '0.02em' },
  brandTag: { display: 'block', fontSize: '0.72rem', color: 'rgba(255,255,255,0.5)', marginTop: 2 },
  navList: { listStyle: 'none', margin: '1rem 0', padding: 0, flex: 1 },
  navLink: { display: 'block', padding: '0.65rem 1.5rem', color: 'rgba(255,255,255,0.7)', textDecoration: 'none', fontSize: '0.9rem', transition: 'background 0.15s' },
  navLinkActive: { background: 'rgba(255,255,255,0.12)', color: '#fff', fontWeight: 600 },
  footer: { padding: '1rem 1.5rem', borderTop: '1px solid rgba(255,255,255,0.1)' },
  emailLabel: { display: 'block', fontSize: '0.75rem', color: 'rgba(255,255,255,0.5)', marginBottom: '0.5rem', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' },
  logoutBtn: { background: 'transparent', border: '1px solid rgba(255,255,255,0.3)', color: 'rgba(255,255,255,0.7)', padding: '0.4rem 0.8rem', borderRadius: 4, cursor: 'pointer', fontSize: '0.8rem', width: '100%' },
  main: { flex: 1, background: '#f4f6f9', padding: '2rem', overflowY: 'auto' },
};
