package com.laundrylink.bl.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/** Stores a salted SHA-256 password digest; raw passwords are never saved. */
public final class PasswordHasher {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int SALT_BYTES = 16;
    private PasswordHasher() { }

    public static PasswordHash hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return new PasswordHash(digest(password, salt), HexFormat.of().formatHex(salt));
    }

    public static boolean matches(String password, String expectedHash, String saltHex) {
        try {
            byte[] salt = HexFormat.of().parseHex(saltHex);
            byte[] expected = HexFormat.of().parseHex(expectedHash);
            byte[] actual = HexFormat.of().parseHex(digest(password, salt));
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static String digest(String password, byte[] salt) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            sha256.update(salt);
            return HexFormat.of().formatHex(sha256.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is not available.", impossible);
        }
    }

    public record PasswordHash(String hash, String salt) { }
}
