<script setup lang="ts">
import { computed } from "vue";

const props = withDefaults(
  defineProps<{
    page: number;
    size: number;
    totalPages: number;
    totalElements: number;
    disabled?: boolean;
  }>(),
  {
    disabled: false,
  },
);

const emit = defineEmits<{
  "page-change": [page: number];
  "size-change": [size: number];
}>();

const pageSizes = [5, 10, 20, 50];

const firstElement = computed(() =>
  props.totalElements === 0 ? 0 : props.page * props.size + 1,
);

const lastElement = computed(() =>
  Math.min((props.page + 1) * props.size, props.totalElements),
);

const canGoPrevious = computed(() => !props.disabled && props.page > 0);

const canGoNext = computed(
  () => !props.disabled && props.page + 1 < props.totalPages,
);

function previousPage(): void {
  if (canGoPrevious.value) {
    emit("page-change", props.page - 1);
  }
}

function nextPage(): void {
  if (canGoNext.value) {
    emit("page-change", props.page + 1);
  }
}

function handleSizeChange(event: Event): void {
  const target = event.target as HTMLSelectElement;
  const size = Number(target.value);

  if (!props.disabled && pageSizes.includes(size)) {
    emit("size-change", size);
  }
}
</script>

<template>
  <nav
    aria-label="Pagination"
    class="flex flex-col gap-4 border-t border-slate-200 px-5 py-4 sm:px-6 lg:flex-row lg:items-center lg:justify-between"
  >
    <!-- Record information -->
    <p class="text-sm tabular-nums text-slate-500" aria-live="polite">
      Showing
      <span class="font-medium text-slate-700">
        {{ firstElement }}–{{ lastElement }}
      </span>
      of
      <span class="font-medium text-slate-700">
        {{ totalElements }}
      </span>
      records
    </p>

    <!-- Pagination controls -->
    <div class="flex flex-col gap-4 sm:flex-row sm:flex-wrap sm:items-center">
      <!-- Page size -->
      <div class="flex items-center justify-between gap-3">
        <label
          for="pagination-page-size"
          class="whitespace-nowrap text-sm text-slate-600"
        >
          Rows per page
        </label>

        <select
          id="pagination-page-size"
          :value="size"
          :disabled="disabled"
          class="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700 focus:border-brand-600 focus:outline-none focus:ring-2 focus:ring-brand-600/20 disabled:cursor-not-allowed disabled:opacity-50"
          @change="handleSizeChange"
        >
          <option v-for="option in pageSizes" :key="option" :value="option">
            {{ option }}
          </option>
        </select>
      </div>

      <!-- Page navigation -->
      <div class="flex items-center justify-between gap-3">
        <button
          type="button"
          aria-label="Previous page"
          :disabled="!canGoPrevious"
          class="flex h-10 w-10 items-center justify-center rounded-lg border border-slate-300 text-slate-700 transition-colors hover:bg-slate-100 focus-visible:outline-2 focus-visible:outline-brand-600 disabled:cursor-not-allowed disabled:opacity-40"
          @click="previousPage"
        >
          <svg
            class="h-4 w-4"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            aria-hidden="true"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="m15 18-6-6 6-6"
            />
          </svg>
        </button>

        <span
          class="whitespace-nowrap text-sm tabular-nums text-slate-600"
          aria-live="polite"
        >
          Page {{ totalPages === 0 ? 0 : page + 1 }} of {{ totalPages }}
        </span>

        <button
          type="button"
          aria-label="Next page"
          :disabled="!canGoNext"
          class="flex h-10 w-10 items-center justify-center rounded-lg border border-slate-300 text-slate-700 transition-colors hover:bg-slate-100 focus-visible:outline-2 focus-visible:outline-brand-600 disabled:cursor-not-allowed disabled:opacity-40"
          @click="nextPage"
        >
          <svg
            class="h-4 w-4"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            aria-hidden="true"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="m9 18 6-6-6-6"
            />
          </svg>
        </button>
      </div>
    </div>
  </nav>
</template>
