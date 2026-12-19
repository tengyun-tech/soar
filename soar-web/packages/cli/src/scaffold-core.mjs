import { cpSync, existsSync, mkdirSync, readdirSync, readFileSync, renameSync, rmSync, writeFileSync } from "node:fs";
import { dirname, isAbsolute, join, resolve } from "node:path";
import { parseEnv } from "node:util";
import { Client as PgClient } from "pg";
import YAML from "yaml";

const cliPackageRoot = resolve(new URL("../", import.meta.url).pathname);
const sourceWorkspaceRoot = resolve(new URL("../../../", import.meta.url).pathname);
const DEFAULT_FRAMEWORK_VERSION = "1.0.0";

const ANSI = {
  reset: "\u001B[0m",
  bold: "\u001B[1m",
  dim: "\u001B[2m",
  red: "\u001B[31m",
  green: "\u001B[32m",
  yellow: "\u001B[33m",
  blue: "\u001B[34m",
  cyan: "\u001B[36m",
  magenta: "\u001B[35m",
};

const TEMPLATE_ENTRIES = {
  backend: [
    "pom.xml",
    "src/main/java",
    "src/main/resources",
    "src/test/java",
  ],
  business: [
    ".gitignore",
    ".env.development",
    ".env.test",
    ".env.staging",
    ".env.production",
    "README.md",
    "index.html",
    "package.json",
    "remotes.js",
    "src",
    "tsconfig.json",
    "vite.config.js",
  ],
  host: [
    ".gitignore",
    ".env.development",
    ".env.test",
    ".env.staging",
    ".env.production",
    "README.md",
    "index.html",
    "package.json",
    "remotes.js",
    "src",
    "tsconfig.json",
    "vite.config.js",
  ],
  system: [
    ".gitignore",
    ".env.development",
    ".env.test",
    ".env.staging",
    ".env.production",
    "README.md",
    "index.html",
    "package.json",
    "src",
    "tsconfig.json",
    "vite.config.js",
  ],
  workspaceRoot: [
    ".gitignore",
    "README.md",
    "package.json",
    "pnpm-workspace.yaml",
    "packages",
  ],
};

function supportsColor() {
  if (process.env.NO_COLOR) {
    return false;
  }
  if (process.env.FORCE_COLOR && process.env.FORCE_COLOR !== "0") {
    return true;
  }
  return Boolean(process.stdout?.isTTY);
}

function colorize(text, color, { bold = false } = {}) {
  if (!supportsColor()) {
    return text;
  }
  const prefix = `${bold ? ANSI.bold : ""}${ANSI[color] ?? ""}`;
  return `${prefix}${text}${ANSI.reset}`;
}

