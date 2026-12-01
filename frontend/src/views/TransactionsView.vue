<script setup lang="ts">
import { computed, ref } from "vue";

import DashboardLayout from "../components/layout/DashboardLayout.vue";
import TransactionTable from "../components/transactions/TransactionTable.vue";
import TransactionForm from "../components/transactions/TransactionForm.vue";
import TransactionSort from "../components/transactions/TransactionSort.vue";
import TransactionDateFilter from "../components/transactions/TransactionDateFilter.vue";

import QueryState from "../components/ui/QueryState.vue";
import CustomButton from "../components/ui/CustomButton.vue";
import CustomModal from "../components/ui/CustomModal.vue";
import FeedbackMessage from "../components/ui/FeedbackMessage.vue";
import CustomPagination from "../components/ui/CustomPagination.vue";

import { useTransactions } from "../hooks/useTransactions";
import { getApiError } from "../utils/apiError";

import type {
  ITransactionQueryParams,
  TransactionSort as TransactionSortValue,
} from "../types/transaction";

interface IDateRange {
  startDate: string;
  endDate: string;
}

// Reactive query parameters drive server-side pagination, sorting and filtering.
const queryParams = ref<ITransactionQueryParams>({
  page: 0,
  size: 10,
  sort: "createdAt,desc",
});

const { data, error, isPending, isError, isFetching, refetch } =
  useTransactions(queryParams);

const transactions = computed(() => data.value?.content ?? []);

// The table shows one page. The total counts transactions across all pages.
const totalTransactions = computed(() => data.value?.totalElements ?? 0);

// The current page and size are derived from the query params so they can be updated by the pagination component.
const currentPage = computed(() => queryParams.value.page ?? 0);
const pageSize = computed(() => queryParams.value.size ?? 10);
const totalPages = computed(() => data.value?.totalPages ?? 0);

// Keep the sorting control synchronized with the active query parameters.
const currentSort = computed<TransactionSortValue>(
  () => queryParams.value.sort ?? "createdAt,desc",
);

// Determine whether the current results are restricted by an applied date range.
const hasActiveDateFilter = computed(
  () =>
    Boolean(queryParams.value.startDate) && Boolean(queryParams.value.endDate),
);

const isMobileFilterOpen = ref(false);
const mobileFilterButton = ref<HTMLButtonElement | null>(null);

function closeMobileFilters(): void {
  isMobileFilterOpen.value = false;

  const button = mobileFilterButton.value;
  if (button?.getClientRects().length) {
    button.focus();
  }
}

// Remount the filter component when its local draft state needs to be reset.
const dateFilterVersion = ref(0);

const queryError = computed(() =>
  error.value ? getApiError(error.value) : null,
);

// Transaction pagination

function handlePageChange(page: number): void {
  if (
    isFetching.value ||
    !Number.isInteger(page) ||
    page < 0 ||
    page >= totalPages.value ||
    page === currentPage.value
  ) {
    return;
  }

  // Preserve the remaining query parameters when navigating between pages.
  queryParams.value = {
    ...queryParams.value,
    page,
  };
}

function handlePageSizeChange(size: number): void {
  if (
    isFetching.value ||
    ![5, 10, 20, 50].includes(size) ||
    size === pageSize.value
  ) {
    return;
  }

  // Reset to the first page to avoid requesting an out-of-range page.
  queryParams.value = {
    ...queryParams.value,
    page: 0,
    size,
  };
}

// Transaction sorting

function handleSortChange(sort: TransactionSortValue): void {
  if (isFetching.value || sort === currentSort.value) {
    return;
  }

  // Sorting changes the order of the entire result set.
  // Reset pagination while preserving the remaining query parameters.
  queryParams.value = {
    ...queryParams.value,
    page: 0,
    sort,
  };
}

// Transaction date filtering

function handleDateFilter(range: IDateRange): void {
  if (isFetching.value) return;

  closeMobileFilters();

  // Avoid repeating the same query when the selected range has not changed.
  if (
    queryParams.value.startDate === range.startDate &&
    queryParams.value.endDate === range.endDate
  ) {
    return;
  }

  // Filtering changes the result set, so pagination must restart.
  // Preserve the selected page size and sorting configuration.
  queryParams.value = {
    ...queryParams.value,
    page: 0,
    startDate: range.startDate,
    endDate: range.endDate,
  };
}

function handleClearDateFilter(): void {
  if (isFetching.value) return;

  // Only update the query when an active date filter exists.
  if (hasActiveDateFilter.value) {
    const nextParams = {
      ...queryParams.value,
      page: 0,
    };

    // Remove both date boundaries from the API request.
    delete nextParams.startDate;
    delete nextParams.endDate;

    queryParams.value = nextParams;
  }

  // Synchronize the local draft state when clearing the filter externally.
  dateFilterVersion.value++;
}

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

      <div
        class="mx-3 mb-3 rounded-lg border border-slate-200 bg-slate-50/50 md:mx-0 md:mb-0 md:rounded-none md:border-x-0 md:border-t-0"
      >
        <button
          ref="mobileFilterButton"
          type="button"
          class="flex min-h-11 w-full items-center gap-2 rounded-lg px-2.5 py-2 text-left text-sm font-semibold text-slate-800 hover:bg-slate-100 focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-brand-600 md:hidden"
          :aria-expanded="isMobileFilterOpen"
          aria-controls="transaction-filter-controls"
          @click="isMobileFilterOpen = !isMobileFilterOpen"
        >
          <svg
            class="size-4 shrink-0"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.75"
            aria-hidden="true"
          >
            <path stroke-linecap="round" d="M4 7h6m4 0h6M4 17h10m4 0h2M10 4v6m4 4v6" />
          </svg>
          <span class="flex-1">Filters and sort</span>
          <span v-if="hasActiveDateFilter" class="text-right text-xs text-brand-800">
            Date filter active
          </span>
          <svg
            class="size-4 shrink-0"
            :class="{ 'rotate-180': isMobileFilterOpen }"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="1.75"
            aria-hidden="true"
          >
            <path stroke-linecap="round" stroke-linejoin="round" d="m6 9 6 6 6-6" />
          </svg>
        </button>

        <div
          id="transaction-filter-controls"
          class="min-w-0 flex-col gap-3 px-2.5 pb-3 md:flex md:gap-5 md:px-6 md:py-4"
          :class="isMobileFilterOpen ? 'flex' : 'hidden'"
        >
          <TransactionDateFilter
            :key="dateFilterVersion"
            :disabled="isFetching"
            @apply="handleDateFilter"
            @clear="handleClearDateFilter"
          />

          <div
            class="flex min-w-0 flex-col gap-2 sm:flex-row sm:flex-wrap sm:items-center sm:justify-between sm:gap-3"
          >
            <TransactionSort
              :model-value="currentSort"
              :disabled="isFetching"
              @update:model-value="handleSortChange"
            />

            <span
              v-if="hasActiveDateFilter"
              role="status"
              class="hidden w-fit rounded-full bg-brand-50 px-3 py-1 text-xs font-medium text-brand-800 md:inline-flex"
            >
              Date filter active
            </span>
          </div>
        </div>
      </div>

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
