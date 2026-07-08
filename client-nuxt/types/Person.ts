import type { FunctionsLinks } from "./FunctionLinks";

export interface Person {
  id: number;
  firstName: string;
  lastName: string;
  address: string;
  gender: "Male" | "Female";
  enabled: boolean;
  profileUrl: string;
  photoUrl: string;
  _links: FunctionsLinks;
}
