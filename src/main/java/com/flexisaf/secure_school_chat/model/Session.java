package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name="sessions", schema="session")
public class Session {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="user_id", nullable=false, updatable=false)
    private Account user;

    @Column(name="session_token", nullable=false, unique=true, updatable=false)
    private String sessionToken;

    private Boolean isActive = false;

    @Column(name="created_at", nullable=false, updatable=false)
    private java.time.Instant createdAt = java.time.Instant.now();

    @Column(name="expires_at", nullable=false, updatable=false)
    private java.time.Instant expiresAt = java.time.Instant.now().plusSeconds(60*60*24*7); // 7 days

    protected Session(){};
    public Session(Account user, String sessionToken) {
        this.user=user;
        this.sessionToken=sessionToken;
    }

    public Account getUser() {
        return this.user;
    }

    public UUID getId() {
        return this.id;
    }

    public String getSessionToken() {
        return this.sessionToken;
    }

    public java.time.Instant getCreatedAt() {
        return this.createdAt;
    }

    public java.time.Instant getExpiresAt() {
        return this.expiresAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }
    public void setIsActive(Boolean newIsActive) {
        this.isActive=newIsActive;
    }

}