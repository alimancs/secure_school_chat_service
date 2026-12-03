package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
        name="messages",
        schema="message",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_messages_idempotency",
                columnNames = {"conversation_id", "sender_id", "idempotency_key"}))
public class Message {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt;

    @Column(nullable=false, columnDefinition="TEXT")
    private String body;

    @Column(name="idempotency_key", length=128)
    private String idempotencyKey;

    @Column(name="deleted_at")
    private Instant deletedAt;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="reply_to_id")
    private Message replyTo;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="sender_id", nullable=false, updatable=false)
    private Account sender;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="conversation_id", nullable=false, updatable=false)
    private Conversation conversation;
    
    protected Message(){};
    public Message(Account sender, Conversation conversation, String body) {
        this.sender=sender;
        this.conversation=conversation;
        this.body=body;
    }

    public Message(Account sender, Conversation conversation, String body, String idempotencyKey) {
        this(sender, conversation, body);
        this.idempotencyKey = idempotencyKey;
    }

    public UUID getId() {
        return this.id;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }
    
    public String getBody() {
        return this.body;
    }
    public void setBody(String newBody) {
        this.body=newBody;
    }

    public Account getSender() {
        return this.sender;
    }
    
    public Conversation getConversation() {
        return this.conversation;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setReplyTo(Message replyTo) {
        this.replyTo = replyTo;
    }

    public Message getReplyTo() {
        return replyTo;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }
    
}