#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BOOT_DIR="$ROOT_DIR/soar-boot"

TMP_FILE="$(mktemp)"
trap 'rm -f "$TMP_FILE"' EXIT

append_matches() {
  rg -n \
    -g '*.java' \
    "$1" \
    "$BOOT_DIR" \
    >>"$TMP_FILE" || true
}

append_matches 'import com\.yzkf\.common\.model\.Result;'
append_matches '(^|[^A-Za-z0-9_])Result\.(list|success|error)\('
append_matches '\b(public|protected)\s+Result\s+[A-Za-z_][A-Za-z0-9_]*\s*\('

if [[ -s "$TMP_FILE" ]]; then
  if ! grep -Ev \
    '/soar-impl-common/src/main/java/com/yzkf/common/model/Result\.java:|/soar-impl-common/src/test/java/com/yzkf/common/model/ResultTest\.java:|:[0-9]+:\s*//' \
    "$TMP_FILE" \
    >"${TMP_FILE}.filtered"; then
    :
  fi

  if [[ -s "${TMP_FILE}.filtered" ]]; then
    echo "Typed bridge baseline check failed: legacy Result runtime usage detected."
    cat "${TMP_FILE}.filtered"
    exit 1
  fi
fi

echo "Typed bridge baseline check passed"
