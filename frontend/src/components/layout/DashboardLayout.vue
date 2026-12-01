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

function closeAccountMenu(event: KeyboardEvent): void {
  const accountMenu = event.currentTarget as HTMLDetailsElement;
  accountMenu.open = false;
  accountMenu.querySelector("summary")?.focus();
}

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
        class="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-2.5 md:min-h-18 md:gap-4 md:px-6 md:py-4 lg:px-8"
      >
        <!-- Application branding -->
        <div class="flex min-w-0 items-center gap-2.5 sm:gap-3">
          <div
            class="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-brand-700 text-white sm:h-10 sm:w-10"
          >
            <svg
              class="h-5 w-5 sm:h-6 sm:w-6"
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

          <div class="min-w-0">
            <span
              class="block truncate text-sm font-semibold text-slate-900 sm:text-base"
            >
              Secure Ledger
            </span>

            <p class="hidden text-xs text-slate-500 md:block">
              Financial workspace
            </p>
          </div>
        </div>

        <details
          class="group relative shrink-0 md:hidden"
          @keydown.esc="closeAccountMenu"
        >
          <summary
            class="flex min-h-11 cursor-pointer list-none items-center gap-1.5 rounded-lg border border-slate-200 px-2.5 text-sm font-medium text-slate-700 hover:bg-slate-50 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-600 [&::-webkit-details-marker]:hidden"
          >
            Account
            <svg
              class="size-4 shrink-0 group-open:rotate-180"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="1.75"
              aria-hidden="true"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                d="m6 9 6 6 6-6"
              />
            </svg>
          </summary>

          <div
            class="absolute inset-e-0 top-full z-10 mt-2 grid w-56 gap-3 rounded-lg border border-slate-200 bg-white p-3 shadow-lg"
          >
            <div>
              <p class="text-xs text-slate-500">Signed in as</p>
              <p class="wrap-anywhere text-sm font-medium text-slate-900">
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
        </details>

        <div class="hidden min-w-0 items-center gap-5 md:flex">
          <div class="min-w-0 text-right">
            <p class="text-xs text-slate-500">Signed in as</p>
            <p
              class="max-w-48 truncate text-sm font-medium text-slate-900"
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

    <!-- Reduce vertical spacing on smaller screens. -->
    <main
      class="mx-auto w-full min-w-0 max-w-7xl flex-1 px-4 py-5 sm:px-6 sm:py-8 lg:px-8 lg:py-10"
    >
      <div class="mb-3.5 md:mb-8">
        <h1
          class="text-2xl leading-tight font-semibold tracking-tight text-slate-900 md:text-3xl"
        >
          {{ title }}
        </h1>

        <p
          v-if="subtitle"
          class="mt-2 hidden text-sm leading-relaxed text-slate-600 md:block"
        >
          {{ subtitle }}
        </p>
      </div>

      <slot />
    </main>

    <footer class="border-t border-slate-200 bg-white">
      <div
        class="mx-auto max-w-7xl px-4 py-3 text-xs text-slate-500 sm:px-6 sm:py-5 lg:px-8"
      >
        Secure Ledger &middot; Transaction management
      </div>
    </footer>
  </div>
</template>
