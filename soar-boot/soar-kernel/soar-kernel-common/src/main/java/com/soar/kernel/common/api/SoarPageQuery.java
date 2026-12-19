package com.soar.kernel.common.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public class SoarPageQuery {
    @Min(1)
    private int pageNum = 1;

    @Min(1)
    @Max(200)
    private int pageSize = 20;

    private String keyword;

    @Pattern(
            regexp = "^[A-Za-z][A-Za-z0-9]*$",
            message = "sortBy must start with a letter and contain only letters or digits"
    )
    private String sortBy = "id";

    @Pattern(regexp = "^(asc|desc)$", message = "sortOrder must be asc or desc")
    private String sortOrder = "asc";

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }
}
