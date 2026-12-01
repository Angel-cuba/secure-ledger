<script setup lang="ts">
import { ref, onBeforeUnmount } from "vue";
import { RouterLink, useRouter } from "vue-router";

import AuthLayout from "../components/auth/AuthLayout.vue";
import CustomInput from "../components/ui/CustomInput.vue";
import CustomButton from "../components/ui/CustomButton.vue";

import { useAuthStore } from "../stores/authStore";
import { getApiError } from "../utils/apiError";
import { validateRegister } from "../utils/authValidation";

import type { AuthValidationErrors } from "../utils/authValidation";
import type { IRegisterRequest } from "../types/auth";

const router = useRouter();
const authStore = useAuthStore();

const username = ref("");
const password = ref("");
const confirmPassword = ref("");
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

  const request: IRegisterRequest = {
    username: username.value,
    password: password.value,
  };

  errors.value = validateRegister(request, confirmPassword.value);

  if (Object.keys(errors.value).length > 0) {
    return;
  }

  isSubmitting.value = true;
  authenticationPending = true;

  try {
    const authenticated = await authStore.register(request);

    authenticationPending = false;

    if (!authenticated) {
      return;
    }

    password.value = "";
    confirmPassword.value = "";

    await router.replace({ name: "transactions" });
  } catch (error: unknown) {
    const apiError = getApiError(error);

    if (apiError.status === 422 && apiError.errors) {
      errors.value = {
        username: apiError.errors.username,
        password: apiError.errors.password,
      };
    }

    if (apiError.status === 409) {
      errors.value.username = "This username is already in use.";
    } else {
      formError.value = apiError.detail;
    }
  } finally {
    authenticationPending = false;
    isSubmitting.value = false;
  }
}
</script>
<template>
  <AuthLayout
    title="Create your account"
    subtitle="Get started with your personal financial workspace."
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

      <div>
        <CustomInput
          id="register-username"
          v-model="username"
          label="Username"
          placeholder="Choose a username"
          autocomplete="username"
          :error="errors.username"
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
          :error="errors.password"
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
        :error="errors.confirmPassword"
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
