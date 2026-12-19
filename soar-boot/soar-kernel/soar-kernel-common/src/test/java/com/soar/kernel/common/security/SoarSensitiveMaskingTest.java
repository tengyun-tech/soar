package com.soar.kernel.common.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoarSensitiveMaskingTest {
    @Test
    void masksGenericMiddleSections() {
        assertEquals("fr*****rk", SoarSensitiveMasking.maskMiddle("framework", 2, 2));
        assertEquals("ab", SoarSensitiveMasking.maskMiddle("ab", 2, 2));
        assertEquals("", SoarSensitiveMasking.maskMiddle("", 2, 2));
    }

    @Test
    void masksPhoneAndEmail() {
        assertEquals("138****5678", SoarSensitiveMasking.maskPhoneNumber("13812345678"));
        assertEquals("12345", SoarSensitiveMasking.maskPhoneNumber("12345"));
        assertEquals("c***r@example.com", SoarSensitiveMasking.maskEmailAddress("coder@example.com"));
        assertEquals("a*@example.com", SoarSensitiveMasking.maskEmailAddress("ab@example.com"));
    }

    @Test
    void masksIdCardNumbers() {
        assertEquals("1101**********34", SoarSensitiveMasking.maskIdCardNumber("110101199901011234"));
        assertEquals("1101********23", SoarSensitiveMasking.maskIdCardNumber("110101990101123"));
        assertEquals("", SoarSensitiveMasking.maskIdCardNumber("short"));
    }
}
