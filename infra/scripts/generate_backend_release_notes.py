#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
from collections import defaultdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def summarize_dirty_status(status: str | None) -> str:
    if not status:
        return "clean"
    lines = [line for line in status.splitlines() if line.strip()]
    return f"dirty ({len(lines)} paths)"


def render_release_notes(repo_root: Path) -> str:
    release_dir = repo_root / "artifacts" / "release"
    manifest = read_json(release_dir / "release-manifest.json")
    readiness = read_json(release_dir / "release-readiness.json")
    publish_plan = read_json(release_dir / "release-publish-plan.json")

    backend_manifest = manifest.get("backend", {})
    backend_plan = publish_plan.get("backend", {})
    backend_git = backend_manifest.get("git", {})
    distribution = backend_plan.get("distributionManagement", {})
    units = backend_plan.get("units", [])
    applications = backend_plan.get("applications", {}).get("units", [])

    grouped_units: dict[str, list[dict[str, Any]]] = defaultdict(list)
    for unit in units:
        if isinstance(unit, dict):
            grouped_units[str(unit.get("layer") or "unknown")].append(unit)

    blockers = [
        blocker
        for blocker in publish_plan.get("blockers", [])
        if isinstance(blocker, str) and blocker.startswith("frontend ") is False
    ]
    next_actions = backend_plan.get("nextActions", [])

    lines: list[str] = []
    lines.append("# Backend Release Notes")
    lines.append("")
    lines.append(f"Generated at: {datetime.now(timezone.utc).isoformat()}")
    lines.append("")

    lines.append("## Release Metadata")
    lines.append(f"- Version: `{backend_manifest.get('version')}`")
    lines.append(f"- Channel: `{backend_plan.get('channel')}`")
    lines.append("- Release scope: `BOM / starter / module / app`")
    lines.append("- Compatibility level: `pending-manual-classification`")
    lines.append(f"- Java baseline: `{backend_manifest.get('javaVersion')}`")
    lines.append(f"- Repository root: `{backend_manifest.get('workspace')}`")
    lines.append(f"- Git branch: `{backend_git.get('branch')}`")
    lines.append(f"- Git commit: `{backend_git.get('commit')}`")
    lines.append(f"- Git state: `{summarize_dirty_status(backend_git.get('status'))}`")
    lines.append("")

    lines.append("## Change Summary")
    lines.append("- Scope this release against the units listed below and replace this placeholder with the actual changelog summary before formal publish.")
    lines.append("- If this remains a `SNAPSHOT` rehearsal, keep the note focused on validation outcome, blockers, and planned publish lane.")
    lines.append("")

    lines.append("## Publish Repositories")
    lines.append(f"- Release repository: `{distribution.get('releaseRepository') or '<missing>'}`")
    lines.append(f"- Snapshot repository: `{distribution.get('snapshotRepository') or '<missing>'}`")
    lines.append("")

    lines.append("## Release Units")
    for layer in ("dependencies", "kernel", "starters", "modules", "apps"):
        layer_units = grouped_units.get(layer, [])
        if not layer_units:
            continue
        lines.append(f"### {layer}")
        for unit in layer_units:
            blockers_preview = unit.get("blockers", [])
            blocker_suffix = ""
            if blockers_preview:
                blocker_suffix = f" | blockers: {', '.join(str(item) for item in blockers_preview)}"
            lines.append(
                f"- `{unit.get('artifactId')}` `{unit.get('version')}` [{unit.get('packaging')}] ({unit.get('path')}){blocker_suffix}"
            )
        lines.append("")

    lines.append("## Upgrade Actions")
    lines.append("- Confirm whether consumers should stay on the BOM only or also pin specific starters/modules for this release.")
    lines.append("- Document any configuration key changes, default behavior shifts, or API compatibility notes here before release.")
    lines.append("- If no consumer action is required, explicitly record `none` in the final published copy.")
    lines.append("")

    lines.append("## Test And Verification")
    for command in backend_manifest.get("recommendedChecks", []):
        lines.append(f"- Recommended: `{command}`")
    for action in next_actions:
        summary = action.get("summary")
        commands = action.get("commands", [])
        if summary:
            lines.append(f"- Next action: {summary}")
        for command in commands:
            lines.append(f"- Command: `{command}`")
    lines.append("")

    lines.append("## Application Image Rehearsal")
    if applications:
        for unit in applications:
            strategy = unit.get("strategy") or "unconfigured"
            suffix = ""
            if unit.get("blockers"):
                suffix = f" | blockers: {', '.join(str(item) for item in unit.get('blockers', []))}"
            lines.append(
                f"- `{unit.get('artifactId')}` via `{strategy}` ({unit.get('path')}){suffix}"
            )
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Known Limitations")
    if blockers:
        for blocker in blockers:
            lines.append(f"- {blocker}")
    else:
        lines.append("- None from the current publish rehearsal.")
    lines.append("")

    lines.append("## Release Readiness Context")
    lines.append(f"- Workspace ready: `{readiness.get('ready')}`")
    for blocker in readiness.get("blockers", []):
        lines.append(f"- Preflight blocker: {blocker}")
    lines.append("")

    lines.append("## Publish Record Template")
    lines.append("- 发布版本:")
    lines.append("- 发布日期:")
    lines.append("- 发布层级: BOM / starter / module / app")
    lines.append("- 影响模块:")
    lines.append("- 兼容性级别: major / minor / patch")
    lines.append("- 变更摘要:")
    lines.append("- 升级动作:")
    lines.append("- 配置变更:")
    lines.append("- 测试与校验:")
    lines.append("- 已知限制:")
    lines.append("")

    return "\n".join(lines) + "\n"


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate backend release notes from Soar release governance artifacts."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the backend release notes markdown to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    content = render_release_notes(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(content, encoding="utf-8")
    print(f"Backend release notes written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
