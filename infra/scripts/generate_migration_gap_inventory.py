#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
import re
from collections import Counter
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


FRONTEND_DEPRECATED_IMPORTS = (
    "@soar/shared/utils/toast",
    "@soar/shared/utils/common",
    "@soar/shared/utils/http",
    "@soar/shared/utils/storage",
)

IMPORT_RE = re.compile(
    r"""from\s+["'](?P<import_path>@soar/shared/utils/(?:toast|common|http|storage))["']"""
)
ARTIFACT_RE = re.compile(r"<artifactId>(?P<artifact_id>yzkf-[^<]+)</artifactId>")


def area_for_frontend_path(relative_path: Path) -> str:
    parts = relative_path.parts
    if len(parts) >= 3 and parts[0] == "soar-web":
        return "/".join(parts[:3])
    if len(parts) >= 2:
        return "/".join(parts[:2])
    return str(relative_path.parent)


def scan_frontend(repo_root: Path) -> dict[str, Any]:
    roots = [
        repo_root / "soar-web" / "apps",
        repo_root / "soar-web" / "packages",
    ]
    occurrences: list[dict[str, Any]] = []
    by_area: Counter[str] = Counter()
    by_import_path: Counter[str] = Counter()

    for root in roots:
        if not root.exists():
            continue
        for path in root.rglob("*"):
            if not path.is_file():
                continue
            if any(part in {"dist", "coverage", "node_modules"} for part in path.parts):
                continue
            if path.suffix not in {".ts", ".tsx", ".js", ".jsx", ".vue"}:
                continue
            relative_path = path.relative_to(repo_root)
            area = area_for_frontend_path(relative_path)
            for line_number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
                match = IMPORT_RE.search(line)
                if not match:
                    continue
                import_path = match.group("import_path")
                occurrences.append(
                    {
                        "file": str(relative_path),
                        "line": line_number,
                        "importPath": import_path,
                        "area": area,
                    }
                )
                by_area[area] += 1
                by_import_path[import_path] += 1

    return {
        "deprecatedImportPaths": list(FRONTEND_DEPRECATED_IMPORTS),
        "summary": {
            "deprecatedImportCount": len(occurrences),
            "filesAffected": len({item["file"] for item in occurrences}),
            "areasAffected": len(by_area),
        },
        "byArea": [
            {"area": area, "count": count}
            for area, count in sorted(by_area.items())
        ],
        "byImportPath": [
            {"importPath": import_path, "count": count}
            for import_path, count in sorted(by_import_path.items())
        ],
        "occurrences": occurrences,
    }


def area_for_backend_path(relative_path: Path) -> str:
    parts = relative_path.parts
    if len(parts) >= 3 and parts[0] == "soar-boot":
        return "/".join(parts[:3])
    if len(parts) >= 2:
        return "/".join(parts[:2])
    return str(relative_path.parent)


def scan_backend(repo_root: Path) -> dict[str, Any]:
    boot_root = repo_root / "soar-boot"
    legacy_dirs = sorted(
        str(path.relative_to(repo_root))
        for path in boot_root.glob("yzkf-*")
        if path.is_dir()
    )

    occurrences: list[dict[str, Any]] = []
    by_area: Counter[str] = Counter()
    by_artifact: Counter[str] = Counter()

    scan_roots = [
        boot_root / "kernel",
        boot_root / "starters",
        boot_root / "modules",
        boot_root / "apps",
    ]
    for root in scan_roots:
        if not root.exists():
            continue
        for path in root.rglob("pom.xml"):
            relative_path = path.relative_to(repo_root)
            area = area_for_backend_path(relative_path)
            for line_number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
                match = ARTIFACT_RE.search(line)
                if not match:
                    continue
                artifact_id = match.group("artifact_id")
                occurrences.append(
                    {
                        "file": str(relative_path),
                        "line": line_number,
                        "artifactId": artifact_id,
                        "area": area,
                    }
                )
                by_area[area] += 1
                by_artifact[artifact_id] += 1

    return {
        "legacyModuleDirectories": legacy_dirs,
        "summary": {
            "legacyModuleDirectoryCount": len(legacy_dirs),
            "transitionDependencyCount": len(occurrences),
            "areasAffected": len(by_area),
        },
        "byArea": [
            {"area": area, "count": count}
            for area, count in sorted(by_area.items())
        ],
        "byArtifactId": [
            {"artifactId": artifact_id, "count": count}
            for artifact_id, count in sorted(by_artifact.items())
        ],
        "pomOccurrences": occurrences,
    }


def build_inventory(repo_root: Path) -> dict[str, Any]:
    frontend = scan_frontend(repo_root)
    backend = scan_backend(repo_root)
    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "repositoryRoot": str(repo_root),
        "frontendLegacyCompatibility": frontend,
        "backendTransitionOverlap": backend,
        "openGaps": [
            "前端仍存在对 @soar/shared/utils/common|toast 等兼容子路径的直接依赖，说明页面层到新 auth/http/config 边界的迁移尚未彻底收口。",
            "后端 soar-* skeleton 仍通过 yzkf-* 模块承接实现，说明 BOM + starter + module + app 的新边界已建立，但实现迁移仍处于并存阶段。",
        ],
    }


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate a structured inventory for remaining Soar blueprint migration gaps."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the migration gap inventory JSON to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    inventory = build_inventory(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(
        json.dumps(inventory, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"Migration gap inventory written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
