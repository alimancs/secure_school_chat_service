package com.flexisaf.secure_school_chat.service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class PasswordRecoveryService {
    private record RecoveryToken(String email, Instant expiresAt) {}

    private final PasswordRecoveryProvider provider;
    private final AuthService authService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, RecoveryToken> tokens = new ConcurrentHashMap<>();

    public PasswordRecoveryService(PasswordRecoveryProvider provider, AuthService authService) {
        this.provider = provider;
        this.authService = authService;
    }

    public void request(String email) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        String normalizedEmail = email.toLowerCase();
        tokens.put(token, new RecoveryToken(normalizedEmail, Instant.now().plusSeconds(900)));
        System.out.println("Generated recovery token for " + normalizedEmail + ": " + token);
        provider.sendRecoveryToken(normalizedEmail, token);
    }

    public void reset(String token, String password) {
        RecoveryToken recoveryToken = tokens.remove(token);
        if (recoveryToken == null || !recoveryToken.expiresAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException("Invalid or expired recovery token");
        }
        authService.updatePassword(recoveryToken.email(), password);
    }
}
