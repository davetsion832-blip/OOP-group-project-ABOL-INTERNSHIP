package com.abol.storage;

import com.abol.common.PropertiesStorageUtils;
import com.abol.model.MessageRequest;
import com.abol.model.MessageRequestStatus;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;

/**
 * Flat-file .properties storage for direct message requests between users.
 */
public final class MessageRequestStorage {

    private static final String FILE_PATH = "data/messages/message_requests.properties";
    private static final String COUNT_KEY = "request.count";
    private static final String PREFIX = "request.";

    private MessageRequestStorage() {
    }

    public static String generateRequestId() {
        return UUID.randomUUID().toString();
    }

    public static void saveRequest(MessageRequest request) throws IOException {
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        int index = findIndex(properties, count, request.getRequestId());

        if (index < 0) {
            index = count + 1;
            properties.setProperty(COUNT_KEY, String.valueOf(index));
        }

        String p = PREFIX + index + ".";
        properties.setProperty(p + "id", PropertiesStorageUtils.value(request.getRequestId()));
        properties.setProperty(p + "senderEmail", PropertiesStorageUtils.value(request.getSenderEmail()));
        properties.setProperty(p + "senderName", PropertiesStorageUtils.value(request.getSenderName()));
        properties.setProperty(p + "senderRole", PropertiesStorageUtils.value(request.getSenderRole()));
        properties.setProperty(p + "receiverEmail", PropertiesStorageUtils.value(request.getReceiverEmail()));
        properties.setProperty(p + "receiverName", PropertiesStorageUtils.value(request.getReceiverName()));
        properties.setProperty(p + "receiverRole", PropertiesStorageUtils.value(request.getReceiverRole()));
        properties.setProperty(p + "introMessage", PropertiesStorageUtils.value(request.getIntroMessage()));
        properties.setProperty(p + "status", request.getStatus().name());
        properties.setProperty(p + "createdAt", request.getCreatedAt().toString());
        properties.setProperty(
                p + "respondedAt",
                request.getRespondedAt() == null ? "" : request.getRespondedAt().toString()
        );

        PropertiesStorageUtils.save(file, properties, "ABOL Message Requests");
    }

    public static List<MessageRequest> loadRequests() throws IOException {
        Properties properties = PropertiesStorageUtils.load(new File(FILE_PATH));
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        List<MessageRequest> requests = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            String p = PREFIX + i + ".";
            String id = properties.getProperty(p + "id");
            if (id == null || id.isBlank()) {
                continue;
            }
            requests.add(new MessageRequest(
                    id,
                    properties.getProperty(p + "senderEmail", ""),
                    properties.getProperty(p + "senderName", ""),
                    properties.getProperty(p + "senderRole", ""),
                    properties.getProperty(p + "receiverEmail", ""),
                    properties.getProperty(p + "receiverName", ""),
                    properties.getProperty(p + "receiverRole", ""),
                    properties.getProperty(p + "introMessage", ""),
                    parseStatus(properties.getProperty(p + "status")),
                    parseDateTime(properties.getProperty(p + "createdAt")),
                    parseOptionalDateTime(properties.getProperty(p + "respondedAt"))
            ));
        }

        requests.sort(Comparator.comparing(MessageRequest::getCreatedAt).reversed());
        return requests;
    }

    /**
     * Finds the highest-priority request between two emails:
     * ACCEPTED first, then latest PENDING, then latest DECLINED.
     */
    public static MessageRequest findBetween(String emailA, String emailB) {
        if (emailA == null || emailA.isBlank() || emailB == null || emailB.isBlank()) {
            return null;
        }
        try {
            MessageRequest pending = null;
            MessageRequest declined = null;
            for (MessageRequest request : loadRequests()) {
                if (!request.involves(emailA, emailB)) {
                    continue;
                }
                if (request.isAccepted()) {
                    return request;
                }
                if (request.isPending() && pending == null) {
                    pending = request;
                } else if (request.isDeclined() && declined == null) {
                    declined = request;
                }
            }
            return pending != null ? pending : declined;
        } catch (IOException ignored) {
            return null;
        }
    }

    public static boolean isAccepted(String emailA, String emailB) {
        MessageRequest match = findBetween(emailA, emailB);
        return match != null && match.isAccepted();
    }

    public static List<MessageRequest> getPendingIncoming(String userEmail) throws IOException {
        List<MessageRequest> result = new ArrayList<>();
        if (userEmail == null || userEmail.isBlank()) {
            return result;
        }
        for (MessageRequest request : loadRequests()) {
            if (request.isPending() && request.isIncomingFor(userEmail)) {
                result.add(request);
            }
        }
        return result;
    }

    public static List<MessageRequest> getOutgoingFor(String userEmail) throws IOException {
        List<MessageRequest> result = new ArrayList<>();
        if (userEmail == null || userEmail.isBlank()) {
            return result;
        }
        for (MessageRequest request : loadRequests()) {
            if (request.isOutgoingFrom(userEmail)) {
                result.add(request);
            }
        }
        return result;
    }

    public static Set<String> getAcceptedPartnerEmails(String userEmail) {
        Set<String> partners = new LinkedHashSet<>();
        if (userEmail == null || userEmail.isBlank()) {
            return partners;
        }
        try {
            for (MessageRequest request : loadRequests()) {
                if (request.isAccepted()
                        && (request.isIncomingFor(userEmail) || request.isOutgoingFrom(userEmail))) {
                    String other = request.getOtherEmail(userEmail);
                    if (!other.isBlank()) {
                        partners.add(other.toLowerCase(Locale.ROOT));
                    }
                }
            }
        } catch (IOException ignored) {
            // Return whatever was loaded.
        }
        return partners;
    }

    public static int countPendingIncoming(String userEmail) {
        try {
            return getPendingIncoming(userEmail).size();
        } catch (IOException ignored) {
            return 0;
        }
    }

    public static void updateStatus(String requestId, MessageRequestStatus newStatus) throws IOException {
        if (requestId == null || requestId.isBlank() || newStatus == null) {
            return;
        }
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        int index = findIndex(properties, count, requestId);
        if (index < 0) {
            return;
        }
        String p = PREFIX + index + ".";
        properties.setProperty(p + "status", newStatus.name());
        properties.setProperty(
                p + "respondedAt",
                newStatus == MessageRequestStatus.PENDING ? "" : LocalDateTime.now().toString()
        );
        PropertiesStorageUtils.save(file, properties, "ABOL Message Requests");
    }

    private static int findIndex(Properties properties, int count, String requestId) {
        for (int i = 1; i <= count; i++) {
            if (requestId.equals(properties.getProperty(PREFIX + i + ".id"))) {
                return i;
            }
        }
        return -1;
    }

    private static MessageRequestStatus parseStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return MessageRequestStatus.PENDING;
        }
        try {
            return MessageRequestStatus.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return MessageRequestStatus.PENDING;
        }
    }

    private static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (RuntimeException ignored) {
            return LocalDateTime.now();
        }
    }

    private static LocalDateTime parseOptionalDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
