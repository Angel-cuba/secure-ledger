<script setup lang="ts">
import { computed } from "vue";

// Default to a regular button and let callers opt into form submission.
const props = withDefaults(
  defineProps<{
    type?: "button" | "submit" | "reset";
    variant?: "primary" | "secondary" | "danger";
    loading?: boolean;
    disabled?: boolean;
    fullWidth?: boolean;
    loadingText?: string;
  }>(),
  {
    type: "button",
    variant: "primary",
    loading: false,
    disabled: false,
    fullWidth: false,
    loadingText: "Please wait...",
  },
);

// Choose the colors for each variant. The template supplies the shared styles.
const variantClasses = computed(() => {
  switch (props.variant) {
    case "secondary":
      return "border-slate-300 bg-white text-slate-700 hover:bg-slate-50";

    case "danger":
      return "border-transparent bg-red-700 text-white hover:bg-red-800";

    default:
      return "border-transparent bg-brand-700 text-white hover:bg-brand-800";
  }
});
</script>

<template>
  <button
    :type="type"
    :disabled="disabled || loading"
    :aria-busy="loading"
    class="inline-flex min-h-12 items-center justify-center gap-2 rounded-lg border px-5 py-3 text-sm font-semibold transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-600 disabled:pointer-events-none disabled:opacity-60"
    :class="[variantClasses, fullWidth ? 'w-full' : '']"
  >
    <!-- While loading, block repeat clicks and replace the slot with a spinner and status text. -->
    <svg
      v-if="loading"
      class="h-5 w-5 motion-safe:animate-spin"
      viewBox="0 0 24 24"
      fill="none"
      aria-hidden="true"
    >
      <circle
        cx="12"
        cy="12"
        r="9"
        stroke="currentColor"
        stroke-width="3"
        class="opacity-25"
      />

      <path
        d="M12 3a9 9 0 0 1 9 9"
        stroke="currentColor"
        stroke-width="3"
        stroke-linecap="round"
      />
    </svg>

    <span v-if="loading">
      {{ loadingText }}
    </span>

    <slot v-else />
  </button>
</template>
