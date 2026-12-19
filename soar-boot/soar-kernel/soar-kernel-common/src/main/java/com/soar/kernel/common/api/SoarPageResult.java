package com.soar.kernel.common.api;

import java.util.Collections;
import java.util.List;

public class SoarPageResult<T> {
    private final List<T> items;
    private final long total;
    private final int pageNum;
    private final int pageSize;

    public SoarPageResult(List<T> items, long total, int pageNum, int pageSize) {
        this.items = items == null ? List.of() : List.copyOf(items);
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    public List<T> getItems() {
        return Collections.unmodifiableList(items);
    }

    public long getTotal() {
        return total;
    }

    public int getPageNum() {
        return pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }
}
