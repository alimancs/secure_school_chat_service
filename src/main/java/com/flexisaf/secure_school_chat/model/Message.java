package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name="messages", schema="message")
public class Message {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt;

    @Column(nullable=false, columnDefinition="TEXT")
    private String body;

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
    
}