#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/../.."

errors=()

require_file() {
  local path="$1"
  if [[ ! -f "${path}" ]]; then
    errors+=("Missing required backend observability file: ${path}")
  fi
}

require_pattern() {
  local pattern="$1"
  local path="$2"
  local description="$3"
  if ! rg -q "${pattern}" "${path}"; then
    errors+=("${description} (${path})")
  fi
}

require_file "soar-boot/starters/soar-starter-observability/pom.xml"
require_file "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarObservabilityAutoConfiguration.java"
require_file "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarTraceIdFilter.java"
require_file "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarAuditCatalogFactory.java"
require_file "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarFrontendTelemetryController.java"
require_file "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarFrontendTelemetryCatalogFactory.java"
require_file "soar-boot/starters/soar-starter-observability/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports"
require_file "soar-boot/starters/soar-starter-observability/src/test/java/com/yzkf/starter/observability/SoarObservabilityAutoConfigurationTest.java"
require_file "soar-boot/apps/soar-admin-app/pom.xml"
require_file "soar-boot/apps/soar-example-app/pom.xml"
require_file "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java"
require_file "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java"
require_file "soar-boot/apps/soar-admin-app/src/test/java/com/yzkf/framework/admin/web/SoarAdminAppControllerIT.java"
require_file "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java"

if [[ ${#errors[@]} -eq 0 ]]; then
  require_pattern "<artifactId>soar-starter-observability</artifactId>" \
    "soar-boot/starters/soar-starter-observability/pom.xml" \
    "Observability starter pom must declare soar-starter-observability artifact"
  require_pattern "class SoarObservabilityAutoConfiguration" \
    "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarObservabilityAutoConfiguration.java" \
    "Observability starter must expose auto-configuration"
  require_pattern "SoarAuditCatalogFactory" \
    "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarObservabilityAutoConfiguration.java" \
    "Observability starter auto-configuration must wire SoarAuditCatalogFactory"
  require_pattern "SoarFrontendTelemetryCatalogFactory" \
    "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarObservabilityAutoConfiguration.java" \
    "Observability starter auto-configuration must wire SoarFrontendTelemetryCatalogFactory"
  require_pattern "SoarFrontendTelemetryController" \
    "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarObservabilityAutoConfiguration.java" \
    "Observability starter auto-configuration must expose SoarFrontendTelemetryController"
  require_pattern "SoarHttpAuditRecorder" \
    "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarTraceIdFilter.java" \
    "Trace filter must depend on SoarHttpAuditRecorder"
  require_pattern "@RequestMapping\\(\"/telemetry/events\"\\)" \
    "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarFrontendTelemetryController.java" \
    "Observability starter must expose the telemetry ingestion endpoint"
  require_pattern "soar.frontend.telemetry.events" \
    "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarObservabilityProperties.java" \
    "Observability properties must declare the frontend telemetry metric name"
  require_pattern "SoarObservabilityAutoConfiguration" \
    "soar-boot/starters/soar-starter-observability/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports" \
    "Observability starter must register auto-configuration imports"
  require_pattern "addsTraceIdHeaderRecordsAuditAndIncrementsMetrics" \
    "soar-boot/starters/soar-starter-observability/src/test/java/com/yzkf/starter/observability/SoarObservabilityAutoConfigurationTest.java" \
    "Observability starter test must cover traceId, audit, and metrics flow"
  require_pattern "pagesAuditRecordsFromInMemoryTrail" \
    "soar-boot/starters/soar-starter-observability/src/test/java/com/yzkf/starter/observability/SoarObservabilityAutoConfigurationTest.java" \
    "Observability starter test must cover audit catalog paging"
  require_pattern "recordsFrontendTelemetryEventsAndIncrementsMetrics" \
    "soar-boot/starters/soar-starter-observability/src/test/java/com/yzkf/starter/observability/SoarObservabilityAutoConfigurationTest.java" \
    "Observability starter test must cover frontend telemetry ingest and metrics"

  require_pattern "<artifactId>soar-starter-observability</artifactId>" \
    "soar-boot/apps/soar-admin-app/pom.xml" \
    "Admin app must depend on soar-starter-observability"
  require_pattern "<artifactId>soar-starter-observability</artifactId>" \
    "soar-boot/apps/soar-example-app/pom.xml" \
    "Example app must depend on soar-starter-observability"

  require_pattern "@GetMapping\\(\"/audits\"\\)" \
    "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java" \
    "Admin app must expose framework audits endpoint"
  require_pattern "@GetMapping\\(\"/telemetry\"\\)" \
    "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java" \
    "Admin app must expose framework telemetry endpoint"
  require_pattern "SoarAuditCatalogFactory" \
    "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java" \
    "Admin app must inject SoarAuditCatalogFactory"
  require_pattern "SoarFrontendTelemetryCatalogFactory" \
    "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java" \
    "Admin app must inject SoarFrontendTelemetryCatalogFactory"
  require_pattern "@GetMapping\\(\"/audits\"\\)" \
    "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java" \
    "Example app must expose framework audits endpoint"
  require_pattern "@GetMapping\\(\"/telemetry\"\\)" \
    "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java" \
    "Example app must expose framework telemetry endpoint"
  require_pattern "SoarAuditCatalogFactory" \
    "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java" \
    "Example app must inject SoarAuditCatalogFactory"
  require_pattern "SoarFrontendTelemetryCatalogFactory" \
    "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java" \
    "Example app must inject SoarFrontendTelemetryCatalogFactory"

  require_pattern "/framework/admin/audits" \
    "soar-boot/apps/soar-admin-app/src/test/java/com/yzkf/framework/admin/web/SoarAdminAppControllerIT.java" \
    "Admin app contract test must cover the audits endpoint"
  require_pattern "/telemetry/events" \
    "soar-boot/apps/soar-admin-app/src/test/java/com/yzkf/framework/admin/web/SoarAdminAppControllerIT.java" \
    "Admin app contract test must ingest frontend telemetry"
  require_pattern "/framework/admin/telemetry" \
    "soar-boot/apps/soar-admin-app/src/test/java/com/yzkf/framework/admin/web/SoarAdminAppControllerIT.java" \
    "Admin app contract test must cover the telemetry endpoint"
  require_pattern "X-Trace-Id" \
    "soar-boot/apps/soar-admin-app/src/test/java/com/yzkf/framework/admin/web/SoarAdminAppControllerIT.java" \
    "Admin app contract test must assert X-Trace-Id propagation"
  require_pattern "/framework/example/audits" \
    "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java" \
    "Example app contract test must cover the audits endpoint"
  require_pattern "/telemetry/events" \
    "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java" \
    "Example app contract test must ingest frontend telemetry"
  require_pattern "/framework/example/telemetry" \
    "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java" \
    "Example app contract test must cover the telemetry endpoint"
  require_pattern "X-Trace-Id" \
    "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java" \
    "Example app contract test must assert X-Trace-Id propagation"
fi

if [[ ${#errors[@]} -gt 0 ]]; then
  printf '%s\n' "Backend observability baseline check failed:"
  printf -- '- %s\n' "${errors[@]}"
  exit 1
fi

echo "Backend observability baseline check passed"
