package com.mindy.craftcrypt;

import com.mindy.craftcrypt.crypto.CryptoUtils;
import com.mindy.craftcrypt.model.StoredMessage;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CryptoUtilsTest {

    @Test
    void testEncryptAndDecryptMessage() throws Exception {
        KeyPair recipientKeys = CryptoUtils.generateRSAKeyPair();

        String originalMessage = "hello this is a secret minecraft message";

        StoredMessage encrypted = CryptoUtils.encryptMessage(
                "Mindy",
                "Bob",
                originalMessage,
                recipientKeys.getPublic()
        );

        assertNotNull(encrypted);
        assertNotNull(encrypted.getCiphertext());
        assertNotNull(encrypted.getWrappedKey());
        assertNotNull(encrypted.getIv());

        String decrypted = CryptoUtils.decryptMessage(
                encrypted,
                recipientKeys.getPrivate()
        );

        assertEquals("Mindy: " + originalMessage, decrypted);
        assertNotEquals(originalMessage, encrypted.getCiphertext());
    }
}