function highlightInlineCode(text) {
  return text.replace(/`([^`]+)`/g, (_, code) => colorize(code, "yellow", { bold: true }));
}

function formatValue(label, value) {
  switch (label) {
    case "targetDir":
      return colorize(value, "blue");
    case "frameworkVersion":
      return colorize(value, "green", { bold: true });
    case "dependencyMode":
      return value === "workspace"
        ? colorize(value, "cyan", { bold: true })
        : colorize(value, "magenta", { bold: true });
    case "kind":
      return colorize(value, "cyan", { bold: true });
    default:
      return value;
  }
}

function printField(label, value) {
  console.log(`${colorize(`- ${label}:`, "dim")} ${formatValue(label, String(value))}`);
}

function printStep(number, text) {
  console.log(`${colorize(`${number}.`, "yellow", { bold: true })} ${highlightInlineCode(text)}`);
}

function printSuccessCreated(targetDir, templateName) {
  console.log(
    `${colorize("Created", "green", { bold: true })} ${colorize(targetDir, "blue")} ${colorize("from", "dim")} ${colorize(templateName, "cyan")}`,
  );
}

function printNextSteps(lines) {
  console.log(colorize("Next steps:", "cyan", { bold: true }));
  lines.forEach((line, index) => {
    printStep(index + 1, line);
  });
}

function printSection(title, lines) {
  console.log(colorize(title, "cyan", { bold: true }));
  lines.forEach((line) => {
    console.log(`  ${highlightInlineCode(line)}`);
  });
}

function readOption(cliValue, envValue, fallback) {
  if (typeof cliValue === "string" && cliValue.trim() !== "") {
    return cliValue.trim();
  }
  if (typeof envValue === "string" && envValue.trim() !== "") {
    return envValue.trim();
  }
  return fallback;
}

function toTitleCase(value) {
  return value
    .split("-")
    .filter(Boolean)
    .map((segment) => segment.charAt(0).toUpperCase() + segment.slice(1))
    .join(" ");
}

function resolveTemplateJavaPackageDir(baseDir, candidates) {
  for (const candidate of candidates) {
    if (existsSync(candidate)) {
      return candidate;
    }
  }
  throw new Error(`Unable to resolve template Java package directory under ${baseDir}.`);
}

function toPascalCase(value) {
  return value
    .split(/[-._]/)
    .filter(Boolean)
    .map((segment) => segment.charAt(0).toUpperCase() + segment.slice(1))
    .join("");
}

function deriveProjectNaming(name) {
  const [slugPart, ...restParts] = String(name).split("-").filter(Boolean);
  const slug = slugPart || String(name);
  const technicalSuffixes = new Set(["server", "backend", "app"]);
  const restName = restParts.join("-");
  const subsystem = restParts.length > 0 && !technicalSuffixes.has(restName)
    ? restName
    : slug;
  return {
    slug,
    subsystem,
  };
}

function resolveProjectSlug(cliValue, envValue, name) {
  const slug = readOption(cliValue, envValue, deriveProjectNaming(name).slug);
  if (!/^[a-z0-9-]+$/.test(slug)) {
    throw new Error("slug must match ^[a-z0-9-]+$.");
  }
  return slug;
}

function resolveModuleName(cliValue, envValue, fallback) {
  const moduleName = readOption(cliValue, envValue, fallback);
  if (!/^[a-z0-9-]+$/.test(moduleName)) {
    throw new Error("module must match ^[a-z0-9-]+$.");
  }
  return moduleName;
}

function ensureDir(path) {
  mkdirSync(dirname(path), { recursive: true });
}

function replaceAll(filePath, replacements) {
  let content = readFileSync(filePath, "utf-8");
  for (const [searchValue, replaceValue] of replacements) {
    content = content.split(searchValue).join(replaceValue);
  }
  writeFileSync(filePath, content, "utf-8");
}

function copyTemplateEntry(templateDir, targetDir, entry) {
  const sourceEntryPath = join(templateDir, entry);
  let resolvedSourcePath = sourceEntryPath;
  let targetEntryPath = join(targetDir, entry);

  // npm pack strips nested `.gitignore` files from published packages, so bundled
  // templates store them as `gitignore` and restore the real filename on create.
  if (entry === ".gitignore" && !existsSync(sourceEntryPath)) {
    resolvedSourcePath = join(templateDir, "gitignore");
  }

  if (!existsSync(resolvedSourcePath)) {
    throw new Error(`Missing template entry: ${resolvedSourcePath}`);
  }

  cpSync(resolvedSourcePath, targetEntryPath, {
    recursive: true,
  });
}

function rewriteHostTsconfigForPublishedTarget(filePath) {
  const tsconfig = JSON.parse(readFileSync(filePath, "utf-8"));
  const currentPaths = tsconfig.compilerOptions?.paths ?? {};
  tsconfig.compilerOptions = tsconfig.compilerOptions ?? {};
  tsconfig.compilerOptions.paths = {
    "@/*": currentPaths["@/*"] ?? ["./src/*"],
  };
  delete tsconfig.references;
  tsconfig.include = [
    "src/**/*.ts",
    "src/**/*.d.ts",
    "src/**/*.tsx",
    "src/**/*.vue",
  ];
  writeFileSync(filePath, JSON.stringify(tsconfig, null, 2) + "\n", "utf-8");
}

function rewriteWorkspaceRootPackageJson(packageJsonPath, replacements) {
  const packageJson = JSON.parse(readFileSync(packageJsonPath, "utf-8"));
  packageJson.name = replacements.projectName;
  writeFileSync(packageJsonPath, JSON.stringify(packageJson, null, 2) + "\n", "utf-8");
}

function extractProjectCoordinate(pomContent, tagName) {
  const withoutParent = pomContent.replace(/<parent>[\s\S]*?<\/parent>/, "");
  return withoutParent.match(new RegExp(`<${tagName}>([^<]+)</${tagName}>`))?.[1] ?? null;
}

function updateFile(filePath, updater) {
  const content = readFileSync(filePath, "utf-8");
  const nextContent = updater(content);
  if (nextContent !== content) {
    writeFileSync(filePath, nextContent, "utf-8");
  }
}

function insertAfterUnique(content, needle, insertion, existingSnippet = insertion.trim()) {
  if (content.includes(existingSnippet)) {
    return content;
  }
  if (!content.includes(needle)) {
    throw new Error(`Could not find insertion anchor: ${needle}`);
  }
  return content.replace(needle, `${needle}${insertion}`);
}

function appendBeforeUnique(content, anchor, suffix, value, existingSnippet) {
  if (content.includes(existingSnippet)) {
    return content;
  }
  const target = `${anchor}${suffix}`;
  if (!content.includes(target)) {
    throw new Error(`Could not find append anchor: ${target}`);
  }
  return content.replace(target, `${anchor}${value}${suffix}`);
}

function insertModuleIntoPom(content, modulePath, preferredPrefix) {
  const moduleSnippet = `        <module>${modulePath}</module>`;
  if (content.includes(moduleSnippet)) {
    return content;
  }

  const moduleLines = content.match(/^\s*<module>[^<]+<\/module>\s*$/gm) ?? [];
  const preferredLines = moduleLines.filter((line) => line.includes(`<module>${preferredPrefix}/`));
  if (preferredLines.length > 0) {
    const anchor = `${preferredLines[preferredLines.length - 1]}\n`;
    return insertAfterUnique(content, anchor, `${moduleSnippet}\n`, moduleSnippet);
  }

  return appendBeforeUnique(
    content,
    "    </modules>",
    "\n",
    `${moduleSnippet}\n`,
    moduleSnippet,
  );
}

function readYamlFile(filePath) {
  return YAML.parse(readFileSync(filePath, "utf-8")) ?? {};
}

function getNestedValue(object, path) {
  return path.reduce((current, key) => (current && typeof current === "object" ? current[key] : undefined), object);
}

function hasBackendAppLayout(projectRoot) {
  return (
    existsSync(join(projectRoot, "pom.xml")) &&
    existsSync(join(projectRoot, "src", "main", "resources")) &&
    existsSync(join(projectRoot, "src", "main", "java"))
  );
}

function resolveDbProjectRoot(cwd, targetDir) {
  const absoluteTargetDir = targetDir
    ? resolveTargetDir(targetDir, cwd)
    : resolve(cwd);
  if (getBackendProjectLayout(absoluteTargetDir) || hasBackendAppLayout(absoluteTargetDir)) {
    return absoluteTargetDir;
  }
  throw new Error("`soar init --kind db` must run inside an existing backend/backend-app project or use `--target-dir` to point to one.");
}

function resolveDbSourceRoot(projectRoot) {
  const bundledDbDir = join(cliPackageRoot, "db");
  if (existsSync(join(bundledDbDir, "schema.sql")) && existsSync(join(bundledDbDir, "data.sql"))) {
    return bundledDbDir;
  }
  const repoRoot = findSoarRepoRoot(projectRoot) ?? findSoarRepoRoot(process.cwd()) ?? findSoarRepoRoot(sourceWorkspaceRoot);
  if (!repoRoot) {
    throw new Error("Unable to locate `soar-boot/db` source directory for database initialization assets.");
  }
  const dbSourceDir = join(repoRoot, "soar-boot", "db");
  if (!existsSync(join(dbSourceDir, "soar_schema.sql")) || !existsSync(join(dbSourceDir, "soar_data.sql"))) {
    throw new Error(`Missing baseline SQL under ${dbSourceDir}.`);
  }
  return dbSourceDir;
}

function resolveDbExecutionMode(rawOptions) {
  if (rawOptions.withData && rawOptions.schemaOnly) {
    throw new Error("`--with-data` and `--schema-only` cannot be used together.");
  }
  return {
    executeSchema: true,
    executeData: Boolean(rawOptions.withData) && !rawOptions.schemaOnly,
  };
}

function resolveDbConfigFiles(projectRoot, profile) {
  const resourcesDir = hasBackendAppLayout(projectRoot)
    ? join(projectRoot, "src", "main", "resources")
    : findPreferredBackendResourcesDir(projectRoot);
  const files = [];
  const profileFileName = profile ? `application-${profile}.yml` : "application-dev.yml";
  const profilePath = join(resourcesDir, profileFileName);
  if (existsSync(profilePath)) {
    files.push(profilePath);
  }
  const basePath = join(resourcesDir, "application.yml");
  if (existsSync(basePath)) {
    files.push(basePath);
  }
  return files;
}

function findPreferredBackendResourcesDir(projectRoot) {
  const servicesDir = join(projectRoot, "svcs");
  if (!existsSync(servicesDir)) {
    throw new Error(`Could not find service resources under ${projectRoot}.`);
  }
  const serviceDir = readdirSync(servicesDir, { withFileTypes: true })
    .find((entry) => entry.isDirectory() && existsSync(join(servicesDir, entry.name, "src", "main", "resources")));
  if (!serviceDir) {
    throw new Error(`Could not find any service module resources under ${servicesDir}.`);
  }
  return join(servicesDir, serviceDir.name, "src", "main", "resources");
}

function inferBackendProjectSlug(projectRoot, layout, fallback) {
  if (!projectRoot || !layout || layout.kind !== "microservice-project") {
    return fallback;
  }

  const dependencyDir = join(projectRoot, layout.dependenciesDir);
  if (existsSync(dependencyDir)) {
    const bomDir = readdirSync(dependencyDir, { withFileTypes: true })
      .find((entry) => entry.isDirectory() && entry.name.endsWith("-dependencies-bom"))?.name;
    if (bomDir) {
      return bomDir.replace(/-dependencies-bom$/, "");
    }
  }

  const infraDir = join(projectRoot, layout.infrastructureDir);
  if (existsSync(infraDir)) {
    const commonDir = readdirSync(infraDir, { withFileTypes: true })
      .find((entry) => entry.isDirectory() && entry.name.endsWith("-common"))?.name;
    if (commonDir) {
      return commonDir.replace(/-common$/, "");
    }
  }

  return fallback;
}

function extractDatasourceConfig(config) {
  const datasource = getNestedValue(config, ["spring", "datasource"]) ?? {};
  const druid = datasource.druid ?? {};
  return {
    url: druid.url ?? datasource.url ?? "",
    username: druid.username ?? datasource.username ?? "",
    password: druid.password ?? datasource.password ?? "",
    driverClassName: druid["driver-class-name"] ?? datasource["driver-class-name"] ?? "",
  };
}

function resolveDatasourceValue(value, env) {
  if (typeof value !== "string") return value;
  return value.replace(/\$\{([A-Za-z_][A-Za-z0-9_]*)(?::([^}]*))?\}/g,
    (_, name, fallback) => env[name] ?? fallback ?? "");
}

function detectDatabaseType({ url, driverClassName }) {
  const normalizedUrl = String(url ?? "").toLowerCase();
  const normalizedDriver = String(driverClassName ?? "").toLowerCase();
  if (normalizedUrl.startsWith("jdbc:postgresql:") || normalizedDriver.includes("postgresql")) {
    return "postgresql";
  }
  if (normalizedUrl.startsWith("jdbc:mysql:") || normalizedDriver.includes("mysql")) {
    return "mysql";
  }
  return null;
}

function resolveDbConnectionConfig(projectRoot, rawOptions) {
  const envPath = join(projectRoot, ".env");
  const env = {
    ...(existsSync(envPath) ? parseEnv(readFileSync(envPath, "utf-8")) : {}),
    ...process.env,
  };
  const profile = readOption(rawOptions.profile, env.APP_PROFILE, "dev");
  const cliConfig = {
    url: readOption(rawOptions.url, env.SOAR_DB_URL, ""),
    username: readOption(rawOptions.username, env.SOAR_DB_USERNAME, ""),
    driverClassName: readOption(rawOptions.driverClassName, env.SOAR_DB_DRIVER_CLASS_NAME, ""),
  };
  const configFiles = resolveDbConfigFiles(projectRoot, profile);
  let fileConfig = {};
  for (const filePath of configFiles) {
    fileConfig = {
      ...extractDatasourceConfig(readYamlFile(filePath)),
      ...fileConfig,
    };
  }
  const resolvedConfig = {
    url: cliConfig.url || resolveDatasourceValue(fileConfig.url, env) || "",
    username: cliConfig.username || resolveDatasourceValue(fileConfig.username, env) || "",
    password: rawOptions.password ?? env.SOAR_DB_PASSWORD ?? resolveDatasourceValue(fileConfig.password, env) ?? "",
    driverClassName: cliConfig.driverClassName || resolveDatasourceValue(fileConfig.driverClassName, env) || "",
    profile,
    configFiles,
  };
  resolvedConfig.databaseType = detectDatabaseType(resolvedConfig);
  resolvedConfig.hasDatasourceConfig = Boolean(
    resolvedConfig.url && resolvedConfig.username && resolvedConfig.driverClassName,
  );
  return resolvedConfig;
}

function parseJdbcUrl(connectionConfig) {
  const { url, databaseType } = connectionConfig;
  if (!url) {
    throw new Error("Missing JDBC URL.");
  }
  const jdbcBody = url.replace(/^jdbc:/, "");
  const parsedUrl = new URL(jdbcBody);
  if (databaseType === "postgresql") {
    return {
      host: parsedUrl.hostname,
      port: Number(parsedUrl.port || "5432"),
      database: parsedUrl.pathname.replace(/^\//, ""),
      ssl: parsedUrl.searchParams.get("ssl") === "true",
    };
  }
  if (databaseType === "mysql") {
    return {
      host: parsedUrl.hostname,
      port: Number(parsedUrl.port || "3306"),
      database: parsedUrl.pathname.replace(/^\//, ""),
    };
  }
  throw new Error(`Unsupported JDBC URL: ${url}`);
}

async function executeSqlFiles(connectionConfig, sqlFiles, prepareFiles) {
  if (connectionConfig.databaseType === "postgresql") {
    const jdbcConfig = parseJdbcUrl(connectionConfig);
    const client = new PgClient({
      host: jdbcConfig.host,
      port: jdbcConfig.port,
      database: jdbcConfig.database,
      user: connectionConfig.username,
      password: connectionConfig.password,
      ssl: jdbcConfig.ssl,
      connectionTimeoutMillis: 5000,
    });
    try {
      try {
        await client.connect();
        await client.query("SELECT 1");
      } catch (error) {
        throw new Error(`PostgreSQL preflight failed for ${jdbcConfig.host}:${jdbcConfig.port}/${jdbcConfig.database} (profile: ${connectionConfig.profile}). Check that the server, database, and configured role exist and that the credentials are valid${error.code ? ` (error code: ${error.code})` : ""}. No SQL was executed.`);
      }
      prepareFiles();
      for (const filePath of sqlFiles) {
        const sql = readFileSync(filePath, "utf-8");
        await client.query(sql);
      }
    } finally {
      await client.end();
    }
    return;
  }

  if (connectionConfig.databaseType === "mysql") {
    throw new Error("Detected MySQL datasource, but the bundled baseline SQL currently only supports PostgreSQL execution.");
  }

  throw new Error("Could not determine database type from datasource configuration.");
}

function findWorkspaceRoot(startDir) {
  let currentDir = resolve(startDir);
  while (true) {
    const packageJsonPath = join(currentDir, "package.json");
    const workspaceFilePath = join(currentDir, "pnpm-workspace.yaml");
    const hostTemplatePath = join(currentDir, "templates", "host-app");
    const businessTemplatePath = join(currentDir, "templates", "business-app");
    if (
      existsSync(packageJsonPath) &&
      existsSync(workspaceFilePath) &&
      existsSync(hostTemplatePath) &&
      existsSync(businessTemplatePath)
    ) {
      return currentDir;
    }
    const parentDir = resolve(currentDir, "..");
    if (parentDir === currentDir) {
      return null;
    }
    currentDir = parentDir;
  }
}

function findSoarRepoRoot(startDir) {
  let currentDir = resolve(startDir);
  while (true) {
    const bootPomPath = join(currentDir, "soar-boot", "pom.xml");
    const webPackagePath = join(currentDir, "soar-web", "package.json");
    if (existsSync(bootPomPath) && existsSync(webPackagePath)) {
      return currentDir;
    }
    const parentDir = resolve(currentDir, "..");
    if (parentDir === currentDir) {
      return null;
    }
    currentDir = parentDir;
  }
}

function resolveTemplateRoot(workspaceRoot) {
  const bundledTemplateRoot = join(cliPackageRoot, "templates");
  if (existsSync(join(bundledTemplateRoot, "host-app")) && existsSync(join(bundledTemplateRoot, "business-app"))) {
    return bundledTemplateRoot;
  }
  if (workspaceRoot) {
    return join(workspaceRoot, "templates");
  }
  return join(sourceWorkspaceRoot, "templates");
}

function resolveBackendTemplateRoot() {
  return join(cliPackageRoot, "templates", "backend-app");
}

function getBackendProjectLayout(projectRoot) {
  if (!projectRoot) {
    return null;
  }
  if (
    existsSync(join(projectRoot, "pom.xml")) &&
    existsSync(join(projectRoot, "deps")) &&
    existsSync(join(projectRoot, "shared")) &&
    existsSync(join(projectRoot, "svcs"))
  ) {
    return {
      kind: "microservice-project",
      dependenciesDir: "deps",
      sharedDir: "shared",
      servicesDir: "svcs",
      infrastructureDir: "infra",
      integrationsDir: "integrations",
    };
  }
  if (
    existsSync(join(projectRoot, "pom.xml")) &&
    existsSync(join(projectRoot, "soar-apps")) &&
    existsSync(join(projectRoot, "soar-modules")) &&
    existsSync(join(projectRoot, "soar-impl"))
  ) {
    return {
      kind: "repo",
      appsDir: "soar-apps",
      modulesDir: "soar-modules",
      implDir: "soar-impl",
    };
  }
  if (
    existsSync(join(projectRoot, "pom.xml")) &&
    existsSync(join(projectRoot, "apps")) &&
    existsSync(join(projectRoot, "modules"))
  ) {
    return {
      kind: "project",
      appsDir: "apps",
      modulesDir: "modules",
      implDir: "impl",
    };
  }
  return null;
}

function resolveBackendImplDir(projectRoot, layout, implArtifactId) {
  return join(projectRoot, layout.implDir, implArtifactId);
}

function appSelectorPath(appArtifactId) {
  return `apps/${appArtifactId}`;
}

function moduleSelectorPath(moduleArtifactId) {
  return `modules/${moduleArtifactId}`;
}

function findBackendProjectRoot(startDir) {
  let currentDir = resolve(startDir);
  while (true) {
    if (getBackendProjectLayout(currentDir)) {
      return currentDir;
    }
    const parentDir = resolve(currentDir, "..");
    if (parentDir === currentDir) {
      return null;
    }
    currentDir = parentDir;
  }
}

function isWorkspaceTarget(absoluteTargetDir, workspaceRoot) {
  if (!workspaceRoot) {
    return false;
  }
  return absoluteTargetDir === workspaceRoot || absoluteTargetDir.startsWith(`${workspaceRoot}/`);
}

function normalizeKind(kind) {
  const normalized = String(kind || "").trim().toLowerCase();
  if (normalized === "backend" || normalized === "backend-app" || normalized === "business" || normalized === "host" || normalized === "db") {
    return normalized;
  }
  throw new Error("kind must be 'business', 'host', 'backend', 'backend-app', or 'db'.");
}

function resolveDefaultTargetDir(name, cwd, workspaceRoot) {
  if (workspaceRoot && resolve(cwd) === workspaceRoot) {
    return join("apps", name);
  }
  return name;
}

function resolveDefaultBackendTargetDir(cwd, repoRoot, artifactId) {
  if (repoRoot && resolve(cwd) === repoRoot) {
    return join("soar-boot", "soar-apps", artifactId);
  }
  if (repoRoot && resolve(cwd) === join(repoRoot, "soar-web")) {
    return join("..", "soar-boot", "soar-apps", artifactId);
  }
  if (repoRoot && resolve(cwd) === join(repoRoot, "soar-boot")) {
    return join("soar-apps", artifactId);
  }
  return artifactId;
}

function resolveDefaultBackendModuleTargetDir(cwd, backendProjectRoot, name) {
  const layout = getBackendProjectLayout(backendProjectRoot);
  if (layout?.kind === "microservice-project") {
    const slug = inferBackendProjectSlug(
      backendProjectRoot,
      layout,
      deriveProjectNaming(name).slug,
    );
    const serviceArtifactId = `${slug}-${name}-service`;
    if (backendProjectRoot) {
      return resolve(cwd) === backendProjectRoot
        ? join(layout.servicesDir, serviceArtifactId)
        : join(backendProjectRoot, layout.servicesDir, serviceArtifactId);
    }
    return join("services", serviceArtifactId);
  }
  const moduleArtifactId = `soar-module-${name}`;
  const modulesDir = layout?.modulesDir ?? "modules";
  if (backendProjectRoot) {
    return resolve(cwd) === backendProjectRoot
      ? join(modulesDir, moduleArtifactId)
      : join(backendProjectRoot, modulesDir, moduleArtifactId);
  }
  return join(modulesDir, moduleArtifactId);
}

function updateSoarDependencies(packageJson, workspaceTarget, frameworkVersion) {
  for (const dependencyGroup of ["dependencies", "devDependencies"]) {
    const dependencies = packageJson[dependencyGroup] ?? {};
    for (const dependencyName of Object.keys(dependencies)) {
      if (dependencyName.startsWith("@soar/")) {
        dependencies[dependencyName] = workspaceTarget ? "workspace:*" : frameworkVersion;
      }
    }
  }
}

function resolveBootRoot(cwd, repoRoot) {
  if (repoRoot) {
    return join(repoRoot, "soar-boot");
  }
  if (getBackendProjectLayout(cwd)?.kind === "repo") {
    return cwd;
  }
  return null;
}

function resolveTargetDir(targetDir, baseDir) {
  if (isAbsolute(targetDir)) {
    return targetDir;
  }
  return resolve(baseDir, targetDir);
}

function writeTextFile(filePath, content) {
  ensureDir(filePath);
  writeFileSync(filePath, content, "utf-8");
}

function rewritePomForExternalConsumer(pomPath, {
  artifactId,
  appVersion,
  frameworkVersion,
  groupId,
}) {
  const springBootParent = `    <parent>\n        <groupId>org.springframework.boot</groupId>\n        <artifactId>spring-boot-starter-parent</artifactId>\n        <version>3.3.4</version>\n        <relativePath/>\n    </parent>\n\n    <groupId>${groupId}</groupId>\n    <artifactId>${artifactId}</artifactId>\n    <version>${appVersion}</version>\n`;
  let content = readFileSync(pomPath, "utf-8");
  content = content.replace(/    <parent>[\s\S]*?<\/parent>\n\n    <artifactId>[\s\S]*?<name>/, `${springBootParent}    <name>`);
  content = content.replace(
    /<version>\$\{project\.version\}<\/version>/,
    "<version>${soar.framework.version}</version>",
  );
  content = content.replace(
    /<build>/,
    `    <properties>\n        <java.version>17</java.version>\n        <soar.framework.version>${frameworkVersion}</soar.framework.version>\n        <soar.image.repositoryPrefix>soar</soar.image.repositoryPrefix>\n        <soar.image.tag>\${project.version}</soar.image.tag>\n    </properties>\n\n    <build>`,
  );
  writeFileSync(pomPath, content, "utf-8");
}

function registerBackendAppInProject(backendProjectRoot, layout, appArtifactId) {
  const appEntry = layout.kind === "repo"
    ? `        <module>${appArtifactId}</module>\n`
    : `        <module>${join(layout.appsDir, appArtifactId)}</module>\n`;
  const pomPath = layout.kind === "repo"
    ? join(backendProjectRoot, layout.appsDir, "pom.xml")
    : join(backendProjectRoot, "pom.xml");
  updateFile(pomPath, (content) => insertAfterUnique(content, "    <modules>\n", appEntry, appEntry.trim()));
}

function autoRegisterBackendApp(bootRoot, repoRoot, appArtifactId, controllerTestClassName) {
  registerBackendAppInProject(bootRoot, getBackendProjectLayout(bootRoot), appArtifactId);
  const makefilePath = join(repoRoot, "Makefile");
  updateFile(makefilePath, (content) => {
    let nextContent = content;
    nextContent = appendBeforeUnique(
      nextContent,
      "apps/soar-example-app",
      " -am validate",
      `,${appSelectorPath(appArtifactId)}`,
      `boot-skeleton-validate:\n\tcd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-core,kernel/soar-kernel-api,starters/soar-starter-web,starters/soar-starter-auth,starters/soar-starter-cache,starters/soar-starter-db,starters/soar-starter-file,starters/soar-starter-observability,modules/soar-module-system,modules/soar-module-job,modules/soar-module-gpt,apps/soar-admin-app,apps/soar-crm-sales-app,apps/soar-example-app,${appSelectorPath(appArtifactId)} -am validate`,
    );
    nextContent = appendBeforeUnique(
      nextContent,
      "apps/soar-example-app",
      " -am -Dtest=SoarAdminAppControllerIT,SoarCrmSalesAppControllerIT,SoarExampleAppControllerIT",
      `,${appSelectorPath(appArtifactId)}`,
      `boot-app-contract-test:\n\tcd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl apps/soar-admin-app,apps/soar-crm-sales-app,apps/soar-example-app,${appSelectorPath(appArtifactId)} -am -Dtest=SoarAdminAppControllerIT,SoarCrmSalesAppControllerIT,SoarExampleAppControllerIT`,
    );
    nextContent = appendBeforeUnique(
      nextContent,
      "SoarAdminAppControllerIT,SoarCrmSalesAppControllerIT,SoarExampleAppControllerIT",
      " -Dsurefire.failIfNoSpecifiedTests=false",
      `,${controllerTestClassName}`,
      `-Dtest=SoarAdminAppControllerIT,SoarCrmSalesAppControllerIT,SoarExampleAppControllerIT,${controllerTestClassName}`,
    );
    nextContent = appendBeforeUnique(
      nextContent,
      "apps/soar-example-app",
      " -am spring-boot:build-image -DskipTests",
      `,${appSelectorPath(appArtifactId)}`,
      `boot-app-image:\n\tcd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl apps/soar-admin-app,apps/soar-crm-sales-app,apps/soar-example-app,${appSelectorPath(appArtifactId)} -am spring-boot:build-image -DskipTests`,
    );
    return nextContent;
  });
}

function createBaseContext(rawOptions = {}) {
  const cwd = resolve(rawOptions.cwd ?? process.cwd());
  const frameworkVersion = readOption(
    rawOptions.frameworkVersion,
    process.env.APP_FRAMEWORK_VERSION,
    DEFAULT_FRAMEWORK_VERSION,
  );
  const dryRun =
    rawOptions.dryRun === true ||
    process.env.APP_DRY_RUN === "1" ||
    process.env.APP_DRY_RUN === "true";

  return {
    cwd,
    dryRun,
    frameworkVersion,
  };
}

function createBusinessApp(context) {
  const {
    absoluteTargetDir,
    company,
    dryRun,
    frameworkBasePath,
    frameworkVersion,
    name,
    silent,
    targetDir,
    templateRoot,
    title,
    workspaceTarget,
  } = context;
  const useWorkspaceFrameworkDeps = context.useWorkspaceFrameworkDeps ?? workspaceTarget;

  if (!frameworkBasePath.startsWith("/")) {
    throw new Error("framework base path must start with '/'.");
  }

  if (dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would create app from template with:");
    printField("kind", "business");
    printField("name", name);
    printField("title", title);
    printField("frameworkBasePath", frameworkBasePath);
    printField("company", company);
    printField("targetDir", absoluteTargetDir);
    printField("dependencyMode", useWorkspaceFrameworkDeps ? "workspace" : "published-package");
    if (!useWorkspaceFrameworkDeps) {
      printField("frameworkVersion", frameworkVersion);
    }
    printField("copied entries", TEMPLATE_ENTRIES.business.join(", "));
    return;
  }

  mkdirSync(absoluteTargetDir, { recursive: true });
  try {
    const templateDir = join(templateRoot, "business-app");
    for (const entry of TEMPLATE_ENTRIES.business) {
      copyTemplateEntry(templateDir, absoluteTargetDir, entry);
    }

    const packageJsonPath = join(absoluteTargetDir, "package.json");
    const packageJson = JSON.parse(readFileSync(packageJsonPath, "utf-8"));
    packageJson.name = name;
    packageJson.private = true;
    updateSoarDependencies(packageJson, useWorkspaceFrameworkDeps, frameworkVersion);
    if (useWorkspaceFrameworkDeps) {
      delete packageJson.devDependencies?.["@soar/tsconfig"];
    } else {
      packageJson.devDependencies = packageJson.devDependencies ?? {};
      packageJson.devDependencies["@soar/tsconfig"] = frameworkVersion;
    }
    writeFileSync(packageJsonPath, JSON.stringify(packageJson, null, 2) + "\n", "utf-8");

    const replacements = [
      ["Soar Business App Template", title],
      ["Your Company", company],
      ["/framework/example", frameworkBasePath],
      ["@soar-template/business-app", name],
    ];

    replaceAll(join(absoluteTargetDir, "index.html"), replacements);
    replaceAll(join(absoluteTargetDir, "README.md"), replacements);
    replaceAll(join(absoluteTargetDir, "src", "main.ts"), replacements);
    replaceAll(join(absoluteTargetDir, "src", "router", "index.ts"), replacements);
    replaceAll(join(absoluteTargetDir, ".env.development"), replacements);
    replaceAll(join(absoluteTargetDir, ".env.test"), replacements);
    replaceAll(join(absoluteTargetDir, ".env.staging"), replacements);
    replaceAll(join(absoluteTargetDir, ".env.production"), replacements);
    if (useWorkspaceFrameworkDeps) {
      replaceAll(join(absoluteTargetDir, "tsconfig.json"), [
        ["@soar/tsconfig/vue-library", "../../packages/tsconfig/vue-library.json"],
      ]);
    }
  } catch (error) {
    rmSync(absoluteTargetDir, { force: true, recursive: true });
    throw error;
  }

  if (silent) {
    return;
  }

  printSuccessCreated(absoluteTargetDir, "templates/business-app");
  if (useWorkspaceFrameworkDeps) {
    printNextSteps([
      `cd ${targetDir}`,
      "Review README.md and env files",
      "Run `corepack pnpm install` from soar-web if this app is new to the workspace",
      `Run \`corepack pnpm --filter ${name} typecheck\` and \`corepack pnpm --filter ${name} build\``,
    ]);
  } else {
    printNextSteps([
      `cd ${targetDir}`,
      "Review README.md and env files",
      `Configure your npm registry and install @soar/* version ${frameworkVersion}`,
      "Run `corepack pnpm install`, then `corepack pnpm typecheck` and `corepack pnpm build`",
    ]);
  }
}

