import type { Pageable } from "~~/types/Pageable";
import type { NitroFetchOptions, NitroFetchRequest } from "nitropack";

export const useRoutesApi = () => {
  const baseUrl = useRuntimeConfig().public.apiBaseUrl;

  const user = {
    login: `${baseUrl}/auth/signin`,
    register: `${baseUrl}/auth/createUser`,
  };

  const requestPersonMapping = "api/v1/person";
  const personMappings = {
    person: `${baseUrl}/${requestPersonMapping}`,
    count: `${baseUrl}/${requestPersonMapping}/count`,
    findByName: `${baseUrl}/${requestPersonMapping}/findPeopleByName`,
    export: `${baseUrl}/${requestPersonMapping}/export`,
    exportPage: `${baseUrl}/${requestPersonMapping}/exportPage`,
    massCreation: `${baseUrl}/${requestPersonMapping}/massCreation`,
  };

  const personBookMapping = {
    get: (personId: number) =>
      `${baseUrl}/${requestPersonMapping}/${personId}/books`,
    addBook: (personId: number, bookId: number) =>
      `${baseUrl}/${requestPersonMapping}/${personId}/books/${bookId}`,
    removeBook: (personId: number, bookId: number) =>
      `${baseUrl}/${requestPersonMapping}/${personId}/books/${bookId}`,
  };

  const requestBookMapping = "api/book";
  const bookMappings = {
    book: `${baseUrl}/${requestBookMapping}`,
    count: `${baseUrl}/${requestBookMapping}/count`,
    findByAuthorOrTitle: `${baseUrl}/${requestBookMapping}/findBookByAuthorOrTitle`,
    exportPage: `${baseUrl}/${requestBookMapping}/exportPage`,
  };

  const requestFileMapping = "api/file";
  const file = {
    getPrivateFiles: (idUser: number) =>
      `${baseUrl}/${requestFileMapping}/private/${idUser}`,
    getPublicFiles: `${baseUrl}/${requestFileMapping}/public`,
    deleteFiles: (idUser: number, fileName: string) =>
      `${baseUrl}/${requestFileMapping}/delete/${idUser}/${fileName}`,

    upload: (accessType: "private" | "public", queryStr: string) => {
      const idUser = useMyUserStore().credentials.idUser;
      const base = `${baseUrl}/${requestFileMapping}/upload/${accessType}/${idUser}`;
      return queryStr ? `${base}?${queryStr}` : base;
    },

    uploadMultiple: (accessType: "private" | "public", queryStr: string) => {
      const idUser = useMyUserStore().credentials.idUser;
      const base = `${baseUrl}/${requestFileMapping}/uploadMultiple/${accessType}/${idUser}`;
      return queryStr ? `${base}?${queryStr}` : base;
    },
  };

  const query = (pageable: Pageable) =>
    `page=${pageable.page}&size=${pageable.size}&direction=${pageable.direction}&sort${pageable.sort}`;

  const getFetchOptions = (
    method: "GET" | "POST" | "PUT" | "PATCH" | "DELETE",
    body?: any,
    accept?: string,
    contentType?: string,
  ): NitroFetchOptions<NitroFetchRequest> => {
    const headers: Record<string, string> = {
      Authorization: useMyUserStore().getTokenWithBearer(),
      Accept: accept || "application/json",
    };

    if (contentType) {
      headers["Content-Type"] = contentType;
    }

    return {
      method,
      headers,
      ...(body ? { body } : {}),
    };
  };

  // 2. O BLOCO DE RETORNO DEVE SER A ÚLTIMA COISA DO COMPOSABLE
  return {
    user,
    personMappings,
    personBookMapping, // <--- Conferir se foi incluído no return final
    bookMappings,
    file,
    query,
    getFetchOptions,
  };
};
