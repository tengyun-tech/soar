import {
  buildRuntimeConfigInput,
  setupRuntimeEnv,
} from "@soar/host-core";

export { buildRuntimeConfigInput };

export default function setupEnv() {
  setupRuntimeEnv(import.meta.env);
}
