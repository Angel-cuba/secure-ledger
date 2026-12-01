import { computed, type Ref } from "vue";
import { useQuery } from "@tanstack/vue-query";

import { useAuthStore } from "../stores/authStore";
import { transactionService } from "../services/transactionService";

import type { ITransactionQueryParams } from "../types/transaction";

export function useTransactions(params: Ref<ITransactionQueryParams>) {
  const authStore = useAuthStore();

  const queryKey = computed(
    () => ["transactions", authStore.userId, { ...params.value }] as const,
  );

  const enabled = computed(
    () => authStore.isAuthenticated && authStore.userId !== null,
  );

  return useQuery({
    queryKey,

    queryFn: ({ queryKey, signal }) => {
      const [, , queryParams] = queryKey;

      return transactionService.getTransactions(queryParams, signal);
    },

    enabled,
  });
}
