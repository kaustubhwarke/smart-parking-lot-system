package com.smartparking.util;

import java.security.SecureRandom;

/**
 * Utility class to generate cryptographically secure hex-string IDs
 * for distributed tracing (traceId: 32 chars, spanId: 16 chars).
 */
public final class IdGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final char[] HEX_CHARS = "0123456789abcdef".toCharArray();

    private IdGenerator() {
    }

    /**
     * Generates a 32-character lowercase hex traceId (128-bit).
     */
    public static String generateTraceId() {
        return generateHex(32);
    }

    /**
     * Generates a 16-character lowercase hex spanId (64-bit).
     */
    public static String generateSpanId() {
        return generateHex(16);
    }

    private static String generateHex(int length) {
        char[] result = new char[length];
        for (int i = 0; i < length; i++) {
            result[i] = HEX_CHARS[SECURE_RANDOM.nextInt(HEX_CHARS.length)];
        }
        return new String(result);
    }
}

