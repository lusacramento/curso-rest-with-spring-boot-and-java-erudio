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

    async findOne(id: number) {
      const bookOnStorage = this.findBookByIdOnStorage(id);
      if (bookOnStorage) {
        this.book = { ...bookOnStorage };
        return;
      }

      try {
        const url = `${useRoutesApi().books.book}/${id}`;
        const book = await $fetch<Book>(url, {
          method: "GET",
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });
        this.book = book;
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async create() {
      this.book.launchDate = this.toUniversalDateFormat(this.book.launchDate);

      const url = useRoutesApi().books.book;

      try {
        await $fetch(url, {
          method: "POST",
          body: this.book,
          headers: {
            authorization: useMyUserStore().getTokenWithBearer(),
          },
        });

        this.resetBookToDefaultValues();
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async update() {
      this.book.launchDate = this.toUniversalDateFormat(this.book.launchDate);

      const url = this.book._links?.update.href;
      if (!url) return;

      const method = this.book._links?.update.type;

      try {
        await $fetch(url, {
          method: method,
          body: this.book,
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
        this.removeBookonOnStorage(id);
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    findIndexByIdOnStorage(id: number) {
      return this.data?._embedded.books?.findIndex((index) => index.id === id);
    },

    findBookByIdOnStorage(id: number) {
      return this.data?._embedded.books?.find((index) => index.id === id);
    },

    removeBookonOnStorage(id: number) {
      const index = this.findIndexByIdOnStorage(id);
      if (index !== undefined && index > -1)
        this.data?._embedded.books?.splice(index, 1);
    },

    resetBookToDefaultValues() {
      this.book = { ...defaultBook };
    },

    toBrazilDateFormat(date: string) {
      return date.split("-").reverse().join("/");
    },

    toUniversalDateFormat(dataInput: string | Date | null | undefined): string {
      if (!dataInput) return "";

      const dataObj = new Date(dataInput);

      if (isNaN(dataObj.getTime())) {
        return "";
      }

      return dataObj.toISOString().split("T")[0] ?? "";
    },

    getPrevPage() {
      this.pageable.page--;
      this.findAll();
    },

    getNextPage() {
      this.pageable.page++;
      this.findAll();
    },
  },
});
