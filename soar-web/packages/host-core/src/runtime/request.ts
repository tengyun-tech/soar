import { ElLoading } from "element-plus";
import type { Router } from "vue-router";

import http, { configureHttpClient } from "@soar/http";
import { getAuthToken } from "@soar/auth/token";
import { useUserStore } from "@soar/core/stores";
import toast from "@soar/core/common/toast";

export function setupHostHttp(router: Router) {
  configureHttpClient({
    getToken: () => getAuthToken() || "",
    notifier: toast,
    openLoading: () =>
      ElLoading.service({
        fullscreen: true,
        background: "rgba(0, 0, 0, 0.7)",
      }),
  });

  let redirectingToLogin = false;
  http.interceptors.response.use(
    (res) => res,
    (err) => {
      const route = router.currentRoute.value;
      if (
        err?.status === 401 &&
        !redirectingToLogin &&
        route.name !== "login" &&
        route.path !== "/login"
      ) {
        redirectingToLogin = true;
        void (async () => {
          try {
            if (!route.path.endsWith("/logout")) {
              await useUserStore().fedLogout();
            }
          } finally {
            await router.push({
              name: "login",
              query: { redirect: route.path },
            });
          }
        })()
          .catch((error) =>
            console.error("Failed to handle expired session:", error),
          )
          .finally(() => {
            redirectingToLogin = false;
          });
      }
      return Promise.reject(err);
    },
  );
}
