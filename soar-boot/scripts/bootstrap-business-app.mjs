import {cpSync, existsSync, mkdirSync, readFileSync, renameSync, rmSync, writeFileSync} from "node:fs";
import {dirname, isAbsolute, join, resolve} from "node:path";

const bootRoot = resolve(new URL("..", import.meta.url).pathname);
const repoRoot = resolve(bootRoot, "..");
const templateDir = join(bootRoot, "apps", "soar-example-app");
const DEFAULT_FRAMEWORK_VERSION = "1.0.0";
const DEFAULT_BOOT_PARENT_VERSION = "3.3.4";
const DEFAULT_APP_VERSION = "0.1.0-SNAPSHOT";

const TEMPLATE_ENTRIES = [
  "pom.xml",
  "src/main/java",
  "src/main/resources",
  "src/test/java",
];

function parseArgs(argv) {
  const options = {};
  for (let index = 0; index < argv.length; index += 1) {
    const token = argv[index];
    switch (token) {
      case "--name":
        options.name = argv[index + 1];
        index += 1;
        break;
      case "--artifact-id":
        options.artifactId = argv[index + 1];
        index += 1;
        break;
      case "--title":
        options.title = argv[index + 1];
        index += 1;
        break;
      case "--owner":
        options.owner = argv[index + 1];
        index += 1;
        break;
      case "--framework-base-path":
        options.frameworkBasePath = argv[index + 1];
        index += 1;
        break;
      case "--java-package":
        options.javaPackage = argv[index + 1];
        index += 1;
        break;
      case "--target-dir":
        options.targetDir = argv[index + 1];
        index += 1;
        break;
      case "--framework-version":
        options.frameworkVersion = argv[index + 1];
        index += 1;
        break;
      case "--group-id":
        options.groupId = argv[index + 1];
        index += 1;
        break;
      case "--app-version":
        options.appVersion = argv[index + 1];
        index += 1;
        break;
      case "--dry-run":
        options.dryRun = true;
        break;
      case "--auto-register":
        options.autoRegister = true;
        break;
      case "--no-auto-register":
        options.autoRegister = false;
        break;
      default:
        throw new Error(`Unsupported argument: ${token}`);
    }
  }
  return options;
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

function toPascalCase(value) {
  return value
    .split(/[-._]/)
    .filter(Boolean)
    .map((segment) => segment.charAt(0).toUpperCase() + segment.slice(1))
    .join("");
}

function ensureDir(path) {
  mkdirSync(dirname(path), {recursive: true});
}

function replaceAll(filePath, replacements) {
  let content = readFileSync(filePath, "utf-8");
  for (const [searchValue, replaceValue] of replacements) {
    content = content.split(searchValue).join(replaceValue);
  }
  writeFileSync(filePath, content, "utf-8");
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

function updateFile(filePath, updater) {
  const content = readFileSync(filePath, "utf-8");
  const nextContent = updater(content);
  if (nextContent !== content) {
    writeFileSync(filePath, nextContent, "utf-8");
  }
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

function autoRegisterApp(relativeTargetDir, controllerTestClassName) {
  const pomPath = join(bootRoot, "pom.xml");
  const makefilePath = join(repoRoot, "Makefile");
  const pomEntry = `                <module>${relativeTargetDir}</module>\n`;
  const moduleAnchor = "                <module>apps/soar-example-app</module>\n";

  updateFile(pomPath, (content) => insertAfterUnique(content, moduleAnchor, pomEntry, pomEntry.trim()));
  updateFile(makefilePath, (content) => {
    let nextContent = content;
    nextContent = appendBeforeUnique(
      nextContent,
      "apps/soar-example-app",
      " -am validate",
      `,${relativeTargetDir}`,
      `boot-skeleton-validate:\n\tcd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-core,kernel/soar-kernel-api,starters/soar-starter-web,starters/soar-starter-auth,starters/soar-starter-cache,starters/soar-starter-db,starters/soar-starter-file,starters/soar-starter-observability,modules/soar-module-system,modules/soar-module-job,modules/soar-module-gpt,apps/soar-admin-app,apps/soar-example-app,${relativeTargetDir} -am validate`,
    );
    nextContent = appendBeforeUnique(
      nextContent,
      "apps/soar-example-app",
      " -am -Dtest=SoarAdminAppControllerIT,SoarExampleAppControllerIT",
      `,${relativeTargetDir}`,
      `boot-app-contract-test:\n\tcd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl apps/soar-admin-app,apps/soar-example-app,${relativeTargetDir} -am -Dtest=SoarAdminAppControllerIT,SoarExampleAppControllerIT`,
    );
    nextContent = appendBeforeUnique(
      nextContent,
      "SoarAdminAppControllerIT,SoarExampleAppControllerIT",
      " -Dsurefire.failIfNoSpecifiedTests=false",
      `,${controllerTestClassName}`,
      `-Dtest=SoarAdminAppControllerIT,SoarExampleAppControllerIT,${controllerTestClassName}`,
    );
    nextContent = appendBeforeUnique(
      nextContent,
      "apps/soar-example-app",
      " -am spring-boot:build-image -DskipTests",
      `,${relativeTargetDir}`,
      `boot-app-image:\n\tcd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl apps/soar-admin-app,apps/soar-example-app,${relativeTargetDir} -am spring-boot:build-image -DskipTests`,
    );
    return nextContent;
  });
}

function resolveTargetDir(targetDir) {
  if (isAbsolute(targetDir)) {
    return targetDir;
  }
  return resolve(bootRoot, targetDir);
}

function rewritePomForExternalConsumer(pomPath, {
  artifactId,
  appVersion,
  frameworkVersion,
  groupId,
}) {
  const springBootParent = `    <parent>\n        <groupId>org.springframework.boot</groupId>\n        <artifactId>spring-boot-starter-parent</artifactId>\n        <version>${DEFAULT_BOOT_PARENT_VERSION}</version>\n        <relativePath/>\n    </parent>\n\n    <groupId>${groupId}</groupId>\n    <artifactId>${artifactId}</artifactId>\n    <version>${appVersion}</version>\n`;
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

function main() {
  const args = parseArgs(process.argv.slice(2));
  const name = readOption(args.name, process.env.APP_NAME, "");
  if (!name) {
    throw new Error("Missing app name. Use --name <app-name> or set APP_NAME.");
  }
  if (!/^[a-z0-9-]+$/.test(name)) {
    throw new Error("APP_NAME must match ^[a-z0-9-]+$.");
  }

  const pascalName = toPascalCase(name);
  const artifactId = readOption(args.artifactId, process.env.APP_ARTIFACT_ID, `soar-${name}-app`);
  const title = readOption(args.title, process.env.APP_TITLE, `Soar ${toTitleCase(name)} App`);
  const owner = readOption(args.owner, process.env.APP_OWNER, "framework-team");
  const frameworkBasePath = readOption(
    args.frameworkBasePath,
    process.env.APP_FRAMEWORK_BASE_PATH,
    `/framework/${name}`,
  );
  const frameworkVersion = readOption(
    args.frameworkVersion,
    process.env.APP_FRAMEWORK_VERSION,
    DEFAULT_FRAMEWORK_VERSION,
  );
  const javaPackage = readOption(
    args.javaPackage,
    process.env.APP_JAVA_PACKAGE,
    `com.soar.framework.${name.split("-").join(".")}`,
  );
  const groupId = readOption(
    args.groupId,
    process.env.APP_GROUP_ID,
    javaPackage,
  );
  const appVersion = readOption(
    args.appVersion,
    process.env.APP_VERSION,
    DEFAULT_APP_VERSION,
  );
  const targetDir = readOption(
    args.targetDir,
    process.env.APP_TARGET_DIR,
    join("apps", artifactId),
  );
  const dryRun =
    args.dryRun === true ||
    process.env.APP_DRY_RUN === "1" ||
    process.env.APP_DRY_RUN === "true";
  const absoluteTargetDir = resolveTargetDir(targetDir);
  const relativeTargetDir = absoluteTargetDir.startsWith(`${bootRoot}/`)
    ? absoluteTargetDir.slice(bootRoot.length + 1)
    : null;
  const externalConsumerTarget = relativeTargetDir === null;
  const defaultAutoRegister = relativeTargetDir?.startsWith("apps/") ?? false;
  const autoRegister = args.autoRegister ?? (
    process.env.APP_AUTO_REGISTER === "0" || process.env.APP_AUTO_REGISTER === "false"
      ? false
      : process.env.APP_AUTO_REGISTER === "1" || process.env.APP_AUTO_REGISTER === "true"
        ? true
        : defaultAutoRegister
  );

  if (!artifactId.startsWith("soar-") || !artifactId.endsWith("-app")) {
    throw new Error("APP_ARTIFACT_ID should look like 'soar-<name>-app'.");
  }
  if (!frameworkBasePath.startsWith("/")) {
    throw new Error("APP_FRAMEWORK_BASE_PATH must start with '/'.");
  }
  if (!/^([a-z_][a-z0-9_]*)(\.[a-z_][a-z0-9_]*)+$/.test(javaPackage)) {
    throw new Error("APP_JAVA_PACKAGE must be a dotted Java package, e.g. com.soar.framework.crm.sales.");
  }

  if (existsSync(absoluteTargetDir)) {
    throw new Error(`Target directory already exists: ${absoluteTargetDir}`);
  }

  const applicationClassName = `Soar${pascalName}Application`;
  const controllerClassName = `Soar${pascalName}AppController`;
  const controllerTestClassName = `Soar${pascalName}AppControllerIT`;
  const packagePath = javaPackage.split(".").join("/");

  if (dryRun) {
    console.log("[dry-run] Would create backend app from template with:");
    console.log(`- name: ${name}`);
    console.log(`- artifactId: ${artifactId}`);
    console.log(`- title: ${title}`);
    console.log(`- owner: ${owner}`);
    console.log(`- frameworkBasePath: ${frameworkBasePath}`);
    console.log(`- javaPackage: ${javaPackage}`);
    console.log(`- groupId: ${groupId}`);
    console.log(`- appVersion: ${appVersion}`);
    console.log(`- targetDir: ${absoluteTargetDir}`);
    console.log(`- autoRegister: ${autoRegister}`);
    console.log(`- dependencyMode: ${externalConsumerTarget ? "published-artifact" : "reactor"}`);
    if (externalConsumerTarget) {
      console.log(`- frameworkVersion: ${frameworkVersion}`);
    }
    console.log(`- copied entries: ${TEMPLATE_ENTRIES.join(", ")}`);
    return;
  }

  mkdirSync(absoluteTargetDir, {recursive: true});
  try {
    for (const entry of TEMPLATE_ENTRIES) {
      cpSync(join(templateDir, entry), join(absoluteTargetDir, entry), {recursive: true});
    }

    const oldMainDir = join(absoluteTargetDir, "src", "main", "java", "com", "yzkf", "framework", "example");
    const oldTestDir = join(absoluteTargetDir, "src", "test", "java", "com", "yzkf", "framework", "example");
    const newMainDir = join(absoluteTargetDir, "src", "main", "java", packagePath);
    const newTestDir = join(absoluteTargetDir, "src", "test", "java", packagePath);
    ensureDir(newMainDir);
    ensureDir(newTestDir);
    renameSync(oldMainDir, newMainDir);
    renameSync(oldTestDir, newTestDir);

    const mainApplicationPath = join(newMainDir, "SoarExampleApplication.java");
    const controllerPath = join(newMainDir, "web", "SoarExampleAppController.java");
    const testPath = join(newTestDir, "web", "SoarExampleAppControllerIT.java");
    const renamedApplicationPath = join(newMainDir, `${applicationClassName}.java`);
    const renamedControllerPath = join(newMainDir, "web", `${controllerClassName}.java`);
    const renamedTestPath = join(newTestDir, "web", `${controllerTestClassName}.java`);
    renameSync(mainApplicationPath, renamedApplicationPath);
    renameSync(controllerPath, renamedControllerPath);
    renameSync(testPath, renamedTestPath);

    const replacements = [
      ["soar-example-app", artifactId],
      ["Soar Example App", title],
      ["framework-team", owner],
      ["/framework/example", frameworkBasePath],
      ["framework-example", name],
      ["com.soar.framework.example", javaPackage],
      ["SoarExampleApplication", applicationClassName],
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

    if (autoRegister && relativeTargetDir) {
      autoRegisterApp(relativeTargetDir, controllerTestClassName);
    }
  } catch (error) {
    rmSync(absoluteTargetDir, {force: true, recursive: true});
    throw error;
  }

  console.log(`Created ${absoluteTargetDir} from apps/soar-example-app`);
  if (autoRegister && relativeTargetDir) {
    console.log(`Auto-registered ${relativeTargetDir} into framework-v2-skeleton, boot-app-contract-test, and boot-app-image`);
  }
  console.log("Next steps:");
  console.log(`1. Review ${join(absoluteTargetDir, "pom.xml")}`);
  console.log("2. Review src/main/resources/application*.yml");
  if (autoRegister && relativeTargetDir) {
    console.log("3. Run the root boot lanes to validate the generated app wiring");
    console.log(
      `4. Run \`cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl ${relativeTargetDir} -am test\``,
    );
  } else if (relativeTargetDir) {
    console.log("3. Add the new module to the framework-v2-skeleton profile and any root verification lanes you want it in");
    console.log(
      `4. Run \`cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl ${relativeTargetDir} -am test\``,
    );
  } else {
    console.log(`3. Publish or configure access to com.soar:soar-* version ${frameworkVersion}`);
    console.log("4. Run `mvn -B -ntp test` from the generated project after configuring your Maven repository credentials");
  }
}

main();
