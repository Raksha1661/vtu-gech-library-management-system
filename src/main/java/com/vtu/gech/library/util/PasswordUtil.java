package com.vtu.gech.library.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Password hashing and verification utility using SHA-256.
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    /**
     * Computes lowercase SHA-256 hex digest of a plain-text password.
     *
     * @param plainText raw password string
     * @return 64-character hex string
     */
    public static String sha256(String plainText) {
        if (plainText == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encoded.length * 2);
            for (byte b : encoded) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    /**
     * Verifies a plain-text password against a stored SHA-256 hash.
     *
     * @param plainText  entered password
     * @param storedHash stored SHA-256 hash
     * @return true if matched
     */
    public static boolean matches(String plainText, String storedHash) {
        if (plainText == null || storedHash == null) {
            return false;
        }
        return sha256(plainText).equalsIgnoreCase(storedHash.trim());
    }
}
