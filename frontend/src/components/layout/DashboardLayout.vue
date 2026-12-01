<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";

import { useAuthStore } from "../../stores/authStore";
import CustomButton from "../ui/CustomButton.vue";

defineProps<{
  title: string;
  subtitle?: string;
}>();

const router = useRouter();
// Hide dashboard content as soon as the store clears the session.
const authStore = useAuthStore();

const isLoggingOut = ref(false);

async function handleLogout(): Promise<void> {
  if (isLoggingOut.value) {
    return;
  }

  isLoggingOut.value = true;

  try {
    await authStore.logout();
    await router.replace({ name: "login" });
  } finally {
    isLoggingOut.value = false;
  }
}
</script>

<template>
  <div
    v-if="authStore.isAuthenticated"
    class="flex min-h-dvh flex-col bg-slate-50"
  >
    <header class="border-b border-slate-200 bg-white">
      <div
        class="mx-auto flex min-h-18 max-w-7xl flex-wrap items-center justify-between gap-4 px-4 py-4 sm:px-6 lg:px-8"
      >
        <div class="flex items-center gap-3">
          <div
            class="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-brand-700 text-white"
          >
            <svg
              class="h-6 w-6"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="1.7"
              aria-hidden="true"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                d="M12 3 4 6v5c0 5 3.5 8.5 8 10
                   4.5-1.5 8-5 8-10V6l-8-3Z"
              />

              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                d="m9 12 2 2 4-4"
              />
            </svg>
          </div>

          <div>
            <span class="text-base font-semibold text-slate-900">
              Secure Ledger
            </span>

            <p class="text-xs text-slate-500">Financial workspace</p>
          </div>
        </div>

        <div class="flex min-w-0 items-center gap-3 sm:gap-5">
          <div class="min-w-0 text-right">
            <p class="text-xs text-slate-500">Signed in as</p>

            <!-- Keep the full username available on hover when the header truncates it. -->
            <p
              class="max-w-28 truncate text-sm font-medium text-slate-900 sm:max-w-48"
              :title="authStore.username ?? undefined"
            >
              {{ authStore.username }}
            </p>
          </div>

          <CustomButton
            variant="secondary"
            :loading="isLoggingOut"
            loading-text="Signing out..."
            @click="handleLogout"
          >
            Sign out
          </CustomButton>
        </div>
      </div>
    </header>

    <main
      class="mx-auto w-full max-w-7xl flex-1 px-4 py-8 sm:px-6 lg:px-8 lg:py-10"
    >
      <div class="mb-8">
        <h1
          class="text-2xl font-semibold tracking-tight text-slate-900 sm:text-3xl"
        >
          {{ title }}
        </h1>

        <p v-if="subtitle" class="mt-2 text-sm leading-relaxed text-slate-600">
          {{ subtitle }}
        </p>
      </div>

      <slot />
    </main>

    <footer class="border-t border-slate-200 bg-white">
      <div
        class="mx-auto max-w-7xl px-4 py-5 text-xs text-slate-500 sm:px-6 lg:px-8"
      >
        Secure Ledger &middot; Transaction management
      </div>
    </footer>
  </div>
</template>
