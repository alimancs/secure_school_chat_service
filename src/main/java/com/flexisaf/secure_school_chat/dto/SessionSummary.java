package com.flexisaf.secure_school_chat.dto;

import com.flexisaf.secure_school_chat.model.Session;
import java.time.Instant;

public record SessionSummary(
    String email,
    String username,
    String sessionToken,
    Instant expiresAt
) {
    public static SessionSummary from(Session s) {
        return new SessionSummary(
            s.getUser().getEmail(),
            s.getUser().getUsername(),
            s.getSessionToken(),
            s.getExpiresAt()
        );
    }
}