package com.abol.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a request to unlock direct messaging between two users.
 */
public class MessageRequest {

    private final String requestId;
    private final String senderEmail;
    private final String senderName;
    private final String senderRole;
    private final String receiverEmail;
    private final String receiverName;
    private final String receiverRole;
    private final String introMessage;
    private MessageRequestStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime respondedAt;

    public MessageRequest(
            String requestId,
            String senderEmail,
            String senderName,
            String senderRole,
            String receiverEmail,
            String receiverName,
            String receiverRole,
            String introMessage,
            MessageRequestStatus status,
            LocalDateTime createdAt,
            LocalDateTime respondedAt
    ) {
        this.requestId = requestId;
        this.senderEmail = senderEmail == null ? "" : senderEmail.trim();
        this.senderName = senderName == null ? "" : senderName.trim();
        this.senderRole = senderRole == null ? "" : senderRole.trim();
        this.receiverEmail = receiverEmail == null ? "" : receiverEmail.trim();
        this.receiverName = receiverName == null ? "" : receiverName.trim();
        this.receiverRole = receiverRole == null ? "" : receiverRole.trim();
        this.introMessage = introMessage == null ? "" : introMessage.trim();
        this.status = status == null ? MessageRequestStatus.PENDING : status;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        this.respondedAt = respondedAt;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderRole() {
        return senderRole;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getReceiverRole() {
        return receiverRole;
    }

    public String getIntroMessage() {
        return introMessage;
    }

    public MessageRequestStatus getStatus() {
        return status;
    }

    public void setStatus(MessageRequestStatus status) {
        this.status = status == null ? MessageRequestStatus.PENDING : status;
        if (this.status != MessageRequestStatus.PENDING) {
            this.respondedAt = LocalDateTime.now();
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public boolean isPending() {
        return status == MessageRequestStatus.PENDING;
    }

    public boolean isAccepted() {
        return status == MessageRequestStatus.ACCEPTED;
    }

    public boolean isDeclined() {
        return status == MessageRequestStatus.DECLINED;
    }

    public boolean involves(String emailA, String emailB) {
        if (emailA == null || emailB == null) {
            return false;
        }
        String a = emailA.trim();
        String b = emailB.trim();
        return (senderEmail.equalsIgnoreCase(a) && receiverEmail.equalsIgnoreCase(b))
                || (senderEmail.equalsIgnoreCase(b) && receiverEmail.equalsIgnoreCase(a));
    }

    public boolean isIncomingFor(String userEmail) {
        return userEmail != null && receiverEmail.equalsIgnoreCase(userEmail.trim());
    }

    public boolean isOutgoingFrom(String userEmail) {
        return userEmail != null && senderEmail.equalsIgnoreCase(userEmail.trim());
    }

    public String getOtherEmail(String userEmail) {
        if (isOutgoingFrom(userEmail)) {
            return receiverEmail;
        }
        return senderEmail;
    }

    public String getOtherName(String userEmail) {
        if (isOutgoingFrom(userEmail)) {
            return receiverName.isEmpty() ? receiverEmail : receiverName;
        }
        return senderName.isEmpty() ? senderEmail : senderName;
    }

    public String getOtherRole(String userEmail) {
        if (isOutgoingFrom(userEmail)) {
            return receiverRole;
        }
        return senderRole;
    }
}
