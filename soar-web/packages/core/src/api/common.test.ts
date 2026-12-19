import {beforeEach, describe, expect, it, vi} from "vitest";

const getRuntimeConfig = vi.fn();

vi.mock("@soar/config", () => ({
    getRuntimeConfig,
}));

describe("core api common helpers", () => {
    beforeEach(() => {
        getRuntimeConfig.mockReset();
        getRuntimeConfig.mockReturnValue({
            api: {
                apiServer: "/gateway",
            },
        });
    });

    it("builds API urls from runtime config", async () => {
        const {buildApiUrl} = await import("./common");

        expect(buildApiUrl("system/user/import")).toBe("/gateway/system/user/import");
        expect(buildApiUrl("/report/preview/RPT001")).toBe("/gateway/report/preview/RPT001");
    });

    it("keeps external urls untouched", async () => {
        const {buildApiUrl} = await import("./common");

        expect(buildApiUrl("https://cdn.example.test/theme.css")).toBe(
            "https://cdn.example.test/theme.css"
        );
    });
});
