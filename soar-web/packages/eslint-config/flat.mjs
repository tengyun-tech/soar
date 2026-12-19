import js from "@eslint/js";
import globals from "globals";
import tseslint from "typescript-eslint";

const frameworkFiles = [
  "packages/auth/src/**/*.{ts,tsx}",
  "packages/config/src/**/*.{ts,tsx}",
  "packages/http/src/**/*.{ts,tsx}",
  "packages/ui/src/**/*.{ts,tsx}",
  "templates/business-app/src/**/*.{ts,tsx}",
];

export default [
  {
    ignores: [
      "**/dist/**",
      "**/node_modules/**",
      "**/.__mf__temp/**",
      "**/*.d.ts",
      "apps/**",
      "packages/assets/**",
      "packages/build/**",
      "packages/component/**",
      "packages/core/**",
      "packages/shared/**",
    ],
  },
  js.configs.recommended,
  ...tseslint.config(
    {
      files: frameworkFiles,
      extends: [...tseslint.configs.recommended],
      languageOptions: {
        ecmaVersion: "latest",
        sourceType: "module",
        globals: {
          ...globals.browser,
        },
      },
      rules: {
        "@typescript-eslint/no-explicit-any": "off",
      },
    },
    {
      files: [
        "packages/auth/src/**/*.test.ts",
        "packages/config/src/**/*.test.ts",
        "packages/http/src/**/*.test.ts",
      ],
      languageOptions: {
        globals: {
          ...globals.browser,
          describe: "readonly",
          expect: "readonly",
          it: "readonly",
        },
      },
    },
    {
      files: [
        "packages/eslint-config/**/*.{js,cjs,mjs}",
        "templates/business-app/vite.config.js",
      ],
      languageOptions: {
        ecmaVersion: "latest",
        sourceType: "module",
        globals: {
          ...globals.node,
        },
      },
      rules: {
        "no-undef": "off",
      },
    },
  ),
];
