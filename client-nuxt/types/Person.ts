import type { FunctionsLinks } from "./FunctionLinks";
import { Gender } from "~~/enums/Gender";
import type { Book } from "./Book";

export interface Person {
  id?: number;
  firstName: string;
  lastName: string;
  address: string;
  gender: Gender;
  enabled: boolean;
  profileUrl: string;
  photoUrl: string;
  books?: Book[];
  _links: FunctionsLinks;
}
