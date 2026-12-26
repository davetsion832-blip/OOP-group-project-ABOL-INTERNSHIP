package com.abol.storage;

import com.abol.common.PropertiesStorageUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Properties;

/**
 * Persistence class for student profile records backed by data/profiles/students.properties.
 * Delegates common indexed .properties operations to PropertiesStorageUtils.
 */
public class StudentProfileStorage {

    private static final File FILE = new File("data/profiles/students.properties");
    private static final String HEADER = "ABOL Student Profiles";

    public static boolean profileExists(String email) {
        return PropertiesStorageUtils.profileExists(FILE, email);
    }

    public static void saveProfile(String email, Map<String, String> profileData) throws IOException {
        PropertiesStorageUtils.saveProfile(FILE, email, profileData, HEADER);
    }

    public static Properties loadProfile(String email) throws IOException {
        return PropertiesStorageUtils.loadProfile(FILE, email);
    }

    public static Properties loadAllProfiles() throws IOException {
        return PropertiesStorageUtils.load(FILE);
    }
}
