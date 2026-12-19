package com.soar.kernel.common.telemetry;

import jakarta.validation.constraints.NotBlank;

public class SoarFrontendTelemetryPageContext {

    @NotBlank(message = "page.path must not be blank")
    private String path;

    private String href;

    private String title;

    private String routeName;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getHref() {
        return href;
    }

    public void setHref(String href) {
        this.href = href;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }
}
