<script setup lang="ts">
import { reactive, ref, watch, onBeforeUnmount } from "vue";

import CustomInput from "../ui/CustomInput.vue";
import CustomButton from "../ui/CustomButton.vue";
import FeedbackMessage from "../ui/FeedbackMessage.vue";

import { useCreateTransaction } from "../../hooks/useCreateTransaction";
import { useAuthStore } from "../../stores/authStore";
import { getApiError } from "../../utils/apiError";

import {
  validateTransaction,
  normalizeCurrency,
  normalizeIban,
} from "../../utils/transactionValidation";

import type {
  TransactionFormData,
  TransactionValidationErrors,
} from "../../utils/transactionValidation";

interface FormFeedback {
  type: "error" | "warning" | "info";
  title: string;
  message: string;
}

const emit = defineEmits<{
  success: [];
  cancel: [];
  busy: [value: boolean];
}>();

const authStore = useAuthStore();
const { createTransaction } = useCreateTransaction();

const form = reactive<TransactionFormData>({
  amount: "",
  currency: "EUR",
  description: "",
  counterpartyIban: "",
});

const errors = ref<TransactionValidationErrors>({});
const feedback = ref<FormFeedback | null>(null);
const isSubmitting = ref(false);
const requiresHistoryReview = ref(false);

let active = true;

onBeforeUnmount(() => {
  active = false;
});

// Reactive field validation

const fields = [
  "amount",
  "currency",
  "description",
  "counterpartyIban",
] as const;

for (const field of fields) {
  watch(
    () => form[field],
    () => {
      if (errors.value[field]) {
        const validationErrors = validateTransaction(form);
        const message = validationErrors[field];

        if (message) {
          errors.value[field] = message;
        } else {
          delete errors.value[field];
        }
      }
    },
  );
}

// Form submission

async function handleSubmit(): Promise<void> {
  if (isSubmitting.value || requiresHistoryReview.value) {
    return;
  }

  feedback.value = null;
  errors.value = validateTransaction(form);

  if (Object.keys(errors.value).length > 0) {
    return;
  }

  const sessionToken = authStore.accessToken;

  const isCurrentSession = () =>
    active &&
    authStore.hasValidSession() &&
    authStore.accessToken === sessionToken;

  isSubmitting.value = true;
  emit("busy", true);

  try {
    await createTransaction({
      amount: form.amount.trim(),
      currency: normalizeCurrency(form.currency),
      description: form.description.trim(),
      counterpartyIban: normalizeIban(form.counterpartyIban),
    });

    if (!isCurrentSession()) return;

    emit("success");
  } catch (error: unknown) {
    if (!isCurrentSession()) return;

    const apiError = getApiError(error);

    if (apiError.status === 422) {
      for (const field of fields) {
        const message = apiError.errors?.[field];

        if (message) {
          errors.value[field] = message;
        }
      }

      feedback.value = {
        type: "error",
        title: "Validation failed",
        message: apiError.detail,
      };
    } else if (apiError.status === 0 || apiError.status >= 500) {
      requiresHistoryReview.value = true;

      feedback.value = {
        type: "warning",
        title: "Transaction not confirmed",
        message:
          "Close this form and review your transaction history " +
          "before submitting another transaction.",
      };
    } else if (apiError.status === 403) {
      feedback.value = {
        type: "error",
        title: "Access denied",
        message: "You do not have permission to perform this operation.",
      };
    } else {
      feedback.value = {
        type: "error",
        title: apiError.title,
        message: apiError.detail,
      };
    }
  } finally {
    if (active) {
      isSubmitting.value = false;
      emit("busy", false);
    }
  }
}
</script>

<template>
  <form class="space-y-5" novalidate @submit.prevent="handleSubmit">
    <!-- API error -->
    <FeedbackMessage
      v-if="feedback"
      :type="feedback.type"
      :title="feedback.title"
      :message="feedback.message"
    />

    <!-- Amount and currency -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
      <div class="sm:col-span-2">
        <CustomInput
          id="transaction-amount"
          v-model="form.amount"
          label="Amount"
          type="text"
          placeholder="0.00"
          :error="errors.amount"
          :disabled="isSubmitting"
          required
        />
      </div>

      <CustomInput
        id="transaction-currency"
        v-model="form.currency"
        label="Currency"
        placeholder="EUR"
        :maxlength="3"
        :error="errors.currency"
        :disabled="isSubmitting"
        required
      />
    </div>

    <!-- Description -->
    <div>
      <label
        for="transaction-description"
        class="mb-2 block text-sm font-medium text-slate-700"
      >
        Description
      </label>

      <textarea
        id="transaction-description"
        v-model="form.description"
        rows="3"
        maxlength="500"
        required
        :disabled="isSubmitting"
        :aria-invalid="Boolean(errors.description)"
        :aria-describedby="
          errors.description ? 'transaction-description-error' : undefined
        "
        placeholder="Enter a transaction description"
        class="w-full resize-y rounded-lg border border-slate-300 bg-white px-3 py-3 text-sm text-slate-900 placeholder:text-slate-400 focus:border-brand-600 focus:outline-none focus:ring-2 focus:ring-brand-600/20 disabled:bg-slate-50"
        :class="{
          'border-red-500': errors.description,
        }"
      />

      <div class="mt-1 flex justify-between gap-3">
        <p
          v-if="errors.description"
          id="transaction-description-error"
          role="alert"
          class="text-xs text-red-600"
        >
          {{ errors.description }}
        </p>

        <span class="ml-auto text-xs tabular-nums text-slate-500">
          {{ form.description.length }}/500
        </span>
      </div>
    </div>

    <!-- Counterparty IBAN -->
    <CustomInput
      id="transaction-iban"
      v-model="form.counterpartyIban"
      label="Counterparty IBAN"
      placeholder="DE89 1234 5678 9098 7654 32"
      :error="errors.counterpartyIban"
      :disabled="isSubmitting"
      required
    />

    <p class="text-xs leading-relaxed text-slate-500">
      Review the transaction details before submitting.
    </p>

    <!-- Form actions -->
    <div
      class="flex flex-col-reverse gap-3 border-t border-slate-200 pt-5 sm:flex-row sm:justify-end"
    >
      <CustomButton
        type="button"
        variant="secondary"
        :disabled="isSubmitting"
        @click="emit('cancel')"
      >
        Cancel
      </CustomButton>

      <CustomButton
        type="submit"
        :loading="isSubmitting"
        :disabled="requiresHistoryReview"
        loading-text="Creating..."
      >
        Create transaction
      </CustomButton>
    </div>
  </form>
</template>
