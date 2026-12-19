import {copyFileSync, existsSync} from "node:fs";
import {join, resolve} from "node:path";

const webRoot = resolve(new URL("..", import.meta.url).pathname);
const targetPath = join(webRoot, "release.config.json");
const examplePath = join(webRoot, "release.config.example.json");

if (existsSync(targetPath)) {
  console.log("release.config.json already exists");
  process.exit(0);
}

copyFileSync(examplePath, targetPath);
console.log("Created soar-web/release.config.json from release.config.example.json");
console.log("Next step: replace the placeholder registry value, then run `make web-publish-dry-run` or set SOAR_NPM_REGISTRY directly.");
