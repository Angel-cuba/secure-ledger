<script setup lang="ts">
import { ref } from "vue";

import TransactionDateFilter from "./TransactionDateFilter.vue";
import TransactionSort from "./TransactionSort.vue";
import type { ITransactionDateRange, TransactionSort as SortValue } from "../../types/transaction";

const props = defineProps<{
  hasActiveDateFilter: boolean;
  disabled: boolean;
  resetVersion: number;
  sort: SortValue;
}>();

const emit = defineEmits<{
  apply: [range: ITransactionDateRange];
  clear: [];
  sort: [value: SortValue];
}>();

const isMobileFilterOpen = ref(false);
const mobileFilterButton = ref<HTMLButtonElement | null>(null);

function handleDateFilter(range: ITransactionDateRange): void {
  if (props.disabled) return;

  emit("apply", range);
  isMobileFilterOpen.value = false;

  // Return focus to the visible mobile toggle after collapsing the filters.
  const button = mobileFilterButton.value;
  if (button?.getClientRects().length) {
    button.focus();
  }
}
</script>

<template>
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
        :key="resetVersion"
        :disabled="disabled"
        @apply="handleDateFilter"
        @clear="emit('clear')"
      />

      <div
        class="flex min-w-0 flex-col gap-2 sm:flex-row sm:flex-wrap sm:items-center sm:justify-between sm:gap-3"
      >
        <TransactionSort
          :model-value="sort"
          :disabled="disabled"
          @update:model-value="emit('sort', $event)"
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
</template>
