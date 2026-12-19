import remotes from "./remotes.json";
import { setupHostFederation } from "@soar/host-core";

export async function setupFederation() {
  await setupHostFederation({
    remotes,
    mode: import.meta.env.MODE,
    useSameOrigin: (import.meta.env.VITE_APP_FEDERATION_SAME_ORIGIN ?? String(import.meta.env.PROD)) === "true",
  });
}
