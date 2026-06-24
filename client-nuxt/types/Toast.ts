export interface Toast {
  headerText: string;
  bodyText: string;
  schema: "default" | "success" | "alert" | "error";
  text?: string;
  backgroundColor?: string;
  show?: boolean;
}
