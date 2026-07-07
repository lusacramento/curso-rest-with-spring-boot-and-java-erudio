import { defineStore } from "pinia";

export const useMyBooksStore = defineStore("myBooksStore", {
  state: () => ({
    numBooks: 0,
  }),
  actions: {
    async getCount() {
      const url = useRoutesApi().books.count;
      try {
        this.numBooks = await $fetch<number>(url, {
          method: "GET",
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });
      } catch (error) {
        console.error(error);
      }
    },
  },
});