function createHostApp(context) {
  const {
    absoluteTargetDir,
    dryRun,
    frameworkVersion,
    name,
    silent,
    targetDir,
    templateRoot,
    title,
    workspaceTarget,
  } = context;
  const useWorkspaceFrameworkDeps = context.useWorkspaceFrameworkDeps ?? workspaceTarget;

  if (dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would create host app from template with:");
    printField("kind", "host");
    printField("name", name);
    printField("title", title);
    printField("targetDir", absoluteTargetDir);
    printField("dependencyMode", useWorkspaceFrameworkDeps ? "workspace" : "published-package");
    if (!useWorkspaceFrameworkDeps) {
      printField("frameworkVersion", frameworkVersion);
    }
    printField("copied entries", TEMPLATE_ENTRIES.host.join(", "));
    return;
  }

  mkdirSync(absoluteTargetDir, { recursive: true });
  try {
    const templateDir = join(templateRoot, "host-app");
    for (const entry of TEMPLATE_ENTRIES.host) {
      copyTemplateEntry(templateDir, absoluteTargetDir, entry);
    }

    const packageJsonPath = join(absoluteTargetDir, "package.json");
    const packageJson = JSON.parse(readFileSync(packageJsonPath, "utf-8"));
    packageJson.name = name;
    packageJson.private = true;
    updateSoarDependencies(packageJson, useWorkspaceFrameworkDeps, frameworkVersion);
    writeFileSync(packageJsonPath, JSON.stringify(packageJson, null, 2) + "\n", "utf-8");

    const replacements = [
      ["@soar-template/host-app", name],
      ["Soar Host App", title],
      ["新的宿主应用可以从这里起步", `${title} 已经准备就绪`],
      ["统一宿主壳模板，适合复用布局、菜单、权限和远程模块接入。", `${title} 基于 @soar/host-core 构建，可直接复用统一壳能力。`],
    ];

    replaceAll(join(absoluteTargetDir, "index.html"), replacements);
    replaceAll(join(absoluteTargetDir, "README.md"), replacements);
    replaceAll(join(absoluteTargetDir, "src", "views", "desktop", "index.vue"), replacements);

    if (!useWorkspaceFrameworkDeps) {
      rewriteHostTsconfigForPublishedTarget(join(absoluteTargetDir, "tsconfig.json"));
    }
  } catch (error) {
    rmSync(absoluteTargetDir, { force: true, recursive: true });
    throw error;
  }

  if (silent) {
    return;
  }

  printSuccessCreated(absoluteTargetDir, "templates/host-app");
  if (useWorkspaceFrameworkDeps) {
    printNextSteps([
      `cd ${targetDir}`,
      "Review src/federation/remotes.json and src/router/menus.json",
      "Review src/components/Header.vue and src/views/user/Login.vue",
      "Run `corepack pnpm install` from soar-web if this app is new to the workspace",
      `Run \`corepack pnpm --filter ${name} typecheck\` and \`corepack pnpm --filter ${name} build\``,
    ]);
  } else {
    printNextSteps([
      `cd ${targetDir}`,
      "Review src/federation/remotes.json and src/router/menus.json",
      "Review src/components/Header.vue and src/views/user/Login.vue",
      `Configure your npm registry and install @soar/* version ${frameworkVersion}`,
      "Run `corepack pnpm install`, then `corepack pnpm typecheck` and `corepack pnpm build`",
    ]);
  }
}

function createBackendApp(context) {
  const {
    absoluteTargetDir,
    appVersion,
    artifactId,
    autoRegister,
    backendProjectRoot,
    bootRoot,
    dryRun,
    frameworkBasePath,
    frameworkVersion,
    groupId,
    javaPackage,
    moduleName,
    multiModule,
    name,
    owner,
    repoRoot,
    targetDir,
    title,
  } = context;

  if (!/^[a-z0-9-]+$/.test(artifactId)) {
    throw new Error("artifactId must match ^[a-z0-9-]+$.");
  }
  if (!frameworkBasePath.startsWith("/")) {
    throw new Error("framework base path must start with '/'.");
  }
  if (!/^([a-z_][a-z0-9_]*)(\.[a-z_][a-z0-9_]*)+$/.test(javaPackage)) {
    throw new Error("java package must be a dotted Java package, e.g. com.soar.crm.sales.");
  }

  const layout = getBackendProjectLayout(backendProjectRoot);
  const relativeTargetDir = backendProjectRoot && absoluteTargetDir.startsWith(`${backendProjectRoot}/`)
    ? absoluteTargetDir.slice(backendProjectRoot.length + 1)
    : null;
  const externalConsumerTarget = relativeTargetDir === null;
  if (multiModule && (!backendProjectRoot || !layout || externalConsumerTarget)) {
    throw new Error("`soar create <name> --kind backend-app --multi-module` must run inside an existing backend project. Use `soar init --kind backend` for a standalone multi-module backend.");
  }
  const classBase = toPascalCase(moduleName);
  const applicationClassName = `${classBase}Application`;
  const controllerClassName = `${classBase}AppController`;
  const controllerTestClassName = `${classBase}AppControllerIT`;
  const packagePath = javaPackage.split(".").join("/");
  const moduleArtifactId = `soar-module-${name}`;
  const implArtifactId = `soar-impl-${name}`;
  const moduleJavaPackage = `${javaPackage}.module`;
  const moduleClassBase = classBase;
  const moduleAutoConfigurationClass = `Soar${moduleClassBase}ModuleAutoConfiguration`;
  const absoluteImplDir = multiModule ? resolveBackendImplDir(backendProjectRoot, layout, implArtifactId) : null;
  const absoluteModuleDir = multiModule ? join(backendProjectRoot, layout.modulesDir, moduleArtifactId) : null;

  if (multiModule && (existsSync(absoluteImplDir) || existsSync(absoluteModuleDir))) {
    throw new Error(`Target module already exists: ${existsSync(absoluteImplDir) ? absoluteImplDir : absoluteModuleDir}`);
  }

  if (dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would create backend app from template with:");
    printField("kind", "backend-app");
    printField("name", name);
    printField("artifactId", artifactId);
    printField("title", title);
    printField("owner", owner);
    printField("frameworkBasePath", frameworkBasePath);
    printField("javaPackage", javaPackage);
    printField("groupId", groupId);
    printField("appVersion", appVersion);
    printField("targetDir", absoluteTargetDir);
    printField("autoRegister", String(autoRegister));
    printField("multiModule", String(Boolean(multiModule)));
    printField("dependencyMode", externalConsumerTarget ? "published-artifact" : "reactor");
    if (externalConsumerTarget) {
      printField("frameworkVersion", frameworkVersion);
    }
    printField("copied entries", TEMPLATE_ENTRIES.backend.join(", "));
    if (multiModule) {
      printSection("Companion modules:", [
        absoluteImplDir,
        absoluteModuleDir,
      ]);
    }
    return;
  }

  const templateDir = resolveBackendTemplateRoot();
  mkdirSync(absoluteTargetDir, { recursive: true });
  try {
    for (const entry of TEMPLATE_ENTRIES.backend) {
      copyTemplateEntry(templateDir, absoluteTargetDir, entry);
    }

    const oldMainDir = resolveTemplateJavaPackageDir(
      join(absoluteTargetDir, "src", "main", "java"),
      [
        join(absoluteTargetDir, "src", "main", "java", "com", "soar", "example"),
        join(absoluteTargetDir, "src", "main", "java", "com", "soar", "framework", "example"),
      ],
    );
    const oldTestDir = resolveTemplateJavaPackageDir(
      join(absoluteTargetDir, "src", "test", "java"),
      [
        join(absoluteTargetDir, "src", "test", "java", "com", "soar", "framework", "example"),
        join(absoluteTargetDir, "src", "test", "java", "com", "soar", "example"),
      ],
    );
    const newMainDir = join(absoluteTargetDir, "src", "main", "java", packagePath);
    const newTestDir = join(absoluteTargetDir, "src", "test", "java", packagePath);
    ensureDir(newMainDir);
    ensureDir(newTestDir);
    renameSync(oldMainDir, newMainDir);
    renameSync(oldTestDir, newTestDir);

    const mainApplicationPath = resolveTemplateJavaPackageDir(newMainDir, [
      join(newMainDir, "ExampleApplication.java"),
      join(newMainDir, "SoarExampleApplication.java"),
    ]);
    const controllerPath = resolveTemplateJavaPackageDir(join(newMainDir, "web"), [
      join(newMainDir, "web", "AppController.java"),
      join(newMainDir, "web", "SoarExampleAppController.java"),
    ]);
    const testPath = join(newTestDir, "web", "SoarExampleAppControllerIT.java");
    const renamedApplicationPath = join(newMainDir, `${applicationClassName}.java`);
    const renamedControllerPath = join(newMainDir, "web", `${controllerClassName}.java`);
    const renamedTestPath = join(newTestDir, "web", `${controllerTestClassName}.java`);
    renameSync(mainApplicationPath, renamedApplicationPath);
    renameSync(controllerPath, renamedControllerPath);
    renameSync(testPath, renamedTestPath);

    const replacements = [
      ["soar-example", artifactId],
      ["soar-example-app", artifactId],
      ["Soar Example App", title],
      ["framework-team", owner],
      ["/framework/example", frameworkBasePath],
      ["framework-example", name],
      ["com.soar.example", javaPackage],
      ["com.soar.framework.example", javaPackage],
      ["SoarExampleApplication", applicationClassName],
      ["ExampleApplication", applicationClassName],
      ["AppController", controllerClassName],
      ["SoarExampleAppControllerIT", controllerTestClassName],
      ["SoarExampleAppController", controllerClassName],
    ];

    const filesToRewrite = [
      join(absoluteTargetDir, "pom.xml"),
      renamedApplicationPath,
      renamedControllerPath,
      renamedTestPath,
      join(absoluteTargetDir, "src", "main", "resources", "application.yml"),
      join(absoluteTargetDir, "src", "main", "resources", "application-dev.yml"),
      join(absoluteTargetDir, "src", "main", "resources", "application-test.yml"),
      join(absoluteTargetDir, "src", "main", "resources", "application-staging.yml"),
      join(absoluteTargetDir, "src", "main", "resources", "application-prod.yml"),
    ];
    for (const filePath of filesToRewrite) {
      replaceAll(filePath, replacements);
    }

    if (externalConsumerTarget) {
      rewritePomForExternalConsumer(join(absoluteTargetDir, "pom.xml"), {
        artifactId,
        appVersion,
        frameworkVersion,
        groupId,
      });
    }

    if (multiModule) {
      const backendRootPom = readFileSync(join(backendProjectRoot, "pom.xml"), "utf-8");
      const backendRootGroupId = extractProjectCoordinate(backendRootPom, "groupId") ?? "com.soar";
      const backendRootArtifactId = extractProjectCoordinate(backendRootPom, "artifactId") ?? "backend-project";
      const backendRootVersion = extractProjectCoordinate(backendRootPom, "version") ?? "0.1.0-SNAPSHOT";

      mkdirSync(absoluteImplDir, { recursive: true });
      mkdirSync(absoluteModuleDir, { recursive: true });
      createBackendImplFiles({
        absoluteImplDir,
        implArtifactId,
        javaPackage: moduleJavaPackage,
        moduleClassBase,
        parentArtifactId: backendRootArtifactId,
        parentGroupId: backendRootGroupId,
        parentRelativePath: layout.kind === "repo" ? "../../pom.xml" : "../pom.xml",
        parentVersion: backendRootVersion,
      });
      createBackendModuleFiles({
        absoluteModuleDir,
        implArtifactId,
        javaPackage: moduleJavaPackage,
        moduleArtifactId,
        moduleClassBase,
        parentArtifactId: backendRootArtifactId,
        parentGroupId: backendRootGroupId,
        parentRelativePath: "../../pom.xml",
        parentVersion: backendRootVersion,
        title: toTitleCase(name),
      });

      replaceAll(join(absoluteTargetDir, "pom.xml"), [["soar-module-system", moduleArtifactId]]);
      replaceAll(join(absoluteTargetDir, "src", "main", "resources", "application.yml"), [["soar-module-system", moduleArtifactId]]);
      replaceAll(join(absoluteTargetDir, "src", "test", "java", packagePath, "web", `${controllerTestClassName}.java`), [
        ["soar-module-system", moduleArtifactId],
        ["com.soar.module.system.SoarSystemModuleAutoConfiguration", `${moduleJavaPackage}.${moduleAutoConfigurationClass}`],
      ]);

      if (layout.kind === "repo") {
        registerBackendAppInProject(backendProjectRoot, layout, artifactId);
        autoRegisterBackendModuleInRepo(backendProjectRoot, repoRoot ?? resolve(backendProjectRoot, ".."), implArtifactId, moduleArtifactId);
      } else {
        updateFile(join(backendProjectRoot, "pom.xml"), (content) => {
          let nextContent = content;
          nextContent = insertAfterUnique(
            nextContent,
            "    <modules>\n",
            `        <module>${join(layout.implDir, implArtifactId)}</module>\n`,
            `<module>${join(layout.implDir, implArtifactId)}</module>`,
          );
          nextContent = insertAfterUnique(
            nextContent,
            `        <module>${join(layout.implDir, implArtifactId)}</module>\n`,
            `        <module>${join(layout.modulesDir, moduleArtifactId)}</module>\n`,
            `<module>${join(layout.modulesDir, moduleArtifactId)}</module>`,
          );
          nextContent = insertAfterUnique(
            nextContent,
            `        <module>${join(layout.modulesDir, moduleArtifactId)}</module>\n`,
            `        <module>${join(layout.appsDir, artifactId)}</module>\n`,
            `<module>${join(layout.appsDir, artifactId)}</module>`,
          );
          return nextContent;
        });
      }
    } else if (autoRegister && relativeTargetDir && repoRoot && bootRoot && layout?.kind === "repo") {
      autoRegisterBackendApp(bootRoot, repoRoot, artifactId, controllerTestClassName);
    }
  } catch (error) {
    if (multiModule) {
      rmSync(absoluteImplDir, { force: true, recursive: true });
      rmSync(absoluteModuleDir, { force: true, recursive: true });
    }
    rmSync(absoluteTargetDir, { force: true, recursive: true });
    throw error;
  }

  printSuccessCreated(absoluteTargetDir, "templates/backend-app");
  if (multiModule) {
    printSection("Project structure:", [
      targetDir,
      join(layout.implDir, implArtifactId),
      join(layout.modulesDir, moduleArtifactId),
    ]);
    printNextSteps([
      `cd ${backendProjectRoot}`,
      "Review the generated app/module pom.xml and application*.yml files",
      `Run \`mvn -B -ntp -pl ${moduleSelectorPath(moduleArtifactId)},${appSelectorPath(artifactId)} -am test\``,
    ]);
    return;
  }

  if (autoRegister && relativeTargetDir) {
    printSection("Repository wiring:", [
      `Registered ${artifactId} in soar-boot/soar-apps/pom.xml`,
      "Updated root boot-skeleton-validate lane",
      "Updated root boot-app-contract-test lane",
      "Updated root boot-app-image lane",
    ]);
    printNextSteps([
      `cd ${repoRoot}`,
      "Review the generated pom.xml and application*.yml files",
      "Run `make boot-skeleton-validate`",
      `Run \`cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl ${appSelectorPath(artifactId)} -am test\``,
    ]);
    return;
  }

  if (relativeTargetDir) {
    printNextSteps([
      `cd ${targetDir}`,
      "Review pom.xml and application*.yml",
      "Add the new module to the root verification lanes if you want it covered",
      `Run \`cd ${backendProjectRoot} && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl ${appSelectorPath(artifactId)} -am test\``,
    ]);
    return;
  }

  printNextSteps([
    `cd ${targetDir}`,
    "Review pom.xml and application*.yml",
    `Publish or configure access to com.soar:soar-* version ${frameworkVersion}`,
    "Run `mvn -B -ntp test` after configuring your Maven repository credentials",
  ]);
}

