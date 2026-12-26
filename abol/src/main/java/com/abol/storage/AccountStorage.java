package com.abol.storage;


import com.abol.model.Account;
import com.abol.model.Admin;
import com.abol.model.Organization;
import com.abol.model.Student;
// ========================================
// 1. IMPORTS
// ========================================

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import java.util.ArrayList;
import java.util.Properties;

// ========================================
// 2. ACCOUNT STORAGE
// ========================================

public class AccountStorage {

    // Account File Locations.
    private static final File STUDENT_FILE =
            new File("data/accounts/students.properties");

    private static final File ORGANIZATION_FILE =
            new File("data/accounts/organizations.properties");

    private static final File ADMIN_FILE =
            new File("data/accounts/admins.properties");

    // ========================================
    // 3. SAVE A NEW ACCOUNT
    // ========================================

    public static void saveAccount(Account account) throws IOException {

        File file = getAccountFile(account.getRole());

        if (file == null) {
            throw new IOException("Unknown account role.");
        }

        Properties properties = loadProperties(file);

        // Prevent Duplicate Email Addresses.
        if (emailExistsInProperties(properties, account.getEmail())) {
            throw new IOException("This email is already registered.");
        }

        int count = Integer.parseInt(
                properties.getProperty("account.count", "0")
        );

        int newIndex = count + 1;

        String prefix = "account." + newIndex + ".";

        properties.setProperty(prefix + "role", account.getRole());
        properties.setProperty(prefix + "email", account.getEmail());
        properties.setProperty(prefix + "password", account.getPassword());

        if (account instanceof Student student) {

            properties.setProperty(prefix + "firstName", student.getFirstName());
            properties.setProperty(prefix + "lastName", student.getLastName());
            properties.setProperty(prefix + "university", student.getUniversity());
            properties.setProperty(prefix + "fieldOfStudy", student.getFieldOfStudy());
        }

        else if (account instanceof Organization organization) {

            properties.setProperty(prefix + "organizationName", organization.getOrganizationName());
            properties.setProperty(prefix + "firstName", organization.getFirstName());
            properties.setProperty(prefix + "lastName", organization.getLastName());
            properties.setProperty(prefix + "phone", organization.getPhone());
            properties.setProperty(prefix + "website",
                    organization.getWebsite() == null ? "" : organization.getWebsite());
        }

        else if (account instanceof Admin admin) {

            properties.setProperty(prefix + "firstName", admin.getFirstName());
            properties.setProperty(prefix + "lastName", admin.getLastName());
        }

        properties.setProperty("account.count", String.valueOf(newIndex));

        saveProperties(file, properties);
    }

    // ========================================
    // 4. GET ALL ACCOUNTS
    // ========================================

    public static ArrayList<Account> getAllAccounts() throws IOException {

        ArrayList<Account> accounts = new ArrayList<>();

        accounts.addAll(readAccounts(STUDENT_FILE));
        accounts.addAll(readAccounts(ORGANIZATION_FILE));
        accounts.addAll(readAccounts(ADMIN_FILE));

        return accounts;
    }

    // ========================================
    // 5. READ ACCOUNTS FROM A FILE
    // ========================================

    private static ArrayList<Account> readAccounts(File file) throws IOException {

        ArrayList<Account> accounts = new ArrayList<>();

        Properties properties = loadProperties(file);

        int count = Integer.parseInt(
                properties.getProperty("account.count", "0")
        );

        for (int i = 1; i <= count; i++) {

            String prefix = "account." + i + ".";

            String role = properties.getProperty(prefix + "role", "");
            Account account = AccountFactory.createFromProperties(role, prefix, properties);
            if (account != null) {
                accounts.add(account);
            }
        }

        return accounts;
    }

    // ========================================
    // 6. AUTHENTICATE AN ACCOUNT
    // ========================================

    public static Account authenticate(String email, String password)
            throws IOException {

        for (Account account : getAllAccounts()) {

            if (account.getEmail().equalsIgnoreCase(email)
                    && account.getPassword().equals(password)) {

                return account;
            }
        }

        return null;
    }

    // ========================================
    // 7. CHECK WHETHER AN EMAIL EXISTS
    // ========================================

