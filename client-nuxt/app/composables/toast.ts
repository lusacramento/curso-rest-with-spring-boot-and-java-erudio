// composables/toast.ts
import { type Toast } from "~~/types/Toast";

const defaultToast: Toast = {
  title: "",
  content: "",
  schema: "default",
  text: "white",
  backgroundColor: "primary",
  show: false,
};

// Estado global reativo único
const toast = ref<Toast>({ ...defaultToast });
const countdown = ref(4);

let timer: NodeJS.Timeout | null = null;
let interval: NodeJS.Timeout | null = null;

export const useToast = () => {
  function set(newSettings: Partial<Toast>) {
    toast.value = { ...toast.value, ...newSettings };
    changeSchema(newSettings.schema || "default");
  }

  function changeSchema(schema: string) {
    switch (schema) {
      case "success":
        toast.value.text = "white";
        toast.value.backgroundColor = "success";
        break;
      case "alert":
        toast.value.text = "dark";
        toast.value.backgroundColor = "warning";
        break;
      case "error":
        toast.value.text = "white";
        toast.value.backgroundColor = "danger";
        break;
      default:
        toast.value.text = "white";
        toast.value.backgroundColor = "primary";
        break;
    }
  }

  function show() {
    clearActiveTimers();
    countdown.value = 4;
    toast.value.show = true;

    interval = setInterval(() => {
      if (countdown.value > 0) {
        countdown.value--;
      }
    }, 1000);

    timer = setTimeout(() => {
      closeToast();
    }, 4000);
  }

  function closeToast() {
    toast.value.show = false;
    clearActiveTimers();
  }

  function clearActiveTimers() {
    if (timer) clearTimeout(timer);
    if (interval) clearInterval(interval);
  }

  return {
    toast,
    set,
    countdown,
    closeToast,
    clearActiveTimers,
    show,
  };
};
