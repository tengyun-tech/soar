import { existsSync, readFileSync, readdirSync } from "node:fs";
import { join, resolve } from "node:path";
import { spawnSync } from "node:child_process";

const webRoot = resolve(new URL("..", import.meta.url).pathname);
const dryRun = process.argv.includes("--dry-run");
const configPath = join(webRoot, "release.config.json");
const placeholderRegistry = "https://your-npm-registry.example.com/repository/soar-npm/";

function readJson(path) {
  return JSON.parse(readFileSync(path, "utf8"));
}

function resolveRegistry() {
  if (process.env.SOAR_NPM_REGISTRY) {
    return {
      registry: process.env.SOAR_NPM_REGISTRY,
      source: "SOAR_NPM_REGISTRY",
    };
  }

  if (existsSync(configPath)) {
    const config = readJson(configPath);
    if (
      typeof config.registry === "string" &&
      config.registry.trim() &&
      config.registry.trim() !== placeholderRegistry
    ) {
      return {
        registry: config.registry.trim(),
        source: "release.config.json",
      };
    }
  }

  return null;
}

function releaseUnits() {
  const units = [];
  for (const baseDir of ["packages", "templates"]) {
    const absoluteDir = join(webRoot, baseDir);
    for (const entry of readdirSync(absoluteDir, { withFileTypes: true })) {
      if (!entry.isDirectory()) {
        continue;
      }
      const packageJsonPath = join(absoluteDir, entry.name, "package.json");
      if (!existsSync(packageJsonPath)) {
        continue;
      }
      const packageJson = readJson(packageJsonPath);
      units.push({
        name: packageJson.name,
        path: join(baseDir, entry.name),
        publishConfig: packageJson.publishConfig ?? {},
      });
    }
  }
  return units;
}

const registryConfig = resolveRegistry();
if (!registryConfig) {
  console.error(
    "Frontend publish registry is not configured. Set SOAR_NPM_REGISTRY or create soar-web/release.config.json from release.config.example.json.",
  );
  process.exit(1);
}

for (const unit of releaseUnits()) {
  const args = ["--filter", unit.name, "publish", "--no-git-checks", "--registry", registryConfig.registry];
  if (dryRun) {
    args.push("--dry-run");
  }
  const access = unit.publishConfig.access;
  if (typeof access === "string" && access) {
    args.push("--access", access);
  }
  const tag = unit.publishConfig.tag;
  if (typeof tag === "string" && tag) {
    args.push("--tag", tag);
  }

  console.log(`Publishing ${unit.name} from ${unit.path} via ${registryConfig.source}`);
  const result = spawnSync("corepack", ["pnpm", ...args], {
    cwd: webRoot,
    stdio: "inherit",
    env: process.env,
  });
  if (result.status !== 0) {
    process.exit(result.status ?? 1);
  }
}
