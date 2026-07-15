import { ref, watch, toValue, type MaybeRefOrGetter } from "vue";

export interface UseFileUploadOptions {
  // Aceita booleano, Ref de booleano ou uma função ()=> boolean
  multiple?: MaybeRefOrGetter<boolean>;
  // Aceita string, Ref de string ou uma função ()=> string
  accessType?: MaybeRefOrGetter<"private" | "public">;
}

export function useFileUpload(options: UseFileUploadOptions = {}) {
  // Define os valores padrão usando a tipagem correta
  const multipleOption = options.multiple ?? false;
  const accessTypeOption = options.accessType ?? "private";

  const { file: apiRoutes, getFetchOptions } = useRoutesApi();

  // Inicializa o estado lendo o valor real atual no momento da montagem
  const files = ref<File[] | File | null>(toValue(multipleOption) ? [] : null);
  const error = ref<string | null>(null);
  const loading = ref<boolean>(false);

  // Se você precisar monitorar mudanças estruturais no modo múltiplo:
  watch(
    () => toValue(multipleOption),
    (newVal) => {
      files.value = newVal ? [] : null;
    },
  );

  const handleUpload = (event: Event) => {
    error.value = null;
    const input = event.target as HTMLInputElement;

    if (!input.files || input.files.length === 0) {
      files.value = toValue(multipleOption) ? [] : null;
      return;
    }

    const fileList = Array.from(input.files);
    files.value = toValue(multipleOption) ? fileList : fileList[0] || null;
  };

  const submitFiles = async (): Promise<any> => {
    // Resolvemos os valores reativos de forma limpa usando toValue()
    const isMultiple = toValue(multipleOption);
    const currentAccessType = toValue(accessTypeOption); // Retorna estritamente "private" | "public"

    if (
      !files.value ||
      (isMultiple && Array.isArray(files.value) && files.value.length === 0)
    ) {
      error.value = "Nenhum arquivo selecionado para envio.";
      return;
    }

    loading.value = true;
    error.value = null;

    const formData = new FormData();
    let url = "";

    if (isMultiple && Array.isArray(files.value)) {
      const queryParams = files.value
        .map((f: File) => `files=${encodeURIComponent(f.name)}`)
        .join("&");

      files.value.forEach((file: File) => {
        formData.append("files", file);
      });

      // Aqui o TypeScript validará corretamente pois currentAccessType é a string pura
      url = apiRoutes.uploadMultiple(currentAccessType, queryParams);
    } else if (!isMultiple && !Array.isArray(files.value)) {
      const singleFile = files.value as File;
      formData.append("file", singleFile);

      // Aqui o TypeScript validará corretamente
      url = apiRoutes.upload(currentAccessType, "");
    }

    try {
      const fetchOptions = getFetchOptions("POST", formData);

      if (!fetchOptions.body) {
        fetchOptions.body = formData;
      }

      return await $fetch(url, fetchOptions);
    } catch (err: any) {
      error.value =
        err.data?.message || err.message || "Erro ao enviar o arquivo.";
      throw err;
    } finally {
      loading.value = false;
    }
  };

  return {
    files,
    handleUpload,
    submitFiles,
    error,
    loading,
  };
}
