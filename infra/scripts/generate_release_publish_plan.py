#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
import os
from datetime import datetime, timezone
from pathlib import Path
from typing import Any
import xml.etree.ElementTree as ET


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def find_text(element: ET.Element | None, path: str) -> str | None:
    if element is None:
        return None
    node = element.find(path)
    if node is None or node.text is None:
        return None
    return node.text.strip()


def resolve_packaging(root: ET.Element) -> str:
    packaging = find_text(root, "{*}packaging")
    return packaging or "jar"


def plugin_strategy(root: ET.Element, module_dir: Path) -> tuple[str | None, list[str]]:
    blockers: list[str] = []

    dockerfile = module_dir / "Dockerfile"
    if dockerfile.exists():
        return "dockerfile", blockers

    plugins = root.findall(".//{*}plugin")
    has_jib = False
    has_dockerfile_plugin = False
    has_boot_build_image = False
    for plugin in plugins:
        artifact_id = find_text(plugin, "{*}artifactId")
        group_id = find_text(plugin, "{*}groupId")
        if artifact_id == "jib-maven-plugin":
            has_jib = True
        if artifact_id == "dockerfile-maven-plugin":
            has_dockerfile_plugin = True
        if artifact_id == "spring-boot-maven-plugin":
            configuration = plugin.find("{*}configuration")
            image_name = find_text(configuration, "{*}image/{*}name")
            if image_name:
                has_boot_build_image = True

    if has_jib:
        return "jib", blockers
    if has_dockerfile_plugin:
        return "dockerfile-maven-plugin", blockers
    if has_boot_build_image:
        return "spring-boot-build-image", blockers

    blockers.append(
        "missing image build configuration (add Dockerfile, jib-maven-plugin, dockerfile-maven-plugin, or spring-boot build-image name)"
    )
    return None, blockers


