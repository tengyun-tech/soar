#!/usr/bin/env python3

from __future__ import annotations

import sys
import xml.etree.ElementTree as ET
from pathlib import Path


REQUIRED_LAYERS = ("kernel", "starters", "modules", "apps")


def text(node: ET.Element | None, path: str) -> str:
    if node is None:
        return ""
    value = node.findtext(path)
    return value.strip() if value else ""


def has_bom_import(root: ET.Element) -> bool:
    dependencies = root.findall("{*}dependencyManagement/{*}dependencies/{*}dependency")
    for dependency in dependencies:
        if (
            text(dependency, "{*}groupId") == "com.yzkf"
            and text(dependency, "{*}artifactId") == "soar-dependencies-bom"
            and text(dependency, "{*}scope") == "import"
            and text(dependency, "{*}type") == "pom"
        ):
            return True
    return False


def collect_errors(pom_path: Path, repo_root: Path) -> list[str]:
    errors: list[str] = []
    relative_path = pom_path.relative_to(repo_root)
    root = ET.fromstring(pom_path.read_text(encoding="utf-8"))

    if not has_bom_import(root):
        errors.append(
            f"{relative_path}: missing dependencyManagement import for com.yzkf:soar-dependencies-bom"
        )

    for dependency in root.findall("{*}dependencies/{*}dependency"):
        group_id = text(dependency, "{*}groupId")
        artifact_id = text(dependency, "{*}artifactId")
        version = text(dependency, "{*}version")
        if group_id == "com.yzkf" and artifact_id.startswith("soar-") and version:
            errors.append(
                f"{relative_path}: dependency {group_id}:{artifact_id} should use BOM-managed version instead of explicit '{version}'"
            )

    return errors


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2] / "soar-boot"
    errors: list[str] = []

    for layer in REQUIRED_LAYERS:
        layer_root = repo_root / layer
        pom_files = sorted(layer_root.glob("*/pom.xml"))
        if not pom_files:
            errors.append(f"{layer}/: expected at least one pom.xml to validate BOM governance")
            continue
        for pom_path in pom_files:
            errors.extend(collect_errors(pom_path, repo_root))

    if errors:
        print("Backend BOM governance check failed:", file=sys.stderr)
        for error in errors:
            print(f"- {error}", file=sys.stderr)
        return 1

    print("Backend BOM governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
