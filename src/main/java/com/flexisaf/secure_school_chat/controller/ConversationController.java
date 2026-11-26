package com.flexisaf.secure_school_chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {
    public ConversationController() {}

    @PostMapping("/")
    public ResponseEntity createConversation() {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/")
    public ResponseEntity listConversations() {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/{id}")
    public ResponseEntity getConversation(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @PatchMapping("/{id}")
    public ResponseEntity updateConversation(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity archiveConversation(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/{id}/read")
    public ResponseEntity markConversationRead(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/{id}/participants")
    public ResponseEntity listParticipants(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/{id}/participants")
    public ResponseEntity addParticipants(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @PatchMapping("/{id}/participants/{userId}")
    public ResponseEntity updateParticipantRole(@PathVariable String id,
                                                @PathVariable String userId) {
        return ResponseEntity.ok("ok");
    }

    @DeleteMapping("/{id}/participants/{userId}")
    public ResponseEntity removeParticipant(@PathVariable String id,
                                            @PathVariable String userId) {
        return ResponseEntity.ok("ok");
    }
}
