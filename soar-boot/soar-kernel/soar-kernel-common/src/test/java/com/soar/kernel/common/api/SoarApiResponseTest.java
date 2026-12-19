package com.soar.kernel.common.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoarApiResponseTest {

    @Test
    void successUsesTypedPayload() {
        SoarApiResponse<String> response = SoarApiResponse.success("ready");

        assertEquals(0, response.getCode());
        assertEquals("success", response.getMsg());
        assertEquals("ready", response.getData());
    }

    @Test
    void errorUsesProvidedErrorCode() {
        SoarApiResponse<String> response = SoarApiResponse.error(
                SoarErrorCode.INVALID_REQUEST,
                "invalid_request",
                "bad input"
        );

        assertEquals(400, response.getCode());
        assertEquals("invalid_request", response.getMsg());
        assertEquals("bad input", response.getData());
    }
}
