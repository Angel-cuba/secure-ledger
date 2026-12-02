<script setup lang="ts">
import { ref, watch, nextTick } from "vue";

const props = withDefaults(
  defineProps<{
    open: boolean;
    title: string;
    description?: string;
    busy?: boolean;
  }>(),
  {
    busy: false,
  },
);

const emit = defineEmits<{
  close: [];
}>();

const dialog = ref<HTMLDialogElement | null>(null);

watch(
  () => props.open,
  async (open) => {
    // Wait for Vue to render the dialog before calling its native methods.
    await nextTick();

    const element = dialog.value;

    if (!element) return;

    if (open && !element.open) {
      element.showModal();
    } else if (!open && element.open) {
      element.close();
    }
  },
  {
    immediate: true,
    flush: "post",
  },
);

function requestClose(): void {
  if (!props.busy) {
    emit("close");
  }
}

function handleCancel(event: Event): void {
  // Send native cancel events through the busy check before closing.
  event.preventDefault();
  requestClose();
}
</script>

<template>
  <dialog
    ref="dialog"
    aria-labelledby="modal-title"
    :aria-describedby="description ? 'modal-description' : undefined"
    class="fixed inset-0 m-auto max-h-[calc(100dvh-2rem)] w-[calc(100%-2rem)] max-w-lg overflow-y-auto rounded-xl border border-slate-200 bg-white p-0 text-slate-900 shadow-xl backdrop:bg-slate-950/50"
    @cancel="handleCancel"
  >
    <!-- Header -->
    <div
      class="flex items-start justify-between gap-4 border-b border-slate-200 px-5 py-5 sm:px-6"
    >
      <div>
        <h2 id="modal-title" class="text-lg font-semibold text-slate-900">
          {{ title }}
        </h2>

        <p
          v-if="description"
          id="modal-description"
          class="mt-1 text-sm leading-relaxed text-slate-500"
        >
          {{ description }}
        </p>
      </div>

      <button
        type="button"
        aria-label="Close dialog"
        :disabled="busy"
        class="shrink-0 rounded-md p-2 text-slate-500 transition-colors hover:bg-slate-100 hover:text-slate-900 focus-visible:outline-2 focus-visible:outline-brand-600 disabled:cursor-not-allowed disabled:opacity-50"
        @click="requestClose"
      >
        <svg
          class="h-5 w-5"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="1.5"
          aria-hidden="true"
        >
          <path stroke-linecap="round" d="M6 6l12 12M18 6L6 18" />
        </svg>
      </button>
    </div>

    <!-- Content -->
    <div class="px-5 py-6 sm:px-6">
      <slot />
    </div>

    <!-- Optional footer -->
    <div
      v-if="$slots.footer"
      class="border-t border-slate-200 px-5 py-4 sm:px-6"
    >
      <slot name="footer" />
    </div>
  </dialog>
</template>
