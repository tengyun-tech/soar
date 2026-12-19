package com.soar.report.service.impl;

import com.soar.report.service.IReportAdapter;

import java.util.Arrays;

public abstract class ReportAdapter implements IReportAdapter {
    public abstract String[] getSupports();

    @Override
    public final boolean isSupport(String showType) {
        String[] list = getSupports();
        if (list != null && list.length > 0) {
            if (Arrays.stream(list).anyMatch((item) -> item.equals(showType))) {
                return true;
            }
        }
        return false;
    }
}
