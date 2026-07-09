import { defineStore } from "pinia";
import { Direction } from "~~/enums/Direction";
import type { Book } from "~~/types/Book";
import type { Data } from "~~/types/Data";
import type { LinkProps } from "~~/types/LinkProps";
import type { Pageable } from "~~/types/Pageable";

const defaultBook = {
  id: undefined,
  author: "",
  launchDate: "",
  price: 0,
  title: "",
} as Partial<Book>;

const defaultPageable = {
  page: 0,
  size: 12,
  direction: Direction.ASC,
} as Pageable;

export const useMyBooksStore = defineStore("myBooksStore", {
  state: () => ({
    numBooks: 0,
    data: null as Data | null,
    book: { ...defaultBook } as Partial<Book>,
    pageable: { ...defaultPageable },
  }),

  getters: {
    books: (state) => state.data?._embedded?.books ?? [],
    isSomeElements: (state) => {
      if (state.data?.page !== undefined) {
        const elements = state.data?.page?.totalElements;
        return elements > 0 ? true : false;
      }
    },
  },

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

    async findAll() {
      const { books, query } = useRoutesApi();
      const url = `${books.book}?${query(this.pageable)}`;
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

    async remove(id: number, link: LinkProps) {
      try {
        await $fetch(link.href, {
          method: link.type,
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });
        this.removeBookonOnStorage(id);
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    findIndexByIdOnStorage(id: number) {
      return this.data?._embedded.books?.findIndex((index) => index.id === id);
    },

    removeBookonOnStorage(id: number) {
      const index = this.findIndexByIdOnStorage(id);
      if (index !== undefined && index > -1)
        this.data?._embedded.books?.splice(index, 1);
    },

    toBrazilDateFormat(date: string) {
      return date.split("-").reverse().join("/");
    },
  },
});
