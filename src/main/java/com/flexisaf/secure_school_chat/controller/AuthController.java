package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.dto.AccountSummary;
import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.dto.LoginRequest;
import com.flexisaf.secure_school_chat.dto.RegisterRequest;
import com.flexisaf.secure_school_chat.dto.SessionSummary;
import com.flexisaf.secure_school_chat.dto.response.ApiResponse;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.Session;
import com.flexisaf.secure_school_chat.service.AuthService;
import com.flexisaf.secure_school_chat.service.PasswordRecoveryService;
import com.flexisaf.secure_school_chat.service.RequestRateLimiter;
import com.flexisaf.secure_school_chat.service.UserService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private AuthService authService;
    private PasswordRecoveryService passwordRecoveryService;
    private RequestRateLimiter rateLimiter;
    private UserService userService;

    public AuthController(
        AuthService authService,
        PasswordRecoveryService passwordRecoveryService,
        RequestRateLimiter rateLimiter,
        UserService userService
        ){
        this.authService=authService;
        this.passwordRecoveryService=passwordRecoveryService;
        this.rateLimiter=rateLimiter;
        this.userService=userService;
    };

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AccountSummary>> register(
            @Valid @RequestBody RegisterRequest req,
            HttpServletRequest httpRequest) {
        rateLimiter.check("register:" + httpRequest.getRemoteAddr(), 5, Duration.ofHours(1));

        Account created = authService.register(req);

        ApiResponse<AccountSummary> body = ApiResponse.ok(
                "ACCOUNT_CREATED",
                "Registration successful",
                AccountSummary.from(created)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<SessionSummary>> login(@Valid @RequestBody LoginRequest req) {
        Session loginSession = authService.login(req);

        ApiResponse<SessionSummary> body = ApiResponse.ok(
            "SESSION_CREATED",
            "Login successful",
            SessionSummary.from(loginSession)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Object>> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = bearerToken(authorization);
        authService.logout(token);
        return ResponseEntity.ok(ApiResponse.ok("SESSION_REVOKED", "Logout successful", null));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Object>> me(
            @RequestHeader(value = "Authorization") String authorization) {
        Session session = authService.getCurrentSession(bearerToken(authorization));
        var details = new java.util.LinkedHashMap<String, Object>();
        details.put("account", AccountSummary.from(session.getUser()));
        details.put("roles", authService.getRoles(session.getUser().getId()));
        return ResponseEntity.ok(ApiResponse.ok("ACCOUNT_RETRIEVED", "Current account", details));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Object>> forgotPassword(
            @Valid @RequestBody ApiDtos.PasswordRecoveryRequest request,
            HttpServletRequest httpRequest) {
        rateLimiter.check("forgot-password:" + httpRequest.getRemoteAddr(), 3, Duration.ofHours(1));
        passwordRecoveryService.request(request.email());
        return ResponseEntity.accepted().body(ApiResponse.ok(
                "RECOVERY_REQUESTED",
                "If the account exists, password recovery instructions will be sent",
                null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Object>> resetPassword(
            @Valid @RequestBody ApiDtos.PasswordResetRequest request) {
        passwordRecoveryService.reset(request.token(), request.password());
        return ResponseEntity.ok(ApiResponse.ok("PASSWORD_RESET", "Password reset successful", null));
    }

    @PostMapping("/bootstrap-admin")
    public ResponseEntity<ApiResponse<Object>> bootstrapAdmin(
            @Valid @RequestBody ApiDtos.BootstrapAdminRequest request,
            @RequestHeader(value = "X-Role-Bootstrap-Key", required = false) String bootstrapKey,
            HttpServletRequest httpRequest) {
        rateLimiter.check("role-bootstrap:" + httpRequest.getRemoteAddr(), 5, Duration.ofHours(1));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                "ADMIN_BOOTSTRAPPED",
                "Initial administrator role assigned",
                userService.bootstrapAdmin(request.email(), bootstrapKey)));
    }

    private String bearerToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")
                || authorization.substring(7).isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A bearer session token is required");
        }
        return authorization.substring(7).trim();
    }

}