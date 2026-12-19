#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_contains(repo_root: Path, path: Path, snippet: str, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    errors: list[str] = []

    boot_pom = repo_root / "soar-boot/pom.xml"
    makefile = repo_root / "Makefile"
    standards_doc = repo_root / "docs/engineering/standards.md"
    release_doc = repo_root / "docs/engineering/release.md"

    for path in (boot_pom, makefile, standards_doc, release_doc):
        if not path.exists():
            errors.append(f"missing required backend format governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, boot_pom, "<spotless.maven.plugin.version>", errors)
    require_contains(repo_root, boot_pom, "<google.java.format.version>", errors)
    require_contains(repo_root, boot_pom, "<artifactId>spotless-maven-plugin</artifactId>", errors)
    require_contains(repo_root, boot_pom, "<version>${spotless.maven.plugin.version}</version>", errors)
    require_contains(repo_root, boot_pom, "<googleJavaFormat>", errors)
    require_contains(repo_root, boot_pom, "<version>${google.java.format.version}</version>", errors)
    require_contains(repo_root, boot_pom, "<removeUnusedImports />", errors)
    require_contains(repo_root, boot_pom, "<includes>", errors)
    require_contains(repo_root, boot_pom, "<include>**/*.java</include>", errors)

    require_contains(repo_root, makefile, "boot-format-check:", errors)
    require_contains(repo_root, makefile, "cd soar-boot && mvn -B -ntp spotless:check", errors)

    require_contains(repo_root, standards_doc, "boot-format-check", errors)
    require_contains(repo_root, standards_doc, "spotless", errors)
    require_contains(repo_root, release_doc, "make boot-format-check", errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Backend format governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
