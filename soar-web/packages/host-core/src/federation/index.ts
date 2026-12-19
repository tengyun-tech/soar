import { getInstance } from "@module-federation/enhanced/runtime";

import http from "@soar/http";
import LoginContext from "@soar/core/common/loginContext";
import { loadRemoteComponent } from "@soar/shared/utils/loadRemote";
import type { FederationRemoteDefinition } from "@soar/shared/protocols";
import {
  createFederationInitModulePath,
  createFederationRemoteRegistry,
  createFederationRuntimeRemotes,
} from "@soar/build/federation";

type SetupHostFederationOptions = {
  remotes: FederationRemoteDefinition[];
  mode: string;
  remoteConfigPath?: string;
  useSameOrigin?: boolean;
};

let registration: Promise<Map<string, Promise<void>>> | undefined;

export async function waitForHostRemote(view: string) {
  const separator = view.indexOf("/");
  const name = separator > 0 ? view.slice(0, separator) : "system";
  const remotes = await registration;
  const ready = remotes?.get(name);
  if (!ready) {
    throw new Error(`Remote module "${name}" is not registered`);
  }
  await ready;
}

async function fetchRemoteConfig(
  remotes: FederationRemoteDefinition[],
  mode: string,
  remoteConfigPath: string,
  sameOrigin: boolean,
) {
  try {
    let items: FederationRemoteDefinition[];
    if (LoginContext.isLogin()) {
      const res = await http.get(`${remoteConfigPath}?mode=${mode}`);
      items = res.data || remotes;
    } else {
      items = remotes;
    }
    const runtimeRemotes = createFederationRuntimeRemotes(items, {
      useSameOrigin: sameOrigin,
    });
    window.FEDERATION_REMOTES = createFederationRemoteRegistry(items, {
      useSameOrigin: sameOrigin,
    });
    return runtimeRemotes;
  } catch (err) {
    console.error("获取 remote 配置失败:", err);
    window.FEDERATION_REMOTES = createFederationRemoteRegistry(remotes, {
      useSameOrigin: sameOrigin,
    });
    return createFederationRuntimeRemotes(remotes, {
      useSameOrigin: sameOrigin,
    });
  }
}

export function setupHostFederation({
  remotes,
  mode,
  remoteConfigPath = "federation/remotes",
  useSameOrigin = mode === "production",
}: SetupHostFederationOptions) {
  registration = (async () => {
    const instance = getInstance();
    if (!instance) {
      throw new Error("Module Federation runtime is unavailable");
    }
    const data = await fetchRemoteConfig(
      remotes,
      mode,
      remoteConfigPath,
      useSameOrigin,
    );
    const entries = data.filter(
      ({ name, entry }) =>
        instance.options.remotes.find((remote) => remote.name === name)
          ?.entry !== entry,
    );
    instance.registerRemotes(entries, { force: true });
    return new Map(
      data.map(({ name }) => [
        name,
        (async () => {
          const init = await loadRemoteComponent(
            createFederationInitModulePath(name),
          );
          if (typeof init === "function") await init();
        })(),
      ]),
    );
  })();
  return registration.then(async (ready) => {
    const results = await Promise.allSettled(ready.values());
    for (const [index, name] of [...ready.keys()].entries()) {
      const result = results[index];
      if (result.status === "rejected") {
        console.error(
          `加载远程模块 ${name}/core/initData 失败:`,
          result.reason,
        );
      }
    }
  });
}
