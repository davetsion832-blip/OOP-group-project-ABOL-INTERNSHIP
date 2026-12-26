package com.abol.common;

import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/**
 * Shared validation rules and input filters used across auth, profile, and internship forms.
 */
public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("[\\p{L}][\\p{L} '\\-]*");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("\\+?[0-9]{7,15}");
    private static final Pattern WEBSITE_PATTERN =
            Pattern.compile("^(https?://)?([A-Za-z0-9\\-]+\\.)+[A-Za-z]{2,}(:[0-9]{1,5})?(/.*)?$");
    private static final Pattern YEAR_PATTERN =
            Pattern.compile("\\d{4}");
    private static final Pattern DIGITS_ONLY =
            Pattern.compile("\\d*");
    private static final Pattern HAS_UPPER =
            Pattern.compile(".*[A-Z].*");
    private static final Pattern HAS_LOWER =
            Pattern.compile(".*[a-z].*");
    private static final Pattern HAS_DIGIT =
            Pattern.compile(".*[0-9].*");

    public static final int MIN_PASSWORD_LENGTH = 8;

    private ValidationUtils() {
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidWebsite(String website) {
        if (website == null || website.isBlank()) {
            return true;
        }
        return WEBSITE_PATTERN.matcher(website.trim()).matches();
    }

    public static boolean isValidYear(String year) {
        return year != null && YEAR_PATTERN.matcher(year.trim()).matches();
    }

    /**
     * Returns an error message when the password fails strength rules, or null when valid.
     */
    public static String validatePasswordStrength(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.";
        }
        if (!HAS_UPPER.matcher(password).matches()) {
            return "Password must contain at least one uppercase letter.";
        }
        if (!HAS_LOWER.matcher(password).matches()) {
            return "Password must contain at least one lowercase letter.";
        }
        if (!HAS_DIGIT.matcher(password).matches()) {
            return "Password must contain at least one number.";
        }
        return null;
    }

    /**
     * Restricts a TextField to accept digits only.
     */
    public static void applyDigitsOnlyFilter(TextField field) {
        if (field == null) {
            return;
        }
        UnaryOperator<TextFormatter.Change> filter = change ->
                DIGITS_ONLY.matcher(change.getControlNewText()).matches() ? change : null;
        field.setTextFormatter(new TextFormatter<>(filter));
    }

    /**
     * Validates an optional four-digit year. Returns null when blank or valid.
     */
    public static String validateOptionalYear(String year, String fieldLabel) {
        String clean = year == null ? "" : year.trim();
        if (clean.isEmpty()) {
            return null;
        }
        if (!isValidYear(clean)) {
            return "Please enter a valid four-digit " + fieldLabel + ".";
        }
        return null;
    }

    /**
     * Validates an optional phone number. Returns null when blank or valid.
     */
    public static String validateOptionalPhone(String phone) {
        String clean = phone == null ? "" : phone.trim();
        if (clean.isEmpty()) {
            return null;
        }
        if (!isValidPhone(clean)) {
            return "Please enter a valid phone number using 7 to 15 digits. You may include a leading +.";
        }
        return null;
    }

    /**
     * Validates an optional website or profile URL. Returns null when blank or valid.
     */
    public static String validateOptionalWebsite(String url, String fieldLabel) {
        String clean = url == null ? "" : url.trim();
        if (clean.isEmpty()) {
            return null;
        }
        if (!isValidWebsite(clean)) {
            return "Please enter a valid " + fieldLabel + " address.";
        }
        return null;
    }

    /**
     * Validates optional weekly hours between 1 and 168. Returns null when blank or valid.
     */
    public static String validateHoursPerWeek(String hoursText) {
        String clean = hoursText == null ? "" : hoursText.trim();
        if (clean.isEmpty()) {
            return null;
        }
        try {
            int hours = Integer.parseInt(clean);
            if (hours < 1 || hours > 168) {
                return "Hours per week must be between 1 and 168.";
            }
            return null;
        } catch (NumberFormatException exception) {
            return "Please enter a valid number for hours per week.";
        }
    }

    /**
     * Validates optional internship positions count (> 0). Returns null when blank or valid.
     */
    public static String validatePositions(String positionsText) {
        String clean = positionsText == null ? "" : positionsText.trim();
        if (clean.isEmpty()) {
            return null;
        }
        try {
            int count = Integer.parseInt(clean);
            if (count <= 0) {
                return "The number of internship positions must be greater than zero.";
            }
            return null;
        } catch (NumberFormatException exception) {
            return "Please enter a valid number of internship positions.";
        }
    }
}
