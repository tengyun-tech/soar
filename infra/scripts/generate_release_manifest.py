#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
import subprocess
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Any
import xml.etree.ElementTree as ET


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def git_output(repo: Path, *args: str) -> str | None:
    try:
        return subprocess.check_output(
            ["git", "-C", str(repo), *args],
            stderr=subprocess.DEVNULL,
            text=True,
        ).rstrip()
    except (subprocess.CalledProcessError, FileNotFoundError):
        return None


def get_git_metadata(repo: Path) -> dict[str, Any]:
    return {
        "root": git_output(repo, "rev-parse", "--show-toplevel"),
        "branch": git_output(repo, "rev-parse", "--abbrev-ref", "HEAD"),
        "commit": git_output(repo, "rev-parse", "HEAD"),
        "status": git_output(repo, "status", "--short"),
    }


def porcelain_path(line: str) -> str | None:
    if len(line) <= 3:
        return None
    path = line[3:].strip()
    if " -> " in path:
        path = path.split(" -> ", 1)[1].strip()
    return path or None


def frontend_release_units(web_root: Path) -> dict[str, Any]:
    root_package = read_json(web_root / "package.json")
    release_units: list[dict[str, Any]] = []
    package_units: list[dict[str, Any]] = []
    template_units: list[dict[str, Any]] = []
    for base_dir in ("packages", "templates"):
        for package_json in sorted((web_root / base_dir).glob("*/package.json")):
            package_data = read_json(package_json)
            unit = {
                "name": package_data.get("name"),
                "version": package_data.get("version"),
                "private": package_data.get("private", False),
                "path": str(package_json.parent.relative_to(web_root)),
                "kind": "template" if base_dir == "templates" else "package",
            }
            release_units.append(unit)
            if base_dir == "templates":
                template_units.append(unit)
            else:
                package_units.append(unit)

    changesets = sorted(
        path.name
        for path in (web_root / ".changeset").glob("*.md")
        if path.name.lower() != "readme.md"
    )
    release_status = git_output(
        web_root,
        "status",
        "--porcelain",
        "--untracked-files=all",
        "--",
        "packages",
        "templates",
        ".changeset",
    ) or ""
    release_tracked_changes = [
        path
        for line in release_status.splitlines()
        if (path := porcelain_path(line)) and not path.startswith(".changeset/")
    ]
    changeset_required = bool(release_tracked_changes) and not changesets

    return {
        "workspace": root_package.get("name"),
        "packageManager": root_package.get("packageManager"),
        "engines": root_package.get("engines", {}),
        "git": get_git_metadata(web_root),
        "releaseUnits": release_units,
        "packageUnits": package_units,
        "templateUnits": template_units,
        "changesets": changesets,
        "releaseTrackedChanges": release_tracked_changes,
        "changesetRequired": changeset_required,
        "recommendedChecks": [
            "make governance-ci",
            "PNPM_INSTALL_FLAGS=--frozen-lockfile make web-install",
            "make web-ci",
            "cd soar-web && corepack pnpm changeset:status",
            "cd soar-web && corepack pnpm release:prepare",
        ],
    }


@dataclass
class MavenUnit:
    layer: str
    group_id: str | None
    artifact_id: str | None
    version: str | None
    path: str
    packaging: str | None


def pom_text(element: ET.Element | None, tag: str) -> str | None:
    if element is None:
        return None
    child = element.find(f"{{*}}{tag}")
    if child is None or child.text is None:
        return None
    return child.text.strip()


def read_maven_unit(layer: str, pom_path: Path, boot_root: Path) -> MavenUnit:
    root = ET.fromstring(pom_path.read_text(encoding="utf-8"))
    parent = root.find("{*}parent")
    group_id = pom_text(root, "groupId") or pom_text(parent, "groupId")
    version = pom_text(root, "version") or pom_text(parent, "version")
    return MavenUnit(
        layer=layer,
        group_id=group_id,
        artifact_id=pom_text(root, "artifactId"),
        version=version,
        path=str(pom_path.parent.relative_to(boot_root)),
        packaging=pom_text(root, "packaging"),
    )


