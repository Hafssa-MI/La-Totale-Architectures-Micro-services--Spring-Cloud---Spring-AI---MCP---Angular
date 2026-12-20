export type CreditStatus = 'PENDING' | 'ACCEPTED' | 'REFUSED';

export interface CreditRequest {
  reference: string;
  customerUsername?: string;
  amount: number;
  durationMonths: number;
  status: CreditStatus;
  channel: 'ANGULAR' | 'TELEGRAM';
  createdAt: string;
  decidedAt?: string;
  decisionReason?: string;
  decidedBy?: string;
}

export interface Stats {
  pending: number;
  accepted: number;
  refused: number;
  avgDecisionDelaySeconds: number | null;
}

export interface AppNotification {
  id: number;
  reference: string;
  status: string;
  message: string;
  createdAt: string;
  read: boolean;
}

export interface LinkCode {
  code: string;
  expiresAt: string;
}
