import {
  isNavVisible,
  setupHostPermission,
} from "@soar/host-core";

import router, { filterAsyncRouter } from "./index";

export { isNavVisible };

export function setupPermission() {
  setupHostPermission(router, filterAsyncRouter);
}
