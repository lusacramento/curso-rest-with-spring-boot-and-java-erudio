import { Messages } from "~~/enums/Messages";

export default defineNuxtRouteMiddleware((to, from) => {
  const store = useMyUserStore();
  const { credentials } = storeToRefs(store);
  const isUserAuthenticated = credentials.value?.authenticated;

  if (from.path === "/dashboard") {
    const successLogoutMessage = {
      title: Messages.ALERT,
      content: Messages.SUCCESS_LOGOUT,
      schema: "alert",
    };
    to.meta.toast = { ...successLogoutMessage };
  }

  if (from.path === "/cadastrar" && to.query.username) {
    const successRegisterMessage = {
      title: Messages.SUCCESS,
      content: Messages.SUCCESS_REGISTERED_USER,
      schema: "success",
    };
    to.meta.toast = { ...successRegisterMessage };
  }

  if (isUserAuthenticated) {
    return navigateTo("/dashboard");
  }
});
