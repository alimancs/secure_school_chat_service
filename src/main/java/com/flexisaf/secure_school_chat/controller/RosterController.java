package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.dto.response.ApiResponse;
import com.flexisaf.secure_school_chat.service.RosterService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class RosterController {
    private final RosterService rosterService;

    public RosterController(RosterService rosterService) {
        this.rosterService = rosterService;
    }

    @PostMapping("/api/v1/classes")
    public ResponseEntity<ApiResponse<Object>> createClass(
            @Valid @RequestBody ApiDtos.SchoolClassCreateRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.ok(
                "CLASS_CREATED", "Class created", rosterService.createClass(request)));
    }

    @GetMapping("/api/v1/classes")
    public ResponseEntity<ApiResponse<Object>> listClasses() {
        return ResponseEntity.ok(ApiResponse.ok(
                "CLASSES_RETRIEVED", "Classes retrieved", rosterService.listClasses()));
    }

    @PostMapping("/api/v1/classes/{id}/members")
    public ResponseEntity<ApiResponse<Object>> addClassMember(
            @PathVariable UUID id,
            @Valid @RequestBody ApiDtos.ClassMemberCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "CLASS_MEMBER_ADDED", "Class member added", rosterService.addMember(id, request)));
    }

    @DeleteMapping("/api/v1/classes/{id}/members/{userId}")
    public ResponseEntity<ApiResponse<Object>> removeClassMember(
            @PathVariable UUID id,
            @PathVariable UUID userId) {
        rosterService.removeMember(id, userId);
        return ResponseEntity.ok(ApiResponse.ok("CLASS_MEMBER_REMOVED", "Class member removed", null));
    }

    @PostMapping("/api/v1/guardians")
    public ResponseEntity<ApiResponse<Object>> linkGuardian(
            @Valid @RequestBody ApiDtos.GuardianLinkCreateRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.ok(
                "GUARDIAN_LINKED", "Guardian linked to student", rosterService.linkGuardian(request)));
    }

    @DeleteMapping("/api/v1/guardians/{id}")
    public ResponseEntity<ApiResponse<Object>> unlinkGuardian(@PathVariable UUID id) {
        rosterService.unlinkGuardian(id);
        return ResponseEntity.ok(ApiResponse.ok("GUARDIAN_UNLINKED", "Guardian unlinked", null));
    }
}
