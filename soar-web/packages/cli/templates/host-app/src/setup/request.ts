import router from "@/router";
import { setupHostHttp } from "@soar/host-core";

export function setupHttp() {
  setupHostHttp(router);
}
