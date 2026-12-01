<script setup lang="ts">
import { computed, ref } from "vue";

import DashboardLayout from "../components/layout/DashboardLayout.vue";
import TransactionTable from "../components/transactions/TransactionTable.vue";
import QueryState from "../components/ui/QueryState.vue";
import CustomButton from "../components/ui/CustomButton.vue";

import { useTransactions } from "../hooks/useTransactions";
import { getApiError } from "../utils/apiError";

import type { ITransactionQueryParams } from "../types/transaction";

const queryParams = ref<ITransactionQueryParams>({
  page: 0,
  size: 10,
  sort: "createdAt,desc",
});

const { data, error, isPending, isError, isFetching, refetch } =
  useTransactions(queryParams);

const transactions = computed(() => data.value?.content ?? []);

const totalTransactions = computed(() => data.value?.totalElements ?? 0);

const queryError = computed(() =>
  error.value ? getApiError(error.value) : null,
);
</script>

<template>
  <DashboardLayout
    title="Transactions"
    subtitle="Record and review your financial transactions."
  >
    <section
      aria-labelledby="transaction-history-title"
      class="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white"
    >
      <!-- Section header -->
      <div
        class="flex flex-wrap items-center justify-between gap-4 border-b border-slate-200 px-5 py-5 sm:px-6"
      >
        <div>
          <h2
            id="transaction-history-title"
            class="text-base font-semibold text-slate-900"
          >
            Transaction history
          </h2>

          <p class="mt-1 text-sm text-slate-500">
            Review your recorded transactions.
          </p>
        </div>

        <span
          v-if="data && !isError"
          class="text-sm tabular-nums text-slate-500"
        >
          {{ totalTransactions }}
          {{ totalTransactions === 1 ? "transaction" : "transactions" }}
        </span>
      </div>

      <!-- Initial loading -->
      <QueryState
        v-if="isPending"
        state="loading"
        title="Loading transactions"
        description="Retrieving your transaction history."
      />

      <!-- API error -->
      <QueryState
        v-else-if="isError"
        state="error"
        :title="queryError?.title ?? 'Unable to load transactions'"
        :description="queryError?.detail"
      >
        <CustomButton
          variant="secondary"
          :loading="isFetching"
          loading-text="Retrying..."
          @click="refetch()"
        >
          Try again
        </CustomButton>
      </QueryState>

      <!-- Empty state -->
      <QueryState
        v-else-if="transactions.length === 0"
        state="empty"
        title="No transactions found"
        description="Your recorded transactions will appear here."
      />

      <!-- Transaction data -->
      <template v-else>
        <TransactionTable :transactions="transactions" />

        <div
          class="flex flex-wrap items-center justify-between gap-3 border-t border-slate-200 px-5 py-4 text-xs text-slate-500 sm:px-6"
        >
          <span>
            Showing {{ transactions.length }} of
            {{ totalTransactions }} transactions
          </span>

          <span v-if="isFetching" role="status"> Updating... </span>
        </div>
      </template>
    </section>
  </DashboardLayout>
</template>
