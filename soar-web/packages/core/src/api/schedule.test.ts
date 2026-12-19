import {beforeEach, describe, expect, it, vi} from "vitest";

const http = {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
};

vi.mock("@soar/http", () => ({
    default: http,
}));

describe("core schedule api wrappers", () => {
    beforeEach(() => {
        http.get.mockReset();
        http.post.mockReset();
        http.put.mockReset();
        http.delete.mockReset();
    });

    it("requests calendar tasks with yearMonth query params", async () => {
        const expected = Promise.resolve({code: 0});
        http.get.mockReturnValue(expected);

        const {getCalendarTaskInfo} = await import("./schedule");

        expect(getCalendarTaskInfo({yearMonth: "2026-07"})).toBe(expected);
        expect(http.get).toHaveBeenCalledWith("/system/schedule/getCalendar", {
            params: {yearMonth: "2026-07"},
        });
    });

    it("wraps schedule detail and mutation routes consistently", async () => {
        http.get.mockReturnValue("detail");
        http.post.mockReturnValue("create");
        http.put.mockReturnValue("update");
        http.delete.mockReturnValue("remove");

        const {
            createTaskInfo,
            deleteTaskInfo,
            finishTaskInfo,
            getTaskInfoById,
            updateTaskInfo,
        } = await import("./schedule");

        expect(getTaskInfoById(9)).toBe("detail");
        expect(http.get).toHaveBeenCalledWith("/system/schedule/byid", {id: 9});

        expect(createTaskInfo({title: "Plan"})).toBe("create");
        expect(http.post).toHaveBeenCalledWith("/system/schedule/add", {title: "Plan"});

        expect(updateTaskInfo({id: 9, title: "Updated"})).toBe("update");
        expect(http.put).toHaveBeenCalledWith("/system/schedule/edit", {
            id: 9,
            title: "Updated",
        });

        expect(finishTaskInfo([9, 10])).toBe("update");
        expect(http.put).toHaveBeenCalledWith("/system/schedule/finish", {ids: [9, 10]});

        expect(deleteTaskInfo([9])).toBe("remove");
        expect(http.delete).toHaveBeenCalledWith("/system/schedule/remove", {ids: [9]});
    });
});
