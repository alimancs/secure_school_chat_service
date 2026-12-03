package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.dto.response.ApiResponse;
import com.flexisaf.secure_school_chat.service.MessageService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class MessageController {
    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/conversations/{id}/messages")
    public ResponseEntity<ApiResponse<Object>> sendMessage(
            @PathVariable UUID id,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody ApiDtos.SendMessageRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.ok(
                "MESSAGE_SENT", "Message sent", messageService.send(id, idempotencyKey, request)));
    }

    @GetMapping("/conversations/{id}/messages")
    public ResponseEntity<ApiResponse<Object>> listMessages(
            @PathVariable UUID id,
            @RequestParam(required = false) String before,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(ApiResponse.ok(
                "MESSAGES_RETRIEVED", "Messages retrieved", messageService.list(id, before, limit)));
    }

    @GetMapping("/messages/{id}")
    public ResponseEntity<ApiResponse<Object>> getMessage(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "MESSAGE_RETRIEVED", "Message retrieved", messageService.get(id)));
    }

    @DeleteMapping("/messages/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteMessage(@PathVariable UUID id) {
        messageService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("MESSAGE_DELETED", "Message deleted", null));
    }
}
