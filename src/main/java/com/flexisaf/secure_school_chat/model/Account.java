package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name="accounts", schema="account")
public class  Account{
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @Column(unique=true, nullable=false)
    private String email;

    @CreationTimestamp
    @Column(name="created_at", nullable=false, updatable=false)
    private Instant createdAt;

    private String username;
    private Boolean isActive = false;
    private String passwordHash;

    @OneToMany(mappedBy="user", fetch=FetchType.LAZY)
    private List<UserRole> userRoles = new ArrayList<>();

    public Account(){};
    public Account(String username, String email, String passwordHash) {
        this.username=username;
        this.email=email;
        this.isActive=isActive;
        this.passwordHash=passwordHash;
    }

    public UUID getId() {
        return this.id;
    }

    public void setUsername(String newUsername) {
        this.username=newUsername;
    }
    public String getUsername() {
        return this.username;
    }

    public void setEmail(String newEmail) {
        this.email=newEmail;
    }
    public String getEmail() {
        return this.email;
    }

    public void setIsActive(Boolean newIsActive) {
        this.isActive=newIsActive;
    }
    public Boolean getIsActive() {
        return this.isActive;
    }

    public Instant getCreated() {
        return this.createdAt;
    }

    public String getPasswordHash() {
        return this.passwordHash;
    }
    public void setPasswordHash(String newPasswordHash) {
        this.passwordHash=newPasswordHash;
    }

    public List<Role> getRoles() {
        return userRoles.stream().map(UserRole::getRole).toList();
    }
}