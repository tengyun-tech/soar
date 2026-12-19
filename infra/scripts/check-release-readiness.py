#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
import tempfile
import subprocess
import sys
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


def load_manifest(repo_root: Path, manifest_path: Path | None) -> dict[str, Any]:
    if manifest_path is not None:
        return json.loads(manifest_path.read_text(encoding="utf-8"))

    script = repo_root / "infra" / "scripts" / "generate_release_manifest.py"
    generated = subprocess.check_output(
        [sys.executable, str(script)],
        text=True,
        cwd=repo_root,
    )
    return json.loads(generated)


def load_frontend_changeset_report(repo_root: Path) -> dict[str, Any] | None:
    script = repo_root / "infra" / "scripts" / "report-frontend-changeset.py"
    try:
        generated = subprocess.check_output(
            [sys.executable, str(script)],
            text=True,
            cwd=repo_root,
        )
    except subprocess.CalledProcessError:
        return None
    return json.loads(generated)


def load_environment_baseline(repo_root: Path) -> dict[str, Any] | None:
    script = repo_root / "infra" / "scripts" / "check-env.sh"
    with tempfile.NamedTemporaryFile(suffix=".json", delete=False) as tmp:
        report_path = Path(tmp.name)

    try:
        subprocess.run(
            ["bash", str(script), "--report", str(report_path)],
            text=True,
            cwd=repo_root,
            check=False,
            capture_output=True,
        )
        if not report_path.exists():
            return None
        return json.loads(report_path.read_text(encoding="utf-8"))
    finally:
        report_path.unlink(missing_ok=True)


def build_blockers(
    manifest: dict[str, Any],
    environment_baseline: dict[str, Any] | None,
    allow_dirty_frontend: bool,
    allow_dirty_backend: bool,
) -> list[str]:
    blockers: list[str] = []

    frontend = manifest.get("frontend", {})
    backend = manifest.get("backend", {})
    frontend_git = frontend.get("git", {})
    backend_git = backend.get("git", {})

    if not frontend_git.get("commit"):
        blockers.append("frontend git commit metadata is missing")
    if not backend_git.get("commit"):
        blockers.append("backend git commit metadata is missing")

    if frontend.get("changesetRequired"):
        changes = frontend.get("releaseTrackedChanges", [])
        preview = ", ".join(changes[:5]) if changes else "release-tracked frontend files"
        blockers.append(
            f"frontend release-tracked changes are missing a changeset: {preview}"
        )

    frontend_status = (frontend_git.get("status") or "").strip()
    backend_status = (backend_git.get("status") or "").strip()
    if frontend_status and not allow_dirty_frontend:
        blockers.append("frontend workspace has uncommitted changes")
    if backend_status and not allow_dirty_backend:
        blockers.append("backend workspace has uncommitted changes")

    if environment_baseline is not None and environment_baseline.get("ready") is False:
        blockers.append("environment baseline does not match documented Node, pnpm, JDK, and Maven requirements")

    return blockers


