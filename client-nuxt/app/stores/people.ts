import type { Data } from "./../../types/Data";
import { defineStore } from "pinia";

export const useMyPeopleStore = defineStore("myPeopleStore", {
  state: () => ({
    numPeople: 0,
    data: null as Data | null,
  }),

  getters: {
    people: (state) => state.data?._embedded?.people ?? [],
  },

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

    async findAll() {
      const url = useRoutesApi().people.person;
      try {
        this.data = await $fetch<Data>(url, {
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
