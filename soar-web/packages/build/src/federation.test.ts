import {describe, expect, it} from "vitest";

import {
    createFederationHostRemotes,
    createFederationInitModulePath,
    createFederationRemoteRegistry,
    createFederationRuntimeRemotes,
} from "./federation.js";

const remotes = [
    {
        name: "system",
        port: 3001,
        entry: "entry.js",
    },
    {
        name: "report",
        port: 3002,
        entry: "/remoteEntry.js",
    },
];

describe("build federation helpers", () => {
    it("creates host remotes for dev mode", () => {
        expect(createFederationHostRemotes(remotes, {isProd: false})).toEqual({
            system: {
                type: "module",
                entry: "http://localhost:3001/entry.js",
                entryGlobalName: "system",
                shareScope: "default",
            },
            report: {
                type: "module",
                entry: "http://localhost:3002/remoteEntry.js",
                entryGlobalName: "report",
                shareScope: "default",
            },
        });
    });

    it("creates runtime remotes for same-origin mode", () => {
        expect(
            createFederationRuntimeRemotes(remotes, {
                useSameOrigin: true,
            }),
        ).toEqual([
            {
                name: "system",
                entry: "/system/entry.js",
                type: "module",
            },
            {
                name: "report",
                entry: "/report/remoteEntry.js",
                type: "module",
            },
        ]);
        expect(
            createFederationRemoteRegistry(remotes, {
                useSameOrigin: true,
            }),
        ).toEqual({
            system: {
                name: "system",
                entry: "/system/entry.js",
                type: "module",
            },
            report: {
                name: "report",
                entry: "/report/remoteEntry.js",
                type: "module",
            },
        });
    });

    it("builds the default remote init module path", () => {
        expect(createFederationInitModulePath("system")).toBe("system/core/initData");
        expect(createFederationInitModulePath("report", "core/bootstrap")).toBe(
            "report/core/bootstrap",
        );
    });
});
