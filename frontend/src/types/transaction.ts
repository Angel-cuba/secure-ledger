export interface ITransactionRequest {
  amount: string;
  currency: string;
  description: string;
  counterpartyIban: string;
}

export interface ITransactionResponse {
  id: number;
  amount: number;
  amountExact?: string;
  currency: string;
  description: string;
  counterpartyIban: string;
  createdAt: string;
}

export type TransactionSortField = "createdAt" | "amount";

export type SortDirection = "asc" | "desc";

export type TransactionSort = `${TransactionSortField},${SortDirection}`;

export interface ITransactionDateRange {
  startDate: string;
  endDate: string;
}

export interface ITransactionQueryParams {
  page?: number;
  size?: number;
  sort?: TransactionSort;
  startDate?: string;
  endDate?: string;
}
