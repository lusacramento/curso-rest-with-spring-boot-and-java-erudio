import { FileTypes } from "./../../enums/FileTypes";
import { useRoutesApi } from "./../composables/routesApi";
import { defineStore } from "pinia";
import type { Data } from "./../../types/Data";
import type { LinkProps } from "~~/types/LinkProps";
import type { Person } from "~~/types/Person";
import { Gender } from "~~/enums/Gender";
import { Direction } from "~~/enums/Direction";
import type { Pageable } from "~~/types/Pageable";

const defaultPerson = {
  id: undefined,
  firstName: "",
  lastName: "",
  address: "",
  gender: Gender.MALE,
  profileUrl: "",
  photoUrl: "",
  enabled: true,
} as Partial<Person>;

const defaultPageable = {
  page: 0,
  size: 12,
  direction: Direction.ASC,
} as Pageable;

export const useMyPeopleStore = defineStore("myPeopleStore", {
  state: () => ({
    numPeople: 0,
    data: null as Data | null,
    person: { ...defaultPerson } as Partial<Person>,
    pageable: { ...defaultPageable },
    firstNameSearch: "",
  }),

  getters: {
    people: (state) => state.data?._embedded?.people ?? [],
    page: (state) => state.data?.page,
    isSomeElements: (state) => {
      if (state.data?.page !== undefined) {
        const elements = state.data?.page?.totalElements;
        return elements > 0 ? true : false;
      }
    },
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
      const { people, query } = useRoutesApi();
      const url = `${people.person}?${query(this.pageable)}`;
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

    async findOne(id: number) {
      const personOnStorage = this.findPersonByIdOnStorage(id);
      if (personOnStorage) {
        this.person = { ...personOnStorage };
        return;
      }

      try {
        const url = `${useRoutesApi().people.person}/${id}`;
        const person = await $fetch<Person>(url, {
          method: "GET",
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });
        this.person = person;
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async findByName() {
      const { findByName } = useRoutesApi().people;
      const { query } = useRoutesApi();
      const url = `${findByName}/${this.firstNameSearch}?${query(this.pageable)}`;

      try {
        this.data = await $fetch<Data>(url, {
          method: "GET",
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });
        return "ok";
      } catch (error) {}
    },

    async create() {
      const url = useRoutesApi().people.person;

      try {
        await $fetch(url, {
          method: "POST",
          body: this.person,
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });

        this.resetPersonToDefaultValues();
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async update() {
      const url = this.person._links?.update.href;
      if (!url) return;

      const method = this.person._links?.update.type;

      try {
        await $fetch(url, {
          method: method,
          body: this.person,
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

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

    async disable(id: number, link: LinkProps) {
      try {
        await $fetch(link.href, {
          method: link.type,
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });
        this.disablePersonOnStorage(id);
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async getReport(id: number) {
      const url = `${useRoutesApi().people.export}/${id}`;
      try {
        const response = await $fetch<Blob>(url, {
          method: "GET",
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
            accept: FileTypes.PDF,
          },
        });

        if (import.meta.client) {
          const blobUrl = window.URL.createObjectURL(response);
          window.open(blobUrl, "_blank");
          setTimeout(() => window.URL.revokeObjectURL(blobUrl), 1000);
        }
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async exportPage() {
      const { exportPage } = useRoutesApi().people;
      const { query } = useRoutesApi();
      const url = `${exportPage}?${query(this.pageable)}`;

      try {
        const response = await $fetch<Blob>(url, {
          method: "GET",
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
            accept: FileTypes.PDF,
          },
        });

        if (import.meta.client) {
          const blobUrl = window.URL.createObjectURL(response);
          window.open(blobUrl, "_blank");
          setTimeout(() => window.URL.revokeObjectURL(blobUrl), 1000);
        }
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    findIndexByIdOnStorage(id: number) {
      return this.data?._embedded.people?.findIndex((index) => index.id === id);
    },

    findPersonByIdOnStorage(id: number) {
      return this.data?._embedded.people?.find((index) => index.id === id);
    },

    removePersonOnStorage(id: number) {
      const index = this.findIndexByIdOnStorage(id);
      console.log(index);
      if (index !== undefined && index > -1)
        this.data?._embedded.people?.splice(index, 1);
    },

    disablePersonOnStorage(id: number) {
      const person = this.findPersonByIdOnStorage(id);
      if (person) {
        person.enabled = false;
      }
    },

    resetPersonToDefaultValues() {
      this.person = { ...defaultPerson };
    },

    getPrevPage() {
      this.pageable.page--;
      this.firstNameSearch === "" ? this.findAll() : this.findByName();
    },

    getNextPage() {
      this.pageable.page++;
      this.firstNameSearch === "" ? this.findAll() : this.findByName();
    },
  },
});
