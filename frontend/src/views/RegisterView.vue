<script setup lang="ts">
import { ref } from "vue";
import { RouterLink } from "vue-router";

import AuthLayout from "../components/auth/AuthLayout.vue";
import CustomInput from "../components/ui/CustomInput.vue";
import CustomButton from "../components/ui/CustomButton.vue";

const username = ref("");
const password = ref("");
const confirmPassword = ref("");
const isSubmitting = ref(false);
</script>

<template>
  <AuthLayout
    title="Create your account"
    subtitle="Get started with your personal financial workspace."
  >
    <form class="space-y-5" @submit.prevent>
      <div>
        <CustomInput
          id="register-username"
          v-model="username"
          label="Username"
          placeholder="Choose a username"
          autocomplete="username"
          :disabled="isSubmitting"
          :maxlength="100"
          required
        />

        <p class="mt-2 text-xs leading-relaxed text-slate-500">
          Use at least 3 characters. Letters, numbers, dots, underscores and
          hyphens are allowed.
        </p>
      </div>

      <div>
        <CustomInput
          id="register-password"
          v-model="password"
          label="Password"
          type="password"
          placeholder="Create a password"
          autocomplete="new-password"
          :disabled="isSubmitting"
          :maxlength="32"
          required
        />

        <p class="mt-2 text-xs leading-relaxed text-slate-500">
          Your password must contain between 8 and 32 characters.
        </p>
      </div>

      <CustomInput
        id="register-confirm-password"
        v-model="confirmPassword"
        label="Confirm password"
        type="password"
        placeholder="Confirm your password"
        autocomplete="new-password"
        :disabled="isSubmitting"
        :maxlength="32"
        required
      />

      <CustomButton
        type="submit"
        :loading="isSubmitting"
        loading-text="Creating account..."
        full-width
      >
        Create account
      </CustomButton>
    </form>

    <!-- Login link -->
    <div class="mt-8 border-t border-slate-200 pt-6">
      <p class="text-center text-sm text-slate-600">
        Already have an account?

        <RouterLink
          :to="{ name: 'login' }"
          class="ml-1 font-semibold text-brand-700 hover:text-brand-800 hover:underline focus-visible:rounded-sm focus-visible:outline-2 focus-visible:outline-brand-600"
        >
          Sign in
        </RouterLink>
      </p>
    </div>
  </AuthLayout>
</template>
