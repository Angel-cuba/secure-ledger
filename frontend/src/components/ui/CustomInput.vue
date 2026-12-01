<script setup lang="ts">
import { computed, ref } from "vue";

const props = withDefaults(
  defineProps<{
    id: string;
    label: string;
    type?: string;
    placeholder?: string;
    error?: string;
    autocomplete?: string;
    disabled?: boolean;
    required?: boolean;
    min?: number | string;
    max?: number | string;
    step?: number | string;
    maxlength?: number;
  }>(),
  {
    type: "text",
    disabled: false,
    required: false,
  },
);

// Bind the field value to the parent form through v-model.
const model = defineModel<string>({ required: true });

// Reveal the password by changing the input type while keeping the same value.
const showPassword = ref(false);

const inputType = computed(() => {
  if (props.type === "password" && showPassword.value) {
    return "text";
  }

  return props.type;
});

function togglePassword(): void {
  showPassword.value = !showPassword.value;
}
</script>

<template>
  <div class="w-full">
    <label :for="id" class="mb-2 block text-sm font-medium text-slate-700">
      {{ label }}

      <span v-if="required" class="text-red-500" aria-hidden="true"> * </span>
    </label>

    <div class="relative">
      <input
        :id="id"
        v-model="model"
        :name="id"
        :type="inputType"
        :placeholder="placeholder"
        :autocomplete="autocomplete"
        :disabled="disabled"
        :required="required"
        :min="min"
        :max="max"
        :step="step"
        :maxlength="maxlength"
        :aria-invalid="!!error"
        :aria-describedby="error ? `${id}-error` : undefined"
        class="block min-h-12 w-full rounded-lg border bg-white px-4 py-3 text-base text-slate-900 outline-none transition-colors placeholder:text-slate-400 disabled:cursor-not-allowed disabled:bg-slate-100 disabled:text-slate-500"
        :class="[
          error
            ? 'border-red-500 focus:ring-2 focus:ring-red-100'
            : 'border-slate-300 focus:border-brand-600 focus:ring-2 focus:ring-brand-100',
          type === 'password' ? 'pr-12' : '',
        ]"
      />

      <button
        v-if="type === 'password'"
        type="button"
        :disabled="disabled"
        :aria-label="showPassword ? 'Hide password' : 'Show password'"
        :aria-controls="id"
        class="absolute inset-y-0 right-0 flex w-12 items-center justify-center rounded-r-lg text-slate-500 hover:text-slate-900 focus-visible:outline-2 focus-visible:outline-brand-600 disabled:opacity-50"
        @click="togglePassword"
      >
        <svg
          v-if="!showPassword"
          class="h-5 w-5"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="1.7"
          aria-hidden="true"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z"
          />
          <circle cx="12" cy="12" r="3" />
        </svg>

        <svg
          v-else
          class="h-5 w-5"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="1.7"
          aria-hidden="true"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            d="m3 3 18 18M10.6 10.6a2 2 0 0 0 2.8 2.8M9.5 5.4A10 10 0 0 1 12 5c6.5 0 10 7 10 7a15 15 0 0 1-3 3.8M6.2 6.2C3.5 8.3 2 12 2 12s3.5 7 10 7a10 10 0 0 0 4.8-1.2"
          />
        </svg>
      </button>
    </div>

    <!-- Link the error message to the input through aria-describedby. -->
    <p
      v-if="error"
      :id="`${id}-error`"
      role="alert"
      class="mt-2 text-sm text-red-600"
    >
      {{ error }}
    </p>
  </div>
</template>
