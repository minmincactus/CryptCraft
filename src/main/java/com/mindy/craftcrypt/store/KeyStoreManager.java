package com.mindy.craftcrypt.store;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.UUID;

public class KeyStoreManager {

    private final Path keyDir;

    public KeyStoreManager(Path dataFolder) {
        this.keyDir = dataFolder.resolve("keys");
        try {
            Files.createDirectories(keyDir);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean hasKeyPair(UUID uuid) {
        return Files.exists(publicKeyPath(uuid)) && Files.exists(privateKeyPath(uuid));
    }

    public void saveKeyPair(UUID uuid, KeyPair keyPair) throws Exception {
        Files.writeString(publicKeyPath(uuid),
                Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()));
        Files.writeString(privateKeyPath(uuid),
                Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()));
    }

    public PublicKey loadPublicKey(UUID uuid) throws Exception {
        String base64 = Files.readString(publicKeyPath(uuid)).trim();
        byte[] bytes = Base64.getDecoder().decode(base64);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(bytes);
        return KeyFactory.getInstance("RSA").generatePublic(spec);
    }

    public PrivateKey loadPrivateKey(UUID uuid) throws Exception {
        String base64 = Files.readString(privateKeyPath(uuid)).trim();
        byte[] bytes = Base64.getDecoder().decode(base64);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(bytes);
        return KeyFactory.getInstance("RSA").generatePrivate(spec);
    }

    public String getPublicKeyBase64(UUID uuid) throws Exception {
        return Files.readString(publicKeyPath(uuid)).trim();
    }

    private Path publicKeyPath(UUID uuid) {
        return keyDir.resolve(uuid + ".pub");
    }

    private Path privateKeyPath(UUID uuid) {
        return keyDir.resolve(uuid + ".key");
    }
}