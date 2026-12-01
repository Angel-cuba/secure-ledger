import { computed, ref } from "vue";
import { defineStore } from "pinia";

import { authService } from "../services/authService";
import { queryClient } from "../services/queryClient";

import type { ILoginRequest, IRegisterRequest } from "../types/auth";

export const useAuthStore = defineStore("auth", () => {
  const accessToken = ref<string | null>(null);
  const username = ref<string | null>(null);

  // The store treats the session as active while an access token is in memory.
  const isAuthenticated = computed(() => accessToken.value !== null);

  /**
   * Signs in through the API. After a successful response, clears the previous
   * session and its cached data before storing the new token and username.
   */
  async function login(request: ILoginRequest): Promise<void> {
    const response = await authService.login(request);

    await clearSession();

    accessToken.value = response.accessToken;
    username.value = request.username;
  }

  /**
   * Creates an account and starts a session with the token returned by the API.
   * Clears any previous session before storing the new token and username.
   */
  async function register(request: IRegisterRequest): Promise<void> {
    const response = await authService.register(request);

    await clearSession();

    accessToken.value = response.accessToken;
    username.value = request.username;
  }

  /**
   * Removes the token and username from memory, cancels in-flight queries,
   * and clears the shared query client's cache.
   */
  async function clearSession(): Promise<void> {
    accessToken.value = null;
    username.value = null;

    await queryClient.cancelQueries();
    queryClient.clear();
  }

  /** Ends the local session and removes its cached data. */
  async function logout(): Promise<void> {
    await clearSession();
  }

  return {
    accessToken,
    username,
    isAuthenticated,
    login,
    register,
    logout,
  };
});
