<script setup lang="ts">
import type { ITransactionResponse } from "../../types/transaction";

defineProps<{
  transactions: ITransactionResponse[];
}>();

const dateFormatter = new Intl.DateTimeFormat("en-GB", {
  dateStyle: "medium",
  timeStyle: "short",
  timeZone: "UTC",
});

const amountFormatter = new Intl.NumberFormat("en-GB", {
  minimumFractionDigits: 2,
  maximumFractionDigits: 4,
});

function formatDate(value: string): string {
  return dateFormatter.format(new Date(value));
}

function formatAmount(value: number): string {
  return amountFormatter.format(value);
}
</script>

<template>
  <!-- Desktop and tablet -->
  <div class="hidden overflow-x-auto md:block">
    <table class="w-full text-left text-sm">
      <caption class="sr-only">
        Recorded financial transactions. Dates are displayed in UTC.
      </caption>

      <thead
        class="border-b border-slate-200 bg-slate-50 text-xs font-semibold text-slate-600"
      >
        <tr>
          <th scope="col" class="whitespace-nowrap px-5 py-4">Date (UTC)</th>

          <th scope="col" class="px-5 py-4 text-right">Amount</th>

          <th scope="col" class="px-5 py-4">Currency</th>

          <th scope="col" class="px-5 py-4">Description</th>

          <th scope="col" class="whitespace-nowrap px-5 py-4">
            Counterparty IBAN
          </th>
        </tr>
      </thead>

      <tbody class="divide-y divide-slate-200">
        <tr
          v-for="transaction in transactions"
          :key="transaction.id"
          class="align-top transition-colors hover:bg-slate-50"
        >
          <td class="whitespace-nowrap px-5 py-4 text-slate-600">
            {{ formatDate(transaction.createdAt) }}
          </td>

          <td
            class="whitespace-nowrap px-5 py-4 text-right font-semibold tabular-nums text-slate-900"
          >
            {{ formatAmount(transaction.amount) }}
          </td>

          <td class="px-5 py-4 font-medium text-slate-700">
            {{ transaction.currency }}
          </td>

          <td
            class="min-w-40 max-w-xs break-wrap-word px-5 py-4 text-slate-700"
          >
            {{ transaction.description }}
          </td>

          <td
            class="whitespace-nowrap px-5 py-4 font-mono text-xs text-slate-600"
          >
            {{ transaction.counterpartyIban }}
          </td>
        </tr>
      </tbody>
    </table>
  </div>

  <!-- Mobile -->
  <ul class="divide-y divide-slate-200 md:hidden">
    <li
      v-for="transaction in transactions"
      :key="transaction.id"
      class="space-y-4 px-5 py-5"
    >
      <div class="flex flex-wrap items-start justify-between gap-3">
        <p class="text-xs text-slate-500">
          {{ formatDate(transaction.createdAt) }} UTC
        </p>

        <p
          class="break-all text-base font-semibold tabular-nums text-slate-900"
        >
          {{ formatAmount(transaction.amount) }}

          <span class="text-xs font-medium text-slate-600">
            {{ transaction.currency }}
          </span>
        </p>
      </div>

      <dl class="space-y-3">
        <div>
          <dt class="text-xs font-medium text-slate-500">Description</dt>

          <dd class="mt-1 wrap-break-word text-sm text-slate-800">
            {{ transaction.description }}
          </dd>
        </div>

        <div>
          <dt class="text-xs font-medium text-slate-500">Counterparty IBAN</dt>

          <dd class="mt-1 break-all font-mono text-xs text-slate-700">
            {{ transaction.counterpartyIban }}
          </dd>
        </div>
      </dl>
    </li>
  </ul>
</template>
