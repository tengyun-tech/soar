import {describe, expect, it} from "vitest";

import {getPagedItems, getPagedTotal} from "./page";

describe("page utils", () => {
    it("supports legacy rows payloads", () => {
        const payload = {
            rows: [{id: 1}, {id: 2}],
            total: 12,
        };

        expect(getPagedItems(payload)).toEqual([{id: 1}, {id: 2}]);
        expect(getPagedTotal(payload)).toBe(12);
    });

    it("supports new soar items payloads", () => {
        const payload = {
            items: [{id: "a"}],
            total: 3,
            pageNum: 1,
            pageSize: 10,
        };

        expect(getPagedItems(payload)).toEqual([{id: "a"}]);
        expect(getPagedTotal(payload)).toBe(3);
    });

    it("supports direct array payloads", () => {
        const payload = ["x", "y", "z"];

        expect(getPagedItems(payload)).toEqual(["x", "y", "z"]);
        expect(getPagedTotal(payload)).toBe(3);
    });

    it("falls back to empty results for unknown payloads", () => {
        expect(getPagedItems(undefined)).toEqual([]);
        expect(getPagedTotal(undefined)).toBe(0);
        expect(getPagedItems({foo: "bar"} as never)).toEqual([]);
        expect(getPagedTotal({foo: "bar"} as never)).toBe(0);
    });
});
