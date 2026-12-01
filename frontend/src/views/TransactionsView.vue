<script setup lang="ts">
import { computed, ref } from "vue";

import DashboardLayout from "../components/layout/DashboardLayout.vue";
import TransactionTable from "../components/transactions/TransactionTable.vue";
import TransactionForm from "../components/transactions/TransactionForm.vue";
import QueryState from "../components/ui/QueryState.vue";
import CustomButton from "../components/ui/CustomButton.vue";
import CustomModal from "../components/ui/CustomModal.vue";
import FeedbackMessage from "../components/ui/FeedbackMessage.vue";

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

// The table will shows one page. The total counts transactions across all pages.
const totalTransactions = computed(() => data.value?.totalElements ?? 0);

const queryError = computed(() =>
  error.value ? getApiError(error.value) : null,
);

const isModalOpen = ref(false);
const isCreatingTransaction = ref(false);
const successMessage = ref("");

function openCreateModal(): void {
  successMessage.value = "";
  isCreatingTransaction.value = false;
  isModalOpen.value = true;
}

function closeCreateModal(): void {
  // Keep the form open during a save so it can report the result.
  if (isCreatingTransaction.value) return;

  isModalOpen.value = false;
}

function handleTransactionCreated(): void {
  isCreatingTransaction.value = false;
  isModalOpen.value = false;

  // Show confirmation in the view so it stays visible after the form unmounts.
  successMessage.value = "Your transaction has been recorded successfully.";
}

function handleFormBusy(value: boolean): void {
  isCreatingTransaction.value = value;
}
</script>

<template>
  <DashboardLayout
    title="Transactions"
    subtitle="Record and review your financial transactions."
  >
    <div class="mb-6 flex justify-end">
      <CustomButton type="button" @click="openCreateModal">
        <span class="flex items-center justify-center gap-2">
          <svg
            class="h-5 w-5"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            aria-hidden="true"
          >
            <path stroke-linecap="round" d="M12 5v14M5 12h14" />
          </svg>

          New transaction
        </span>
      </CustomButton>
    </div>

    <FeedbackMessage
      v-if="successMessage"
      type="success"
      title="Transaction created"
      :message="successMessage"
      class="mb-6"
      dismissible
      @dismiss="successMessage = ''"
    />

    <section
      aria-labelledby="transaction-history-title"
      class="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white"
    >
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

      <QueryState
        v-if="isPending"
        state="loading"
        title="Loading transactions"
        description="Retrieving your transaction history."
      />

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

      <QueryState
        v-else-if="transactions.length === 0"
        state="empty"
        title="No transactions found"
        description="Your recorded transactions will appear here."
      >
        <CustomButton variant="secondary" @click="openCreateModal">
          Create your first transaction
        </CustomButton>
      </QueryState>

      <!-- Keep the current rows visible during a background refresh. -->
      <template v-else>
        <TransactionTable :transactions="transactions" />

        <div
          class="flex flex-wrap items-center justify-between gap-3 border-t border-slate-200 px-5 py-4 text-xs text-slate-500 sm:px-6"
        >
          <span>
            Showing {{ transactions.length }} of
            {{ totalTransactions }} transactions
          </span>

          <span v-if="isFetching" role="status">Updating...</span>
        </div>
      </template>
    </section>

    <CustomModal
      :open="isModalOpen"
      :busy="isCreatingTransaction"
      title="New transaction"
      description="Enter the details of the transaction you want to record."
      @close="closeCreateModal"
    >
      <!-- Each opening starts with a fresh form and clears previous input and errors. -->
      <TransactionForm
        v-if="isModalOpen"
        @success="handleTransactionCreated"
        @cancel="closeCreateModal"
        @busy="handleFormBusy"
      />
    </CustomModal>
  </DashboardLayout>
</template>
