import { runCreateApp } from "../packages/cli/src/scaffold-core.mjs";

function parseArgs(argv) {
  const options = {};
  for (let index = 0; index < argv.length; index += 1) {
    const token = argv[index];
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
      case "--framework-base-path":
        options.frameworkBasePath = argv[index + 1];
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
      case "--dry-run":
        options.dryRun = true;
        break;
      default:
        if (token.startsWith("--name=")) {
          options.name = token.slice("--name=".length);
          break;
        }
        if (token.startsWith("--kind=")) {
          options.kind = token.slice("--kind=".length);
          break;
        }
        if (token.startsWith("--title=")) {
          options.title = token.slice("--title=".length);
          break;
        }
        if (token.startsWith("--framework-base-path=")) {
          options.frameworkBasePath = token.slice("--framework-base-path=".length);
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
        throw new Error(`Unsupported argument: ${token}`);
    }
  }
  runCreateApp(options);
}

parseArgs(process.argv.slice(2));
