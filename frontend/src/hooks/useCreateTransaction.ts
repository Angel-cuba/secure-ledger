import { useMutation } from "@tanstack/vue-query";

import { useAuthStore } from "../stores/authStore";
import { queryClient } from "../services/queryClient";
import { transactionService } from "../services/transactionService";

import type { ITransactionRequest } from "../types/transaction";

interface CreateTransactionVariables {
  request: ITransactionRequest;
  userId: string;
  accessToken: string;
}

export function useCreateTransaction() {
  const authStore = useAuthStore();

  const mutation = useMutation({
    mutationKey: ["transactions", "create"],

    mutationFn: async (variables: CreateTransactionVariables) => {
      // Recheck the original session in case the mutation was queued before it ran.
      if (
        !authStore.hasValidSession() ||
        authStore.userId !== variables.userId ||
        authStore.accessToken !== variables.accessToken
      ) {
        throw new Error("The authentication session has changed.");
      }

      return transactionService.createTransaction(variables.request);
    },

    onSuccess: async (_transaction, variables) => {
      // A response can arrive after logout or a new sign-in, even for the same user.
      if (
        !authStore.hasValidSession() ||
        authStore.userId !== variables.userId ||
        authStore.accessToken !== variables.accessToken
      ) {
        return;
      }

      // The key prefix invalidates all cached pages and filters for this user.
      // Wait for active history refreshes to settle before reporting the save.
      await queryClient.invalidateQueries({
        queryKey: ["transactions", variables.userId],
      });
    },

    // A timed-out request may have saved the transaction. Retrying can create a duplicate.
    retry: false,
  });

  function createTransaction(request: ITransactionRequest) {
    authStore.clearExpiredSession();

    const userId = authStore.userId;
    const accessToken = authStore.accessToken;

    if (
      !authStore.hasValidSession() ||
      userId === null ||
      accessToken === null
    ) {
      throw new Error("Authentication is required.");
    }

    return mutation.mutateAsync({
      request,
      userId,
      accessToken,
    });
  }

  return {
    createTransaction,
    isPending: mutation.isPending,
    isError: mutation.isError,
    error: mutation.error,
    reset: mutation.reset,
  };
}