def backend_release_units(boot_root: Path) -> dict[str, Any]:
    root = ET.fromstring((boot_root / "pom.xml").read_text(encoding="utf-8"))
    units: list[dict[str, Any]] = []
    publish_units: list[dict[str, Any]] = []
    application_units: list[dict[str, Any]] = []
    for layer in ("dependencies", "kernel", "starters", "modules", "apps"):
        for pom_path in sorted((boot_root / layer).glob("*/pom.xml")):
            unit = read_maven_unit(layer, pom_path, boot_root)
            unit_dict = {
                "layer": unit.layer,
                "groupId": unit.group_id,
                "artifactId": unit.artifact_id,
                "version": unit.version,
                "packaging": unit.packaging,
                "path": unit.path,
            }
            units.append(unit_dict)
            if unit.layer == "apps":
                application_units.append(unit_dict)
            else:
                publish_units.append(unit_dict)

    return {
        "workspace": pom_text(root, "artifactId"),
        "version": pom_text(root, "version"),
        "javaVersion": root.findtext("{*}properties/{*}java.version"),
        "git": get_git_metadata(boot_root),
        "releaseUnits": units,
        "publishUnits": publish_units,
        "applicationUnits": application_units,
        "recommendedChecks": [
            "make boot-format-check",
            "make boot-ci",
            "make boot-report-validate",
        ],
    }


