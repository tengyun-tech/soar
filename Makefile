.PHONY: doctor doctor-bootstrap doctor-report environment-report-artifact governance-check governance-ci governance-report governance-report-artifact changeset-check changeset-report changeset-report-artifact release-manifest release-manifest-check release-publish-plan release-publish-plan-artifact pilot-adoption-evidence migration-gap-inventory migration-gap-inventory-check migration-reduction-plan migration-reduction-plan-check blueprint-completion-report blueprint-completion-report-check frontend-release-notes backend-release-notes release-artifacts release-artifacts-check release-artifacts-index release-artifacts-summary release-ready-check release-readiness-report release-readiness-artifact web-install web-check web-unit web-coverage web-e2e-install web-e2e web-build web-new-app-bootstrap web-release-config-bootstrap web-publish-dry-run web-publish web-ci boot-new-app-bootstrap boot-format-check boot-verify boot-skeleton-validate boot-report-validate boot-starter-test boot-module-test boot-unit-test boot-app-contract-test boot-app-image boot-integration-test boot-ci ci

doctor:
	bash infra/scripts/check-env.sh

doctor-bootstrap:
	bash infra/scripts/doctor-bootstrap.sh

doctor-report:
	bash infra/scripts/check-env.sh --report artifacts/environment/env-baseline.json

environment-report-artifact:
	bash infra/scripts/check-env.sh --report artifacts/release/env-baseline.json || test -f artifacts/release/env-baseline.json

governance-check:
	bash infra/scripts/check-env.sh
	python3 infra/scripts/check-environment-layer-governance.py
	python3 infra/scripts/check-mode-isolation-governance.py
	python3 infra/scripts/check-security-governance.py
	python3 infra/scripts/check-data-masking-governance.py
	python3 infra/scripts/check-collaboration-governance.py
	python3 infra/scripts/check-observability-alert-governance.py
	python3 infra/scripts/check-pilot-adoption-governance.py
	python3 infra/scripts/check-compatibility-governance.py
	python3 infra/scripts/check-public-capability-governance.py
	python3 infra/scripts/check-test-coverage-governance.py
	python3 infra/scripts/check_migration_gap_baseline.py
	bash infra/scripts/check-workspace-deps.sh
	bash infra/scripts/check-frontend-api-boundary.sh
	python3 infra/scripts/check-frontend-prettier-governance.py
	python3 infra/scripts/check-frontend-stylelint-governance.py
	bash infra/scripts/check-main-shell-api-boundary.sh
	python3 infra/scripts/check-frontend-federation-governance.py
	python3 infra/scripts/check-frontend-e2e-governance.py
	python3 infra/scripts/check-frontend-template-bootstrap-governance.py
	python3 infra/scripts/check-backend-template-bootstrap-governance.py
	python3 infra/scripts/check-frontend-ui-governance.py
	bash infra/scripts/check-frontend-observability-baseline.sh
	python3 infra/scripts/check-frontend-config-governance.py
	python3 infra/scripts/check-frontend-package-governance.py
	python3 infra/scripts/check-backend-app-contract-governance.py
	python3 infra/scripts/check-backend-config-governance.py
	python3 infra/scripts/check-interface-protocol-governance.py
	bash infra/scripts/check-backend-observability-baseline.sh
	python3 infra/scripts/check-backend-bom-governance.py
	python3 infra/scripts/check-backend-format-governance.py
	python3 infra/scripts/check-backend-logging-governance.py
	python3 infra/scripts/check-backend-jacoco-governance.py
	python3 infra/scripts/check-backend-module-test-governance.py
	bash infra/scripts/check-frontend-changeset.sh
	bash infra/scripts/check-docs-baseline.sh
	python3 infra/scripts/check-component-usage-governance.py
	python3 infra/scripts/check-docs-example-governance.py
	python3 infra/scripts/check-frontend-versioning-governance.py
	python3 infra/scripts/check-ci-contract.py
	bash infra/scripts/check-typed-bridge-baseline.sh
	bash infra/scripts/check-typed-bridge-docs.sh
	bash infra/scripts/check-typed-bridge-messages.sh
	python3 infra/scripts/check-controller-export-tests.py
	python3 infra/scripts/check-release-manifest.py

governance-ci: governance-check release-artifacts-check

governance-report:
	python3 infra/scripts/generate_governance_report.py --output artifacts/release/governance-report.json

governance-report-artifact: governance-report

changeset-check:
	bash infra/scripts/check-frontend-changeset.sh

changeset-report:
	python3 infra/scripts/report-frontend-changeset.py

changeset-report-artifact:
	python3 infra/scripts/report-frontend-changeset.py --output artifacts/release/frontend-changeset-report.json

release-manifest:
	bash infra/scripts/prepare-release-manifest.sh

release-manifest-check:
	python3 infra/scripts/check-release-manifest.py

release-publish-plan:
	python3 infra/scripts/generate_release_publish_plan.py --output artifacts/release/release-publish-plan.json

release-publish-plan-artifact: release-publish-plan

frontend-release-notes:
	python3 infra/scripts/generate_frontend_release_notes.py --output artifacts/release/frontend-release-notes.md

backend-release-notes:
	python3 infra/scripts/generate_backend_release_notes.py --output artifacts/release/backend-release-notes.md

pilot-adoption-evidence:
	python3 infra/scripts/generate_pilot_adoption_evidence.py --output artifacts/release/pilot-adoption-evidence.json

migration-gap-inventory:
	python3 infra/scripts/generate_migration_gap_inventory.py --output artifacts/release/migration-gap-inventory.json

migration-gap-inventory-check:
	python3 infra/scripts/check_migration_gap_inventory.py

