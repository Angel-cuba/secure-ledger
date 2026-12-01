export interface TransactionRequest {
  amount: number;
  currency: string;
  description: string;
  counterpartyIban: string;
}

export interface TransactionResponse {
  id: number;
  amount: number;
  currency: string;
  description: string;
  counterpartyIban: string;
  createdAt: string;
}

export type TransactionSortField = "createdAt" | "amount";

export type SortDirection = "asc" | "desc";

export type TransactionSort = `${TransactionSortField},${SortDirection}`;

export interface TransactionQueryParams {
  page?: number;
  size?: number;
  sort?: TransactionSort;
  startDate?: string;
  endDate?: string;
}
