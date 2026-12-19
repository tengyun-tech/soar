import { defineConfig, loadEnv } from "vite";
import { federation } from "@module-federation/vite";
import cssInjectedByJsPlugin from "vite-plugin-css-injected-by-js";
import { existsSync, readFileSync, readdirSync, statSync, writeFileSync } from "node:fs";
import { createRequire } from "node:module";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { createFederationShared } from "./federation.shared.js";

const buildTarget = ["chrome89", "edge89", "firefox89", "safari15"];
const packagesDir = fileURLToPath(new URL("../..", import.meta.url));

function resolveOptionalModule(fromDir, id) {
  try {
    const requireFromApp = createRequire(path.join(fromDir, "package.json"));
    return requireFromApp.resolve(id);
  } catch {
    return null;
  }
}

function createExposes(appDir) {
  const includeDirs = ["views", "api", "components", "core"];
  const files = [];

  function walk(dirPath) {
    for (const entry of readdirSync(dirPath)) {
      const fullPath = path.join(dirPath, entry);
      const stat = statSync(fullPath);
      if (stat.isDirectory()) {
        walk(fullPath);
        continue;
      }
      if (!fullPath.endsWith(".vue") && !fullPath.endsWith(".ts")) {
        continue;
      }
      files.push(fullPath);
    }
  }

  for (const dir of includeDirs) {
    const fullDir = path.join(appDir, "src", dir);
    try {
      if (statSync(fullDir).isDirectory()) {
        walk(fullDir);
      }
    } catch {
      // Ignore optional source directories.
    }
  }

  return files.reduce((acc, filePath) => {
    const relativeFromApp = path.relative(appDir, filePath).replaceAll("\\", "/");
    const componentName = relativeFromApp
      .replace(/^src\//, "")
      .replace(/\.vue$/, "")
      .replace(/\.ts$/, "");
    acc[`./${componentName}`] = `./${relativeFromApp}`;
    return acc;
  }, {});
}

function createAlias(appDir) {
  const alias = [
    { find: "@", replacement: path.resolve(appDir, "./src") },
    { find: "@soar/component", replacement: path.resolve(packagesDir, "component/src") },
    { find: "@soar/assets", replacement: path.resolve(packagesDir, "assets/src") },
    { find: "@soar/system-api", replacement: path.resolve(packagesDir, "system-api/src") },
  ];
  const vueCropperEntry = resolveOptionalModule(appDir, "vue-cropper/next/dist/vue-cropper.es.js");
  if (vueCropperEntry) {
    alias.push({ find: /^vue-cropper$/, replacement: vueCropperEntry });
  }
  return alias;
}

function createFrameworkOptions(appDir) {
  const mfVirtualDir = path.resolve(appDir, "node_modules/__mf__virtual");
  return {
    packageImportRoot: path.relative(mfVirtualDir, packagesDir).replaceAll("\\", "/"),
  };
}

function createBuild() {
  return {
    minify: false,
    target: buildTarget,
  };
}

function resolveBusinessRoot() {
  if (!process.env.SOAR_BUSINESS_ROOT) {
    return null;
  }
  const businessRoot = path.resolve(process.env.SOAR_BUSINESS_ROOT);
  return existsSync(businessRoot) ? businessRoot : null;
}

function loadPublicProcessEnv() {
  return Object.entries(process.env).reduce((acc, [key, value]) => {
    if (key.startsWith("VITE_") && typeof value === "string") {
      acc[key] = value;
    }
    return acc;
  }, {});
}

function moveFederationHostInitToEntry() {
  let outDir = "";
  return {
    name: "move-federation-host-init-to-entry",
    configResolved(config) {
      outDir = path.resolve(config.root, config.build.outDir);
    },
    writeBundle() {
      const htmlPath = path.join(outDir, "index.html");
      if (!existsSync(htmlPath)) {
        return;
      }

      const html = readFileSync(htmlPath, "utf-8");
      const hostInitMatch = html.match(/<script\s+type="module"\s+src="([^"]*hostInit[^"]*\.js)"><\/script>/);
      const entryMatch = html.match(/<script\s+type="module"\s+crossorigin\s+src="([^"]*index[^"]*\.js)"><\/script>/);

      if (!hostInitMatch || !entryMatch) {
        return;
      }

      const hostInitSrc = hostInitMatch[1];
      const entrySrc = entryMatch[1];
      const hostInitImportPath = `./${hostInitSrc.replace(/^\.\//, "").split("/").pop()}`;
      const entryPath = path.join(outDir, entrySrc.replace(/^\.\//, ""));
      if (!existsSync(entryPath)) {
        return;
      }

      const entryCode = readFileSync(entryPath, "utf-8");
      if (!entryCode.startsWith(`import "${hostInitImportPath}";`)) {
        writeFileSync(entryPath, `import "${hostInitImportPath}";\n${entryCode}`);
      }

      writeFileSync(htmlPath, html.replace(hostInitMatch[0], ""));
    },
  };
}

export function createRemoteViteConfig({
  appDir,
  name,
  filename = "entry.js",
  manifest = false,
  basePlugins = [],
  extraPlugins = [],
  sharedOverrides = {},
  logExposes = true,
}) {
  const frameworkOptions = createFrameworkOptions(appDir);
  const exposes = createExposes(appDir);
  if (logExposes) {
    console.log("exposes", exposes);
  }

  return defineConfig({
    plugins: [
      ...basePlugins,
      ...extraPlugins,
      federation({
        name,
        filename,
        exposes,
        manifest,
        shared: createFederationShared({
          overrides: sharedOverrides,
          packageImportRoot: frameworkOptions.packageImportRoot,
        }),
      }),
      cssInjectedByJsPlugin({
        jsAssetsFilterFunction: outputChunk =>
          outputChunk.fileName.includes(filename),
      }),
    ],
    base: "./",
    resolve: {
      alias: createAlias(appDir),
    },
    build: createBuild(),
  });
}

export function createHostViteConfig({
  mode,
  appDir,
  basePlugins = [],
  extraPlugins = [],
  remotes,
  name = "main",
  manifest = true,
}) {
  const frameworkOptions = createFrameworkOptions(appDir);
  const businessRoot = resolveBusinessRoot();
  const env = {
    ...loadEnv(mode, appDir, ""),
    ...loadEnv(mode, process.cwd(), ""),
    ...loadPublicProcessEnv(),
    ...(businessRoot ? loadEnv(mode, businessRoot, "") : {}),
  };
  const proxy = {};

  if (env.VITE_APP_BASE_API && env.VITE_APP_SERVER) {
    proxy[env.VITE_APP_BASE_API] = {
      target: env.VITE_APP_SERVER,
      changeOrigin: true,
      rewrite: (urlPath) => urlPath.replace(/^\/api/, ""),
      configure: proxyServer => {
        proxyServer.on("proxyReq", (proxyReq, req) => {
          console.log(
            "[proxy:req]",
            req.method,
            req.url,
            "->",
            proxyReq.getHeader("host"),
            "auth:",
            proxyReq.hasHeader("authorization") ? "present" : "none",
          );
        });
        proxyServer.on("proxyRes", (proxyRes, req) => {
          console.log("[proxy:res]", proxyRes.statusCode, req.method, req.url);
        });
        proxyServer.on("error", (err, req) => {
          console.error("[proxy:err]", req.method, req.url, err.message);
        });
      },
    };
  }

  if (env.VITE_APP_SERVER) {
    proxy["/file/view/"] = {
      target: env.VITE_APP_SERVER,
      changeOrigin: true,
    };
    proxy["/ureport/"] = {
      target: env.VITE_APP_SERVER,
      changeOrigin: true,
    };
  }

  return defineConfig({
    base: "./",
    envDir: businessRoot || appDir,
    define: {
      global: "window",
    },
    plugins: [
      ...basePlugins,
      ...extraPlugins,
      federation({
        name,
        manifest,
        hostInitInjectLocation: "entry",
        remotes,
        shared: createFederationShared({
          packageImportRoot: frameworkOptions.packageImportRoot,
        }),
      }),
      moveFederationHostInitToEntry(),
    ],
    resolve: {
      alias: createAlias(appDir),
    },
    build: createBuild(),
    server: {
      strictPort: true,
      cors: true,
      open: true,
      fs: {
        allow: [
          path.resolve(appDir, ".."),
          packagesDir,
          path.resolve(packagesDir, "../node_modules"),
          path.resolve(appDir, "../../node_modules"),
        ],
      },
      proxy
    },
  });
}
