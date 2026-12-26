package com.abol.storage;

import com.abol.common.PropertiesStorageUtils;
import com.abol.model.Notification;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

/**
 * Flat-file .properties storage for in-app notifications.
 */
public final class NotificationStorage {

    private static final String FILE_PATH = "data/notifications/notifications.properties";
    private static final String COUNT_KEY = "notification.count";
    private static final String PREFIX = "notification.";

    private NotificationStorage() {
    }

    public static String generateNotificationId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Convenience helper that creates and persists a notification without disrupting caller flows on I/O failure.
     */
    public static void create(String recipientEmail, String category, String title, String message) {
        if (recipientEmail == null || recipientEmail.isBlank()) {
            return;
        }
        try {
            Notification notification = new Notification(
                    generateNotificationId(),
                    recipientEmail.trim(),
                    category,
                    title,
                    message,
                    LocalDateTime.now(),
                    false
            );
            saveNotification(notification);
        } catch (IOException ignored) {
            // Notification delivery should not block primary user actions.
        }
    }

    public static void saveNotification(Notification notification) throws IOException {
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        int index = findIndex(properties, count, notification.getNotificationId());

        if (index < 0) {
            index = count + 1;
            properties.setProperty(COUNT_KEY, String.valueOf(index));
        }

        String p = PREFIX + index + ".";
        properties.setProperty(p + "id", PropertiesStorageUtils.value(notification.getNotificationId()));
        properties.setProperty(p + "recipientEmail", PropertiesStorageUtils.value(notification.getRecipientEmail()));
        properties.setProperty(p + "category", PropertiesStorageUtils.value(notification.getCategory()));
        properties.setProperty(p + "title", PropertiesStorageUtils.value(notification.getTitle()));
        properties.setProperty(p + "message", PropertiesStorageUtils.value(notification.getMessage()));
        properties.setProperty(p + "createdAt", notification.getCreatedAt().toString());
        properties.setProperty(p + "read", String.valueOf(notification.isRead()));

        PropertiesStorageUtils.save(file, properties, "ABOL Notifications");
    }

    public static List<Notification> loadNotificationsForUser(String recipientEmail) throws IOException {
        List<Notification> result = new ArrayList<>();
        if (recipientEmail == null || recipientEmail.isBlank()) {
            return result;
        }
        Properties properties = PropertiesStorageUtils.load(new File(FILE_PATH));
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        String needle = recipientEmail.trim();

        for (int i = 1; i <= count; i++) {
            String p = PREFIX + i + ".";
            String id = properties.getProperty(p + "id");
            String email = properties.getProperty(p + "recipientEmail", "");
            if (id == null || id.isBlank() || !email.equalsIgnoreCase(needle)) {
                continue;
            }
            result.add(new Notification(
                    id,
                    email,
                    properties.getProperty(p + "category", "SYSTEM"),
                    properties.getProperty(p + "title", ""),
                    properties.getProperty(p + "message", ""),
                    parseDateTime(properties.getProperty(p + "createdAt")),
                    Boolean.parseBoolean(properties.getProperty(p + "read", "false"))
            ));
        }

        result.sort(Comparator.comparing(Notification::getCreatedAt).reversed());
        return result;
    }

    public static int countUnread(String recipientEmail) {
        if (recipientEmail == null || recipientEmail.isBlank()) {
            return 0;
        }
        try {
            int unread = 0;
            for (Notification notification : loadNotificationsForUser(recipientEmail)) {
                if (!notification.isRead()) {
                    unread++;
                }
            }
            return unread;
        } catch (IOException ignored) {
            return 0;
        }
    }

    public static void markAsRead(String notificationId) throws IOException {
        if (notificationId == null || notificationId.isBlank()) {
            return;
        }
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        int index = findIndex(properties, count, notificationId);
        if (index < 0) {
            return;
        }
        properties.setProperty(PREFIX + index + ".read", "true");
        PropertiesStorageUtils.save(file, properties, "ABOL Notifications");
    }

    public static void markAllRead(String recipientEmail) throws IOException {
        if (recipientEmail == null || recipientEmail.isBlank()) {
            return;
        }
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        boolean changed = false;

        for (int i = 1; i <= count; i++) {
            String p = PREFIX + i + ".";
            if (properties.getProperty(p + "recipientEmail", "").equalsIgnoreCase(recipientEmail.trim())
                    && !Boolean.parseBoolean(properties.getProperty(p + "read", "false"))) {
                properties.setProperty(p + "read", "true");
                changed = true;
            }
        }

        if (changed) {
            PropertiesStorageUtils.save(file, properties, "ABOL Notifications");
        }
    }

    public static void deleteNotification(String notificationId) throws IOException {
        if (notificationId == null || notificationId.isBlank()) {
            return;
        }
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        int index = findIndex(properties, count, notificationId);
        if (index < 0) {
            return;
        }
        removeAndShift(properties, count, index);
        PropertiesStorageUtils.save(file, properties, "ABOL Notifications");
    }

    private static int findIndex(Properties properties, int count, String notificationId) {
        for (int i = 1; i <= count; i++) {
            if (notificationId.equals(properties.getProperty(PREFIX + i + ".id"))) {
                return i;
            }
        }
        return -1;
    }

    private static void removeAndShift(Properties properties, int count, int removedIndex) {
        String removedPrefix = PREFIX + removedIndex + ".";
        for (String key : new ArrayList<>(properties.stringPropertyNames())) {
            if (key.startsWith(removedPrefix)) {
                properties.remove(key);
            }
        }
        for (int i = removedIndex + 1; i <= count; i++) {
            String oldPrefix = PREFIX + i + ".";
            String newPrefix = PREFIX + (i - 1) + ".";
            for (String key : new ArrayList<>(properties.stringPropertyNames())) {
                if (key.startsWith(oldPrefix)) {
                    properties.setProperty(newPrefix + key.substring(oldPrefix.length()), properties.getProperty(key));
                    properties.remove(key);
                }
            }
        }
        properties.setProperty(COUNT_KEY, String.valueOf(count - 1));
    }

    private static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (RuntimeException exception) {
            return LocalDateTime.now();
        }
    }
}
