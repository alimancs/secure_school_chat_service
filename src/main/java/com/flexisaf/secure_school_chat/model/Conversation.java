package com.flexisaf.secure_school_chat.model;

import com.flexisaf.secure_school_chat.type.ConversationType;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name="conversations", schema="conversation")
public class Conversation {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;
    
    @Column(nullable=false)
    private ConversationType type;

    @CreationTimestamp
    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt;

    @Column(nullable=false)
    private String title;
    
    protected Conversation(){};
    public Conversation(ConversationType type, String title) {
        this.type=type;
        this.title=title;
    }

    public UUID getId() {
        return this.id;
    }

    public ConversationType getType() {
        return this.type;
    }
    public void setType(ConversationType newType) {
        this.type=newType;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public String getTitle() {
        return this.title;
    }
    public void setTitle(String newTitle) {
        this.title=newTitle;
    }
}