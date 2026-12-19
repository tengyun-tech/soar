package com.soar.system.consts;

public final class SystemSensitiveMasking {
    private SystemSensitiveMasking() {
    }

    public static String maskPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return "";
        }
        if (phoneNumber.length() < 7) {
            return phoneNumber;
        }
        return phoneNumber.substring(0, 3) + "****" + phoneNumber.substring(phoneNumber.length() - 4);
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
}
