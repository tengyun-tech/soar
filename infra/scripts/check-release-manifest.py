#!/usr/bin/env python3

from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    script = repo_root / "infra" / "scripts" / "generate_release_manifest.py"

    generated = subprocess.check_output(
        [sys.executable, str(script)],
        text=True,
        cwd=repo_root,
    )
    manifest = json.loads(generated)

    errors: list[str] = []

    if not manifest.get("generatedAt"):
        errors.append("missing generatedAt")
    if manifest.get("repositoryRoot") != str(repo_root):
        errors.append("repositoryRoot does not match current workspace")

    frontend = manifest.get("frontend", {})
    backend = manifest.get("backend", {})
    quality_gates = manifest.get("qualityGates", [])

    frontend_units = frontend.get("releaseUnits", [])
    frontend_package_units = frontend.get("packageUnits", [])
    frontend_template_units = frontend.get("templateUnits", [])
    backend_units = backend.get("releaseUnits", [])
    backend_publish_units = backend.get("publishUnits", [])
    backend_application_units = backend.get("applicationUnits", [])
    backend_layers = {unit.get("layer") for unit in backend_units}
    backend_publish_layers = {unit.get("layer") for unit in backend_publish_units}
    backend_application_layers = {unit.get("layer") for unit in backend_application_units}
    quality_gate_ids = {
        gate.get("id") for gate in quality_gates if isinstance(gate, dict) and gate.get("id")
    }

    if not isinstance(quality_gates, list) or not quality_gates:
        errors.append("qualityGates should be a non-empty list")
    else:
        required_quality_gate_ids = {
            "governance",
            "frontend-lint",
            "frontend-prettier",
            "frontend-stylelint",
            "frontend-typecheck",
            "frontend-unit",
            "frontend-coverage",
            "frontend-e2e",
            "frontend-build",
            "backend-format",
            "backend-compile",
            "backend-unit",
            "backend-integration",
            "security-governance",
            "dependency-review",
            "release-artifacts",
        }
        missing_gate_ids = sorted(required_quality_gate_ids - quality_gate_ids)
        if missing_gate_ids:
            errors.append(
                "qualityGates should include required entries: "
                + ", ".join(missing_gate_ids)
            )
        for gate in quality_gates:
            if not isinstance(gate, dict):
                errors.append("qualityGates entries should be objects")
                continue
            if gate.get("scope") not in {"repository", "frontend", "backend"}:
                errors.append(
                    "qualityGates entries should declare repository/frontend/backend scope"
                )
            if not gate.get("category"):
                errors.append("qualityGates entries should include category")
            if not gate.get("summary"):
                errors.append("qualityGates entries should include summary")
            if not gate.get("rootCommand"):
                errors.append("qualityGates entries should include rootCommand")
        release_artifacts_gate = next(
            (
                gate
                for gate in quality_gates
                if isinstance(gate, dict) and gate.get("id") == "release-artifacts"
            ),
            None,
        )
        if not isinstance(release_artifacts_gate, dict):
            errors.append("qualityGates should include release-artifacts gate details")
        else:
            evidence_artifacts = release_artifacts_gate.get("evidenceArtifacts", [])
            if not isinstance(evidence_artifacts, list):
                errors.append("release-artifacts evidenceArtifacts should be a list")
            elif "artifacts/release/migration-gap-inventory.json" not in evidence_artifacts:
                errors.append(
                    "release-artifacts evidenceArtifacts should include artifacts/release/migration-gap-inventory.json"
                )
            elif "artifacts/release/migration-reduction-plan.json" not in evidence_artifacts:
                errors.append(
                    "release-artifacts evidenceArtifacts should include artifacts/release/migration-reduction-plan.json"
                )
            elif "artifacts/release/blueprint-completion-report.json" not in evidence_artifacts:
                errors.append(
                    "release-artifacts evidenceArtifacts should include artifacts/release/blueprint-completion-report.json"
                )
            elif "artifacts/release/worktree-staging-plan.md" not in evidence_artifacts:
                errors.append(
                    "release-artifacts evidenceArtifacts should include artifacts/release/worktree-staging-plan.md"
                )
        backend_unit_gate = next(
            (
                gate
                for gate in quality_gates
                if isinstance(gate, dict) and gate.get("id") == "backend-unit"
            ),
            None,
        )
        if not isinstance(backend_unit_gate, dict):
            errors.append("qualityGates should include backend-unit gate details")
        else:
            if backend_unit_gate.get("rootCommand") != "make boot-unit-test":
                errors.append("backend-unit rootCommand should stay aligned with make boot-unit-test")
            workspace_command = backend_unit_gate.get("workspaceCommand", "")
            if "modules/soar-module-report" not in workspace_command:
                errors.append("backend-unit workspaceCommand should include soar-module-report coverage")
            if "-Pwith-report" not in workspace_command:
                errors.append("backend-unit workspaceCommand should include with-report coverage")

    if frontend.get("workspace") != "soar-impl-web":
        errors.append("frontend workspace should be 'soar-impl-web'")
    if not frontend.get("packageManager"):
        errors.append("frontend packageManager is missing")
    if not frontend_units:
        errors.append("frontend releaseUnits is empty")
    if not frontend_package_units:
        errors.append("frontend packageUnits is empty")
    if not frontend_template_units:
        errors.append("frontend templateUnits is empty")
    if not any(unit.get("path") == "packages/config" for unit in frontend_units):
        errors.append("frontend release units should include packages/config")
    if not any(unit.get("path") == "templates/business-app" for unit in frontend_units):
        errors.append("frontend release units should include templates/business-app")
    if any(unit.get("kind") != "package" for unit in frontend_package_units):
        errors.append("frontend packageUnits should contain only package-kind entries")
    if any(unit.get("kind") != "template" for unit in frontend_template_units):
        errors.append("frontend templateUnits should contain only template-kind entries")
    if not isinstance(frontend.get("changesets"), list):
        errors.append("frontend changesets should be a list")

    if backend.get("workspace") != "soar-framework":
        errors.append("backend workspace should be 'soar-framework'")
    if not backend.get("version"):
        errors.append("backend version is missing")
    if backend.get("javaVersion") != "17":
        errors.append("backend javaVersion should be 17")
    backend_recommended_checks = backend.get("recommendedChecks", [])
    if not isinstance(backend_recommended_checks, list) or not backend_recommended_checks:
        errors.append("backend recommendedChecks should be a non-empty list")
    else:
        for required_check in (
            "make boot-format-check",
            "make boot-ci",
            "make boot-report-validate",
        ):
            if required_check not in backend_recommended_checks:
                errors.append(
                    f"backend recommendedChecks should include {required_check}"
                )
    if not backend_units:
        errors.append("backend releaseUnits is empty")
    if not backend_publish_units:
        errors.append("backend publishUnits is empty")
    if not backend_application_units:
        errors.append("backend applicationUnits is empty")
    for required_layer in ("dependencies", "kernel", "starters", "modules", "apps"):
        if required_layer not in backend_layers:
            errors.append(f"backend release units should include layer {required_layer}")
    for required_layer in ("dependencies", "kernel", "starters", "modules"):
        if required_layer not in backend_publish_layers:
            errors.append(f"backend publish units should include layer {required_layer}")
    if backend_application_layers != {"apps"}:
        errors.append("backend applicationUnits should contain only app-layer entries")
    if not any(unit.get("artifactId") == "soar-dependencies-bom" for unit in backend_units):
        errors.append("backend release units should include soar-dependencies-bom")
    if not any(unit.get("artifactId") == "soar-starter-web" for unit in backend_units):
        errors.append("backend release units should include soar-starter-web")
    if not any(unit.get("artifactId") == "soar-module-system" for unit in backend_units):
        errors.append("backend release units should include soar-module-system")
    if not any(unit.get("artifactId") == "soar-admin-app" for unit in backend_units):
        errors.append("backend release units should include soar-admin-app")
    if any(unit.get("layer") == "apps" for unit in backend_publish_units):
        errors.append("backend publishUnits should not include app-layer entries")
    if not any(unit.get("artifactId") == "soar-admin-app" for unit in backend_application_units):
        errors.append("backend applicationUnits should include soar-admin-app")

    if errors:
        for error in errors:
            print(f"Release manifest check failed: {error}", file=sys.stderr)
        return 1

    print("Release manifest check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