function createBackendImplFiles({
  absoluteImplDir,
  implArtifactId,
  javaPackage,
  moduleClassBase,
  parentArtifactId,
  parentGroupId,
  parentRelativePath,
  parentVersion,
}) {
  const packagePath = javaPackage.split(".").join("/");
  const markerClassName = `${moduleClassBase}ModuleService`;
  const pomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${parentGroupId}</groupId>
        <artifactId>${parentArtifactId}</artifactId>
        <version>${parentVersion}</version>
        <relativePath>${parentRelativePath}</relativePath>
    </parent>

    <artifactId>${implArtifactId}</artifactId>
    <name>${moduleClassBase} Implementation</name>
</project>
`;
  const markerContent = `package ${javaPackage}.service;

public interface ${markerClassName} {

    String moduleId();
}
`;

  mkdirSync(join(absoluteImplDir, "src", "main", "java", packagePath, "service"), { recursive: true });
  writeFileSync(join(absoluteImplDir, "pom.xml"), pomContent, "utf-8");
  writeFileSync(
    join(absoluteImplDir, "src", "main", "java", packagePath, "service", `${markerClassName}.java`),
    markerContent,
    "utf-8",
  );
}

function createBackendModuleFiles({
  absoluteModuleDir,
  implArtifactId,
  javaPackage,
  moduleArtifactId,
  moduleClassBase,
  parentArtifactId,
  parentGroupId,
  parentRelativePath,
  parentVersion,
  title,
}) {
  const packagePath = javaPackage.split(".").join("/");
  const markerClassName = `${moduleClassBase}ModuleService`;
  const autoConfigurationClassName = `Soar${moduleClassBase}ModuleAutoConfiguration`;
  const descriptorTitle = `${title} Module`;
  const pomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${parentGroupId}</groupId>
        <artifactId>${parentArtifactId}</artifactId>
        <version>${parentVersion}</version>
        <relativePath>${parentRelativePath}</relativePath>
    </parent>

    <artifactId>${moduleArtifactId}</artifactId>
    <name>${descriptorTitle}</name>

    <dependencies>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-kernel-api</artifactId>
        </dependency>
        <dependency>
            <groupId>${parentGroupId}</groupId>
            <artifactId>${implArtifactId}</artifactId>
            <version>\${project.version}</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-autoconfigure</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
`;
  const autoConfigurationContent = `package ${javaPackage};

import ${javaPackage}.service.${markerClassName};
import com.soar.kernel.common.app.SoarModuleDescriptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(${markerClassName}.class)
public class ${autoConfigurationClassName} {

    @Bean
    @ConditionalOnMissingBean(name = "${moduleArtifactId.replace(/-/g, "")}Descriptor")
    public SoarModuleDescriptor ${moduleArtifactId.replace(/-/g, "")}Descriptor() {
        return new SoarModuleDescriptor(
                "${moduleArtifactId}",
                "${descriptorTitle}",
                "${descriptorTitle} capabilities",
                "${implArtifactId}"
        );
    }
}
`;
  const autoConfigurationTestContent = `package ${javaPackage};

import com.soar.kernel.common.app.SoarModuleDescriptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ${autoConfigurationClassName}Test {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(${autoConfigurationClassName}.class));

    @Test
    void registersModuleDescriptor() {
        contextRunner.run((context) -> {
            assertThat(context).hasSingleBean(SoarModuleDescriptor.class);
            SoarModuleDescriptor descriptor = context.getBean(SoarModuleDescriptor.class);
            assertThat(descriptor.getId()).isEqualTo("${moduleArtifactId}");
            assertThat(descriptor.getLegacyModule()).isEqualTo("${implArtifactId}");
        });
    }
}
`;
  const importsContent = `${javaPackage}.${autoConfigurationClassName}\n`;

  mkdirSync(join(absoluteModuleDir, "src", "main", "java", packagePath), { recursive: true });
  mkdirSync(join(absoluteModuleDir, "src", "test", "java", packagePath), { recursive: true });
  mkdirSync(join(absoluteModuleDir, "src", "main", "resources", "META-INF", "spring"), { recursive: true });
  writeFileSync(join(absoluteModuleDir, "pom.xml"), pomContent, "utf-8");
  writeFileSync(
    join(absoluteModuleDir, "src", "main", "java", packagePath, `${autoConfigurationClassName}.java`),
    autoConfigurationContent,
    "utf-8",
  );
  writeFileSync(
    join(absoluteModuleDir, "src", "test", "java", packagePath, `${autoConfigurationClassName}Test.java`),
    autoConfigurationTestContent,
    "utf-8",
  );
  writeFileSync(
    join(absoluteModuleDir, "src", "main", "resources", "META-INF", "spring", "org.springframework.boot.autoconfigure.AutoConfiguration.imports"),
    importsContent,
    "utf-8",
  );
}

