package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.dto.response.ApiResponse;
import com.flexisaf.secure_school_chat.service.UserService;
import com.flexisaf.secure_school_chat.service.RosterService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;
    private final RosterService rosterService;

    public UserController(UserService userService, RosterService rosterService) {
        this.userService = userService;
        this.rosterService = rosterService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Object>> me() {
        return ResponseEntity.ok(ApiResponse.ok("ACCOUNT_RETRIEVED", "Current account", userService.me()));
    }

    @GetMapping("/me/contacts")
    public ResponseEntity<ApiResponse<Object>> contacts() {
        return ResponseEntity.ok(ApiResponse.ok(
                "CONTACTS_RETRIEVED", "Direct message contacts retrieved", rosterService.contacts()));
    }

    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<Object>> updateMe(
            @Valid @RequestBody ApiDtos.AccountUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("ACCOUNT_UPDATED", "Account updated", userService.updateMe(request)));
    }

    @PostMapping("/me/verify")
    public ResponseEntity<ApiResponse<Object>> verifyMe() {
        return ResponseEntity.ok(ApiResponse.ok(
                "ACCOUNT_VERIFIED", "Account is active", userService.verifyMe()));
    }

    @GetMapping({"", "/"})
    public ResponseEntity<ApiResponse<Object>> searchUsers(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                "USERS_RETRIEVED", "Users retrieved", userService.search(q, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok("USER_RETRIEVED", "User retrieved", userService.get(id)));
    }

    @PatchMapping("/{id}/roles")
    public ResponseEntity<ApiResponse<Object>> updateRoles(
            @PathVariable UUID id,
            @Valid @RequestBody ApiDtos.RolesUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "ROLES_UPDATED", "User roles updated", userService.updateRoles(id, request)));
    }

    @PatchMapping("/roles")
    public ResponseEntity<ApiResponse<Object>> updateRolesByEmail(
            @Valid @RequestBody ApiDtos.RolesByEmailUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "ROLES_UPDATED",
                "User roles updated",
                userService.updateRolesByEmail(request)));
    }
}
