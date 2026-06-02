export interface TokenResponse {
  token: string;
  email: string;
  role: string;
}

export interface Customer {
  id: number;
  externalReference: string;
  fullName: string;
  country: string;
  riskProfile: 'LOW' | 'MEDIUM' | 'HIGH';
  createdAt: string;
}

export interface Account {
  id: number;
  customerId: number;
  customerName: string;
  ibanLikeReference: string;
  currency: 'CHF' | 'EUR' | 'USD' | 'GBP';
  balance: number;
  status: 'ACTIVE' | 'FROZEN' | 'CLOSED';
  createdAt: string;
}

export interface Transaction {
  id: number;
  accountId: number;
  accountIban: string;
  type: 'INCOMING' | 'OUTGOING';
  amount: number;
  currency: string;
  destinationCountry?: string;
  counterpartyName?: string;
  channel: 'CARD' | 'TRANSFER' | 'CASH' | 'ONLINE';
  description?: string;
  occurredAt: string;
  createdAt: string;
}

export interface Alert {
  id: number;
  transactionId: number;
  transactionAmount: number;
  riskAssessmentId: number;
  riskScore: number;
  riskLevel: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  status: 'OPEN' | 'IN_REVIEW' | 'ESCALATED' | 'CLOSED' | 'FALSE_POSITIVE';
  reason?: string;
  assignedTo?: string;
  createdAt: string;
  updatedAt: string;
}

export interface RiskAssessment {
  id: number;
  transactionId: number;
  score: number;
  level: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  explanations: string;
  createdAt: string;
}

export interface AuditLog {
  id: number;
  actorEmail: string;
  action: string;
  entityType: string;
  entityId: string;
  previousValue?: string;
  newValue?: string;
  createdAt: string;
}

export interface DashboardSummary {
  totalTransactions: number;
  openAlerts: number;
  highRiskAlerts: number;
  criticalAlerts: number;
  riskDistribution: Record<string, number>;
  recentTransactions: Transaction[];
  recentAlerts: Alert[];
}
