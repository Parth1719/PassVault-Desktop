package com.passwordmanager.util;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;
import java.security.spec.*;
import java.util.Base64;

/**
 * CryptoUtil - Handles AES-256 encryption/decryption and SHA-256 hashing.
 *
 * Concepts demonstrated:
 *  - AES encryption (CBC mode with PKCS5 padding)
 *  - PBKDF2 key derivation from a master password
 *  - SHA-256 hashing for master password verification
 *  - Base64 encoding for safe string storage
 */
public class CryptoUtil {

    private static final String AES_ALGO       = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGO       = "PBKDF2WithHmacSHA256";
    private static final String HASH_ALGO      = "SHA-256";
    private static final int    KEY_LENGTH     = 256;        // bits
    private static final int    ITERATIONS     = 65536;
    private static final byte[] FIXED_SALT     = "PM_SALT_2024_SECURE".getBytes();

    // ── Master password hashing ──────────────────────────────────────────────

    /** Returns a Base64-encoded SHA-256 hash of the given password. */
    public static String hashMasterPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance(HASH_ALGO);
            byte[] hash = md.digest((password + "MASTER_SALT").getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /** Returns true if the password matches the stored hash. */
    public static boolean verifyMasterPassword(String password, String storedHash) {
        return hashMasterPassword(password).equals(storedHash);
    }

    // ── AES key derivation ───────────────────────────────────────────────────

    /** Derives a 256-bit AES key from the master password using PBKDF2. */
    public static SecretKey deriveKey(String masterPassword) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_ALGO);
            KeySpec spec = new PBEKeySpec(
                masterPassword.toCharArray(), FIXED_SALT, ITERATIONS, KEY_LENGTH
            );
            SecretKey tmp = factory.generateSecret(spec);
            return new SecretKeySpec(tmp.getEncoded(), "AES");
        } catch (Exception e) {
            throw new RuntimeException("Key derivation failed", e);
        }
    }

    // ── Encryption / Decryption ──────────────────────────────────────────────

    /**
     * Encrypts plaintext with AES-256-CBC.
     * Returns "Base64(IV):Base64(ciphertext)".
     */
    public static String encrypt(String plaintext, SecretKey key) {
        try {
            Cipher cipher = Cipher.getInstance(AES_ALGO);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] iv         = cipher.getIV();
            byte[] ciphertext = cipher.doFinal(plaintext.getBytes());
            return Base64.getEncoder().encodeToString(iv)
                + ":" + Base64.getEncoder().encodeToString(ciphertext);
        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    /**
     * Decrypts a value produced by {@link #encrypt}.
     */
    public static String decrypt(String encryptedValue, SecretKey key) {
        try {
            String[] parts     = encryptedValue.split(":");
            byte[]   iv        = Base64.getDecoder().decode(parts[0]);
            byte[]   ciphertext = Base64.getDecoder().decode(parts[1]);
            Cipher   cipher    = Cipher.getInstance(AES_ALGO);
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
            return new String(cipher.doFinal(ciphertext));
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed", e);
        }
    }

    /** Generates a secure random password of the given length. */
    public static String generatePassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        SecureRandom rng = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(rng.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