def build_frontend_plan(repo_root: Path, manifest: dict[str, Any]) -> dict[str, Any]:
    web_root = repo_root / "soar-web"
    frontend = manifest.get("frontend", {})
    units = frontend.get("releaseUnits", [])
    package_units = frontend.get("packageUnits", [])
    template_units = frontend.get("templateUnits", [])
    touched_paths = set(frontend.get("releaseTrackedChanges", []))
    changeset_required = bool(frontend.get("changesetRequired"))
    release_config_path = web_root / "release.config.json"
    release_config_example_path = web_root / "release.config.example.json"
    placeholder_registry = "https://your-npm-registry.example.com/repository/soar-npm/"
    registry = ""
    registry_source: str | None = None
    if "SOAR_NPM_REGISTRY" in os.environ and os.environ["SOAR_NPM_REGISTRY"].strip():
        registry = os.environ["SOAR_NPM_REGISTRY"].strip()
        registry_source = "SOAR_NPM_REGISTRY"
    elif release_config_path.exists():
        release_config = read_json(release_config_path)
        if isinstance(release_config.get("registry"), str) and release_config.get("registry").strip():
            candidate_registry = release_config.get("registry").strip()
            if candidate_registry != placeholder_registry:
                registry = candidate_registry
                registry_source = "release.config.json"
            else:
                registry_source = "release.config.json (placeholder)"

    publish_units: list[dict[str, Any]] = []
    publish_package_units: list[dict[str, Any]] = []
    publish_template_units: list[dict[str, Any]] = []
    blockers: list[str] = []
    next_actions: list[dict[str, Any]] = []
    if not registry:
        blockers.append(
            "frontend publish registry is not configured (set SOAR_NPM_REGISTRY or create soar-web/release.config.json from release.config.example.json)"
        )
        next_actions.append(
            {
                "id": "frontend_registry",
                "summary": "Configure the frontend publish registry before running package publish dry-runs.",
                "commands": [
                    "make web-release-config-bootstrap",
                    "SOAR_NPM_REGISTRY=https://your-npm-registry.example.com/repository/soar-npm make web-publish-dry-run",
                ],
            }
        )

    for unit in units:
        unit_path = unit.get("path")
        package_json = web_root / str(unit_path) / "package.json"
        package_data = read_json(package_json)
        unit_blockers: list[str] = []
        if package_data.get("private") is True:
            unit_blockers.append("package.json is still marked private")
        publish_config = package_data.get("publishConfig")
        if not isinstance(publish_config, dict) or not publish_config.get("access"):
            unit_blockers.append("publishConfig.access is missing")

        touched = any(path == unit_path or path.startswith(f"{unit_path}/") for path in touched_paths)
        if touched and changeset_required:
            unit_blockers.append("release-tracked changes require a changeset before publish")

        publish_unit = {
            "name": package_data.get("name"),
            "path": unit_path,
            "version": package_data.get("version"),
            "private": package_data.get("private", False),
            "publishConfig": publish_config if isinstance(publish_config, dict) else {},
            "registry": registry,
            "registrySource": registry_source,
            "touched": touched,
            "publishReady": not unit_blockers,
            "blockers": unit_blockers,
            "dryRunCommand": f"cd soar-web && corepack pnpm --filter {package_data.get('name')} publish --dry-run --no-git-checks --registry {registry or '<configure-registry>'}",
            "kind": unit.get("kind") or ("template" if str(unit_path).startswith("templates/") else "package"),
        }
        publish_units.append(publish_unit)
        if publish_unit["kind"] == "template":
            publish_template_units.append(publish_unit)
        else:
            publish_package_units.append(publish_unit)
        blockers.extend(f"{package_data.get('name')}: {blocker}" for blocker in unit_blockers)

    touched_units = [
        {"name": unit["name"], "path": unit["path"]}
        for unit in publish_units
        if unit.get("touched") is True
    ]
    if changeset_required:
        next_actions.append(
            {
                "id": "frontend_changeset_release",
                "summary": "Generate changesets and version files for touched frontend release units before publish.",
                "commands": [
                    "cd soar-web && corepack pnpm changeset",
                    "cd soar-web && corepack pnpm release:prepare",
                ],
                "releaseUnits": touched_units,
            }
        )
    if registry:
        next_actions.append(
            {
                "id": "frontend_publish_dry_run",
                "summary": "Run the frontend publish dry-run once registry and changesets are ready.",
                "commands": [
                    "make web-publish-dry-run",
                ],
            }
        )

    return {
        "workspace": frontend.get("workspace"),
        "packageManager": frontend.get("packageManager"),
        "changesetRequired": changeset_required,
        "registry": registry,
        "registrySource": registry_source,
        "releaseConfigExample": str(release_config_example_path.relative_to(web_root)),
        "ready": not blockers,
        "blockers": blockers,
        "nextActions": next_actions,
        "units": publish_units,
        "packageUnits": publish_package_units,
        "templateUnits": publish_template_units,
        "recommendedCommands": [
            "cd soar-web && corepack pnpm changeset:status",
            "cd soar-web && corepack pnpm release:prepare",
            "cd soar-web && corepack pnpm release:publish:dry-run",
        ],
    }


def load_distribution_management(boot_root: Path) -> dict[str, str]:
    root = ET.fromstring((boot_root / "pom.xml").read_text(encoding="utf-8"))
    distribution = root.find("{*}distributionManagement")
    return {
        "releaseRepository": find_text(distribution, "{*}repository/{*}url") or "",
        "snapshotRepository": find_text(distribution, "{*}snapshotRepository/{*}url") or "",
    }


