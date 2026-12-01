import { createApp } from "vue";
import { createPinia } from "pinia";
import { VueQueryPlugin } from "@tanstack/vue-query";

import router from "./router/index.ts";
import { queryClient } from "./services/queryClient";
import { setupInterceptors } from "./services/setupInterceptors.ts";

import App from "./App.vue";
import "./style.css";

const app = createApp(App);

app.use(createPinia());

app.use(VueQueryPlugin, {
  queryClient,
});

setupInterceptors();

app.use(router);

app.mount("#app");
