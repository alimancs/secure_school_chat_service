package com.flexisaf.secure_school_chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    public UserController() {}

    @GetMapping("/me")
    public ResponseEntity me() {
        return ResponseEntity.ok("ok");
    }

    @PatchMapping("/me")
    public ResponseEntity updateMe() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/me/verify")
    public ResponseEntity verifyMe() {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/")
    public ResponseEntity searchUsers() {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/{id}")
    public ResponseEntity getUser(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @PatchMapping("/{id}/roles")
    public ResponseEntity updateRoles(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }
}
