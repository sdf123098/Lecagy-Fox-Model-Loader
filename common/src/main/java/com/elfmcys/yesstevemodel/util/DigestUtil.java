package com.elfmcys.yesstevemodel.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class DigestUtil {
    private static final char[] HEX_CHARS = "0123456789abcdef".toCharArray();

    private static final ThreadLocal<MessageDigest> MD5_TL = ThreadLocal.withInitial(() -> {
        try {
            return MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    });

    private static final ThreadLocal<MessageDigest> SHA256_TL = ThreadLocal.withInitial(() -> {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    });

    public static MessageDigest md5Digest() {
        MessageDigest md = MD5_TL.get();
        md.reset();
        return md;
    }

    public static MessageDigest sha256Digest() {
        MessageDigest md = SHA256_TL.get();
        md.reset();
        return md;
    }

    public static byte[] md5(byte[] input) {
        MessageDigest md = MD5_TL.get();
        md.reset();
        return md.digest(input);
    }

    public static byte[] sha256(byte[] input) {
        MessageDigest md = SHA256_TL.get();
        md.reset();
        return md.digest(input);
    }

    public static String md5Hex(byte[] input) {
        return bytesToHex(md5(input));
    }

    public static String sha256Hex(byte[] input) {
        return bytesToHex(sha256(input));
    }

    private static String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_CHARS[v >>> 4];
            hexChars[i * 2 + 1] = HEX_CHARS[v & 0x0F];
        }
        return new String(hexChars);
    }
}
