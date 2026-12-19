#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/../.."

package_files="$(find soar-web -name package.json -not -path '*/node_modules/*' | sort)"

if [ -z "${package_files}" ]; then
  echo "No package.json files found under soar-web"
  exit 1
fi

if grep -nE '"[^"]*"[[:space:]]*:[[:space:]]*"link:[^"]+"' ${package_files} >/dev/null; then
  echo "Found forbidden link: dependencies in soar-web package manifests"
  grep -nE '"[^"]*"[[:space:]]*:[[:space:]]*"link:[^"]+"' ${package_files}
  exit 1
fi

if grep -nE '/Users/|[A-Za-z]:\\\\' ${package_files} >/dev/null; then
  echo "Found forbidden absolute local paths in soar-web package manifests"
  grep -nE '/Users/|[A-Za-z]:\\\\' ${package_files}
  exit 1
fi

echo "Workspace dependency check passed"
