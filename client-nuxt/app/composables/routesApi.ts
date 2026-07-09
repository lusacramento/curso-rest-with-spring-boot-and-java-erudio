import type { Pageable } from "~~/types/Pageable";

export const useRoutesApi = () => {
  const baseUrl = useRuntimeConfig().public.apiBaseUrl;

  const user = {
    login: `${baseUrl}/auth/signin`,
    register: `${baseUrl}/auth/createUser`,
  };

  const people = {
    person: `${baseUrl}/api/v1/person`,
    count: `${baseUrl}/api/v1/person/count`,
    findByName: `${baseUrl}/api/v1/person/findPeopleByName`,
  };

  const books = {
    count: `${baseUrl}/api/book/count`,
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
