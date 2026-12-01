import { AxiosError } from "axios";

import api from "./api";
import { useAuthStore } from "../stores/authStore";

/** Installs the shared API client's auth interceptors. Call once after Pinia is active. */
export function setupInterceptors(): void {
  const authStore = useAuthStore();

  api.interceptors.request.use((config) => {
    // Login and registration establish a session, so send them without a bearer token.
    const isPublicEndpoint =
      config.url === "/auth/login" || config.url === "/auth/register";

    if (isPublicEndpoint) {
      return config;
    }

    // The expiration timer can be delayed. Check the session before sending the request.
    authStore.clearExpiredSession();

    if (!authStore.hasValidSession()) {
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

    (error: unknown) => {
      if (error instanceof AxiosError && error.response?.status === 401) {
        // A delayed 401 can belong to an earlier session. Clear only the session
        // whose token was sent with the failed request.
        const requestAuthorization = error.config?.headers.get("Authorization");

        const currentToken = authStore.accessToken;

        if (
          currentToken !== null &&
          requestAuthorization === `Bearer ${currentToken}`
        ) {
          authStore.invalidateSession(currentToken);
        }
      }

      return Promise.reject(error);
    },
  );
}
