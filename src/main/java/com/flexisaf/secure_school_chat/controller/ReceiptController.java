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
public class ReceiptController {
    private final MessageService messageService;

    public ReceiptController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping("/receipts/delivered")
    public ResponseEntity<ApiResponse<Object>> markDelivered(
            @Valid @RequestBody ApiDtos.ReceiptBatchRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "RECEIPTS_DELIVERED", "Messages marked as delivered",
                java.util.Map.of("updated", messageService.markDelivered(request.messageIds()))));
    }

    @PostMapping("/receipts/read")
    public ResponseEntity<ApiResponse<Object>> markRead(
            @Valid @RequestBody ApiDtos.ReceiptBatchRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "RECEIPTS_READ", "Messages marked as read",
                java.util.Map.of("updated", messageService.markRead(request.messageIds()))));
    }

    @GetMapping("/messages/{id}/receipts")
    public ResponseEntity<ApiResponse<Object>> getMessageReceipts(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "RECEIPTS_RETRIEVED", "Receipts retrieved", messageService.receipts(id)));
    }

    @GetMapping("/conversations/{id}/unread-count")
    public ResponseEntity<ApiResponse<Object>> getUnreadCount(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "UNREAD_COUNT_RETRIEVED", "Unread count retrieved",
                java.util.Map.of("count", messageService.unreadCount(id))));
    }
}
