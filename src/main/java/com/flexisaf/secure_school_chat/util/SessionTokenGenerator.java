package com.flexisaf.secure_school_chat.util;

import java.math.BigInteger;
import java.security.SecureRandom;

public final class SessionTokenGenerator {
    private static final SecureRandom secureRandom = new SecureRandom();

    public static String generateToken() {
        // 130 bits provides a strong security margin (>= 128 bits recommended).
        // Base-32 encoding gives a compact string.
        return new BigInteger(130, secureRandom).toString(32);
    }
}