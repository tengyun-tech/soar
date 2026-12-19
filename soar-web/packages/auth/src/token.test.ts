import { beforeEach, describe, expect, it, vi } from "vitest";

const store = new Map<string, string>();

vi.mock("./crypto", () => ({
    encrypt: (value: string) => value,
    decrypt: (value: string) => value,
}));

const windowStub = {
    __APP_ENV__: "development",
    sessionStorage: {
        getItem: (key: string) => store.get(key) ?? null,
        setItem: (key: string, value: string) => {
            store.set(key, value);
        },
        removeItem: (key: string) => {
            store.delete(key);
        },
        clear: () => {
            store.clear();
        },
    },
    localStorage: {
        getItem: vi.fn(),
        setItem: vi.fn(),
        removeItem: vi.fn(),
        clear: vi.fn(),
    },
};

Object.defineProperty(globalThis, "window", {
    value: windowStub,
    writable: true,
});

Object.defineProperty(globalThis, "sessionStorage", {
    value: {
        getItem: (key: string) => store.get(key) ?? null,
        setItem: (key: string, value: string) => {
            store.set(key, value);
        },
        removeItem: (key: string) => {
            store.delete(key);
        },
        clear: () => {
            store.clear();
        },
    },
    writable: true,
});

Object.defineProperty(globalThis, "localStorage", {
    value: windowStub.localStorage,
    writable: true,
});

describe("auth token helpers", () => {
    beforeEach(() => {
        store.clear();
        vi.resetModules();
    });

    it("stores and clears the auth token through session storage", async () => {
        const { clearAuthToken, getAuthToken, setAuthToken } = await import("./token");

        setAuthToken("token-123");
        expect(getAuthToken()).toBe("token-123");

        clearAuthToken();
        expect(getAuthToken()).toBe("");
    });
});