function rewriteGeneratedBackendProjectApp({
  absoluteAppDir,
  appArtifactId,
  appJavaPackage,
  frameworkBasePath,
  moduleArtifactId,
  moduleAutoConfigurationClass,
  moduleJavaPackage,
  owner,
  parentGroupId,
  parentArtifactId,
  parentVersion,
  title,
}) {
  const packagePath = appJavaPackage.split(".").join("/");
  const pascalName = toPascalCase(appArtifactId.replace(/^soar-/, "").replace(/-app$/, ""));
  const applicationClassName = `Soar${pascalName}Application`;
  const controllerClassName = `Soar${pascalName}AppController`;
  const controllerTestClassName = `Soar${pascalName}AppControllerIT`;

  const oldMainDir = resolveTemplateJavaPackageDir(
    join(absoluteAppDir, "src", "main", "java"),
    [
      join(absoluteAppDir, "src", "main", "java", "com", "soar", "example"),
      join(absoluteAppDir, "src", "main", "java", "com", "soar", "framework", "example"),
    ],
  );
  const oldTestDir = resolveTemplateJavaPackageDir(
    join(absoluteAppDir, "src", "test", "java"),
    [
      join(absoluteAppDir, "src", "test", "java", "com", "soar", "framework", "example"),
      join(absoluteAppDir, "src", "test", "java", "com", "soar", "example"),
    ],
  );
  const newMainDir = join(absoluteAppDir, "src", "main", "java", packagePath);
  const newTestDir = join(absoluteAppDir, "src", "test", "java", packagePath);
  ensureDir(newMainDir);
  ensureDir(newTestDir);
  renameSync(oldMainDir, newMainDir);
  renameSync(oldTestDir, newTestDir);

  const renamedApplicationPath = join(newMainDir, `${applicationClassName}.java`);
  const renamedControllerPath = join(newMainDir, "web", `${controllerClassName}.java`);
  const renamedTestPath = join(newTestDir, "web", `${controllerTestClassName}.java`);
  renameSync(
    resolveTemplateJavaPackageDir(newMainDir, [
      join(newMainDir, "ExampleApplication.java"),
      join(newMainDir, "SoarExampleApplication.java"),
    ]),
    renamedApplicationPath,
  );
  renameSync(
    resolveTemplateJavaPackageDir(join(newMainDir, "web"), [
      join(newMainDir, "web", "AppController.java"),
      join(newMainDir, "web", "SoarExampleAppController.java"),
    ]),
    renamedControllerPath,
  );
  renameSync(join(newTestDir, "web", "SoarExampleAppControllerIT.java"), renamedTestPath);

  const appPomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${parentGroupId}</groupId>
        <artifactId>${parentArtifactId}</artifactId>
        <version>${parentVersion}</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>${appArtifactId}</artifactId>
    <name>${title}</name>

    <dependencies>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-auth</artifactId>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-db</artifactId>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-observability</artifactId>
        </dependency>
        <dependency>
            <groupId>${parentGroupId}</groupId>
            <artifactId>${moduleArtifactId}</artifactId>
            <version>\${project.version}</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <image>
                        <name>\${soar.image.repositoryPrefix}/\${project.artifactId}:\${soar.image.tag}</name>
                    </image>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-deploy-plugin</artifactId>
                <configuration>
                    <skip>true</skip>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
`;
  writeFileSync(join(absoluteAppDir, "pom.xml"), appPomContent, "utf-8");

  const replacements = [
    ["soar-example", appArtifactId],
    ["soar-example-app", appArtifactId],
    ["Soar Example App", title],
    ["framework-team", owner],
    ["/framework/example", frameworkBasePath],
    ["framework-example", appArtifactId.replace(/^soar-/, "").replace(/-app$/, "")],
    ["com.soar.example", appJavaPackage],
    ["com.soar.framework.example", appJavaPackage],
    ["SoarExampleApplication", applicationClassName],
    ["ExampleApplication", applicationClassName],
    ["AppController", controllerClassName],
    ["SoarExampleAppControllerIT", controllerTestClassName],
    ["SoarExampleAppController", controllerClassName],
    ["soar-module-system", moduleArtifactId],
    ["com.soar.module.system.SoarSystemModuleAutoConfiguration", `${moduleJavaPackage}.${moduleAutoConfigurationClass}`],
    ["framework-team", owner],
  ];
  const filesToRewrite = [
    renamedApplicationPath,
    renamedControllerPath,
    renamedTestPath,
    join(absoluteAppDir, "src", "main", "resources", "application.yml"),
    join(absoluteAppDir, "src", "main", "resources", "application-dev.yml"),
    join(absoluteAppDir, "src", "main", "resources", "application-test.yml"),
    join(absoluteAppDir, "src", "main", "resources", "application-staging.yml"),
    join(absoluteAppDir, "src", "main", "resources", "application-prod.yml"),
  ];
  for (const filePath of filesToRewrite) {
    replaceAll(filePath, replacements);
  }
}

function createGeneratedBackendProject({
  absoluteTargetDir,
  dryRun,
  frameworkBasePath,
  frameworkVersion,
  groupId,
  moduleName,
  moduleJavaPackage,
  name,
  owner,
  projectSlug,
  targetDir,
  title,
  version,
}) {
  const slug = projectSlug;
  const subsystem = moduleName;
  const bomArtifactId = `${slug}-dependencies-bom`;
  const commonArtifactId = `${slug}-common`;
  const apiArtifactId = subsystem === slug ? `${slug}-api` : `${slug}-${subsystem}-api`;
  const serviceArtifactId = subsystem === slug ? `${slug}-service` : `${slug}-${subsystem}-service`;
  const gatewayArtifactId = `${slug}-gateway-service`;
  const projectArtifactId = name;
  const serviceClassBase = toPascalCase(subsystem);
  const serviceTitle = toTitleCase(subsystem);
  const rootJavaPackage = moduleJavaPackage;
  const commonJavaPackage = `${rootJavaPackage}.common`;
  const serviceJavaPackage = subsystem === slug
    ? rootJavaPackage
    : `${rootJavaPackage}.${subsystem.split("-").join(".")}`;
  const apiJavaPackage = `${serviceJavaPackage}.api`;
  const gatewayJavaPackage = `${rootJavaPackage}.gateway`;

  if (dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would create backend project with:");
    printField("kind", "backend");
    printField("name", name);
    printField("targetDir", absoluteTargetDir);
    printField("groupId", groupId);
    printField("appVersion", version);
    printField("frameworkVersion", frameworkVersion);
    printSection("Project structure:", [
      `${targetDir}/pom.xml`,
      `${targetDir}/deps/${bomArtifactId}`,
      `${targetDir}/infra/${commonArtifactId}`,
      `${targetDir}/shared/${apiArtifactId}`,
      `${targetDir}/svcs/${serviceArtifactId}`,
      `${targetDir}/infra/${gatewayArtifactId}`,
    ]);
    return;
  }

  mkdirSync(absoluteTargetDir, { recursive: true });
  try {
    const rootPomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.4</version>
        <relativePath/>
    </parent>

    <groupId>${groupId}</groupId>
    <artifactId>${projectArtifactId}</artifactId>
    <version>${version}</version>
    <packaging>pom</packaging>
    <name>${title} Backend</name>

    <modules>
        <module>deps/${bomArtifactId}</module>
        <module>infra/${commonArtifactId}</module>
        <module>shared/${apiArtifactId}</module>
        <module>svcs/${serviceArtifactId}</module>
        <module>infra/${gatewayArtifactId}</module>
    </modules>

    <properties>
        <java.version>17</java.version>
        <soar.framework.version>${frameworkVersion}</soar.framework.version>
        <spring-cloud.version>2023.0.3</spring-cloud.version>
        <soar.image.repositoryPrefix>soar</soar.image.repositoryPrefix>
        <soar.image.tag>\${project.version}</soar.image.tag>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.soar</groupId>
                <artifactId>soar-dependencies-bom</artifactId>
                <version>\${soar.framework.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>\${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
`;
    const readmeContent = `# ${title} Backend

## Layout

- \`deps/${bomArtifactId}\`: project BOM, unified dependency versions
- \`infra/${commonArtifactId}\`: project-level common protocol and constants
- \`shared/${apiArtifactId}\`: cross-service API contracts, DTOs, queries, clients
- \`svcs/${serviceArtifactId}\`: runnable business microservice, internal domain stays here
- \`infra/${gatewayArtifactId}\`: gateway entry for external traffic

## Commands

\`\`\`bash
mvn -B -ntp test
mvn -B -ntp -pl svcs/${serviceArtifactId} spring-boot:run
mvn -B -ntp -pl infra/${gatewayArtifactId} spring-boot:run
\`\`\`
`;
    const gitignoreContent = "target/\n.idea/\n*.iml\n.env\n";
    writeFileSync(join(absoluteTargetDir, "pom.xml"), rootPomContent, "utf-8");
    writeFileSync(join(absoluteTargetDir, "README.md"), readmeContent, "utf-8");
    writeFileSync(join(absoluteTargetDir, ".gitignore"), gitignoreContent, "utf-8");
    cpSync(join(cliPackageRoot, "templates", "backend.env.example"), join(absoluteTargetDir, ".env.example"));
    createProjectBomModule({
      absoluteBomDir: join(absoluteTargetDir, "deps", bomArtifactId),
      artifactId: bomArtifactId,
      parentArtifactId: projectArtifactId,
      parentGroupId: groupId,
      parentVersion: version,
    });
    createProjectCommonModule({
      absoluteCommonDir: join(absoluteTargetDir, "infra", commonArtifactId),
      artifactId: commonArtifactId,
      javaPackage: commonJavaPackage,
      parentArtifactId: projectArtifactId,
      parentGroupId: groupId,
      parentVersion: version,
      bomArtifactId,
    });
    createProjectApiModule({
      absoluteApiDir: join(absoluteTargetDir, "shared", apiArtifactId),
      artifactId: apiArtifactId,
      javaPackage: apiJavaPackage,
      commonArtifactId,
      serviceClassBase,
      serviceTitle,
      parentArtifactId: projectArtifactId,
      parentGroupId: groupId,
      parentVersion: version,
      bomArtifactId,
    });
    createProjectServiceModule({
      absoluteServiceDir: join(absoluteTargetDir, "svcs", serviceArtifactId),
      artifactId: serviceArtifactId,
      javaPackage: serviceJavaPackage,
      apiJavaPackage,
      apiArtifactId,
      commonArtifactId,
      frameworkBasePath,
      moduleName,
      name,
      owner,
      serviceClassBase,
      serviceTitle,
      parentArtifactId: projectArtifactId,
      parentGroupId: groupId,
      parentVersion: version,
      bomArtifactId,
    });
    createGatewayModule({
      absoluteGatewayDir: join(absoluteTargetDir, "infra", gatewayArtifactId),
      artifactId: gatewayArtifactId,
      javaPackage: gatewayJavaPackage,
      serviceArtifactId,
      frameworkBasePath,
      moduleName,
      parentArtifactId: projectArtifactId,
      parentGroupId: groupId,
      parentVersion: version,
      bomArtifactId,
      title,
    });
  } catch (error) {
    rmSync(absoluteTargetDir, { force: true, recursive: true });
    throw error;
  }

  printSuccessCreated(absoluteTargetDir, "backend project");
  printSection("Project structure:", [
    `${targetDir}/deps/${bomArtifactId}`,
    `${targetDir}/infra/${commonArtifactId}`,
    `${targetDir}/shared/${apiArtifactId}`,
    `${targetDir}/svcs/${serviceArtifactId}`,
    `${targetDir}/infra/${gatewayArtifactId}`,
  ]);
  printNextSteps([
    `cd ${targetDir}`,
    `Configure access to com.soar:soar-* version ${frameworkVersion}`,
    "Run `mvn -B -ntp test`",
    `Run \`mvn -B -ntp -pl svcs/${serviceArtifactId} spring-boot:run\``,
    `Run \`mvn -B -ntp -pl infra/${gatewayArtifactId} spring-boot:run\``,
  ]);
}

