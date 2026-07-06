export default defineNuxtRouteMiddleware((to, from) => {
  const store = useMyUserStore();
  const { credentials } = storeToRefs(store);
  const isUserAuthenticated = credentials.value?.authenticated;

  if (!isUserAuthenticated) return navigateTo("/entrar");
});
