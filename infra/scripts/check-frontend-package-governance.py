#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import Any


CONFIG_ONLY_PACKAGES = {
    "@soar/eslint-config",
    "@soar/tsconfig",
}

REQUIRED_TEMPLATE_FILES = {
    ".env.development",
    ".env.test",
    ".env.staging",
    ".env.production",
    "README.md",
    "index.html",
    "remotes.js",
    "src",
    "vite.config.js",
}

EXPECTED_PUBLISH_ACCESS = "restricted"
EXPECTED_PUBLISH_TAG = "latest"


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def validate_export_entry(
    package_name: str,
    export_name: str,
    export_value: Any,
) -> list[str]:
    errors: list[str] = []

    if export_name == "./package.json":
        return errors

    if isinstance(export_value, str):
        if package_name in CONFIG_ONLY_PACKAGES and export_value.endswith((".json", ".cjs", ".mjs")):
            return errors
        if export_value.endswith(".json"):
            return errors
        errors.append(
            f"{package_name} export '{export_name}' should use an object export with an explicit 'types' entry"
        )
        return errors

    if not isinstance(export_value, dict):
        errors.append(f"{package_name} export '{export_name}' should be a string or object")
        return errors

    runtime_keys = {"default", "import", "require"}
    if runtime_keys.intersection(export_value.keys()) and not isinstance(export_value.get("types"), str):
        errors.append(
            f"{package_name} export '{export_name}' should declare a string 'types' path alongside its runtime entry"
        )

    return errors


def validate_package(package_json: Path) -> list[str]:
    data = read_json(package_json)
    package_name = data.get("name")
    errors: list[str] = []
    relative_parent = package_json.parent.relative_to(package_json.parents[2])

    if not isinstance(package_name, str) or not package_name:
        return [f"{package_json}: package name is missing"]
    if data.get("private") is not False:
        return errors

    publish_config = data.get("publishConfig")
    if not isinstance(publish_config, dict):
        errors.append(f"{package_name} should declare publishConfig for release governance")
        return errors
    if publish_config.get("access") != EXPECTED_PUBLISH_ACCESS:
        errors.append(
            f"{package_name} publishConfig.access should be '{EXPECTED_PUBLISH_ACCESS}'"
        )
    if publish_config.get("tag") != EXPECTED_PUBLISH_TAG:
        errors.append(
            f"{package_name} publishConfig.tag should be '{EXPECTED_PUBLISH_TAG}'"
        )

    if relative_parent.parts[0] == "templates":
        files = data.get("files")
        if not isinstance(files, list) or not files:
            errors.append(f"{package_name} should declare a non-empty files allowlist for template publish")
            return errors

        file_entries = {str(item) for item in files if isinstance(item, str)}
        missing_entries = sorted(REQUIRED_TEMPLATE_FILES - file_entries)
        if missing_entries:
            errors.append(
                f"{package_name} template files allowlist is missing required entries: {', '.join(missing_entries)}"
            )
        forbidden_entries = sorted(
            entry for entry in file_entries if entry == "dist" or entry.endswith(".tsbuildinfo")
        )
        if forbidden_entries:
            errors.append(
                f"{package_name} template files allowlist should not publish build artifacts: {', '.join(forbidden_entries)}"
            )
        return errors

    exports = data.get("exports")
    if not isinstance(exports, dict) or not exports:
        errors.append(f"{package_name} should declare a non-empty exports map")
        return errors

    for export_name, export_value in exports.items():
        errors.extend(validate_export_entry(package_name, str(export_name), export_value))

    return errors


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    web_root = repo_root / "soar-web"
    package_json_files = sorted((web_root / "packages").glob("*/package.json")) + sorted(
        (web_root / "templates").glob("*/package.json")
    )

    errors: list[str] = []
    if not package_json_files:
        errors.append("soar-web/packages and soar-web/templates do not contain any package.json files to validate")
    else:
        for package_json in package_json_files:
            errors.extend(validate_package(package_json))

    if errors:
        print("Frontend package governance check failed:", file=sys.stderr)
        for error in errors:
            print(f"- {error}", file=sys.stderr)
        return 1

    print("Frontend package governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
