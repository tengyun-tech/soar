#!/usr/bin/env bash

set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
output_path="${1:-${repo_root}/artifacts/release/release-manifest.json}"

python3 "${repo_root}/infra/scripts/generate_release_manifest.py" --output "${output_path}"
echo "Release manifest written to ${output_path}"
