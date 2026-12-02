<script setup lang="ts">
import CustomInput from "../ui/CustomInput.vue";
import CustomButton from "../ui/CustomButton.vue";
import FeedbackMessage from "../ui/FeedbackMessage.vue";
import { useTransactionForm } from "../../hooks/useTransactionForm";

const emit = defineEmits<{
  success: [];
  cancel: [];
  busy: [value: boolean];
}>();

const { form, errors, feedback, isSubmitting, requiresHistoryReview, handleSubmit } =
  useTransactionForm({
    onSuccess: () => emit("success"),
    onBusyChange: (busy) => emit("busy", busy),
  });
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
