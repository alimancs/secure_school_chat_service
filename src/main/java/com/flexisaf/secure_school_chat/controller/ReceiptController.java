package com.flexisaf.secure_school_chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class ReceiptController {
    public ReceiptController() {}

    @PostMapping("/receipts/delivered")
    public ResponseEntity markDelivered() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/receipts/read")
    public ResponseEntity markRead() {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/messages/{id}/receipts")
    public ResponseEntity getMessageReceipts(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/conversations/{id}/unread-count")
    public ResponseEntity getUnreadCount(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }
}
