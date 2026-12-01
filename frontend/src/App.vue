<script setup lang="ts">
import { watch } from "vue";
import { RouterView, useRoute, useRouter } from "vue-router";

import { useAuthStore } from "./stores/authStore";

const authStore = useAuthStore();
const router = useRouter();
const route = useRoute();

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
