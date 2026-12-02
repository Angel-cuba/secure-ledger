import { onBeforeUnmount, reactive, ref, watch } from "vue";

import { useCreateTransaction } from "./useCreateTransaction";
import { useAuthStore } from "../stores/authStore";
import { getApiError } from "../utils/apiError";
import {
  validateTransaction,
  normalizeCurrency,
  normalizeIban,
} from "../utils/transactionValidation";
import type {
  TransactionFormData,
  TransactionValidationErrors,
} from "../utils/transactionValidation";

interface FormFeedback {
  type: "error" | "warning";
  title: string;
  message: string;
}

interface TransactionFormCallbacks {
  onSuccess: () => void;
  onBusyChange: (busy: boolean) => void;
}

export function useTransactionForm({ onSuccess, onBusyChange }: TransactionFormCallbacks) {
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

  const fields = [
    "amount",
    "currency",
    "description",
    "counterpartyIban",
  ] as const;

  // Update errors as users correct fields that already show a validation message.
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

    // Apply the result only while this form is mounted in the session that submitted it.
    const isCurrentSession = () =>
      active &&
      authStore.hasValidSession() &&
      authStore.accessToken === sessionToken;

    isSubmitting.value = true;
    onBusyChange(true);

    try {
      await createTransaction({
        amount: form.amount.trim(),
        currency: normalizeCurrency(form.currency),
        description: form.description.trim(),
        counterpartyIban: normalizeIban(form.counterpartyIban),
      });

      if (!isCurrentSession()) return;

      onSuccess();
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
        // The save may have succeeded. Block another submit from this form so the user
        // can check the history before trying again.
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
        onBusyChange(false);
      }
    }
  }

  return { form, errors, feedback, isSubmitting, requiresHistoryReview, handleSubmit };
}
