import { describe, expect, it } from "vitest";

import { toInt } from "./number";

describe("toInt", () => {
    it("returns null for nullish values", () => {
        expect(toInt(undefined as unknown as string)).toBeNull();
        expect(toInt(null as unknown as string)).toBeNull();
    });

    it("parses string values as integers", () => {
        expect(toInt("42")).toBe(42);
        expect(toInt("08")).toBe(8);
    });

    it("returns numbers unchanged", () => {
        expect(toInt(7)).toBe(7);
    });
});