    public static boolean emailExists(String email) throws IOException {

        for (Account account : getAllAccounts()) {

            if (account.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }

        return false;
    }

    // ========================================
    // 8. CHECK EMAIL IN A PROPERTIES FILE
    // ========================================

    private static boolean emailExistsInProperties(
            Properties properties, String email) {

        int count = Integer.parseInt(
                properties.getProperty("account.count", "0")
        );

        for (int i = 1; i <= count; i++) {

            String savedEmail = properties.getProperty(
                    "account." + i + ".email", ""
            );

            if (savedEmail.equalsIgnoreCase(email)) {
                return true;
            }
        }

        return false;
    }

    // ========================================
    // 9. GET THE CORRECT ACCOUNT FILE
    // ========================================

    private static File getAccountFile(String role) {

        return switch (role) {

            case "STUDENT" -> STUDENT_FILE;
            case "ORGANIZATION" -> ORGANIZATION_FILE;
            case "ADMIN" -> ADMIN_FILE;
            default -> null;
        };
    }

    // ========================================
    // 10. LOAD A PROPERTIES FILE
    // ========================================

    private static Properties loadProperties(File file) throws IOException {

        Properties properties = new Properties();

        if (file.exists()) {

            try (FileInputStream input = new FileInputStream(file)) {
                properties.load(input);
            }
        }

        return properties;
    }

    // ========================================
    // 11. SAVE A PROPERTIES FILE
    // ========================================

    private static void saveProperties(File file, Properties properties)
            throws IOException {

        File parentFolder = file.getParentFile();

        if (parentFolder != null && !parentFolder.exists()) {
            parentFolder.mkdirs();
        }

        try (FileOutputStream output = new FileOutputStream(file)) {
            properties.store(output, "ABOL Account Information");
        }
    }

    // ========================================
    // 12. UPDATE ACCOUNT PASSWORD
    // ========================================

    public static boolean updatePassword(String email, String newPassword)
            throws IOException {

        if (email == null || email.isBlank() || newPassword == null || newPassword.isEmpty()) {
            return false;
        }

        File[] files = { STUDENT_FILE, ORGANIZATION_FILE, ADMIN_FILE };
        for (File file : files) {
            Properties properties = loadProperties(file);
            int count = Integer.parseInt(properties.getProperty("account.count", "0"));
            for (int i = 1; i <= count; i++) {
                String savedEmail = properties.getProperty("account." + i + ".email", "");
                if (savedEmail.equalsIgnoreCase(email.trim())) {
                    properties.setProperty("account." + i + ".password", newPassword);
                    saveProperties(file, properties);
                    return true;
                }
            }
        }
        return false;
    }

    // ========================================
    // 13. DELETE AN ACCOUNT
    // ========================================

    public static boolean deleteAccount(String email) throws IOException {
        if (email == null || email.isBlank()) {
            return false;
        }

        File[] files = { STUDENT_FILE, ORGANIZATION_FILE, ADMIN_FILE };
        for (File file : files) {
            Properties properties = loadProperties(file);
            int count = Integer.parseInt(properties.getProperty("account.count", "0"));
            int foundIndex = -1;
            for (int i = 1; i <= count; i++) {
                String savedEmail = properties.getProperty("account." + i + ".email", "");
                if (savedEmail.equalsIgnoreCase(email.trim())) {
                    foundIndex = i;
                    break;
                }
            }
            if (foundIndex < 0) {
                continue;
            }
            String removedPrefix = "account." + foundIndex + ".";
            for (String key : new ArrayList<>(properties.stringPropertyNames())) {
                if (key.startsWith(removedPrefix)) {
                    properties.remove(key);
                }
            }
            for (int i = foundIndex + 1; i <= count; i++) {
                String oldPrefix = "account." + i + ".";
                String newPrefix = "account." + (i - 1) + ".";
                for (String key : new ArrayList<>(properties.stringPropertyNames())) {
                    if (key.startsWith(oldPrefix)) {
                        properties.setProperty(
                                newPrefix + key.substring(oldPrefix.length()),
                                properties.getProperty(key)
                        );
                        properties.remove(key);
                    }
                }
            }
            properties.setProperty("account.count", String.valueOf(count - 1));
            saveProperties(file, properties);
            return true;
        }
        return false;
    }
}

