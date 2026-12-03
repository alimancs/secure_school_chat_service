package com.flexisaf.secure_school_chat.controller;

import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.dto.response.ApiResponse;
import com.flexisaf.secure_school_chat.service.AttachmentService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/attachments")
public class AttachmentController {
    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping("/presign")
    public ResponseEntity<ApiResponse<Object>> presignUpload(
            @Valid @RequestBody ApiDtos.AttachmentPresignRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                "UPLOAD_PRESIGNED", "Upload target created", attachmentService.presign(request)));
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<Object>> confirmUpload(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "UPLOAD_CONFIRMED", "Upload confirmed", attachmentService.confirm(id)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> getAttachment(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(
                "ATTACHMENT_RETRIEVED", "Attachment retrieved", attachmentService.get(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteAttachment(@PathVariable UUID id) {
        attachmentService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("ATTACHMENT_DELETED", "Attachment deleted", null));
    }
}
