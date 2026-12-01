<script setup lang="ts">
import DashboardLayout from "../components/layout/DashboardLayout.vue";
</script>

<template>
  <DashboardLayout
    title="Transactions"
    subtitle="Record and review your financial transactions."
  >
    <section
      aria-labelledby="transaction-history-title"
      class="rounded-xl border border-slate-200 bg-white"
    >
      <div class="border-b border-slate-200 px-5 py-5 sm:px-6">
        <h2
          id="transaction-history-title"
          class="text-base font-semibold text-slate-900"
        >
          Transaction history
        </h2>

        <p class="mt-1 text-sm text-slate-500">
          Review and manage your recorded transactions.
        </p>
      </div>

      <div class="px-5 py-12 text-center sm:px-6">
        <p class="text-sm text-slate-500">
          Transaction history will be available here.
        </p>
      </div>
    </section>
  </DashboardLayout>
</template>
