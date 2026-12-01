package com.smartparking.model;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validates Indian vehicle registration numbers (R1).
 * Format after normalisation: 2 letters, 2 digits, 1-3 letters, 4 digits. e.g. KA01AB1234
 */
public final class RegistrationValidator {

    private static final Pattern FORMAT = Pattern.compile("^[A-Z]{2}[0-9]{2}[A-Z]{1,3}[0-9]{4}$");

    private RegistrationValidator() {
    }

    /** Removes spaces and hyphens and upper-cases, so "ka 01-ab 1234" becomes "KA01AB1234". */
    public static String normalize(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Registration number is required");
        }
        return raw.trim().replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }

    public static boolean isValid(String raw) {
        if (raw == null || raw.isBlank()) {
            return false;
        }
        return FORMAT.matcher(normalize(raw)).matches();
    }
}
