import { afterEach, expect, it, vi } from "vitest";
import type { Router } from "vue-router";
import http from "@soar/http";
import { setupHostHttp } from "./request";

const { fedLogout } = vi.hoisted(() => ({
  fedLogout: vi.fn().mockResolvedValue(true),
}));
vi.mock("@soar/core/stores", () => ({ useUserStore: () => ({ fedLogout }) }));
vi.mock("@soar/core/common/toast", () => ({ default: {} }));
vi.mock("@soar/auth/token", () => ({ getAuthToken: () => "" }));
vi.mock("element-plus", () => ({ ElLoading: {} }));
afterEach(() => vi.unstubAllGlobals());

it("rejects concurrent transport and business 401s and redirects once", async () => {
  vi.stubGlobal("window", { isTableLoading: true });
  let finishNavigation!: () => void;
  const navigation = new Promise<void>((resolve) => {
    finishNavigation = resolve;
  });
  const route = { name: "orders", path: "/orders", fullPath: "/orders?page=2" };
  const push = vi.fn(() => navigation);
  setupHostHttp({ currentRoute: { value: route }, push } as unknown as Router);

  const transport401 = () =>
    http.request({
      url: "/orders",
      adapter: async () => {
        throw { response: { status: 401, data: { reason: "expired" } } };
      },
    });
  const business401 = () =>
    http.request({
      url: "/orders",
      adapter: async (config) => ({
        config,
        status: 200,
        statusText: "OK",
        headers: {},
        data: { code: 401 },
      }),
    });

  const results = await Promise.allSettled([transport401(), business401()]);
  expect(results).toMatchObject([
    {
      status: "rejected",
      reason: { status: 401, isAuthError: true, data: { reason: "expired" } },
    },
    { status: "rejected", reason: { status: 401, isAuthError: true } },
  ]);
  await expect(transport401()).rejects.toMatchObject({ status: 401 });
  expect(fedLogout).toHaveBeenCalledTimes(1);
  expect(push).toHaveBeenCalledTimes(1);
  expect(push).toHaveBeenCalledWith({
    name: "login",
    query: { redirect: "/orders" },
  });

  route.name = "login";
  route.path = "/login";
  finishNavigation();
  await navigation;
  await expect(business401()).rejects.toMatchObject({ status: 401 });
  expect(push).toHaveBeenCalledTimes(1);
});
