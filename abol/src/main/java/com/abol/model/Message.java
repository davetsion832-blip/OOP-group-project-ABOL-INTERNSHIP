package com.abol.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a direct message between a student and an organization.
 */
public class Message {

    private final String messageId;
    private final String senderEmail;
    private final String senderName;
    private final String receiverEmail;
    private final String receiverName;
    private final String subject;
    private final String body;
    private final LocalDateTime sentAt;
    private boolean read;

    public Message(
            String messageId,
            String senderEmail,
            String senderName,
            String receiverEmail,
            String receiverName,
            String subject,
            String body,
            LocalDateTime sentAt,
            boolean read
    ) {
        this.messageId = messageId;
        this.senderEmail = senderEmail;
        this.senderName = senderName;
        this.receiverEmail = receiverEmail;
        this.receiverName = receiverName;
        this.subject = subject == null ? "" : subject;
        this.body = body == null ? "" : body;
        this.sentAt = sentAt == null ? LocalDateTime.now() : sentAt;
        this.read = read;
    }

    public String getMessageId() {
        return messageId;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
