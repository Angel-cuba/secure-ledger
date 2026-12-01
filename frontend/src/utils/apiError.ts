import axios from "axios";
import type { IErrorDetail } from "../types/api";

/**
 * Converts an error into a displayable message and status.
 * A status of 0 indicates that no HTTP status is available.
 */
export function getApiError(error: unknown): IErrorDetail {
  if (axios.isAxiosError<IErrorDetail>(error)) {
    // The request interceptor rejects expired sessions locally and has no HTTP response.
    if (error.code === "ERR_SESSION_EXPIRED") {
      return {
        status: 401,
        title: "Session expired",
        detail: "Please log in again to continue.",
      };
    }

    const response = error.response;

    if (response) {
      const data = response.data;

      // Keep the server's error details and use the status from the HTTP response.
      if (data && typeof data === "object" && typeof data.detail === "string") {
        return {
          ...data,
          status: response.status,
        };
      }

      return {
        status: response.status,
        title: "Request failed",
        detail: "The server could not complete the request.",
      };
    }

    // Axios can report a timeout with either code, depending on its configuration.
    if (error.code === "ECONNABORTED" || error.code === "ETIMEDOUT") {
      return {
        status: 0,
        title: "Request timeout",
        detail: "The request timed out. Please try again.",
      };
    }

    return {
      status: 0,
      title: "Connection error",
      detail: "Unable to connect to the server. Please try again.",
    };
  }

  return {
    status: 0,
    title: "Unexpected error",
    detail: "An unexpected error occurred. Please try again.",
  };
}
