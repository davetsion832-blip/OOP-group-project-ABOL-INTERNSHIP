package com.abol.common;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Shared flat-file .properties storage utilities used by profile, internship, and application stores.
 */
public final class PropertiesStorageUtils {

    private PropertiesStorageUtils() {
    }

    /**
     * Loads a .properties file, returning an empty Properties object if it does not exist yet.
     */
    public static Properties load(File file) throws IOException {
        Properties properties = new Properties();
        if (file == null || !file.exists()) {
            return properties;
        }
        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
        }
        return properties;
    }

    /**
     * Saves a .properties file, creating parent directories if necessary.
     */
    public static void save(File file, Properties properties, String comment) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Unable to create storage directory: " + parent.getAbsolutePath());
        }
        try (FileOutputStream output = new FileOutputStream(file)) {
            properties.store(output, comment);
        }
    }

    /**
     * Returns a non-null string value for Properties storage.
     */
    public static String value(String raw) {
        return raw == null ? "" : raw;
    }

    /**
     * Converts a LocalDate to its ISO-8601 string or empty string when null.
     */
    public static String dateValue(LocalDate date) {
        return date == null ? "" : date.toString();
    }

    /**
     * Parses an ISO-8601 date string safely, returning null when blank or invalid.
     */
    public static LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (RuntimeException exception) {
            return null;
        }
    }

    /**
     * Checks whether a profile keyed by email exists in the given indexed .properties file.
     */
    public static boolean profileExists(File file, String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        try {
            Properties properties = load(file);
            return findProfileIndex(properties, email) > 0;
        } catch (IOException | NumberFormatException exception) {
            return false;
        }
    }

    /**
     * Loads a single email-keyed profile from an indexed .properties file.
     */
    public static Properties loadProfile(File file, String email) throws IOException {
        Properties result = new Properties();
        if (email == null || email.isBlank()) {
            return result;
        }
        Properties all = load(file);
        int index = findProfileIndex(all, email);
        if (index < 0) {
            return result;
        }
        String prefix = "profile." + index + ".";
        for (String key : all.stringPropertyNames()) {
            if (key.startsWith(prefix)) {
                result.setProperty(key.substring(prefix.length()), all.getProperty(key, ""));
            }
        }
        return result;
    }

    /**
     * Inserts or updates an email-keyed profile inside an indexed .properties file.
     */
    public static void saveProfile(
            File file,
            String email,
            Map<String, String> profileData,
            String comment
    ) throws IOException {
        if (email == null || email.isBlank()) {
            throw new IOException("Email cannot be empty.");
        }
        if (profileData == null) {
            throw new IOException("Profile data cannot be empty.");
        }

        Properties all = load(file);
        int count = Integer.parseInt(all.getProperty("profile.count", "0"));
        int index = findProfileIndex(all, email);
        if (index < 0) {
            index = count + 1;
            all.setProperty("profile.count", String.valueOf(index));
        }

        String prefix = "profile." + index + ".";
        List<String> oldKeys = new ArrayList<>();
        for (String key : all.stringPropertyNames()) {
            if (key.startsWith(prefix)) {
                oldKeys.add(key);
            }
        }
        for (String key : oldKeys) {
            all.remove(key);
        }

        all.setProperty(prefix + "email", email.trim());
        for (Map.Entry<String, String> entry : profileData.entrySet()) {
            all.setProperty(prefix + entry.getKey(), value(entry.getValue()));
        }
        save(file, all, comment);
    }

    private static int findProfileIndex(Properties properties, String email) {
        int count = Integer.parseInt(properties.getProperty("profile.count", "0"));
        String needle = email.trim();
        for (int i = 1; i <= count; i++) {
            String savedEmail = properties.getProperty("profile." + i + ".email", "");
            if (savedEmail.equalsIgnoreCase(needle)) {
                return i;
            }
        }
        return -1;
    }
}
