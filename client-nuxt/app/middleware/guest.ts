import type { ResponseCredentials } from "~~/types/ResponseCredentials";

export default defineNuxtRouteMiddleware((to, from) => {
  const credentialsCookie = useCookie<ResponseCredentials>("credentials");

  const isUserAuthenticated = credentialsCookie.value?.authenticated;

  to.meta.show = from.path === "/entrar" ? true : false;

  if (!isUserAuthenticated) {
    to.meta.show = from.path === "/dashboard" ? true : false;
    return navigateTo("/entrar");
  }
});
