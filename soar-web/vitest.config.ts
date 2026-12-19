import { defineConfig } from "vitest/config";
import { fileURLToPath } from "node:url";

const rootDir = fileURLToPath(new URL(".", import.meta.url));

export default defineConfig({
    root: rootDir,
    resolve: {
        alias: {
            "@soar/http": fileURLToPath(new URL("./packages/http/src/index.ts", import.meta.url)),
        },
    },
    test: {
        environment: "node",
        include: ["packages/*/src/**/*.test.ts", "apps/*/src/**/*.test.ts"],
        coverage: {
            provider: "v8",
            reporter: ["text-summary", "json-summary"],
            reportsDirectory: "./coverage/baseline",
            include: [
                "packages/auth/src/token.ts",
                "packages/build/src/federation.js",
                "packages/config/src/index.ts",
                "packages/core/src/api/common.ts",
                "packages/core/src/api/home.ts",
                "packages/core/src/api/schedule.ts",
                "packages/core/src/observability.ts",
                "packages/http/src/number.ts",
                "packages/shared/src/utils/mask.ts",
                "packages/shared/src/utils/page.ts",
                "packages/ui/src/index.ts",
            ],
            thresholds: {
                lines: 70,
                functions: 70,
                branches: 70,
                statements: 70,
            },
        },
    },
});
