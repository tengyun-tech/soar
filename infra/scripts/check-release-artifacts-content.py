#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import Any


REQUIRED_GOVERNANCE_CHECK_IDS = [
    "environment-baseline",
    "environment-layer-governance",
    "mode-isolation-governance",
    "security-governance",
    "data-masking-governance",
    "collaboration-governance",
    "observability-alert-governance",
    "pilot-adoption-governance",
    "compatibility-governance",
    "public-capability-governance",
    "test-coverage-governance",
    "migration-gap-baseline",
    "workspace-deps",
    "frontend-api-boundary",
    "frontend-prettier-governance",
    "frontend-stylelint-governance",
    "main-shell-api-boundary",
    "frontend-federation-governance",
    "frontend-e2e-governance",
    "frontend-template-bootstrap-governance",
    "backend-template-bootstrap-governance",
    "frontend-ui-governance",
    "frontend-observability",
    "frontend-config-governance",
    "frontend-package-governance",
    "backend-app-contract-governance",
    "backend-config-governance",
    "interface-protocol-governance",
    "backend-observability",
    "backend-bom-governance",
    "backend-format-governance",
    "backend-logging-governance",
    "backend-jacoco-governance",
    "backend-module-test-governance",
    "frontend-changeset",
    "docs-baseline",
    "component-usage-governance",
    "docs-example-governance",
    "frontend-versioning-governance",
    "ci-contract",
    "typed-bridge-runtime",
    "typed-bridge-docs",
    "typed-bridge-messages",
    "controller-export-tests",
    "release-manifest",
]


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def validate_release_manifest(repo_root: Path, path: Path) -> list[str]:
    manifest = read_json(path)
    errors: list[str] = []
    if manifest.get("repositoryRoot") != str(repo_root):
        errors.append("release-manifest repositoryRoot does not match current workspace")
    quality_gates = manifest.get("qualityGates")
    if not isinstance(quality_gates, list) or not quality_gates:
        errors.append("release-manifest qualityGates should be a non-empty list")
    else:
        quality_gate_ids = [
            gate.get("id") for gate in quality_gates if isinstance(gate, dict)
        ]
        for gate_id in (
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
        ):
            if gate_id not in quality_gate_ids:
                errors.append(f"release-manifest qualityGates should include {gate_id}")
        release_artifacts_gate = next(
            (
                gate
                for gate in quality_gates
                if isinstance(gate, dict) and gate.get("id") == "release-artifacts"
            ),
            None,
        )
        if not isinstance(release_artifacts_gate, dict):
            errors.append("release-manifest release-artifacts quality gate should be present")
        else:
            evidence_artifacts = release_artifacts_gate.get("evidenceArtifacts", [])
            if not isinstance(evidence_artifacts, list):
                errors.append("release-manifest release-artifacts evidenceArtifacts should be a list")
            elif "artifacts/release/migration-gap-inventory.json" not in evidence_artifacts:
                errors.append(
                    "release-manifest release-artifacts evidenceArtifacts should include migration-gap-inventory.json"
                )
            elif "artifacts/release/migration-reduction-plan.json" not in evidence_artifacts:
                errors.append(
                    "release-manifest release-artifacts evidenceArtifacts should include migration-reduction-plan.json"
                )
            elif "artifacts/release/blueprint-completion-report.json" not in evidence_artifacts:
                errors.append(
                    "release-manifest release-artifacts evidenceArtifacts should include blueprint-completion-report.json"
                )
            elif "artifacts/release/worktree-staging-plan.md" not in evidence_artifacts:
                errors.append(
                    "release-manifest release-artifacts evidenceArtifacts should include worktree-staging-plan.md"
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
            errors.append("release-manifest backend-unit quality gate should be present")
        else:
            workspace_command = backend_unit_gate.get("workspaceCommand", "")
            if "modules/soar-module-report" not in workspace_command:
                errors.append("release-manifest backend-unit workspaceCommand should include soar-module-report")
            if "-Pwith-report" not in workspace_command:
                errors.append("release-manifest backend-unit workspaceCommand should include with-report coverage")
    frontend = manifest.get("frontend")
    backend = manifest.get("backend")
    if not isinstance(frontend, dict):
        errors.append("release-manifest frontend section is missing")
    else:
        if frontend.get("workspace") != "soar-impl-web":
            errors.append("release-manifest frontend workspace should be 'soar-impl-web'")
        if not isinstance(frontend.get("releaseUnits"), list) or not frontend.get("releaseUnits"):
            errors.append("release-manifest frontend releaseUnits should be a non-empty list")
        if not isinstance(frontend.get("packageUnits"), list) or not frontend.get("packageUnits"):
            errors.append("release-manifest frontend packageUnits should be a non-empty list")
        if not isinstance(frontend.get("templateUnits"), list) or not frontend.get("templateUnits"):
            errors.append("release-manifest frontend templateUnits should be a non-empty list")
    if not isinstance(backend, dict):
        errors.append("release-manifest backend section is missing")
    else:
        if backend.get("workspace") != "soar-framework":
            errors.append("release-manifest backend workspace should be 'soar-framework'")
        if not isinstance(backend.get("releaseUnits"), list) or not backend.get("releaseUnits"):
            errors.append("release-manifest backend releaseUnits should be a non-empty list")
        if not isinstance(backend.get("publishUnits"), list) or not backend.get("publishUnits"):
            errors.append("release-manifest backend publishUnits should be a non-empty list")
        if not isinstance(backend.get("applicationUnits"), list) or not backend.get("applicationUnits"):
            errors.append("release-manifest backend applicationUnits should be a non-empty list")
    return errors


def validate_frontend_changeset_report(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []
    repo_context = report.get("repoContext")
    if not isinstance(repo_context, dict):
        errors.append("frontend-changeset-report repoContext is missing")
    else:
        if not repo_context.get("baseRef"):
            errors.append("frontend-changeset-report repoContext.baseRef is missing")
        if not repo_context.get("configuredBaseBranch"):
            errors.append("frontend-changeset-report repoContext.configuredBaseBranch is missing")
    changesets = report.get("changesets")
    if not isinstance(changesets, dict):
        errors.append("frontend-changeset-report changesets section is missing")
    else:
        if not isinstance(changesets.get("required"), bool):
            errors.append("frontend-changeset-report changesets.required should be boolean")
        if not isinstance(changesets.get("files"), list):
            errors.append("frontend-changeset-report changesets.files should be a list")
    changes = report.get("changes")
    if not isinstance(changes, dict):
        errors.append("frontend-changeset-report changes section is missing")
    else:
        touched = changes.get("touchedReleaseUnits")
        if not isinstance(touched, list) or not touched:
            errors.append("frontend-changeset-report changes.touchedReleaseUnits should be a non-empty list")
        if not isinstance(changes.get("touchedPackageUnits"), list):
            errors.append("frontend-changeset-report changes.touchedPackageUnits should be a list")
        if not isinstance(changes.get("touchedTemplateUnits"), list):
            errors.append("frontend-changeset-report changes.touchedTemplateUnits should be a list")
    return errors


def validate_release_readiness(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []
    if not isinstance(report.get("ready"), bool):
        errors.append("release-readiness ready should be boolean")
    if not isinstance(report.get("blockers"), list):
        errors.append("release-readiness blockers should be a list")
    if not isinstance(report.get("nextActions"), list):
        errors.append("release-readiness nextActions should be a list")
    blockers = report.get("blockers", [])
    next_actions = report.get("nextActions", [])
    blocker_list = blockers if isinstance(blockers, list) else []
    next_action_list = next_actions if isinstance(next_actions, list) else []
    summary = report.get("frontendChangesetSummary")
    if not isinstance(summary, dict):
        errors.append("release-readiness frontendChangesetSummary is missing")
    else:
        if not isinstance(summary.get("required"), bool):
            errors.append("release-readiness frontendChangesetSummary.required should be boolean")
        if not isinstance(summary.get("touchedReleaseUnits"), list):
            errors.append("release-readiness frontendChangesetSummary.touchedReleaseUnits should be a list")
        if not isinstance(summary.get("touchedPackageUnits"), list):
            errors.append("release-readiness frontendChangesetSummary.touchedPackageUnits should be a list")
        if not isinstance(summary.get("touchedTemplateUnits"), list):
            errors.append("release-readiness frontendChangesetSummary.touchedTemplateUnits should be a list")
        frontend_changeset_blocker = next(
            (
                blocker
                for blocker in blocker_list
                if isinstance(blocker, str)
                and blocker.startswith("frontend release-tracked changes are missing a changeset:")
            ),
            None,
        )
        frontend_changeset_action = next(
            (
                item
                for item in next_action_list
                if isinstance(item, dict) and item.get("id") == "frontend_changeset"
            ),
            None,
        )
        if summary.get("required") is True:
            if frontend_changeset_blocker is None:
                errors.append("release-readiness blockers should include frontend changeset blocker when frontendChangesetSummary.required is true")
            if frontend_changeset_action is None:
                errors.append("release-readiness nextActions should include frontend_changeset when frontendChangesetSummary.required is true")
            elif frontend_changeset_action.get("releaseUnits") != summary.get("touchedReleaseUnits"):
                errors.append("release-readiness frontend_changeset nextActions.releaseUnits should match frontendChangesetSummary.touchedReleaseUnits")
    frontend_dirty_action = next(
        (
            item
            for item in next_action_list
            if isinstance(item, dict) and item.get("id") == "frontend_commit_state"
        ),
        None,
    )
    backend_dirty_action = next(
        (
            item
            for item in next_action_list
            if isinstance(item, dict) and item.get("id") == "backend_commit_state"
        ),
        None,
    )
    if "frontend workspace has uncommitted changes" in blocker_list and frontend_dirty_action is None:
        errors.append("release-readiness nextActions should include frontend_commit_state when frontend workspace is blocked")
    if "backend workspace has uncommitted changes" in blocker_list and backend_dirty_action is None:
        errors.append("release-readiness nextActions should include backend_commit_state when backend workspace is blocked")
    environment_summary = report.get("environmentSummary")
    if not isinstance(environment_summary, dict):
        errors.append("release-readiness environmentSummary is missing")
    else:
        if not isinstance(environment_summary.get("ready"), bool):
            errors.append("release-readiness environmentSummary.ready should be boolean")
        if not isinstance(environment_summary.get("errors"), list):
            errors.append("release-readiness environmentSummary.errors should be a list")
        if (
            environment_summary.get("ready") is False
            and isinstance(blockers, list)
            and "environment baseline does not match documented Node, pnpm, JDK, and Maven requirements"
            not in blockers
        ):
            errors.append("release-readiness blockers should include environment baseline mismatch when environmentSummary.ready is false")
        if environment_summary.get("ready") is False and isinstance(next_actions, list):
            action = next(
                (
                    item
                    for item in next_action_list
                    if isinstance(item, dict) and item.get("id") == "environment_baseline"
                ),
                None,
            )
            if action is None:
                errors.append("release-readiness nextActions should include environment_baseline when environmentSummary.ready is false")
            elif action.get("errors") != environment_summary.get("errors"):
                errors.append("release-readiness environment_baseline nextActions.errors should match environmentSummary.errors")
    return errors


def validate_governance_report(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []
    summary = report.get("summary")
    checks = report.get("checks")

    if not isinstance(summary, dict):
        errors.append("governance-report summary is missing")
    else:
        for field in ("totalChecks", "passedChecks", "failedChecks"):
            if not isinstance(summary.get(field), int):
                errors.append(f"governance-report summary.{field} should be integer")
        if not isinstance(summary.get("ready"), bool):
            errors.append("governance-report summary.ready should be boolean")

    if not isinstance(checks, list) or not checks:
        errors.append("governance-report checks should be a non-empty list")
    else:
        check_ids = [check.get("id") for check in checks if isinstance(check, dict)]
        missing_ids = [
            check_id for check_id in REQUIRED_GOVERNANCE_CHECK_IDS if check_id not in check_ids
        ]
        if missing_ids:
            errors.append(
                "governance-report is missing required checks: " + ", ".join(missing_ids)
            )

    return errors


def validate_environment_baseline(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []
    requirements = report.get("requirements")
    actual = report.get("actual")
    version_files = report.get("versionFiles")
    workspace_metadata = report.get("workspaceMetadata")
    mismatches = report.get("errors")

    if not isinstance(report.get("ready"), bool):
        errors.append("env-baseline ready should be boolean")
    if not isinstance(requirements, dict):
        errors.append("env-baseline requirements is missing")
    else:
        for field in ("node", "pnpm", "jdk", "maven"):
            if not requirements.get(field):
                errors.append(f"env-baseline requirements.{field} is missing")
    if not isinstance(actual, dict):
        errors.append("env-baseline actual is missing")
    else:
        for field in ("node", "pnpm", "jdk", "maven"):
            if not actual.get(field):
                errors.append(f"env-baseline actual.{field} is missing")
    if not isinstance(version_files, dict):
        errors.append("env-baseline versionFiles is missing")
    else:
        node_file = version_files.get("node")
        frontend_node_file = version_files.get("frontendNode")
        jdk_file = version_files.get("jdk")
        if not isinstance(node_file, dict):
            errors.append("env-baseline versionFiles.node is missing")
        else:
            if node_file.get("path") != ".nvmrc":
                errors.append("env-baseline versionFiles.node.path should be '.nvmrc'")
            if not node_file.get("value"):
                errors.append("env-baseline versionFiles.node.value is missing")
        if not isinstance(frontend_node_file, dict):
            errors.append("env-baseline versionFiles.frontendNode is missing")
        else:
            if frontend_node_file.get("path") != "soar-web/.nvmrc":
                errors.append("env-baseline versionFiles.frontendNode.path should be 'soar-web/.nvmrc'")
            if not frontend_node_file.get("value"):
                errors.append("env-baseline versionFiles.frontendNode.value is missing")
            if isinstance(node_file, dict) and node_file.get("value") and frontend_node_file.get("value") != node_file.get("value"):
                errors.append("env-baseline versionFiles.frontendNode.value should match versionFiles.node.value")
        if not isinstance(jdk_file, dict):
            errors.append("env-baseline versionFiles.jdk is missing")
        else:
            if jdk_file.get("path") != ".java-version":
                errors.append("env-baseline versionFiles.jdk.path should be '.java-version'")
            if not jdk_file.get("value"):
                errors.append("env-baseline versionFiles.jdk.value is missing")
    if not isinstance(workspace_metadata, dict):
        errors.append("env-baseline workspaceMetadata is missing")
    else:
        frontend_metadata = workspace_metadata.get("frontend")
        if not isinstance(frontend_metadata, dict):
            errors.append("env-baseline workspaceMetadata.frontend is missing")
        else:
            if frontend_metadata.get("path") != "soar-web/package.json":
                errors.append("env-baseline workspaceMetadata.frontend.path should be 'soar-web/package.json'")
            if frontend_metadata.get("packageManager") != "pnpm@9.0.0":
                errors.append("env-baseline workspaceMetadata.frontend.packageManager should be 'pnpm@9.0.0'")
            frontend_engines = frontend_metadata.get("engines")
            if not isinstance(frontend_engines, dict):
                errors.append("env-baseline workspaceMetadata.frontend.engines is missing")
            else:
                if frontend_engines.get("node") != "20.19.0":
                    errors.append("env-baseline workspaceMetadata.frontend.engines.node should be '20.19.0'")
                if frontend_engines.get("pnpm") != ">=9 <10":
                    errors.append("env-baseline workspaceMetadata.frontend.engines.pnpm should be '>=9 <10'")
    if not isinstance(mismatches, list):
        errors.append("env-baseline errors should be a list")

    return errors


def validate_release_publish_plan(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []

    if not isinstance(report.get("ready"), bool):
        errors.append("release-publish-plan ready should be boolean")
    if not isinstance(report.get("publishable"), bool):
        errors.append("release-publish-plan publishable should be boolean")
    if not isinstance(report.get("blockers"), list):
        errors.append("release-publish-plan blockers should be a list")
    next_actions_root = report.get("nextActions")
    if not isinstance(next_actions_root, dict):
        errors.append("release-publish-plan nextActions should be an object")
    else:
        for section in ("preflight", "frontend", "backend"):
            if not isinstance(next_actions_root.get(section), list):
                errors.append(f"release-publish-plan nextActions.{section} should be a list")

    preflight = report.get("preflight")
    if not isinstance(preflight, dict):
        errors.append("release-publish-plan preflight is missing")
    else:
        if not isinstance(preflight.get("ready"), bool):
            errors.append("release-publish-plan preflight.ready should be boolean")
        if not isinstance(preflight.get("blockers"), list):
            errors.append("release-publish-plan preflight.blockers should be a list")
        if not isinstance(preflight.get("nextActions"), list):
            errors.append("release-publish-plan preflight.nextActions should be a list")

    frontend = report.get("frontend")
    if not isinstance(frontend, dict):
        errors.append("release-publish-plan frontend is missing")
    else:
        registry = frontend.get("registry")
        registry_source = frontend.get("registrySource")
        if not isinstance(frontend.get("ready"), bool):
            errors.append("release-publish-plan frontend.ready should be boolean")
        if not isinstance(frontend.get("blockers"), list):
            errors.append("release-publish-plan frontend.blockers should be a list")
        if not isinstance(frontend.get("nextActions"), list):
            errors.append("release-publish-plan frontend.nextActions should be a list")
        if not isinstance(registry, str):
            errors.append("release-publish-plan frontend.registry should be a string")
        if registry_source is not None and not isinstance(registry_source, str):
            errors.append("release-publish-plan frontend.registrySource should be string or null")
        if frontend.get("releaseConfigExample") != "release.config.example.json":
            errors.append("release-publish-plan frontend.releaseConfigExample should be 'release.config.example.json'")
        if isinstance(registry, str) and registry and registry_source is None:
            errors.append("release-publish-plan frontend.registrySource should be present when frontend.registry is configured")
        units = frontend.get("units")
        if not isinstance(units, list) or not units:
            errors.append("release-publish-plan frontend.units should be a non-empty list")
        else:
            for unit in units:
                if not isinstance(unit, dict):
                    errors.append("release-publish-plan frontend unit entries should be objects")
                    continue
                if not unit.get("name"):
                    errors.append("release-publish-plan frontend unit name is missing")
                if not unit.get("path"):
                    errors.append("release-publish-plan frontend unit path is missing")
                if not isinstance(unit.get("publishReady"), bool):
                    errors.append("release-publish-plan frontend unit publishReady should be boolean")
                if not isinstance(unit.get("blockers"), list):
                    errors.append("release-publish-plan frontend unit blockers should be a list")
                if not isinstance(unit.get("private"), bool):
                    errors.append("release-publish-plan frontend unit private should be boolean")
                if unit.get("kind") not in {"package", "template"}:
                    errors.append("release-publish-plan frontend unit kind should be 'package' or 'template'")
                publish_config = unit.get("publishConfig")
                if not isinstance(publish_config, dict):
                    errors.append("release-publish-plan frontend unit publishConfig should be an object")
                else:
                    if not publish_config.get("access"):
                        errors.append("release-publish-plan frontend unit publishConfig.access is missing")
                if unit.get("registry") != registry:
                    errors.append("release-publish-plan frontend unit registry should match frontend.registry")
                if unit.get("registrySource") != registry_source:
                    errors.append("release-publish-plan frontend unit registrySource should match frontend.registrySource")
                dry_run_command = unit.get("dryRunCommand")
                if not isinstance(dry_run_command, str) or "publish --dry-run" not in dry_run_command:
                    errors.append("release-publish-plan frontend unit dryRunCommand should include 'publish --dry-run'")
        if not isinstance(frontend.get("packageUnits"), list) or not frontend.get("packageUnits"):
            errors.append("release-publish-plan frontend.packageUnits should be a non-empty list")
        if not isinstance(frontend.get("templateUnits"), list) or not frontend.get("templateUnits"):
            errors.append("release-publish-plan frontend.templateUnits should be a non-empty list")

    backend = report.get("backend")
    if not isinstance(backend, dict):
        errors.append("release-publish-plan backend is missing")
    else:
        if backend.get("channel") not in {"snapshot", "release"}:
            errors.append("release-publish-plan backend.channel should be 'snapshot' or 'release'")
        if not isinstance(backend.get("ready"), bool):
            errors.append("release-publish-plan backend.ready should be boolean")
        if not isinstance(backend.get("blockers"), list):
            errors.append("release-publish-plan backend.blockers should be a list")
        if not isinstance(backend.get("nextActions"), list):
            errors.append("release-publish-plan backend.nextActions should be a list")
        distribution = backend.get("distributionManagement")
        if not isinstance(distribution, dict):
            errors.append("release-publish-plan backend.distributionManagement is missing")
        else:
            if "releaseRepository" not in distribution:
                errors.append("release-publish-plan backend.distributionManagement.releaseRepository is missing")
            if "snapshotRepository" not in distribution:
                errors.append("release-publish-plan backend.distributionManagement.snapshotRepository is missing")
        units = backend.get("units")
        if not isinstance(units, list) or not units:
            errors.append("release-publish-plan backend.units should be a non-empty list")
        else:
            for unit in units:
                if not isinstance(unit, dict):
                    errors.append("release-publish-plan backend unit entries should be objects")
                    continue
                if not unit.get("artifactId"):
                    errors.append("release-publish-plan backend unit artifactId is missing")
                if unit.get("layer") == "apps":
                    errors.append("release-publish-plan backend.units should not contain app-layer entries")
                deploy_command = unit.get("deployCommand")
                if not isinstance(deploy_command, str) or " deploy " not in f" {deploy_command} ":
                    errors.append("release-publish-plan backend unit deployCommand should include deploy invocation")
        applications = backend.get("applications")
        if not isinstance(applications, dict):
            errors.append("release-publish-plan backend.applications is missing")
        else:
            if not isinstance(applications.get("ready"), bool):
                errors.append("release-publish-plan backend.applications.ready should be boolean")
            if not isinstance(applications.get("blockers"), list):
                errors.append("release-publish-plan backend.applications.blockers should be a list")
            app_units = applications.get("units")
            if not isinstance(app_units, list):
                errors.append("release-publish-plan backend.applications.units should be a list")
            else:
                for unit in app_units:
                    if not isinstance(unit, dict):
                        errors.append("release-publish-plan backend app unit entries should be objects")
                        continue
                    if not isinstance(unit.get("imageReady"), bool):
                        errors.append("release-publish-plan backend app unit imageReady should be boolean")
                    strategy = unit.get("strategy")
                    if strategy is not None and not isinstance(strategy, str):
                        errors.append("release-publish-plan backend app unit strategy should be string or null")
                    build_command = unit.get("buildCommand")
                    if not isinstance(build_command, str) or "spring-boot:build-image" not in build_command:
                        errors.append("release-publish-plan backend app unit buildCommand should include spring-boot:build-image")

    return errors


def validate_pilot_adoption_evidence(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []
    pilot = report.get("pilot")
    if not isinstance(pilot, dict):
        errors.append("pilot-adoption-evidence pilot section is missing")
        return errors
    if pilot.get("id") != "crm-sales-internal-pilot":
        errors.append("pilot-adoption-evidence pilot.id should be 'crm-sales-internal-pilot'")
    if pilot.get("status") != "verified-internal-pilot":
        errors.append("pilot-adoption-evidence pilot.status should be 'verified-internal-pilot'")
    if not isinstance(pilot.get("ready"), bool):
        errors.append("pilot-adoption-evidence pilot.ready should be boolean")
    blockers = pilot.get("blockers")
    if not isinstance(blockers, list):
        errors.append("pilot-adoption-evidence pilot.blockers should be a list")
    elif pilot.get("ready") is True and blockers:
        errors.append("pilot-adoption-evidence pilot.blockers should be empty when pilot.ready is true")
    elif pilot.get("ready") is False and not blockers:
        errors.append("pilot-adoption-evidence pilot.blockers should be non-empty when pilot.ready is false")
    frontend = pilot.get("frontend")
    backend = pilot.get("backend")
    if not isinstance(frontend, dict):
        errors.append("pilot-adoption-evidence pilot.frontend is missing")
    else:
        if frontend.get("appName") != "crm-sales":
            errors.append("pilot-adoption-evidence pilot.frontend.appName should be 'crm-sales'")
        if frontend.get("frameworkBasePath") != "/framework/crm-sales":
            errors.append("pilot-adoption-evidence pilot.frontend.frameworkBasePath should be '/framework/crm-sales'")
        if not isinstance(frontend.get("evidencePaths"), list) or not frontend.get("evidencePaths"):
            errors.append("pilot-adoption-evidence pilot.frontend.evidencePaths should be a non-empty list")
        if not isinstance(frontend.get("verificationCommands"), list) or not frontend.get("verificationCommands"):
            errors.append("pilot-adoption-evidence pilot.frontend.verificationCommands should be a non-empty list")
    if not isinstance(backend, dict):
        errors.append("pilot-adoption-evidence pilot.backend is missing")
    else:
        if backend.get("artifactId") != "soar-crm-sales-app":
            errors.append("pilot-adoption-evidence pilot.backend.artifactId should be 'soar-crm-sales-app'")
        if backend.get("frameworkBasePath") != "/framework/crm-sales":
            errors.append("pilot-adoption-evidence pilot.backend.frameworkBasePath should be '/framework/crm-sales'")
        if not isinstance(backend.get("requiredEndpoints"), list) or not backend.get("requiredEndpoints"):
            errors.append("pilot-adoption-evidence pilot.backend.requiredEndpoints should be a non-empty list")
        if not isinstance(backend.get("evidencePaths"), list) or not backend.get("evidencePaths"):
            errors.append("pilot-adoption-evidence pilot.backend.evidencePaths should be a non-empty list")
        if not isinstance(backend.get("verificationCommands"), list) or not backend.get("verificationCommands"):
            errors.append("pilot-adoption-evidence pilot.backend.verificationCommands should be a non-empty list")
    for section in (frontend, backend):
        if not isinstance(section, dict):
            continue
        for item in section.get("evidencePaths", []):
            if not isinstance(item, dict):
                errors.append("pilot-adoption-evidence evidence path entries should be objects")
                continue
            if not item.get("path"):
                errors.append("pilot-adoption-evidence evidence path is missing")
            if item.get("exists") is not True:
                errors.append(f"pilot-adoption-evidence expected existing path is missing: {item.get('path')}")
    if not isinstance(pilot.get("acceptanceEvidence"), list) or not pilot.get("acceptanceEvidence"):
        errors.append("pilot-adoption-evidence pilot.acceptanceEvidence should be a non-empty list")
    if not isinstance(pilot.get("notes"), list) or not pilot.get("notes"):
        errors.append("pilot-adoption-evidence pilot.notes should be a non-empty list")
    return errors


def validate_migration_gap_inventory(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []

    frontend = report.get("frontendLegacyCompatibility")
    if not isinstance(frontend, dict):
        errors.append("migration-gap-inventory frontendLegacyCompatibility is missing")
    else:
        summary = frontend.get("summary")
        if not isinstance(summary, dict):
            errors.append("migration-gap-inventory frontendLegacyCompatibility.summary is missing")
        else:
            if not isinstance(summary.get("deprecatedImportCount"), int):
                errors.append("migration-gap-inventory frontendLegacyCompatibility.summary.deprecatedImportCount should be integer")
            if summary.get("deprecatedImportCount", 0) < 0:
                errors.append("migration-gap-inventory frontendLegacyCompatibility.summary.deprecatedImportCount should not be negative")
        import_paths = frontend.get("deprecatedImportPaths")
        if not isinstance(import_paths, list) or not import_paths:
            errors.append("migration-gap-inventory frontendLegacyCompatibility.deprecatedImportPaths should be a non-empty list")
        else:
            for expected_path in ("@soar/shared/utils/toast", "@soar/shared/utils/common"):
                if expected_path not in import_paths:
                    errors.append(f"migration-gap-inventory should include deprecated frontend import path: {expected_path}")
        occurrences = frontend.get("occurrences")
        if not isinstance(occurrences, list):
            errors.append("migration-gap-inventory frontendLegacyCompatibility.occurrences should be a list")

    backend = report.get("backendTransitionOverlap")
    if not isinstance(backend, dict):
        errors.append("migration-gap-inventory backendTransitionOverlap is missing")
    else:
        legacy_dirs = backend.get("legacyModuleDirectories")
        if not isinstance(legacy_dirs, list) or not legacy_dirs:
            errors.append("migration-gap-inventory backendTransitionOverlap.legacyModuleDirectories should be a non-empty list")
        pom_occurrences = backend.get("pomOccurrences")
        if not isinstance(pom_occurrences, list):
            errors.append("migration-gap-inventory backendTransitionOverlap.pomOccurrences should be a list")
        by_artifact = backend.get("byArtifactId")
        if not isinstance(by_artifact, list):
            errors.append("migration-gap-inventory backendTransitionOverlap.byArtifactId should be a list")

    open_gaps = report.get("openGaps")
    if not isinstance(open_gaps, list) or len(open_gaps) < 2:
        errors.append("migration-gap-inventory openGaps should contain at least two summary items")

    return errors


def validate_migration_reduction_plan(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []

    if report.get("sourceArtifact") != "artifacts/release/migration-gap-inventory.json":
        errors.append("migration-reduction-plan sourceArtifact should be artifacts/release/migration-gap-inventory.json")

    frontend = report.get("frontend")
    if not isinstance(frontend, dict):
        errors.append("migration-reduction-plan frontend section is missing")
    else:
        frontend_summary = frontend.get("summary", {})
        frontend_gap_count = frontend_summary.get("deprecatedImportCount")
        batches = frontend.get("priorityBatches")
        if not isinstance(batches, list):
            errors.append("migration-reduction-plan frontend.priorityBatches should be a list")
        elif frontend_gap_count == 0:
            if frontend.get("highestPriorityArea") is not None:
                errors.append("migration-reduction-plan frontend.highestPriorityArea should be null when frontend compatibility imports are cleared")
            if batches:
                errors.append("migration-reduction-plan frontend.priorityBatches should be empty when frontend compatibility imports are cleared")
        else:
            if frontend.get("highestPriorityArea") != "soar-web/apps/system":
                errors.append("migration-reduction-plan frontend.highestPriorityArea should currently be soar-web/apps/system")
            if len(batches) < 3:
                errors.append("migration-reduction-plan frontend.priorityBatches should contain at least three batches")

    backend = report.get("backend")
    if not isinstance(backend, dict):
        errors.append("migration-reduction-plan backend section is missing")
    else:
        backend_summary = backend.get("summary", {})
        backend_gap_count = backend_summary.get("transitionDependencyCount")
        batches = backend.get("priorityBatches")
        if not isinstance(batches, list):
            errors.append("migration-reduction-plan backend.priorityBatches should be a list")
        elif backend_gap_count == 0:
            if backend.get("highestPriorityPattern") is not None:
                errors.append("migration-reduction-plan backend.highestPriorityPattern should be null when backend transition dependencies are cleared")
            if batches:
                errors.append("migration-reduction-plan backend.priorityBatches should be empty when backend transition dependencies are cleared")
        elif len(batches) < 3:
            errors.append("migration-reduction-plan backend.priorityBatches should contain at least three batches")

    order = report.get("recommendedOrder")
    if not isinstance(order, list) or not order:
        errors.append("migration-reduction-plan recommendedOrder should be a non-empty ordered list")
    notes = report.get("notes")
    if not isinstance(notes, list) or not notes:
        errors.append("migration-reduction-plan notes should be a non-empty list")

    return errors


def validate_backend_release_notes(path: Path) -> list[str]:
    content = path.read_text(encoding="utf-8")
    errors: list[str] = []
    required_sections = [
        "# Backend Release Notes",
        "## Release Metadata",
        "## Change Summary",
        "## Release Units",
        "## Upgrade Actions",
        "## Test And Verification",
        "## Known Limitations",
        "## Publish Record Template",
    ]
    for section in required_sections:
        if section not in content:
            errors.append(f"backend-release-notes is missing section: {section}")
    if "pending-manual-classification" not in content:
        errors.append("backend-release-notes should include pending-manual-classification placeholder")
    if "soar-dependencies-bom" not in content:
        errors.append("backend-release-notes should mention soar-dependencies-bom")
    if "soar-admin-app" not in content:
        errors.append("backend-release-notes should mention soar-admin-app image rehearsal")
    return errors


def validate_frontend_release_notes(path: Path) -> list[str]:
    content = path.read_text(encoding="utf-8")
    errors: list[str] = []
    required_sections = [
        "# Frontend Release Notes",
        "## Release Metadata",
        "## Change Summary",
        "## Package Release Units",
        "## Template Release Units",
        "## Upgrade Actions",
        "## Test And Verification",
        "## Known Limitations",
        "## Publish Record Template",
    ]
    for section in required_sections:
        if section not in content:
            errors.append(f"frontend-release-notes is missing section: {section}")
    if "@soar-template/business-app" not in content:
        errors.append("frontend-release-notes should mention @soar-template/business-app")
    if "@soar/core" not in content:
        errors.append("frontend-release-notes should mention a touched frontend package such as @soar/core")
    return errors


def validate_blueprint_completion_report(path: Path) -> list[str]:
    report = read_json(path)
    errors: list[str] = []

    if report.get("blueprintPath") != "FRAMEWORK_BLUEPRINT.md":
        errors.append("blueprint-completion-report blueprintPath should be 'FRAMEWORK_BLUEPRINT.md'")

    overall = report.get("overall")
    if not isinstance(overall, dict):
        errors.append("blueprint-completion-report overall is missing")
    else:
        if overall.get("status") not in {
            "verified",
            "partially-verified",
            "blocked-by-external-release-state",
            "verified-with-external-release-blockers",
            "verified-complete",
        }:
            errors.append("blueprint-completion-report overall.status is invalid")
        if overall.get("fullyProven") is not True:
            errors.append("blueprint-completion-report overall.fullyProven should currently be true")
        if not overall.get("summary"):
            errors.append("blueprint-completion-report overall.summary is missing")
        if overall.get("environmentReady") is not True:
            errors.append("blueprint-completion-report overall.environmentReady should currently be true")
        if overall.get("governanceReady") is not True:
            errors.append("blueprint-completion-report overall.governanceReady should currently be true")

    current_state = report.get("currentState")
    if not isinstance(current_state, dict):
        errors.append("blueprint-completion-report currentState is missing")
    else:
        release_readiness = current_state.get("releaseReadiness")
        if not isinstance(release_readiness, dict):
            errors.append("blueprint-completion-report currentState.releaseReadiness is missing")
        else:
            blockers = release_readiness.get("blockers", [])
            if "frontend workspace has uncommitted changes" not in blockers:
                errors.append("blueprint-completion-report should mention frontend workspace blocker")
            if "backend workspace has uncommitted changes" not in blockers:
                errors.append("blueprint-completion-report should mention backend workspace blocker")
        publish_plan = current_state.get("publishPlan")
        if not isinstance(publish_plan, dict):
            errors.append("blueprint-completion-report currentState.publishPlan is missing")
        else:
            blockers = publish_plan.get("blockers", [])
            frontend_registry_blocker = (
                "frontend publish registry is not configured (set SOAR_NPM_REGISTRY or create soar-web/release.config.json from release.config.example.json)"
            )
            if frontend_registry_blocker not in blockers:
                errors.append("blueprint-completion-report should mention frontend publish registry blocker")
        pilot = current_state.get("pilot")
        if not isinstance(pilot, dict):
            errors.append("blueprint-completion-report currentState.pilot is missing")
        else:
            if pilot.get("id") != "crm-sales-internal-pilot":
                errors.append("blueprint-completion-report currentState.pilot.id should be 'crm-sales-internal-pilot'")
            if pilot.get("ready") is not True:
                errors.append("blueprint-completion-report currentState.pilot.ready should currently be true")

    sections = report.get("sections")
    required_section_ids = {
        "framework-definition",
        "phase-1-stabilization",
        "repository-shape",
        "frontend-architecture",
        "backend-architecture",
        "unified-constraints",
        "quality-gates",
        "version-and-release-strategy",
        "documentation-system",
        "migration-roadmap-and-pilot",
        "collaboration-process",
    }
    if not isinstance(sections, list) or not sections:
        errors.append("blueprint-completion-report sections should be a non-empty list")
    else:
        section_ids = {item.get("id") for item in sections if isinstance(item, dict)}
        missing = required_section_ids - section_ids
        if missing:
            errors.append(
                "blueprint-completion-report sections are missing required ids: "
                + ", ".join(sorted(missing))
            )

    if not isinstance(report.get("remainingExternalBlockers"), list):
        errors.append("blueprint-completion-report remainingExternalBlockers should be a list")
    if not isinstance(report.get("remainingInRepoGaps"), list):
        errors.append("blueprint-completion-report remainingInRepoGaps should be a list")

    return errors


def validate_worktree_staging_plan(
    path: Path,
    readiness: dict[str, Any],
    publish_plan: dict[str, Any],
) -> list[str]:
    content = path.read_text(encoding="utf-8")
    errors: list[str] = []

    for required_section in (
        "# Worktree Staging Plan",
        "## Immediate Cleanup Before Any Commit",
        "## Frontend Suggested Batches",
        "## Backend Suggested Batches",
        "## Recommended Sequencing",
    ):
        if required_section not in content:
            errors.append(f"worktree-staging-plan is missing section: {required_section}")

    blockers = readiness.get("blockers", [])
    if isinstance(blockers, list):
        if (
            "frontend workspace has uncommitted changes" in blockers
            and "frontend workspace has uncommitted changes" not in content
        ):
            errors.append("worktree-staging-plan should mention frontend workspace has uncommitted changes")
        if (
            "backend workspace has uncommitted changes" in blockers
            and "backend workspace has uncommitted changes" not in content
        ):
            errors.append("worktree-staging-plan should mention backend workspace has uncommitted changes")

    publish_blockers = publish_plan.get("blockers", [])
    frontend_registry_blocker = (
        "frontend publish registry is not configured (set SOAR_NPM_REGISTRY or create soar-web/release.config.json from release.config.example.json)"
    )
    if isinstance(publish_blockers, list) and frontend_registry_blocker in publish_blockers:
        if "soar-web/release.config.json" not in content:
            errors.append(
                "worktree-staging-plan should mention soar-web/release.config.json when frontend registry is still blocked"
            )
        if "release.config.example.json" not in content:
            errors.append(
                "worktree-staging-plan should mention release.config.example.json when frontend registry is still blocked"
            )

    for expected_path in ("soar-web/coverage/", "soar-boot/target/"):
        if expected_path not in content:
            errors.append(f"worktree-staging-plan should mention cleanup path {expected_path}")

    return errors


def validate_cross_artifact_consistency(
    manifest: dict[str, Any],
    changeset_report: dict[str, Any],
    readiness: dict[str, Any],
    governance: dict[str, Any],
    environment: dict[str, Any],
    publish_plan: dict[str, Any],
    frontend_release_notes: str,
    backend_release_notes: str,
) -> list[str]:
    errors: list[str] = []
    quality_gates = manifest.get("qualityGates", [])
    quality_gate_ids = {
        gate.get("id") for gate in quality_gates if isinstance(gate, dict) and gate.get("id")
    }

    manifest_required = manifest.get("frontend", {}).get("changesetRequired")
    changeset_required = changeset_report.get("changesets", {}).get("required")
    readiness_required = readiness.get("frontendChangesetSummary", {}).get("required")

    if manifest_required != changeset_required:
        errors.append("frontend changesetRequired is inconsistent between release-manifest and frontend-changeset-report")
    if manifest_required != readiness_required:
        errors.append("frontend changesetRequired is inconsistent between release-manifest and release-readiness")

    manifest_root = manifest.get("repositoryRoot")
    readiness_root = readiness.get("manifestSummary", {}).get("repositoryRoot")
    if manifest_root != readiness_root:
        errors.append("repositoryRoot is inconsistent between release-manifest and release-readiness")

    changeset_base_ref = changeset_report.get("repoContext", {}).get("baseRef")
    readiness_base_ref = readiness.get("frontendChangesetSummary", {}).get("baseRef")
    if changeset_base_ref != readiness_base_ref:
        errors.append("frontend changeset baseRef is inconsistent between frontend-changeset-report and release-readiness")

    changeset_configured_base = changeset_report.get("repoContext", {}).get("configuredBaseBranch")
    readiness_configured_base = readiness.get("frontendChangesetSummary", {}).get("configuredBaseBranch")
    if changeset_configured_base != readiness_configured_base:
        errors.append("configuredBaseBranch is inconsistent between frontend-changeset-report and release-readiness")

    changeset_units = changeset_report.get("changes", {}).get("touchedReleaseUnits", [])
    readiness_units = readiness.get("frontendChangesetSummary", {}).get("touchedReleaseUnits", [])
    if changeset_units != readiness_units:
        errors.append("touchedReleaseUnits is inconsistent between frontend-changeset-report and release-readiness")
    changeset_package_units = changeset_report.get("changes", {}).get("touchedPackageUnits", [])
    readiness_package_units = readiness.get("frontendChangesetSummary", {}).get("touchedPackageUnits", [])
    if changeset_package_units != readiness_package_units:
        errors.append("touchedPackageUnits is inconsistent between frontend-changeset-report and release-readiness")
    changeset_template_units = changeset_report.get("changes", {}).get("touchedTemplateUnits", [])
    readiness_template_units = readiness.get("frontendChangesetSummary", {}).get("touchedTemplateUnits", [])
    if changeset_template_units != readiness_template_units:
        errors.append("touchedTemplateUnits is inconsistent between frontend-changeset-report and release-readiness")

    readiness_environment_ready = readiness.get("environmentSummary", {}).get("ready")
    environment_ready = environment.get("ready")
    if readiness_environment_ready != environment_ready:
        errors.append("environment ready is inconsistent between release-readiness and env-baseline")

    readiness_environment_errors = readiness.get("environmentSummary", {}).get("errors", [])
    environment_errors = environment.get("errors", [])
    if readiness_environment_errors != environment_errors:
        errors.append("environment errors are inconsistent between release-readiness and env-baseline")

    publish_preflight = publish_plan.get("preflight", {})
    publish_next_actions = publish_plan.get("nextActions", {})
    if publish_preflight.get("ready") != readiness.get("ready"):
        errors.append("release-publish-plan preflight.ready is inconsistent with release-readiness")
    if publish_preflight.get("blockers") != readiness.get("blockers", []):
        errors.append("release-publish-plan preflight.blockers are inconsistent with release-readiness")
    if publish_preflight.get("nextActions") != readiness.get("nextActions", []):
        errors.append("release-publish-plan preflight.nextActions are inconsistent with release-readiness")
    if publish_next_actions.get("preflight") != readiness.get("nextActions", []):
        errors.append("release-publish-plan nextActions.preflight is inconsistent with release-readiness")
    if publish_next_actions.get("frontend") != publish_plan.get("frontend", {}).get("nextActions", []):
        errors.append("release-publish-plan nextActions.frontend is inconsistent with frontend.nextActions")
    if publish_next_actions.get("backend") != publish_plan.get("backend", {}).get("nextActions", []):
        errors.append("release-publish-plan nextActions.backend is inconsistent with backend.nextActions")

    frontend_publish_units = publish_plan.get("frontend", {}).get("units", [])
    manifest_frontend_units = manifest.get("frontend", {}).get("releaseUnits", [])
    if len(frontend_publish_units) != len(manifest_frontend_units):
        errors.append("release-publish-plan frontend.units count is inconsistent with release-manifest frontend releaseUnits")
    else:
        manifest_frontend_by_path = {
            unit.get("path"): unit for unit in manifest_frontend_units if isinstance(unit, dict)
        }
        for unit in frontend_publish_units:
            if not isinstance(unit, dict):
                continue
            manifest_unit = manifest_frontend_by_path.get(unit.get("path"))
            if manifest_unit is None:
                errors.append("release-publish-plan frontend unit path is inconsistent with release-manifest")
                continue
            if unit.get("name") != manifest_unit.get("name"):
                errors.append("release-publish-plan frontend unit name is inconsistent with release-manifest")
            if unit.get("version") != manifest_unit.get("version"):
                errors.append("release-publish-plan frontend unit version is inconsistent with release-manifest")
            if unit.get("kind") != manifest_unit.get("kind"):
                errors.append("release-publish-plan frontend unit kind is inconsistent with release-manifest")

    frontend_publish_package_units = publish_plan.get("frontend", {}).get("packageUnits", [])
    manifest_frontend_package_units = manifest.get("frontend", {}).get("packageUnits", [])
    if len(frontend_publish_package_units) != len(manifest_frontend_package_units):
        errors.append("release-publish-plan frontend.packageUnits count is inconsistent with release-manifest frontend packageUnits")
    else:
        manifest_frontend_packages_by_path = {
            unit.get("path"): unit for unit in manifest_frontend_package_units if isinstance(unit, dict)
        }
        for unit in frontend_publish_package_units:
            if not isinstance(unit, dict):
                continue
            manifest_unit = manifest_frontend_packages_by_path.get(unit.get("path"))
            if manifest_unit is None:
                errors.append("release-publish-plan frontend package unit path is inconsistent with release-manifest")
                continue
            if unit.get("kind") != "package":
                errors.append("release-publish-plan frontend.packageUnits should contain only package-kind entries")

    frontend_publish_template_units = publish_plan.get("frontend", {}).get("templateUnits", [])
    manifest_frontend_template_units = manifest.get("frontend", {}).get("templateUnits", [])
    if len(frontend_publish_template_units) != len(manifest_frontend_template_units):
        errors.append("release-publish-plan frontend.templateUnits count is inconsistent with release-manifest frontend templateUnits")
    else:
        manifest_frontend_templates_by_path = {
            unit.get("path"): unit for unit in manifest_frontend_template_units if isinstance(unit, dict)
        }
        for unit in frontend_publish_template_units:
            if not isinstance(unit, dict):
                continue
            manifest_unit = manifest_frontend_templates_by_path.get(unit.get("path"))
            if manifest_unit is None:
                errors.append("release-publish-plan frontend template unit path is inconsistent with release-manifest")
                continue
            if unit.get("kind") != "template":
                errors.append("release-publish-plan frontend.templateUnits should contain only template-kind entries")

    touched_frontend_units = changeset_report.get("changes", {}).get("touchedReleaseUnits", [])
    for unit in touched_frontend_units:
        if not isinstance(unit, dict):
            continue
        unit_name = unit.get("name")
        if unit_name and unit_name not in frontend_release_notes:
            errors.append(f"frontend-release-notes is missing touched frontend unit: {unit_name}")

    backend_publish_units = publish_plan.get("backend", {}).get("units", [])
    manifest_backend_units = manifest.get("backend", {}).get("publishUnits", [])
    if len(backend_publish_units) != len(manifest_backend_units):
        errors.append("release-publish-plan backend.units count is inconsistent with release-manifest backend releaseUnits")
    else:
        manifest_backend_by_path = {
            unit.get("path"): unit for unit in manifest_backend_units if isinstance(unit, dict)
        }
        for unit in backend_publish_units:
            if not isinstance(unit, dict):
                continue
            manifest_unit = manifest_backend_by_path.get(unit.get("path"))
            if manifest_unit is None:
                errors.append("release-publish-plan backend unit path is inconsistent with release-manifest")
                continue
            if unit.get("artifactId") != manifest_unit.get("artifactId"):
                errors.append("release-publish-plan backend unit artifactId is inconsistent with release-manifest")
            if unit.get("version") != manifest_unit.get("version"):
                errors.append("release-publish-plan backend unit version is inconsistent with release-manifest")
            artifact_id = unit.get("artifactId")
            if artifact_id and artifact_id not in backend_release_notes:
                errors.append(f"backend-release-notes is missing backend artifactId: {artifact_id}")

    frontend_recommended_checks = manifest.get("frontend", {}).get("recommendedChecks", [])
    backend_recommended_checks = manifest.get("backend", {}).get("recommendedChecks", [])
    if "governance" in quality_gate_ids and "make governance-ci" not in frontend_recommended_checks:
        errors.append("release-manifest frontend recommendedChecks should include make governance-ci when governance quality gate is declared")
    if "frontend-e2e" in quality_gate_ids and "make web-ci" not in frontend_recommended_checks:
        errors.append("release-manifest frontend recommendedChecks should include make web-ci when frontend-e2e quality gate is declared")
    if "backend-integration" in quality_gate_ids and "make boot-ci" not in backend_recommended_checks:
        errors.append("release-manifest backend recommendedChecks should include make boot-ci when backend-integration quality gate is declared")
    if "release-artifacts" not in quality_gate_ids:
        errors.append("release-manifest qualityGates should include release-artifacts traceability gate")

    backend_app_units = publish_plan.get("backend", {}).get("applications", {}).get("units", [])
    manifest_app_units = manifest.get("backend", {}).get("applicationUnits", [])
    if len(backend_app_units) != len(manifest_app_units):
        errors.append("release-publish-plan backend.applications.units count is inconsistent with release-manifest backend app releaseUnits")
    else:
        manifest_apps_by_path = {
            unit.get("path"): unit for unit in manifest_app_units if isinstance(unit, dict)
        }
        for unit in backend_app_units:
            if not isinstance(unit, dict):
                continue
            manifest_unit = manifest_apps_by_path.get(unit.get("path"))
            if manifest_unit is None:
                errors.append("release-publish-plan backend app unit path is inconsistent with release-manifest")
                continue
            if unit.get("artifactId") != manifest_unit.get("artifactId"):
                errors.append("release-publish-plan backend app unit artifactId is inconsistent with release-manifest")
            if unit.get("version") != manifest_unit.get("version"):
                errors.append("release-publish-plan backend app unit version is inconsistent with release-manifest")
            artifact_id = unit.get("artifactId")
            if artifact_id and artifact_id not in backend_release_notes:
                errors.append(f"backend-release-notes is missing backend app artifactId: {artifact_id}")

    governance_summary = governance.get("summary", {})
    governance_checks = governance.get("checks", [])
    if isinstance(governance_checks, list):
        total_checks = len(governance_checks)
        passed_checks = sum(
            1 for check in governance_checks if isinstance(check, dict) and check.get("passed") is True
        )
        failed_checks = sum(
            1 for check in governance_checks if isinstance(check, dict) and check.get("passed") is False
        )
        governance_ready = all(
            isinstance(check, dict) and check.get("passed") is True for check in governance_checks
        )
        if governance_summary.get("totalChecks") != total_checks:
            errors.append("governance-report summary.totalChecks is inconsistent with checks list")
        if governance_summary.get("passedChecks") != passed_checks:
            errors.append("governance-report summary.passedChecks is inconsistent with checks list")
        if governance_summary.get("failedChecks") != failed_checks:
            errors.append("governance-report summary.failedChecks is inconsistent with checks list")
        if governance_summary.get("ready") != governance_ready:
            errors.append("governance-report summary.ready is inconsistent with checks list")

        frontend_changeset_check = next(
            (
                check
                for check in governance_checks
                if isinstance(check, dict) and check.get("id") == "frontend-changeset"
            ),
            None,
        )
        if frontend_changeset_check is None:
            errors.append("governance-report is missing frontend-changeset check")
        else:
            expected_passed = not manifest_required
            if frontend_changeset_check.get("passed") != expected_passed:
                errors.append(
                    "frontend-changeset result is inconsistent between governance-report and release-manifest"
                )

        environment_baseline_check = next(
            (
                check
                for check in governance_checks
                if isinstance(check, dict) and check.get("id") == "environment-baseline"
            ),
            None,
        )
        if environment_baseline_check is None:
            errors.append("governance-report is missing environment-baseline check")
        else:
            expected_passed = bool(environment.get("ready"))
            if environment_baseline_check.get("passed") != expected_passed:
                errors.append(
                    "environment-baseline result is inconsistent between governance-report and env-baseline"
                )

    if isinstance(environment_errors, list):
        if environment_ready != (len(environment_errors) == 0):
            errors.append("env-baseline ready is inconsistent with errors list")

    return errors


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    release_dir = repo_root / "artifacts" / "release"
    manifest_path = release_dir / "release-manifest.json"
    changeset_report_path = release_dir / "frontend-changeset-report.json"
    readiness_path = release_dir / "release-readiness.json"
    governance_path = release_dir / "governance-report.json"
    environment_path = release_dir / "env-baseline.json"
    publish_plan_path = release_dir / "release-publish-plan.json"
    pilot_evidence_path = release_dir / "pilot-adoption-evidence.json"
    migration_gap_inventory_path = release_dir / "migration-gap-inventory.json"
    migration_reduction_plan_path = release_dir / "migration-reduction-plan.json"
    blueprint_completion_report_path = release_dir / "blueprint-completion-report.json"
    frontend_release_notes_path = release_dir / "frontend-release-notes.md"
    backend_release_notes_path = release_dir / "backend-release-notes.md"
    worktree_staging_plan_path = release_dir / "worktree-staging-plan.md"

    missing = [
        path.name
        for path in (
            manifest_path,
            changeset_report_path,
            readiness_path,
            governance_path,
            environment_path,
            publish_plan_path,
            pilot_evidence_path,
            migration_gap_inventory_path,
            migration_reduction_plan_path,
            blueprint_completion_report_path,
            frontend_release_notes_path,
            backend_release_notes_path,
            worktree_staging_plan_path,
        )
        if not path.exists()
    ]
    if missing:
        for name in missing:
            print(f"Release artifacts content check failed: missing {name}", file=sys.stderr)
        return 1

    manifest = read_json(manifest_path)
    changeset_report = read_json(changeset_report_path)
    readiness = read_json(readiness_path)
    governance = read_json(governance_path)
    environment = read_json(environment_path)
    publish_plan = read_json(publish_plan_path)
    frontend_release_notes = frontend_release_notes_path.read_text(encoding="utf-8")
    backend_release_notes = backend_release_notes_path.read_text(encoding="utf-8")

    errors = [
        *validate_release_manifest(repo_root, manifest_path),
        *validate_frontend_changeset_report(changeset_report_path),
        *validate_release_readiness(readiness_path),
        *validate_governance_report(governance_path),
        *validate_environment_baseline(environment_path),
        *validate_release_publish_plan(publish_plan_path),
        *validate_pilot_adoption_evidence(pilot_evidence_path),
        *validate_migration_gap_inventory(migration_gap_inventory_path),
        *validate_migration_reduction_plan(migration_reduction_plan_path),
        *validate_blueprint_completion_report(blueprint_completion_report_path),
        *validate_frontend_release_notes(frontend_release_notes_path),
        *validate_backend_release_notes(backend_release_notes_path),
        *validate_worktree_staging_plan(worktree_staging_plan_path, readiness, publish_plan),
        *validate_cross_artifact_consistency(
            manifest,
            changeset_report,
            readiness,
            governance,
            environment,
            publish_plan,
            frontend_release_notes,
            backend_release_notes,
        ),
    ]
    if errors:
        for error in errors:
            print(f"Release artifacts content check failed: {error}", file=sys.stderr)
        return 1

    print("Release artifacts content check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
