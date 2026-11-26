package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.dto.AccountSummary;
import com.flexisaf.secure_school_chat.dto.RegisterRequest;
import com.flexisaf.secure_school_chat.dto.response.ApiResponse;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import com.flexisaf.secure_school_chat.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private AccountRepository accountRepository;
    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    public AuthController(
        AccountRepository accountRepository,
        PasswordEncoder passwordEncoder,
        AuthService authService
        ){
        this.accountRepository=accountRepository;
        this.passwordEncoder=passwordEncoder;
        this.authService=authService;
    };

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AccountSummary>> register(@Valid @RequestBody RegisterRequest req) {

        Account created = authService.register(req);

        ApiResponse<AccountSummary> body = ApiResponse.ok(
                "ACCOUNT_CREATED",
                "Registration successful",
                AccountSummary.from(created)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/login")
    public ResponseEntity login() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/refresh")
    public ResponseEntity refresh() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/logout")
    public ResponseEntity logout() {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/me")
    public ResponseEntity me() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity forgotPassword() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/reset-password")
    public ResponseEntity resetPassword() {
        return ResponseEntity.ok("ok");
    }

}