package com.flexisaf.secure_school_chat.service;

import java.time.Instant;
import java.util.UUID;

public interface AttachmentStorageProvider {
    record UploadTarget(String uploadUrl, Instant expiresAt) {}

    UploadTarget createUploadTarget(UUID attachmentId, String fileName, String mediaType);

    String confirmUpload(UUID attachmentId);

    String createDownloadUrl(UUID attachmentId);

    byte[] read(UUID attachmentId);

    void writeDevelopmentUpload(UUID attachmentId, byte[] content);

    void delete(UUID attachmentId);
}
