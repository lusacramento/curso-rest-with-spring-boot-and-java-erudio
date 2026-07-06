export const useRoutesApi = () => {
  const baseUrl = useRuntimeConfig().public.apiBaseUrl;

  const user = {
    login: `${baseUrl}/auth/signin`,
    register: `${baseUrl}/auth/createUser`,
  };
  return {
    user,
  };
};
