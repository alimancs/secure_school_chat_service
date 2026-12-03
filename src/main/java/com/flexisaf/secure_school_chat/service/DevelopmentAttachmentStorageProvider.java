package com.flexisaf.secure_school_chat.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class DevelopmentAttachmentStorageProvider implements AttachmentStorageProvider {
    private final Map<UUID, byte[]> objects = new ConcurrentHashMap<>();
    private final String baseUrl;

    public DevelopmentAttachmentStorageProvider(
            @Value("${chat.attachment.dev-base-url:http://localhost:8080}") String baseUrl) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @Override
    public UploadTarget createUploadTarget(UUID attachmentId, String fileName, String mediaType) {
        return new UploadTarget(baseUrl + "/api/v1/dev-storage/" + attachmentId, Instant.now().plusSeconds(900));
    }

    @Override
    public String confirmUpload(UUID attachmentId) {
        byte[] content = objects.get(attachmentId);
        if (content == null) {
            throw new IllegalArgumentException("The upload has not been received");
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }

    @Override
    public String createDownloadUrl(UUID attachmentId) {
        if (!objects.containsKey(attachmentId)) {
            throw new IllegalArgumentException("The attachment object does not exist");
        }
        return baseUrl + "/api/v1/dev-storage/" + attachmentId;
    }

    @Override
    public byte[] read(UUID attachmentId) {
        byte[] content = objects.get(attachmentId);
        if (content == null) {
            throw new IllegalArgumentException("The attachment object does not exist");
        }
        return content.clone();
    }

    @Override
    public void writeDevelopmentUpload(UUID attachmentId, byte[] content) {
        objects.put(attachmentId, content.clone());
    }

    @Override
    public void delete(UUID attachmentId) {
        objects.remove(attachmentId);
    }
}
