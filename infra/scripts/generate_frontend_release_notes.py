#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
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
    changeset_report = read_json(release_dir / "frontend-changeset-report.json")
    readiness = read_json(release_dir / "release-readiness.json")
    publish_plan = read_json(release_dir / "release-publish-plan.json")

    frontend_manifest = manifest.get("frontend", {})
    frontend_plan = publish_plan.get("frontend", {})
    frontend_git = frontend_manifest.get("git", {})
    repo_context = changeset_report.get("repoContext", {})
    changesets = changeset_report.get("changesets", {})
    change_summary = changeset_report.get("changes", {})
    touched_release_units = change_summary.get("touchedReleaseUnits", [])
    touched_package_units = change_summary.get("touchedPackageUnits", [])
    touched_template_units = change_summary.get("touchedTemplateUnits", [])

    package_units = frontend_plan.get("packageUnits", [])
    template_units = frontend_plan.get("templateUnits", [])
    blockers = frontend_plan.get("blockers", [])
    next_actions = frontend_plan.get("nextActions", [])
    registry = frontend_plan.get("registry") or "<unconfigured>"
    registry_source = frontend_plan.get("registrySource") or "<none>"

    lines: list[str] = []
    lines.append("# Frontend Release Notes")
    lines.append("")
    lines.append(f"Generated at: {datetime.now(timezone.utc).isoformat()}")
    lines.append("")

    lines.append("## Release Metadata")
    lines.append(f"- Workspace: `{frontend_manifest.get('workspace')}`")
    lines.append(f"- Package manager: `{frontend_manifest.get('packageManager')}`")
    lines.append(f"- Git branch: `{frontend_git.get('branch')}`")
    lines.append(f"- Git commit: `{frontend_git.get('commit')}`")
    lines.append(f"- Git state: `{summarize_dirty_status(frontend_git.get('status'))}`")
    lines.append(f"- Changeset base ref: `{repo_context.get('baseRef')}`")
    lines.append(f"- Configured base branch: `{repo_context.get('configuredBaseBranch')}`")
    lines.append(f"- Changeset files: `{', '.join(changesets.get('files', [])) or '<none>'}`")
    lines.append(f"- Registry: `{registry}`")
    lines.append(f"- Registry source: `{registry_source}`")
    lines.append("")

    lines.append("## Change Summary")
    lines.append("- Use the touched release units below to replace this placeholder with the actual frontend changelog summary before formal publish.")
    lines.append("- If this remains a dry-run rehearsal, keep the note focused on touched units, registry readiness, and required version/changeset actions.")
    lines.append("")

    lines.append("## Package Release Units")
    if package_units:
        for unit in package_units:
            suffix = ""
            if unit.get("blockers"):
                suffix = f" | blockers: {', '.join(str(item) for item in unit.get('blockers', []))}"
            lines.append(
                f"- `{unit.get('name')}` `{unit.get('version')}` ({unit.get('path')}){suffix}"
            )
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Template Release Units")
    if template_units:
        for unit in template_units:
            suffix = ""
            if unit.get("blockers"):
                suffix = f" | blockers: {', '.join(str(item) for item in unit.get('blockers', []))}"
            lines.append(
                f"- `{unit.get('name')}` `{unit.get('version')}` ({unit.get('path')}){suffix}"
            )
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Touched Frontend Packages")
    if touched_package_units:
        for unit in touched_package_units:
            lines.append(f"- `{unit.get('name')}` ({unit.get('path')})")
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Touched Frontend Templates")
    if touched_template_units:
        for unit in touched_template_units:
            lines.append(f"- `{unit.get('name')}` ({unit.get('path')})")
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Upgrade Actions")
    lines.append("- Run `pnpm release:prepare` after confirming changesets and version bumps for the touched units.")
    lines.append("- Document any app-config, host/remote protocol, or public package API changes here before formal publish.")
    lines.append("- If no consumer action is required, explicitly record `none` in the final published copy.")
    lines.append("")

    lines.append("## Test And Verification")
    for command in frontend_manifest.get("recommendedChecks", []):
        lines.append(f"- Recommended: `{command}`")
    for action in next_actions:
        summary = action.get("summary")
        commands = action.get("commands", [])
        if summary:
            lines.append(f"- Next action: {summary}")
        for command in commands:
            lines.append(f"- Command: `{command}`")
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
    lines.append("- 发布层级: package / template")
    lines.append("- 影响单元:")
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
        description="Generate frontend release notes from Soar release governance artifacts."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the frontend release notes markdown to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    content = render_release_notes(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(content, encoding="utf-8")
    print(f"Frontend release notes written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
