package com.soar.core.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 演示模式异常
 *
 * @author apple
 * @date 2022/03/23
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DemoModeException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private String msg;

    public DemoModeException() {
    }

    public DemoModeException(String msg) {
        super(msg);
        setMsg(msg);
    }
}
