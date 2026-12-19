import {
  buildRuntimeConfigInput,
  setupRuntimeEnv,
} from "@soar/host-core/runtime/env";

export { buildRuntimeConfigInput };

export default function setupEnv() {
  setupRuntimeEnv(import.meta.env);
}
