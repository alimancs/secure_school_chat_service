package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.dto.response.ApiResponse;
import com.flexisaf.secure_school_chat.service.ConversationService;
import com.flexisaf.secure_school_chat.type.ConversationRole;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {
    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping({"", "/"})
    public ResponseEntity<ApiResponse<Object>> createConversation(
            @Valid @RequestBody ApiDtos.ConversationCreateRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.ok(
                "CONVERSATION_CREATED", "Conversation created", conversationService.create(request)));
    }

    @GetMapping({"", "/"})
    public ResponseEntity<ApiResponse<Object>> listConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                "CONVERSATIONS_RETRIEVED", "Conversations retrieved", conversationService.list(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> getConversation(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "CONVERSATION_RETRIEVED", "Conversation retrieved", conversationService.get(id)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> updateConversation(
            @PathVariable UUID id,
            @Valid @RequestBody ApiDtos.ConversationUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "CONVERSATION_UPDATED", "Conversation updated", conversationService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> archiveConversation(@PathVariable UUID id) {
        conversationService.archive(id);
        return ResponseEntity.ok(ApiResponse.ok("CONVERSATION_ARCHIVED", "Conversation archived", null));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Object>> markConversationRead(@PathVariable UUID id) {
        conversationService.markRead(id);
        return ResponseEntity.ok(ApiResponse.ok("CONVERSATION_READ", "Conversation marked as read", null));
    }

    @GetMapping("/{id}/participants")
    public ResponseEntity<ApiResponse<Object>> listParticipants(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "PARTICIPANTS_RETRIEVED", "Participants retrieved", conversationService.participants(id)));
    }

    @PostMapping("/{id}/participants")
    public ResponseEntity<ApiResponse<Object>> addParticipants(
            @PathVariable UUID id,
            @Valid @RequestBody ApiDtos.ParticipantsRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "PARTICIPANTS_ADDED", "Participants added", conversationService.addParticipants(id, request)));
    }

    @PatchMapping("/{id}/participants/{userId}")
    public ResponseEntity<ApiResponse<Object>> updateParticipantRole(
            @PathVariable UUID id,
            @PathVariable UUID userId,
            @Valid @RequestBody ApiDtos.ParticipantRoleRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "PARTICIPANT_UPDATED",
                "Participant role updated",
                conversationService.updateParticipantRole(id, userId, request.role())));
    }

    @DeleteMapping("/{id}/participants/{userId}")
    public ResponseEntity<ApiResponse<Object>> removeParticipant(
            @PathVariable UUID id,
            @PathVariable UUID userId) {
        conversationService.removeParticipant(id, userId);
        return ResponseEntity.ok(ApiResponse.ok("PARTICIPANT_REMOVED", "Participant removed", null));
    }
}
