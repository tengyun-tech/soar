package com.soar.kernel.common.telemetry;

import com.soar.kernel.common.api.SoarPageQuery;
import jakarta.validation.constraints.Pattern;

public class SoarFrontendTelemetryQuery extends SoarPageQuery {

    @Pattern(
            regexp = "^(timestamp|kind|appName|path)$",
            message = "sortBy must be one of: timestamp, kind, appName, path"
    )
    private String sortBy = "timestamp";

    @Pattern(
            regexp = "^(page_view|error|performance)?$",
            message = "kind must be one of: page_view, error, performance"
    )
    private String kind;

    private String appName;

    public SoarFrontendTelemetryQuery() {
        setSortOrder("desc");
    }

    @Override
    public String getSortBy() {
        return sortBy;
    }

    @Override
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getKind() {
        return kind;
    }

    public void setKind(String kind) {
        this.kind = kind;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }
}
