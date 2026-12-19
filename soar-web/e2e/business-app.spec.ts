import {expect, test} from "@playwright/test";

const capabilityPayload = {
    code: 0,
    msg: "success",
    data: {
        items: [
            {
                id: "soar-starter-web",
                name: "Web Starter",
                kind: "starter",
                source: "starter",
                description: "HTTP + MVC baseline",
            },
            {
                id: "soar-module-system",
                name: "System Module",
                kind: "module",
                source: "module",
                description: "System domain baseline",
            },
        ],
        total: 2,
        pageNum: 1,
        pageSize: 20,
    },
};

const auditPayload = {
    code: 0,
    msg: "success",
    data: {
        items: [
            {
                traceId: "trace-fast",
                method: "GET",
                path: "/framework/example/health",
                status: 200,
                durationMs: 23,
                clientIp: "127.0.0.1",
                occurredAt: "2026-07-01T00:00:00Z",
            },
            {
                traceId: "trace-slow",
                method: "POST",
                path: "/framework/example/capabilities",
                status: 201,
                durationMs: 180,
                clientIp: "10.0.0.8",
                occurredAt: "2026-07-01T00:00:01Z",
            },
        ],
        total: 2,
        pageNum: 1,
        pageSize: 20,
    },
};

const telemetryPayload = {
    code: 0,
    msg: "success",
    data: {
        items: [
            {
                kind: "page_view",
                appName: "Soar Business App Template",
                timestamp: "2026-07-01T00:00:02Z",
                page: {
                    path: "/orders",
                    href: "https://example.test/orders",
                    title: "Orders",
                    routeName: "orders",
                },
                payload: {
                    source: "navigation",
                    referrer: "https://example.test/",
                },
            },
            {
                kind: "performance",
                appName: "Soar Business App Template",
                timestamp: "2026-07-01T00:00:03Z",
                page: {
                    path: "/orders",
                    href: "https://example.test/orders",
                    title: "Orders",
                    routeName: "orders",
                },
                payload: {
                    metric: "navigation.duration",
                    value: 118.4,
                    unit: "ms",
                },
            },
        ],
        total: 2,
        pageNum: 1,
        pageSize: 20,
    },
};

test.beforeEach(async ({page}) => {
    await page.route("**/framework/example/capabilities**", async (route) => {
        await route.fulfill({
            status: 200,
            contentType: "application/json",
            body: JSON.stringify(capabilityPayload),
        });
    });

    await page.route("**/framework/example/audits**", async (route) => {
        await route.fulfill({
            status: 200,
            contentType: "application/json",
            body: JSON.stringify(auditPayload),
        });
    });

    await page.route("**/framework/example/telemetry**", async (route) => {
        await route.fulfill({
            status: 200,
            contentType: "application/json",
            body: JSON.stringify(telemetryPayload),
        });
    });
});

test("business app template renders framework shell and mocked capability flow", async ({page}) => {
    await page.goto("/");

    await expect(page).toHaveTitle("框架能力 | Soar Business App Template");
    await expect(page.getByText("Framework Blueprint")).toBeVisible();
    await expect(page.getByRole("heading", {name: "Business App Template"})).toBeVisible();
    await expect(page.locator(".tabs")).toBeVisible();
    await expect(page.getByRole("cell", {name: "soar-starter-web"})).toBeVisible();
    await expect(page.getByRole("cell", {name: "soar-module-system"})).toBeVisible();
    await expect(page.getByText("1", {exact: true}).first()).toBeVisible();
    await expect(page.getByText("2", {exact: true}).first()).toBeVisible();

    await page.getByLabel("关键字").fill("system");
    await page.getByLabel("类型").selectOption("module");
    await page.getByRole("button", {name: "应用筛选"}).click();

    await expect(page.getByRole("cell", {name: "System Module"})).toBeVisible();
    await expect(page.getByRole("button", {name: "刷新"})).toBeVisible();
});

test("business app template covers audits and guide routes as key page flows", async ({page}) => {
    await page.goto("/");

    await page.getByRole("link", {name: "审计轨迹"}).click();
    await expect(page).toHaveTitle("审计轨迹 | Soar Business App Template");
    await expect(page.getByRole("heading", {name: "HTTP 审计轨迹"})).toBeVisible();
    await expect(page.getByRole("cell", {name: "trace-fast"})).toBeVisible();
    await expect(page.getByRole("cell", {name: "trace-slow"})).toBeVisible();
    await expect(page.getByText("180 ms")).toBeVisible();
    await expect(page.getByText("2", {exact: true}).first()).toBeVisible();
    await expect(page.getByText("1", {exact: true}).first()).toBeVisible();

    await page.getByRole("link", {name: "前端观测"}).click();
    await expect(page).toHaveTitle("前端观测 | Soar Business App Template");
    await expect(page.getByRole("heading", {name: "前端观测事件"})).toBeVisible();
    await expect(page.getByRole("cell", {name: "page_view"})).toBeVisible();
    await expect(page.getByRole("cell", {name: "performance"})).toBeVisible();
    await expect(page.getByText("source=navigation, referrer=https://example.test/")).toBeVisible();
    await expect(page.getByText("metric=navigation.duration, value=118.4, unit=ms")).toBeVisible();

    await page.getByRole("link", {name: "接入说明"}).click();
    await expect(page).toHaveTitle("接入说明 | Soar Business App Template");
    await expect(page.getByRole("heading", {name: "最小接入清单"})).toBeVisible();
    await expect(page.getByText("初始化运行时配置")).toBeVisible();
    await expect(page.getByText("接入框架能力端点")).toBeVisible();
});
