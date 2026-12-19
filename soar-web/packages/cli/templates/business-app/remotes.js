import remotes from "./src/federation/remotes.json";
import { createFederationHostRemotes } from "@soar/build/federation";

export function createTemplateRemotes(isProd) {
  return createFederationHostRemotes(remotes, { isProd });
}
