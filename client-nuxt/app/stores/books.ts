import { defineStore } from "pinia";
import { Direction } from "~~/enums/Direction";
import { FileTypes } from "~~/enums/FileTypes";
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
  sort: "author",
} as Pageable;

export const useMyBooksStore = defineStore("myBooksStore", {
  state: () => ({
    numBooks: 0,
    data: null as Data | null,
    book: { ...defaultBook } as Partial<Book>,
    pageable: { ...defaultPageable },
    authorOrTitleSearch: "",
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
      const { bookMappings, getFetchOptions } = useRoutesApi();

      const url = bookMappings.count;
      try {
        this.numBooks = await $fetch<number>(url, getFetchOptions("GET"));
      } catch (error) {
        console.error(error);
      }
    },

    async findAll() {
      const { bookMappings, query, getFetchOptions } = useRoutesApi();
      const url = `${bookMappings.book}?${query(this.pageable)}`;

      try {
        this.data = await $fetch<Data>(url, getFetchOptions("GET"));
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

      const { bookMappings, getFetchOptions } = useRoutesApi();

      try {
        const url = `${bookMappings.book}/${id}`;
        const book = await $fetch<Book>(url, getFetchOptions("GET"));
        this.book = book;
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async findByAuthorOrTitle() {
      if (this.authorOrTitleSearch === "") {
        this.pageable.page === 0;
        this.findAll();
        return;
      }

      const { bookMappings, query, getFetchOptions } = useRoutesApi();
      const url = `${bookMappings.findByAuthorOrTitle}/${this.authorOrTitleSearch}?${query(this.pageable)}`;

      try {
        this.data = await $fetch<Data>(url, getFetchOptions("GET"));
        return "ok";
      } catch (error) {}
    },

    async create() {
      this.book.launchDate = this.toUniversalDateFormat(this.book.launchDate);
      const { bookMappings, getFetchOptions } = useRoutesApi();
      const url = bookMappings.book;

      try {
        await $fetch(url, getFetchOptions("POST", this.book));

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
      const { getFetchOptions } = useRoutesApi();

      try {
        if (method) await $fetch(url, getFetchOptions(method, this.book));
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
        this.removeBookonOnStorage(id);
        return "ok";
      } catch (error: any) {
        throw new Error(error.message);
      }
    },

    async exportPage(fileType: FileTypes.PDF | FileTypes.CSV | FileTypes.XLSX) {
      const { bookMappings, query, getFetchOptions } = useRoutesApi();
      const url = `${bookMappings.exportPage}?${query(this.pageable)}`;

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

    async getBooksReport(
      fileType: FileTypes.PDF | FileTypes.CSV | FileTypes.XLSX,
    ) {
      this.pageable.size = await this.numBooks;
      this.exportPage(fileType);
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
      this.authorOrTitleSearch === ""
        ? this.findAll()
        : this.findByAuthorOrTitle();
    },

    getNextPage() {
      this.pageable.page++;
      this.authorOrTitleSearch === ""
        ? this.findAll()
        : this.findByAuthorOrTitle();
    },
  },
});
