import { Messages } from "~~/enums/Messages";

export default defineNuxtRouteMiddleware((to, from) => {
  const store = useMyUserStore();
  const { credentials } = storeToRefs(store);
  const isUserAuthenticated = credentials.value?.authenticated;

  if (from.path === "/dashboard") {
    const successLogoutMessage = {
      headerText: Messages.SUCCESS_LOGOUT_TITLE,
      bodyText: Messages.SUCCESS_LOGOUT_TEXT,
      schema: "alert",
    };
    to.meta.toast = { ...successLogoutMessage };
  }

  if (from.path === "/cadastrar" && to.query.username) {
    const successRegisterMessage = {
      headerText: Messages.SUCCESS_TITLE,
      bodyText: Messages.SUCCESS_REGISTERED_USER_TEXT,
      schema: "success",
    };
    to.meta.toast = { ...successRegisterMessage };
  }

  if (isUserAuthenticated) {
    return navigateTo("/dashboard");
  }
});
