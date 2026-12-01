import api from "./api";

import type { PageResponse } from "../types/api";

import type {
  TransactionRequest,
  TransactionResponse,
  TransactionQueryParams,
} from "../types/transaction";

export const transactionService = {
  async createTransaction(
    request: TransactionRequest,
  ): Promise<TransactionResponse> {
    const response = await api.post<TransactionResponse>(
      "/transactions",
      request,
    );

    return response.data;
  },

  async getTransactions(
    params: TransactionQueryParams = {},
  ): Promise<PageResponse<TransactionResponse>> {
    const response = await api.get<PageResponse<TransactionResponse>>(
      "/transactions",
      { params },
    );

    return response.data;
  },
};
