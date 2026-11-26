package com.flexisaf.secure_school_chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/stream")
public class StreamController {
    public StreamController() {}

    @GetMapping("/conversations/{id}")
    public ResponseEntity streamConversation(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/me")
    public ResponseEntity streamCurrentUser() {
        return ResponseEntity.ok("ok");
    }
}
