export default defineNuxtRouteMiddleware((to, from) => {
  const store = useMyUserStore();
  const { credentials } = storeToRefs(store);
  const isUserAuthenticated = credentials.value?.authenticated;

  to.meta.show = from.path === "/dashboard" ? true : false;
  if (isUserAuthenticated) {
    return navigateTo("/dashboard");
  }
});
