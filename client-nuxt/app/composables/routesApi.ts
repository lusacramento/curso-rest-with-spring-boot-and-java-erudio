export const useRoutesApi = () => {
  const baseUrl = useRuntimeConfig().public.apiBaseUrl;

  const user = {
    login: `${baseUrl}/auth/signin`,
    register: `${baseUrl}/auth/createUser`,
  };

  const people = {
    person: `${baseUrl}/api/v1/person`,
    count: `${baseUrl}/api/v1/person/count`,
  };

  const books = {
    count: `${baseUrl}/api/book/count`,
  };
  return {
    user,
    people,
    books,
  };
};
