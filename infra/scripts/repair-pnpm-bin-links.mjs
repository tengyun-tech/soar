#!/usr/bin/env node

import fs from "node:fs";
import path from "node:path";

const repoRoot = process.cwd();
const webRoot = path.join(repoRoot, "soar-web");

const workspaceDirs = [
    webRoot,
    path.join(webRoot, "apps", "main"),
    path.join(webRoot, "apps", "system"),
    path.join(webRoot, "templates", "business-app"),
    path.join(webRoot, "packages", "assets"),
    path.join(webRoot, "packages", "auth"),
    path.join(webRoot, "packages", "build"),
    path.join(webRoot, "packages", "component"),
    path.join(webRoot, "packages", "config"),
    path.join(webRoot, "packages", "core"),
    path.join(webRoot, "packages", "eslint-config"),
    path.join(webRoot, "packages", "http"),
    path.join(webRoot, "packages", "shared"),
    path.join(webRoot, "packages", "tsconfig"),
    path.join(webRoot, "packages", "ui"),
];

const sharedToolPackages = [
    "typescript",
    "vue-tsc",
    "vite",
    "sass-embedded",
    "eslint",
    "stylelint",
    "vitest",
    "playwright",
    "wait-on",
    "concurrently",
    "kill-port",
];

function readJson(filePath) {
    return JSON.parse(fs.readFileSync(filePath, "utf8"));
}

function ensureDir(dirPath) {
    fs.mkdirSync(dirPath, { recursive: true });
}

function packageBinEntries(pkgDir) {
    const pkgJsonPath = path.join(pkgDir, "package.json");
    if (!fs.existsSync(pkgJsonPath)) {
        return [];
    }

    const pkg = readJson(pkgJsonPath);
    const depNames = Object.keys({
        ...(pkg.dependencies || {}),
        ...(pkg.devDependencies || {}),
        ...(pkg.optionalDependencies || {}),
    });

    const entries = [];

    for (const depName of depNames) {
        const depDir = path.join(pkgDir, "node_modules", depName);
        const depPkgJson = path.join(depDir, "package.json");
        if (!fs.existsSync(depPkgJson)) {
            continue;
        }

        const depPkg = readJson(depPkgJson);
        const bin = depPkg.bin;
        if (!bin) {
            continue;
        }

        if (typeof bin === "string") {
            entries.push({
                name: depPkg.name,
                binName: depPkg.name.startsWith("@") ? depPkg.name.split("/")[1] : depPkg.name,
                binTarget: path.join(depDir, bin),
            });
            continue;
        }

        for (const [binName, relativeTarget] of Object.entries(bin)) {
            entries.push({
                name: depPkg.name,
                binName,
                binTarget: path.join(depDir, relativeTarget),
            });
        }
    }

    return entries;
}

function findRootPnpmPackageDir(packageName) {
    const pnpmDir = path.join(webRoot, "node_modules", ".pnpm");
    if (!fs.existsSync(pnpmDir)) {
        return null;
    }

    for (const entry of fs.readdirSync(pnpmDir)) {
        const candidate = path.join(pnpmDir, entry, "node_modules", packageName, "package.json");
        if (fs.existsSync(candidate)) {
            return path.dirname(candidate);
        }
    }

    return null;
}

function sharedToolBinEntries() {
    const entries = [];

    for (const packageName of sharedToolPackages) {
        const pkgDir = findRootPnpmPackageDir(packageName);
        if (!pkgDir) {
            continue;
        }

        const pkg = readJson(path.join(pkgDir, "package.json"));
        const bin = pkg.bin;
        if (!bin) {
            continue;
        }

        if (typeof bin === "string") {
            entries.push({
                name: pkg.name,
                binName: pkg.name.startsWith("@") ? pkg.name.split("/")[1] : pkg.name,
                binTarget: path.join(pkgDir, bin),
            });
            continue;
        }

        for (const [binName, relativeTarget] of Object.entries(bin)) {
            entries.push({
                name: pkg.name,
                binName,
                binTarget: path.join(pkgDir, relativeTarget),
            });
        }
    }

    return entries;
}

function repairBins(pkgDir) {
    const nodeModulesDir = path.join(pkgDir, "node_modules");
    if (!fs.existsSync(nodeModulesDir)) {
        return [];
    }

    const binDir = path.join(nodeModulesDir, ".bin");
    ensureDir(binDir);

    const created = [];

    const entries = [...packageBinEntries(pkgDir), ...sharedToolBinEntries()];
    const seen = new Set();

    for (const entry of entries) {
        if (seen.has(entry.binName)) {
            continue;
        }
        seen.add(entry.binName);

        if (!fs.existsSync(entry.binTarget)) {
            continue;
        }

        const linkPath = path.join(binDir, entry.binName);
        const relativeTarget = path.relative(binDir, entry.binTarget);

        try {
            if (fs.existsSync(linkPath) || fs.lstatSync(linkPath)) {
                fs.rmSync(linkPath, { force: true });
            }
        } catch {
            // ignore stale link removal errors
        }

        fs.symlinkSync(relativeTarget, linkPath);
        created.push(`${path.relative(repoRoot, pkgDir)}:${entry.binName}`);
    }

    return created;
}

const repaired = workspaceDirs.flatMap(repairBins);

console.log(`repaired ${repaired.length} bin link(s)`);
for (const item of repaired) {
    console.log(item);
}
