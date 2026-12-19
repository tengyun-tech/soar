#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/../.."

tmp_file="$(mktemp)"
trap 'rm -f "${tmp_file}"' EXIT

rg -n \
  --glob '!**/dist/**' \
  'from "@/api/|from '\''@/api/' \
  soar-web/apps/main/src/views \
  soar-web/apps/main/src/components > "${tmp_file}" || true

if [[ -s "${tmp_file}" ]]; then
  echo "Main shell API boundary check failed: apps/main views/components must consume public API packages instead of @/api modules"
  cat "${tmp_file}"
  exit 1
fi

if find soar-web/apps/main/src/api -type f \( -name '*.ts' -o -name '*.tsx' -o -name '*.js' -o -name '*.mjs' \) | grep -q .; then
  echo "Main shell API boundary check failed: apps/main/src/api should stay empty after API promotion into public packages"
  find soar-web/apps/main/src/api -type f \( -name '*.ts' -o -name '*.tsx' -o -name '*.js' -o -name '*.mjs' \) | sort
  exit 1
fi

echo "Main shell API boundary check passed"
