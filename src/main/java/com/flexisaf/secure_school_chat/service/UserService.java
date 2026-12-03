package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.dto.AccountSummary;
import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.Role;
import com.flexisaf.secure_school_chat.model.UserRole;
import com.flexisaf.secure_school_chat.repository.AccountRepository;
import com.flexisaf.secure_school_chat.repository.ConversationParticipantRepository;
import com.flexisaf.secure_school_chat.repository.RoleRepository;
import com.flexisaf.secure_school_chat.repository.UserRoleRepository;
import com.flexisaf.secure_school_chat.service.CurrentAccountService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.flexisaf.secure_school_chat.type.ConversationRole;

@Service
public class UserService {
    private static final Logger auditLogger = LoggerFactory.getLogger(UserService.class);
    private final AccountRepository accountRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final ConversationParticipantRepository participantRepository;
    private final CurrentAccountService currentAccountService;
    private final String roleBootstrapKey;

    public UserService(
            AccountRepository accountRepository,
            UserRoleRepository userRoleRepository,
            RoleRepository roleRepository,
            ConversationParticipantRepository participantRepository,
            CurrentAccountService currentAccountService,
            @Value("${chat.role-bootstrap-key:}") String roleBootstrapKey) {
        this.accountRepository = accountRepository;
        this.userRoleRepository = userRoleRepository;
        this.roleRepository = roleRepository;
        this.participantRepository = participantRepository;
        this.currentAccountService = currentAccountService;
        this.roleBootstrapKey = roleBootstrapKey;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> me() {
        return summary(currentAccountService.get());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> verifyMe() {
        Account account = currentAccountService.get();
        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is not active");
        }
        return summary(account);
    }

    @Transactional
    public Map<String, Object> updateMe(ApiDtos.AccountUpdateRequest request) {
        Account account = currentAccountService.get();
        if (request.username() != null) {
            account.setUsername(request.username().trim());
        }
        if (request.email() != null) {
            String email = request.email().trim().toLowerCase();
            if (accountRepository.existsByEmail(email) && !email.equals(account.getEmail())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
            }
            account.setEmail(email);
        }
        return summary(account);
    }

    @Transactional(readOnly = true)
    public List<AccountSummary> search(String query, int page, int size) {
        Account caller = currentAccountService.get();
        requireRole(caller, "ADMIN", "TEACHER");
        String normalized = query == null ? "" : query.trim().toLowerCase();
        int safeSize = Math.min(Math.max(size, 1), 100);
        var pageable = PageRequest.of(Math.max(page, 0), safeSize);
        var accounts = normalized.isEmpty()
                ? accountRepository.findAll(pageable)
                : accountRepository.findAllByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        normalized, normalized, pageable);
        return accounts.map(AccountSummary::from).getContent();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID id) {
        Account caller = currentAccountService.get();
        Account target = accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (!hasRole(caller, "ADMIN") && !sharesConversation(caller.getId(), id)) {
            throw new AccessDeniedException("User is not visible to this account");
        }
        return summary(target);
    }

    private Role findOrCreateRole(String roleName) {
        String normalized = roleName.trim().toUpperCase();
        try {
            ConversationRole.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown role: " + roleName);
        }
        return roleRepository.findByNameIgnoreCase(normalized)
                .orElseGet(() -> roleRepository.saveAndFlush(new Role(normalized)));
    }

    @Transactional
    public Map<String, Object> updateRoles(UUID userId, ApiDtos.RolesUpdateRequest request) {
        Account caller = currentAccountService.get();
        requireRole(caller, "ADMIN");
        Account target = accountRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return applyRoles(caller, target, request.add(), request.remove());
    }

    @Transactional
    public Map<String, Object> updateRolesByEmail(ApiDtos.RolesByEmailUpdateRequest request) {
        Account caller = currentAccountService.get();
        requireRole(caller, "ADMIN");
        Account target = accountRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return applyRoles(caller, target, request.add(), request.remove());
    }

    @Transactional
    public Map<String, Object> bootstrapAdmin(String email, String suppliedKey) {
        if (roleBootstrapKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Role bootstrap is not configured");
        }
        if (suppliedKey == null || suppliedKey.isBlank()
                || !MessageDigest.isEqual(
                        roleBootstrapKey.getBytes(StandardCharsets.UTF_8),
                        suppliedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid role bootstrap key");
        }

        Account target = accountRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (!Boolean.TRUE.equals(target.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is inactive");
        }

        Role lockedAdminRole = roleRepository.findByNameIgnoreCase("ADMIN")
                .orElseGet(() -> roleRepository.saveAndFlush(new Role("ADMIN")));
        if (userRoleRepository.existsByRole_Id(lockedAdminRole.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Initial administrator has already been bootstrapped");
        }

        userRoleRepository.saveAndFlush(new UserRole(target, lockedAdminRole));
        auditLogger.warn("Initial ADMIN role bootstrapped for account {}", target.getId());
        return summary(target);
    }

    private Map<String, Object> applyRoles(
            Account caller, Account target, List<String> rolesToAdd, List<String> rolesToRemove) {
        for (String roleName : rolesToAdd == null ? List.<String>of() : rolesToAdd) {
            Role role = findOrCreateRole(roleName);
            if (!userRoleRepository.existsByUser_IdAndRole_Id(target.getId(), role.getId())) {
                userRoleRepository.save(new UserRole(target, role));
            }
        }
        for (String roleName : rolesToRemove == null ? List.<String>of() : rolesToRemove) {
            roleRepository.findByNameIgnoreCase(roleName.trim()).ifPresent(role -> {
                if (role.getName().equalsIgnoreCase("ADMIN")
                        && userRoleRepository.existsByUser_IdAndRole_Id(target.getId(), role.getId())
                        && userRoleRepository.countByRole_Id(role.getId()) <= 1) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "The last administrator role cannot be removed");
                }
                userRoleRepository.deleteByUser_IdAndRole_Id(target.getId(), role.getId());
            });
        }
        auditLogger.info("Global roles updated by account {} for account {}; added={}, removed={}",
                caller.getId(), target.getId(),
                rolesToAdd == null ? List.of() : rolesToAdd,
                rolesToRemove == null ? List.of() : rolesToRemove);
        return summary(target);
    }

    private Map<String, Object> summary(Account account) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("account", AccountSummary.from(account));
        result.put("roles", userRoleRepository.findAllByUser_Id(account.getId()).stream()
                .map(UserRole::getRole)
                .map(Role::getName)
                .toList());
        return result;
    }

    private boolean sharesConversation(UUID first, UUID second) {
        return participantRepository.findAllByUser_Id(first).stream()
                .anyMatch(membership -> participantRepository
                        .existsByConversation_IdAndUser_Id(
                                membership.getConversation().getId(), second));
    }

    private boolean hasRole(Account account, String roleName) {
        return userRoleRepository.findAllByUser_Id(account.getId()).stream()
                .map(UserRole::getRole)
                .anyMatch(role -> role.getName().equalsIgnoreCase(roleName));
    }

    private void requireRole(Account account, String... allowedRoles) {
        boolean allowed = userRoleRepository.findAllByUser_Id(account.getId()).stream()
                .map(UserRole::getRole)
                .map(Role::getName)
                .anyMatch(actual -> java.util.Arrays.stream(allowedRoles)
                        .anyMatch(actual::equalsIgnoreCase));
        if (!allowed) {
            throw new AccessDeniedException("Insufficient role");
        }
    }
}
