#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/../.."

errors=()

require_file() {
  local path="$1"
  if [[ ! -f "${path}" ]]; then
    errors+=("Missing required frontend observability file: ${path}")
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

require_file "soar-web/packages/core/src/observability.ts"
require_file "soar-web/templates/business-app/src/main.ts"
require_file "soar-web/apps/main/src/main.ts"
require_file "soar-web/apps/main/src/setup/env.ts"
require_file "soar-web/templates/business-app/src/views/FrameworkTelemetryView.vue"
require_file "soar-web/templates/business-app/src/router/index.ts"

if [[ ${#errors[@]} -eq 0 ]]; then
  require_pattern "export function installFrontendObservability" \
    "soar-web/packages/core/src/observability.ts" \
    "Frontend observability package must export installFrontendObservability"
  require_pattern "export function setupFrontendObservability" \
    "soar-web/packages/core/src/observability.ts" \
    "Frontend observability package must export setupFrontendObservability"

  require_pattern "setupFrontendObservability" \
    "soar-web/templates/business-app/src/main.ts" \
    "Business app template must wire setupFrontendObservability at startup"
  require_pattern "observability:" \
    "soar-web/templates/business-app/src/main.ts" \
    "Business app template must declare runtime observability config"
  require_pattern "getFrameworkTelemetry" \
    "soar-web/templates/business-app/src/views/FrameworkTelemetryView.vue" \
    "Business app template must expose a framework telemetry sample view"
  require_pattern "path: \"/telemetry\"" \
    "soar-web/templates/business-app/src/router/index.ts" \
    "Business app template router must expose the telemetry route"

  require_pattern "setupFrontendObservability" \
    "soar-web/apps/main/src/main.ts" \
    "Main shell must wire setupFrontendObservability at startup"
  require_pattern "observability:" \
    "soar-web/apps/main/src/setup/env.ts" \
    "Main shell runtime env setup must declare observability config"
  require_pattern "VITE_APP_OBSERVABILITY" \
    "soar-web/apps/main/src/setup/env.ts" \
    "Main shell runtime env setup must support VITE_APP_OBSERVABILITY"
  require_pattern "VITE_APP_TELEMETRY_ENDPOINT" \
    "soar-web/apps/main/src/setup/env.ts" \
    "Main shell runtime env setup must support VITE_APP_TELEMETRY_ENDPOINT"
fi

if [[ ${#errors[@]} -gt 0 ]]; then
  printf '%s\n' "Frontend observability baseline check failed:"
  printf -- '- %s\n' "${errors[@]}"
  exit 1
fi

echo "Frontend observability baseline check passed"
