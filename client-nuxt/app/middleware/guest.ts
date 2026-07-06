import { Messages } from "~~/enums/Messages";
import type { ResponseCredentials } from "~~/types/ResponseCredentials";

export default defineNuxtRouteMiddleware(async (to, from) => {
  const credentialsCookie = useCookie<ResponseCredentials>("credentials");
  const isUserAuthenticated = credentialsCookie.value?.authenticated;

  if (isUserAuthenticated) return navigateTo("/dashboard");

  return;
});
