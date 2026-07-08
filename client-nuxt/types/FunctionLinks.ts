import type { LinkProps } from "./LinkProps";

export interface FunctionsLinks {
  self: LinkProps;
  findAll: LinkProps;
  findByName: LinkProps;
  create: LinkProps;
  update: LinkProps;
  disablePerson?: LinkProps;
  delete: LinkProps;
  exportPage?: LinkProps;
}
