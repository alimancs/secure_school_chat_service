package com.flexisaf.secure_school_chat.model;

import com.flexisaf.secure_school_chat.type.ClassRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
        name = "classmemberships",
        schema = "classmembership",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_classmemberships_class_user",
                columnNames = {"class_id", "user_id"}))
public class ClassMembership {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_id", nullable = false, updatable = false)
    private SchoolClass schoolClass;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private Account user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClassRole role;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ClassMembership() {}

    public ClassMembership(SchoolClass schoolClass, Account user, ClassRole role) {
        this.schoolClass = schoolClass;
        this.user = user;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public Account getUser() {
        return user;
    }

    public ClassRole getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
