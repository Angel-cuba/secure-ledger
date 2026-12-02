import { QueryClient } from "@tanstack/vue-query";

export const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      // Show failed reads immediately so the view can offer a manual retry.
      retry: false,
      // Cached data is immediately eligible for a refresh on mount or window focus.
      staleTime: 0,
    },
    mutations: {
      retry: false,
    },
  },
});
