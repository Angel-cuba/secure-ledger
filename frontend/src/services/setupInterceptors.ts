import { AxiosError } from "axios";

import api from "./api";
import { useAuthStore } from "../stores/authStore";

/**
 * Installs authentication interceptors on the shared API client.
 * Call once after Pinia is active so the interceptors can access the auth store.
 */
export function setupInterceptors(): void {
  const authStore = useAuthStore();

  api.interceptors.request.use(async (config) => {
    // Login and registration can run before a session exists.
    const isPublicEndpoint =
      config.url === "/auth/login" || config.url === "/auth/register";

    if (isPublicEndpoint) {
      return config;
    }

    // Clear the local session and reject protected requests before they reach the API.
    if (!authStore.hasValidSession()) {
      await authStore.logout();

      throw new AxiosError(
        "Authentication is required or the session has expired.",
        "ERR_SESSION_EXPIRED",
        config,
      );
    }

    config.headers.set("Authorization", `Bearer ${authStore.accessToken}`);

    return config;
  });

  api.interceptors.response.use(
    (response) => response,

    async (error: unknown) => {
      if (error instanceof AxiosError && error.response?.status === 401) {
        // A late 401 may belong to a previous session. Compare the failed
        // request's token with the current one before logging out.
        const requestAuthorization = error.config?.headers.get("Authorization");

        const currentAuthorization = authStore.accessToken
          ? `Bearer ${authStore.accessToken}`
          : null;

        if (
          currentAuthorization !== null &&
          requestAuthorization === currentAuthorization
        ) {
          await authStore.logout();
        }
      }

      return Promise.reject(error);
    },
  );
}
