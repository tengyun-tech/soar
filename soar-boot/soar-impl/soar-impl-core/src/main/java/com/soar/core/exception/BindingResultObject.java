package com.soar.core.exception;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Builder
@Data
public class BindingResultObject implements Serializable {
    private String field;
    private String message;

    public BindingResultObject setField(String field) {
        this.field = field;
        return this;
    }

    public BindingResultObject setMessage(String message) {
        this.message = message;
        return this;
    }
}