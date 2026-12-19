package com.soar.kernel.common.telemetry;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.Map;

public class SoarFrontendTelemetryEvent {

    @NotBlank(message = "kind must not be blank")
    @Pattern(
            regexp = "^(page_view|error|performance)$",
            message = "kind must be one of: page_view, error, performance"
    )
    private String kind;

    @NotBlank(message = "appName must not be blank")
    private String appName;

    @NotBlank(message = "timestamp must not be blank")
    private String timestamp;

    @Valid
    @NotNull(message = "page must not be null")
    private SoarFrontendTelemetryPageContext page;

    @NotNull(message = "payload must not be null")
    @NotEmpty(message = "payload must not be empty")
    private Map<String, Object> payload;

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

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public SoarFrontendTelemetryPageContext getPage() {
        return page;
    }

    public void setPage(SoarFrontendTelemetryPageContext page) {
        this.page = page;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }
}
