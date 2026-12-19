package com.soar.kernel.common.security;

public final class SoarSensitiveMasking {
    private SoarSensitiveMasking() {
    }

    public static String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return "";
        }
        if (phoneNumber.length() < 7) {
            return phoneNumber;
        }
        return maskMiddle(phoneNumber, 3, 4);
    }

    public static String maskEmailAddress(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            return email == null ? "" : email;
        }

        String[] parts = email.split("@", 2);
        String localPart = parts[0];
        String domain = parts[1];
        if (localPart.isEmpty() || domain.isEmpty()) {
            return email;
        }
        if (localPart.length() <= 2) {
            return localPart.charAt(0) + "*@" + domain;
        }
        return localPart.charAt(0)
                + "*".repeat(localPart.length() - 2)
                + localPart.charAt(localPart.length() - 1)
                + "@"
                + domain;
    }

    public static String maskIdCardNumber(String idCardNumber) {
        if (idCardNumber == null || idCardNumber.isBlank()) {
            return "";
        }
        if (idCardNumber.length() == 18) {
            return idCardNumber.substring(0, 4) + "**********" + idCardNumber.substring(16, 18);
        }
        if (idCardNumber.length() == 15) {
            return idCardNumber.substring(0, 4) + "********" + idCardNumber.substring(13, 15);
        }
        return "";
    }

    public static String maskMiddle(String value, int visiblePrefix, int visibleSuffix) {
        if (value == null || value.isBlank()) {
            return "";
        }
        int safePrefix = Math.max(0, visiblePrefix);
        int safeSuffix = Math.max(0, visibleSuffix);
        if (value.length() <= safePrefix + safeSuffix) {
            return value;
        }

        int hiddenLength = value.length() - safePrefix - safeSuffix;
        return value.substring(0, safePrefix) + "*".repeat(hiddenLength) + value.substring(value.length() - safeSuffix);
    }
}
