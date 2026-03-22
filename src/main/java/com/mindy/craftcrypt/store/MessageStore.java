package com.mindy.craftcrypt.store;

import com.mindy.craftcrypt.model.StoredMessage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MessageStore {

    private final Path messageDir;

    public MessageStore(Path dataFolder) {
        this.messageDir = dataFolder.resolve("messages");
        try {
            Files.createDirectories(messageDir);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String saveMessage(UUID recipientId, StoredMessage message) throws Exception {
        Path inboxDir = inboxDir(recipientId);
        Files.createDirectories(inboxDir);

        Path file = inboxDir.resolve(message.getId() + ".txt");
        Files.writeString(file, message.serialize());
        return message.getId();
    }

    public List<String> listMessageIds(UUID recipientId) {
        List<String> ids = new ArrayList<>();
        Path inboxDir = inboxDir(recipientId);

        if (!Files.exists(inboxDir)) {
            return ids;
        }

        try (var stream = Files.list(inboxDir)) {
            stream.filter(Files::isRegularFile).forEach(path -> {
                String name = path.getFileName().toString();
                if (name.endsWith(".txt")) {
                    ids.add(name.substring(0, name.length() - 4));
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return ids;
    }

    public StoredMessage loadMessage(UUID recipientId, String messageId) throws Exception {
        Path file = inboxDir(recipientId).resolve(messageId + ".txt");
        if (!Files.exists(file)) {
            return null;
        }
        return StoredMessage.deserialize(Files.readString(file));
    }

    private Path inboxDir(UUID recipientId) {
        return messageDir.resolve(recipientId.toString());
    }
}