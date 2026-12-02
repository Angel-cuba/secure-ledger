import { computed, ref } from "vue";

import { useTransactions } from "./useTransactions";
import { getApiError } from "../utils/apiError";
import type {
  ITransactionDateRange,
  ITransactionQueryParams,
  TransactionSort,
} from "../types/transaction";

export function useTransactionHistory() {
  // Changing these parameters updates the Vue Query key used to load the history.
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
  const currentSort = computed<TransactionSort>(
    () => queryParams.value.sort ?? "createdAt,desc",
  );

  // Determine whether the current results are restricted by an applied date range.
  const hasActiveDateFilter = computed(
    () =>
      Boolean(queryParams.value.startDate) && Boolean(queryParams.value.endDate),
  );

  // Remount the filter component when its local draft state needs to be reset.
  const dateFilterVersion = ref(0);

  const queryError = computed(() =>
    error.value ? getApiError(error.value) : null,
  );

  // Transaction pagination

  function handlePageChange(page: number): void {
    // Wait for the current result before using its total page count.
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

  function handleSortChange(sort: TransactionSort): void {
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

  function handleDateFilter(range: ITransactionDateRange): void {
    if (isFetching.value) return;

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

    // Remount the date inputs to clear draft dates even when no filter was applied.
    dateFilterVersion.value++;
  }

  return {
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
  };
}
