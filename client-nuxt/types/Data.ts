import type { Person } from "./Person";
import type { Links } from "./Links";
import type { Page } from "./Page";

export interface Data {
  _embedded: {
    people?: Person[];
  };
  _links: Links;
  page: Page;
}
