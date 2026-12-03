package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
        name = "guardianlinks",
        schema = "guardianlink",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_guardianlinks_parent_student",
                columnNames = {"parent_id", "student_id"}))
public class GuardianLink {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parent_id", nullable = false, updatable = false)
    private Account parent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, updatable = false)
    private Account student;

    @CreationTimestamp
    @jakarta.persistence.Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected GuardianLink() {}

    public GuardianLink(Account parent, Account student) {
        this.parent = parent;
        this.student = student;
    }

    public UUID getId() {
        return id;
    }

    public Account getParent() {
        return parent;
    }

    public Account getStudent() {
        return student;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
