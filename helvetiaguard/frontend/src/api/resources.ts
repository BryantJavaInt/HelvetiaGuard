import apiClient from './client';
import type {
  Customer, Account, Transaction, Alert,
  RiskAssessment, AuditLog, DashboardSummary,
} from '../types';

export const customerApi = {
  list: () => apiClient.get<Customer[]>('/customers'),
  get: (id: number) => apiClient.get<Customer>(`/customers/${id}`),
  create: (data: Omit<Customer, 'id' | 'createdAt'>) =>
    apiClient.post<Customer>('/customers', data),
};

export const accountApi = {
  list: () => apiClient.get<Account[]>('/accounts'),
  get: (id: number) => apiClient.get<Account>(`/accounts/${id}`),
  create: (data: { customerId: number; ibanLikeReference: string; currency: string; initialBalance?: number }) =>
    apiClient.post<Account>('/accounts', data),
};

export const transactionApi = {
  list: () => apiClient.get<Transaction[]>('/transactions'),
  get: (id: number) => apiClient.get<Transaction>(`/transactions/${id}`),
  create: (data: {
    accountId: number; type: string; amount: number; currency: string;
    destinationCountry?: string; counterpartyName?: string;
    channel: string; description?: string;
  }) => apiClient.post<Transaction>('/transactions', data),
};

export const alertApi = {
  list: () => apiClient.get<Alert[]>('/alerts'),
  get: (id: number) => apiClient.get<Alert>(`/alerts/${id}`),
  updateStatus: (id: number, status: string, reason?: string, assignedTo?: string) =>
    apiClient.patch<Alert>(`/alerts/${id}/status`, { status, reason, assignedTo }),
};

export const riskApi = {
  assessments: () => apiClient.get<RiskAssessment[]>('/risk/assessments'),
  evaluate: (transactionId: number) =>
    apiClient.post<RiskAssessment>(`/risk/evaluate/${transactionId}`),
};

export const auditApi = {
  list: () => apiClient.get<AuditLog[]>('/audit'),
};

export const dashboardApi = {
  summary: () => apiClient.get<DashboardSummary>('/dashboard/summary'),
};
