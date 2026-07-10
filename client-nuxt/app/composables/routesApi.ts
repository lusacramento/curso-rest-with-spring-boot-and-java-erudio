import type { FileTypes } from "~~/enums/FileTypes";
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
  };

  const requestBookMapping = "api/book";
  const bookMappings = {
    book: `${baseUrl}/${requestBookMapping}`,
    count: `${baseUrl}/${requestBookMapping}/count`,
  };

  const query = (pageable: Pageable) =>
    `page=${pageable.page}&size=${pageable.size}&direction=${pageable.direction}`;

  const getFetchOptions = (
    method: "GET" | "POST" | "PUT" | "PATCH" | "DELETE",
    body?: any,
    accept?: FileTypes,
  ): NitroFetchOptions<NitroFetchRequest> => {
    // Cria o cabeçalho base sempre como string
    const headers: Record<string, string> = {
      authorization: useMyUserStore().getTokenWithBearer(),
    };

    // Só adiciona a propriedade se ela existir de fato
    if (accept) {
      headers["accept"] = accept;
    }

    return {
      method,
      headers,
      ...(body ? { body } : {}),
    };
  };

  return {
    user,
    personMappings,
    bookMappings,
    query,
    getFetchOptions,
  };
};
