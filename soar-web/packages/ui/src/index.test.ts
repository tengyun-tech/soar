import {describe, expect, it} from "vitest";
import {
    builtInUiPresets,
    createUiCssVarName,
    createUiCssVars,
    defaultUiPreset,
    resolveUiPreset,
    slateUiPreset,
} from "./index";

describe("@soar/ui", () => {
    it("provides built-in presets with stable ids", () => {
        expect(builtInUiPresets.map((preset) => preset.id)).toEqual([
            "default",
            "slate",
        ]);
        expect(defaultUiPreset.tokens.length).toBeGreaterThanOrEqual(8);
        expect(slateUiPreset.tokens.length).toBe(defaultUiPreset.tokens.length);
    });

    it("creates css custom property names and maps", () => {
        expect(createUiCssVarName("color-brand-primary")).toBe(
            "--soar-color-brand-primary",
        );
        expect(createUiCssVars(defaultUiPreset)).toMatchObject({
            "--soar-color-brand-primary": "#0f766e",
            "--soar-color-surface-card": "#ffffff",
        });
    });

    it("applies token overrides without mutating source preset", () => {
        const resolved = resolveUiPreset(defaultUiPreset, {
            "color-brand-primary": "#123456",
            "color-text-primary": "#111827",
        });

        expect(resolved.tokens).toContainEqual({
            name: "color-brand-primary",
            value: "#123456",
        });
        expect(resolved.tokens).toContainEqual({
            name: "color-text-primary",
            value: "#111827",
        });
        expect(defaultUiPreset.tokens).toContainEqual({
            name: "color-brand-primary",
            value: "#0f766e",
        });
    });
});
