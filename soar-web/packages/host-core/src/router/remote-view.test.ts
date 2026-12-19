import { afterEach, expect, it, vi } from "vitest";
import { createMemoryHistory, createRouter } from "vue-router";
import { setupHostFederation } from "../federation/index";
import { createHostViewLoader } from "./index";

const { load, register } = vi.hoisted(() => ({
  load: vi.fn(),
  register: vi.fn(),
}));
vi.mock("@module-federation/enhanced/runtime", () => ({
  getInstance: () => ({ options: { remotes: [] }, registerRemotes: register }),
}));
vi.mock("@soar/core/common/loginContext", () => ({
  default: { isLogin: () => false },
}));
vi.mock("@soar/shared/utils/loadRemote", () => ({ loadRemoteComponent: load }));
afterEach(() => {
  vi.unstubAllGlobals();
  vi.restoreAllMocks();
});

it("waits for the target remote and renders a fallback on initialization failure", async () => {
  vi.stubGlobal("window", {});
  vi.spyOn(console, "error").mockImplementation(() => {});
  let finish!: () => void;
  const ready = new Promise<void>((resolve) => {
    finish = resolve;
  });
  load.mockImplementation(async (path: string) =>
    path.startsWith("system/")
      ? () => ready
      : () => Promise.reject(new Error("offline")),
  );
  const setup = setupHostFederation({
    remotes: [
      { name: "system", port: 3001, entry: "entry.js" },
      { name: "offline", port: 3002, entry: "entry.js" },
    ],
    mode: "development",
    useSameOrigin: true,
  });
  const view = { render: () => null };
  const remoteLoader = vi.fn().mockResolvedValue(view);
  const loadView = createHostViewLoader({ modules: {}, remoteLoader });
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: "/", component: view },
      { path: "/remote", component: loadView("system/Orders") },
    ],
  });
  await router.push("/");
  const entering = router.push("/remote");
  await vi.waitFor(() => expect(load).toHaveBeenCalledTimes(2));
  expect(router.currentRoute.value.path).toBe("/");
  expect(remoteLoader).not.toHaveBeenCalled();
  finish();
  await Promise.all([setup, entering]);
  expect(router.currentRoute.value.path).toBe("/remote");
  expect(remoteLoader).toHaveBeenCalledWith("system/Orders");
  expect(register).toHaveBeenCalledWith(
    expect.arrayContaining([
      expect.objectContaining({ entry: "/system/entry.js" }),
    ]),
    { force: true },
  );
  expect(await loadView("offline/Orders")()).not.toBe(view);
  expect(remoteLoader).toHaveBeenCalledTimes(1);
});
