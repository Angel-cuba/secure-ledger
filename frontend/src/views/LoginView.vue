<script setup lang="ts">
import { ref, onBeforeUnmount } from "vue";
import { RouterLink, useRouter } from "vue-router";

import AuthLayout from "../components/auth/AuthLayout.vue";
import CustomInput from "../components/ui/CustomInput.vue";
import CustomButton from "../components/ui/CustomButton.vue";

import { useAuthStore } from "../stores/authStore";
import { getApiError } from "../utils/apiError";
import { validateLogin } from "../utils/authValidation";

import type { AuthValidationErrors } from "../utils/authValidation";
import type { ILoginRequest } from "../types/auth";

const router = useRouter();
const authStore = useAuthStore();

const username = ref("");
const password = ref("");
const isSubmitting = ref(false);

const errors = ref<AuthValidationErrors>({});
const formError = ref("");

let authenticationPending = false;

onBeforeUnmount(() => {
  if (authenticationPending) {
    authStore.cancelPendingAuthentication();
  }
});

async function handleSubmit(): Promise<void> {
  if (isSubmitting.value) {
    return;
  }

  formError.value = "";

  const request: ILoginRequest = {
    username: username.value,
    password: password.value,
  };

  errors.value = validateLogin(request);

  if (Object.keys(errors.value).length > 0) {
    return;
  }

  isSubmitting.value = true;
  authenticationPending = true;

  try {
    const authenticated = await authStore.login(request);

    authenticationPending = false;

    if (!authenticated) {
      return;
    }

    password.value = "";

    await router.replace({ name: "transactions" });
  } catch (error: unknown) {
    const apiError = getApiError(error);

    if (apiError.status === 422 && apiError.errors) {
      errors.value = {
        username: apiError.errors.username,
        password: apiError.errors.password,
      };
    }

    formError.value =
      apiError.status === 401
        ? "Invalid username or password."
        : apiError.detail;
  } finally {
    authenticationPending = false;
    isSubmitting.value = false;
  }
}
</script>

<template>
  <AuthLayout
    title="Welcome back"
    subtitle="Sign in to access your financial workspace."
  >
    <form class="space-y-5" novalidate @submit.prevent="handleSubmit">
      <!-- Form-level error -->
      <div
        v-if="formError"
        role="alert"
        class="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
      >
        {{ formError }}
      </div>

      <CustomInput
        id="login-username"
        v-model="username"
        label="Username"
        placeholder="Enter your username"
        autocomplete="username"
        :error="errors.username"
        :disabled="isSubmitting"
        :maxlength="100"
        required
      />

      <CustomInput
        id="login-password"
        v-model="password"
        label="Password"
        type="password"
        placeholder="Enter your password"
        autocomplete="current-password"
        :error="errors.password"
        :disabled="isSubmitting"
        :maxlength="32"
        required
      />

      <CustomButton
        type="submit"
        :loading="isSubmitting"
        loading-text="Signing in..."
        full-width
      >
        Sign in
      </CustomButton>
    </form>

    <div class="mt-8 border-t border-slate-200 pt-6">
      <p class="text-center text-sm text-slate-600">
        Don't have an account?

        <RouterLink
          :to="{ name: 'register' }"
          class="ml-1 font-semibold text-brand-700 hover:text-brand-800 hover:underline focus-visible:rounded-sm focus-visible:outline-2 focus-visible:outline-brand-600"
        >
          Create an account
        </RouterLink>
      </p>
    </div>

    <div
      class="mt-6 flex items-center justify-center gap-2 text-xs text-slate-500"
    >
      <svg
        class="h-4 w-4 shrink-0"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="1.7"
        aria-hidden="true"
      >
        <rect x="5" y="10" width="14" height="11" rx="2" />

        <path stroke-linecap="round" d="M8 10V7a4 4 0 0 1 8 0v3" />
      </svg>

      <span>Authentication required to access your records.</span>
    </div>
  </AuthLayout>
</template>
