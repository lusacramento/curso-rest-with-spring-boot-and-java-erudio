import { defineStore } from "pinia";
import type { Data } from "./../../types/Data";
import type { LinkProps } from "~~/types/LinkProps";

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

    update() {},

    async remove(id: number, link: LinkProps) {
      try {
        await $fetch(link.href, {
          method: link.type,
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });
        this.removePersonOnStorage(id);
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    findByIdOnStorage(id: number) {
      return this.data?._embedded.people?.findIndex((index) => index.id === id);
    },

    removePersonOnStorage(id: number) {
      const index = this.findByIdOnStorage(id);
      console.log(index);
      if (index !== undefined && index > -1)
        this.data?._embedded.people?.splice(index, 1);
    },
  },
});
