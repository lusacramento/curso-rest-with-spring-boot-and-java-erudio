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
  },

  app: {
    pageTransition: { name: "page", mode: "out-in" },
  },

  css: ["bootstrap/dist/css/bootstrap.min.css", "~~/assets/styles/main.css"],
  modules: [
    "usebootstrap",
    "@pinia/nuxt",
    "@nuxtjs/google-fonts",
    "nuxt-bootstrap-icons",
  ],
});
