<script setup lang="ts">
import { ref } from "vue";

import DashboardLayout from "../components/layout/DashboardLayout.vue";
import TransactionTable from "../components/transactions/TransactionTable.vue";
import TransactionForm from "../components/transactions/TransactionForm.vue";
import TransactionFilters from "../components/transactions/TransactionFilters.vue";

import QueryState from "../components/ui/QueryState.vue";
import CustomButton from "../components/ui/CustomButton.vue";
import CustomModal from "../components/ui/CustomModal.vue";
import FeedbackMessage from "../components/ui/FeedbackMessage.vue";
import CustomPagination from "../components/ui/CustomPagination.vue";

import { useTransactionHistory } from "../hooks/useTransactionHistory";

const {
  data,
  transactions,
  totalTransactions,
  totalPages,
  currentPage,
  pageSize,
  currentSort,
  hasActiveDateFilter,
  dateFilterVersion,
  queryError,
  isPending,
  isError,
  isFetching,
  refetch,
  handlePageChange,
  handlePageSizeChange,
  handleSortChange,
  handleDateFilter,
  handleClearDateFilter,
} = useTransactionHistory();

// Transaction creation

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
    <!-- Dashboard actions -->
    <div class="mb-4 flex justify-end sm:mb-6">
      <CustomButton
        type="button"
        class="w-full md:w-auto"
        @click="openCreateModal"
      >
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

    <!-- Transaction creation feedback -->
    <FeedbackMessage
      v-if="successMessage"
      type="success"
      title="Transaction created"
      :message="successMessage"
      class="mb-4 sm:mb-6"
      dismissible
      @dismiss="successMessage = ''"
    />

    <!-- Transaction history -->
    <section
      aria-labelledby="transaction-history-title"
      class="min-w-0 overflow-hidden rounded-xl border border-slate-200 bg-white"
    >
      <!-- Section header -->
      <div
        class="flex flex-wrap items-center justify-between gap-2 border-slate-200 px-3 py-3 md:gap-4 md:border-b md:px-6 md:py-5"
      >
        <div class="min-w-0">
          <h2
            id="transaction-history-title"
            class="text-base font-semibold text-slate-900"
          >
            Transaction history
          </h2>

          <p class="mt-1 hidden text-sm text-slate-500 md:block">
            Review your recorded transactions.
          </p>
        </div>

        <!-- Display the total as a compact badge. -->
        <span
          v-if="data && !isError"
          class="shrink-0 rounded-full bg-slate-100 px-2.5 py-1 text-xs font-medium tabular-nums text-slate-600 sm:text-sm"
        >
          {{ totalTransactions }}
          {{ totalTransactions === 1 ? "transaction" : "transactions" }}
        </span>
      </div>

      <TransactionFilters
        :has-active-date-filter="hasActiveDateFilter"
        :disabled="isFetching"
        :reset-version="dateFilterVersion"
        :sort="currentSort"
        @apply="handleDateFilter"
        @clear="handleClearDateFilter"
        @sort="handleSortChange"
      />

      <!-- Initial loading state -->
      <QueryState
        v-if="isPending"
        state="loading"
        title="Loading transactions"
        description="Retrieving your transaction history."
      />

      <!-- Query error state -->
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

      <!-- Empty transaction history -->
      <!-- Distinguish an empty filtered result from an empty transaction history. -->
      <QueryState
        v-else-if="transactions.length === 0"
        state="empty"
        :title="
          hasActiveDateFilter
            ? 'No matching transactions'
            : 'No transactions found'
        "
        :description="
          hasActiveDateFilter
            ? 'No transactions were recorded within the selected date range.'
            : 'Your recorded transactions will appear here.'
        "
      >
        <CustomButton
          v-if="hasActiveDateFilter"
          variant="secondary"
          :disabled="isFetching"
          @click="handleClearDateFilter"
        >
          Clear date filter
        </CustomButton>

        <CustomButton v-else variant="secondary" @click="openCreateModal">
          Create your first transaction
        </CustomButton>
      </QueryState>

      <!-- Keep the current rows visible during a background refresh. -->
      <template v-else>
        <TransactionTable :transactions="transactions" />

        <!-- Pagination uses server-provided totals rather than client-side slicing. -->
        <CustomPagination
          :page="currentPage"
          :size="pageSize"
          :total-pages="totalPages"
          :total-elements="totalTransactions"
          :disabled="isFetching"
          @page-change="handlePageChange"
          @size-change="handlePageSizeChange"
        />

        <!-- Background refresh indicator -->
        <p
          v-if="isFetching"
          role="status"
          class="px-3 pb-3 text-xs text-slate-500 sm:px-6"
        >
          Updating...
        </p>
      </template>
    </section>

    <!-- Create transaction modal -->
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
