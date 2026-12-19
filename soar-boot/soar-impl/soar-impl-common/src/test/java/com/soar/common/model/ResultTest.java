package com.soar.common.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ResultTest {

    @Test
    void successUsesZeroAsTheDefaultCode() {
        Result result = Result.success("ok", "payload");

        assertEquals(0, result.getCode());
        assertEquals("ok", result.getMsg());
        assertEquals("payload", result.getData());
    }

    @Test
    void listWrapsRowsAndTotal() {
        Result result = Result.list(List.of("a", "b"));

        assertEquals(0, result.getCode());
        ListData data = assertInstanceOf(ListData.class, result.getData());
        assertEquals(2, data.getTotal());
        assertEquals(List.of("a", "b"), data.getRows());
    }
}
