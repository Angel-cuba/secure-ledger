import { createApp } from "vue";
import { createPinia } from "pinia";
import { VueQueryPlugin } from "@tanstack/vue-query";

import { queryClient } from "./services/queryClient";

import App from "./App.vue";
import "./style.css";

const app = createApp(App);

app.use(createPinia());

app.use(VueQueryPlugin, {
  queryClient,
});

app.mount("#app");
