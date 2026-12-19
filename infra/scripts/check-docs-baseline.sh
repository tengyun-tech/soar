#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/../.."

required_files=(
  "docs/architecture/overview.md"
  "docs/architecture/frontend-packages.md"
  "docs/architecture/backend-modules.md"
  "docs/architecture/interface-governance.md"
  "docs/architecture/data-masking-governance.md"
  "docs/architecture/security-governance.md"
  "docs/architecture/module-federation-protocol.md"
  "docs/getting-started/new-app.md"
  "docs/components/usage.md"
  "docs/configuration/guide.md"
  "docs/engineering/standards.md"
  "docs/engineering/release.md"
  "docs/engineering/collaboration-workflows.md"
  "docs/engineering/public-capability-review.md"
  "docs/engineering/observability-alerting.md"
  "docs/engineering/test-and-coverage-baseline.md"
  "docs/engineering/frontend-versioning.md"
  "docs/engineering/backend-versioning.md"
  "docs/migration/phase-1.md"
  "docs/migration/blueprint-status.md"
  "docs/migration/blueprint-audit.md"
  "docs/migration/compatibility-policy.md"
  "docs/migration/pilot-adoption-playbook.md"
  "docs/migration/upgrade-guide.md"
  "docs/faq/common-issues.md"
)

missing=0

for file in "${required_files[@]}"; do
  if [ ! -f "${file}" ]; then
    echo "Missing required doc: ${file}"
    missing=1
  fi
done

if [ "${missing}" -ne 0 ]; then
  exit 1
fi

echo "Documentation baseline check passed"
