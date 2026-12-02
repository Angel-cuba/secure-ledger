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

const dateOnlyFormatter = new Intl.DateTimeFormat("en-GB", {
  dateStyle: "medium",
  timeZone: "UTC",
});

const timeOnlyFormatter = new Intl.DateTimeFormat("en-GB", {
  timeStyle: "short",
  timeZone: "UTC",
});

const amountFormatter = new Intl.NumberFormat("en-GB", {
  minimumFractionDigits: 2,
  maximumFractionDigits: 4,
});
const integerFormatter = new Intl.NumberFormat("en-GB");

function formatDate(value: string): string {
  return dateFormatter.format(new Date(value));
}

function formatAmount(transaction: ITransactionResponse): string {
  // Older API responses may only include the numeric amount.
  if (transaction.amountExact === undefined) {
    return amountFormatter.format(transaction.amount);
  }

  // Group the integer digits with BigInt and keep the decimal digits as text to avoid rounding.
  const [integer = "0", fraction = ""] = transaction.amountExact.split(".");
  return integerFormatter.format(BigInt(integer)) + "." + fraction.padEnd(2, "0");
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
            {{ formatAmount(transaction) }}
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
  <ul class="divide-y divide-slate-200 border-t border-slate-200 md:hidden">
    <li v-for="transaction in transactions" :key="transaction.id">
      <details class="group">
        <summary
          class="flex min-h-16 cursor-pointer list-none flex-wrap items-center gap-x-2.5 gap-y-1 px-3 py-2.5 hover:bg-slate-50 focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-brand-600 [&::-webkit-details-marker]:hidden"
        >
          <span class="grid min-w-0 flex-[1_1_7rem] gap-0.5">
            <span
              class="line-clamp-2 wrap-anywhere text-sm font-semibold text-slate-900 group-open:line-clamp-none"
            >
              {{ transaction.description }}
            </span>
            <time
              :datetime="transaction.createdAt"
              class="text-xs text-slate-600"
            >
              {{ dateOnlyFormatter.format(new Date(transaction.createdAt)) }}
            </time>
          </span>
          <span class="ml-auto flex max-w-full items-center gap-2.5">
            <span
              class="wrap-anywhere text-right text-sm font-semibold tabular-nums text-slate-900"
            >
              {{ formatAmount(transaction) }}
              <span class="text-xs font-medium text-slate-600">
                {{ transaction.currency }}
              </span>
            </span>
            <svg
              class="size-4 shrink-0 text-slate-500 group-open:rotate-90"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="1.75"
              aria-hidden="true"
            >
              <path stroke-linecap="round" stroke-linejoin="round" d="m9 6 6 6-6 6" />
            </svg>
          </span>
        </summary>

        <dl class="grid gap-2 px-3 pb-3 text-xs">
          <div>
            <dt class="text-slate-600">Time (UTC)</dt>
            <dd class="mt-0.5 text-slate-800">
              <time :datetime="transaction.createdAt">
                {{ timeOnlyFormatter.format(new Date(transaction.createdAt)) }}
              </time>
            </dd>
          </div>
          <div>
            <dt class="text-slate-600">Counterparty IBAN</dt>
            <dd class="mt-0.5 wrap-anywhere font-mono text-slate-800">
              {{ transaction.counterpartyIban }}
            </dd>
          </div>
        </dl>
      </details>
    </li>
  </ul>
</template>