migration-reduction-plan:
	python3 infra/scripts/generate_migration_reduction_plan.py --output artifacts/release/migration-reduction-plan.json

migration-reduction-plan-check:
	python3 infra/scripts/check_migration_reduction_plan.py

blueprint-completion-report:
	python3 infra/scripts/generate_blueprint_completion_report.py --output artifacts/release/blueprint-completion-report.json

blueprint-completion-report-check:
	python3 infra/scripts/check_blueprint_completion_report.py

release-artifacts: release-manifest changeset-report-artifact release-readiness-artifact governance-report-artifact environment-report-artifact release-publish-plan-artifact pilot-adoption-evidence migration-gap-inventory migration-reduction-plan blueprint-completion-report frontend-release-notes backend-release-notes release-artifacts-summary release-artifacts-index

release-artifacts-check: release-artifacts
	python3 infra/scripts/check_migration_gap_inventory.py
	python3 infra/scripts/check_migration_reduction_plan.py
	python3 infra/scripts/check_blueprint_completion_report.py
	python3 infra/scripts/check-release-artifacts-content.py
	python3 infra/scripts/check-release-artifacts-index.py

release-artifacts-summary:
	python3 infra/scripts/generate_release_artifacts_summary.py --output artifacts/release/release-artifacts-summary.md

release-artifacts-index:
	python3 infra/scripts/generate_release_artifacts_index.py --output artifacts/release/release-artifacts-index.json

release-ready-check:
	python3 infra/scripts/check-release-readiness.py

release-readiness-report:
	python3 infra/scripts/check-release-readiness.py --report-only

release-readiness-artifact:
	python3 infra/scripts/check-release-readiness.py --report-only --output artifacts/release/release-readiness.json

web-install:
	cd soar-web && corepack pnpm install $(PNPM_INSTALL_FLAGS)

web-check:
	cd soar-web && corepack pnpm check

web-unit:
	cd soar-web && corepack pnpm test:unit

web-coverage:
	cd soar-web && corepack pnpm test:coverage

web-e2e-install:
	cd soar-web && corepack pnpm test:e2e:install

web-e2e:
	cd soar-web && corepack pnpm test:e2e

web-build:
	cd soar-web && corepack pnpm build

web-new-app-bootstrap:
	cd soar-web && APP_NAME="$(APP_NAME)" APP_TITLE="$(APP_TITLE)" APP_FRAMEWORK_BASE_PATH="$(APP_FRAMEWORK_BASE_PATH)" APP_COPYRIGHT_COMPANY="$(APP_COPYRIGHT_COMPANY)" APP_TARGET_DIR="$(APP_TARGET_DIR)" APP_DRY_RUN="$(APP_DRY_RUN)" node ./scripts/bootstrap-business-app.mjs

boot-new-app-bootstrap:
	cd soar-boot && APP_NAME="$(APP_NAME)" APP_ARTIFACT_ID="$(APP_ARTIFACT_ID)" APP_TITLE="$(APP_TITLE)" APP_OWNER="$(APP_OWNER)" APP_FRAMEWORK_BASE_PATH="$(APP_FRAMEWORK_BASE_PATH)" APP_JAVA_PACKAGE="$(APP_JAVA_PACKAGE)" APP_TARGET_DIR="$(APP_TARGET_DIR)" APP_AUTO_REGISTER="$(APP_AUTO_REGISTER)" APP_DRY_RUN="$(APP_DRY_RUN)" node ./scripts/bootstrap-business-app.mjs

web-release-config-bootstrap:
	cd soar-web && node ./scripts/bootstrap-release-config.mjs

web-publish-dry-run:
	cd soar-web && corepack pnpm release:publish:dry-run

web-publish:
	cd soar-web && corepack pnpm release:publish

web-ci: web-install changeset-check web-e2e-install web-check web-e2e

boot-format-check:
	cd soar-boot && mvn -B -ntp spotless:check

boot-verify:
	cd soar-boot && mvn -B -ntp verify

boot-skeleton-validate:
	cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-core,kernel/soar-kernel-api,starters/soar-starter-web,starters/soar-starter-auth,starters/soar-starter-cache,starters/soar-starter-db,starters/soar-starter-file,starters/soar-starter-observability,modules/soar-module-system,modules/soar-module-job,modules/soar-module-gpt,apps/soar-admin-app,apps/soar-crm-sales-app,apps/soar-example-app -am validate

boot-report-validate:
	cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pwith-report -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-api,soar-impl-report,modules/soar-module-report -am validate

boot-starter-test:
	cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl starters/soar-starter-web,starters/soar-starter-auth,starters/soar-starter-cache,starters/soar-starter-db,starters/soar-starter-file,starters/soar-starter-observability -am test

boot-module-test:
	cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl modules/soar-module-system,modules/soar-module-job,modules/soar-module-gpt -am test
	cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pwith-report -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-api,soar-impl-report,modules/soar-module-report -am test

boot-unit-test: boot-starter-test boot-module-test boot-app-contract-test

boot-app-contract-test:
	cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl apps/soar-admin-app,apps/soar-crm-sales-app,apps/soar-example-app -am -Dtest=SoarAdminAppControllerIT,SoarCrmSalesAppControllerIT,SoarExampleAppControllerIT -Dsurefire.failIfNoSpecifiedTests=false test

boot-app-image:
	cd soar-boot && mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton -pl apps/soar-admin-app,apps/soar-crm-sales-app,apps/soar-example-app -am spring-boot:build-image -DskipTests

boot-integration-test:
	bash infra/scripts/run-boot-testcontainers.sh

boot-ci: boot-format-check boot-verify boot-skeleton-validate boot-report-validate boot-unit-test boot-integration-test

ci: governance-ci web-ci boot-ci
