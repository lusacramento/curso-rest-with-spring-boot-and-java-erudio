import { Direction } from "~~/enums/Direction";
export interface Pageable {
  page: number;
  size: number;
  direction: Direction;
  sort?: "firstName" | "author" | "title";
}
