<script setup lang="ts">
import type { TransactionSort } from "../../types/transaction";

interface ISortOption {
  label: string;
  value: TransactionSort;
}

withDefaults(
  defineProps<{
    modelValue: TransactionSort;
    disabled?: boolean;
  }>(),
  {
    disabled: false,
  },
);

const emit = defineEmits<{
  "update:modelValue": [value: TransactionSort];
}>();

// Only expose sorting options supported by the backend API.
const sortOptions: ISortOption[] = [
  {
    label: "Date — Newest first",
    value: "createdAt,desc",
  },
  {
    label: "Date — Oldest first",
    value: "createdAt,asc",
  },
  {
    label: "Amount — Highest first",
    value: "amount,desc",
  },
  {
    label: "Amount — Lowest first",
    value: "amount,asc",
  },
];

function handleSortChange(event: Event): void {
  const target = event.target as HTMLSelectElement;

  // Validate the selected value against the supported options.
  const selectedOption = sortOptions.find(
    (option) => option.value === target.value,
  );

  if (selectedOption) {
    emit("update:modelValue", selectedOption.value);
  }
}
</script>

<template>
  <div class="flex flex-col gap-2 sm:flex-row sm:items-center sm:gap-3">
    <label
      for="transaction-sort"
      class="whitespace-nowrap text-sm font-medium text-slate-700"
    >
      Sort by
    </label>

    <select
      id="transaction-sort"
      :value="modelValue"
      :disabled="disabled"
      class="min-h-11 w-full min-w-0 rounded-lg border border-slate-300 bg-white px-3 py-2 text-base text-slate-700 transition-colors focus:border-brand-600 focus:outline-none focus:ring-2 focus:ring-brand-600/20 disabled:cursor-not-allowed disabled:opacity-50 sm:w-auto md:min-h-10 md:text-sm"
      @change="handleSortChange"
    >
      <option
        v-for="option in sortOptions"
        :key="option.value"
        :value="option.value"
      >
        {{ option.label }}
      </option>
    </select>
  </div>
</template>
