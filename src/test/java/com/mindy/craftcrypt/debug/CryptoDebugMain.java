package com.mindy.craftcrypt.debug;

import com.mindy.craftcrypt.crypto.CryptoUtils;
import com.mindy.craftcrypt.model.StoredMessage;

import java.security.KeyPair;

public class CryptoDebugMain {
    public static void main(String[] args) throws Exception {
        KeyPair recipientKeys = CryptoUtils.generateRSAKeyPair();

        String originalMessage = "meet me at the base with diamonds";

        StoredMessage encrypted = CryptoUtils.encryptMessage(
                "Mindy",
                "Bob",
                originalMessage,
                recipientKeys.getPublic()
        );

        String decrypted = CryptoUtils.decryptMessage(
                encrypted,
                recipientKeys.getPrivate()
        );

        System.out.println("Original message:");
        System.out.println(originalMessage);
        System.out.println();

        System.out.println("Ciphertext:");
        System.out.println(encrypted.getCiphertext());
        System.out.println();

        System.out.println("Wrapped AES key:");
        System.out.println(encrypted.getWrappedKey());
        System.out.println();

        System.out.println("IV:");
        System.out.println(encrypted.getIv());
        System.out.println();

        System.out.println("Decrypted message:");
        System.out.println(decrypted);
    }
}