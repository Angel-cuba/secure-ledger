import { createRouter, createWebHistory } from "vue-router";

import { useAuthStore } from "../stores/authStore";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),

  routes: [
    {
      path: "/",
      redirect: "/transactions",
    },
    {
      path: "/login",
      name: "login",
      component: () => import("../views/LoginView.vue"),
      meta: {
        guestOnly: true,
      },
    },
    {
      path: "/register",
      name: "register",
      component: () => import("../views/RegisterView.vue"),
      meta: {
        guestOnly: true,
      },
    },
    {
      path: "/transactions",
      name: "transactions",
      component: () => import("../views/TransactionsView.vue"),
      meta: {
        requiresAuth: true,
      },
    },
    {
      path: "/:pathMatch(.*)*",
      redirect: "/",
    },
  ],
});

router.beforeEach((to) => {
  const authStore = useAuthStore();

  authStore.clearExpiredSession();

  const hasValidSession = authStore.hasValidSession();

  if (to.meta.requiresAuth && !hasValidSession) {
    return { name: "login" };
  }

  if (to.meta.guestOnly && hasValidSession) {
    return { name: "transactions" };
  }

  return true;
});

export default router;
