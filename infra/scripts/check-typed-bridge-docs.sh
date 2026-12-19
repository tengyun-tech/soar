#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BOOT_DIR="$ROOT_DIR/soar-boot"

TMP_FILE="$(mktemp)"
trap 'rm -f "$TMP_FILE"' EXIT

rg -n \
  -g '*.java' \
  '(@return com\.yzkf\.common\.model\.Result|@return com\.fangda\.core\.model\.ReturnData|@return com\.yzkf\.common\.model\.TypedResult|@return com\.yzkf\.core\.page\.TableDataInfo)' \
  "$BOOT_DIR" \
  >"$TMP_FILE" || true

if [[ -s "$TMP_FILE" ]]; then
  echo "Typed bridge docs check failed: stale legacy or type-name return docs detected."
  cat "$TMP_FILE"
  exit 1
fi

echo "Typed bridge docs check passed"
