import { defineStore } from "pinia";
import type { Credentials } from "~~/types/Credentials";
import type { ResponseCredentials } from "~~/types/ResponseCredentials";

const defaultCredentials: ResponseCredentials = {
  username: "",
  authenticated: false,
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
      credentials: credentialsCookie.value || defaultCredentials,
    };
  },
  actions: {
    async fetchRegister(credentials: Credentials) {
      try {
        const apiRoutes = useRoutesApi();

        await $fetch(apiRoutes.user.register, {
          method: "POST",
          body: credentials,
        });

        const router = useRouter();
        return router.push({
          path: "/entrar",
          query: { username: credentials.username },
        });
      } catch (error: any) {
        // const toastService = useToast();
        // const errorMessage = error?.data?.statusMessage || "";
        // if (errorMessage.includes("Duplicate")) {
        //   toastService.set({
        //     title: Messages.ALERT,
        //     content: Messages.ALERT_DUPLICATED_USER,
        //     schema: "error",
        //   });
        //   toastService.show();
        //   return;
        // }
        // toastService.set({
        //   title: Messages.ALERT,
        //   content: Messages.ALERT_DUPLICATED_USER,
        //   schema: "error",
        // });
        // toastService.show();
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
      } catch (err: any) {
        throw new Error(err);
      }
    },

    login(response: ResponseCredentials) {
      this.credentials.username = response.username;
      this.credentials.authenticated = response.authenticated;
      this.credentials.expiration = response.expiration;
      this.credentials.accessToken = response.accessToken;
      this.credentials.refreshToken = response.refreshToken;
    },

    async logout() {
      this.credentials.username = "";
      this.credentials.authenticated = false;
      this.credentials.expiration = null;
      this.credentials.accessToken = "";
      this.credentials.refreshToken = "";

      const cookie = useCookie("credentials");
      cookie.value = null;

      await nextTick();
      const router = useRouter();
      return router.push("/entrar");
    },
  },
});
