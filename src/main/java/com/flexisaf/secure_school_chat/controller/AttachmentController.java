package com.flexisaf.secure_school_chat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/attachments")
public class AttachmentController {
    public AttachmentController() {}

    @PostMapping("/presign")
    public ResponseEntity presignUpload() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity confirmUpload(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @GetMapping("/{id}")
    public ResponseEntity getAttachment(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deleteAttachment(@PathVariable String id) {
        return ResponseEntity.ok("ok");
    }
}
