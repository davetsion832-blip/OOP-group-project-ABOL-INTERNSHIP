package com.abol.storage;

import com.abol.common.PropertiesStorageUtils;
import com.abol.model.Message;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

/**
 * Flat-file .properties storage for direct messages between students and organizations.
 */
public final class MessageStorage {

    private static final String FILE_PATH = "data/messages/messages.properties";
    private static final String COUNT_KEY = "message.count";
    private static final String PREFIX = "message.";

    private MessageStorage() {
    }

    public static String generateMessageId() {
        return UUID.randomUUID().toString();
    }

    public static void saveMessage(Message message) throws IOException {
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        int index = findIndex(properties, count, message.getMessageId());

        if (index < 0) {
            index = count + 1;
            properties.setProperty(COUNT_KEY, String.valueOf(index));
        }

        String p = PREFIX + index + ".";
        properties.setProperty(p + "id", PropertiesStorageUtils.value(message.getMessageId()));
        properties.setProperty(p + "senderEmail", PropertiesStorageUtils.value(message.getSenderEmail()));
        properties.setProperty(p + "senderName", PropertiesStorageUtils.value(message.getSenderName()));
        properties.setProperty(p + "receiverEmail", PropertiesStorageUtils.value(message.getReceiverEmail()));
        properties.setProperty(p + "receiverName", PropertiesStorageUtils.value(message.getReceiverName()));
        properties.setProperty(p + "subject", PropertiesStorageUtils.value(message.getSubject()));
        properties.setProperty(p + "body", PropertiesStorageUtils.value(message.getBody()));
        properties.setProperty(p + "sentAt", message.getSentAt().toString());
        properties.setProperty(p + "read", String.valueOf(message.isRead()));

        PropertiesStorageUtils.save(file, properties, "ABOL Messages");
    }

    public static List<Message> loadMessages() throws IOException {
        Properties properties = PropertiesStorageUtils.load(new File(FILE_PATH));
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        List<Message> messages = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            String p = PREFIX + i + ".";
            String id = properties.getProperty(p + "id");
            if (id == null || id.isBlank()) {
                continue;
            }
            messages.add(new Message(
                    id,
                    properties.getProperty(p + "senderEmail", ""),
                    properties.getProperty(p + "senderName", ""),
                    properties.getProperty(p + "receiverEmail", ""),
                    properties.getProperty(p + "receiverName", ""),
                    properties.getProperty(p + "subject", ""),
                    properties.getProperty(p + "body", ""),
                    parseDateTime(properties.getProperty(p + "sentAt")),
                    Boolean.parseBoolean(properties.getProperty(p + "read", "false"))
            ));
        }

        messages.sort(Comparator.comparing(Message::getSentAt));
        return messages;
    }

    public static List<Message> loadMessagesForUser(String userEmail) throws IOException {
        List<Message> result = new ArrayList<>();
        if (userEmail == null || userEmail.isBlank()) {
            return result;
        }
        String needle = userEmail.trim();
        for (Message message : loadMessages()) {
            if (message.getSenderEmail().equalsIgnoreCase(needle)
                    || message.getReceiverEmail().equalsIgnoreCase(needle)) {
                result.add(message);
            }
        }
        return result;
    }

    public static List<Message> loadConversation(String userEmail, String otherEmail) throws IOException {
        List<Message> result = new ArrayList<>();
        if (userEmail == null || otherEmail == null) {
            return result;
        }
        String me = userEmail.trim();
        String other = otherEmail.trim();
        for (Message message : loadMessages()) {
            boolean outgoing = message.getSenderEmail().equalsIgnoreCase(me)
                    && message.getReceiverEmail().equalsIgnoreCase(other);
            boolean incoming = message.getSenderEmail().equalsIgnoreCase(other)
                    && message.getReceiverEmail().equalsIgnoreCase(me);
            if (outgoing || incoming) {
                result.add(message);
            }
        }
        return result;
    }

    /**
     * Returns unique conversation partner emails mapped to their display names, most recent first.
     */
    public static Map<String, String> getConversationPartners(String userEmail) throws IOException {
        Map<String, String> partners = new LinkedHashMap<>();
        if (userEmail == null || userEmail.isBlank()) {
            return partners;
        }
        List<Message> mine = loadMessagesForUser(userEmail);
        String me = userEmail.trim();
        for (int i = mine.size() - 1; i >= 0; i--) {
            Message msg = mine.get(i);
            boolean iSent = msg.getSenderEmail().equalsIgnoreCase(me);
            String otherEmail = (iSent ? msg.getReceiverEmail() : msg.getSenderEmail()).trim();
            String otherName = iSent ? msg.getReceiverName() : msg.getSenderName();
            if (!otherEmail.isEmpty()) {
                partners.putIfAbsent(otherEmail.toLowerCase(), otherName == null || otherName.isBlank() ? otherEmail : otherName);
            }
        }
        return partners;
    }

    public static int countUnread(String userEmail) {
        if (userEmail == null || userEmail.isBlank()) {
            return 0;
        }
        try {
            int unread = 0;
            String me = userEmail.trim();
            for (Message message : loadMessages()) {
                if (message.getReceiverEmail().equalsIgnoreCase(me) && !message.isRead()) {
                    unread++;
                }
            }
            return unread;
        } catch (IOException ignored) {
            return 0;
        }
    }

    public static int countUnreadFrom(String userEmail, String senderEmail) {
        if (userEmail == null || senderEmail == null) {
            return 0;
        }
        try {
            int unread = 0;
            for (Message message : loadMessages()) {
                if (message.getReceiverEmail().equalsIgnoreCase(userEmail.trim())
                        && message.getSenderEmail().equalsIgnoreCase(senderEmail.trim())
                        && !message.isRead()) {
                    unread++;
                }
            }
            return unread;
        } catch (IOException ignored) {
            return 0;
        }
    }

    public static void markConversationRead(String userEmail, String otherEmail) throws IOException {
        if (userEmail == null || otherEmail == null) {
            return;
        }
        File file = new File(FILE_PATH);
        Properties properties = PropertiesStorageUtils.load(file);
        int count = Integer.parseInt(properties.getProperty(COUNT_KEY, "0"));
        boolean changed = false;

        for (int i = 1; i <= count; i++) {
            String p = PREFIX + i + ".";
            String receiver = properties.getProperty(p + "receiverEmail", "");
            String sender = properties.getProperty(p + "senderEmail", "");
            boolean read = Boolean.parseBoolean(properties.getProperty(p + "read", "false"));

            if (!read
                    && receiver.equalsIgnoreCase(userEmail.trim())
                    && sender.equalsIgnoreCase(otherEmail.trim())) {
                properties.setProperty(p + "read", "true");
                changed = true;
            }
        }

        if (changed) {
            PropertiesStorageUtils.save(file, properties, "ABOL Messages");
        }
    }

    private static int findIndex(Properties properties, int count, String messageId) {
        for (int i = 1; i <= count; i++) {
            if (messageId.equals(properties.getProperty(PREFIX + i + ".id"))) {
                return i;
            }
        }
        return -1;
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
