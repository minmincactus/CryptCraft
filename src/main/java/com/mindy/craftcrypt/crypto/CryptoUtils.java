package com.mindy.craftcrypt.crypto;

import com.mindy.craftcrypt.model.StoredMessage;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

public class CryptoUtils {

    private static final int RSA_KEY_SIZE = 2048;
    private static final int AES_KEY_SIZE = 128;
    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_IV_LENGTH = 12;

    public static KeyPair generateRSAKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(RSA_KEY_SIZE);
        return generator.generateKeyPair();
    }

    public static StoredMessage encryptMessage(
            String sender,
            String recipient,
            String plaintext,
            PublicKey recipientPublicKey
    ) throws Exception {
        SecretKey aesKey = generateAESKey();

        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        String fullMessage = sender + ": " + plaintext;
        byte[] ciphertext = encryptAESGCM(fullMessage.getBytes(StandardCharsets.UTF_8), aesKey, iv);
        byte[] wrappedKey = wrapAESKey(aesKey, recipientPublicKey);

        return new StoredMessage(
                UUID.randomUUID().toString(),
                sender,
                recipient,
                Base64.getEncoder().encodeToString(wrappedKey),
                Base64.getEncoder().encodeToString(iv),
                Base64.getEncoder().encodeToString(ciphertext)
        );
    }

    public static String decryptMessage(StoredMessage message, PrivateKey recipientPrivateKey) throws Exception {
        byte[] wrappedKey = Base64.getDecoder().decode(message.getWrappedKey());
        byte[] iv = Base64.getDecoder().decode(message.getIv());
        byte[] ciphertext = Base64.getDecoder().decode(message.getCiphertext());

        SecretKey aesKey = unwrapAESKey(wrappedKey, recipientPrivateKey);
        byte[] plaintext = decryptAESGCM(ciphertext, aesKey, iv);

        return new String(plaintext, StandardCharsets.UTF_8);
    }

    private static SecretKey generateAESKey() throws Exception {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(AES_KEY_SIZE);
        return generator.generateKey();
    }

    private static byte[] encryptAESGCM(byte[] plaintext, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        return cipher.doFinal(plaintext);
    }

    private static byte[] decryptAESGCM(byte[] ciphertext, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        return cipher.doFinal(ciphertext);
    }

    private static byte[] wrapAESKey(SecretKey key, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.WRAP_MODE, publicKey);
        return cipher.wrap(key);
    }

    private static SecretKey unwrapAESKey(byte[] wrappedKey, PrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.UNWRAP_MODE, privateKey);
        return (SecretKey) cipher.unwrap(wrappedKey, "AES", Cipher.SECRET_KEY);
    }
}