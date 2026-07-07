export const useRoutesApi = () => {
  const baseUrl = useRuntimeConfig().public.apiBaseUrl;

  const user = {
    login: `${baseUrl}/auth/signin`,
    register: `${baseUrl}/auth/createUser`,
  };

  const people = {
    count: `${baseUrl}/api/v1/person/count`,
  };
  return {
    user,
    people,
  };
};