def quality_gates() -> list[dict[str, Any]]:
    return [
        {
            "id": "governance",
            "scope": "repository",
            "category": "governance",
            "summary": "Root governance checks keep environment, docs, API boundaries, typed bridge, and release manifest rules aligned before release.",
            "rootCommand": "make governance-ci",
            "ciJob": "governance",
            "evidenceArtifacts": [
                "artifacts/release/governance-report.json",
                "artifacts/release/env-baseline.json",
            ],
        },
        {
            "id": "frontend-lint",
            "scope": "frontend",
            "category": "lint",
            "summary": "Frontend lint gate covers eslint on the monorepo workspace.",
            "rootCommand": "make web-check",
            "workspaceCommand": "cd soar-web && corepack pnpm lint",
            "ciEntrypoint": "make web-ci",
        },
        {
            "id": "frontend-prettier",
            "scope": "frontend",
            "category": "format",
            "summary": "Frontend prettier gate covers scoped formatting checks for shared framework packages and the business-app template baseline.",
            "rootCommand": "make web-check",
            "workspaceCommand": "cd soar-web && corepack pnpm lint:format",
            "ciEntrypoint": "make web-ci",
        },
        {
            "id": "frontend-stylelint",
            "scope": "frontend",
            "category": "stylelint",
            "summary": "Frontend stylelint gate covers shared package and business-app template CSS/Vue style baselines.",
            "rootCommand": "make web-check",
            "workspaceCommand": "cd soar-web && corepack pnpm lint:styles",
            "ciEntrypoint": "make web-ci",
        },
        {
            "id": "frontend-typecheck",
            "scope": "frontend",
            "category": "typecheck",
            "summary": "Frontend typecheck gate covers shared packages, templates, and apps through the workspace typecheck entrypoint.",
            "rootCommand": "make web-check",
            "workspaceCommand": "cd soar-web && corepack pnpm typecheck",
            "ciEntrypoint": "make web-ci",
        },
        {
            "id": "frontend-unit",
            "scope": "frontend",
            "category": "unit-test",
            "summary": "Frontend unit tests run through Vitest as part of the shared workspace check flow.",
            "rootCommand": "make web-check",
            "workspaceCommand": "cd soar-web && corepack pnpm test:unit",
            "ciEntrypoint": "make web-ci",
        },
        {
            "id": "frontend-coverage",
            "scope": "frontend",
            "category": "coverage",
            "summary": "Frontend phased public-package coverage baseline runs through Vitest coverage with a 70% threshold on the current framework package scope.",
            "rootCommand": "make web-coverage",
            "workspaceCommand": "cd soar-web && corepack pnpm test:coverage",
            "ciEntrypoint": "make web-ci",
        },
        {
            "id": "frontend-e2e",
            "scope": "frontend",
            "category": "e2e-test",
            "summary": "Frontend E2E smoke coverage runs through Playwright against the business-app template baseline.",
            "rootCommand": "make web-ci",
            "workspaceCommand": "cd soar-web && corepack pnpm test:e2e",
            "ciEntrypoint": "make web-ci",
        },
        {
            "id": "frontend-build",
            "scope": "frontend",
            "category": "build",
            "summary": "Frontend build gate validates release units and host apps can produce build artifacts from a clean workspace entrypoint.",
            "rootCommand": "make web-check",
            "workspaceCommand": "cd soar-web && corepack pnpm build",
            "ciEntrypoint": "make web-ci",
        },
        {
            "id": "backend-format",
            "scope": "backend",
            "category": "format",
            "summary": "Backend Java formatting baseline runs through Spotless before compile and test lanes.",
            "rootCommand": "make boot-format-check",
            "workspaceCommand": "cd soar-boot && mvn -B -ntp spotless:check",
            "ciEntrypoint": "make boot-ci",
        },
        {
            "id": "backend-compile",
            "scope": "backend",
            "category": "compile",
            "summary": "Backend compile and baseline verification run through Maven verify.",
            "rootCommand": "make boot-verify",
            "workspaceCommand": "cd soar-boot && mvn -B -ntp verify",
            "ciEntrypoint": "make boot-ci",
        },
        {
            "id": "backend-unit",
            "scope": "backend",
            "category": "unit-test",
            "summary": "Backend starter, module, with-report module, and app-contract unit coverage run through the root boot unit-test lane.",
            "rootCommand": "make boot-unit-test",
            "workspaceCommand": "cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl starters/soar-starter-web,starters/soar-starter-auth,starters/soar-starter-cache,starters/soar-starter-db,starters/soar-starter-file,starters/soar-starter-observability,modules/soar-module-system,modules/soar-module-job,modules/soar-module-gpt,apps/soar-admin-app,apps/soar-crm-sales-app,apps/soar-example-app -am test && cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pwith-report -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-api,soar-impl-report,modules/soar-module-report -am test",
            "ciEntrypoint": "make boot-ci",
        },
        {
            "id": "backend-integration",
            "scope": "backend",
            "category": "integration-test",
            "summary": "Backend infrastructure integration coverage runs through the shared Testcontainers rehearsal script.",
            "rootCommand": "make boot-integration-test",
            "workspaceCommand": "bash infra/scripts/run-boot-testcontainers.sh",
            "ciEntrypoint": "make boot-ci",
        },
        {
            "id": "security-governance",
            "scope": "repository",
            "category": "security",
            "summary": "Security governance keeps authn/authz, file-access, import/export, and minimum data-masking baselines structurally traceable before release.",
            "rootCommand": "python3 infra/scripts/check-security-governance.py && python3 infra/scripts/check-data-masking-governance.py",
            "ciEntrypoint": "make governance-ci",
            "evidenceArtifacts": [
                "artifacts/release/governance-report.json",
                "docs/architecture/security-governance.md",
                "docs/architecture/data-masking-governance.md",
            ],
        },
        {
            "id": "dependency-review",
            "scope": "repository",
            "category": "security",
            "summary": "Pull requests run GitHub dependency review to block high-severity vulnerable dependency changes.",
            "rootCommand": "GitHub Actions dependency-review",
            "ciJob": "dependency-review",
        },
        {
            "id": "release-artifacts",
            "scope": "repository",
            "category": "release-traceability",
            "summary": "Release artifact generation and validation keep release units, blockers, publish lanes, and notes structurally traceable.",
            "rootCommand": "make release-artifacts-check",
            "ciEntrypoint": "make governance-ci",
            "evidenceArtifacts": [
                "artifacts/release/release-manifest.json",
                "artifacts/release/frontend-changeset-report.json",
                "artifacts/release/release-readiness.json",
                "artifacts/release/release-publish-plan.json",
                "artifacts/release/migration-gap-inventory.json",
                "artifacts/release/migration-reduction-plan.json",
                "artifacts/release/blueprint-completion-report.json",
                "artifacts/release/frontend-release-notes.md",
                "artifacts/release/backend-release-notes.md",
                "artifacts/release/worktree-staging-plan.md",
                "artifacts/release/release-artifacts-index.json",
                "artifacts/release/release-artifacts-summary.md",
            ],
        },
    ]


def build_manifest(repo_root: Path) -> dict[str, Any]:
    web_root = repo_root / "soar-web"
    boot_root = repo_root / "soar-boot"
    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "repositoryRoot": str(repo_root),
        "qualityGates": quality_gates(),
        "frontend": frontend_release_units(web_root),
        "backend": backend_release_units(boot_root),
    }


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate a traceable release manifest for the current Soar framework workspace."
    )
    parser.add_argument(
        "--output",
        type=Path,
        help="Write the manifest JSON to this file. Defaults to stdout.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    manifest = build_manifest(repo_root)
    content = json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(content, encoding="utf-8")
    else:
        print(content, end="")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
