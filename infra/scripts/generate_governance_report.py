#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
import subprocess
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


CHECKS = [
    {
        "id": "environment-baseline",
        "description": "Validate local or CI toolchain versions match the documented Node, pnpm, JDK, and Maven baseline.",
        "command": ["bash", "infra/scripts/check-env.sh"],
    },
    {
        "id": "environment-layer-governance",
        "description": "Validate frontend and backend reference apps keep four-layer environment/profile templates for development, test, staging, and production.",
        "command": ["python3", "infra/scripts/check-environment-layer-governance.py"],
    },
    {
        "id": "mode-isolation-governance",
        "description": "Validate development/test defaults stay isolated from staging/production-style capabilities across frontend env files and backend reference app profiles.",
        "command": ["python3", "infra/scripts/check-mode-isolation-governance.py"],
    },
    {
        "id": "security-governance",
        "description": "Validate the documented auth, file-access, import/export, masking follow-up, and mode-isolation security baseline stays aligned with the shared frontend and backend anchors.",
        "command": ["python3", "infra/scripts/check-security-governance.py"],
    },
    {
        "id": "data-masking-governance",
        "description": "Validate the minimum phone, email, and id-card masking helpers, tests, docs, and security references stay aligned across shared frontend and backend common layers.",
        "command": ["python3", "infra/scripts/check-data-masking-governance.py"],
    },
    {
        "id": "collaboration-governance",
        "description": "Validate architecture review and public capability onboarding/release workflows stay documented and anchored to current governance, release, and template/security checks.",
        "command": ["python3", "infra/scripts/check-collaboration-governance.py"],
    },
    {
        "id": "observability-alert-governance",
        "description": "Validate minimum backend metrics, frontend telemetry events, slow-request alert examples, and observability alerting documentation stay aligned.",
        "command": ["python3", "infra/scripts/check-observability-alert-governance.py"],
    },
    {
        "id": "pilot-adoption-governance",
        "description": "Validate the pilot adoption playbook, template/bootstrap anchors, reference app anchors, and trial onboarding evidence requirements stay documented and wired into governance.",
        "command": ["python3", "infra/scripts/check-pilot-adoption-governance.py"],
    },
    {
        "id": "compatibility-governance",
        "description": "Validate the cross-stack compatibility policy, upgrade evidence expectations, and versioning references stay documented and wired into governance.",
        "command": ["python3", "infra/scripts/check-compatibility-governance.py"],
    },
    {
        "id": "public-capability-governance",
        "description": "Validate the public capability review checklist, security/audit review expectations, and release evidence requirements stay documented and wired into governance.",
        "command": ["python3", "infra/scripts/check-public-capability-governance.py"],
    },
    {
        "id": "test-coverage-governance",
        "description": "Validate the documented unit/integration test baseline, current jacoco scope, frontend test anchors, and 70 percent coverage roadmap stay aligned.",
        "command": ["python3", "infra/scripts/check-test-coverage-governance.py"],
    },
    {
        "id": "migration-gap-baseline",
        "description": "Validate remaining frontend compatibility imports and backend yzkf-to-soar transition overlap do not regress beyond the tracked migration baseline.",
        "command": ["python3", "infra/scripts/check_migration_gap_baseline.py"],
    },
    {
        "id": "workspace-deps",
        "description": "Validate frontend workspace dependencies do not use local link paths or absolute machine paths.",
        "command": ["bash", "infra/scripts/check-workspace-deps.sh"],
    },
    {
        "id": "frontend-api-boundary",
        "description": "Validate frontend pages and packages do not bypass runtime config by directly composing the API base URL.",
        "command": ["bash", "infra/scripts/check-frontend-api-boundary.sh"],
    },
    {
        "id": "frontend-prettier-governance",
        "description": "Validate the frontend prettier baseline stays wired into the workspace scripts, scoped formatting targets, and CI/docs contract.",
        "command": ["python3", "infra/scripts/check-frontend-prettier-governance.py"],
    },
    {
        "id": "frontend-stylelint-governance",
        "description": "Validate the frontend stylelint baseline stays wired into the workspace scripts, template coverage, and CI/docs contract.",
        "command": ["python3", "infra/scripts/check-frontend-stylelint-governance.py"],
    },
    {
        "id": "main-shell-api-boundary",
        "description": "Validate apps/main views and components consume public API packages instead of app-local @/api modules.",
        "command": ["bash", "infra/scripts/check-main-shell-api-boundary.sh"],
    },
    {
        "id": "frontend-federation-governance",
        "description": "Validate the documented host/remote federation protocol stays aligned across @soar/build helpers, apps/main, and the business-app template.",
        "command": ["python3", "infra/scripts/check-frontend-federation-governance.py"],
    },
    {
        "id": "frontend-e2e-governance",
        "description": "Validate the Playwright baseline keeps covering business-app template key page flows instead of regressing to a shell-only smoke test.",
        "command": ["python3", "infra/scripts/check-frontend-e2e-governance.py"],
    },
    {
        "id": "frontend-template-bootstrap-governance",
        "description": "Validate the business-app template keeps a reusable bootstrap entrypoint, template hygiene files, and documented app-generation workflow.",
        "command": ["python3", "infra/scripts/check-frontend-template-bootstrap-governance.py"],
    },
    {
        "id": "backend-template-bootstrap-governance",
        "description": "Validate the backend example app keeps a reusable bootstrap entrypoint, replacement contract, and documented app-generation workflow.",
        "command": ["python3", "infra/scripts/check-backend-template-bootstrap-governance.py"],
    },
    {
        "id": "frontend-ui-governance",
        "description": "Validate @soar/ui keeps a concrete design-token baseline with presets, CSS variable helpers, tests, and aligned documentation.",
        "command": ["python3", "infra/scripts/check-frontend-ui-governance.py"],
    },
    {
        "id": "frontend-observability",
        "description": "Validate the frontend observability baseline stays wired in the core package, template app, and main shell startup path.",
        "command": ["bash", "infra/scripts/check-frontend-observability-baseline.sh"],
    },
    {
        "id": "frontend-config-governance",
        "description": "Validate frontend runtime config schema checks stay wired in @soar/config, the main shell bootstrap, and the business-app template entrypoint.",
        "command": ["python3", "infra/scripts/check-frontend-config-governance.py"],
    },
    {
        "id": "frontend-package-governance",
        "description": "Validate public frontend workspace packages keep explicit exports and typed runtime entries.",
        "command": ["python3", "infra/scripts/check-frontend-package-governance.py"],
    },
    {
        "id": "backend-app-contract-governance",
        "description": "Validate the admin/example reference apps keep the /framework/.../health and /capabilities controller contracts plus their typed contract tests.",
        "command": ["python3", "infra/scripts/check-backend-app-contract-governance.py"],
    },
    {
        "id": "backend-config-governance",
        "description": "Validate soar.app schema annotations, starter-level property binding tests, reference app metadata, and /framework/.../config contract assertions stay aligned.",
        "command": ["python3", "infra/scripts/check-backend-config-governance.py"],
    },
    {
        "id": "interface-protocol-governance",
        "description": "Validate the shared response wrapper, error-code baseline, frontend protocol types, framework example clients, and app-level contract tests stay aligned with the documented interface governance.",
        "command": ["python3", "infra/scripts/check-interface-protocol-governance.py"],
    },
    {
        "id": "backend-observability",
        "description": "Validate the backend observability starter, reference apps, and contract tests keep the traceId and audits baseline wired in.",
        "command": ["bash", "infra/scripts/check-backend-observability-baseline.sh"],
    },
    {
        "id": "backend-bom-governance",
        "description": "Validate kernel, starters, modules, and apps import soar-dependencies-bom and do not hardcode soar-* dependency versions.",
        "command": ["python3", "infra/scripts/check-backend-bom-governance.py"],
    },
    {
        "id": "backend-format-governance",
        "description": "Validate the backend root POM, Makefile, and release docs keep the Spotless-based Java formatting baseline wired in.",
        "command": ["python3", "infra/scripts/check-backend-format-governance.py"],
    },
    {
        "id": "backend-logging-governance",
        "description": "Validate backend src/main Java code does not regress to printStackTrace or System.out/System.err print statements instead of structured logging.",
        "command": ["python3", "infra/scripts/check-backend-logging-governance.py"],
    },
    {
        "id": "backend-jacoco-governance",
        "description": "Validate the root jacoco coverage gate, starter-level opt-in, and starter test skeleton that keeps backend coverage enforcement scoped to soar-starter-* modules.",
        "command": ["python3", "infra/scripts/check-backend-jacoco-governance.py"],
    },
    {
        "id": "backend-module-test-governance",
        "description": "Validate the dedicated backend module test lane, module auto-configuration test anchors, and CI/docs alignment stay in place.",
        "command": ["python3", "infra/scripts/check-backend-module-test-governance.py"],
    },
    {
        "id": "frontend-changeset",
        "description": "Validate release-tracked frontend changes include a changeset entry.",
        "command": ["bash", "infra/scripts/check-frontend-changeset.sh"],
    },
    {
        "id": "docs-baseline",
        "description": "Validate required documentation baseline files are present.",
        "command": ["bash", "infra/scripts/check-docs-baseline.sh"],
    },
    {
        "id": "component-usage-governance",
        "description": "Validate the component usage guide stays aligned with @soar/component subpath exports, @soar/ui transition role, and real app import examples.",
        "command": ["python3", "infra/scripts/check-component-usage-governance.py"],
    },
    {
        "id": "docs-example-governance",
        "description": "Validate public capability docs keep pointing to the business-app template and backend reference apps, and that those minimum example assets still exist.",
        "command": ["python3", "infra/scripts/check-docs-example-governance.py"],
    },
    {
        "id": "frontend-versioning-governance",
        "description": "Validate the frontend versioning strategy, changeset-based release record expectations, and release-note workflow stay documented and wired into the docs baseline.",
        "command": ["python3", "infra/scripts/check-frontend-versioning-governance.py"],
    },
    {
        "id": "ci-contract",
        "description": "Validate the root Makefile, GitHub Actions workflow, and CI guide stay aligned on the shared governance and release-artifact contract.",
        "command": ["python3", "infra/scripts/check-ci-contract.py"],
    },
    {
        "id": "typed-bridge-runtime",
        "description": "Validate runtime code paths no longer use legacy Result response types.",
        "command": ["bash", "infra/scripts/check-typed-bridge-baseline.sh"],
    },
    {
        "id": "typed-bridge-docs",
        "description": "Validate controller return docs no longer mention legacy Result.",
        "command": ["bash", "infra/scripts/check-typed-bridge-docs.sh"],
    },
    {
        "id": "typed-bridge-messages",
        "description": "Validate typed bridge failure paths no longer reuse legacy success wording.",
        "command": ["bash", "infra/scripts/check-typed-bridge-messages.sh"],
    },
    {
        "id": "controller-export-tests",
        "description": "Validate typed export endpoints keep explicit controller-level fileName or workId response coverage.",
        "command": ["python3", "infra/scripts/check-controller-export-tests.py"],
    },
    {
        "id": "release-manifest",
        "description": "Validate release manifest structure and required release units.",
        "command": ["python3", "infra/scripts/check-release-manifest.py"],
    },
]


def run_check(repo_root: Path, check: dict[str, Any]) -> dict[str, Any]:
    completed = subprocess.run(
        check["command"],
        cwd=repo_root,
        capture_output=True,
        text=True,
    )
    output = "\n".join(
        part for part in (completed.stdout.strip(), completed.stderr.strip()) if part
    )
    return {
        "id": check["id"],
        "description": check["description"],
        "command": check["command"],
        "passed": completed.returncode == 0,
        "exitCode": completed.returncode,
        "output": output,
    }


def build_report(repo_root: Path) -> dict[str, Any]:
    checks = [run_check(repo_root, check) for check in CHECKS]
    passed = sum(1 for check in checks if check["passed"])
    failed = len(checks) - passed
    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "repositoryRoot": str(repo_root),
        "summary": {
            "totalChecks": len(checks),
            "passedChecks": passed,
            "failedChecks": failed,
            "ready": failed == 0,
        },
        "checks": checks,
    }


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate a structured governance report for Soar root quality gates."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the governance report JSON to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    report = build_report(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"Governance report written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
