package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.dto.LoginRequest;
import com.flexisaf.secure_school_chat.dto.RegisterRequest;
import com.flexisaf.secure_school_chat.exception.DuplicateResourceException;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.Session;
import com.flexisaf.secure_school_chat.repository.UserRoleRepository;
import java.time.Instant;
import java.util.UUID;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import com.flexisaf.secure_school_chat.repository.SessionRepository;
import com.flexisaf.secure_school_chat.util.SessionTokenGenerator;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private AccountRepository accountRepository;
    private PasswordEncoder passwordEncoder;
    private SessionRepository sessionRepository;
    private UserRoleRepository userRoleRepository;

    public AuthService(
        AccountRepository accountRepository,
        PasswordEncoder passwordEncoder,
        SessionRepository sessionRepository
        , UserRoleRepository userRoleRepository
        ){
        this.accountRepository=accountRepository;
        this.passwordEncoder=passwordEncoder;
        this.sessionRepository=sessionRepository;
        this.userRoleRepository=userRoleRepository;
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
        newAccount.setIsActive(true);
        accountRepository.save(newAccount);

        return newAccount;
    }

    @Transactional
    public Session login(LoginRequest req) {
        String emailLower = req.email().toLowerCase();
        Account account = accountRepository.findByEmail(emailLower)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (account.getPasswordHash() == null
                || !passwordEncoder.matches(req.password(), account.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is inactive");
        }

        String newToken = SessionTokenGenerator.generateToken();
        Session session = new Session(account, newToken);
        session.setIsActive(true);
        sessionRepository.save(session);

        return session;
    }

    @Transactional
    public void logout(String token) {
        Session session = sessionRepository.findBySessionToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid session"));
        session.setIsActive(false);
    }

    @Transactional
    public Session getCurrentSession(String token) {
        return sessionRepository.findBySessionToken(token)
                .filter(session -> Boolean.TRUE.equals(session.getIsActive()))
                .filter(session -> session.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid session"));
    }

    @Transactional
    public java.util.List<String> getRoles(UUID userId) {
        return userRoleRepository.findAllByUser_Id(userId).stream()
                .map(userRole -> userRole.getRole().getName())
                .toList();
    }

    @Transactional
    public void updatePassword(String email, String password) {
        Account account = accountRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid recovery request"));
        account.setPasswordHash(passwordEncoder.encode(password));
        sessionRepository.findAllByUserId(account.getId()).forEach(session -> session.setIsActive(false));
    }
}