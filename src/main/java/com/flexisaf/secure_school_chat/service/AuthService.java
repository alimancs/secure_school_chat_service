package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.dto.RegisterRequest;
import com.flexisaf.secure_school_chat.exception.DuplicateResourceException;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private AccountRepository accountRepository;
    private PasswordEncoder passwordEncoder;

    public AuthService(
        AccountRepository accountRepository,
        PasswordEncoder passwordEncoder
        ){
        this.accountRepository=accountRepository;
        this.passwordEncoder=passwordEncoder;
    };

    @Transactional
    public Account register(RegisterRequest req) {

        String username = req.username().toLowerCase();
        String email = req.email().toLowerCase();
        String password = req.password();

        if (accountRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("EMAIL", "Account with email already exits");
        }

        Account newAccount = new Account();
        newAccount.setUsername(username);
        newAccount.setEmail(email);
        newAccount.setPasswordHash(passwordEncoder.encode(password));
        accountRepository.save(newAccount);

        return newAccount;
    }
}