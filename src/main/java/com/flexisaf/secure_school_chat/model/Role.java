package com.flexisaf.secure_school_chat.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name="roles", schema="role")
public class Role {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private UUID id;

    @Column(unique=true, nullable=false)
    private String name;

    protected Role(){};
    public Role(String name) {
        this.name=name;
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }
    public void setName(String newName) {
        this.name=newName;
    } 
}