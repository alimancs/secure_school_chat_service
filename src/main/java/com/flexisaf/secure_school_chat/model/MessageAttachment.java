package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.*;
import com.flexisaf.secure_school_chat.type.AttachmentStatus;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="messageattachments", schema="messageattachment")
public class MessageAttachment {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="message_id")
    private Message message;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="uploader_id", nullable=false, updatable=false)
    private Account uploader;
    
    @Column(nullable=false)
    private String name;

    @Column(nullable=false)
    private String url;

    @Column(nullable=false)
    private Integer size;

    @Column(name="media_type", nullable=false)
    private String mediaType;

    @Column(name="sha256")
    private String sha256;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private AttachmentStatus status = AttachmentStatus.PENDING;

    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt = Instant.now();

    protected MessageAttachment(){};

    public MessageAttachment(Account uploader, String name, String url, Integer size, String mediaType) {
        this.uploader=uploader;
        this.name=name;
        this.url=url;
        this.size=size;
        this.mediaType=mediaType;
    }

    public MessageAttachment(Message message, String name, String url, Integer size) {
        this.message=message;
        this.name=name;
        this.url=url;
        this.size=size;
        this.uploader=message.getSender();
        this.mediaType="application/octet-stream";
    }

    public UUID getId() {
        return this.id;
    }

    public Message getMessage() {
        return this.message;
    }

    public void setMessage(Message message) {
        this.message = message;
    }

    public Account getUploader() {
        return uploader;
    }

    public String getName() {
        return this.name;
    }

    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Integer getSize() {
        return this.size;
    }

    public String getMediaType() {
        return mediaType;
    }

    public String getSha256() {
        return sha256;
    }

    public void setSha256(String sha256) {
        this.sha256 = sha256;
    }

    public AttachmentStatus getStatus() {
        return status;
    }

    public void setStatus(AttachmentStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}