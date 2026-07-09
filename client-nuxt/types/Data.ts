import type { Person } from "./Person";
import type { Links } from "./Links";
import type { Page } from "./Page";
import type { Book } from "./Book";

export interface Data {
  _embedded: {
    people?: Person[];
    books?: Book[];
  };
  _links: Links;
  page: Page;
}
