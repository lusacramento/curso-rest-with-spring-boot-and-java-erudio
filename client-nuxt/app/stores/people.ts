import { ref, computed } from "vue";
import { defineStore } from "pinia";
import { FileTypes } from "~~/enums/FileTypes";
import { useRoutesApi } from "./../composables/routesApi";
import { Gender } from "~~/enums/Gender";
import { Direction } from "~~/enums/Direction";
import type { Data } from "./../../types/Data";
import type { LinkProps } from "~~/types/LinkProps";
import type { Person } from "~~/types/Person";
import type { Pageable } from "~~/types/Pageable";
import type { Book } from "~~/types/Book";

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

export const useMyPeopleStore = defineStore("myPeopleStore", () => {
  // Inicialização estável na raiz da store: elimina erros de injeção de contexto (useNuxtApp)
  const { personMappings, personBookMapping, query, getFetchOptions } =
    useRoutesApi();

  // --- STATE ---
  const numPeople = ref<number>(0);
  const data = ref<Data | null>(null);
  const person = ref<Partial<Person>>({ ...defaultPerson });
  const pageable = ref<Pageable>({ ...defaultPageable });
  const firstNameSearch = ref<string>("");
  const bookSearchResults = ref<Book[]>([]);

  // --- GETTERS ---
  const people = computed(() => data.value?._embedded?.people ?? []);

  const page = computed(() => data.value?.page);

  const isSomeElements = computed(() => {
    if (data.value?.page !== undefined) {
      const elements = data.value?.page?.totalElements;
      return elements > 0;
    }
    return false;
  });

  const linkedBookIds = computed(() => {
    if (!person.value?.books) {
      return new Set<number>();
    }

    // Filtra o array usando a referência direta da ref 'person.value'
    const validIds = person.value.books
      .map((book) => book.id)
      .filter((id): id is number => typeof id === "number");

    return new Set<number>(validIds);
  });

  // --- ACTIONS (ORDEM ORIGINAL PRESERVADA) ---

  async function getCount() {
    const url = personMappings.count;
    try {
      numPeople.value = await $fetch<number>(url, getFetchOptions("GET"));
    } catch (error) {
      console.error(error);
    }
  }

  async function findAll() {
    const url = `${personMappings.person}?${query(pageable.value)}`;
    try {
      data.value = await $fetch<Data>(url, getFetchOptions("GET"));
    } catch (error) {
      console.error(error);
    }
  }

  async function findOne(id: number) {
    const personOnStorage = findPersonByIdOnStorage(id);
    if (personOnStorage) {
      person.value = { ...personOnStorage };
      return;
    }

    try {
      const url = `${personMappings.person}/${id}`;
      const res = await $fetch<Person>(url, getFetchOptions("GET"));
      person.value = res;
    } catch (error: any) {
      throw new Error(error.message);
    }
  }

  async function findByName() {
    if (firstNameSearch.value === "") {
      pageable.value.page = 0;
      await findAll();
      return;
    }

    const url = `${personMappings.findByName}/${firstNameSearch.value}?${query(pageable.value)}`;

    try {
      data.value = await $fetch<Data>(url, getFetchOptions("GET"));
      return "ok";
    } catch (error) {}
  }

  async function create() {
    const url = personMappings.person;

    try {
      await $fetch(url, getFetchOptions("POST", person.value));

      resetPersonToDefaultValues();
      return "ok";
    } catch (error: any) {
      throw new Error(error.message);
    }
  }

  async function update() {
    const url = person.value._links?.update.href;
    if (!url) return;

    const method = person.value._links?.update.type as any;

    try {
      if (method) await $fetch(url, getFetchOptions(method, person.value));
      return "ok";
    } catch (error: any) {
      throw new Error(error.message);
    }
  }

  async function remove(id: number, link: LinkProps) {
    const url = link.href;
    const method = link.type as any;

    try {
      if (method) await $fetch(url, getFetchOptions(method));
      removePersonOnStorage(id);
      return "ok";
    } catch (error: any) {
      throw new Error(error.message);
    }
  }

  async function disable(id: number, link: LinkProps) {
    const url = link.href;
    const method = link.type as any;

    try {
      if (method) await $fetch(url, getFetchOptions(method));
      disablePersonOnStorage(id);
      return "ok";
    } catch (error: any) {
      throw new Error(error.message);
    }
  }

  async function getReport(id: number) {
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
  }

  async function exportPage(
    fileType: FileTypes.PDF | FileTypes.CSV | FileTypes.XLSX,
  ) {
    const url = `${personMappings.exportPage}?${query(pageable.value)}`;

    try {
      const response = await $fetch<Blob>(url, {
        ...getFetchOptions("GET", undefined, fileType),
        responseType: "blob",
      });

      if (import.meta.client) {
        const blobUrl = window.URL.createObjectURL(response);

        if (fileType === FileTypes.CSV) {
          const link = document.createElement("a");
          link.href = blobUrl;
          link.setAttribute("download", `relatorio.csv`);
          document.body.appendChild(link);
          link.click();
          link.remove();
        } else {
          window.open(blobUrl, "_blank");
        }

        setTimeout(() => window.URL.revokeObjectURL(blobUrl), 1000);
      }
    } catch (error: any) {
      throw new Error(error.message);
    }
  }

  async function massCreation(formData: FormData) {
    try {
      const response = await $fetch(
        personMappings.massCreation,
        getFetchOptions("POST", formData),
      );
      console.log(response);
    } catch (error) {
      console.error(error);
    }
  }

  async function getPeopleReport(
    fileType: FileTypes.PDF | FileTypes.CSV | FileTypes.XLSX,
  ) {
    pageable.value.size = numPeople.value;
    await exportPage(fileType);
  }

  function findIndexByIdOnStorage(id: number) {
    return data.value?._embedded?.people?.findIndex((index) => index.id === id);
  }

  function findPersonByIdOnStorage(id: number) {
    return data.value?._embedded?.people?.find((index) => index.id === id);
  }

  function removePersonOnStorage(id: number) {
    const index = findIndexByIdOnStorage(id);
    if (index !== undefined && index > -1)
      data.value?._embedded?.people?.splice(index, 1);
  }

  function disablePersonOnStorage(id: number) {
    const target = findPersonByIdOnStorage(id);
    if (target) {
      target.enabled = false;
    }
  }

  function resetPersonToDefaultValues() {
    person.value = { ...defaultPerson };
  }

  async function getPrevPage() {
    pageable.value.page--;
    firstNameSearch.value === "" ? await findAll() : await findByName();
  }

  async function getNextPage() {
    pageable.value.page++;
    firstNameSearch.value === "" ? await findAll() : await findByName();
  }

  async function getBooks(personId: number) {
    const url = personBookMapping.get(personId);
    try {
      person.value = await $fetch<Person>(url, getFetchOptions("GET"));
    } catch (error) {
      console.error("Erro ao carregar livros vinculados:", error);
    }
  }

  async function addBookToPerson(personId: number, book: Book) {
    if (!book.id) return;

    const url = personBookMapping.addBook(personId, book.id);
    try {
      await $fetch<Person>(url, getFetchOptions("PUT"));
      // Adiciona o objeto do livro recebido diretamente na memória local
      addBookOnStorage(book);
    } catch (error) {
      console.error("Erro ao vincular livro:", error);
      throw error;
    }
  }

  function addBookOnStorage(book: Book) {
    if (person.value) {
      if (!person.value.books) person.value.books = [];
      const exists = person.value.books.some((b) => b.id === book.id);
      if (!exists) {
        person.value.books.push(book);
      }
    }
  }

  async function removeBookFromPerson(personId: number, bookId: number) {
    const url = personBookMapping.removeBook(personId, bookId);
    try {
      await $fetch<Person>(url, getFetchOptions("DELETE"));

      removeBookOnStorage(bookId);
    } catch (error) {
      console.error("Erro ao desvincular livro:", error);
      throw error;
    }
  }

  function setBookSearchResults(books: Book[]) {
    bookSearchResults.value = books;
  }

  function removeBookOnStorage(bookId: number) {
    if (person.value && person.value.books) {
      const index = person.value.books.findIndex((book) => book.id === bookId);
      if (index !== undefined && index > -1) {
        person.value.books.splice(index, 1);
      }
    }
  }

  return {
    numPeople,
    data,
    person,
    pageable,
    firstNameSearch,
    bookSearchResults,
    people,
    page,
    isSomeElements,
    linkedBookIds,
    getCount,
    findAll,
    findOne,
    findByName,
    create,
    update,
    remove,
    disable,
    getReport,
    exportPage,
    massCreation,
    getPeopleReport,
    findIndexByIdOnStorage,
    findPersonByIdOnStorage,
    removePersonOnStorage,
    disablePersonOnStorage,
    resetPersonToDefaultValues,
    getPrevPage,
    getNextPage,
    getBooks,
    addBookToPerson,
    removeBookFromPerson,
    setBookSearchResults,
  };
});
