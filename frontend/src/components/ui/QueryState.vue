<script setup lang="ts">
defineProps<{
  state: "loading" | "empty" | "error";
  title: string;
  description?: string;
}>();
</script>

<template>
  <div
    class="flex flex-col items-center justify-center px-6 py-14 text-center"
    :role="state === 'error' ? 'alert' : 'status'"
  >
    <!-- Errors use an alert. Loading and empty states use a polite status. -->
    <svg
      v-if="state === 'loading'"
      class="mb-4 h-8 w-8 text-brand-700 motion-safe:animate-spin"
      viewBox="0 0 24 24"
      fill="none"
      aria-hidden="true"
    >
      <circle
        cx="12"
        cy="12"
        r="10"
        stroke="currentColor"
        stroke-width="3"
        class="opacity-20"
      />

      <path
        d="M22 12a10 10 0 0 0-10-10"
        stroke="currentColor"
        stroke-width="3"
        stroke-linecap="round"
      />
    </svg>

    <svg
      v-else-if="state === 'empty'"
      class="mb-4 h-9 w-9 text-slate-400"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      stroke-width="1.5"
      aria-hidden="true"
    >
      <rect x="4" y="3" width="16" height="18" rx="2" />

      <path stroke-linecap="round" d="M8 8h8M8 12h8M8 16h5" />
    </svg>

    <svg
      v-else
      class="mb-4 h-9 w-9 text-red-600"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      stroke-width="1.5"
      aria-hidden="true"
    >
      <circle cx="12" cy="12" r="9" />

      <path stroke-linecap="round" d="M12 7v6M12 17h.01" />
    </svg>

    <h3 class="text-sm font-semibold text-slate-900">
      {{ title }}
    </h3>

    <p
      v-if="description"
      class="mt-2 max-w-sm text-sm leading-relaxed text-slate-500"
    >
      {{ description }}
    </p>

    <!-- Reserve space for an action only when the caller provides one. -->
    <div v-if="$slots.default" class="mt-5">
      <slot />
    </div>
  </div>
</template>
