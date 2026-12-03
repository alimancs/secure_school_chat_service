package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.service.ConversationService;
import com.flexisaf.secure_school_chat.service.CurrentAccountService;
import com.flexisaf.secure_school_chat.service.StreamEventService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/stream")
public class StreamController {
    private final ConversationService conversationService;
    private final CurrentAccountService currentAccountService;
    private final StreamEventService streamEventService;

    public StreamController(
            ConversationService conversationService,
            CurrentAccountService currentAccountService,
            StreamEventService streamEventService) {
        this.conversationService = conversationService;
        this.currentAccountService = currentAccountService;
        this.streamEventService = streamEventService;
    }

    @GetMapping(value = "/conversations/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamConversation(@PathVariable UUID id) {
        conversationService.requireParticipant(id);
        return streamEventService.subscribe(currentAccountService.get().getId(), id);
    }

    @GetMapping(value = "/me", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamCurrentUser() {
        UUID accountId = currentAccountService.get().getId();
        return streamEventService.subscribe(accountId, null);
    }
}
