package com.soar.report.exception;

public class ReportNotFoundException extends Exception{
    public ReportNotFoundException(String msg) {
        super(msg);
    }
    public ReportNotFoundException(String msg, Exception e) {
        super(msg, e);
    }
}
