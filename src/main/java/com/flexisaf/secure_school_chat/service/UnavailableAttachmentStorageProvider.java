package com.flexisaf.secure_school_chat.service;

import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@Profile("prod")
@ConditionalOnMissingBean(AttachmentStorageProvider.class)
public class UnavailableAttachmentStorageProvider implements AttachmentStorageProvider {
    private ResponseStatusException unavailable() {
        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE, "Attachment storage provider is not configured");
    }

    @Override
    public UploadTarget createUploadTarget(UUID attachmentId, String fileName, String mediaType) {
        throw unavailable();
    }

    @Override
    public String confirmUpload(UUID attachmentId) {
        throw unavailable();
    }

    @Override
    public String createDownloadUrl(UUID attachmentId) {
        throw unavailable();
    }

    @Override
    public byte[] read(UUID attachmentId) {
        throw unavailable();
    }

    @Override
    public void writeDevelopmentUpload(UUID attachmentId, byte[] content) {
        throw unavailable();
    }

    @Override
    public void delete(UUID attachmentId) {
        throw unavailable();
    }
}
