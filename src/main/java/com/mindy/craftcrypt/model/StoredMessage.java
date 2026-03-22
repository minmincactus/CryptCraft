package com.mindy.craftcrypt.model;

public class StoredMessage {
    private final String id;
    private final String sender;
    private final String recipient;
    private final String wrappedKey;
    private final String iv;
    private final String ciphertext;

    public StoredMessage(String id, String sender, String recipient, String wrappedKey, String iv, String ciphertext) {
        this.id = id;
        this.sender = sender;
        this.recipient = recipient;
        this.wrappedKey = wrappedKey;
        this.iv = iv;
        this.ciphertext = ciphertext;
    }

    public String getId() {
        return id;
    }

    public String getSender() {
        return sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getWrappedKey() {
        return wrappedKey;
    }

    public String getIv() {
        return iv;
    }

    public String getCiphertext() {
        return ciphertext;
    }

    public String serialize() {
        return String.join("\n", id, sender, recipient, wrappedKey, iv, ciphertext);
    }

    public static StoredMessage deserialize(String raw) {
        String[] parts = raw.split("\n", 6);
        if (parts.length < 6) {
            throw new IllegalArgumentException("Invalid stored message format");
        }
        return new StoredMessage(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
    }
}