<script setup lang="ts">
defineProps<{
  title: string;
  subtitle: string;
}>();

const currentYear = new Date().getFullYear();
</script>

<template>
  <div class="grid min-h-dvh lg:grid-cols-2">
    <!-- Desktop branding panel -->
    <aside
      class="relative hidden flex-col justify-between overflow-hidden bg-slate-950 p-12 text-white lg:flex xl:p-16"
    >
      <div
        aria-hidden="true"
        class="pointer-events-none absolute -right-40 -top-40 h-96 w-96 rounded-full bg-brand-500/10 blur-3xl"
      />

      <!-- Brand -->
      <div class="relative flex items-center gap-3">
        <div
          class="flex h-11 w-11 items-center justify-center rounded-xl bg-brand-600"
        >
          <svg
            class="h-6 w-6"
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
            stroke-width="1.8"
            aria-hidden="true"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="M12 3 4 7v5c0 5 8 9 8 9s8-4 8-9V7l-8-4Z"
            />
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="m9 12 2 2 4-4"
            />
          </svg>
        </div>

        <span class="text-xl font-semibold tracking-tight">
          Secure Ledger
        </span>
      </div>

      <!-- Branding content -->
      <div class="relative max-w-lg">
        <span
          class="mb-6 inline-flex rounded-full border border-brand-400/20 bg-brand-500/10 px-4 py-2 text-xs font-medium uppercase tracking-widest text-brand-400"
        >
          Financial transaction management
        </span>

        <h1
          class="text-4xl font-semibold leading-tight tracking-tight xl:text-5xl"
        >
          Financial clarity.

          <span class="block text-brand-400"> Secure by design. </span>
        </h1>

        <p class="mt-6 text-lg leading-relaxed text-slate-400">
          Record, manage and review your financial transactions in one secure
          workspace.
        </p>

        <div class="mt-10 space-y-5">
          <div
            v-for="feature in [
              'Secure authentication',
              'Private transaction history',
              'Structured financial records',
            ]"
            :key="feature"
            class="flex items-center gap-3 text-slate-300"
          >
            <span
              class="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-brand-500/10 text-brand-400"
              aria-hidden="true"
            >
              ✓
            </span>

            <span class="text-sm">
              {{ feature }}
            </span>
          </div>
        </div>
      </div>

      <!-- Desktop footer -->
      <p class="relative text-sm text-slate-500">
        © {{ currentYear }} Secure Ledger. All rights reserved.
      </p>
    </aside>

    <!-- Authentication panel -->
    <main
      class="flex min-h-dvh flex-col bg-slate-50 px-5 py-8 sm:px-10 lg:px-12"
    >
      <!-- Mobile branding -->
      <header class="flex items-center justify-center gap-3 lg:hidden">
        <div
          class="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-600 text-white"
        >
          <svg
            class="h-6 w-6"
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
            stroke-width="1.8"
            aria-hidden="true"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="M12 3 4 7v5c0 5 8 9 8 9s8-4 8-9V7l-8-4Z"
            />
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              d="m9 12 2 2 4-4"
            />
          </svg>
        </div>

        <span class="text-xl font-semibold tracking-tight">
          Secure Ledger
        </span>
      </header>

      <!-- Form container -->
      <div class="flex flex-1 items-center justify-center py-10">
        <section
          class="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-6 shadow-sm sm:p-10"
        >
          <div class="mb-8">
            <h2
              class="text-2xl font-semibold tracking-tight text-slate-900 sm:text-3xl"
            >
              {{ title }}
            </h2>

            <p class="mt-2 text-sm leading-relaxed text-slate-500">
              {{ subtitle }}
            </p>
          </div>

          <slot />
        </section>
      </div>

      <!-- Mobile footer -->
      <footer class="text-center text-xs text-slate-500 lg:hidden">
        © {{ currentYear }} Secure Ledger. All rights reserved.
      </footer>
    </main>
  </div>
</template>
