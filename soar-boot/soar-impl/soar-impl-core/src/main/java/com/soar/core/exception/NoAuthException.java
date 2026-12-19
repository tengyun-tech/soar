package com.soar.core.exception;

public class NoAuthException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private String msg;

    public NoAuthException() {
        super();
    }

    public NoAuthException(String msg) {
        super(msg);
    }
}
