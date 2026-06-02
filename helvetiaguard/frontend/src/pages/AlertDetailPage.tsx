import React, { useEffect, useState, FormEvent } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { alertApi } from '../api/resources';
import type { Alert } from '../types';

const RISK_COLOR: Record<string, string> = { LOW: '#27ae60', MEDIUM: '#f39c12', HIGH: '#e67e22', CRITICAL: '#c0392b' };

export default function AlertDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [alert, setAlert] = useState<Alert | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [newStatus, setNewStatus] = useState('');
  const [reason, setReason] = useState('');
  const [assignedTo, setAssignedTo] = useState('');
  const [updateError, setUpdateError] = useState('');
  const [updateSuccess, setUpdateSuccess] = useState('');

  useEffect(() => {
    alertApi.get(Number(id))
      .then(r => { setAlert(r.data); setNewStatus(r.data.status); })
      .catch(() => setError('Alert not found'))
      .finally(() => setLoading(false));
  }, [id]);

  async function handleStatusUpdate(e: FormEvent) {
    e.preventDefault();
    setUpdateError('');
    setUpdateSuccess('');
    try {
      const { data } = await alertApi.updateStatus(Number(id), newStatus, reason || undefined, assignedTo || undefined);
      setAlert(data);
      setUpdateSuccess('Status updated successfully.');
    } catch {
      setUpdateError('Failed to update status.');
    }
  }

  if (loading) return <p>Loading…</p>;
  if (error || !alert) return (
    <div>
      <button style={styles.back} onClick={() => navigate(-1)}>← Back</button>
      <p style={{ color: '#c0392b' }}>{error || 'Alert not found'}</p>
    </div>
  );

  return (
    <div>
      <button style={styles.back} onClick={() => navigate(-1)}>← Back to Alerts</button>
      <h2 style={styles.title}>Alert #{alert.id}</h2>

      <div style={styles.grid}>
        <div style={styles.card}>
          <h3 style={styles.cardTitle}>Alert Details</h3>
          <Row label="Transaction ID" value={`#${alert.transactionId}`} />
          <Row label="Transaction Amount" value={`${Number(alert.transactionAmount).toLocaleString()}`} />
          <Row label="Risk Assessment ID" value={`#${alert.riskAssessmentId}`} />
          <Row label="Risk Score" value={String(alert.riskScore)} />
          <Row label="Risk Level" value={alert.riskLevel} color={RISK_COLOR[alert.riskLevel]} />
          <Row label="Current Status" value={alert.status} />
          <Row label="Reason" value={alert.reason ?? '—'} />
          <Row label="Assigned To" value={alert.assignedTo ?? 'Unassigned'} />
          <Row label="Created" value={new Date(alert.createdAt).toLocaleString()} />
          <Row label="Last Updated" value={new Date(alert.updatedAt).toLocaleString()} />
        </div>

        <div style={styles.card}>
          <h3 style={styles.cardTitle}>Update Status</h3>
          <form onSubmit={handleStatusUpdate} style={styles.form}>
            <label style={styles.label}>New Status</label>
            <select style={styles.input} value={newStatus} onChange={e => setNewStatus(e.target.value)}>
              {['OPEN', 'IN_REVIEW', 'ESCALATED', 'CLOSED', 'FALSE_POSITIVE'].map(s => (
                <option key={s}>{s}</option>
              ))}
            </select>
            <label style={styles.label}>Reason (optional)</label>
            <textarea style={{ ...styles.input, height: 80, resize: 'vertical' }} value={reason} onChange={e => setReason(e.target.value)} />
            <label style={styles.label}>Assign to (email, optional)</label>
            <input style={styles.input} type="email" value={assignedTo} onChange={e => setAssignedTo(e.target.value)} />
            {updateError && <p style={styles.err}>{updateError}</p>}
            {updateSuccess && <p style={styles.success}>{updateSuccess}</p>}
            <button style={styles.btn} type="submit">Update</button>
          </form>
        </div>
      </div>
    </div>
  );
}

function Row({ label, value, color }: { label: string; value: string; color?: string }) {
  return (
    <div style={{ display: 'flex', justifyContent: 'space-between', padding: '0.5rem 0', borderBottom: '1px solid #f0f0f0' }}>
      <span style={{ color: '#777', fontSize: '0.875rem' }}>{label}</span>
      <span style={{ fontWeight: 600, fontSize: '0.875rem', color: color ?? '#1a1a2e' }}>{value}</span>
    </div>
  );
}

const styles: Record<string, React.CSSProperties> = {
  back: { background: 'none', border: 'none', cursor: 'pointer', color: '#1a1a2e', fontWeight: 600, marginBottom: '1rem', padding: 0, fontSize: '0.9rem' },
  title: { margin: '0 0 1.5rem', fontSize: '1.5rem', fontWeight: 700, color: '#1a1a2e' },
  grid: { display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1.5rem' },
  card: { background: '#fff', padding: '1.5rem', borderRadius: 8, boxShadow: '0 1px 4px rgba(0,0,0,0.08)' },
  cardTitle: { margin: '0 0 1rem', fontSize: '1rem', fontWeight: 700, color: '#1a1a2e' },
  form: { display: 'flex', flexDirection: 'column', gap: '0.75rem' },
  label: { fontWeight: 600, fontSize: '0.85rem', color: '#333' },
  input: { padding: '0.6rem 0.8rem', border: '1px solid #ddd', borderRadius: 4, fontSize: '0.9rem' },
  btn: { padding: '0.75rem', background: '#1a1a2e', color: '#fff', border: 'none', borderRadius: 4, cursor: 'pointer', fontWeight: 700, fontSize: '0.95rem' },
  err: { color: '#c0392b', fontSize: '0.85rem', margin: 0 },
  success: { color: '#27ae60', fontSize: '0.85rem', margin: 0 },
};
