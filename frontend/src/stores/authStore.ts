import { computed, ref } from "vue";
import { defineStore } from "pinia";

import { authService } from "../services/authService";
import { queryClient } from "../services/queryClient";
import { decodeJwt } from "../utils/jwt";

import type {
  IAuthResponse,
  ILoginRequest,
  IRegisterRequest,
} from "../types/auth";

export const useAuthStore = defineStore("auth", () => {
  const accessToken = ref<string | null>(null);
  const userId = ref<string | null>(null);
  const username = ref<string | null>(null);
  const expiresAt = ref<number | null>(null);

  let expirationTimer: ReturnType<typeof setTimeout> | null = null;

  // Only the latest login or registration attempt can update the session.
  let authAttempt = 0;

  // Tracks the presence of a session. Use hasValidSession() to check expiry.
  const isAuthenticated = computed(() => accessToken.value !== null);

  /** Returns false if the attempt was canceled or superseded while in flight. */
  async function authenticate(
    request: () => Promise<IAuthResponse>,
  ): Promise<boolean> {
    const attempt = ++authAttempt;

    try {
      const response = await request();

      if (attempt !== authAttempt) {
        return false;
      }

      const token = response.accessToken;
      const claims = decodeJwt(token);

      if (!claims || claims.exp * 1000 <= Date.now()) {
        throw new Error("Invalid or expired access token");
      }

      clearSession();

      accessToken.value = token;
      userId.value = claims.sub;
      username.value = claims.username;
      expiresAt.value = claims.exp * 1000;

      scheduleExpiration();

      return true;
    } catch (error: unknown) {
      if (attempt !== authAttempt) {
        return false;
      }

      throw error;
    }
  }

  function login(request: ILoginRequest): Promise<boolean> {
    return authenticate(() => authService.login(request));
  }

  function register(request: IRegisterRequest): Promise<boolean> {
    return authenticate(() => authService.register(request));
  }

  // Let the request finish and discard its result when it settles.
  function cancelPendingAuthentication(): void {
    ++authAttempt;
  }

  function hasValidSession(): boolean {
    return (
      accessToken.value !== null &&
      expiresAt.value !== null &&
      Date.now() < expiresAt.value
    );
  }

  // A stale token may belong to a previous session. Clear only a matching session.
  function invalidateSession(token: string): void {
    if (accessToken.value === token) {
      clearSession();
    }
  }

  function clearExpiredSession(): void {
    const token = accessToken.value;

    if (token !== null && !hasValidSession()) {
      invalidateSession(token);
    }
  }

  function scheduleExpiration(): void {
    clearExpirationTimer();

    if (expiresAt.value === null) {
      return;
    }

    const remainingTime = expiresAt.value - Date.now();

    if (remainingTime <= 0) {
      clearExpiredSession();
      return;
    }

    expirationTimer = setTimeout(() => {
      expirationTimer = null;

      // Recheck the deadline in case the timer fires before the token expires.
      if (hasValidSession()) {
        scheduleExpiration();
      } else {
        clearExpiredSession();
      }
    }, remainingTime);
  }

  function clearExpirationTimer(): void {
    if (expirationTimer !== null) {
      clearTimeout(expirationTimer);
      expirationTimer = null;
    }
  }

  function clearSession(): void {
    clearExpirationTimer();

    accessToken.value = null;
    userId.value = null;
    username.value = null;
    expiresAt.value = null;

    // Drop cached data from the previous session before another account can use the app.
    queryClient.clear();
  }

  async function logout(): Promise<void> {
    cancelPendingAuthentication();
    clearSession();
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
    cancelPendingAuthentication,
    clearExpiredSession,
    invalidateSession,
  };
});
