import { ref, computed } from "vue";
import { FileTypes } from "~~/enums/FileTypes";
import { Messages } from "~~/enums/Messages";

interface FetchErrorPayload {
  data?: { message?: string } | string;
}

export function useUpload() {
  const peopleStore = useMyPeopleStore();
  const { set, show } = useToast();

  const selectedFile = ref<File | null>(null);
  const isLoading = ref<boolean>(false);
  const inputState = ref<boolean | null>(null);

  const MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10MB

  const mimeToExtension: Record<string, string> = {
    [FileTypes.XLSX]: ".xlsx",
    [FileTypes.CSV]: ".csv",
  };

  const acceptedExtensions = computed<string>(() => {
    const types = [FileTypes.XLSX, FileTypes.CSV];
    return types.map((mime) => mimeToExtension[mime]).join(",");
  });

  const isValidSize = (size: number): boolean => size <= MAX_FILE_SIZE_BYTES;

  const isValidType = (fileName: string, fileMime: string): boolean => {
    const allowedMimes: string[] = [FileTypes.XLSX, FileTypes.CSV];
    const alternativeCsvMimes = [
      "text/csv",
      "text/plain",
      "application/vnd.ms-excel",
    ];

    const hasValidExtension =
      fileName.endsWith(".xlsx") || fileName.endsWith(".csv");
    const isValidMime =
      allowedMimes.includes(fileMime) || alternativeCsvMimes.includes(fileMime);

    return hasValidExtension && isValidMime;
  };

  const triggerValidationError = async (content: Messages) => {
    inputState.value = false;
    await set({ title: Messages.ERROR, content, schema: "error" });
    show();
    clearInput();
  };

  const getBackendErrorMessage = (error: unknown): string => {
    const fetchError = error as FetchErrorPayload;
    if (fetchError.data) {
      if (typeof fetchError.data === "object" && fetchError.data.message) {
        return fetchError.data.message;
      }
      if (typeof fetchError.data === "string") {
        return fetchError.data;
      }
    }
    return "";
  };

  const handleFileChange = async (event: Event) => {
    inputState.value = null;
    const target = event.target as HTMLInputElement;

    if (!target.files || target.files.length === 0) {
      selectedFile.value = null;
      return;
    }

    const file: File = target.files[0]!;
    const fileName = file.name.toLowerCase();

    if (!isValidSize(file.size)) {
      await triggerValidationError(Messages.ERROR_SIZE_EXCEEDED);
      return;
    }

    if (!isValidType(fileName, file.type)) {
      await triggerValidationError(Messages.ERROR_INVALID_EXTENSION);
      return;
    }

    selectedFile.value = file;
    inputState.value = true;
  };

  const clearInput = () => {
    selectedFile.value = null;
    inputState.value = null;
    const inputElement = document.getElementById(
      "peopleInputFile",
    ) as HTMLInputElement | null;
    if (inputElement) {
      inputElement.value = "";
    }
  };

  const uploadFile = async () => {
    if (!selectedFile.value) {
      await triggerValidationError(Messages.ERROR_FILE_REQUIRED);
      return;
    }

    isLoading.value = true;
    const formData = new FormData();
    formData.append("file", selectedFile.value);

    try {
      await peopleStore.massCreation(formData);

      await set({
        title: Messages.SUCCESS,
        content: Messages.SUCCESS_PROCESS_COMPLETED,
        schema: "success",
      });
      show();
      clearInput();
    } catch (error) {
      console.error(Messages.ERROR_PROCESS_STORE, error);
      inputState.value = false;

      const backendMessage = getBackendErrorMessage(error);
      const finalContent = backendMessage
        ? `${Messages.ERROR_PROCESS_FAILED}\nDetalhe: ${backendMessage}`
        : Messages.ERROR_PROCESS_FAILED;

      await set({
        title: Messages.ERROR,
        content: finalContent,
        schema: "error",
      });
      show();
    } finally {
      isLoading.value = false;
    }
  };

  return {
    isLoading,
    inputState,
    acceptedExtensions,
    handleFileChange,
    uploadFile,
  };
}
