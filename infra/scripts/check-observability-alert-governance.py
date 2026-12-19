#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(f"missing required observability alert governance file: {path.relative_to(repo_root)}")


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    alerting_doc = repo_root / "docs/engineering/observability-alerting.md"
    alert_rules = repo_root / "infra/observability/prometheus-alert-rules.example.yml"
    standards_doc = repo_root / "docs/engineering/standards.md"
    config_guide = repo_root / "docs/configuration/guide.md"
    backend_modules = repo_root / "docs/architecture/backend-modules.md"
    status_doc = repo_root / "docs/migration/blueprint-status.md"
    readme = repo_root / "README.md"
    obs_props = repo_root / "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarObservabilityProperties.java"
    obs_auto_test = repo_root / "soar-boot/starters/soar-starter-observability/src/test/java/com/yzkf/starter/observability/SoarObservabilityAutoConfigurationTest.java"
    frontend_protocols = repo_root / "soar-web/packages/shared/src/protocols.ts"
    frontend_observability = repo_root / "soar-web/packages/core/src/observability.ts"
    framework_client = repo_root / "soar-web/packages/core/src/api/framework.ts"
    template_audits = repo_root / "soar-web/templates/business-app/src/views/FrameworkAuditsView.vue"
    telemetry_controller = repo_root / "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarFrontendTelemetryController.java"
    telemetry_catalog = repo_root / "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarFrontendTelemetryCatalogFactory.java"

    errors: list[str] = []
    for path in (
        alerting_doc,
        alert_rules,
        standards_doc,
        config_guide,
        backend_modules,
        status_doc,
        readme,
        obs_props,
        obs_auto_test,
        frontend_protocols,
        frontend_observability,
        framework_client,
        template_audits,
        telemetry_controller,
        telemetry_catalog,
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "## 后端最小指标基线",
        "## 前端最小事件基线",
        "## 最小告警样板",
        "soar.observability.requestMetricName",
        "soar.http.requests",
        "page_view",
        "error",
        "performance",
        "durationMs >= 100",
        "navigation.duration",
        "/telemetry/events",
        "/framework/.../telemetry",
        "soar.frontend.telemetry.events",
        "prometheus-alert-rules.example.yml",
        "SoarBackendHighErrorRate",
        "SoarBackendSlowRequests",
        "SoarFrontendRuntimeErrors",
        "check-observability-alert-governance.py",
    ):
        require_contains(alerting_doc, snippet, repo_root, errors)

    for snippet in (
        "check-observability-alert-governance.py",
        "observability-alerting.md",
        "prometheus-alert-rules.example.yml",
    ):
        require_contains(standards_doc, snippet, repo_root, errors)
        require_contains(status_doc, "observability-alerting.md", repo_root, errors)
        require_contains(readme, "observability-alerting.md", repo_root, errors)

    for snippet in (
        "SoarBackendHighErrorRate",
        "SoarBackendSlowRequests",
        "SoarFrontendRuntimeErrors",
        "soar_http_requests_total",
        'frontend_telemetry_events_total{kind="error"}',
        'threshold="100ms"',
    ):
        require_contains(alert_rules, snippet, repo_root, errors)

    for snippet in (
        "soar.observability.requestMetricName",
        "soar.observability.auditBufferSize",
        "prometheus-alert-rules.example.yml",
    ):
        require_contains(config_guide, snippet, repo_root, errors)

    for snippet in (
        "traceId",
        "HTTP audit",
        "基础请求计数",
    ):
        require_contains(backend_modules, snippet, repo_root, errors)

    for snippet in (
        'private String requestMetricName = "soar.http.requests";',
        'private String frontendTelemetryMetricName = "soar.frontend.telemetry.events";',
        "private int auditBufferSize = 200;",
    ):
        require_contains(obs_props, snippet, repo_root, errors)

    for snippet in (
        "addsTraceIdHeaderRecordsAuditAndIncrementsMetrics",
        'meterRegistry.get("soar.http.requests")',
        "pagesAuditRecordsFromInMemoryTrail",
        "recordsFrontendTelemetryEventsAndIncrementsMetrics",
        'meterRegistry.get("soar.frontend.telemetry.events")',
    ):
        require_contains(obs_auto_test, snippet, repo_root, errors)

    for snippet in (
        'export type FrontendTelemetryKind = "page_view" | "error" | "performance";',
        "metric: string;",
        "capturePerformance: boolean;",
    ):
        require_contains(frontend_protocols, snippet, repo_root, errors)

    for snippet in (
        'metric: "navigation.duration"',
        'source: "error"',
        'source: "unhandledrejection"',
    ):
        require_contains(frontend_observability, snippet, repo_root, errors)

    for snippet in (
        "getFrameworkTelemetry",
        "ApiResult<SoarPageResult<FrameworkTelemetryRecord>>",
    ):
        require_contains(framework_client, snippet, repo_root, errors)

    for snippet in (
        '@RequestMapping("/telemetry/events")',
        "SoarFrontendTelemetryRecorder",
        "getFrontendTelemetryMetricName()",
    ):
        require_contains(telemetry_controller, snippet, repo_root, errors)

    for snippet in (
        "SoarFrontendTelemetryQuery",
        "SoarPageResult<SoarFrontendTelemetryEvent>",
        "matchesKeyword",
    ):
        require_contains(telemetry_catalog, snippet, repo_root, errors)

    for snippet in (
        "durationMs >= 100",
        "慢请求阈值",
    ):
        require_contains(template_audits, snippet, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Observability alert governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
