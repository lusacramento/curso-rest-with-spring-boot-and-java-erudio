// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  compatibilityDate: "2025-07-15",
  devtools: { enabled: true },
  devServer: {
    port: 3000,
  },

  sourcemap: {
    server: true,
    client: true,
  },

  runtimeConfig: {
    public: {
    apiBaseUrl: "",
  },

  css: ["bootstrap/dist/css/bootstrap.min.css"],
  modules: ["usebootstrap", "@pinia/nuxt", "@nuxtjs/google-fonts"],
});
