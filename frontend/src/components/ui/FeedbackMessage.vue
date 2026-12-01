<script setup lang="ts">
import { computed } from "vue";

type FeedbackType = "error" | "warning" | "success" | "info";

const props = withDefaults(
  defineProps<{
    type: FeedbackType;
    message: string;
    title?: string;
    dismissible?: boolean;
  }>(),
  {
    dismissible: false,
  },
);

const emit = defineEmits<{
  dismiss: [];
}>();

const variants: Record<FeedbackType, string> = {
  error: "border-red-200 bg-red-50 text-red-800",
  warning: "border-amber-200 bg-amber-50 text-amber-800",
  success: "border-emerald-200 bg-emerald-50 text-emerald-800",
  info: "border-blue-200 bg-blue-50 text-blue-800",
};

const variantClass = computed(() => variants[props.type]);

const feedbackRole = computed(() =>
  props.type === "error" || props.type === "warning" ? "alert" : "status",
);
</script>

<template>
  <div
    :role="feedbackRole"
    :class="variantClass"
    class="flex items-start gap-3 rounded-lg border px-4 py-3 text-sm"
  >
    <!-- Feedback icon -->
    <svg
      class="mt-0.5 h-5 w-5 shrink-0"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      stroke-width="1.5"
      stroke-linecap="round"
      stroke-linejoin="round"
      aria-hidden="true"
    >
      <!-- Success -->
      <template v-if="type === 'success'">
        <circle cx="12" cy="12" r="9" />
        <path d="m8 12 3 3 5-6" />
      </template>

      <!-- Warning -->
      <template v-else-if="type === 'warning'">
        <path d="M12 3 2 21h20L12 3Z" />
        <path d="M12 9v5M12 17h.01" />
      </template>

      <!-- Error -->
      <template v-else-if="type === 'error'">
        <circle cx="12" cy="12" r="9" />
        <path d="M12 7v6M12 17h.01" />
      </template>

      <!-- Info -->
      <template v-else>
        <circle cx="12" cy="12" r="9" />
        <path d="M12 11v6M12 7h.01" />
      </template>
    </svg>

    <!-- Message content -->
    <div class="min-w-0 flex-1">
      <p v-if="title" class="mb-1 font-semibold">
        {{ title }}
      </p>

      <p class="wrap-break-word leading-relaxed">
        {{ message }}
      </p>
    </div>

    <!-- Dismiss action -->
    <button
      v-if="dismissible"
      type="button"
      aria-label="Dismiss notification"
      class="shrink-0 rounded-md p-1 transition-colors hover:bg-black/5 focus-visible:outline-2 focus-visible:outline-current"
      @click="emit('dismiss')"
    >
      <svg
        class="h-4 w-4"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="2"
        aria-hidden="true"
      >
        <path stroke-linecap="round" d="M6 6l12 12M18 6L6 18" />
      </svg>
    </button>
  </div>
</template>
