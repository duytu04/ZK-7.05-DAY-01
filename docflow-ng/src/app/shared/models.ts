export interface DashboardSummary {
  statuses: Record<string, number>;
  types: Record<string, number>;
}

export interface DocumentSummary {
  id: number;
  title: string;
  referenceNumber: string;
  status: string;
  type: string;
  createdAt?: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  size: number;
  number: number;
}