def build_report(
    manifest: dict[str, Any],
    blockers: list[str],
    environment_baseline: dict[str, Any] | None,
    allow_dirty_frontend: bool,
    allow_dirty_backend: bool,
    frontend_changeset_report: dict[str, Any] | None,
) -> dict[str, Any]:
    frontend_changeset_summary: dict[str, Any] | None = None
    if frontend_changeset_report is not None:
        frontend_changeset_summary = {
            "warnings": frontend_changeset_report.get("warnings", []),
            "required": frontend_changeset_report.get("changesets", {}).get("required"),
            "files": frontend_changeset_report.get("changesets", {}).get("files", []),
            "baseRef": frontend_changeset_report.get("repoContext", {}).get("baseRef"),
            "configuredBaseBranch": frontend_changeset_report.get("repoContext", {}).get("configuredBaseBranch"),
            "touchedReleaseUnits": frontend_changeset_report.get("changes", {}).get("touchedReleaseUnits", []),
            "touchedPackageUnits": frontend_changeset_report.get("changes", {}).get("touchedPackageUnits", []),
            "touchedTemplateUnits": frontend_changeset_report.get("changes", {}).get("touchedTemplateUnits", []),
        }

    next_actions: list[dict[str, Any]] = []
    if frontend_changeset_summary and frontend_changeset_summary.get("required"):
        next_actions.append(
            {
                "id": "frontend_changeset",
                "summary": "Add at least one changeset entry for the touched frontend release units.",
                "commands": [
                    "cd soar-web && pnpm changeset",
                    "make changeset-report",
                ],
                "releaseUnits": frontend_changeset_summary.get("touchedReleaseUnits", []),
            }
        )
    if not allow_dirty_frontend and "frontend workspace has uncommitted changes" in blockers:
        next_actions.append(
            {
                "id": "frontend_commit_state",
                "summary": "Commit or intentionally discard soar-web working tree changes before treating the build as releasable.",
                "commands": [
                    "git -C soar-web status --short",
                ],
            }
        )
    if not allow_dirty_backend and "backend workspace has uncommitted changes" in blockers:
        next_actions.append(
            {
                "id": "backend_commit_state",
                "summary": "Commit or intentionally discard soar-boot working tree changes before treating the build as releasable.",
                "commands": [
                    "git -C soar-boot status --short",
                ],
            }
        )
    if environment_baseline is not None and environment_baseline.get("ready") is False:
        next_actions.append(
            {
                "id": "environment_baseline",
                "summary": "Align local Node, pnpm, JDK, and Maven versions with the documented framework baseline before treating the workspace as releasable.",
                "commands": [
                    "make doctor-bootstrap",
                    "make doctor",
                    "make doctor-report",
                ],
                "errors": environment_baseline.get("errors", []),
            }
        )

    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "ready": not blockers,
        "blockers": blockers,
        "nextActions": next_actions,
        "options": {
            "allowDirtyFrontend": allow_dirty_frontend,
            "allowDirtyBackend": allow_dirty_backend,
        },
        "manifestSummary": {
            "repositoryRoot": manifest.get("repositoryRoot"),
            "frontendCommit": manifest.get("frontend", {}).get("git", {}).get("commit"),
            "backendCommit": manifest.get("backend", {}).get("git", {}).get("commit"),
            "frontendChangesetRequired": manifest.get("frontend", {}).get("changesetRequired"),
        },
        "environmentSummary": {
            "ready": None if environment_baseline is None else environment_baseline.get("ready"),
            "errors": [] if environment_baseline is None else environment_baseline.get("errors", []),
            "actual": {} if environment_baseline is None else environment_baseline.get("actual", {}),
            "requirements": {} if environment_baseline is None else environment_baseline.get("requirements", {}),
        },
        "frontendChangesetSummary": frontend_changeset_summary,
    }


def emit_text_report(blockers: list[str]) -> None:
    if blockers:
        print("Release readiness check found blockers:")
        for blocker in blockers:
            print(f"- {blocker}")
        return
    print("Release readiness check passed")


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Check whether the current Soar framework workspace is ready for a traceable release."
    )
    parser.add_argument(
        "--manifest",
        type=Path,
        help="Read an existing release manifest JSON instead of generating one.",
    )
    parser.add_argument(
        "--allow-dirty-frontend",
        action="store_true",
        help="Do not fail when soar-web has uncommitted changes.",
    )
    parser.add_argument(
        "--allow-dirty-backend",
        action="store_true",
        help="Do not fail when soar-boot has uncommitted changes.",
    )
    parser.add_argument(
        "--report-only",
        action="store_true",
        help="Always exit successfully after printing readiness blockers.",
    )
    parser.add_argument(
        "--output",
        type=Path,
        help="Write a JSON readiness report to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    manifest = load_manifest(repo_root, args.manifest)
    frontend_changeset_report = load_frontend_changeset_report(repo_root)
    environment_baseline = load_environment_baseline(repo_root)
    blockers = build_blockers(
        manifest,
        environment_baseline,
        allow_dirty_frontend=args.allow_dirty_frontend,
        allow_dirty_backend=args.allow_dirty_backend,
    )
    report = build_report(
        manifest,
        blockers,
        environment_baseline,
        allow_dirty_frontend=args.allow_dirty_frontend,
        allow_dirty_backend=args.allow_dirty_backend,
        frontend_changeset_report=frontend_changeset_report,
    )

    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(
            json.dumps(report, ensure_ascii=False, indent=2) + "\n",
            encoding="utf-8",
        )

    emit_text_report(blockers)
    return 0 if args.report_only or not blockers else 1


if __name__ == "__main__":
    raise SystemExit(main())
