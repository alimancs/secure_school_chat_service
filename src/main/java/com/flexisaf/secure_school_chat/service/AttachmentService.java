package com.flexisaf.secure_school_chat.service;

import com.flexisaf.secure_school_chat.dto.ApiDtos;
import com.flexisaf.secure_school_chat.model.Account;
import com.flexisaf.secure_school_chat.model.Message;
import com.flexisaf.secure_school_chat.model.MessageAttachment;
import com.flexisaf.secure_school_chat.repository.MessageAttachmentRepository;
import com.flexisaf.secure_school_chat.type.AttachmentStatus;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AttachmentService {
    private final MessageAttachmentRepository attachmentRepository;
    private final AttachmentStorageProvider storageProvider;
    private final CurrentAccountService currentAccountService;
    private final ConversationService conversationService;
    private final long maximumBytes;

    public AttachmentService(
            MessageAttachmentRepository attachmentRepository,
            AttachmentStorageProvider storageProvider,
            CurrentAccountService currentAccountService,
            ConversationService conversationService,
            @Value("${chat.attachment.max-bytes:10485760}") long maximumBytes) {
        this.attachmentRepository = attachmentRepository;
        this.storageProvider = storageProvider;
        this.currentAccountService = currentAccountService;
        this.conversationService = conversationService;
        this.maximumBytes = maximumBytes;
    }

    @Transactional
    public Map<String, Object> presign(ApiDtos.AttachmentPresignRequest request) {
        if (request.byteLen() > maximumBytes || request.byteLen() > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "Attachment exceeds the configured size limit");
        }
        Account uploader = currentAccountService.get();
        MessageAttachment attachment = attachmentRepository.save(new MessageAttachment(
                uploader, request.fileName().trim(), "pending", (int) request.byteLen(), request.mediaType().trim()));
        AttachmentStorageProvider.UploadTarget target = storageProvider.createUploadTarget(
                attachment.getId(), attachment.getName(), attachment.getMediaType());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("attachmentId", attachment.getId());
        result.put("uploadUrl", target.uploadUrl());
        result.put("expiresAt", target.expiresAt());
        return result;
    }

    @Transactional
    public Map<String, Object> confirm(UUID id) {
        MessageAttachment attachment = ownedPending(id);
        if (attachment.getCreatedAt().plusSeconds(900).isBefore(java.time.Instant.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Upload URL has expired");
        }
        byte[] content = storageProvider.read(id);
        if (content.length != attachment.getSize()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file size does not match the request");
        }
        attachment.setSha256(storageProvider.confirmUpload(id));
        attachment.setStatus(AttachmentStatus.READY);
        return metadata(attachment, storageProvider.createDownloadUrl(id));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(UUID id) {
        MessageAttachment attachment = attachmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment not found"));
        if (attachment.getMessage() == null) {
            if (!attachment.getUploader().getId().equals(currentAccountService.get().getId())) {
                throw new AccessDeniedException("Attachment is not visible to this account");
            }
        } else {
            conversationService.requireParticipant(attachment.getMessage().getConversation().getId());
        }
        if (attachment.getStatus() != AttachmentStatus.READY
                && attachment.getStatus() != AttachmentStatus.ATTACHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Attachment is not ready");
        }
        return metadata(attachment, storageProvider.createDownloadUrl(id));
    }

    @Transactional
    public void delete(UUID id) {
        MessageAttachment attachment = ownedPending(id);
        if (attachment.getMessage() != null || attachment.getStatus() == AttachmentStatus.ATTACHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Attached files cannot be deleted");
        }
        storageProvider.delete(id);
        attachmentRepository.delete(attachment);
    }

    @Transactional
    public void attachToMessage(List<UUID> ids, Message message) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        Account caller = currentAccountService.get();
        for (UUID id : ids.stream().distinct().toList()) {
            MessageAttachment attachment = attachmentRepository.findByIdAndUploader_Id(id, caller.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Attachment is not owned by the sender"));
            if (attachment.getStatus() != AttachmentStatus.READY || attachment.getMessage() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attachment is not ready to attach");
            }
            attachment.setMessage(message);
            attachment.setStatus(AttachmentStatus.ATTACHED);
        }
    }

    @Transactional
    public void acceptDevelopmentUpload(UUID id, byte[] bytes) {
        MessageAttachment attachment = ownedPending(id);
        if (attachment.getCreatedAt().plusSeconds(900).isBefore(java.time.Instant.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Upload URL has expired");
        }
        if (bytes.length == 0 || bytes.length > maximumBytes || bytes.length != attachment.getSize()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload size does not match the request");
        }
        storageProvider.writeDevelopmentUpload(id, bytes);
    }

    @Transactional(readOnly = true)
    public byte[] downloadDevelopmentContent(UUID id) {
        MessageAttachment attachment = attachmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment not found"));
        if (attachment.getMessage() == null) {
            if (!attachment.getUploader().getId().equals(currentAccountService.get().getId())) {
                throw new AccessDeniedException("Attachment is not visible to this account");
            }
        } else {
            conversationService.requireParticipant(attachment.getMessage().getConversation().getId());
        }
        if (attachment.getStatus() != AttachmentStatus.ATTACHED
                && attachment.getStatus() != AttachmentStatus.READY) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Attachment is not ready");
        }
        return storageProvider.read(id);
    }

    private MessageAttachment ownedPending(UUID id) {
        MessageAttachment attachment = attachmentRepository.findByIdAndUploader_Id(
                        id, currentAccountService.get().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attachment not found"));
        if (attachment.getStatus() == AttachmentStatus.ATTACHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Attachment is already attached");
        }
        return attachment;
    }

    private Map<String, Object> metadata(MessageAttachment attachment, String downloadUrl) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", attachment.getId());
        result.put("fileName", attachment.getName());
        result.put("mediaType", attachment.getMediaType());
        result.put("byteLen", attachment.getSize());
        result.put("sha256", attachment.getSha256());
        result.put("downloadUrl", downloadUrl);
        result.put("status", attachment.getStatus());
        return result;
    }
}
