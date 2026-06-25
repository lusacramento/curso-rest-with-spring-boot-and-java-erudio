import { defineStore } from "pinia";
import type { Credentials } from "~~/types/Credentials";
import type { ResponseCredentials } from "~~/types/ResponseCredentials";
import type { Dashboard } from "~~/types/Dashboard";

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

    const dashboard = {
      numPerson: 0,
      numBooks: 0,
    } as Dashboard;

    return {
      credentials: credentialsCookie.value
        ? credentialsCookie
        : ref(defaultCredentials),
      dashboard,
    };
  },
  actions: {
    async fetchRegister(credentials: Credentials) {
      try {
        const response = await $fetch("/api/user/signup", {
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
            headerText: Messages.ALERT_TITLE,
            bodyText: Messages.ALERT_DUPLICATED_USER_TEXT,
            schema: "error",
          });

          toastService.show();
          return;
        }

        toastService.setToast({
          headerText: Messages.ALERT_TITLE,
          bodyText: Messages.ALERT_DUPLICATED_USER_TEXT,
          schema: "error",
        });

        toastService.show();
      }
    },

    async fetchLogin(credentials: Credentials) {
      try {
        const response = await $fetch<ResponseCredentials>("/api/user/signin", {
          method: "POST",
          body: credentials,
        });

        this.login(response);

        const cookie = useCookie<ResponseCredentials>("credentials");
        cookie.value = { ...response };

        return navigateTo("/dashboard");
      } catch (err: any) {
        const toastService = useToast();
        toastService.setToast({
          headerText: Messages.BAD_CREDENTIALS_TITLE,
          bodyText: Messages.BAD_CREDENTIALS_TEXT,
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

    async fetchDashboardData() {
      try {
        const response = (await $fetch("/api/dashboard", {
          method: "POST",
          body: { accessToken: this.credentials.accessToken },
        })) as Dashboard;

        this.dashboard = { ...response };
        console.log(response);
      } catch (error) {}
    },
  },
});
