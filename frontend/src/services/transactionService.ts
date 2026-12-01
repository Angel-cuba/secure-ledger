import api from "./api";

import type { IPageResponse } from "../types/api";

import type {
  ITransactionRequest,
  ITransactionResponse,
  ITransactionQueryParams,
} from "../types/transaction";

export const transactionService = {
  async createTransaction(
    request: ITransactionRequest,
  ): Promise<ITransactionResponse> {
    const response = await api.post<ITransactionResponse>(
      "/transactions",
      request,
    );

    return response.data;
  },

  async getTransactions(
    params: ITransactionQueryParams = {},
    signal?: AbortSignal,
  ): Promise<IPageResponse<ITransactionResponse>> {
    const response = await api.get<IPageResponse<ITransactionResponse>>(
      "/transactions",
      { params, signal },
    );

    return response.data;
  },
};
