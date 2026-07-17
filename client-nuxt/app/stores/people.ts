import { FileTypes } from "~~/enums/FileTypes";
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
  sort: "firstName",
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
      return false;
    },
  },

  actions: {
    async getCount() {
      const { personMappings, getFetchOptions } = useRoutesApi();

      const url = personMappings.count;
      try {
        this.numPeople = await $fetch<number>(url, getFetchOptions("GET"));
      } catch (error) {
        console.error(error);
      }
    },

    async findAll() {
      const { personMappings, query, getFetchOptions } = useRoutesApi();
      const url = `${personMappings.person}?${query(this.pageable)}`;

      try {
        this.data = await $fetch<Data>(url, getFetchOptions("GET"));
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

      const { personMappings, getFetchOptions } = useRoutesApi();

      try {
        const url = `${personMappings.person}/${id}`;
        const person = await $fetch<Person>(url, getFetchOptions("GET"));
        this.person = person;
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async findByName() {
      if (this.firstNameSearch === "") {
        this.pageable.page === 0;
        this.findAll();
        return;
      }

      const { personMappings, query, getFetchOptions } = useRoutesApi();
      const url = `${personMappings.findByName}/${this.firstNameSearch}?${query(this.pageable)}`;

      try {
        this.data = await $fetch<Data>(url, getFetchOptions("GET"));
        return "ok";
      } catch (error) {}
    },

    async create() {
      const { personMappings, getFetchOptions } = useRoutesApi();

      const url = personMappings.person;

      try {
        await $fetch(url, getFetchOptions("POST", this.person));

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
      const { getFetchOptions } = useRoutesApi();

      try {
        if (method) await $fetch(url, getFetchOptions(method, this.person));
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async remove(id: number, link: LinkProps) {
      const url = link.href;
      const method = link.type;
      const { getFetchOptions } = useRoutesApi();

      try {
        if (method) await $fetch(url, getFetchOptions(method));
        this.removePersonOnStorage(id);
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async disable(id: number, link: LinkProps) {
      const url = link.href;
      const method = link.type;
      const { getFetchOptions } = useRoutesApi();

      try {
        if (method) await $fetch(url, getFetchOptions(method));
        this.disablePersonOnStorage(id);
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async getReport(id: number) {
      const { personMappings, getFetchOptions } = useRoutesApi();
      const url = `${personMappings.export}/${id}`;

      try {
        const response = await $fetch<Blob>(
          url,
          getFetchOptions("GET", undefined, FileTypes.PDF),
        );

        if (import.meta.client) {
          const blobUrl = window.URL.createObjectURL(response);
          window.open(blobUrl, "_blank");
          setTimeout(() => window.URL.revokeObjectURL(blobUrl), 1000);
        }
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async exportPage(fileType: FileTypes.PDF | FileTypes.CSV | FileTypes.XLSX) {
      const { personMappings, query, getFetchOptions } = useRoutesApi();
      const url = `${personMappings.exportPage}?${query(this.pageable)}`;

      try {
        const response = await $fetch<Blob>(url, {
          ...getFetchOptions("GET", undefined, fileType),
          responseType: "blob",
        });

        if (import.meta.client) {
          const blobUrl = window.URL.createObjectURL(response);

          // Opcional: Se você quiser que o CSV baixe direto em vez de abrir em nova aba
          if (fileType === FileTypes.CSV) {
            const link = document.createElement("a");
            link.href = blobUrl;
            link.setAttribute("download", `relatorio.csv`);
            document.body.appendChild(link);
            link.click();
            link.remove();
          } else {
            // Mantém o comportamento original para PDF e XLSX
            window.open(blobUrl, "_blank");
          }

          setTimeout(() => window.URL.revokeObjectURL(blobUrl), 1000);
        }
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async massCreation(formData: FormData) {
      const { personMappings, getFetchOptions } = useRoutesApi();

      const response = await $fetch(
        personMappings.massCreation,
        getFetchOptions("POST", formData),
      );
      console.log(response);
    },

    async getPeopleReport(
      fileType: FileTypes.PDF | FileTypes.CSV | FileTypes.XLSX,
    ) {
      this.pageable.size = await this.numPeople;
      this.exportPage(fileType);
    },

    findIndexByIdOnStorage(id: number) {
      return this.data?._embedded.people?.findIndex((index) => index.id === id);
    },

    findPersonByIdOnStorage(id: number) {
      return this.data?._embedded.people?.find((index) => index.id === id);
    },

    removePersonOnStorage(id: number) {
      const index = this.findIndexByIdOnStorage(id);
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
