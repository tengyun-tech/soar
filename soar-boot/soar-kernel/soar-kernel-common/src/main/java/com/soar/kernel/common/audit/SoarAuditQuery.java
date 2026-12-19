package com.soar.kernel.common.audit;

import com.soar.kernel.common.api.SoarPageQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public class SoarAuditQuery extends SoarPageQuery {

    @Pattern(
            regexp = "^(occurredAt|status|durationMs|path|method)$",
            message = "sortBy must be one of: occurredAt, status, durationMs, path, method"
    )
    private String sortBy = "occurredAt";

    @Pattern(
            regexp = "^(GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS)?$",
            message = "method must be a valid HTTP method"
    )
    private String method;

    @Min(100)
    @Max(599)
    private Integer status;

    public SoarAuditQuery() {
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

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
