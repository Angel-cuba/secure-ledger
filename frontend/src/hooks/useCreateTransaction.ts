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
      if (
        !authStore.hasValidSession() ||
        authStore.userId !== variables.userId ||
        authStore.accessToken !== variables.accessToken
      ) {
        return;
      }

      await queryClient.invalidateQueries({
        queryKey: ["transactions", variables.userId],
      });
    },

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
