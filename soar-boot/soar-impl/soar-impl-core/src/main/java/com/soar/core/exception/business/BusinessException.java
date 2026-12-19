package com.soar.core.exception.business;


import com.soar.core.exception.BaseException;

/**
 * 全局业务异常
 *
 * @author apple
 * @date 2022/03/23
 */
public class BusinessException extends BaseException {
    public BusinessException(String s) {
        super(s);
    }
}
