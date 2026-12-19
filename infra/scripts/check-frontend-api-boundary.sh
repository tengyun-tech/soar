#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/../.."

search_roots=(
  "soar-web/apps"
  "soar-web/packages"
)

tmp_file="$(mktemp)"
tmp_axios_file="$(mktemp)"
trap 'rm -f "${tmp_file}"' EXIT
trap 'rm -f "${tmp_file}" "${tmp_axios_file}"' EXIT

rg -n \
  --glob '!**/dist/**' \
  --glob '!**/src/setup/env.ts' \
  --glob '!**/*.test.ts' \
  'import\.meta\.env\.VITE_APP_BASE_API|config\.api\.apiServer[[:space:]]*\+|getRuntimeConfig\(\)\.api\.apiServer[[:space:]]*\+' \
  "${search_roots[@]}" > "${tmp_file}" || true

if [[ -s "${tmp_file}" ]]; then
  echo "Frontend API boundary check failed: direct API base URL composition is forbidden outside runtime env setup"
  cat "${tmp_file}"
  exit 1
fi

rg -n \
  --glob '!**/dist/**' \
  'import axios' \
  soar-web/apps/*/src/views \
  soar-web/apps/*/src/components > "${tmp_axios_file}" || true

if [[ -s "${tmp_axios_file}" ]]; then
  echo "Frontend API boundary check failed: view/component layer must not import axios directly"
  cat "${tmp_axios_file}"
  exit 1
fi

echo "Frontend API boundary check passed"