function createProjectBomModule({
  absoluteBomDir,
  artifactId,
  parentArtifactId,
  parentGroupId,
  parentVersion,
}) {
  const pomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${parentGroupId}</groupId>
        <artifactId>${parentArtifactId}</artifactId>
        <version>${parentVersion}</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>${artifactId}</artifactId>
    <packaging>pom</packaging>
    <name>Project Dependencies BOM</name>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.soar</groupId>
                <artifactId>soar-dependencies-bom</artifactId>
                <version>\${soar.framework.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>\${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
`;
  writeTextFile(join(absoluteBomDir, "pom.xml"), pomContent);
}

function createProjectCommonModule({
  absoluteCommonDir,
  artifactId,
  javaPackage,
  parentArtifactId,
  parentGroupId,
  parentVersion,
  bomArtifactId,
}) {
  const packagePath = javaPackage.split(".").join("/");
  const pomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${parentGroupId}</groupId>
        <artifactId>${parentArtifactId}</artifactId>
        <version>${parentVersion}</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>${artifactId}</artifactId>
    <name>Project Common</name>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>\${project.groupId}</groupId>
                <artifactId>${bomArtifactId}</artifactId>
                <version>\${project.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
`;
  const serviceNamesContent = `package ${javaPackage};

public final class ProjectServiceNames {

    private ProjectServiceNames() {
    }

    public static final String API_PREFIX = "/api";
}
`;
  writeTextFile(join(absoluteCommonDir, "pom.xml"), pomContent);
  writeTextFile(join(absoluteCommonDir, "src", "main", "java", packagePath, "ProjectServiceNames.java"), serviceNamesContent);
}

function createProjectApiModule({
  absoluteApiDir,
  artifactId,
  javaPackage,
  commonArtifactId,
  serviceClassBase,
  serviceTitle,
  parentArtifactId,
  parentGroupId,
  parentVersion,
  bomArtifactId,
}) {
  const packagePath = javaPackage.split(".").join("/");
  const pomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${parentGroupId}</groupId>
        <artifactId>${parentArtifactId}</artifactId>
        <version>${parentVersion}</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>${artifactId}</artifactId>
    <name>${serviceTitle} API</name>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>\${project.groupId}</groupId>
                <artifactId>${bomArtifactId}</artifactId>
                <version>\${project.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>\${project.groupId}</groupId>
            <artifactId>${commonArtifactId}</artifactId>
            <version>\${project.version}</version>
        </dependency>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-web</artifactId>
        </dependency>
    </dependencies>
</project>
`;
  const clientContent = `package ${javaPackage}.client;

import ${javaPackage}.dto.${serviceClassBase}SummaryDTO;
import ${javaPackage}.query.${serviceClassBase}Query;

public interface ${serviceClassBase}Client {

    ${serviceClassBase}SummaryDTO getById(Long id);

    ${serviceClassBase}SummaryDTO query(${serviceClassBase}Query query);
}
`;
  const dtoContent = `package ${javaPackage}.dto;

public record ${serviceClassBase}SummaryDTO(
        Long id,
        String code,
        String name
) {
}
`;
  const queryContent = `package ${javaPackage}.query;

public record ${serviceClassBase}Query(
        Long id,
        String keyword
) {
}
`;
  writeTextFile(join(absoluteApiDir, "pom.xml"), pomContent);
  writeTextFile(join(absoluteApiDir, "src", "main", "java", packagePath, "client", `${serviceClassBase}Client.java`), clientContent);
  writeTextFile(join(absoluteApiDir, "src", "main", "java", packagePath, "dto", `${serviceClassBase}SummaryDTO.java`), dtoContent);
  writeTextFile(join(absoluteApiDir, "src", "main", "java", packagePath, "query", `${serviceClassBase}Query.java`), queryContent);
}

function createProjectServiceModule({
  absoluteServiceDir,
  artifactId,
  javaPackage,
  apiJavaPackage,
  apiArtifactId,
  commonArtifactId,
  frameworkBasePath,
  moduleName,
  name,
  owner,
  serviceClassBase,
  serviceTitle,
  parentArtifactId,
  parentGroupId,
  parentVersion,
  bomArtifactId,
}) {
  const packagePath = javaPackage.split(".").join("/");
  const apiPackage = apiJavaPackage;
  const appClassName = `${serviceClassBase}Application`;
  const controllerClassName = `${serviceClassBase}Controller`;
  const serviceClassName = `${serviceClassBase}Service`;
  const domainClassName = `${serviceClassBase}`;
  const mapperClassName = `${serviceClassBase}Mapper`;
  const applicationTestClassName = `${serviceClassBase}ServiceApplicationTests`;
  const pomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${parentGroupId}</groupId>
        <artifactId>${parentArtifactId}</artifactId>
        <version>${parentVersion}</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>${artifactId}</artifactId>
    <name>${serviceTitle} Service</name>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>\${project.groupId}</groupId>
                <artifactId>${bomArtifactId}</artifactId>
                <version>\${project.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>\${project.groupId}</groupId>
            <artifactId>${commonArtifactId}</artifactId>
            <version>\${project.version}</version>
        </dependency>
        <dependency>
            <groupId>\${project.groupId}</groupId>
            <artifactId>${apiArtifactId}</artifactId>
            <version>\${project.version}</version>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-auth</artifactId>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-cache</artifactId>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-db</artifactId>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-observability</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <image>
                        <name>\${soar.image.repositoryPrefix}/\${project.artifactId}:\${soar.image.tag}</name>
                    </image>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
`;
  const appContent = `package ${javaPackage};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ${appClassName} {

    public static void main(String[] args) {
        SpringApplication.run(${appClassName}.class, args);
    }
}
`;
  const controllerContent = `package ${javaPackage}.controller;

import ${apiPackage}.dto.${serviceClassBase}SummaryDTO;
import ${apiPackage}.query.${serviceClassBase}Query;
import ${javaPackage}.service.${serviceClassName};
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/${moduleName}")
public class ${controllerClassName} {

    private final ${serviceClassName} service;

    public ${controllerClassName}(${serviceClassName} service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ${serviceClassBase}SummaryDTO getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping
    public ${serviceClassBase}SummaryDTO query(@RequestParam(required = false) Long id,
                                               @RequestParam(required = false) String keyword) {
        return service.query(new ${serviceClassBase}Query(id, keyword));
    }
}
`;
  const serviceContent = `package ${javaPackage}.service;

import ${apiPackage}.dto.${serviceClassBase}SummaryDTO;
import ${apiPackage}.query.${serviceClassBase}Query;
import ${javaPackage}.domain.${domainClassName};
import ${javaPackage}.mapper.${mapperClassName};
import org.springframework.stereotype.Service;

@Service
public class ${serviceClassName} {

    private final ${mapperClassName} mapper;

    public ${serviceClassName}(${mapperClassName} mapper) {
        this.mapper = mapper;
    }

    public ${serviceClassBase}SummaryDTO getById(Long id) {
        ${domainClassName} model = mapper.selectById(id);
        return toSummary(model);
    }

    public ${serviceClassBase}SummaryDTO query(${serviceClassBase}Query query) {
        ${domainClassName} model = mapper.selectByQuery(query);
        return toSummary(model);
    }

    private ${serviceClassBase}SummaryDTO toSummary(${domainClassName} model) {
        if (model == null) {
            return new ${serviceClassBase}SummaryDTO(null, null, null);
        }
        return new ${serviceClassBase}SummaryDTO(model.getId(), model.getCode(), model.getName());
    }
}
`;
  const domainContent = `package ${javaPackage}.domain;

import lombok.Data;

@Data
public class ${domainClassName} {

    private Long id;

    private String code;

    private String name;
}
`;
  const mapperContent = `package ${javaPackage}.mapper;

import ${apiPackage}.query.${serviceClassBase}Query;
import ${javaPackage}.domain.${domainClassName};
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ${mapperClassName} {

    ${domainClassName} selectById(@Param("id") Long id);

    ${domainClassName} selectByQuery(@Param("query") ${serviceClassBase}Query query);
}
`;
  const mapperXmlContent = `<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper
        PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="${javaPackage}.mapper.${mapperClassName}">

    <resultMap id="${serviceClassBase}ResultMap" type="${javaPackage}.domain.${domainClassName}">
        <id property="id" column="id"/>
        <result property="code" column="code"/>
        <result property="name" column="name"/>
    </resultMap>

    <select id="selectById" resultMap="${serviceClassBase}ResultMap">
        select
            #{id} as id,
            '${name.toUpperCase().replace(/-/g, "_")}_001' as code,
            '${serviceTitle}' as name
    </select>

    <select id="selectByQuery" resultMap="${serviceClassBase}ResultMap">
        select
            coalesce(#{query.id}, 1) as id,
            '${name.toUpperCase().replace(/-/g, "_")}_001' as code,
            coalesce(nullif(#{query.keyword}, ''), '${serviceTitle}') as name
    </select>
</mapper>
`;
  const appConfig = `spring:
  config:
    import: optional:file:./.env[.properties]
  application:
    # REQUIRED
    name: ${artifactId}
  profiles:
    # REQUIRED
    active: \${SOAR_APP_PROFILE:dev}
  cloud:
    nacos:
      config:
        # REQUIRED when using Nacos
        enabled: \${SOAR_NACOS_CONFIG_ENABLED:false}
        server-addr: 127.0.0.1:8848
        file-extension: yaml
        group: DEFAULT_GROUP
        namespace: public
      discovery:
        # OPTIONAL
        enabled: \${SOAR_NACOS_DISCOVERY_ENABLED:false}
        server-addr: 127.0.0.1:8848
      # REQUIRED when using Nacos auth
      username: "\${SOAR_NACOS_USERNAME:}"
      password: "\${SOAR_NACOS_PASSWORD:}"

  datasource:
    # REQUIRED
    type: com.alibaba.druid.pool.DruidDataSource
    druid:
      driver-class-name: com.mysql.cj.jdbc.Driver
      url: "\${SOAR_DB_URL:}"
      username: "\${SOAR_DB_USERNAME:}"
      password: "\${SOAR_DB_PASSWORD:}"
      # RARELY_CHANGED
      initial-size: 1
      min-idle: 1
      max-active: 20
      max-wait: 60000
      time-between-eviction-runs-millis: 60000
      min-evictable-idle-time-millis: 300000
      validation-query: SELECT 1
      test-while-idle: true
      test-on-borrow: false
      test-on-return: false

  data:
    redis:
      # REQUIRED
      host: 127.0.0.1
      port: 6379
      password: "\${SOAR_REDIS_PASSWORD:}"
      database: 0
      timeout: 300000

  cache:
    redis:
      refresh:
        # RARELY_CHANGED
        expire: 0
        preload: 60

  security:
    # RARELY_CHANGED
    frame-options: sameOrigin
    csrf:
      disabled: true
    oauth2:
      resourceserver:
        jwt:
          # OPTIONAL
          enabled: false
          issuers: http://127.0.0.1:9080/realms/soar
          jwk-set-uri: http://127.0.0.1:9080/realms/soar/protocol/openid-connect/certs

  jackson:
    # RARELY_CHANGED
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: Asia/Shanghai

  mvc:
    format:
      # RARELY_CHANGED
      date: yyyy-MM-dd HH:mm:ss
    cors:
      # OPTIONAL
      mapping: /**
      allowed-origins: ""
      allowed-origin-patterns: "*"
      allowed-methods: GET, POST, PUT, DELETE
      allowed-headers: content-Type, Access-Control-Allow-Headers, Authorization, X-Requested-With
      allow-credentials: false
      exposed-headers: Authorization
      max-age: 3600

server:
  # REQUIRED
  port: 8080
  servlet:
    # OPTIONAL
    context-path: /

management:
  endpoints:
    web:
      # RARELY_CHANGED
      exposure:
        include: health,info

soar:
  app:
    # RARELY_CHANGED
    name: ${artifactId}
    display-name: ${serviceTitle} Service
    owner: ${owner}
    starters:
      - soar-starter-web
      - soar-starter-auth
      - soar-starter-cache
      - soar-starter-db
      - soar-starter-observability
    modules:
      - ${artifactId}
  observability:
    # OPTIONAL
    trace-id-header: X-Trace-Id
    response-trace-id-header: X-Trace-Id
    request-metric-name: soar.http.requests
    frontend-telemetry-metric-name: soar.frontend.telemetry.events
    filter-order: -2147483548
    audit-buffer-size: 200
    frontend-telemetry-buffer-size: 200
  federation:
    # OPTIONAL
    remotes: []

project:
  # REQUIRED
  mode: \${SOAR_APP_MODE:dev}
  profile: /data/soar/files
  address-enabled: true
  external-url: https://api.example.com
  # OPTIONAL
  file-proxy-path: /profile
  allowed-extensions: jpg,jpeg,png,gif,bmp,pdf,doc,docx,xls,xlsx,ppt,pptx,zip,rar,txt
  project-info:
    # REQUIRED
    name: ${serviceTitle} Service
    short-name: ${serviceTitle}
    version: "@project.version@"
    copyright-year: 2024-2026
    copyright-company: example.com
    icp: ICP 12345678-1

token:
  # REQUIRED
  token-expire-time: 60
  remember-me-token-expire-time: 21600
  refresh-token-expire-time: 30
  max-idle-time: 30
  secret-key: "\${SOAR_TOKEN_SECRET:}"
  # OPTIONAL
  white-list: /${moduleName},/common/**

kaptcha:
  # OPTIONAL
  type: math
  width: 130
  height: 38
  case-sensitivity: false
  border:
    enabled: false
  cache:
    type: redis
    cache-time-out: 600000

mybatis:
  # RARELY_CHANGED
  mapper-locations: classpath*:mapper/*Mapper.xml
  config-location: classpath:sql/mybatis-config.xml
  encrypt:
    # OPTIONAL
    enable: false
    SM4:
      access-key: "\${SOAR_MYBATIS_ACCESS_KEY:}"
      secret-key: "\${SOAR_MYBATIS_SECRET_KEY:}"

logging:
  level:
    root: info
    com.soar: info
    org.springframework: info

springdoc:
  # OPTIONAL
  info:
    title: ${serviceTitle} Service API
  default-flat-param-object: true

keycloak:
  # OPTIONAL. Only configure when using Keycloak integration.
  server-url: http://localhost:9080
  realm: master
  target-realm: soar
  admin-client-id: "\${SOAR_KEYCLOAK_CLIENT_ID:}"
  admin-client-secret: "\${SOAR_KEYCLOAK_CLIENT_SECRET:}"
  default-password: "\${SOAR_KEYCLOAK_DEFAULT_PASSWORD:}"
`;
  const appConfigDev = `spring:
  cloud:
    nacos:
      config:
        enabled: false
      discovery:
        enabled: false
  datasource:
    druid:
      driver-class-name: org.postgresql.Driver
      url: "\${SOAR_DB_URL:}"
      username: "${'${SOAR_DB_USERNAME:postgres}'}"
      password: "${'${SOAR_DB_PASSWORD:}'}"
      stat-view-servlet:
        enabled: true
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: "\${SOAR_REDIS_PASSWORD:}"
      database: 0
project:
  mode: dev
  profile: \${SOAR_FILE_STORAGE:\${user.home}/.soar/files}
  external-url: http://127.0.0.1:8080
logging:
  level:
    com.soar: debug
token:
  secret-key: "\${SOAR_TOKEN_SECRET:}"
`;
  const appConfigTest = `spring:
  cloud:
    nacos:
      config:
        enabled: false
      discovery:
        enabled: false

project:
  mode: test
`;
  const appConfigStaging = `spring:
  cloud:
    nacos:
      config:
        enabled: \${SOAR_NACOS_CONFIG_ENABLED:true}
      discovery:
        enabled: \${SOAR_NACOS_DISCOVERY_ENABLED:true}

project:
  mode: staging
`;
  const appConfigProd = `# ${serviceTitle} Service production minimal required config
# Fill these values before deployment.

spring:
  profiles:
    active: prod
  cloud:
    nacos:
      config:
        enabled: true
        server-addr: 127.0.0.1:8848
        file-extension: yaml
        group: DEFAULT_GROUP
        namespace:
      discovery:
        enabled: true
        server-addr: 127.0.0.1:8848
      username: "\${SOAR_NACOS_USERNAME:}"
      password: "\${SOAR_NACOS_PASSWORD:}"
  datasource:
    druid:
      url: "\${SOAR_DB_URL:}"
      username: "\${SOAR_DB_USERNAME:}"
      password: "\${SOAR_DB_PASSWORD:}"
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: "\${SOAR_REDIS_PASSWORD:}"
      database: 0

server:
  port: 8080

project:
  mode: prod
  profile: /data/soar/files
  external-url: https://api.example.com
  project-info:
    name: ${serviceTitle} Service
    short-name: ${serviceTitle}
    copyright-year: 2024-2026
    copyright-company: example.com

token:
  secret-key: "\${SOAR_TOKEN_SECRET:}"
`;
  const testContent = `package ${javaPackage};

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ${applicationTestClassName} {

    @Test
    void contextLoads() {
    }
}
`;
  writeTextFile(join(absoluteServiceDir, "pom.xml"), pomContent);
  writeTextFile(join(absoluteServiceDir, "src", "main", "java", packagePath, `${appClassName}.java`), appContent);
  writeTextFile(join(absoluteServiceDir, "src", "main", "java", packagePath, "controller", `${controllerClassName}.java`), controllerContent);
  writeTextFile(join(absoluteServiceDir, "src", "main", "java", packagePath, "service", `${serviceClassName}.java`), serviceContent);
  writeTextFile(join(absoluteServiceDir, "src", "main", "java", packagePath, "domain", `${domainClassName}.java`), domainContent);
  writeTextFile(join(absoluteServiceDir, "src", "main", "java", packagePath, "mapper", `${mapperClassName}.java`), mapperContent);
  writeTextFile(join(absoluteServiceDir, "src", "main", "resources", "mapper", `${mapperClassName}.xml`), mapperXmlContent);
  writeTextFile(join(absoluteServiceDir, "src", "main", "resources", "application.yml"), appConfig);
  writeTextFile(join(absoluteServiceDir, "src", "main", "resources", "application-dev.yml"), appConfigDev);
  writeTextFile(join(absoluteServiceDir, "src", "main", "resources", "application-test.yml"), appConfigTest);
  writeTextFile(join(absoluteServiceDir, "src", "main", "resources", "application-staging.yml"), appConfigStaging);
  writeTextFile(join(absoluteServiceDir, "src", "main", "resources", "application-prod.yml"), appConfigProd);
  writeTextFile(join(absoluteServiceDir, "src", "test", "java", packagePath, `${applicationTestClassName}.java`), testContent);
}

function createGatewayModule({
  absoluteGatewayDir,
  artifactId,
  javaPackage,
  serviceArtifactId,
  frameworkBasePath,
  moduleName,
  parentArtifactId,
  parentGroupId,
  parentVersion,
  bomArtifactId,
  title,
}) {
  const packagePath = javaPackage.split(".").join("/");
  const appClassName = "GatewayServiceApplication";
  const pomContent = `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>${parentGroupId}</groupId>
        <artifactId>${parentArtifactId}</artifactId>
        <version>${parentVersion}</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>${artifactId}</artifactId>
    <name>Gateway Service</name>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>\${project.groupId}</groupId>
                <artifactId>${bomArtifactId}</artifactId>
                <version>\${project.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-gateway</artifactId>
        </dependency>
        <dependency>
            <groupId>com.soar</groupId>
            <artifactId>soar-starter-observability</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
`;
  const appContent = `package ${javaPackage};

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ${appClassName} {

    public static void main(String[] args) {
        SpringApplication.run(${appClassName}.class, args);
    }
}
`;
  const appConfig = `server:
  port: 8088

spring:
  application:
    name: ${artifactId}
  cloud:
    gateway:
      routes:
        - id: ${serviceArtifactId}
          uri: http://localhost:8080
          predicates:
            - Path=/${moduleName}/**

management:
  endpoints:
    web:
      exposure:
        include: health,info
`;
  writeTextFile(join(absoluteGatewayDir, "pom.xml"), pomContent);
  writeTextFile(join(absoluteGatewayDir, "src", "main", "java", packagePath, `${appClassName}.java`), appContent);
  writeTextFile(join(absoluteGatewayDir, "src", "main", "resources", "application.yml"), appConfig);
  writeTextFile(join(absoluteGatewayDir, "README.md"), `# Gateway\n\nRoutes external traffic for ${title} backend services.\n`);
}

async function initDatabase(rawOptions, baseContext) {
  const projectRoot = resolveDbProjectRoot(baseContext.cwd, rawOptions.targetDir);
  const dbSourceDir = resolveDbSourceRoot(projectRoot);
  const dbDir = join(projectRoot, "db");
  const schemaSourcePath = existsSync(join(dbSourceDir, "schema.sql"))
    ? join(dbSourceDir, "schema.sql")
    : join(dbSourceDir, "soar_schema.sql");
  const dataSourcePath = existsSync(join(dbSourceDir, "data.sql"))
    ? join(dbSourceDir, "data.sql")
    : join(dbSourceDir, "soar_data.sql");
  const schemaTargetPath = join(dbDir, "schema.sql");
  const dataTargetPath = join(dbDir, "data.sql");
  const executionMode = resolveDbExecutionMode(rawOptions);
  const connectionConfig = resolveDbConnectionConfig(projectRoot, rawOptions);
  const filesToGenerate = [schemaTargetPath, dataTargetPath];
  const sqlFilesToExecute = [schemaTargetPath];

  if (executionMode.executeData) {
    sqlFilesToExecute.push(dataTargetPath);
  }

  if (baseContext.dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would initialize database with:");
    printField("kind", "db");
    printField("targetDir", projectRoot);
    printField("profile", connectionConfig.profile);
    printField("configFiles", connectionConfig.configFiles.length > 0 ? connectionConfig.configFiles.join(", ") : "none");
    printField("databaseType", connectionConfig.databaseType ?? "unknown");
    printField("url", connectionConfig.url || "not detected");
    printField("executeSchema", String(executionMode.executeSchema));
    printField("executeData", String(executionMode.executeData));
    printSection("Generated SQL files:", filesToGenerate);
    if (!connectionConfig.hasDatasourceConfig) {
      printSection("Execution status:", [
        "Datasource config not found; SQL files would be generated only.",
        `Re-run with \`--url\`, \`--username\`, \`--password\` and \`--driver-class-name\` to execute initialization.`,
      ]);
      return;
    }
    printSection("SQL files to execute:", sqlFilesToExecute);
    return;
  }

  const prepareFiles = () => {
    mkdirSync(dbDir, { recursive: true });
    cpSync(schemaSourcePath, schemaTargetPath);
    cpSync(dataSourcePath, dataTargetPath);
  };

  if (!connectionConfig.hasDatasourceConfig) {
    prepareFiles();
    printSuccessCreated(dbDir, "database assets");
    printNextSteps([
      `Review ${schemaTargetPath} and ${dataTargetPath}`,
      "Add datasource config to application-dev.yml or pass JDBC parameters explicitly",
      "Re-run `soar init --kind db --with-data` after datasource config is available if you also need baseline data",
    ]);
    return;
  }

  await executeSqlFiles(connectionConfig, sqlFilesToExecute, prepareFiles);

  printSuccessCreated(dbDir, "database assets");
  printNextSteps([
    `Initialized ${connectionConfig.databaseType} database using ${sqlFilesToExecute.map((filePath) => join("db", filePath.endsWith("data.sql") ? "data.sql" : "schema.sql")).join(" and ")}`,
    executionMode.executeData
      ? "Database schema and baseline data are ready"
      : "Re-run with `--with-data` if you also want to load baseline data",
  ]);
}

function autoRegisterBackendModuleInRepo(bootRoot, repoRoot, implArtifactId, moduleArtifactId) {
  const implPomPath = join(bootRoot, "soar-impl", "pom.xml");
  const modulesPomPath = join(bootRoot, "soar-modules", "pom.xml");
  const makefilePath = join(repoRoot, "Makefile");
  const bomPath = join(bootRoot, "soar-dependencies", "soar-dependencies-bom", "pom.xml");

  updateFile(implPomPath, (content) => insertAfterUnique(
    content,
    "    <modules>\n",
    `        <module>${implArtifactId}</module>\n`,
    `<module>${implArtifactId}</module>`,
  ));

  updateFile(modulesPomPath, (content) => insertAfterUnique(
    content,
    "    <modules>\n",
    `        <module>${moduleArtifactId}</module>\n`,
    `<module>${moduleArtifactId}</module>`,
  ));

  updateFile(makefilePath, (content) => {
    let nextContent = content;
    nextContent = appendBeforeUnique(
      nextContent,
      "modules/soar-module-gpt",
      ",apps/soar-admin-app",
      `,${moduleSelectorPath(moduleArtifactId)}`,
      `${moduleSelectorPath(moduleArtifactId)},apps/soar-admin-app`,
    );
    nextContent = appendBeforeUnique(
      nextContent,
      "modules/soar-module-gpt",
      " -am test",
      `,${moduleSelectorPath(moduleArtifactId)}`,
      `modules/soar-module-system,modules/soar-module-job,modules/soar-module-gpt,${moduleSelectorPath(moduleArtifactId)} -am test`,
    );
    return nextContent;
  });

  updateFile(bomPath, (content) => insertAfterUnique(
    content,
    "                <artifactId>soar-module-gpt</artifactId>\n                <version>${project.version}</version>\n            </dependency>\n",
    `            <dependency>\n                <groupId>com.soar</groupId>\n                <artifactId>${moduleArtifactId}</artifactId>\n                <version>\${project.version}</version>\n            </dependency>\n`,
    `<artifactId>${moduleArtifactId}</artifactId>`,
  ));
}

function addDependencyToPomIfMissing(pomPath, artifactId, versionExpression = null) {
  updateFile(pomPath, (content) => {
    if (content.includes(`<artifactId>${artifactId}</artifactId>`)) {
      return content;
    }
    const versionLine = versionExpression ? `\n            <version>${versionExpression}</version>` : "";
    const appDependenciesAnchor = "    </dependencyManagement>\n\n    <dependencies>\n";
    if (content.includes(appDependenciesAnchor)) {
      return insertAfterUnique(
        content,
        appDependenciesAnchor,
        `        <dependency>\n            <groupId>\${project.groupId}</groupId>\n            <artifactId>${artifactId}</artifactId>${versionLine}\n        </dependency>\n`,
        `<artifactId>${artifactId}</artifactId>`,
      );
    }
    return insertAfterUnique(
      content,
      "    <dependencies>\n",
      `        <dependency>\n            <groupId>\${project.groupId}</groupId>\n            <artifactId>${artifactId}</artifactId>${versionLine}\n        </dependency>\n`,
      `<artifactId>${artifactId}</artifactId>`,
    );
  });
}

function addModuleToApplicationConfigIfMissing(configPath, moduleArtifactId) {
  updateFile(configPath, (content) => {
    if (content.includes(`- ${moduleArtifactId}`)) {
      return content;
    }
    return insertAfterUnique(content, "    modules:\n", `      - ${moduleArtifactId}\n`, `- ${moduleArtifactId}`);
  });
}

function createBackendModule(context) {
  const {
    absoluteTargetDir,
    backendProjectRoot,
    dryRun,
    groupId,
    name,
    isRepoMode,
  } = context;
  const layout = getBackendProjectLayout(backendProjectRoot);
  if (layout?.kind === "microservice-project") {
    createMicroserviceUnit(context, layout);
    return;
  }
  const moduleArtifactId = `soar-module-${name}`;
  const implArtifactId = `soar-impl-${name}`;
  const moduleJavaPackage = readOption(
    context.javaPackage,
    process.env.APP_JAVA_PACKAGE,
    `${groupId}.module.${name.split("-").join(".")}`,
  );
  const moduleClassBase = toPascalCase(name);
  const moduleTitle = toTitleCase(name);
  const absoluteImplDir = backendProjectRoot && layout
    ? resolveBackendImplDir(backendProjectRoot, layout, implArtifactId)
    : join(resolve(absoluteTargetDir, "../.."), implArtifactId);

  if (!backendProjectRoot || !layout) {
    throw new Error("`soar create <name> --kind backend` must run inside a backend project that contains pom.xml, apps/, and modules/.");
  }
  if (existsSync(absoluteTargetDir) || existsSync(absoluteImplDir)) {
    throw new Error(`Target module already exists: ${existsSync(absoluteTargetDir) ? absoluteTargetDir : absoluteImplDir}`);
  }

  const rootPomContent = existsSync(join(backendProjectRoot, "pom.xml"))
    ? readFileSync(join(backendProjectRoot, "pom.xml"), "utf-8")
    : "";
  const parentArtifactId = extractProjectCoordinate(rootPomContent, "artifactId") ?? "backend-project";
  const parentVersion = extractProjectCoordinate(rootPomContent, "version") ?? "0.1.0-SNAPSHOT";
  const parentGroupId = extractProjectCoordinate(rootPomContent, "groupId") ?? groupId;

  if (dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would create backend module with:");
    printField("kind", "backend");
    printField("name", name);
    printField("targetDir", absoluteTargetDir);
    printField("javaPackage", moduleJavaPackage);
    printSection("Module structure:", [
      absoluteImplDir,
      absoluteTargetDir,
    ]);
    return;
  }

  mkdirSync(absoluteImplDir, { recursive: true });
  mkdirSync(absoluteTargetDir, { recursive: true });
  try {
    createBackendImplFiles({
      absoluteImplDir,
      implArtifactId,
      javaPackage: moduleJavaPackage,
      moduleClassBase,
      parentArtifactId,
      parentGroupId,
      parentRelativePath: "../../pom.xml",
      parentVersion,
    });
    createBackendModuleFiles({
      absoluteModuleDir: absoluteTargetDir,
      implArtifactId,
      javaPackage: moduleJavaPackage,
      moduleArtifactId,
      moduleClassBase,
      parentArtifactId,
      parentGroupId,
      parentRelativePath: "../../pom.xml",
      parentVersion,
      title: moduleTitle,
    });

    if (layout.kind === "repo") {
      autoRegisterBackendModuleInRepo(backendProjectRoot, resolve(backendProjectRoot, ".."), implArtifactId, moduleArtifactId);
    } else {
      const rootPomPath = join(backendProjectRoot, "pom.xml");
      updateFile(rootPomPath, (content) => {
        let nextContent = content;
        nextContent = insertAfterUnique(
          nextContent,
          "    <modules>\n",
          `        <module>${join(layout.implDir, implArtifactId)}</module>\n`,
          `<module>${join(layout.implDir, implArtifactId)}</module>`,
        );
        nextContent = insertAfterUnique(
          nextContent,
          `        <module>${join(layout.implDir, implArtifactId)}</module>\n`,
          `        <module>${join(layout.modulesDir, moduleArtifactId)}</module>\n`,
          `<module>${join(layout.modulesDir, moduleArtifactId)}</module>`,
        );
        return nextContent;
      });
    }

    const appsDir = join(backendProjectRoot, layout.appsDir);
    if (existsSync(appsDir)) {
      for (const entry of readdirSync(appsDir, { withFileTypes: true })) {
        if (!entry.isDirectory()) {
          continue;
        }
        const appDir = join(appsDir, entry.name);
        const appPomPath = join(appDir, "pom.xml");
        const appConfigPath = join(appDir, "src", "main", "resources", "application.yml");
        if (existsSync(appPomPath)) {
          addDependencyToPomIfMissing(appPomPath, moduleArtifactId, "${project.version}");
        }
        if (existsSync(appConfigPath)) {
          addModuleToApplicationConfigIfMissing(appConfigPath, moduleArtifactId);
        }
      }
    }
  } catch (error) {
    rmSync(absoluteImplDir, { force: true, recursive: true });
    rmSync(absoluteTargetDir, { force: true, recursive: true });
    throw error;
  }

  printSuccessCreated(absoluteTargetDir, "backend module");
  printNextSteps([
    `cd ${backendProjectRoot}`,
    "Review the new impl and module pom.xml files",
    `Verify apps/ now include dependency and config entry for ${moduleArtifactId}`,
    `Run \`mvn -B -ntp -pl modules/${moduleArtifactId} -am test\``,
  ]);
}

function createMicroserviceUnit(context, layout) {
  const {
    absoluteTargetDir,
    backendProjectRoot,
    dryRun,
    groupId,
    moduleName,
    name,
  } = context;
  const inferredSlug = inferBackendProjectSlug(
    backendProjectRoot,
    layout,
    groupId.split(".").filter(Boolean).at(-1) ?? name,
  );
  const slug = resolveProjectSlug(context.slug, process.env.APP_SLUG, inferredSlug);
  const apiArtifactId = `${slug}-${moduleName}-api`;
  const serviceArtifactId = `${slug}-${moduleName}-service`;
  const commonArtifactId = `${slug}-common`;
  const rootPomContent = existsSync(join(backendProjectRoot, "pom.xml"))
    ? readFileSync(join(backendProjectRoot, "pom.xml"), "utf-8")
    : "";
  const parentArtifactId = extractProjectCoordinate(rootPomContent, "artifactId") ?? "backend-project";
  const parentVersion = extractProjectCoordinate(rootPomContent, "version") ?? "0.1.0-SNAPSHOT";
  const parentGroupId = extractProjectCoordinate(rootPomContent, "groupId") ?? groupId;
  const bomArtifactId = readdirSync(join(backendProjectRoot, layout.dependenciesDir), { withFileTypes: true })
    .find((entry) => entry.isDirectory() && entry.name.endsWith("-dependencies-bom"))?.name ?? `${slug}-dependencies-bom`;
  const apiJavaPackage = readOption(
    context.javaPackage,
    process.env.APP_JAVA_PACKAGE,
    `${groupId}.${name.split("-").join(".")}.api`,
  );
  const serviceJavaPackage = `${groupId}.${name.split("-").join(".")}`;
  const serviceTitle = toTitleCase(moduleName);
  const serviceClassBase = toPascalCase(moduleName);
  const absoluteApiDir = join(backendProjectRoot, layout.sharedDir, apiArtifactId);

  if (!backendProjectRoot || !layout) {
    throw new Error("`soar create <name> --kind backend` must run inside a backend project.");
  }
  if (existsSync(absoluteTargetDir) || existsSync(absoluteApiDir)) {
    throw new Error(`Target service already exists: ${existsSync(absoluteTargetDir) ? absoluteTargetDir : absoluteApiDir}`);
  }

  if (dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would create backend service with:");
    printField("kind", "backend");
    printField("name", name);
    printField("targetDir", absoluteTargetDir);
    printField("javaPackage", serviceJavaPackage);
    printSection("Service structure:", [
      absoluteApiDir,
      absoluteTargetDir,
    ]);
    return;
  }

  mkdirSync(absoluteApiDir, { recursive: true });
  mkdirSync(absoluteTargetDir, { recursive: true });
  try {
    createProjectApiModule({
      absoluteApiDir,
      artifactId: apiArtifactId,
      javaPackage: apiJavaPackage,
      commonArtifactId,
      serviceClassBase,
      serviceTitle,
      parentArtifactId,
      parentGroupId,
      parentVersion,
      bomArtifactId,
    });
    createProjectServiceModule({
      absoluteServiceDir: absoluteTargetDir,
      artifactId: serviceArtifactId,
      javaPackage: serviceJavaPackage,
      apiJavaPackage,
      apiArtifactId,
      commonArtifactId,
      frameworkBasePath: `/framework/${name}`,
      moduleName,
      name,
      owner: readOption(context.owner, process.env.APP_OWNER, "framework-team"),
      serviceClassBase,
      serviceTitle,
      parentArtifactId,
      parentGroupId,
      parentVersion,
      bomArtifactId,
    });
    const rootPomPath = join(backendProjectRoot, "pom.xml");
    updateFile(rootPomPath, (content) => {
      let nextContent = content;
      nextContent = insertModuleIntoPom(nextContent, join(layout.sharedDir, apiArtifactId), layout.sharedDir);
      nextContent = insertModuleIntoPom(nextContent, join(layout.servicesDir, serviceArtifactId), layout.servicesDir);
      return nextContent;
    });
  } catch (error) {
    rmSync(absoluteApiDir, { force: true, recursive: true });
    rmSync(absoluteTargetDir, { force: true, recursive: true });
    throw error;
  }

  printSuccessCreated(absoluteTargetDir, "backend service");
  printNextSteps([
    `cd ${backendProjectRoot}`,
    "Review the new API contract and service modules",
    `Run \`mvn -B -ntp -pl shared/${apiArtifactId},svcs/${serviceArtifactId} -am test\``,
  ]);
}

export function createApp(rawOptions = {}) {
  const { cwd, dryRun, frameworkVersion } = createBaseContext(rawOptions);
  const kind = normalizeKind(rawOptions.kind ?? process.env.APP_KIND ?? "business");
  const workspaceRoot = findWorkspaceRoot(cwd);
  const repoRoot = findSoarRepoRoot(cwd);
  const bootRoot = resolveBootRoot(cwd, repoRoot);
  const backendProjectRoot = findBackendProjectRoot(cwd) ?? bootRoot;
  const name = readOption(rawOptions.name, process.env.APP_NAME, "");

  if (!name) {
    throw new Error("Missing app name. Use <app-name>, --name <app-name> or set APP_NAME.");
  }
  if (kind === "db") {
    throw new Error("`soar create --kind db` is not supported. Use `soar init --kind db`.");
  }
  if (!/^[a-z0-9-]+$/.test(name)) {
    throw new Error("APP_NAME must match ^[a-z0-9-]+$.");
  }
  if (kind === "host" && typeof rawOptions.frameworkBasePath === "string") {
    throw new Error("--framework-base-path is only supported for business, backend, and backend-app.");
  }
  if (kind === "host" && typeof rawOptions.company === "string") {
    throw new Error("--company is only supported for business apps.");
  }
  if ((kind === "backend" || kind === "backend-app") && typeof rawOptions.company === "string") {
    throw new Error("--company is only supported for business apps.");
  }
  if (
    kind !== "backend" &&
    kind !== "backend-app" &&
    (typeof rawOptions.artifactId === "string" ||
      typeof rawOptions.module === "string" ||
      typeof rawOptions.owner === "string" ||
      typeof rawOptions.javaPackage === "string" ||
      typeof rawOptions.groupId === "string" ||
      typeof rawOptions.appVersion === "string" ||
      rawOptions.multiModule === true ||
      rawOptions.multiModule === false ||
      rawOptions.autoRegister === true ||
      rawOptions.autoRegister === false)
  ) {
    throw new Error("--artifact-id, --module, --owner, --java-package, --group-id, --app-version, --multi-module, --no-multi-module, --auto-register and --no-auto-register are only supported for backend apps.");
  }
  if (
    kind !== "backend" &&
    kind !== "backend-app" &&
    typeof rawOptions.slug === "string"
  ) {
    throw new Error("--slug is only supported for backend init/create flows.");
  }

  const artifactId = readOption(
    rawOptions.artifactId,
    process.env.APP_ARTIFACT_ID,
    kind === "backend" ? `soar-module-${name}` : name,
  );
  const targetDir = readOption(
    rawOptions.targetDir,
    process.env.APP_TARGET_DIR,
    kind === "backend-app"
      ? resolveDefaultBackendTargetDir(cwd, repoRoot, artifactId)
      : kind === "backend"
        ? resolveDefaultBackendModuleTargetDir(cwd, backendProjectRoot, name)
      : resolveDefaultTargetDir(name, cwd, workspaceRoot),
  );

  const absoluteTargetDir = kind === "backend" || kind === "backend-app"
    ? resolveTargetDir(targetDir, cwd)
    : resolve(cwd, targetDir);
  const workspaceTarget = isWorkspaceTarget(absoluteTargetDir, workspaceRoot);
  if (existsSync(absoluteTargetDir)) {
    throw new Error(`Target directory already exists: ${absoluteTargetDir}`);
  }

  if (kind === "backend") {
    const backendProjectPomGroupId = backendProjectRoot && existsSync(join(backendProjectRoot, "pom.xml"))
      ? (extractProjectCoordinate(readFileSync(join(backendProjectRoot, "pom.xml"), "utf-8"), "groupId") ?? "com.soar")
      : "com.soar";
    createBackendModule({
      absoluteTargetDir,
      backendProjectRoot,
      dryRun,
      groupId: readOption(
        rawOptions.groupId,
        process.env.APP_GROUP_ID,
        backendProjectPomGroupId,
      ),
      isRepoMode: backendProjectRoot === bootRoot,
      javaPackage: rawOptions.javaPackage,
      moduleName: resolveModuleName(rawOptions.module, process.env.APP_MODULE, name),
      name,
      slug: rawOptions.slug,
    });
    return;
  }

  if (kind === "backend-app") {
    throw new Error("`soar create <name> --kind backend-app` has moved to `soar init <name> --kind backend-app`.");
  }

  const titleFallback = kind === "host" ? toTitleCase(name) : `${toTitleCase(name)} App`;
  const context = {
    absoluteTargetDir,
    company: readOption(rawOptions.company, process.env.APP_COPYRIGHT_COMPANY, "Your Company"),
    cwd,
    dryRun,
    frameworkBasePath: readOption(
      rawOptions.frameworkBasePath,
      process.env.APP_FRAMEWORK_BASE_PATH,
      `/framework/${name}`,
    ),
    frameworkVersion,
    kind,
    name,
    targetDir,
    templateRoot: resolveTemplateRoot(workspaceRoot),
    title: readOption(rawOptions.title, process.env.APP_TITLE, titleFallback),
    workspaceTarget,
  };

  if (kind === "host") {
    createHostApp(context);
    return;
  }
  createBusinessApp(context);
}

function createSystemApp(context) {
  const {
    absoluteTargetDir,
    dryRun,
    frameworkVersion,
    name,
    silent,
    targetDir,
    templateRoot,
    useWorkspaceFrameworkDeps,
  } = context;

  if (dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would create system app from template with:");
    printField("kind", "system");
    printField("name", name);
    printField("targetDir", absoluteTargetDir);
    printField("dependencyMode", useWorkspaceFrameworkDeps ? "workspace" : "published-package");
    if (!useWorkspaceFrameworkDeps) {
      printField("frameworkVersion", frameworkVersion);
    }
    printField("copied entries", TEMPLATE_ENTRIES.system.join(", "));
    return;
  }

  mkdirSync(absoluteTargetDir, { recursive: true });
  try {
    const templateDir = join(templateRoot, "system-app");
    for (const entry of TEMPLATE_ENTRIES.system) {
      copyTemplateEntry(templateDir, absoluteTargetDir, entry);
    }

    const packageJsonPath = join(absoluteTargetDir, "package.json");
    const packageJson = JSON.parse(readFileSync(packageJsonPath, "utf-8"));
    packageJson.name = name;
    packageJson.private = true;
    updateSoarDependencies(packageJson, useWorkspaceFrameworkDeps, frameworkVersion);
    writeFileSync(packageJsonPath, JSON.stringify(packageJson, null, 2) + "\n", "utf-8");

    const replacements = [
      ["Soar System App", `${name} system app`],
    ];
    replaceAll(join(absoluteTargetDir, "index.html"), replacements);
  } catch (error) {
    rmSync(absoluteTargetDir, { force: true, recursive: true });
    throw error;
  }

  if (!silent) {
    printSuccessCreated(absoluteTargetDir, "templates/system-app");
    printNextSteps([
      `cd ${targetDir}`,
      "Review src/views and src/core/initData.ts",
      "Review vite.config.js and package.json",
    ]);
  }
}

export async function createWorkspace(rawOptions = {}) {
  const { cwd, dryRun, frameworkVersion } = createBaseContext(rawOptions);
  const kind = normalizeKind(rawOptions.kind ?? process.env.APP_KIND ?? "business");
  const projectName = readOption(rawOptions.name, process.env.APP_NAME, "");
  const projectTitle = readOption(
    rawOptions.title,
    process.env.APP_TITLE,
    projectName ? toTitleCase(projectName) : "",
  );
  const targetDir = readOption(rawOptions.targetDir, process.env.APP_TARGET_DIR, projectName);

  if (!projectName && kind !== "db") {
    throw new Error("Missing project name. Use <project-name> or --name <project-name>.");
  }
  if (projectName && !/^[a-z0-9-]+$/.test(projectName)) {
    throw new Error("PROJECT_NAME must match ^[a-z0-9-]+$.");
  }
  const projectSlug = projectName ? resolveProjectSlug(rawOptions.slug, process.env.APP_SLUG, projectName) : "";
  if (
    kind !== "backend" &&
    kind !== "backend-app" &&
    kind !== "db" &&
    (
      typeof rawOptions.frameworkBasePath === "string" ||
      typeof rawOptions.artifactId === "string" ||
      typeof rawOptions.module === "string" ||
      typeof rawOptions.owner === "string" ||
      typeof rawOptions.javaPackage === "string" ||
      typeof rawOptions.groupId === "string" ||
      typeof rawOptions.appVersion === "string" ||
      typeof rawOptions.slug === "string" ||
      rawOptions.autoRegister === true ||
      rawOptions.autoRegister === false
    )
  ) {
    throw new Error("--framework-base-path, --artifact-id, --module, --owner, --java-package, --group-id, --app-version, --slug, --auto-register and --no-auto-register are only supported for `soar init --kind backend` or `--kind backend-app`.");
  }
  if (
    kind !== "db" &&
    (
      typeof rawOptions.profile === "string" ||
      typeof rawOptions.url === "string" ||
      typeof rawOptions.username === "string" ||
      typeof rawOptions.password === "string" ||
      typeof rawOptions.driverClassName === "string" ||
      rawOptions.withData === true ||
      rawOptions.schemaOnly === true
    )
  ) {
    throw new Error("--profile, --url, --username, --password, --driver-class-name, --with-data and --schema-only are only supported for `soar init --kind db`.");
  }
  if (kind === "backend" && typeof rawOptions.company === "string") {
    throw new Error("--company is only supported for frontend workspace init.");
  }
  if (kind === "backend-app" && typeof rawOptions.slug === "string") {
    throw new Error("--slug is fixed to `soar` for `soar init --kind backend-app` and should not be provided.");
  }
  if (kind !== "backend" && kind !== "backend-app" && kind !== "db" && typeof rawOptions.kind === "string" && kind !== "business") {
    throw new Error("`soar init` only supports frontend workspace init, `--kind backend`, `--kind backend-app`, or `--kind db`.");
  }

  if (kind === "db") {
    await initDatabase(rawOptions, { cwd, dryRun, frameworkVersion });
    return;
  }

  const absoluteTargetDir = resolveTargetDir(targetDir, cwd);
  if (existsSync(absoluteTargetDir)) {
    throw new Error(`Target directory already exists: ${absoluteTargetDir}`);
  }

  const templateRoot = resolveTemplateRoot(findWorkspaceRoot(cwd));

  if (kind === "backend") {
    const projectModuleName = resolveModuleName(
      rawOptions.module,
      process.env.APP_MODULE,
      deriveProjectNaming(projectName).subsystem,
    );
    createGeneratedBackendProject({
      absoluteTargetDir,
      dryRun,
      frameworkBasePath: readOption(
        rawOptions.frameworkBasePath,
        process.env.APP_FRAMEWORK_BASE_PATH,
        `/framework/${projectName}`,
      ),
      frameworkVersion,
      groupId: readOption(rawOptions.groupId, process.env.APP_GROUP_ID, `com.soar.${projectSlug}`),
      moduleName: projectModuleName,
      moduleJavaPackage: readOption(rawOptions.javaPackage, process.env.APP_JAVA_PACKAGE, `com.soar.${projectSlug}`),
      name: projectName,
      owner: readOption(rawOptions.owner, process.env.APP_OWNER, "framework-team"),
      projectSlug,
      targetDir,
      title: projectTitle || `Soar ${toTitleCase(projectName)}`,
      version: readOption(rawOptions.appVersion, process.env.APP_VERSION, "0.1.0-SNAPSHOT"),
    });
    return;
  }

  if (kind === "backend-app") {
    const moduleName = resolveModuleName(
      rawOptions.module,
      process.env.APP_MODULE,
      deriveProjectNaming(projectName).subsystem,
    );
    const autoRegister = false;
    const multiModule = rawOptions.multiModule ?? (
      process.env.APP_MULTI_MODULE === "0" || process.env.APP_MULTI_MODULE === "false"
        ? false
        : process.env.APP_MULTI_MODULE === "1" || process.env.APP_MULTI_MODULE === "true"
          ? true
          : false
    );
    if (multiModule) {
      throw new Error("`soar init <name> --kind backend-app` only supports single-app bootstrap. Remove `--multi-module`.");
    }
    createBackendApp({
      absoluteTargetDir,
      appVersion: readOption(rawOptions.appVersion, process.env.APP_VERSION, "0.1.0-SNAPSHOT"),
      artifactId: readOption(rawOptions.artifactId, process.env.APP_ARTIFACT_ID, projectName),
      autoRegister,
      backendProjectRoot: null,
      bootRoot: null,
      dryRun,
      frameworkBasePath: readOption(
        rawOptions.frameworkBasePath,
        process.env.APP_FRAMEWORK_BASE_PATH,
        `/framework/${projectName}`,
      ),
      frameworkVersion,
      groupId: readOption(
        rawOptions.groupId,
        process.env.APP_GROUP_ID,
        readOption(
          rawOptions.javaPackage,
          process.env.APP_JAVA_PACKAGE,
          `com.soar.${moduleName.split("-").join(".")}`,
        ),
      ),
      javaPackage: readOption(
        rawOptions.javaPackage,
        process.env.APP_JAVA_PACKAGE,
        `com.soar.${moduleName.split("-").join(".")}`,
      ),
      moduleName,
      multiModule: false,
      name: projectName,
      owner: readOption(rawOptions.owner, process.env.APP_OWNER, "framework-team"),
      repoRoot: null,
      targetDir,
      title: readOption(rawOptions.title, process.env.APP_TITLE, toTitleCase(projectName)),
    });
    return;
  }

  if (dryRun) {
    console.log(colorize("[dry-run]", "magenta", { bold: true }) + " Would create workspace from template with:");
    printField("kind", "workspace");
    printField("name", projectName);
    printField("title", projectTitle);
    printField("targetDir", absoluteTargetDir);
    printField("frameworkVersion", frameworkVersion);
    printField("copied entries", TEMPLATE_ENTRIES.workspaceRoot.join(", "));
    printSection("Workspace structure:", [
      `${projectName}/`,
      "apps/main",
      "apps/system",
      "packages",
      "package.json",
      "pnpm-workspace.yaml",
    ]);
    return;
  }

  mkdirSync(absoluteTargetDir, { recursive: true });
  try {
    const rootTemplateDir = join(templateRoot, "workspace-root");
    for (const entry of TEMPLATE_ENTRIES.workspaceRoot) {
      copyTemplateEntry(rootTemplateDir, absoluteTargetDir, entry);
    }

    rewriteWorkspaceRootPackageJson(join(absoluteTargetDir, "package.json"), {
      projectName,
    });
    replaceAll(join(absoluteTargetDir, "README.md"), [
      ["Soar Workspace Project", projectTitle],
    ]);

    createHostApp({
      absoluteTargetDir: join(absoluteTargetDir, "apps", "main"),
      dryRun: false,
      frameworkVersion,
      name: "main",
      silent: true,
      targetDir: join(targetDir, "apps", "main"),
      templateRoot,
      title: projectTitle,
      workspaceTarget: true,
      useWorkspaceFrameworkDeps: false,
    });

    createSystemApp({
      absoluteTargetDir: join(absoluteTargetDir, "apps", "system"),
      dryRun: false,
      frameworkVersion,
      name: "system",
      silent: true,
      targetDir: join(targetDir, "apps", "system"),
      templateRoot,
      useWorkspaceFrameworkDeps: false,
    });
  } catch (error) {
    rmSync(absoluteTargetDir, { force: true, recursive: true });
    throw error;
  }

  printSuccessCreated(absoluteTargetDir, "templates/workspace-root");
  printSection("Workspace structure:", [
    `${targetDir}/apps/main`,
    `${targetDir}/apps/system`,
    `${targetDir}/packages`,
  ]);
  printNextSteps([
    `cd ${targetDir}`,
    `Configure your npm registry and install @soar/* version ${frameworkVersion}`,
    "Run `corepack pnpm install`",
    "Run `corepack pnpm dev:all`",
  ]);
}

export function runCreateApp(rawOptions = {}) {
  try {
    createApp(rawOptions);
  } catch (error) {
    console.error(colorize("Error:", "red", { bold: true }), error instanceof Error ? error.message : String(error));
    process.exit(1);
  }
}

export async function runCreateWorkspace(rawOptions = {}) {
  try {
    await createWorkspace(rawOptions);
  } catch (error) {
    console.error(colorize("Error:", "red", { bold: true }), error instanceof Error ? error.message : String(error));
    process.exit(1);
  }
}

export function printCreateHelp() {
  console.log(colorize("Usage:", "cyan", { bold: true }));
  console.log("  soar create <app-name> [options]");
  console.log("  soar init <project-name> [options]");
  console.log("  soar init --kind db [options]");
  console.log("");
  console.log(colorize("Options:", "cyan", { bold: true }));
  console.log("  --kind <business|host|backend|backend-app|db>");
  console.log("  --target-dir <path>");
  console.log("  --title <text>");
  console.log("  --slug <name>                  backend init/create only");
  console.log("  --module <name>                backend init/create only");
  console.log("  --framework-version <semver>");
  console.log("  --framework-base-path <path>   business/backend/backend-app");
  console.log("  --company <text>               business only");
  console.log("  --artifact-id <name>           backend-app only");
  console.log("  --owner <team>                 backend/backend-app");
  console.log("  --java-package <package>       backend/backend-app");
  console.log("  --group-id <group>             backend/backend-app");
  console.log("  --app-version <semver>         backend init/backend-app");
  console.log("  --multi-module                 backend-app only");
  console.log("  --no-multi-module              backend-app only");
  console.log("  --auto-register                backend-app only");
  console.log("  --no-auto-register             backend-app only");
  console.log("  --profile <name>               db init only");
  console.log("  --url <jdbc-url>               db init only");
  console.log("  --username <name>              db init only");
  console.log("  --password <secret>            db init only");
  console.log("  --driver-class-name <class>    db init only");
  console.log("  --with-data                    db init only");
  console.log("  --schema-only                  db init only");
  console.log("  --dry-run");
}
