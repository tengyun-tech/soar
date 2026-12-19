function createPackageImport(packageImportRoot) {
  return {
    "@soar/core/event/eventBus": {
      import: `${packageImportRoot}/core/src/event/eventBus.ts`,
      singleton: true,
      eager: true,
      strictVersion: true,
    },
  };
}

const baseShared = {
  vue: {
    singleton: true,
    strictVersion: true,
    requiredVersion: "^3.5.27",
    eager: true
  },
  pinia: {
    singleton: true,
    strictVersion: true,
    eager: true
  },
  "element-plus": {
    singleton: true,
    strictVersion: true,
    eager: true
  },
  "vue-router": { singleton: true, eager: true, strictVersion: true, requiredVersion: "^4.6.4" },
};

function cloneShared(shared) {
  return Object.fromEntries(
    Object.entries(shared).map(([key, value]) => [key, { ...value }])
  );
}

export function createFederationShared({
  overrides = {},
  packageImportRoot,
} = {}) {
  const shared = {
    ...cloneShared(baseShared),
    ...createPackageImport(packageImportRoot),
  };
  for (const [pkg, config] of Object.entries(overrides)) {
    if (config === false) {
      delete shared[pkg];
      continue;
    }
    shared[pkg] = config;
  }
  return shared;
}
