package com.abol.storage;

import com.abol.common.PropertiesStorageUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Properties;

/**
 * Persistence class for organization profile records backed by data/profiles/organizations.properties.
 * Delegates common indexed .properties operations to PropertiesStorageUtils.
 */
public class OrganizationProfileStorage {

    private static final File FILE = new File("data/profiles/organizations.properties");
    private static final String HEADER = "ABOL Organization Profiles";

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
