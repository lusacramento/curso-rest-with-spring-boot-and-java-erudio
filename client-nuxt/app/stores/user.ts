import { defineStore } from "pinia";
import type { Credentials } from "~~/types/Credentials";
import type { ResponseCredentials } from "~~/types/ResponseCredentials";

import { Messages } from "~~/enums/Messages";
import { useToast } from "~/composables/toast";

const defaultCredentials: ResponseCredentials = {
  user: "",
  authenticated: false, // Nota: Garanta que o nome coincida com o seu type (ex: isAuthenticated ou authenticated)
  expiration: null,
  accessToken: "",
  refreshToken: "",
};

export const useMyUserStore = defineStore("myUserStore", {
  state: () => {
    const credentialsCookie = useCookie<ResponseCredentials>("credentials", {
      default: () => defaultCredentials,
      watch: true,
    });

    return {
      credentials: credentialsCookie.value
        ? credentialsCookie
        : ref(defaultCredentials),
    };
  },
  actions: {
    async fetchRegister(credentials: Credentials) {
      try {
        await $fetch(useRoutesApi().user.register, {
          method: "POST",
          body: credentials,
        });

        return navigateTo({
          path: "/entrar",
          query: { username: credentials.username },
        });
      } catch (error: any) {
        const toastService = useToast();
        const errorMessage = error.data.statusMessage;
        if (errorMessage.includes("Duplicate")) {
          toastService.setToast({
            title: Messages.ALERT,
            content: Messages.ALERT_DUPLICATED_USER,
            schema: "error",
          });

          toastService.show();
          return;
        }

        toastService.setToast({
          title: Messages.ALERT,
          content: Messages.ALERT_DUPLICATED_USER,
          schema: "error",
        });

        toastService.show();
      }
    },

    async fetchLogin(credentials: Credentials) {
      try {
        const response = await $fetch<ResponseCredentials>(
          useRoutesApi().user.login,
          {
            method: "POST",
            body: credentials,
          },
        );

        this.login(response);

        const cookie = useCookie<ResponseCredentials>("credentials");
        cookie.value = { ...response };

        return navigateTo("/dashboard");
      } catch (err: any) {
        const toastService = useToast();
        toastService.setToast({
          title: Messages.ERROR,
          content: Messages.BAD_CREDENTIALS,
          schema: "error",
        });
        toastService.show();
      }
    },

    login(response: ResponseCredentials) {
      this.credentials.user = response.user;
      this.credentials.authenticated = response.authenticated;
      this.credentials.expiration = response.expiration;
      this.credentials.accessToken = response.accessToken;
      this.credentials.refreshToken = response.refreshToken;
    },

    async logout() {
      this.credentials.user = "";
      this.credentials.authenticated = false;
      this.credentials.expiration = null;
      this.credentials.accessToken = "";
      this.credentials.refreshToken = "";

      const cookie = useCookie("credentials");
      cookie.value = null;

      await nextTick();
      return navigateTo("/entrar");
    },
  },
});
