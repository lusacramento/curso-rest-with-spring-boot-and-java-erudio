import { FileTypes } from "~~/enums/FileTypes";
import { Messages } from "~~/enums/Messages";
import type { File as CustomFile } from "~~/types/File"; // Apelidado como CustomFile para evitar conflito com o File nativo do HTML

export interface UseFileManagementOptions {
  multiple?: MaybeRefOrGetter<boolean>;
  accessType?: MaybeRefOrGetter<"private" | "public">;
}

export function useFileManagement(options: UseFileManagementOptions = {}) {
  // --- ESTADOS GLOBAIS DE ARQUIVOS E CARREGAMENTO ---
  const privateFiles = ref<CustomFile[]>([]);
  const publicFiles = ref<CustomFile[]>([]);

  const loadingFetch = ref(false);
  const loadingRemove = ref(false);
  const loadingDownload = ref(false);
  const loadingUpload = ref(false);
  const uploadError = ref<string | null>(null);

  // --- CONFIGURAÇÕES E ESTADOS ESPECÍFICOS DE UPLOAD ---
  const multipleOption = options.multiple ?? false;
  const accessTypeOption = options.accessType ?? "private";
  const uploadedFiles = ref<File[] | File | null>(
    toValue(multipleOption) ? [] : null,
  );

  const { set, show } = useToast();

  // CORREÇÃO DE ESCOPO: Extraindo 'file' e o método do routes utilitário
  const { file: apiRoutes, getFetchOptions } = useRoutesApi();
  const { credentials } = useMyUserStore();

  // Monitora mudanças no modo de seleção para limpar a lista de arquivos de upload
  watch(
    () => toValue(multipleOption),
    (newVal) => {
      uploadedFiles.value = newVal ? [] : null;
    },
  );

  // --- FUNÇÕES PRIVADAS AUXILIARES DE DOWNLOAD ---
  const extractFileName = (targetUrl: string): string => {
    const urlWithoutParams = targetUrl.split("?")[0] || "";
    return urlWithoutParams.split("/").pop() || "arquivo";
  };

  const getExtension = (fileName: string): string => {
    return fileName.split(".").pop()?.toLowerCase() || "";
  };

  const openInNewTab = (blobUrl: string): void => {
    window.open(blobUrl, "_blank");
    setTimeout(() => window.URL.revokeObjectURL(blobUrl), 1000);
  };

  const triggerDownload = (blobUrl: string, fileName: string): void => {
    const link = document.createElement("a");
    link.href = blobUrl;
    link.download = fileName;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(blobUrl);
  };

  // --- MÉTODOS PÚBLICOS ---

  /**
   * Busca a lista de arquivos privados ou públicos do servidor
   */
  const getFiles = async (typeAccess: "private" | "public"): Promise<void> => {
    if (!credentials.idUser) return;

    loadingFetch.value = true;
    const url =
      typeAccess === "private"
        ? apiRoutes.getPrivateFiles(credentials.idUser)
        : apiRoutes.getPublicFiles;

    try {
      const response = await $fetch<CustomFile[]>(
        url,
        getFetchOptions("GET", undefined, FileTypes.JSON),
      );

      if (typeAccess === "private") {
        privateFiles.value = response;
      } else {
        publicFiles.value = response;
      }
    } catch (error: any) {
      await set({
        title: Messages.ERROR,
        content: Messages.ERROR_SERVER,
        schema: "error",
      });
      show();
      console.error(
        "Erro completo do servidor:",
        error.response?._data || error,
      );
    } finally {
      loadingFetch.value = false;
    }
  };

  /**
   * Recarrega ambas as listas de arquivos simultaneamente
   */
  const refreshAllFiles = async (): Promise<void> => {
    await Promise.all([getFiles("public"), getFiles("private")]);
  };

  /**
   * Remove um arquivo específico e atualiza as listas
   */
  const removeFile = async (fileName: string): Promise<void> => {
    const isConfirm = confirm(
      `Deseja realmente apagar o arquivo "${fileName}" ?`,
    );
    if (!isConfirm || !credentials.idUser) return;

    loadingRemove.value = true;
    const url = apiRoutes.deleteFiles(credentials.idUser, fileName);

    try {
      await $fetch(url, getFetchOptions("DELETE"));
      await set({
        title: Messages.SUCCESS,
        content: Messages.SUCCESS_DELETED,
        schema: "success",
      });
      show();
    } catch (error) {
      await set({
        title: Messages.ERROR,
        content: Messages.ERROR_DELETED,
        schema: "error",
      });
      show();
    } finally {
      loadingRemove.value = false;
      await refreshAllFiles();
    }
  };

  /**
   * Realiza o download inteligente baseado na extensão usando Blob puro
   */
  const downloadFile = async (url: string): Promise<void> => {
    loadingDownload.value = true;
    const fileName = extractFileName(url);
    const fileExtension = getExtension(fileName);

    try {
      const fetchOptions = {
        ...getFetchOptions("GET", undefined, FileTypes.ALL),
        responseType: "blob" as const,
      };

      const response = await $fetch<Blob>(url, fetchOptions);
      if (!import.meta.client) return;

      const blobUrl = window.URL.createObjectURL(response);

      if (fileExtension === "pdf") {
        openInNewTab(blobUrl);
        return;
      }

      triggerDownload(blobUrl, fileName);
    } catch (error: any) {
      const errorMessage = error.message || "Erro ao baixar o arquivo.";
      await set({
        title: Messages.ERROR,
        content: errorMessage,
        schema: "error",
      });
      show();
    } finally {
      loadingDownload.value = false;
    }
  };

  /**
   * Envia arquivos recebidos dinamicamente por parâmetro para o servidor Java
   */
  const submitFiles = async (
    files: File[] | File,
    accessType: "private" | "public",
  ): Promise<any> => {
    const isMultiple = Array.isArray(files);

    loadingUpload.value = true;
    uploadError.value = null;

    const formData = new FormData();
    let url = "";

    if (isMultiple && Array.isArray(files)) {
      const queryParams = files
        .map((f: File) => `files=${encodeURIComponent(f.name)}`)
        .join("&");

      files.forEach((file: File) => {
        formData.append("files", file);
      });

      url = apiRoutes.uploadMultiple(accessType, queryParams);
    } else if (!isMultiple && !Array.isArray(files)) {
      const singleFile = files as File;
      formData.append("file", singleFile);
      url = apiRoutes.upload(accessType, "");
    }

    try {
      const fetchOptions = getFetchOptions("POST", formData);
      if (!fetchOptions.body) {
        fetchOptions.body = formData;
      }

      return await $fetch(url, fetchOptions);
    } catch (err: any) {
      uploadError.value =
        err.data?.message || err.message || "Erro ao enviar o arquivo.";
      throw err;
    } finally {
      loadingUpload.value = false;
    }
  };

  return {
    privateFiles,
    publicFiles,
    loadingFetch,
    loadingRemove,
    loadingDownload,
    loadingUpload,
    uploadError,
    getFiles,
    refreshAllFiles,
    removeFile,
    downloadFile,
    submitFiles,
  };
}
