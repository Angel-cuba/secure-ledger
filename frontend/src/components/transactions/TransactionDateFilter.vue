<script setup lang="ts">
import { computed, ref } from "vue";

import CustomButton from "../ui/CustomButton.vue";
import FeedbackMessage from "../ui/FeedbackMessage.vue";

interface IDateRange {
  startDate: string;
  endDate: string;
}

const props = withDefaults(
  defineProps<{
    disabled?: boolean;
  }>(),
  {
    disabled: false,
  },
);

const emit = defineEmits<{
  apply: [range: IDateRange];
  clear: [];
}>();

// Keep draft values separate from the applied query parameters.
// Editing a date should not immediately trigger an API request.
const startDate = ref("");
const endDate = ref("");
const validationError = ref("");

const hasDateInput = computed(() => Boolean(startDate.value || endDate.value));

// Validate the complete range before requesting filtered transactions.
function validateDateRange(): boolean {
  validationError.value = "";

  if (!startDate.value || !endDate.value) {
    validationError.value = "Please select both a start and an end date.";
    return false;
  }

  if (startDate.value > endDate.value) {
    validationError.value =
      "The end date cannot be earlier than the start date.";
    return false;
  }

  return true;
}

function applyFilter(): void {
  if (props.disabled || !validateDateRange()) {
    return;
  }

  // Use UTC boundaries to match the transaction timestamps displayed
  // in the transaction history.
  const start = new Date(`${startDate.value}T00:00:00.000Z`);

  const end = new Date(`${endDate.value}T00:00:00.000Z`);

  if (Number.isNaN(start.getTime()) || Number.isNaN(end.getTime())) {
    validationError.value = "Please enter a valid date range.";
    return;
  }

  // The UI end date is inclusive, while the API end date is exclusive.
  // Move the upper boundary to the beginning of the following day.
  end.setUTCDate(end.getUTCDate() + 1);

  emit("apply", {
    startDate: start.toISOString(),
    endDate: end.toISOString(),
  });
}

function clearFilter(): void {
  if (props.disabled) return;

  startDate.value = "";
  endDate.value = "";
  validationError.value = "";

  emit("clear");
}

function clearValidationError(): void {
  validationError.value = "";
}
</script>

<template>
  <form
    class="flex w-full flex-col gap-3"
    novalidate
    @submit.prevent="applyFilter"
  >
    <!-- Date range controls -->
    <div
      class="grid grid-cols-1 gap-3 sm:grid-cols-2 xl:flex xl:flex-wrap xl:items-end"
    >
      <!-- Start date -->
      <div class="min-w-0">
        <label
          for="transaction-start-date"
          class="mb-2 block text-sm font-medium text-slate-700"
        >
          Start date
        </label>

        <input
          id="transaction-start-date"
          v-model="startDate"
          type="date"
          :disabled="disabled"
          :aria-invalid="Boolean(validationError)"
          :aria-describedby="validationError ? 'date-range-error' : undefined"
          class="min-h-10 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700 focus:border-brand-600 focus:outline-none focus:ring-2 focus:ring-brand-600/20 disabled:cursor-not-allowed disabled:opacity-50"
          @input="clearValidationError"
        />
      </div>

      <!-- End date -->
      <div class="min-w-0">
        <label
          for="transaction-end-date"
          class="mb-2 block text-sm font-medium text-slate-700"
        >
          End date
        </label>

        <input
          id="transaction-end-date"
          v-model="endDate"
          type="date"
          :disabled="disabled"
          :aria-invalid="Boolean(validationError)"
          :aria-describedby="validationError ? 'date-range-error' : undefined"
          class="min-h-10 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-700 focus:border-brand-600 focus:outline-none focus:ring-2 focus:ring-brand-600/20 disabled:cursor-not-allowed disabled:opacity-50"
          @input="clearValidationError"
        />
      </div>

      <!-- Filter actions -->
      <div
        class="flex flex-col gap-2 sm:col-span-2 sm:flex-row xl:items-center"
      >
        <CustomButton type="submit" variant="secondary" :disabled="disabled">
          Apply filter
        </CustomButton>

        <CustomButton
          type="button"
          variant="secondary"
          :disabled="disabled || !hasDateInput"
          @click="clearFilter"
        >
          Clear
        </CustomButton>
      </div>
    </div>

    <!-- Date boundaries follow the same timezone as the history table. -->
    <p class="text-xs text-slate-500">
      Dates are interpreted in UTC. Both selected dates are included.
    </p>

    <!-- Date range validation feedback -->
    <FeedbackMessage
      v-if="validationError"
      id="date-range-error"
      type="error"
      title="Invalid date range"
      :message="validationError"
    />
  </form>
</template>
