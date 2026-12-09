import { defineStore } from "pinia";
import type { Credentials } from "~~/types/Credentials";
import type { ResponseCredentials } from "~~/types/ResponseCredentials";

const defaultCredentials: Partial<ResponseCredentials> = {
  username: "",
  authenticated: false,
  expiration: null,
  accessToken: "",
  refreshToken: "",
  roles: [],
};

export const useMyUserStore = defineStore("myUserStore", {
  state: () => {
    const credentialsCookie = useCookie<Partial<ResponseCredentials>>(
      "credentials",
      {
        default: () => ({ ...defaultCredentials, roles: [] }),
        watch: true,
      },
    );

    return {
      credentials: credentialsCookie.value || defaultCredentials,
    };
  },

  getters: {
    userRoles: (state): string[] => state.credentials.roles ?? [],
    canManage(): boolean {
      return (
        this.userRoles.includes("ADMIN") || this.userRoles.includes("MANAGER")
      );
    },
  },
  
  actions: {
    async fetchRegister(credentials: Credentials) {
      try {
        const apiRoutes = useRoutesApi();

        await $fetch(apiRoutes.user.register, {
          method: "POST",
          body: credentials,
        });

        return "ok";
      } catch (error: any) {
        const errorMessage = error?.data.message || "";
        throw new Error(errorMessage);
      }
    },

    async fetchLogin(credentials: Credentials) {
      try {
        const apiRoutes = useRoutesApi();

        const response = await $fetch<ResponseCredentials>(
          apiRoutes.user.login,
          {
            method: "POST",
            body: credentials,
          },
        );

        await this.login(response);

        const cookie = useCookie<ResponseCredentials>("credentials");
        cookie.value = { ...response };

        return "ok";
      } catch (error: any) {
        throw new Error(error);
      }
    },

    login(response: ResponseCredentials) {
      this.credentials.idUser = response.idUser;
      this.credentials.username = response.username;
      this.credentials.authenticated = response.authenticated;
      this.credentials.expiration = response.expiration;
      this.credentials.accessToken = response.accessToken;
      this.credentials.refreshToken = response.refreshToken;
      this.credentials.roles = response.roles ?? [];
    },

    async logout() {
      this.credentials = { ...defaultCredentials };
      const cookie = useCookie("credentials");
      cookie.value = null;

      return "ok";
    },

    getTokenWithBearer() {
      return `Bearer ${this.credentials.accessToken}`;
    },
  },
});
