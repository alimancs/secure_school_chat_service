package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.service.AttachmentService;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dev-storage")
@Profile("!prod")
public class DevelopmentStorageController {
    private final AttachmentService attachmentService;

    public DevelopmentStorageController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> upload(@PathVariable UUID id, @RequestBody byte[] content) {
        attachmentService.acceptDevelopmentUpload(id, content);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> download(@PathVariable UUID id) {
        return ResponseEntity.ok(attachmentService.downloadDevelopmentContent(id));
    }
}
