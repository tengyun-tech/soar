function resolveEntryPath(entry) {
  return entry.startsWith("/") ? entry : `/${entry}`;
}

function createRemoteEntryUrl(remote, options = {}) {
  const {
    isProd = false,
    useSameOrigin = isProd,
    devHost = "localhost",
    devProtocol = "http",
  } = options;

  if (useSameOrigin) {
    return `/${remote.name}${resolveEntryPath(remote.entry)}`;
  }

  return `${devProtocol}://${devHost}:${remote.port}${resolveEntryPath(remote.entry)}`;
}

export function createFederationHostRemotes(remotes, options = {}) {
  return remotes.reduce((acc, remote) => {
    acc[remote.name] = {
      type: "module",
      entry: createRemoteEntryUrl(remote, options),
      entryGlobalName: remote.name,
      shareScope: "default",
    };
    return acc;
  }, {});
}

export function createFederationRuntimeRemotes(remotes, options = {}) {
  return remotes.map((remote) => ({
    name: remote.name,
    entry: createRemoteEntryUrl(remote, options),
    type: "module",
  }));
}

export function createFederationRemoteRegistry(remotes, options = {}) {
  return Object.fromEntries(
    createFederationRuntimeRemotes(remotes, options).map((remote) => [
      remote.name,
      remote,
    ])
  );
}

export function createFederationInitModulePath(remoteName, exposedPath = "core/initData") {
  return `${remoteName}/${exposedPath}`;
}
