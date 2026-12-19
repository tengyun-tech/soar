import {beforeEach, describe, expect, it, vi} from "vitest";

const getNewest = vi.fn();
const getNoticeList = vi.fn();

vi.mock("./news", () => ({
    getNewest,
}));

vi.mock("./notice", () => ({
    getNoticeList,
}));

describe("core home api wrappers", () => {
    beforeEach(() => {
        getNewest.mockReset();
        getNoticeList.mockReset();
    });

    it("delegates latest news lookup to the shared news api", async () => {
        const expected = Promise.resolve({code: 0});
        getNewest.mockReturnValue(expected);

        const {getHomeNews} = await import("./home");

        expect(getHomeNews(3)).toBe(expected);
        expect(getNewest).toHaveBeenCalledWith(3);
    });

    it("builds the default home notice query via the shared notice api", async () => {
        const expected = Promise.resolve({code: 0});
        getNoticeList.mockReturnValue(expected);

        const {getHomeNotices} = await import("./home");

        expect(getHomeNotices(5)).toBe(expected);
        expect(getNoticeList).toHaveBeenCalledWith({
            pageNum: 1,
            pageSize: 5,
            type: "",
            title: "",
        });
    });
});
