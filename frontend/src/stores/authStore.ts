import { computed, ref } from "vue";
import { defineStore } from "pinia";

import { authService } from "../services/authService";
import { queryClient } from "../services/queryClient";
import { decodeJwt, isTokenExpired } from "../utils/jwt";

import type { ILoginRequest, IRegisterRequest } from "../types/auth";

export const useAuthStore = defineStore("auth", () => {
  const accessToken = ref<string | null>(null);
  const userId = ref<string | null>(null);
  const username = ref<string | null>(null);
  const expiresAt = ref<number | null>(null);

  let expirationTimer: ReturnType<typeof setTimeout> | null = null;

  // Tracks whether a token is in memory. Use hasValidSession() to check its expiry.
  const isAuthenticated = computed(() => accessToken.value !== null);

  /** Signs in through the API and starts a session with the returned token. */
  async function login(request: ILoginRequest): Promise<void> {
    const response = await authService.login(request);

    await initializeSession(response.accessToken);
  }

  /** Creates an account through the API and signs in with the returned token. */
  async function register(request: IRegisterRequest): Promise<void> {
    const response = await authService.register(request);

    await initializeSession(response.accessToken);
  }

  /**
   * Checks the token's claims and expiry before replacing the previous session.
   * Stores the user details from the token and schedules automatic logout.
   */
  async function initializeSession(token: string): Promise<void> {
    const payload = decodeJwt(token);

    if (!payload || isTokenExpired(token)) {
      throw new Error("Invalid or expired access token");
    }

    await clearSession();

    accessToken.value = token;
    userId.value = payload.sub;
    username.value = payload.username;
    // The JWT expiry is in seconds, while browser timers use milliseconds.
    expiresAt.value = payload.exp * 1000;

    scheduleExpiration();
  }

  /** Schedules logout at the token's expiry, or logs out immediately if it has passed. */
  function scheduleExpiration(): void {
    clearExpirationTimer();

    if (expiresAt.value === null) {
      return;
    }

    const remainingTime = expiresAt.value - Date.now();

    if (remainingTime <= 0) {
      void logout();
      return;
    }

    expirationTimer = setTimeout(() => {
      void logout();
    }, remainingTime);
  }

  /** Cancels the pending automatic logout when a session ends or is replaced. */
  function clearExpirationTimer(): void {
    if (expirationTimer !== null) {
      clearTimeout(expirationTimer);
      expirationTimer = null;
    }
  }

  /** Checks the current token's expiry on demand, even if the timer has yet to run. */
  function hasValidSession(): boolean {
    return accessToken.value !== null && !isTokenExpired(accessToken.value);
  }

  /**
   * Resets local session state, cancels in-flight queries, and clears the cache
   * so the next session starts without data from the previous user.
   */
  async function clearSession(): Promise<void> {
    clearExpirationTimer();

    accessToken.value = null;
    userId.value = null;
    username.value = null;
    expiresAt.value = null;

    await queryClient.cancelQueries();
    queryClient.clear();
  }

  /** Ends the local session and waits for query cleanup to finish. */
  async function logout(): Promise<void> {
    await clearSession();
  }

  return {
    accessToken,
    userId,
    username,
    expiresAt,
    isAuthenticated,
    hasValidSession,
    login,
    register,
    logout,
  };
});
