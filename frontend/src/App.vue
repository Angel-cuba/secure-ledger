<script setup lang="ts">
import { onMounted, onUnmounted, watch } from "vue";

import { RouterView, useRoute, useRouter } from "vue-router";

import { useAuthStore } from "./stores/authStore";

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();

// Background tabs can delay the expiration timer. Recheck when the app becomes visible or gains focus.
function handleVisibilityChange(): void {
  if (document.visibilityState === "visible") {
    authStore.clearExpiredSession();
  }
}

function handleWindowFocus(): void {
  authStore.clearExpiredSession();
}

onMounted(() => {
  document.addEventListener("visibilitychange", handleVisibilityChange);

  window.addEventListener("focus", handleWindowFocus);

  authStore.clearExpiredSession();
});

onUnmounted(() => {
  document.removeEventListener("visibilitychange", handleVisibilityChange);

  window.removeEventListener("focus", handleWindowFocus);
});

// The router guard runs on navigation. This watcher redirects if the session ends
// while the user is already on a protected page.
watch(
  () => authStore.isAuthenticated,
  (isAuthenticated) => {
    if (!isAuthenticated && route.meta.requiresAuth) {
      void router.replace({ name: "login" });
    }
  },
);
</script>

<template>
  <RouterView />
</template>
