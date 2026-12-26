package com.abol.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a user notification for applications, messages, reviews, or status changes.
 */
public class Notification {

    private final String notificationId;
    private final String recipientEmail;
    private final String category;
    private final String title;
    private final String message;
    private final LocalDateTime createdAt;
    private boolean read;

    public Notification(
            String notificationId,
            String recipientEmail,
            String category,
            String title,
            String message,
            LocalDateTime createdAt,
            boolean read
    ) {
        this.notificationId = notificationId;
        this.recipientEmail = recipientEmail;
        this.category = category == null || category.isBlank() ? "SYSTEM" : category.trim().toUpperCase();
        this.title = title == null ? "" : title;
        this.message = message == null ? "" : message;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        this.read = read;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
