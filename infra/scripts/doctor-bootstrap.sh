#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/../.."

node_version="$(tr -d '\r' < .nvmrc | head -n 1)"
java_version="$(tr -d '\r' < .java-version | head -n 1)"

cat <<EOF
Soar environment bootstrap hints

Required baseline:
- Node.js: ${node_version}
- pnpm: 9.x
- JDK: ${java_version}
- Maven: 3.9.x

Recommended alignment commands:

1. Node.js via nvm:
   nvm install ${node_version}
   nvm use ${node_version}

2. pnpm via Corepack:
   corepack enable
   corepack prepare pnpm@9 --activate

3. JDK via SDKMAN:
   sdk env install || true
   sdk install java ${java_version}-tem
   sdk use java ${java_version}-tem

4. Maven verification:
   mvn -version

5. Re-check workspace baseline:
   make doctor
   make doctor-report

Repository version anchors:
- .nvmrc => ${node_version}
- soar-web/.nvmrc => ${node_version}
- .java-version => ${java_version}
EOF
