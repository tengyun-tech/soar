#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BOOT_DIR="$ROOT_DIR/soar-boot"

TMP_FILE="$(mktemp)"
trap 'rm -f "$TMP_FILE"' EXIT

rg -n \
  -g '*.java' \
  'TypedResult\.error\("([^"]*成功[^"]*)"' \
  "$BOOT_DIR" \
  >"$TMP_FILE" || true

if [[ -s "$TMP_FILE" ]]; then
  echo "Typed bridge message check failed: contradictory TypedResult.error success copy detected."
  cat "$TMP_FILE"
  exit 1
fi

echo "Typed bridge message check passed"
