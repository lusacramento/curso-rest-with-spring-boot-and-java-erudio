import { defineStore } from "pinia";

export const useMyPeopleStore = defineStore("myPeopleStore", {
  state: () => ({
    numPeople: 0,
  }),
  actions: {
    async getCount() {
      const url = useRoutesApi().people.count;
      try {
        this.numPeople = await $fetch<number>(url, {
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
