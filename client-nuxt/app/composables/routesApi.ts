import type { Pageable } from "~~/types/Pageable";

export const useRoutesApi = () => {
  const baseUrl = useRuntimeConfig().public.apiBaseUrl;

  const user = {
    login: `${baseUrl}/auth/signin`,
    register: `${baseUrl}/auth/createUser`,
  };

  const personUrl = "api/v1/person";

  const people = {
    person: `${baseUrl}/${personUrl}`,
    count: `${baseUrl}/${personUrl}/count`,
    findByName: `${baseUrl}/${personUrl}/findPeopleByName`,
    export: `${baseUrl}/${personUrl}/export`,
    exportPage: `${baseUrl}/${personUrl}/exportPage`,
  };

  const bookUrl = "api/book";

  const books = {
    book: `${baseUrl}/${bookUrl}`,
    count: `${baseUrl}/${bookUrl}/count`,
  };

  const query = (pageable: Pageable) =>
    `page=${pageable.page}&size=${pageable.size}&direction=${pageable.direction}`;

  return {
    user,
    people,
    books,
    query,
  };
};