def build_backend_plan(repo_root: Path, manifest: dict[str, Any]) -> dict[str, Any]:
    boot_root = repo_root / "soar-boot"
    backend = manifest.get("backend", {})
    units = backend.get("releaseUnits", [])
    version = backend.get("version") or ""
    channel = "snapshot" if "SNAPSHOT" in version else "release"
    distribution = load_distribution_management(boot_root)

    blockers: list[str] = []
    next_actions: list[dict[str, Any]] = []
    if channel == "release" and not distribution.get("releaseRepository"):
        blockers.append("release repository is missing from root distributionManagement")
    if channel == "snapshot" and not distribution.get("snapshotRepository"):
        blockers.append("snapshot repository is missing from root distributionManagement")

    deploy_unit_plans: list[dict[str, Any]] = []
    image_plans: list[dict[str, Any]] = []
    image_blockers: list[str] = []

    release_repo = distribution.get("releaseRepository")
    snapshot_repo = distribution.get("snapshotRepository")

    for unit in units:
        path = str(unit.get("path"))
        pom_path = boot_root / path / "pom.xml"
        root = ET.fromstring(pom_path.read_text(encoding="utf-8"))
        packaging = resolve_packaging(root)
        artifact_id = unit.get("artifactId")
        unit_blockers: list[str] = []

        if packaging == "pom" and not path.startswith("dependencies/"):
            unit_blockers.append("non-dependencies unit should not resolve to pom packaging")

        if unit.get("layer") == "apps":
            strategy, app_blockers = plugin_strategy(root, pom_path.parent)
            image_plans.append(
                {
                    "artifactId": artifact_id,
                    "path": path,
                    "version": unit.get("version"),
                    "imageReady": not app_blockers,
                    "strategy": strategy,
                    "blockers": app_blockers,
                    "buildCommand": f"cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl {path} -am spring-boot:build-image -DskipTests",
                }
            )
            image_blockers.extend(f"{artifact_id}: {blocker}" for blocker in app_blockers)
            continue

        deploy_unit_plans.append(
            {
                "layer": unit.get("layer"),
                "groupId": unit.get("groupId"),
                "artifactId": artifact_id,
                "version": unit.get("version"),
                "path": path,
                "packaging": packaging,
                "channel": channel,
                "repository": snapshot_repo if channel == "snapshot" else release_repo,
                "publishReady": not unit_blockers,
                "blockers": unit_blockers,
                "deployCommand": f"cd soar-boot && mvn -B -ntp -pl {path} -am deploy -DskipTests",
            }
        )
        blockers.extend(f"{artifact_id}: {blocker}" for blocker in unit_blockers)

    next_actions.append(
        {
            "id": "backend_deploy_dry_run",
            "summary": "Deploy backend BOM, kernel, starter, and module release units through Maven once repository credentials and release channel are confirmed.",
            "commands": [
                "cd soar-boot && mvn -B -ntp deploy -DskipTests",
            ],
        }
    )
    if image_plans:
        next_actions.append(
            {
                "id": "backend_app_images",
                "summary": "Build reference application images after backend verification passes.",
                "commands": [
                    "make boot-app-image",
                ],
                "applications": [
                    {"artifactId": unit["artifactId"], "path": unit["path"]}
                    for unit in image_plans
                ],
            }
        )

    return {
        "workspace": backend.get("workspace"),
        "version": version,
        "channel": channel,
        "distributionManagement": distribution,
        "ready": not blockers,
        "blockers": blockers,
        "nextActions": next_actions,
        "units": deploy_unit_plans,
        "applications": {
            "ready": not image_blockers,
            "blockers": image_blockers,
            "units": image_plans,
        },
        "recommendedCommands": [
            "cd soar-boot && mvn -B -ntp deploy -DskipTests",
            "make boot-ci",
        ],
    }


def build_publish_plan(repo_root: Path) -> dict[str, Any]:
    release_dir = repo_root / "artifacts" / "release"
    manifest = read_json(release_dir / "release-manifest.json")
    readiness = read_json(release_dir / "release-readiness.json")

    frontend_plan = build_frontend_plan(repo_root, manifest)
    backend_plan = build_backend_plan(repo_root, manifest)

    global_blockers = list(readiness.get("blockers", []))
    global_blockers.extend(frontend_plan.get("blockers", []))
    global_blockers.extend(backend_plan.get("blockers", []))
    global_blockers.extend(backend_plan.get("applications", {}).get("blockers", []))

    next_actions = readiness.get("nextActions", [])
    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "repositoryRoot": str(repo_root),
        "ready": bool(readiness.get("ready")),
        "publishable": not global_blockers,
        "blockers": global_blockers,
        "preflight": {
            "ready": readiness.get("ready"),
            "blockers": readiness.get("blockers", []),
            "nextActions": next_actions,
        },
        "frontend": frontend_plan,
        "backend": backend_plan,
        "nextActions": {
            "preflight": next_actions,
            "frontend": frontend_plan.get("nextActions", []),
            "backend": backend_plan.get("nextActions", []),
        },
    }


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate a release publish rehearsal plan for the current Soar framework workspace."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the release publish plan JSON to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    plan = build_publish_plan(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(
        json.dumps(plan, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"Release publish plan written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
