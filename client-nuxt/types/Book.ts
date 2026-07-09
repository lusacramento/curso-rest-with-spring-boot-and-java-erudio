import type { FunctionsLinks } from "./FunctionLinks";

export interface Book {
  id?: number;
  author: string;
  launchDate: string;
  price: number;
  title: string;
  _links: FunctionsLinks;
}
