package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(
        name = "userroles",
        schema = "userrole",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_userroles_user_role",
                columnNames = {"user_id", "role_id"}))
public class UserRole {

    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="user_id", nullable=false, updatable=false)
    private Account user;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="role_id", nullable=false, updatable=false)
    private Role role;

    protected UserRole(){};
    public UserRole(Account user, Role role) {
        this.user=user;
        this.role=role;
    }

    public Account getUser() {
        return this.user;
    }

    public Role getRole() {
        return this.role;
    }

}