package com.flexisaf.secure_school_chat.model;

import com.flexisaf.secure_school_chat.type.ConversationRole;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name="conversationparticipants", schema="conversationparticipant")
public class ConversationParticipant {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @CreationTimestamp
    @Column(name="created_at", nullable=false)
    private Instant createdAt;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="user_id", nullable=false, updatable=false)
    private Account user;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="conversation_id", nullable=false, updatable=false)
    private Conversation conversation;

    @Column(nullable=false)
    private ConversationRole role;

    protected ConversationParticipant(){};
    public ConversationParticipant(Account user, Conversation conversation, ConversationRole role) {
        this.user=user;
        this.conversation=conversation;
        this.role=role;
    }

    public UUID getId() {
        return this.id;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public Account getUser() {
        return this.user;
    }

    public Conversation getConversation() {
        return this.conversation;
    }

    public ConversationRole getRole() {
        return this.role;
    }
    public void setRole(ConversationRole newRole) {
        this.role=newRole;
    }
}