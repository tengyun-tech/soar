#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
import subprocess
import sys
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


def git_output(repo: Path, *args: str) -> str | None:
    try:
        return subprocess.check_output(
            ["git", "-C", str(repo), *args],
            stderr=subprocess.DEVNULL,
            text=True,
        ).rstrip()
    except (subprocess.CalledProcessError, FileNotFoundError):
        return None


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def resolve_repo_context(root_dir: Path, web_dir: Path) -> tuple[Path, list[str]] | None:
    if git_output(root_dir, "rev-parse", "--is-inside-work-tree") == "true":
        return root_dir, ["soar-web/packages/**", "soar-web/templates/**"]
    if git_output(web_dir, "rev-parse", "--is-inside-work-tree") == "true":
        return web_dir, ["packages/**", "templates/**"]
    return None


def resolve_base_ref(repo_dir: Path, requested_base_ref: str | None, config_base_branch: str | None) -> str | None:
    candidates: list[str] = []
    if requested_base_ref:
        candidates.append(requested_base_ref)
    if config_base_branch:
        candidates.extend([f"origin/{config_base_branch}", config_base_branch])
    candidates.extend(["origin/main", "origin/master", "main", "master"])

    seen: set[str] = set()
    for candidate in candidates:
        if candidate in seen:
            continue
        seen.add(candidate)
        if git_output(repo_dir, "rev-parse", "--verify", candidate):
            return candidate
    return None


def build_warnings(base_ref: str | None, config_base_branch: str | None) -> list[str]:
    warnings: list[str] = []
    if not config_base_branch:
        return warnings

    preferred_refs = {config_base_branch, f"origin/{config_base_branch}"}
    if base_ref and base_ref not in preferred_refs:
        warnings.append(
            f"configured changeset baseBranch '{config_base_branch}' is unavailable locally; using '{base_ref}' instead"
        )
    return warnings


def porcelain_path(line: str) -> str | None:
    if len(line) <= 3:
        return None
    path = line[3:].strip()
    if " -> " in path:
        path = path.split(" -> ", 1)[1].strip()
    return path or None


def collect_release_units(web_dir: Path) -> dict[str, str]:
    units: dict[str, str] = {}
    for package_json in sorted((web_dir / "packages").glob("*/package.json")):
        package = read_json(package_json)
        units[str(package_json.parent.relative_to(web_dir))] = package.get("name", package_json.parent.name)
    for package_json in sorted((web_dir / "templates").glob("*/package.json")):
        package = read_json(package_json)
        units[str(package_json.parent.relative_to(web_dir))] = package.get("name", package_json.parent.name)
    return units


def collect_changed_files(repo_dir: Path, release_paths: list[str], base_ref: str | None) -> tuple[list[str], list[str], list[str]]:
    branch_files: list[str] = []
    if base_ref:
        branch_output = git_output(repo_dir, "diff", "--name-only", f"{base_ref}...HEAD", "--", *release_paths) or ""
        branch_files = [line.strip() for line in branch_output.splitlines() if line.strip()]

    worktree_output = git_output(
        repo_dir,
        "status",
        "--porcelain",
        "--untracked-files=all",
        "--",
        *release_paths,
    ) or ""
    worktree_files = [path for line in worktree_output.splitlines() if (path := porcelain_path(line))]

    all_files = sorted(set(branch_files) | set(worktree_files))
    return all_files, branch_files, worktree_files


def touched_release_units(changed_files: list[str], unit_map: dict[str, str]) -> list[dict[str, str]]:
    touched: dict[str, str] = {}
    for changed_file in changed_files:
        for unit_path, unit_name in unit_map.items():
            if changed_file == unit_path or changed_file.startswith(f"{unit_path}/"):
                touched[unit_path] = unit_name
                break
    return [
        {"path": unit_path, "name": unit_name}
        for unit_path, unit_name in sorted(touched.items())
    ]


def split_touched_release_units(
    touched_units: list[dict[str, str]],
) -> tuple[list[dict[str, str]], list[dict[str, str]]]:
    packages = [
        unit for unit in touched_units
        if isinstance(unit, dict) and str(unit.get("path", "")).startswith("packages/")
    ]
    templates = [
        unit for unit in touched_units
        if isinstance(unit, dict) and str(unit.get("path", "")).startswith("templates/")
    ]
    return packages, templates


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate a structured report for frontend changeset governance."
    )
    parser.add_argument(
        "--output",
        type=Path,
        help="Write the report JSON to this file. Defaults to stdout.",
    )
    parser.add_argument(
        "--base-ref",
        help="Override the base ref used for branch diff checks.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    root_dir = Path(__file__).resolve().parents[2]
    web_dir = root_dir / "soar-web"
    config = read_json(web_dir / ".changeset" / "config.json")
    repo_context = resolve_repo_context(root_dir, web_dir)
    if repo_context is None:
        print("Frontend changeset report failed: no git repository context was found.", file=sys.stderr)
        return 1

    repo_dir, release_paths = repo_context
    base_ref = resolve_base_ref(repo_dir, args.base_ref, config.get("baseBranch"))
    changed_files, branch_files, worktree_files = collect_changed_files(repo_dir, release_paths, base_ref)
    unit_map = collect_release_units(web_dir)
    touched_units = touched_release_units(changed_files, unit_map)
    touched_package_units, touched_template_units = split_touched_release_units(touched_units)
    changeset_files = sorted(
        path.name
        for path in (web_dir / ".changeset").glob("*.md")
        if path.name.lower() != "readme.md"
    )
    report = {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "rootDirectory": str(root_dir),
        "webDirectory": str(web_dir),
        "warnings": build_warnings(base_ref, config.get("baseBranch")),
        "repoContext": {
            "repoDir": str(repo_dir),
            "releasePaths": release_paths,
            "baseRef": base_ref,
            "configuredBaseBranch": config.get("baseBranch"),
        },
        "changesets": {
            "files": changeset_files,
            "required": bool(changed_files) and not changeset_files,
        },
        "changes": {
            "all": changed_files,
            "branch": branch_files,
            "worktree": worktree_files,
            "touchedReleaseUnits": touched_units,
            "touchedPackageUnits": touched_package_units,
            "touchedTemplateUnits": touched_template_units,
        },
    }

    content = json.dumps(report, ensure_ascii=False, indent=2) + "\n"
    if args.output:
      args.output.parent.mkdir(parents=True, exist_ok=True)
      args.output.write_text(content, encoding="utf-8")
    else:
      print(content, end="")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
