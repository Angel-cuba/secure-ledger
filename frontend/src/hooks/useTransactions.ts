import { computed, type Ref } from "vue";
import { useQuery } from "@tanstack/vue-query";

import { useAuthStore } from "../stores/authStore";
import { transactionService } from "../services/transactionService";

import type { ITransactionQueryParams } from "../types/transaction";

export function useTransactions(params: Ref<ITransactionQueryParams>) {
  const authStore = useAuthStore();

  // Cache each user's pages, sort orders, and date ranges separately.
  const queryKey = computed(
    () => ["transactions", authStore.userId, { ...params.value }] as const,
  );

  const enabled = computed(
    () => authStore.isAuthenticated && authStore.userId !== null,
  );

  return useQuery({
    queryKey,

    queryFn: ({ queryKey, signal }) => {
      // Read the parameters from this query's key so the response matches its cache entry.
      const [, , queryParams] = queryKey;

      // Pass the signal to Axios so query cancellation also stops the request.
      return transactionService.getTransactions(queryParams, signal);
    },

    enabled,
  });
}
