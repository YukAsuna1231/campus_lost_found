// main.js
import { createSSRApp } from "vue";
import * as Pinia from "pinia";
import { createUnistorage } from "pinia-plugin-unistorage";
import App from "./App.vue";
import {
  getBaseUrl,
  getWsBaseUrl,
  resetApiConfig,
  setBaseUrl,
  setWsBaseUrl,
} from "./utils/config";

export function createApp() {
  const app = createSSRApp(App);

  const store = Pinia.createPinia();

  // 关键代码 👇
  store.use(createUnistorage());

  app.use(store);
  app.config.globalProperties.$apiConfig = {
    getBaseUrl,
    getWsBaseUrl,
    setBaseUrl,
    setWsBaseUrl,
    resetApiConfig,
  };

  return {
    app,
    Pinia, // 此处必须将 Pinia 返回
  };
}
