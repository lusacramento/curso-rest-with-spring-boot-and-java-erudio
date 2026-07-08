import type { FunctionsLinks } from "./FunctionLinks";
import { Gender } from "~~/enums/Gender";

export interface Person {
  id?: number;
  firstName: string;
  lastName: string;
  address: string;
  gender: Gender;
  enabled: boolean;
  profileUrl: string;
  photoUrl: string;
  _links: FunctionsLinks;
}
