#!/usr/bin/env node

import { printCreateHelp, runCreateApp, runCreateWorkspace } from "./scaffold-core.mjs";

function parseCreateArgs(argv) {
  const options = {};
  let name = "";

  for (let index = 0; index < argv.length; index += 1) {
    const token = argv[index];
    if (token === "--") {
      continue;
    }
    switch (token) {
      case "--name":
        options.name = argv[index + 1];
        index += 1;
        break;
      case "--kind":
        options.kind = argv[index + 1];
        index += 1;
        break;
      case "--title":
        options.title = argv[index + 1];
        index += 1;
        break;
      case "--slug":
        options.slug = argv[index + 1];
        index += 1;
        break;
      case "--module":
        options.module = argv[index + 1];
        index += 1;
        break;
      case "--artifact-id":
        options.artifactId = argv[index + 1];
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
      case "--company":
        options.company = argv[index + 1];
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
      case "--profile":
        options.profile = argv[index + 1];
        index += 1;
        break;
      case "--url":
        options.url = argv[index + 1];
        index += 1;
        break;
      case "--username":
        options.username = argv[index + 1];
        index += 1;
        break;
      case "--password":
        options.password = argv[index + 1];
        index += 1;
        break;
      case "--driver-class-name":
        options.driverClassName = argv[index + 1];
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
      case "--auto-register":
        options.autoRegister = true;
        break;
      case "--no-auto-register":
        options.autoRegister = false;
        break;
      case "--multi-module":
        options.multiModule = true;
        break;
      case "--no-multi-module":
        options.multiModule = false;
        break;
      case "--dry-run":
        options.dryRun = true;
        break;
      case "--with-data":
        options.withData = true;
        break;
      case "--schema-only":
        options.schemaOnly = true;
        break;
      case "--help":
      case "-h":
        options.help = true;
        break;
      default:
        if (token.startsWith("--kind=")) {
          options.kind = token.slice("--kind=".length);
          break;
        }
        if (token.startsWith("--title=")) {
          options.title = token.slice("--title=".length);
          break;
        }
        if (token.startsWith("--slug=")) {
          options.slug = token.slice("--slug=".length);
          break;
        }
        if (token.startsWith("--module=")) {
          options.module = token.slice("--module=".length);
          break;
        }
        if (token.startsWith("--artifact-id=")) {
          options.artifactId = token.slice("--artifact-id=".length);
          break;
        }
        if (token.startsWith("--owner=")) {
          options.owner = token.slice("--owner=".length);
          break;
        }
        if (token.startsWith("--framework-base-path=")) {
          options.frameworkBasePath = token.slice("--framework-base-path=".length);
          break;
        }
        if (token.startsWith("--java-package=")) {
          options.javaPackage = token.slice("--java-package=".length);
          break;
        }
        if (token.startsWith("--company=")) {
          options.company = token.slice("--company=".length);
          break;
        }
        if (token.startsWith("--target-dir=")) {
          options.targetDir = token.slice("--target-dir=".length);
          break;
        }
        if (token.startsWith("--framework-version=")) {
          options.frameworkVersion = token.slice("--framework-version=".length);
          break;
        }
        if (token.startsWith("--profile=")) {
          options.profile = token.slice("--profile=".length);
          break;
        }
        if (token.startsWith("--url=")) {
          options.url = token.slice("--url=".length);
          break;
        }
        if (token.startsWith("--username=")) {
          options.username = token.slice("--username=".length);
          break;
        }
        if (token.startsWith("--password=")) {
          options.password = token.slice("--password=".length);
          break;
        }
        if (token.startsWith("--driver-class-name=")) {
          options.driverClassName = token.slice("--driver-class-name=".length);
          break;
        }
        if (token.startsWith("--group-id=")) {
          options.groupId = token.slice("--group-id=".length);
          break;
        }
        if (token.startsWith("--app-version=")) {
          options.appVersion = token.slice("--app-version=".length);
          break;
        }
        if (token.startsWith("--name=")) {
          options.name = token.slice("--name=".length);
          break;
        }
        if (!token.startsWith("--") && !name) {
          name = token;
          break;
        }
        throw new Error(`Unsupported argument: ${token}`);
    }
  }

  if (!options.name && name) {
    options.name = name;
  }
  return options;
}

async function main() {
  const [command, ...restArgs] = process.argv.slice(2);

  if (!command || command === "--help" || command === "-h") {
    printCreateHelp();
    return;
  }

  if (command !== "create" && command !== "init") {
    throw new Error(`Unsupported command: ${command}`);
  }

  const options = parseCreateArgs(restArgs);
  if (options.help) {
    printCreateHelp();
    return;
  }

  if (command === "init") {
    await runCreateWorkspace(options);
    return;
  }

  runCreateApp(options);
}

try {
  await main();
} catch (error) {
  console.error(error instanceof Error ? error.message : String(error));
  process.exit(1);
}
