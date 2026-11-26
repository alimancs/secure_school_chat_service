package com.flexisaf.secure_school_chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class MessageController {
    public MessageController() {}

    @PostMapping("/conversations/{id}/messages")
    public ResponseEntity sendMessage(@PathVariable String id,
                                      @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/conversations/{id}/messages")
    public ResponseEntity listMessages(@PathVariable String id,
                                      @RequestParam(required = false) String before,
                                      @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/messages/{id}")
    public ResponseEntity getMessage(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @DeleteMapping("/messages/{id}")
    public ResponseEntity deleteMessage(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }
}
