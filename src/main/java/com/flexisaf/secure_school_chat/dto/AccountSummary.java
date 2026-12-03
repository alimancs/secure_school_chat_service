package com.flexisaf.secure_school_chat.dto;

import com.flexisaf.secure_school_chat.model.Account;
import java.util.UUID;

public record AccountSummary(
        UUID id,
        String username,
        String email,
        boolean active
) {
    public static AccountSummary from(Account a) {
        return new AccountSummary(
                a.getId(),
                a.getUsername(),
                a.getEmail(),
                Boolean.TRUE.equals(a.getIsActive())
        );
    }
}