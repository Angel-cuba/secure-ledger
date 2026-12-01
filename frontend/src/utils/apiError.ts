import axios from "axios";

import type { IErrorDetail } from "../types/api";

export function getApiError(error: unknown): IErrorDetail {
  if (axios.isAxiosError<IErrorDetail>(error)) {
    const response = error.response;

    if (response) {
      const data = response.data;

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
