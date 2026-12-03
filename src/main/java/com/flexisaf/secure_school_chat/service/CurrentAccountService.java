package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentAccountService {
    private final AccountRepository accountRepository;

    public CurrentAccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UUID accountId)) {
            throw new AccessDeniedException("Authentication is required");
        }
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccessDeniedException("Authentication is required"));
    }
}
