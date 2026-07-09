export interface Toast {
  title: string;
  content: string;
  schema: "default" | "success" | "alert" | "error";
  text?: string;
  backgroundColor?: string;
  show?: boolean;
}
